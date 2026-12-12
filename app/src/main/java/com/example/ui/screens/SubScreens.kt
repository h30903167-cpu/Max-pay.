package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OrderHistoryEntity
import com.example.data.local.TransferHistoryEntity
import com.example.data.local.UpiAccountEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.SupportChannel
import com.example.data.model.SupportChatMessage
import com.example.data.repository.MaxPayRepository
import com.example.ui.components.FloatingSupportButton
import com.example.ui.components.MaxPayTopBar
import com.example.ui.components.TransactionHistoryComponent
import com.example.ui.components.effectiveYieldPercent
import com.example.ui.components.resolvedRateLabel
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MaxBgDark
import com.example.ui.theme.MaxBluePrimary
import com.example.ui.theme.MaxBorderDark
import com.example.ui.theme.MaxDividerDark
import com.example.ui.theme.MaxGoldText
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
fun BuyHistoryScreen(
    history: List<OrderHistoryEntity>,
    onBack: () -> Unit,
    onOpenSupport: () -> Unit
) {
    val tabs = listOf("INR", "INR(Cancel)", "USDT")
    var selectedTab by remember { mutableIntStateOf(1) } // Default matches Screenshot 12 or user toggles freely
    var detailOrder by remember { mutableStateOf<OrderHistoryEntity?>(null) }

    val filtered = remember(history, selectedTab) {
        when (selectedTab) {
            0 -> history.filter { it.orderType == "BUY_INR" }
            1 -> history.filter { it.orderType == "BUY_CANCEL" }
            else -> history.filter { it.orderType == "BUY_USDT" }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            MaxPayTopBar(title = "Buy History", showBack = true, onBack = onBack)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaxBgDark),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                tabs.forEachIndexed { idx, label ->
                    val active = selectedTab == idx
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTab = idx }
                            .padding(top = 12.dp)
                            .testTag("buy_history_tab_$idx"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = label,
                            color = if (active) MaxBluePrimary else MaxTextSecondary,
                            fontSize = 15.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height(2.5.dp)
                                .background(
                                    if (active) MaxBluePrimary else Color.Transparent,
                                    RoundedCornerShape(2.dp)
                                )
                        )
                    }
                }
            }
            HorizontalDivider(color = MaxDividerDark)

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No ${tabs[selectedTab]} orders yet", color = MaxTextMuted, fontSize = 15.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        OrderHistoryRow(item = item, onDetailClick = { detailOrder = item })
                        HorizontalDivider(color = MaxDividerDark, modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }

        FloatingSupportButton(
            onClick = onOpenSupport,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 24.dp)
        )
    }

    detailOrder?.let { item ->
        OrderDetailDialog(item = item, onDismiss = { detailOrder = null })
    }
}

@Composable
fun SellHistoryScreen(
    user: UserAccountEntity,
    history: List<OrderHistoryEntity>,
    upiAccounts: List<UpiAccountEntity>,
    onCreateSellOrder: (Double, UpiAccountEntity, () -> Unit) -> Unit,
    onGoLinkUpi: () -> Unit,
    onBack: () -> Unit
) {
    val sellList = history.filter { it.orderType == "SELL_UPI" }
    val hasPendingSell = sellList.any { it.status == MaxPayRepository.STATUS_PENDING_AUTO_SELL }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(hasPendingSell) {
        while (hasPendingSell) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }
    var detailOrder by remember { mutableStateOf<OrderHistoryEntity?>(null) }
    var showSellDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
            .navigationBarsPadding()
    ) {
        MaxPayTopBar(
            title = "UPI Sell History",
            showBack = true,
            onBack = onBack,
            trailing = {
                IconButton(onClick = { showSellDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "New Sell Order", tint = MaxBluePrimary)
                }
            }
        )

        Surface(
            color = Color(0xFFF0F7FF),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .border(1.dp, MaxBluePrimary.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = "12-hour Auto Sell",
                    tint = MaxBluePrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Automatic Sell: Every sell order automatically completes and settles to your UPI within 12 hours.",
                    color = MaxBluePrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 17.sp
                )
            }
        }

        if (sellList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No UPI sell orders yet", color = MaxTextMuted, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { showSellDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary)
                    ) {
                        Text("Create Sell Order (12h)", color = Color.White)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(sellList, key = { it.id }) { item ->
                    OrderHistoryRow(
                        item = item,
                        nowMs = nowMs,
                        onDetailClick = { detailOrder = item }
                    )
                    HorizontalDivider(color = MaxDividerDark, modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }
    }

    detailOrder?.let { OrderDetailDialog(item = it, onDismiss = { detailOrder = null }) }

    if (showSellDialog) {
        SellItokenDialog(
            user = user,
            upiAccounts = upiAccounts,
            onDismiss = { showSellDialog = false },
            onLinkUpi = {
                showSellDialog = false
                onGoLinkUpi()
            },
            onConfirmSell = { amount, upi ->
                onCreateSellOrder(amount, upi) { showSellDialog = false }
            }
        )
    }
}

