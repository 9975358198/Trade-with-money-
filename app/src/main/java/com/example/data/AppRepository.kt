package com.example.data

import android.content.Context
import com.example.R
import com.example.data.model.AuditLog
import com.example.data.model.FundingRecord
import com.example.data.model.PaperPosition
import com.example.data.model.PaperTrade
import com.example.data.model.PlatformConfig
import com.example.data.model.StockQuote
import com.example.data.model.SupportTicket
import com.example.data.model.UserProfile
import com.example.data.model.WatchlistItem
import com.example.data.model.WithdrawalRequest
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class AppRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> Flow<T>.logFirestoreErrors(
        uid: String,
        operation: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operation, path)
        }
        throw error
    }

    // --- User Profile ---
    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logFirestoreErrors(userId, OperationType.GET, path)
        )
    }

    suspend fun ensureUserProfile(
        userId: String,
        displayName: String,
        email: String,
        photoUrl: String = ""
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            val ref = db.collection("users").document(uid)
            val snap = ref.get().await()
            val safePhoto = photoUrl.trim().take(500).takeIf { it.startsWith("https://") }
            if (!snap.exists()) {
                val safeName = displayName.trim().ifBlank { "Sudarshan Trader" }.take(80)
                val safeEmail = email.trim().ifBlank { "unknown@example.com" }.take(120)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "photoUrl" to safePhoto,
                    "kycStatus" to "NOT_SUBMITTED",
                    "paperCashUsd" to BrandConstants.INITIAL_PAPER_CASH_USD,
                    "realBalanceInr" to 0.0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            } else if (safePhoto != null && snap.getString("photoUrl").isNullOrBlank()) {
                ref.update(
                    mapOf(
                        "photoUrl" to safePhoto,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        displayName: String,
        phone: String,
        country: String
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val trimmedName = displayName.trim()
            require(trimmedName.length in 2..80) { "Display name must be 2 to 80 characters." }
            val trimmedPhone = phone.trim()
            if (trimmedPhone.isNotEmpty()) {
                val digitsOnly = trimmedPhone.filter { it.isDigit() }
                require(
                    trimmedPhone.length <= 25 &&
                        digitsOnly.length in 7..15 &&
                        trimmedPhone.matches(Regex("^[+]?[0-9\\s\\-()]+$"))
                ) {
                    "Enter a valid phone number (7–15 digits, optional + code)."
                }
            }
            val trimmedCountry = country.trim()
            require(trimmedCountry.length <= 60) { "Country must be 60 characters or fewer." }
            val updates = mapOf(
                "displayName" to trimmedName,
                "phone" to trimmedPhone,
                "country" to trimmedCountry,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Watchlist ---
    fun observeWatchlist(userId: String): Flow<List<WatchlistItem>> = flow {
        val path = "users/$userId/watchlist"
        emitAll(
            db.collection("users").document(userId).collection("watchlist")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WatchlistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun toggleWatchlist(stock: StockQuote, isCurrentlySaved: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeSymbol = stock.symbol.replace(Regex("[^a-zA-Z0-9_\\-.]"), "")
        val path = "users/$uid/watchlist/$safeSymbol"
        return try {
            requireUserId()
            val ref = db.collection("users").document(uid).collection("watchlist").document(safeSymbol)
            if (isCurrentlySaved) {
                ref.delete().await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "symbol" to stock.symbol.take(20),
                    "name" to stock.name.take(80),
                    "exchange" to stock.exchange.take(24),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Paper Trading ---
    fun observePositions(userId: String): Flow<List<PaperPosition>> = flow {
        val path = "users/$userId/positions"
        emitAll(
            db.collection("users").document(userId).collection("positions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaperPosition::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.quantity > 0.0001 }
                        .sortedBy { it.symbol }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeTrades(userId: String): Flow<List<PaperTrade>> = flow {
        val path = "users/$userId/trades"
        emitAll(
            db.collection("users").document(userId).collection("trades")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaperTrade::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun executePaperOrder(
        stock: StockQuote,
        side: String,
        orderType: String,
        quantity: Double,
        executionPrice: Double,
        currentCashUsd: Double,
        existingPosition: PaperPosition?
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/trades"
        return try {
            requireUserId()
            require(quantity > 0.0 && quantity <= 100000.0) { "Quantity must be between 0 and 100,000." }
            require(executionPrice > 0.0 && executionPrice <= 1000000.0) { "Invalid order price." }
            val safeSide = if (side.uppercase() == "SELL") "SELL" else "BUY"
            val safeType = if (orderType.uppercase() == "LIMIT") "LIMIT" else "MARKET"
            val totalUsd = quantity * executionPrice
            require(totalUsd > 0.0) { "Order value must be positive." }

            val userRef = db.collection("users").document(uid)
            val safeSymbol = stock.symbol.replace(Regex("[^a-zA-Z0-9_\\-.]"), "")
            val posRef = userRef.collection("positions").document(safeSymbol)
            val tradeRef = userRef.collection("trades").document()

            val batch = db.batch()
            if (safeSide == "BUY") {
                if (totalUsd > currentCashUsd) {
                    return Result.failure(IllegalArgumentException("Insufficient virtual paper cash balance."))
                }
                val newCash = (currentCashUsd - totalUsd).coerceAtLeast(0.0)
                batch.update(
                    userRef,
                    mapOf(
                        "paperCashUsd" to newCash,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (existingPosition == null || existingPosition.quantity <= 0.0) {
                    batch.set(
                        posRef,
                        mapOf(
                            "userId" to uid,
                            "symbol" to stock.symbol.take(20),
                            "name" to stock.name.take(80),
                            "exchange" to stock.exchange.take(24),
                            "quantity" to quantity,
                            "avgEntryPrice" to executionPrice,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    val totalQty = existingPosition.quantity + quantity
                    val weightedAvg = ((existingPosition.quantity * existingPosition.avgEntryPrice) + totalUsd) / totalQty
                    batch.update(
                        posRef,
                        mapOf(
                            "quantity" to totalQty,
                            "avgEntryPrice" to weightedAvg,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            } else {
                val heldQty = existingPosition?.quantity ?: 0.0
                if (heldQty < quantity) {
                    return Result.failure(IllegalArgumentException("Insufficient paper shares held to sell."))
                }
                val newCash = currentCashUsd + totalUsd
                batch.update(
                    userRef,
                    mapOf(
                        "paperCashUsd" to newCash,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val remainingQty = heldQty - quantity
                if (remainingQty <= 0.0001) {
                    batch.delete(posRef)
                } else {
                    batch.update(
                        posRef,
                        mapOf(
                            "quantity" to remainingQty,
                            "avgEntryPrice" to existingPosition!!.avgEntryPrice,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            batch.set(
                tradeRef,
                mapOf(
                    "userId" to uid,
                    "symbol" to stock.symbol.take(20),
                    "name" to stock.name.take(80),
                    "exchange" to stock.exchange.take(24),
                    "side" to safeSide,
                    "orderType" to safeType,
                    "quantity" to quantity,
                    "price" to executionPrice,
                    "totalUsd" to totalUsd,
                    "status" to "FILLED",
                    "mode" to "PAPER",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success("PAPER $safeSide $quantity ${stock.symbol} @ ${BrandConstants.formatUsd(executionPrice)}")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun resetPaperCash(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            requireUserId()
            db.collection("users").document(uid).update(
                mapOf(
                    "paperCashUsd" to BrandConstants.INITIAL_PAPER_CASH_USD,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    // --- Withdrawals ---
    fun observeUserWithdrawals(userId: String): Flow<List<WithdrawalRequest>> = flow {
        val path = "withdrawals"
        emitAll(
            db.collection("withdrawals")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun createWithdrawalRequest(
        amountInr: Double,
        payoutNote: String
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val requestCode = "TWS-WD-${UUID.randomUUID().toString().replace("-", "").take(8).uppercase()}"
        val ref = db.collection("withdrawals").document()
        return try {
            requireUserId()
            require(amountInr > 0.0 && amountInr <= 10000000.0) { "Enter a valid amount." }
            val trimmedNote = payoutNote.trim().take(200)
            val payload = mapOf(
                "userId" to uid,
                "requestCode" to requestCode,
                "amountInr" to amountInr,
                "payoutNote" to if (trimmedNote.isBlank()) null else trimmedNote,
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(requestCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    // --- Funding Inquiries ---
    fun observeUserFundingRecords(userId: String): Flow<List<FundingRecord>> = flow {
        val path = "funding_records"
        emitAll(
            db.collection("funding_records")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FundingRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun logFundingInquiry(
        amountInr: Double,
        channel: String,
        note: String
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val refCode = "TWS-FD-${UUID.randomUUID().toString().replace("-", "").take(8).uppercase()}"
        val ref = db.collection("funding_records").document()
        return try {
            requireUserId()
            val safeChannel = if (channel == "USDT_INFO") "USDT_INFO" else "WHATSAPP_INQUIRY"
            val trimmedNote = note.trim().take(300)
            val payload = mapOf(
                "userId" to uid,
                "referenceCode" to refCode,
                "amountInr" to amountInr.coerceIn(1.0, 10000000.0),
                "channel" to safeChannel,
                "status" to "INFO_REQUESTED",
                "note" to if (trimmedNote.isBlank()) null else trimmedNote,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(refCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    // --- Support Tickets ---
    fun observeUserSupportTickets(userId: String): Flow<List<SupportTicket>> = flow {
        val path = "support_tickets"
        emitAll(
            db.collection("support_tickets")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun submitSupportTicket(
        subject: String,
        message: String,
        category: String,
        referenceId: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val ref = db.collection("support_tickets").document()
        return try {
            requireUserId()
            val cleanSubject = subject.trim()
            val cleanMessage = message.trim()
            require(cleanSubject.length in 3..120) { "Subject must be 3 to 120 characters." }
            require(cleanMessage.length in 5..1000) { "Message must be 5 to 1000 characters." }
            val safeCategory = when (category.uppercase()) {
                "FUNDING", "WITHDRAWAL", "TECHNICAL" -> category.uppercase()
                else -> "GENERAL"
            }
            val cleanRef = referenceId.trim().take(64)
            val payload = mapOf(
                "userId" to uid,
                "subject" to cleanSubject,
                "message" to cleanMessage,
                "category" to safeCategory,
                "status" to "OPEN",
                "referenceId" to if (cleanRef.isBlank()) null else cleanRef,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    // --- Admin Access Check & Admin Queries ---
    suspend fun checkIsAdmin(userId: String, email: String?, emailVerified: Boolean): Boolean {
        if (emailVerified && email.equals(BrandConstants.ADMIN_EMAIL, ignoreCase = true)) {
            return true
        }
        return try {
            val doc = db.collection("admins").document(userId).get().await()
            doc.exists()
        } catch (_: Exception) {
            false
        }
    }

    fun observeAllUsersAdmin(adminUid: String): Flow<List<UserProfile>> = flow {
        emitAll(
            db.collection("users")
                .snapshots()
                .map { it.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(adminUid, OperationType.LIST, "users")
        )
    }

    fun observeAllWithdrawalsAdmin(adminUid: String): Flow<List<WithdrawalRequest>> = flow {
        emitAll(
            db.collection("withdrawals")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(adminUid, OperationType.LIST, "withdrawals")
        )
    }

    fun observeAllFundingAdmin(adminUid: String): Flow<List<FundingRecord>> = flow {
        emitAll(
            db.collection("funding_records")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FundingRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(adminUid, OperationType.LIST, "funding_records")
        )
    }

    fun observeAllTicketsAdmin(adminUid: String): Flow<List<SupportTicket>> = flow {
        emitAll(
            db.collection("support_tickets")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(adminUid, OperationType.LIST, "support_tickets")
        )
    }

    fun observeAuditLogsAdmin(adminUid: String): Flow<List<AuditLog>> = flow {
        emitAll(
            db.collection("audit_logs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(adminUid, OperationType.LIST, "audit_logs")
        )
    }

    fun observePlatformConfig(userId: String): Flow<PlatformConfig?> = flow {
        emitAll(
            db.collection("app_config").document("platform")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(PlatformConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    else PlatformConfig(proposedFundingInr = BrandConstants.PROPOSED_FUNDING_INR, marketDataMode = "DEMO", realTradingEnabled = false)
                }
                .logFirestoreErrors(userId, OperationType.GET, "app_config/platform")
        )
    }

    suspend fun adminUpdateWithdrawalStatus(
        requestId: String,
        newStatus: String,
        adminNote: String
    ): Result<Unit> {
        val path = "withdrawals/$requestId"
        return try {
            val uid = requireUserId()
            val updates = mapOf(
                "status" to newStatus,
                "adminNote" to adminNote.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("withdrawals").document(requestId).update(updates).await()
            logAdminAudit(uid, "WITHDRAWAL_STATUS", path, "Set status=$newStatus")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateFundingStatus(
        recordId: String,
        newStatus: String,
        note: String
    ): Result<Unit> {
        val path = "funding_records/$recordId"
        return try {
            val uid = requireUserId()
            val updates = mapOf(
                "status" to newStatus,
                "note" to note.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("funding_records").document(recordId).update(updates).await()
            logAdminAudit(uid, "FUNDING_STATUS", path, "Set status=$newStatus")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateTicketStatus(ticketId: String, newStatus: String): Result<Unit> {
        val path = "support_tickets/$ticketId"
        return try {
            val uid = requireUserId()
            db.collection("support_tickets").document(ticketId).update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAdminAudit(uid, "TICKET_STATUS", path, "Set status=$newStatus")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateUserKyc(targetUserId: String, newKycStatus: String): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            val uid = requireUserId()
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "kycStatus" to newKycStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAdminAudit(uid, "KYC_UPDATE", path, "Set kycStatus=$newKycStatus")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSavePlatformConfig(proposedFundingInr: Double, marketDataMode: String): Result<Unit> {
        val path = "app_config/platform"
        return try {
            val uid = requireUserId()
            val safeMode = when (marketDataMode) {
                "DELAYED", "UNAVAILABLE" -> marketDataMode
                else -> "DEMO"
            }
            db.collection("app_config").document("platform").set(
                mapOf(
                    "proposedFundingInr" to proposedFundingInr.coerceIn(100.0, 10000000.0),
                    "marketDataMode" to safeMode,
                    "realTradingEnabled" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAdminAudit(uid, "CONFIG_UPDATE", path, "funding=$proposedFundingInr mode=$safeMode")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun logAdminAudit(actorUid: String, action: String, targetPath: String, details: String) {
        try {
            db.collection("audit_logs").document().set(
                mapOf(
                    "actorUid" to actorUid,
                    "action" to action.take(80),
                    "targetPath" to targetPath.take(160),
                    "details" to details.take(300),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "audit_logs")
        }
    }
}
