package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BrandConstants
import com.example.data.model.AuditLog
import com.example.data.model.FundingRecord
import com.example.data.model.PlatformConfig
import com.example.data.model.SupportTicket
import com.example.data.model.UserProfile
import com.example.data.model.WithdrawalRequest
import com.example.ui.components.BadgeTone
import com.example.ui.components.DisclaimerStrip
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GoldCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.GoldTopBar
import com.example.ui.components.KeyValueRow
import com.example.ui.components.StatusBadge
import com.example.ui.components.statusToneForWorkflow
import com.example.ui.theme.GoldBright
import com.example.ui.theme.IvoryText
import com.example.ui.theme.NumericLargeStyle
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SilverMuted
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AdminDashboardScreen(
    isAdmin: Boolean,
    users: List<UserProfile>,
    withdrawals: List<WithdrawalRequest>,
    fundingRecords: List<FundingRecord>,
    tickets: List<SupportTicket>,
    auditLogs: List<AuditLog>,
    config: PlatformConfig?,
    onUpdateWithdrawal: (String, String, String) -> Unit,
    onUpdateFunding: (String, String, String) -> Unit,
    onUpdateTicket: (String, String) -> Unit,
    onUpdateUserKyc: (String, String) -> Unit,
    onSaveConfig: (Double, String) -> Unit,
    onBack: () -> Unit
) {
    val tabs = listOf("Analytics", "Users", "Withdrawals", "Funding", "Support", "Audit", "Settings")
    var selectedTab by remember { mutableStateOf("Analytics") }
    val fmt = remember { SimpleDateFormat("dd MMM • HH:mm", Locale.US) }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        GoldTopBar(
            title = "Admin Interface",
            subtitle = "Server-Verified RBAC Console",
            onBack = onBack,
            trailing = { StatusBadge(if (isAdmin) "ADMIN VERIFIED" else "RESTRICTED", if (isAdmin) BadgeTone.BULL else BadgeTone.BEAR) }
        )

        if (!isAdmin) {
            Column(modifier = Modifier.padding(16.dp)) {
                DisclaimerStrip("Access denied. Administrator permissions are strictly verified server-side via Firestore security rules.")
            }
            return
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs) { tab ->
                FilterChip(selected = selectedTab == tab, onClick = { selectedTab = tab }, label = { Text(tab) })
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (selectedTab) {
                "Analytics" -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AdminStatTile("Users", "${users.size}", Modifier.weight(1f))
                            AdminStatTile("Withdrawals", "${withdrawals.size}", Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AdminStatTile("Funding Logs", "${fundingRecords.size}", Modifier.weight(1f))
                            AdminStatTile("Open Tickets", "${tickets.count { it.status == "OPEN" }}", Modifier.weight(1f))
                        }
                    }
                    item {
                        GoldCard(highlighted = true) {
                            Column {
                                Text("System Safeguards", style = MaterialTheme.typography.titleMedium, color = GoldBright)
                                Spacer(modifier = Modifier.height(6.dp))
                                KeyValueRow("Real Broker Execution", "DISABLED (Locked)")
                                KeyValueRow("Market Data Feed", config?.marketDataMode ?: "DEMO")
                                KeyValueRow("Proposed Initial Funding", "₹${BrandConstants.formatInr(config?.proposedFundingInr ?: 5000.0)}")
                                KeyValueRow("Audit Entries", "${auditLogs.size}")
                            }
                        }
                    }
                }
                "Users" -> {
                    if (users.isEmpty()) item { EmptyStatePanel("No Users Loaded", "Registered Google accounts appear here.") }
                    items(users, key = { it.id.ifBlank { it.userId } }) { u ->
                        GoldCard {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(u.displayName, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                        Text(u.email, style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                                    }
                                    StatusBadge(u.kycStatus, statusToneForWorkflow(u.kycStatus))
                                }
                                KeyValueRow("Real Balance", "₹${BrandConstants.formatInr(u.realBalanceInr)}")
                                KeyValueRow("Paper Cash", BrandConstants.formatUsd(u.paperCashUsd))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("NOT_SUBMITTED", "PENDING", "VERIFIED").forEach { st ->
                                        FilterChip(
                                            selected = u.kycStatus == st,
                                            onClick = { onUpdateUserKyc(u.id.ifBlank { u.userId }, st) },
                                            label = { Text(st.take(8), style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                "Withdrawals" -> {
                    if (withdrawals.isEmpty()) item { EmptyStatePanel("No Withdrawals", "User withdrawal requests appear here for review.") }
                    items(withdrawals, key = { it.id.ifBlank { it.requestCode } }) { wd ->
                        GoldCard {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${wd.requestCode} • ₹${BrandConstants.formatInr(wd.amountInr)}", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                                    StatusBadge(wd.status, statusToneForWorkflow(wd.status))
                                }
                                if (wd.payoutNote.isNotBlank()) Text("Note: ${wd.payoutNote}", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(listOf("PENDING", "UNDER_REVIEW", "APPROVED", "REJECTED", "COMPLETED")) { st ->
                                        FilterChip(
                                            selected = wd.status == st,
                                            onClick = { onUpdateWithdrawal(wd.id, st, "Reviewed via admin console") },
                                            label = { Text(st, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                "Funding" -> {
                    if (fundingRecords.isEmpty()) item { EmptyStatePanel("No Funding Records", "Logged WhatsApp & USDT inquiries appear here.") }
                    items(fundingRecords, key = { it.id.ifBlank { it.referenceCode } }) { fr ->
                        GoldCard {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${fr.referenceCode} • ₹${BrandConstants.formatInr(fr.amountInr)}", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                                    StatusBadge(fr.status, statusToneForWorkflow(fr.status))
                                }
                                Text(fr.channel, style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(listOf("INFO_REQUESTED", "UNDER_REVIEW", "CONFIRMED", "REJECTED")) { st ->
                                        FilterChip(
                                            selected = fr.status == st,
                                            onClick = { onUpdateFunding(fr.id, st, "Updated via admin console") },
                                            label = { Text(st, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                "Support" -> {
                    if (tickets.isEmpty()) item { EmptyStatePanel("No Support Requests", "Customer support tickets appear here.") }
                    items(tickets, key = { it.id.ifBlank { it.subject } }) { t ->
                        GoldCard {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(t.subject, style = MaterialTheme.typography.titleSmall, color = IvoryText, modifier = Modifier.weight(1f))
                                    StatusBadge(t.status, statusToneForWorkflow(t.status))
                                }
                                Text(t.message, style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("OPEN", "IN_PROGRESS", "RESOLVED").forEach { st ->
                                        FilterChip(selected = t.status == st, onClick = { onUpdateTicket(t.id, st) }, label = { Text(st, style = MaterialTheme.typography.labelSmall) })
                                    }
                                }
                            }
                        }
                    }
                }
                "Audit" -> {
                    if (auditLogs.isEmpty()) item { EmptyStatePanel("No Audit Logs", "Every admin status update records an immutable audit log.") }
                    items(auditLogs, key = { it.id.ifBlank { "${it.action}_${it.createdAt?.seconds}" } }) { log ->
                        GoldCard {
                            Column {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(log.action, style = MaterialTheme.typography.titleSmall, color = GoldBright)
                                    Text(log.createdAt?.toDate()?.let { fmt.format(it) } ?: "Now", style = MaterialTheme.typography.labelSmall, color = SilverMuted)
                                }
                                Text("${log.targetPath} • ${log.details}", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                            }
                        }
                    }
                }
                "Settings" -> {
                    item {
                        var fundingText by remember(config?.proposedFundingInr) {
                            mutableStateOf((config?.proposedFundingInr ?: 5000.0).toInt().toString())
                        }
                        var mode by remember(config?.marketDataMode) {
                            mutableStateOf(config?.marketDataMode ?: "DEMO")
                        }
                        GoldCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Application Settings", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                OutlinedTextField(
                                    value = fundingText,
                                    onValueChange = { fundingText = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Proposed Funding Display Amount (INR)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = outlinedGoldColors()
                                )
                                Text("Market Feed Label", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("DEMO", "DELAYED", "UNAVAILABLE").forEach { m ->
                                        FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m) })
                                    }
                                }
                                DisclaimerStrip("Real-money broker execution is locked FALSE at the Firestore security rules layer.")
                                GoldPrimaryButton(
                                    text = "Save Platform Settings",
                                    onClick = { onSaveConfig(fundingText.toDoubleOrNull() ?: 5000.0, mode) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    GoldCard(modifier = modifier) {
        Column {
            Text(label, style = MaterialTheme.typography.bodySmall, color = SilverMuted)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = NumericLargeStyle.copy(color = GoldBright))
        }
    }
}
