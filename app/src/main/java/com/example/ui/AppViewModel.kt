package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.MarketDataProvider
import com.example.data.model.AuditLog
import com.example.data.model.ChartTimeframe
import com.example.data.model.FundingRecord
import com.example.data.model.PaperPosition
import com.example.data.model.PaperTrade
import com.example.data.model.PlatformConfig
import com.example.data.model.StockQuote
import com.example.data.model.SupportTicket
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.WatchlistItem
import com.example.data.model.WithdrawalRequest
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ProfileSaveState {
    data object Idle : ProfileSaveState
    data object Saving : ProfileSaveState
    data class Success(val message: String) : ProfileSaveState
    data class Error(val message: String) : ProfileSaveState
}

class AppViewModel(
    private val repository: AppRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val currentUserDisplayName: String,
    val currentUserPhotoUrl: String,
    val emailVerified: Boolean
) : ViewModel() {

    private fun <T> Flow<T>.toUiStateFlow(errorFallback: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(UiState.Error(rootError.localizedMessage ?: errorFallback))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiStateFlow("Unable to load user profile.")

    val watchlist: StateFlow<UiState<List<WatchlistItem>>> =
        repository.observeWatchlist(currentUserId).toUiStateFlow("Unable to load watchlist.")

    val positions: StateFlow<UiState<List<PaperPosition>>> =
        repository.observePositions(currentUserId).toUiStateFlow("Unable to load paper positions.")

    val trades: StateFlow<UiState<List<PaperTrade>>> =
        repository.observeTrades(currentUserId).toUiStateFlow("Unable to load trading history.")

    val withdrawals: StateFlow<UiState<List<WithdrawalRequest>>> =
        repository.observeUserWithdrawals(currentUserId).toUiStateFlow("Unable to load withdrawal requests.")

    val fundingRecords: StateFlow<UiState<List<FundingRecord>>> =
        repository.observeUserFundingRecords(currentUserId).toUiStateFlow("Unable to load funding records.")

    val supportTickets: StateFlow<UiState<List<SupportTicket>>> =
        repository.observeUserSupportTickets(currentUserId).toUiStateFlow("Unable to load support tickets.")

    val platformConfig: StateFlow<UiState<PlatformConfig?>> =
        repository.observePlatformConfig(currentUserId).toUiStateFlow("Unable to load platform config.")

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _selectedSymbol = MutableStateFlow("NVDA")
    val selectedSymbol: StateFlow<String> = _selectedSymbol.asStateFlow()

    private val _selectedTimeframe = MutableStateFlow(ChartTimeframe.M1)
    val selectedTimeframe: StateFlow<ChartTimeframe> = _selectedTimeframe.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    // Admin streams (lazy started only when isAdmin == true and Admin screen observes them)
    val adminUsers: StateFlow<UiState<List<UserProfile>>> by lazy {
        repository.observeAllUsersAdmin(currentUserId).toUiStateFlow("Unable to load users.")
    }
    val adminWithdrawals: StateFlow<UiState<List<WithdrawalRequest>>> by lazy {
        repository.observeAllWithdrawalsAdmin(currentUserId).toUiStateFlow("Unable to load withdrawals.")
    }
    val adminFunding: StateFlow<UiState<List<FundingRecord>>> by lazy {
        repository.observeAllFundingAdmin(currentUserId).toUiStateFlow("Unable to load funding records.")
    }
    val adminTickets: StateFlow<UiState<List<SupportTicket>>> by lazy {
        repository.observeAllTicketsAdmin(currentUserId).toUiStateFlow("Unable to load support tickets.")
    }
    val adminAuditLogs: StateFlow<UiState<List<AuditLog>>> by lazy {
        repository.observeAuditLogsAdmin(currentUserId).toUiStateFlow("Unable to load audit logs.")
    }

    private val _profileSaveState = MutableStateFlow<ProfileSaveState>(ProfileSaveState.Idle)
    val profileSaveState: StateFlow<ProfileSaveState> = _profileSaveState.asStateFlow()

    init {
        retryEnsureProfile()
    }

    fun retryEnsureProfile() {
        viewModelScope.launch {
            repository.ensureUserProfile(
                userId = currentUserId,
                displayName = currentUserDisplayName,
                email = currentUserEmail,
                photoUrl = currentUserPhotoUrl
            ).onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Unable to sync profile."
            }
            _isAdmin.value = repository.checkIsAdmin(currentUserId, currentUserEmail, emailVerified)
        }
    }

    fun resetProfileSaveState() {
        _profileSaveState.value = ProfileSaveState.Idle
    }

    fun selectSymbol(symbol: String) {
        _selectedSymbol.value = MarketDataProvider.findStock(symbol).symbol
    }

    fun selectTimeframe(timeframe: ChartTimeframe) {
        _selectedTimeframe.value = timeframe
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun toggleWatchlist(stock: StockQuote) {
        val currentList = (watchlist.value as? UiState.Success)?.data.orEmpty()
        val isSaved = currentList.any { it.symbol.equals(stock.symbol, ignoreCase = true) }
        viewModelScope.launch {
            val res = repository.toggleWatchlist(stock, isSaved)
            res.onSuccess {
                _snackbarMessage.value = if (isSaved) "Removed ${stock.symbol} from watchlist" else "Added ${stock.symbol} to watchlist"
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Watchlist update failed"
            }
        }
    }

    fun submitPaperOrder(
        stock: StockQuote,
        side: String,
        orderType: String,
        quantity: Double,
        price: Double
    ) {
        val profile = (userProfile.value as? UiState.Success)?.data
        val cash = profile?.paperCashUsd ?: 100000.0
        val pos = (positions.value as? UiState.Success)?.data
            ?.firstOrNull { it.symbol.equals(stock.symbol, ignoreCase = true) }
        viewModelScope.launch {
            val res = repository.executePaperOrder(stock, side, orderType, quantity, price, cash, pos)
            res.onSuccess { summary ->
                _snackbarMessage.value = "Executed: $summary"
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Order could not be executed"
            }
        }
    }

    fun resetPaperBalance() {
        viewModelScope.launch {
            repository.resetPaperCash()
                .onSuccess { _snackbarMessage.value = "Virtual paper cash reset to $100,000.00" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Reset failed" }
        }
    }

    fun updateUserProfile(displayName: String, phone: String, country: String) {
        if (_profileSaveState.value is ProfileSaveState.Saving) return
        _profileSaveState.value = ProfileSaveState.Saving
        viewModelScope.launch {
            repository.updateProfile(displayName, phone, country)
                .onSuccess {
                    _profileSaveState.value = ProfileSaveState.Success("Profile saved to Cloud Firestore.")
                    _snackbarMessage.value = "Profile updated"
                }
                .onFailure { err ->
                    val message = err.localizedMessage ?: "Could not update profile."
                    _profileSaveState.value = ProfileSaveState.Error(message)
                    _snackbarMessage.value = message
                }
        }
    }

    fun createWithdrawal(amountInr: Double, note: String, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            repository.createWithdrawalRequest(amountInr, note)
                .onSuccess { code ->
                    _snackbarMessage.value = "Withdrawal request $code submitted (PENDING)"
                    onCreated(code)
                }
                .onFailure {
                    _snackbarMessage.value = it.localizedMessage ?: "Failed to create withdrawal request"
                }
        }
    }

    fun logFundingInquiry(amountInr: Double, channel: String, note: String, onLogged: (String) -> Unit = {}) {
        viewModelScope.launch {
            repository.logFundingInquiry(amountInr, channel, note)
                .onSuccess { code ->
                    _snackbarMessage.value = "Funding inquiry logged ($code)"
                    onLogged(code)
                }
                .onFailure {
                    _snackbarMessage.value = it.localizedMessage ?: "Could not log inquiry"
                }
        }
    }

    fun submitSupportTicket(subject: String, message: String, category: String, referenceId: String) {
        viewModelScope.launch {
            repository.submitSupportTicket(subject, message, category, referenceId)
                .onSuccess { _snackbarMessage.value = "Support ticket submitted" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Could not submit ticket" }
        }
    }

    // --- Admin Actions ---
    fun adminSetWithdrawalStatus(requestId: String, status: String, note: String) {
        viewModelScope.launch {
            repository.adminUpdateWithdrawalStatus(requestId, status, note)
                .onSuccess { _snackbarMessage.value = "Withdrawal updated to $status" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Admin update denied" }
        }
    }

    fun adminSetFundingStatus(recordId: String, status: String, note: String) {
        viewModelScope.launch {
            repository.adminUpdateFundingStatus(recordId, status, note)
                .onSuccess { _snackbarMessage.value = "Funding record updated to $status" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Admin update denied" }
        }
    }

    fun adminSetTicketStatus(ticketId: String, status: String) {
        viewModelScope.launch {
            repository.adminUpdateTicketStatus(ticketId, status)
                .onSuccess { _snackbarMessage.value = "Ticket marked $status" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Admin update denied" }
        }
    }

    fun adminSetUserKyc(targetUserId: String, kycStatus: String) {
        viewModelScope.launch {
            repository.adminUpdateUserKyc(targetUserId, kycStatus)
                .onSuccess { _snackbarMessage.value = "KYC status set to $kycStatus" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Admin update denied" }
        }
    }

    fun adminSaveConfig(proposedFundingInr: Double, marketDataMode: String) {
        viewModelScope.launch {
            repository.adminSavePlatformConfig(proposedFundingInr, marketDataMode)
                .onSuccess { _snackbarMessage.value = "Platform settings saved" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Admin update denied" }
        }
    }
}