@Composable
private fun OrderHistoryRow(
    item: OrderHistoryEntity,
    nowMs: Long = System.currentTimeMillis(),
    onDetailClick: () -> Unit
) {
    val isPendingAutoSell = item.orderType == "SELL_UPI" && item.status == MaxPayRepository.STATUS_PENDING_AUTO_SELL
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (item.status == "Milestone Bonus") "₹5,000 Milestone Bonus" else "IToken (${item.walletName})",
                color = MaxTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Rate: ${item.resolvedRateLabel()}  •  Bonus: +${String.format(Locale.US, "%.2f", item.rewardAmount)}",
                color = MaxGoldText,
                fontSize = 12.sp,
                fontFamily = JetBrainsMonoFamily
            )
            if (isPendingAutoSell) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Auto-sells in ${MaxPayRepository.formatRemainingAutoSell(item.createdAt, nowMs)} (within 12h)",
                    color = MaxBluePrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = JetBrainsMonoFamily
                )
            }
            Text(
                text = "OrderNo: ${item.orderNo}",
                color = MaxTextSecondary,
                fontSize = 12.sp,
                fontFamily = JetBrainsMonoFamily
            )
            Text(
                text = item.timestampText,
                color = MaxTextMuted,
                fontSize = 11.sp,
                fontFamily = JetBrainsMonoFamily
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = String.format(Locale.US, "%.2f", item.itokenAmount),
                color = MaxTextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = JetBrainsMonoFamily
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "₹ ${item.priceInr.toInt()}",
                color = MaxTextSecondary,
                fontSize = 14.sp,
                fontFamily = JetBrainsMonoFamily
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Detail",
                color = MaxBluePrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clickable(onClick = onDetailClick)
                    .padding(vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun OrderDetailDialog(
    item: OrderHistoryEntity,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaxSurfaceElevated,
        title = { Text("Order Details", color = MaxTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("OrderNo: ${item.orderNo}", color = MaxTextSecondary, fontSize = 13.sp, fontFamily = JetBrainsMonoFamily)
                val statusTint = when (item.status) {
                    "Cancelled" -> MaxPriceRed
                    MaxPayRepository.STATUS_PENDING_AUTO_SELL -> MaxGoldText
                    else -> MaxSuccessGreen
                }
                Text("Status: ${item.status}", color = statusTint, fontWeight = FontWeight.SemiBold)
                if (item.status == MaxPayRepository.STATUS_PENDING_AUTO_SELL) {
                    Text(
                        text = "Auto-sells within 12h • Remaining: ${MaxPayRepository.formatRemainingAutoSell(item.createdAt)}",
                        color = MaxBluePrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = JetBrainsMonoFamily
                    )
                }
                Text("Channel: ${item.walletName}", color = MaxTextPrimary, fontSize = 13.sp)
                Text("Generated Rate: ${item.resolvedRateLabel()} (${item.effectiveYieldPercent()})", color = MaxBluePrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text("Price: ₹ ${String.format(Locale.US, "%.2f", item.priceInr)}", color = MaxTextPrimary, fontFamily = JetBrainsMonoFamily)
                Text("Bonus Applied: +${String.format(Locale.US, "%.2f", item.rewardAmount)}", color = MaxGoldText, fontFamily = JetBrainsMonoFamily)
                Text("IToken: ${String.format(Locale.US, "%.2f", item.itokenAmount)}", color = MaxBluePrimary, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFamily)
                if (item.utrNumber.isNotBlank() && item.utrNumber != "-") {
                    Text("Ref: ${item.utrNumber}", color = MaxTextSecondary, fontFamily = JetBrainsMonoFamily)
                }
                Text("Time: ${item.timestampText}", color = MaxTextMuted, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = MaxBluePrimary)
            }
        }
    )
}

@Composable
fun TransactionHistoryScreen(
    history: List<OrderHistoryEntity>,
    onBack: () -> Unit,
    onOpenSupport: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            MaxPayTopBar(
                title = "Transaction History",
                showBack = true,
                onBack = onBack
            )
            TransactionHistoryComponent(
                transactions = history,
                bottomPaddingDp = 90
            )
        }

        FloatingSupportButton(
            onClick = onOpenSupport,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 24.dp)
        )
    }
}

