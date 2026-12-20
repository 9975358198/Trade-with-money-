package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BrandConstants
import com.example.data.model.FundingRecord
import com.example.data.model.SupportTicket
import com.example.data.model.UserProfile
import com.example.data.model.WithdrawalRequest
import com.example.ui.components.BadgeTone
import com.example.ui.components.DisclaimerStrip
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GoldCard
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.GoldTopBar
import com.example.ui.components.KeyValueRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.SudarshanEmblem
import com.example.ui.components.dialSupportPhone
import com.example.ui.components.openExternalUrl
import com.example.ui.components.statusToneForWorkflow
import com.example.ui.theme.BearCrimson
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.NumericBodyStyle
import com.example.ui.theme.NumericHeroStyle
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SilverMuted
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun WalletScreen(
    profile: UserProfile?,
    withdrawals: List<WithdrawalRequest>,
    fundingRecords: List<FundingRecord>,
    proposedFundingInr: Double,
    onOpenFundingInfo: () -> Unit,
    onOpenWithdrawal: () -> Unit,
    onOpenTransactions: () -> Unit
) {
    val realBalance = profile?.realBalanceInr ?: 0.0
    val context = LocalContext.current
    var showFundingPopup by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Wallet", style = MaterialTheme.typography.displayMedium.copy(color = IvoryText))
                    Text("Funding Inquiries & Withdrawals", style = MaterialTheme.typography.bodySmall.copy(color = SilverMuted))
                }
                StatusBadge("DEPOSITS LOCKED", BadgeTone.AMBER)
            }
        }

        item {
            GoldCard(highlighted = true) {
                Column {
                    Text("VERIFIED REAL BALANCE (INR)", style = MaterialTheme.typography.labelMedium, color = GoldBright)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("₹${BrandConstants.formatInr(realBalance)}", style = NumericHeroStyle.copy(color = IvoryText))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Proposed initial funding amount: ₹${BrandConstants.formatInr(proposedFundingInr)} (NOT credited or confirmed)",
                        style = MaterialTheme.typography.bodySmall.copy(color = GoldBright)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GoldPrimaryButton("Funding Info", { showFundingPopup = true }, icon = Icons.Outlined.Payments, modifier = Modifier.weight(1f), testTag = "wallet_funding_info_button")
                        GoldOutlinedButton("Withdraw", onOpenWithdrawal, icon = Icons.Outlined.AccountBalanceWallet, modifier = Modifier.weight(1f), testTag = "wallet_withdraw_button")
                    }
                }
            }
        }

        item {
            DisclaimerStrip(
                "Deposits and USDT purchases are NOT auto-credited in this app. WhatsApp messages never credit wallet balances. Authorized payment provider integration is pending."
            )
        }

        item {
            GoldCard(onClick = onOpenFundingInfo) {
                MenuActionRow(Icons.Outlined.Info, "Funding Information & USDT Process", "View proposed ₹5,000 plan & WhatsApp guide")
            }
        }
        item {
            GoldCard(onClick = onOpenWithdrawal) {
                MenuActionRow(Icons.Outlined.ReceiptLong, "Withdrawal Request Interface", "${withdrawals.size} recorded requests")
            }
        }
        item {
            GoldCard(onClick = onOpenTransactions) {
                MenuActionRow(Icons.Outlined.History, "Transaction History", "${withdrawals.size + fundingRecords.size} total entries")
            }
        }

        item {
            GoldOutlinedButton(
                text = "WhatsApp Support (${BrandConstants.SUPPORT_PHONE})",
                onClick = {
                    openExternalUrl(context, BrandConstants.whatsappUrl(BrandConstants.WHATSAPP_FUNDING_MESSAGE))
                },
                icon = Icons.Outlined.SupportAgent,
                modifier = Modifier.fillMaxWidth(),
                testTag = "wallet_whatsapp_button"
            )
        }
    }

    if (showFundingPopup) {
        AlertDialog(
            onDismissRequest = { showFundingPopup = false },
            containerColor = GraphiteCard,
            title = { Text("Funding Information", color = IvoryText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBadge("NOT A CONFIRMED DEPOSIT", BadgeTone.AMBER)
                    Text(
                        "Proposed initial funding amount: ₹${BrandConstants.formatInr(proposedFundingInr)}. This amount is informational only and is not an existing balance.",
                        style = MaterialTheme.typography.bodySmall.copy(color = IvoryText)
                    )
                    Text(
                        "Real-money deposits and USDT purchases are disabled pending authorized payment integration. For guidance, contact official support via WhatsApp.",
                        style = MaterialTheme.typography.bodySmall.copy(color = SilverMuted)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showFundingPopup = false
                    openExternalUrl(context, BrandConstants.whatsappUrl(BrandConstants.WHATSAPP_FUNDING_MESSAGE))
                }) { Text("Open WhatsApp", color = GoldBright, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showFundingPopup = false
                    onOpenFundingInfo()
                }) { Text("Full Details", color = SilverMuted) }
            }
        )
    }
}

