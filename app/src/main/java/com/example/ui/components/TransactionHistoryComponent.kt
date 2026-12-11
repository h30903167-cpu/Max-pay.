package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OrderHistoryEntity
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MaxBgDark
import com.example.ui.theme.MaxBluePrimary
import com.example.ui.theme.MaxBorderDark
import com.example.ui.theme.MaxCyanAccent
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

enum class TransactionFilter(val label: String) {
    ALL("All"),
    BUY("Payments"),
    BONUS("Bonuses"),
    SELL("Settlements"),
    CANCELLED("Cancelled")
}

fun OrderHistoryEntity.resolvedRateLabel(): String {
    if (appliedRateLabel.isNotBlank()) return appliedRateLabel
    val pct = if (priceInr > 0.0) (rewardAmount / priceInr) * 100.0 else 0.0
    return when {
        status == "Milestone Bonus" -> "Milestone +210"
        orderType == "SELL_UPI" -> String.format(Locale.US, "Sell %.1f%%", pct)
        orderType == "BUY_USDT" -> String.format(Locale.US, "USDT %.1f%%", pct)
        else -> String.format(Locale.US, "Rate %.2f%%", pct)
    }
}

fun OrderHistoryEntity.effectiveYieldPercent(): String {
    if (priceInr <= 0.0) return "0.00%"
    val pct = (rewardAmount / priceInr) * 100.0
    return String.format(Locale.US, "%.2f%%", pct)
}

@Composable
fun TransactionHistoryComponent(
    transactions: List<OrderHistoryEntity>,
    modifier: Modifier = Modifier,
    bottomPaddingDp: Int = 24
) {
    var selectedFilter by remember { mutableStateOf(TransactionFilter.ALL) }
    var expandedId by remember { mutableStateOf<Long?>(null) }

    val completedBuys = remember(transactions) {
        transactions.filter {
            (it.orderType == "BUY_INR" || it.orderType == "BUY_USDT") && it.status == "Completed"
        }
    }
    val totalSpentInr = remember(completedBuys) {
        completedBuys.sumOf { it.priceInr }
    }
    val totalBonusEarned = remember(transactions) {
        transactions.filter { it.status != "Cancelled" }.sumOf { it.rewardAmount }
    }
    val avgRatePct = remember(totalSpentInr, completedBuys) {
        if (totalSpentInr > 0.0) {
            (completedBuys.sumOf { it.rewardAmount } / totalSpentInr) * 100.0
        } else 0.0
    }

    val filteredList = remember(transactions, selectedFilter) {
        when (selectedFilter) {
            TransactionFilter.ALL -> transactions
            TransactionFilter.BUY -> transactions.filter {
                (it.orderType == "BUY_INR" || it.orderType == "BUY_USDT") && it.status == "Completed"
            }
            TransactionFilter.BONUS -> transactions.filter {
                it.status == "Milestone Bonus" || (it.status != "Cancelled" && it.rewardAmount >= 210.0)
            }
            TransactionFilter.SELL -> transactions.filter { it.orderType == "SELL_UPI" }
            TransactionFilter.CANCELLED -> transactions.filter { it.status == "Cancelled" }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaxBgDark)
    ) {
        // Spending & Bonus Summary Header
        SpendingSummaryBanner(
            totalSpentInr = totalSpentInr,
            totalBonusEarned = totalBonusEarned,
            completedCount = completedBuys.size,
            avgRatePct = avgRatePct,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        )

        // Filter Chips Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TransactionFilter.entries.forEach { filter ->
                val isSelected = selectedFilter == filter
                Surface(
                    onClick = { selectedFilter = filter },
                    color = if (isSelected) MaxBluePrimary else MaxSurfaceDark,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .border(
                            1.dp,
                            if (isSelected) MaxBluePrimary else MaxBorderDark,
                            RoundedCornerShape(18.dp)
                        )
                        .testTag("tx_filter_${filter.name.lowercase()}")
                ) {
                    Text(
                        text = filter.label,
                        color = if (isSelected) Color.White else MaxTextSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = MaxTextMuted,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "No ${selectedFilter.label.lowercase()} transactions found",
                        color = MaxTextSecondary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Complete a Buy or Sell order to track your spending, rates, and bonuses.",
                        color = MaxTextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 14.dp,
                    end = 14.dp,
                    top = 6.dp,
                    bottom = bottomPaddingDp.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredList, key = { it.id }) { item ->
                    TransactionHistoryItemCard(
                        item = item,
                        expanded = expandedId == item.id,
                        onToggleExpand = {
                            expandedId = if (expandedId == item.id) null else item.id
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SpendingSummaryBanner(
    totalSpentInr: Double,
    totalBonusEarned: Double,
    completedCount: Int,
    avgRatePct: Double,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFF0F7FF), Color(0xFFFFFFFF))
                )
            )
            .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(14.dp))
            .padding(14.dp)
            .testTag("tx_spending_summary")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total Payment Spend",
                        color = MaxTextSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "₹ ${String.format(Locale.US, "%,.2f", totalSpentInr)}",
                        color = MaxTextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMonoFamily
                    )
                }

                Surface(
                    color = MaxSuccessBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text("Bonuses Applied", color = MaxSuccessGreen, fontSize = 10.sp)
                        Text(
                            text = "+${String.format(Locale.US, "%.2f", totalBonusEarned)} IToken",
                            color = MaxSuccessGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFamily
                        )
                    }
                }
            }

            HorizontalDivider(color = Color(0xFFDBEAFE))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$completedCount Paid Orders",
                    color = MaxTextSecondary,
                    fontSize = 12.sp
                )
                Text(
                    text = "Avg Generated Rate: ${String.format(Locale.US, "%.2f%%", avgRatePct)}",
                    color = MaxGoldText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = JetBrainsMonoFamily
                )
            }
        }
    }
}

