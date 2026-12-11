package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserAccountEntity
import com.example.ui.components.MaxPayTopBar
import com.example.ui.components.UserAvatarBadge
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MaxBgDark
import com.example.ui.theme.MaxBluePrimary
import com.example.ui.theme.MaxBorderDark
import com.example.ui.theme.MaxCyanAccent
import com.example.ui.theme.MaxDividerDark
import com.example.ui.theme.MaxGoldText
import com.example.ui.theme.MaxOrangeAccent
import com.example.ui.theme.MaxPriceRed
import com.example.ui.theme.MaxSuccessBg
import com.example.ui.theme.MaxSuccessGreen
import com.example.ui.theme.MaxSurfaceDark
import com.example.ui.theme.MaxSurfaceElevated
import com.example.ui.theme.MaxTextMuted
import com.example.ui.theme.MaxTextPrimary
import com.example.ui.theme.MaxTextSecondary
import java.util.Locale

@Composable
fun MineScreen(
    user: UserAccountEntity,
    onGoTransactionHistory: () -> Unit,
    onGoSellHistory: () -> Unit,
    onGoBuyHistory: () -> Unit,
    onGoTransferHistory: () -> Unit,
    onGoEventCenter: () -> Unit,
    onGoTutorial: () -> Unit,
    onGoOfficialService: () -> Unit,
    onUpdateOrderSize: (Int, Int, () -> Unit) -> Unit,
    onTransferItoken: (String, Double, String, () -> Unit) -> Unit,
    onLogout: () -> Unit
) {
    var showOrderSizeDialog by remember { mutableStateOf(false) }
    var showTransferDialog by remember { mutableStateOf(false) }
    var showProfitDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showApkDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
    ) {
        MaxPayTopBar(title = "Agent Hub")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 148.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Modern Agent Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFF0F7FF), Color(0xFFFFFFFF))
                            )
                        )
                        .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(18.dp))
                        .clickable { showProfileDialog = true }
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserAvatarBadge(sizeDp = 52)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "MaxPay Pro Agent",
                                        color = MaxTextPrimary,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Verified",
                                        tint = MaxCyanAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "ID: ${user.agentId}",
                                    color = MaxTextSecondary,
                                    fontSize = 13.sp,
                                    fontFamily = JetBrainsMonoFamily
                                )
                            }
                            Surface(
                                color = MaxSuccessBg,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "OPEN ACCESS",
                                    color = MaxSuccessGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AgentStatPill(
                                label = "Balance",
                                value = String.format(Locale.US, "%.2f", user.itokenBalance),
                                valueColor = MaxGoldText,
                                modifier = Modifier.weight(1f)
                            )
                            AgentStatPill(
                                label = "Today Profit",
                                value = "+${String.format(Locale.US, "%.2f", user.todayProfit)}",
                                valueColor = MaxSuccessGreen,
                                modifier = Modifier.weight(1f)
                            )
                            AgentStatPill(
                                label = "Reward",
                                value = "${user.rewardRate}%",
                                valueColor = MaxCyanAccent,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Group 1: Wallet & Order Configuration
            item {
                Surface(
                    color = MaxSurfaceDark,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaxDividerDark, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp)) {
                        MineMenuRow(
                            customIcon = { IndianFlagBadge() },
                            title = "Transfer IToken",
                            trailingValue = String.format(Locale.US, "%.2f", user.itokenBalance),
                            trailingColor = MaxGoldText,
                            testTag = "mine_itoken_row",
                            onClick = { showTransferDialog = true }
                        )
                        MineMenuRow(
                            icon = Icons.Default.CardGiftcard,
                            iconTint = MaxGoldText,
                            title = "Today Profit Summary",
                            trailingValue = String.format(Locale.US, "%.2f", user.todayProfit),
                            trailingColor = MaxGoldText,
                            testTag = "mine_today_profit_row",
                            onClick = { showProfitDialog = true }
                        )
                        MineMenuRow(
                            icon = Icons.Default.EditNote,
                            iconTint = MaxBluePrimary,
                            title = "Set Order Size",
                            trailingValue = "${user.minOrderSize}~${user.maxOrderSize}",
                            trailingColor = MaxOrangeAccent,
                            testTag = "mine_order_size_row",
                            showDivider = false,
                            onClick = { showOrderSizeDialog = true }
                        )
                    }
                }
            }

            // Group 2: Payment Histories & Ledger
            item {
                Surface(
                    color = MaxSurfaceDark,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaxDividerDark, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp)) {
                        MineMenuRow(
                            icon = Icons.Default.History,
                            iconTint = MaxCyanAccent,
                            title = "Transaction History",
                            testTag = "mine_transaction_history_row",
                            onClick = onGoTransactionHistory
                        )
                        MineMenuRow(
                            icon = Icons.Default.AccountBalanceWallet,
                            iconTint = MaxBluePrimary,
                            title = "UPI Sell History",
                            testTag = "mine_sell_history_row",
                            onClick = onGoSellHistory
                        )
                        MineMenuRow(
                            icon = Icons.Default.ReceiptLong,
                            iconTint = MaxBluePrimary,
                            title = "Buy History",
                            testTag = "mine_buy_history_row",
                            onClick = onGoBuyHistory
                        )
                        MineMenuRow(
                            icon = Icons.Default.ListAlt,
                            iconTint = MaxBluePrimary,
                            title = "Transfer IToken History",
                            testTag = "mine_transfer_history_row",
                            showDivider = false,
                            onClick = onGoTransferHistory
                        )
                    }
                }
            }

            // Group 3: Events, Guides & Support
            item {
                Surface(
                    color = MaxSurfaceDark,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaxDividerDark, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp)) {
                        MineMenuRow(
                            icon = Icons.Default.ConfirmationNumber,
                            iconTint = MaxGoldText,
                            title = "Event Center",
                            testTag = "mine_event_center_row",
                            onClick = onGoEventCenter
                        )
                        MineMenuRow(
                            icon = Icons.Default.PlayArrow,
                            iconTint = MaxTextPrimary,
                            title = "Tutorial",
                            testTag = "mine_tutorial_row",
                            onClick = onGoTutorial
                        )
                        MineMenuRow(
                            icon = Icons.Default.HeadsetMic,
                            iconTint = MaxCyanAccent,
                            title = "Official Service",
                            testTag = "mine_official_service_row",
                            showDivider = false,
                            onClick = onGoOfficialService
                        )
                    }
                }
            }

            // Version footer + Logout option at the very bottom
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "MaxPay Pro • Version 3.0.0",
                        color = MaxTextMuted,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Verified Agent Session • Tap for Build Info",
                        color = MaxCyanAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .clickable { showApkDialog = true }
                            .padding(vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("mine_logout_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaxPriceRed.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color(0x1AFF4D5E),
                        contentColor = MaxPriceRed
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Logout",
                        tint = MaxPriceRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Logout",
                        color = MaxPriceRed,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showOrderSizeDialog) {
        OrderSizeDialog(
            currentMin = user.minOrderSize,
            currentMax = user.maxOrderSize,
            onDismiss = { showOrderSizeDialog = false },
            onSave = { min, max ->
                onUpdateOrderSize(min, max) { showOrderSizeDialog = false }
            }
        )
    }

    if (showTransferDialog) {
        TransferItokenDialog(
            balance = user.itokenBalance,
            onDismiss = { showTransferDialog = false },
            onConfirm = { recipientId, amount, note ->
                onTransferItoken(recipientId, amount, note) { showTransferDialog = false }
            }
        )
    }

    if (showProfitDialog) {
        AlertDialog(
            onDismissRequest = { showProfitDialog = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("Profit Summary", color = MaxTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Today Profit: ${String.format(Locale.US, "%.2f", user.todayProfit)} IToken", color = MaxGoldText, fontFamily = JetBrainsMonoFamily)
                    Text("Total Profit: ${String.format(Locale.US, "%.2f", user.totalProfit)} IToken", color = MaxTextPrimary, fontFamily = JetBrainsMonoFamily)
                    Text("Current Base Rate: ${user.rewardRate}% (+₹5,000 Milestone +210)", color = MaxTextSecondary, fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showProfitDialog = false }) {
                    Text("Close", color = MaxBluePrimary)
                }
            }
        )
    }

    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("MaxPay Agent Profile", color = MaxTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Agent ID: ${user.agentId}", color = MaxTextPrimary, fontFamily = JetBrainsMonoFamily)
                    Text("Access Mode: Instant Open Access", color = MaxSuccessGreen, fontWeight = FontWeight.SemiBold)
                    Text("Invite Code: ${user.inviteCodeSelf}", color = MaxBluePrimary, fontFamily = JetBrainsMonoFamily)
                    Text("Reward Tier: ${user.rewardRate}%", color = MaxGoldText)
                }
            },
            confirmButton = {
                TextButton(onClick = { showProfileDialog = false }) {
                    Text("OK", color = MaxBluePrimary)
                }
            }
        )
    }

    if (showApkDialog) {
        AlertDialog(
            onDismissRequest = { showApkDialog = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("MaxPay Pro v3.0.0", color = MaxTextPrimary) },
            text = {
                Text(
                    "MaxPay Pro runs with authenticated agent accounts, auto-updating live order rates (₹500–₹5,000), 3.5% base reward, and all 10 KYC UPI partners unlocked.",
                    color = MaxTextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showApkDialog = false }) {
                    Text("OK", color = MaxBluePrimary)
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("Logout from MaxPay?", color = MaxTextPrimary) },
            text = {
                Text(
                    "You are logged in as Agent ID ${user.agentId}. Are you sure you want to log out of your session?",
                    color = MaxTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaxPriceRed)
                ) {
                    Text("Logout", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = MaxTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun AgentStatPill(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.border(1.dp, MaxDividerDark, RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(label, color = MaxTextMuted, fontSize = 10.sp)
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                color = valueColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetBrainsMonoFamily
            )
        }
    }
}

@Composable
private fun MineMenuRow(
    icon: ImageVector? = null,
    iconTint: Color = MaxBluePrimary,
    customIcon: (@Composable () -> Unit)? = null,
    title: String,
    trailingValue: String? = null,
    trailingColor: Color = MaxTextSecondary,
    testTag: String,
    showDivider: Boolean = true,
    onClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 14.dp)
                .testTag(testTag),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaxSurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                if (customIcon != null) {
                    customIcon()
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                color = MaxTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            if (trailingValue != null) {
                Text(
                    text = trailingValue,
                    color = trailingColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = JetBrainsMonoFamily
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaxTextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
        if (showDivider) {
            HorizontalDivider(color = MaxDividerDark)
        }
    }
}

@Composable
fun TransferItokenDialog(
    balance: Double,
    onDismiss: () -> Unit,
    onConfirm: (String, Double, String) -> Unit
) {
    var recipientId by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaxSurfaceElevated,
        title = { Text("Transfer IToken", color = MaxTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Available Balance: ${String.format(Locale.US, "%.2f", balance)} IToken",
                    color = MaxGoldText,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 13.sp
                )
                OutlinedTextField(
                    value = recipientId,
                    onValueChange = { recipientId = it.filter { c -> c.isDigit() } },
                    label = { Text("Recipient Agent ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("IToken Amount") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Remark (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(recipientId, amountText.toDoubleOrNull() ?: 0.0, note)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary)
            ) {
                Text("Send IToken", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaxTextSecondary)
            }
        }
    )
}