@Composable
fun TransferHistoryScreen(
    user: UserAccountEntity,
    transfers: List<TransferHistoryEntity>,
    onTransferItoken: (String, Double, String, () -> Unit) -> Unit,
    onBack: () -> Unit
) {
    var showTransferDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
            .navigationBarsPadding()
    ) {
        MaxPayTopBar(
            title = "Transfer IToken History",
            showBack = true,
            onBack = onBack,
            trailing = {
                IconButton(onClick = { showTransferDialog = true }) {
                    Icon(Icons.Default.SwapHoriz, contentDescription = "New Transfer", tint = MaxBluePrimary)
                }
            }
        )

        if (transfers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No IToken transfers yet", color = MaxTextMuted, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { showTransferDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary)
                    ) {
                        Text("Transfer IToken", color = Color.White)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(transfers, key = { it.id }) { tr ->
                    Surface(
                        color = MaxSurfaceDark,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaxDividerDark, RoundedCornerShape(10.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("To Agent ID: ${tr.recipientAgentId}", color = MaxTextPrimary, fontWeight = FontWeight.SemiBold, fontFamily = JetBrainsMonoFamily)
                                Text(tr.note, color = MaxTextSecondary, fontSize = 12.sp)
                                Text(tr.timestampText, color = MaxTextMuted, fontSize = 11.sp, fontFamily = JetBrainsMonoFamily)
                            }
                            Text(
                                text = "-${String.format(Locale.US, "%.2f", tr.amount)}",
                                color = MaxPriceRed,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFamily
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTransferDialog) {
        TransferItokenDialog(
            balance = user.itokenBalance,
            onDismiss = { showTransferDialog = false },
            onConfirm = { recipientId, amt, note ->
                onTransferItoken(recipientId, amt, note) { showTransferDialog = false }
            }
        )
    }
}

@Composable
fun CustomerServiceScreen(
    supportChats: Map<String, List<SupportChatMessage>>,
    onSendMessage: (channelId: String, text: String) -> Unit,
    onBack: () -> Unit
) {
    var activeChannel by remember { mutableStateOf<SupportChannel?>(null) }
    val context = LocalContext.current
    val channels = MaxPayRepository.supportChannels

    val openChannel: (SupportChannel) -> Unit = { channel ->
        val tgUrl = channel.telegramUrl
        if (!tgUrl.isNullOrBlank()) {
            val webUri = Uri.parse(tgUrl)
            val username = webUri.lastPathSegment
            val telegramUri = username
                ?.takeIf { it.isNotBlank() }
                ?.let {
                    Uri.Builder()
                        .scheme("tg")
                        .authority("resolve")
                        .appendQueryParameter("domain", it)
                        .build()
                }
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, telegramUri ?: webUri))
            } catch (_: ActivityNotFoundException) {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(context, "Unable to open Telegram link: $tgUrl", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            activeChannel = channel
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            MaxPayTopBar(
                title = "Customer Service",
                showBack = true,
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
            ) {
                items(channels, key = { it.id }) { channel ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openChannel(channel) }
                            .padding(vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Telegram-style sky-blue circular paper-plane icon
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF38BDF8), Color(0xFF0284C7))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = channel.title,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = channel.title,
                                color = MaxTextPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = channel.subtitle,
                                color = if (channel.telegramUrl != null) MaxBluePrimary else MaxTextSecondary,
                                fontSize = 13.sp,
                                fontWeight = if (channel.telegramUrl != null) FontWeight.Medium else FontWeight.Normal
                            )
                        }

                        Button(
                            onClick = { openChannel(channel) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("support_go_${channel.id}")
                        ) {
                            Text("Go", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    HorizontalDivider(color = MaxDividerDark)
                }
            }
        }

        FloatingSupportButton(
            onClick = { activeChannel = MaxPayRepository.supportChannels.last() },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 24.dp)
        )
    }

    activeChannel?.let { channel ->
        val messages = supportChats[channel.id].orEmpty()
        var draft by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { activeChannel = null },
            containerColor = MaxSurfaceElevated,
            title = {
                Column {
                    Text(channel.title, color = MaxTextPrimary, fontSize = 17.sp)
                    Text(channel.subtitle, color = MaxBluePrimary, fontSize = 12.sp)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (msg.isFromUser) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    color = if (msg.isFromUser) MaxBluePrimary else MaxSurfaceDark,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = msg.text,
                                            color = if (msg.isFromUser) Color.White else MaxTextPrimary,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = msg.timestamp,
                                            color = if (msg.isFromUser) Color(0xCCFFFFFF) else MaxTextSecondary,
                                            fontSize = 10.sp,
                                            modifier = Modifier.align(Alignment.End)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Type message to MaxPay Support...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSendMessage(channel.id, draft)
                            draft = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary)
                ) {
                    Text("Send", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { activeChannel = null }) {
                    Text("Close", color = MaxTextSecondary)
                }
            }
        )
    }
}