@Composable
fun FundingInfoScreen(
    fundingRecords: List<FundingRecord>,
    proposedFundingInr: Double,
    onLogInquiry: (Double, String, String, (String) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var note by remember { mutableStateOf("") }
    var channel by remember { mutableStateOf("WHATSAPP_INQUIRY") }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        GoldTopBar(title = "Funding Information", subtitle = "Proposed Initial Funding & USDT Inquiry", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GoldCard(highlighted = true) {
                    Column {
                        StatusBadge("PROPOSED AMOUNT — NOT CREDITED", BadgeTone.GOLD)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("₹${BrandConstants.formatInr(proposedFundingInr)}", style = NumericHeroStyle.copy(color = IvoryText))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "This displays the proposed initial funding plan only. It does NOT represent a completed payment, confirmed balance, or USDT transfer.",
                            style = MaterialTheme.typography.bodySmall.copy(color = SilverMuted)
                        )
                    }
                }
            }
            item {
                DisclaimerStrip(
                    "Important Financial Safety: Do not expect automatic wallet credits from WhatsApp conversations. Investment returns are never promised or guaranteed."
                )
            }
            item {
                GoldCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Log Funding Inquiry (Optional)", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = channel == "WHATSAPP_INQUIRY", onClick = { channel = "WHATSAPP_INQUIRY" }, label = { Text("WhatsApp Info") })
                            FilterChip(selected = channel == "USDT_INFO", onClick = { channel = "USDT_INFO" }, label = { Text("USDT Process") })
                        }
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it.take(300) },
                            label = { Text("Inquiry Note (optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = outlinedGoldColors()
                        )
                        GoldPrimaryButton(
                            text = "Log Inquiry & Contact WhatsApp",
                            icon = Icons.Outlined.SupportAgent,
                            onClick = {
                                onLogInquiry(proposedFundingInr, channel, note) { code ->
                                    note = ""
                                    val msg = "${BrandConstants.WHATSAPP_FUNDING_MESSAGE} (Ref: $code)"
                                    openExternalUrl(context, BrandConstants.whatsappUrl(msg))
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "funding_whatsapp_inquiry_button"
                        )
                        GoldOutlinedButton(
                            text = "Direct WhatsApp Support",
                            onClick = {
                                openExternalUrl(context, BrandConstants.whatsappUrl(BrandConstants.WHATSAPP_FUNDING_MESSAGE))
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            item { SectionHeader("Recent Funding Inquiries (${fundingRecords.size})") }
            if (fundingRecords.isEmpty()) {
                item { EmptyStatePanel("No Funding Inquiries", "Any inquiries you log for official support will be tracked here.") }
            } else {
                items(fundingRecords, key = { it.id.ifBlank { it.referenceCode } }) { rec ->
                    GoldCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.referenceCode, style = NumericBodyStyle.copy(color = IvoryText))
                                Text("Proposed: ₹${BrandConstants.formatInr(rec.amountInr)} • ${rec.channel}", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                            }
                            StatusBadge(rec.status, statusToneForWorkflow(rec.status))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WithdrawalRequestScreen(
    profile: UserProfile?,
    withdrawals: List<WithdrawalRequest>,
    onSubmitWithdrawal: (Double, String, (String) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val availableInr = profile?.realBalanceInr ?: 0.0
    var amountText by remember { mutableStateOf("") }
    var payoutNote by remember { mutableStateOf("") }
    var lastRequestCode by remember { mutableStateOf<String?>(null) }
    var lastRequestAmount by remember { mutableStateOf(0.0) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0

    Column(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        GoldTopBar(title = "Withdrawal Request", subtitle = "Manual Review & Request Tracking", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GoldCard(highlighted = true) {
                    Column {
                        Text("AVAILABLE REAL BALANCE (INR)", style = MaterialTheme.typography.labelMedium, color = GoldBright)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("₹${BrandConstants.formatInr(availableInr)}", style = NumericHeroStyle.copy(color = IvoryText))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Status Lifecycle: PENDING → UNDER REVIEW → APPROVED → COMPLETED (or REJECTED).",
                            style = MaterialTheme.typography.bodySmall.copy(color = SilverMuted)
                        )
                    }
                }
            }

            item {
                GoldCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Submit New Request", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = {
                                amountText = it.filter { ch -> ch.isDigit() || ch == '.' }
                                validationError = null
                            },
                            label = { Text("Withdrawal Amount (INR)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("withdrawal_amount_input"),
                            colors = outlinedGoldColors()
                        )
                        OutlinedTextField(
                            value = payoutNote,
                            onValueChange = { payoutNote = it.take(200) },
                            label = { Text("Reference / Payout Note (optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = outlinedGoldColors()
                        )
                        if (validationError != null) {
                            Text(validationError!!, style = MaterialTheme.typography.bodySmall.copy(color = BearCrimson))
                        }
                        if (availableInr <= 0.0) {
                            DisclaimerStrip(
                                "Your verified real balance is ₹0.00. Withdrawals cannot be processed without an authorized financial provider confirming a real balance."
                            )
                        }
                        GoldPrimaryButton(
                            text = "Submit Withdrawal Request",
                            enabled = parsedAmount > 0.0,
                            onClick = {
                                if (parsedAmount > availableInr) {
                                    validationError = "Requested amount exceeds available verified balance (₹${BrandConstants.formatInr(availableInr)})."
                                } else {
                                    val amt = parsedAmount
                                    onSubmitWithdrawal(amt, payoutNote) { code ->
                                        lastRequestCode = code
                                        lastRequestAmount = amt
                                        amountText = ""
                                        payoutNote = ""
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "submit_withdrawal_button"
                        )
                    }
                }
            }

            if (lastRequestCode != null) {
                item {
                    GoldCard(highlighted = true) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusBadge("REQUEST LOGGED • PENDING", BadgeTone.AMBER)
                            Text("Request ID: $lastRequestCode", style = NumericBodyStyle.copy(color = GoldBright))
                            Text("Never assume a withdrawal is processed until confirmed by the authorized provider.", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                            GoldOutlinedButton(
                                text = "Share Request ID on WhatsApp",
                                icon = Icons.Outlined.SupportAgent,
                                onClick = {
                                    openExternalUrl(
                                        context,
                                        BrandConstants.whatsappUrl(BrandConstants.withdrawalWhatsappMessage(lastRequestCode!!, lastRequestAmount))
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            item { SectionHeader("Your Withdrawal Requests (${withdrawals.size})") }
            if (withdrawals.isEmpty()) {
                item { EmptyStatePanel("No Withdrawal Requests", "Submitted requests and their review status will appear here.") }
            } else {
                items(withdrawals, key = { it.id.ifBlank { it.requestCode } }) { wd ->
                    GoldCard {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(wd.requestCode, style = NumericBodyStyle.copy(color = IvoryText))
                                StatusBadge(wd.status, statusToneForWorkflow(wd.status))
                            }
                            KeyValueRow("Amount", "₹${BrandConstants.formatInr(wd.amountInr)}", GoldBright)
                            if (wd.adminNote.isNotBlank()) {
                                Text("Review Note: ${wd.adminNote}", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                            }
                            GoldOutlinedButton(
                                text = "Ask Support About ${wd.requestCode}",
                                onClick = {
                                    openExternalUrl(
                                        context,
                                        BrandConstants.whatsappUrl(BrandConstants.withdrawalWhatsappMessage(wd.requestCode, wd.amountInr))
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionHistoryScreen(
    withdrawals: List<WithdrawalRequest>,
    fundingRecords: List<FundingRecord>,
    onBack: () -> Unit
) {
    val fmt = remember { SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.US) }
    var tab by remember { mutableStateOf("ALL") }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        GoldTopBar(title = "Transaction History", subtitle = "Funding Inquiries & Withdrawals", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ALL", "FUNDING", "WITHDRAWAL").forEach { t ->
                        FilterChip(selected = tab == t, onClick = { tab = t }, label = { Text(t) })
                    }
                }
            }
            val showFunding = tab == "ALL" || tab == "FUNDING"
            val showWithdrawals = tab == "ALL" || tab == "WITHDRAWAL"
            val count = (if (showFunding) fundingRecords.size else 0) + (if (showWithdrawals) withdrawals.size else 0)
            if (count == 0) {
                item { EmptyStatePanel("No Transactions Yet", "Real deposits remain disabled until payment integration is confirmed.") }
            }
            if (showWithdrawals) {
                items(withdrawals, key = { "wd_${it.id}_${it.requestCode}" }) { wd ->
                    GoldCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Withdrawal • ${wd.requestCode}", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                                Text(wd.createdAt?.toDate()?.let { fmt.format(it) } ?: "Syncing...", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("₹${BrandConstants.formatInr(wd.amountInr)}", style = NumericBodyStyle.copy(color = IvoryText))
                                Spacer(modifier = Modifier.height(4.dp))
                                StatusBadge(wd.status, statusToneForWorkflow(wd.status))
                            }
                        }
                    }
                }
            }
            if (showFunding) {
                items(fundingRecords, key = { "fr_${it.id}_${it.referenceCode}" }) { fr ->
                    GoldCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Funding Info • ${fr.referenceCode}", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                                Text(fr.createdAt?.toDate()?.let { fmt.format(it) } ?: "Syncing...", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("₹${BrandConstants.formatInr(fr.amountInr)}", style = NumericBodyStyle.copy(color = GoldBright))
                                Spacer(modifier = Modifier.height(4.dp))
                                StatusBadge(fr.status, statusToneForWorkflow(fr.status))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MoreHubScreen(
    profile: UserProfile?,
    isAdmin: Boolean,
    onNavigate: (String) -> Unit,
    onSignOut: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GoldCard(highlighted = true, onClick = { onNavigate("profile") }) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    SudarshanEmblem(size = 50.dp)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile?.displayName?.ifBlank { "Trader" } ?: "Trader", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Text(profile?.email.orEmpty(), style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                        Spacer(modifier = Modifier.height(4.dp))
                        StatusBadge("KYC: ${profile?.kycStatus ?: "NOT_SUBMITTED"}", statusToneForWorkflow(profile?.kycStatus ?: ""))
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GoldBright)
                }
            }
        }

        if (isAdmin) {
            item {
                GoldCard(highlighted = true, onClick = { onNavigate("admin") }) {
                    MenuActionRow(Icons.Outlined.AdminPanelSettings, "Admin Dashboard", "Users, withdrawals, funding, tickets & audit logs")
                }
            }
        }

        item { SectionHeader("Account & Trading Tools") }
        item { GoldCard(onClick = { onNavigate("profile") }) { MenuActionRow(Icons.Outlined.Person, "User Profile", "Personal details & verification state") } }
        item { GoldCard(onClick = { onNavigate("paper_trading") }) { MenuActionRow(Icons.Outlined.Payments, "Paper Trading Desk", "Manage virtual \$100K positions") } }
        item { GoldCard(onClick = { onNavigate("portfolio") }) { MenuActionRow(Icons.Outlined.ReceiptLong, "Portfolio Allocation", "Paper holdings & cost basis") } }
        item { GoldCard(onClick = { onNavigate("trade_history") }) { MenuActionRow(Icons.Outlined.History, "Trading History", "Executed simulated orders") } }
        item { GoldCard(onClick = { onNavigate("watchlist") }) { MenuActionRow(Icons.Outlined.Description, "Market Watchlist", "Saved NASDAQ & NYSE symbols") } }

        item { SectionHeader("Support & Legal") }
        item { GoldCard(onClick = { onNavigate("support") }) { MenuActionRow(Icons.Outlined.SupportAgent, "Customer Support", BrandConstants.SUPPORT_PHONE) } }
        item { GoldCard(onClick = { onNavigate("about") }) { MenuActionRow(Icons.Outlined.Info, "About Us", "Founder: ${BrandConstants.FOUNDER_NAME}") } }
        item { GoldCard(onClick = { onNavigate("privacy") }) { MenuActionRow(Icons.Outlined.PrivacyTip, "Privacy Policy", "Data handling & security practices") } }
        item { GoldCard(onClick = { onNavigate("terms") }) { MenuActionRow(Icons.Outlined.Gavel, "Terms & Conditions", "Platform rules & MVP scope") } }
        item { GoldCard(onClick = { onNavigate("risk") }) { MenuActionRow(Icons.Outlined.WarningAmber, "Risk Disclosure", "Market, demo data & funding warnings") } }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            GoldOutlinedButton(
                text = "Sign Out",
                onClick = onSignOut,
                icon = Icons.AutoMirrored.Outlined.Logout,
                modifier = Modifier.fillMaxWidth(),
                testTag = "more_signout_button"
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    onSaveProfile: (String, String, String) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    var displayName by remember(profile?.displayName) { mutableStateOf(profile?.displayName.orEmpty()) }
    var phone by remember(profile?.phone) { mutableStateOf(profile?.phone.orEmpty()) }
    var country by remember(profile?.country) { mutableStateOf(profile?.country.orEmpty()) }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        GoldTopBar(title = "User Profile", subtitle = profile?.email ?: "Verified Account", onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                GoldCard(highlighted = true) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        KeyValueRow("Email", profile?.email ?: "-")
                        KeyValueRow("KYC Status", profile?.kycStatus ?: "NOT_SUBMITTED", GoldBright)
                        KeyValueRow("Real Balance", "₹${BrandConstants.formatInr(profile?.realBalanceInr ?: 0.0)}")
                        KeyValueRow("Virtual Paper Cash", BrandConstants.formatUsd(profile?.paperCashUsd ?: BrandConstants.INITIAL_PAPER_CASH_USD))
                    }
                }
            }
            item {
                GoldCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Edit Profile Details", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        OutlinedTextField(value = displayName, onValueChange = { displayName = it.take(80) }, label = { Text("Display Name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = outlinedGoldColors())
                        OutlinedTextField(value = phone, onValueChange = { phone = it.take(25) }, label = { Text("Phone Number") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = outlinedGoldColors())
                        OutlinedTextField(value = country, onValueChange = { country = it.take(60) }, label = { Text("Country") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = outlinedGoldColors())
                        GoldPrimaryButton("Save Profile", { onSaveProfile(displayName, phone, country) }, modifier = Modifier.fillMaxWidth(), testTag = "save_profile_button")
                    }
                }
            }
            item {
                GoldOutlinedButton("Sign Out", onSignOut, icon = Icons.AutoMirrored.Outlined.Logout, modifier = Modifier.fillMaxWidth(), testTag = "profile_signout_button")
            }
        }
    }
}

@Composable
fun CustomerSupportScreen(
    tickets: List<SupportTicket>,
    onSubmitTicket: (String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("GENERAL") }
    var refId by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        GoldTopBar(title = "Customer Support", subtitle = "Official Help Desk", onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                GoldCard(highlighted = true) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(BrandConstants.APP_NAME, style = MaterialTheme.typography.titleMedium, color = GoldBright)
                        Text("Founder: ${BrandConstants.FOUNDER_NAME}\nOfficial Phone: ${BrandConstants.SUPPORT_PHONE}", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GoldPrimaryButton("WhatsApp", { openExternalUrl(context, BrandConstants.whatsappUrl(BrandConstants.WHATSAPP_FUNDING_MESSAGE)) }, icon = Icons.Outlined.SupportAgent, modifier = Modifier.weight(1f), testTag = "support_whatsapp_button")
                            GoldOutlinedButton("Call Now", { dialSupportPhone(context) }, icon = Icons.Outlined.Call, modifier = Modifier.weight(1f), testTag = "support_call_button")
                        }
                    }
                }
            }
            item {
                GoldCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Submit Support Ticket", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("GENERAL", "FUNDING", "WITHDRAWAL", "TECHNICAL").forEach { cat ->
                                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.take(5), style = MaterialTheme.typography.labelSmall) })
                            }
                        }
                        OutlinedTextField(value = subject, onValueChange = { subject = it.take(120) }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = outlinedGoldColors())
                        OutlinedTextField(value = refId, onValueChange = { refId = it.take(64) }, label = { Text("Request / Reference ID (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = outlinedGoldColors())
                        OutlinedTextField(value = message, onValueChange = { message = it.take(1000) }, label = { Text("How can we help?") }, minLines = 3, modifier = Modifier.fillMaxWidth(), colors = outlinedGoldColors())
                        GoldPrimaryButton(
                            text = "Submit Ticket",
                            enabled = subject.trim().length >= 3 && message.trim().length >= 5,
                            onClick = {
                                onSubmitTicket(subject, message, category, refId)
                                subject = ""
                                message = ""
                                refId = ""
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "submit_support_ticket_button"
                        )
                    }
                }
            }
            item { SectionHeader("Your Tickets (${tickets.size})") }
            if (tickets.isEmpty()) {
                item { EmptyStatePanel("No Tickets Submitted", "Messages submitted here are synced for support review.") }
            } else {
                items(tickets, key = { it.id.ifBlank { it.subject } }) { t ->
                    GoldCard {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(t.subject, style = MaterialTheme.typography.titleSmall, color = IvoryText, modifier = Modifier.weight(1f))
                                StatusBadge(t.status, statusToneForWorkflow(t.status))
                            }
                            Text(t.message, style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AboutUsScreen(onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        GoldTopBar(title = "About Us", subtitle = BrandConstants.APP_NAME, onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                GoldCard(highlighted = true) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        SudarshanEmblem(size = 72.dp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(BrandConstants.APP_NAME, style = MaterialTheme.typography.headlineLarge.copy(color = GoldBright))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Founder: ${BrandConstants.FOUNDER_NAME}", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "A modern black-and-gold USA market analysis and paper trading platform focused on clarity, technical charting discipline, and transparent MVP operations.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverMuted
                        )
                    }
                }
            }
            item {
                GoldCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Official Support Contact", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        KeyValueRow("Phone / WhatsApp", BrandConstants.SUPPORT_PHONE, GoldBright)
                        KeyValueRow("Execution Mode", "Paper Trading MVP")
                        KeyValueRow("Market Feed", "Demo Reference Data")
                    }
                }
            }
            item {
                DisclaimerStrip(
                    "Transparency Notice: No unverified regulatory licenses, registration numbers, or corporate office addresses are claimed in this MVP."
                )
            }
        }
    }
}

@Composable
fun LegalDocumentScreen(title: String, subtitle: String, sections: List<Pair<String, String>>, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        GoldTopBar(title = title, subtitle = subtitle, onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(sections) { (heading, body) ->
                GoldCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(heading, style = MaterialTheme.typography.titleMedium, color = GoldBright)
                        Text(body, style = MaterialTheme.typography.bodyMedium.copy(color = SilverMuted), lineHeight = 20.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuActionRow(icon: ImageVector, title: String, subtitle: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = GoldBright, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = IvoryText)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SilverMuted)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = SilverMuted)
    }
}

@Composable
fun outlinedGoldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GoldPrimary,
    unfocusedBorderColor = HairlineBorder,
    focusedTextColor = IvoryText,
    unfocusedTextColor = IvoryText,
    focusedLabelColor = GoldBright,
    unfocusedLabelColor = SilverMuted
)

val PrivacyPolicySections = listOf(
    "Data We Store" to "When you sign in with Google, Trade with Sudarshan stores your display name, email address, optional contact preferences, watchlist symbols, virtual paper trades, withdrawal requests, funding inquiries, and support tickets in Firebase Firestore.",
    "Security & Access Isolation" to "All personal records are protected with server-side Firestore security rules. Users cannot read other accounts or modify verified wallet balances. No plaintext passwords are stored by this app.",
    "Third-Party Links" to "Tapping WhatsApp or phone support opens your device's external app directly. Messages sent externally do not automatically modify your account balance.",
    "Contact" to "For privacy requests, reach official support at ${BrandConstants.SUPPORT_PHONE}."
)

val TermsSections = listOf(
    "MVP & Paper Trading Scope" to "Trade with Sudarshan currently operates strictly as an educational market analysis and simulated paper trading platform. Virtual buying power (\$100,000 USD) carries no monetary value.",
    "No Real-Money Broker Execution" to "Live broker order execution and automated payment gateway deposits remain disabled until authorized integrations are established.",
    "Proposed Funding Notice" to "The ₹5,000 figure displayed in the Wallet indicates a proposed initial funding plan only and is not a confirmed deposit or obligation.",
    "No Guaranteed Returns" to "The platform never promises investment profits, guaranteed returns, or financial advisory guarantees."
)

val RiskDisclosureSections = listOf(
    "Market Volatility Risk" to "Equity markets—including NASDAQ, NYSE, S&P 500, and Dow Jones constituents—experience rapid price swings. Historical or simulated performance never predicts future results.",
    "Demo Data Notice" to "Prices, candles, RSI, MACD, and volume series shown in this version are clearly marked DEMO DATA and must not be relied upon for real-money trading decisions.",
    "Digital Asset & USDT Precaution" to "Always verify official support details (+91 8955123624) before acting on any funding discussion. Never transfer funds to unverified third parties."
)