@Composable
fun TransactionHistoryItemCard(
    item: OrderHistoryEntity,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCancelled = item.status == "Cancelled"
    val isMilestone = item.status == "Milestone Bonus"
    val isSell = item.orderType == "SELL_UPI"
    val isPendingSell = isSell && item.status == com.example.data.repository.MaxPayRepository.STATUS_PENDING_AUTO_SELL
    val isUsdt = item.orderType == "BUY_USDT"

    val icon: ImageVector
    val iconTint: Color
    val iconBg: Color
    val statusColor: Color
    val statusBg: Color

    when {
        isCancelled -> {
            icon = Icons.Default.Cancel
            iconTint = MaxPriceRed
            iconBg = Color(0xFFFEE2E2)
            statusColor = MaxPriceRed
            statusBg = Color(0xFFFEE2E2)
        }
        isMilestone -> {
            icon = Icons.Default.CardGiftcard
            iconTint = MaxGoldText
            iconBg = Color(0xFFFEF3C7)
            statusColor = MaxGoldText
            statusBg = Color(0xFFFEF3C7)
        }
        isPendingSell -> {
            icon = Icons.Default.ArrowUpward
            iconTint = MaxGoldText
            iconBg = Color(0xFFFEF3C7)
            statusColor = MaxGoldText
            statusBg = Color(0xFFFEF3C7)
        }
        isSell -> {
            icon = Icons.Default.ArrowUpward
            iconTint = MaxCyanAccent
            iconBg = Color(0xFFE0F2FE)
            statusColor = MaxCyanAccent
            statusBg = Color(0xFFE0F2FE)
        }
        isUsdt -> {
            icon = Icons.Default.CurrencyExchange
            iconTint = MaxBluePrimary
            iconBg = Color(0xFFDBEAFE)
            statusColor = MaxSuccessGreen
            statusBg = MaxSuccessBg
        }
        else -> {
            icon = Icons.Default.ArrowDownward
            iconTint = MaxSuccessGreen
            iconBg = MaxSuccessBg
            statusColor = MaxSuccessGreen
            statusBg = MaxSuccessBg
        }
    }

    val titleLabel = when {
        isMilestone -> "₹5,000 Milestone Bonus"
        isSell -> "UPI Sell • ${item.walletName}"
        isUsdt -> "USDT Purchase • ${item.walletName}"
        isCancelled -> "Cancelled Buy • ${item.walletName}"
        else -> "Buy Payment • ${item.walletName}"
    }

    Surface(
        color = MaxSurfaceDark,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaxDividerDark, RoundedCornerShape(12.dp))
            .clickable(onClick = onToggleExpand)
            .testTag("tx_card_${item.orderNo}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = item.status,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titleLabel,
                        color = MaxTextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.timestampText,
                        color = MaxTextMuted,
                        fontSize = 12.sp,
                        fontFamily = JetBrainsMonoFamily
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isMilestone) {
                            "+${String.format(Locale.US, "%.2f", item.itokenAmount)} IToken"
                        } else {
                            "₹ ${String.format(Locale.US, "%,.2f", item.priceInr)}"
                        },
                        color = if (isCancelled) MaxTextSecondary else MaxTextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMonoFamily
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(color = statusBg, shape = RoundedCornerShape(5.dp)) {
                        Text(
                            text = item.status,
                            color = statusColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Generated Rate & Bonus Applied Strip
            Surface(
                color = Color(0xFFF1F5F9),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Generated Rate", color = MaxTextMuted, fontSize = 10.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.resolvedRateLabel(),
                            color = MaxBluePrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Bonus Applied", color = MaxTextMuted, fontSize = 10.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isCancelled) "0.00" else "+${String.format(Locale.US, "%.2f", item.rewardAmount)}",
                            color = if (isCancelled) MaxTextMuted else MaxGoldText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFamily
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = when {
                                isPendingSell -> "Auto 12h"
                                isSell -> "Settled"
                                else -> "Net IToken"
                            },
                            color = MaxTextMuted,
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = String.format(Locale.US, "%.2f", item.itokenAmount),
                                color = if (isCancelled) MaxTextMuted else MaxTextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = JetBrainsMonoFamily
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Toggle payment details",
                                tint = MaxTextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    HorizontalDivider(color = MaxDividerDark)
                    Spacer(modifier = Modifier.height(2.dp))
                    TxMetaRow("Order No", item.orderNo)
                    if (item.utrNumber.isNotBlank() && item.utrNumber != "-") {
                        TxMetaRow("Reference", item.utrNumber)
                    }
                    TxMetaRow("Effective Bonus %", item.effectiveYieldPercent())
                    TxMetaRow("Channel", item.walletName)
                }
            }
        }
    }
}

