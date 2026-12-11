package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MarketOrderEntity
import com.example.data.local.UserAccountEntity
import com.example.ui.components.MaxPayTopBar
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MaxBgDark
import com.example.ui.theme.MaxBluePrimary
import com.example.ui.theme.MaxBorderDark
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

private data class PriceChip(val label: String, val min: Int, val max: Int)

private val priceChips = listOf(
    PriceChip("All", 0, 1000000),
    PriceChip("0~999", 0, 999),
    PriceChip("1000~1999", 1000, 1999),
    PriceChip("2000~4999", 2000, 4999),
    PriceChip("5000+", 5000, 1000000)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuyScreen(
    user: UserAccountEntity?,
    orders: List<MarketOrderEntity>,
    isLiveFeedEnabled: Boolean,
    onToggleLiveFeed: () -> Unit,
    onOpenOrderDetails: (MarketOrderEntity) -> Unit,
    onRefreshOrders: () -> Unit
) {
    val subTabs = listOf("UPI Plus", "UPI", "USDT")
    var selectedTabIndex by remember { mutableIntStateOf(1) }
    var minText by remember { mutableStateOf("100") }
    var maxText by remember { mutableStateOf("100000") }
    var selectedChipIndex by remember { mutableIntStateOf(0) }
    var filtersExpanded by remember { mutableStateOf(true) }
    var selectedWallet by remember { mutableStateOf("Wallet") }
    var walletMenuExpanded by remember { mutableStateOf(false) }

    val selectedCategory = when (selectedTabIndex) {
        0 -> "UPI_PLUS"
        1 -> "UPI"
        else -> "USDT"
    }

    val minVal = minText.toDoubleOrNull() ?: 0.0
    val maxVal = maxText.toDoubleOrNull() ?: 1000000.0
    val chip = priceChips[selectedChipIndex]

    val filteredOrders = remember(orders, selectedCategory, minVal, maxVal, chip, selectedWallet) {
        orders.filter { order ->
            val catMatch = order.category == selectedCategory
            val rangeMatch = order.priceInr in minVal..maxVal
            val chipMatch = order.priceInr >= chip.min && order.priceInr <= chip.max
            val walletMatch = if (selectedCategory == "UPI_PLUS" && selectedWallet != "Wallet" && selectedWallet != "All") {
                order.walletType.equals(selectedWallet, ignoreCase = true)
            } else true
            catMatch && rangeMatch && chipMatch && walletMatch
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "live_dot")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
    ) {
        MaxPayTopBar(
            title = "Buy",
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onToggleLiveFeed,
                        color = if (isLiveFeedEnabled) MaxSuccessBg else MaxSurfaceElevated,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("live_feed_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .alpha(if (isLiveFeedEnabled) pulseAlpha else 1f)
                                    .background(if (isLiveFeedEnabled) MaxSuccessGreen else MaxTextMuted)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isLiveFeedEnabled) "LIVE" else "PAUSED",
                                color = if (isLiveFeedEnabled) MaxSuccessGreen else MaxTextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    IconButton(onClick = onRefreshOrders) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh orders",
                            tint = MaxTextSecondary
                        )
                    }
                }
            }
        )

        // Modern pill sub-tabs: UPI Plus | UPI | USDT
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaxBgDark)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaxSurfaceDark)
                    .border(1.dp, MaxDividerDark, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                subTabs.forEachIndexed { idx, label ->
                    val isSelected = selectedTabIndex == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (isSelected) MaxBluePrimary else Color.Transparent)
                            .clickable { selectedTabIndex = idx }
                            .padding(vertical = 9.dp)
                            .testTag("buy_subtab_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) Color.White else MaxTextSecondary,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Filter bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaxSurfaceDark.copy(alpha = 0.7f))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { filtersExpanded = !filtersExpanded },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (filtersExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Toggle filters",
                        tint = Color(0xFFD946EF)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))
                Text("Min", color = MaxTextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.width(8.dp))
                SmallNumberBox(
                    value = minText,
                    onValueChange = { minText = it.filter { c -> c.isDigit() } },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text("Max", color = MaxTextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.width(8.dp))
                SmallNumberBox(
                    value = maxText,
                    onValueChange = { maxText = it.filter { c -> c.isDigit() } },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(10.dp))
                IconButton(
                    onClick = onRefreshOrders,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search orders",
                        tint = MaxOrangeAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            if (selectedTabIndex == 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Box {
                    Surface(
                        onClick = { walletMenuExpanded = true },
                        color = MaxSurfaceDark,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.border(1.dp, MaxBorderDark, RoundedCornerShape(6.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(selectedWallet, color = MaxTextPrimary, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(16.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                tint = MaxTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = walletMenuExpanded,
                        onDismissRequest = { walletMenuExpanded = false },
                        containerColor = MaxSurfaceElevated
                    ) {
                        listOf("Wallet", "PhonePe", "Mobikwik", "Paytm", "Amazon").forEach { w ->
                            DropdownMenuItem(
                                text = { Text(w, color = MaxTextPrimary) },
                                onClick = {
                                    selectedWallet = w
                                    walletMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = filtersExpanded) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    priceChips.forEachIndexed { idx, item ->
                        val active = selectedChipIndex == idx
                        Text(
                            text = if (idx < priceChips.lastIndex) "${item.label}  |" else item.label,
                            color = if (active) MaxBluePrimary else MaxTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier
                                .clickable { selectedChipIndex = idx }
                                .padding(vertical = 3.dp)
                                .testTag("buy_chip_$idx")
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = MaxDividerDark)

        // ₹5,000 Buy Milestone (+210 Bonus IToken) Tracker Banner
        if (user != null) {
            val cycleBuy = user.todayDirectBuy % 5000.0
            val progress = (cycleBuy / 5000.0).toFloat().coerceIn(0f, 1f)
            val unlockedCount = (user.todayDirectBuy / 5000.0).toInt()
            Surface(
                color = Color(0xFFFFFBEB),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(10.dp)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CardGiftcard,
                                contentDescription = null,
                                tint = MaxGoldText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Buy ₹5,000 → +210 Bonus IToken",
                                color = MaxTextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = if (unlockedCount > 0) {
                                "Unlocked x$unlockedCount (+${unlockedCount * 210})"
                            } else {
                                "₹${cycleBuy.toInt()} / ₹5,000"
                            },
                            color = MaxGoldText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFamily
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MaxGoldText,
                        trackColor = Color(0xFFE2E8F0)
                    )
                }
            }
        }

        if (filteredOrders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No matching orders in this range",
                        color = MaxTextSecondary,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            selectedChipIndex = 0
                            minText = "100"
                            maxText = "100000"
                            selectedWallet = "Wallet"
                            onRefreshOrders()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary)
                    ) {
                        Text("Reset Filters & Reload", color = Color.White)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(filteredOrders, key = { index, _ -> index }) { _, order ->
                    BuyOrderRow(
                        order = order,
                        onBuyClick = { onOpenOrderDetails(order) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallNumberBox(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(MaxSurfaceDark)
            .border(1.dp, MaxDividerDark, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(
                color = MaxTextPrimary,
                fontSize = 13.sp,
                fontFamily = JetBrainsMonoFamily
            ),
            cursorBrush = SolidColor(MaxBluePrimary),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun BuyOrderRow(
    order: MarketOrderEntity,
    onBuyClick: () -> Unit
) {
    val isHighBonus = order.priceInr >= 5000.0
    Surface(
        color = MaxSurfaceDark,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (isHighBonus) MaxGoldText.copy(alpha = 0.45f) else MaxDividerDark,
                RoundedCornerShape(14.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "No:${order.orderNo}",
                    color = MaxTextMuted,
                    fontSize = 12.sp,
                    fontFamily = JetBrainsMonoFamily
                )
                Surface(
                    color = if (isHighBonus) Color(0xFFFEF3C7) else MaxSurfaceElevated,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (order.category == "UPI_PLUS") "${order.rewardLabel} • ${order.walletType}" else order.rewardLabel,
                        color = if (isHighBonus) MaxGoldText else MaxTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.weight(1f)
                ) {
                    Column {
                        Text("Price", color = MaxPriceRed, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (order.category == "USDT") {
                                "${order.usdtAmount.toInt()} USDT"
                            } else {
                                "₹ ${order.priceInr.toInt()}"
                            },
                            color = MaxPriceRed,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFamily
                        )
                    }

                    Text(
                        text = " + ",
                        color = MaxTextSecondary,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )

                    Column {
                        Text("Bonus", color = MaxTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (order.rewardAmount % 1.0 == 0.0) {
                                order.rewardAmount.toInt().toString()
                            } else {
                                String.format(Locale.US, "%.1f", order.rewardAmount)
                            },
                            color = if (isHighBonus) MaxGoldText else MaxTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFamily
                        )
                    }

                    Text(
                        text = " = ",
                        color = MaxTextSecondary,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )

                    Column {
                        Text("IToken", color = MaxBluePrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = String.format(Locale.US, "%.2f", order.itokenTotal),
                            color = MaxBluePrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFamily
                        )
                    }
                }

                Button(
                    onClick = onBuyClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("buy_order_btn_${order.orderNo}")
                ) {
                    Text("Buy", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