@Composable
fun EventCenterScreen(
    onGoBuy: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
            .navigationBarsPadding()
    ) {
        MaxPayTopBar(title = "Event Center", showBack = true, onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(MaxPayRepository.eventPromos, key = { it.id }) { promo ->
                Surface(
                    color = MaxSurfaceDark,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaxDividerDark, RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = MaxGoldText, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(promo.title, color = MaxTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Surface(color = Color(0x220B84FF), shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = promo.badge,
                                    color = MaxBluePrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(promo.description, color = MaxTextSecondary, fontSize = 13.sp, lineHeight = 19.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(promo.rewardText, color = MaxGoldText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Button(
                                onClick = onGoBuy,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Text("Participate", color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TutorialScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
            .navigationBarsPadding()
    ) {
        MaxPayTopBar(title = "UPI & Agent Tutorial", showBack = true, onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(MaxPayRepository.tutorialGuides, key = { it.id }) { guide ->
                Surface(
                    color = MaxSurfaceDark,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaxDividerDark, RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PlayCircle, contentDescription = null, tint = MaxBluePrimary, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(guide.title, color = MaxTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Text(guide.duration, color = MaxTextMuted, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        guide.steps.forEachIndexed { idx, step ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaxSuccessGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("${idx + 1}. $step", color = MaxTextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