@Composable
private fun TxMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaxTextMuted, fontSize = 12.sp)
        Text(
            text = value,
            color = MaxTextSecondary,
            fontSize = 12.sp,
            fontFamily = JetBrainsMonoFamily
        )
    }
}

@Composable
fun RecentTransactionsPreviewCard(
    transactions: List<OrderHistoryEntity>,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val completedBuys = remember(transactions) {
        transactions.filter {
            (it.orderType == "BUY_INR" || it.orderType == "BUY_USDT") && it.status == "Completed"
        }
    }
    val totalSpent = remember(completedBuys) { completedBuys.sumOf { it.priceInr } }
    val totalBonus = remember(transactions) {
        transactions.filter { it.status != "Cancelled" }.sumOf { it.rewardAmount }
    }
    val recentThree = remember(transactions) { transactions.take(3) }

    Surface(
        color = MaxSurfaceDark,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaxDividerDark, RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Transaction History",
                        color = MaxTextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Spent ₹${String.format(Locale.US, "%,.0f", totalSpent)} • Bonus +${String.format(Locale.US, "%.2f", totalBonus)}",
                        color = MaxGoldText,
                        fontSize = 12.sp,
                        fontFamily = JetBrainsMonoFamily
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable(onClick = onViewAll)
                        .padding(vertical = 4.dp)
                        .testTag("home_view_all_transactions")
                ) {
                    Text("View All", color = MaxBluePrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "View all transactions",
                        tint = MaxBluePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (recentThree.isEmpty()) {
                Text(
                    text = "No payments recorded yet. Complete a Buy order to view applied rates & bonuses.",
                    color = MaxTextMuted,
                    fontSize = 13.sp
                )
            } else {
                recentThree.forEachIndexed { idx, item ->
                    val isCancelled = item.status == "Cancelled"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onViewAll)
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (item.status == "Milestone Bonus") "₹5,000 Milestone Bonus" else "${item.walletName} • ${item.status}",
                                color = MaxTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${item.resolvedRateLabel()}  •  ${item.timestampText}",
                                color = MaxTextMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "₹ ${String.format(Locale.US, "%,.0f", item.priceInr)}",
                                color = if (isCancelled) MaxTextMuted else MaxTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = JetBrainsMonoFamily
                            )
                            Text(
                                text = if (isCancelled) "Cancelled" else "+${String.format(Locale.US, "%.2f", item.rewardAmount)} bonus",
                                color = if (isCancelled) MaxPriceRed else MaxGoldText,
                                fontSize = 11.sp,
                                fontFamily = JetBrainsMonoFamily
                            )
                        }
                    }
                    if (idx < recentThree.lastIndex) {
                        HorizontalDivider(color = MaxDividerDark)
                    }
                }
            }
        }
    }
}
