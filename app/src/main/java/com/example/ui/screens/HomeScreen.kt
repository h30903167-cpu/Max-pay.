package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.OrderHistoryEntity
import com.example.data.local.UpiAccountEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.NewsArticle
import com.example.data.repository.MaxPayRepository
import com.example.ui.components.RecentTransactionsPreviewCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MaxBgDark
import com.example.ui.theme.MaxBluePrimary
import com.example.ui.theme.MaxBorderDark
import com.example.ui.theme.MaxCardGoldDivider
import com.example.ui.theme.MaxCardGoldSubText
import com.example.ui.theme.MaxCardGoldText
import com.example.ui.theme.MaxCyanAccent
import com.example.ui.theme.MaxDividerDark
import com.example.ui.theme.MaxGoldText
import com.example.ui.theme.MaxSuccessBg
import com.example.ui.theme.MaxSuccessGreen
import com.example.ui.theme.MaxSurfaceDark
import com.example.ui.theme.MaxSurfaceElevated
import com.example.ui.theme.MaxTextMuted
import com.example.ui.theme.MaxTextPrimary
import com.example.ui.theme.MaxTextSecondary
import java.util.Locale

@Composable
fun HomeScreen(
    user: UserAccountEntity,
    upiAccounts: List<UpiAccountEntity>,
    orderHistory: List<OrderHistoryEntity>,
    onGoBuy: () -> Unit,
    onGoBuyHistory: () -> Unit,
    onGoSellHistory: () -> Unit,
    onGoLinkUpi: () -> Unit,
    onToggleAutoSelling: (Boolean) -> Unit,
    onCreateSellOrder: (Double, UpiAccountEntity, () -> Unit) -> Unit,
    onUpdateOrderSize: (Int, Int, () -> Unit) -> Unit,
    onOpenEventCenter: () -> Unit,
    onOpenTransactionHistory: () -> Unit
) {
    var selectedArticle by remember { mutableStateOf<NewsArticle?>(null) }
    var showAllNews by remember { mutableStateOf(false) }
    var showNightInfo by remember { mutableStateOf(false) }
    var showSellDialog by remember { mutableStateOf(false) }
    var showOrderSizeDialog by remember { mutableStateOf(false) }
    var bannerIndex by remember { mutableIntStateOf(0) }

    val bannerHeadlines = listOf(
        "MaxPay UPI Native Engine • Live Orders" to "Buy Orders ₹500 to ₹5,000 • 3.5% Base Reward",
        "Invite Friends → +300 IToken Reward" to "Share Team Link + Earn 0.3% Level-1 Commission",
        "Buy ₹5,000 → +210 Bonus IToken" to "Direct 4.2% Yield + Milestone Rewards"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Fresh Neo-Fintech Brand & Instant Workspace Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_maxpay_icon),
                        contentDescription = "MaxPay Logo",
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, MaxBluePrimary.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "MaxPay",
                                color = MaxTextPrimary,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.4).sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = Color(0x220091FF),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "PRO",
                                    color = MaxCyanAccent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Agent ID ${user.agentId}",
                            color = MaxTextSecondary,
                            fontSize = 11.sp,
                            fontFamily = JetBrainsMonoFamily
                        )
                    }
                }

                Surface(
                    color = MaxSuccessBg,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.border(1.dp, MaxSuccessGreen.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(MaxSuccessGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LIVE READY",
                            color = MaxSuccessGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 2. Modernized Hero Promo Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, MaxBorderDark, RoundedCornerShape(18.dp))
                    .clickable { bannerIndex = (bannerIndex + 1) % bannerHeadlines.size }
                    .testTag("home_promo_banner")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_home_banner),
                    contentDescription = "MaxPay UPI Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xE6051636), Color(0x88072659), Color(0x22000000))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = Color(0xAA0B2E6B),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.border(1.dp, Color(0x4438BDF8), RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = "NEXT-GEN UPI AGENT HUB",
                            color = MaxCyanAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }

                    Column(modifier = Modifier.fillMaxWidth(0.76f)) {
                        Text(
                            text = bannerHeadlines[bannerIndex].first,
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = bannerHeadlines[bannerIndex].second,
                            color = Color(0xFFDBEAFE),
                            fontSize = 12.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        bannerHeadlines.indices.forEach { idx ->
                            Box(
                                modifier = Modifier
                                    .padding(end = 5.dp)
                                    .size(width = if (idx == bannerIndex) 20.dp else 7.dp, height = 4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (idx == bannerIndex) MaxCyanAccent else Color(0x66FFFFFF))
                            )
                        }
                    }
                }
            }
        }

        // 3. Redesigned Metallic Champagne IToken Card + Action Controls
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.2.dp, Color(0xFFE7D0A0), RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_gold_card_bg),
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IndianFlagBadge()
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "My IToken",
                                color = MaxCardGoldText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            color = Color(0x28664512),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "1 Rs = 1 IToken • USDT ≈ 108.2",
                                color = MaxCardGoldText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Available Balance", color = MaxCardGoldSubText, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            Text(
                                text = String.format(Locale.US, "%.2f", user.itokenBalance),
                                color = MaxCardGoldText,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFamily,
                                modifier = Modifier.testTag("home_itoken_balance")
                            )
                        }

                        Button(
                            onClick = onGoBuy,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A1628)),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                            modifier = Modifier.testTag("home_buy_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CurrencyRupee,
                                contentDescription = null,
                                tint = MaxCyanAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Buy Now",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaxCardGoldDivider)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Today Profit", color = MaxCardGoldSubText, fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "+${String.format(Locale.US, "%.2f", user.todayProfit)}",
                                color = MaxCardGoldText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFamily
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Base Reward", color = MaxCardGoldSubText, fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${user.rewardRate}%",
                                color = MaxCardGoldText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFamily
                            )
                        }
                        OutlinedButton(
                            onClick = onGoBuyHistory,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaxCardGoldSubText),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("home_buy_history_button")
                        ) {
                            Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = MaxCardGoldText, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Buy History", color = MaxCardGoldText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaxCardGoldDivider)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Compact 4-action quick controls + Sell History
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GoldActionChip(
                            icon = Icons.Default.Bolt,
                            label = "Sell Faster",
                            onClick = { showSellDialog = true },
                            modifier = Modifier.weight(1f).testTag("home_sell_faster_button")
                        )
                        GoldActionChip(
                            icon = Icons.Default.Link,
                            label = "Link UPI",
                            onClick = onGoLinkUpi,
                            modifier = Modifier.weight(1f).testTag("home_link_upi_button")
                        )
                        GoldActionChip(
                            icon = Icons.Default.Tune,
                            label = "Sell Set",
                            onClick = { showOrderSizeDialog = true },
                            modifier = Modifier.weight(1f).testTag("home_sell_set_button")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = { onToggleAutoSelling(!user.autoSelling) },
                            color = if (user.autoSelling) Color(0xFF14532D) else Color(0x28664512),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("home_auto_selling_toggle")
                        ) {
                            Text(
                                text = if (user.autoSelling) "Auto Selling: ON" else "Auto Selling: OFF",
                                color = if (user.autoSelling) Color(0xFF86EFAC) else MaxCardGoldText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }

                        OutlinedButton(
                            onClick = onGoSellHistory,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaxCardGoldSubText),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("home_sell_history_button")
                        ) {
                            Icon(Icons.Default.History, contentDescription = null, tint = MaxCardGoldText, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Sell History", color = MaxCardGoldText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    val pendingAutoSells = remember(orderHistory) {
                        orderHistory.filter {
                            it.orderType == "SELL_UPI" && it.status == MaxPayRepository.STATUS_PENDING_AUTO_SELL
                        }
                    }
                    var tickerNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
                    LaunchedEffect(pendingAutoSells.size) {
                        while (pendingAutoSells.isNotEmpty()) {
                            tickerNowMs = System.currentTimeMillis()
                            delay(1000L)
                        }
                    }
                    val nextPendingSell = pendingAutoSells.minByOrNull { it.createdAt }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = Color(0x22664512),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = "12-hour Auto Sell",
                                tint = MaxCardGoldText,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (nextPendingSell != null) {
                                    "Auto selling ₹${nextPendingSell.priceInr.toInt()} in ${MaxPayRepository.formatRemainingAutoSell(nextPendingSell.createdAt, tickerNowMs)} (within 12h)"
                                } else {
                                    "Auto Sell Notice: Orders automatically sell within 12 hours."
                                },
                                color = MaxCardGoldText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 4. ₹5,000 Milestone Bonus Tracker directly on Home
        item {
            val cycleBuy = user.todayDirectBuy % 5000.0
            val progress = (cycleBuy / 5000.0).toFloat().coerceIn(0f, 1f)
            val unlocked = (user.todayDirectBuy / 5000.0).toInt()
            Surface(
                onClick = onGoBuy,
                color = MaxSurfaceDark,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaxDividerDark, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = MaxGoldText, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "₹5,000 Buy → +210 Bonus IToken",
                                color = MaxTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = if (unlocked > 0) "x$unlocked Unlocked" else "₹${cycleBuy.toInt()} / ₹5K",
                            color = MaxGoldText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFamily
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MaxGoldText,
                        trackColor = MaxSurfaceElevated
                    )
                }
            }
        }

        // 5. Notice Bar
        item {
            Surface(
                onClick = { showNightInfo = true },
                color = MaxSurfaceDark,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaxDividerDark, RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Announcement",
                        tint = MaxCyanAccent,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Orders ₹500–₹5,000 at 3.5%+ Reward • +210 Bonus at ₹5,000",
                        color = MaxTextPrimary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Notice Info",
                        tint = MaxTextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // 6. Recent Transactions Preview Card
        item {
            RecentTransactionsPreviewCard(
                transactions = orderHistory,
                onViewAll = onOpenTransactionHistory
            )
        }

        // 7. News & Insights
        item {
            Surface(
                color = MaxSurfaceDark,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaxDividerDark, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Updates & Guides",
                            color = MaxTextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { showAllNews = true }
                                .padding(vertical = 4.dp)
                        ) {
                            Text("All", color = MaxCyanAccent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "More News",
                                tint = MaxCyanAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    MaxPayRepository.newsArticles.forEachIndexed { idx, article ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedArticle = article }
                                .padding(vertical = 11.dp)
                                .testTag("news_item_${article.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = article.title,
                                    color = MaxTextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = article.date,
                                    color = MaxTextMuted,
                                    fontSize = 11.sp,
                                    fontFamily = JetBrainsMonoFamily
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = MaxSurfaceElevated,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = article.category,
                                    color = MaxCyanAccent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (idx < MaxPayRepository.newsArticles.lastIndex) {
                            HorizontalDivider(color = MaxDividerDark)
                        }
                    }
                }
            }
        }
    }

    selectedArticle?.let { article ->
        AlertDialog(
            onDismissRequest = { selectedArticle = null },
            containerColor = MaxSurfaceElevated,
            title = {
                Column {
                    Text(article.category.uppercase(), color = MaxBluePrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(article.title, color = MaxTextPrimary, fontSize = 18.sp)
                }
            },
            text = {
                Column {
                    Text(article.date, color = MaxTextMuted, fontSize = 12.sp, fontFamily = JetBrainsMonoFamily)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(article.content, color = MaxTextSecondary, fontSize = 14.sp, lineHeight = 21.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedArticle = null }) {
                    Text("Close", color = MaxBluePrimary)
                }
            }
        )
    }

    if (showAllNews) {
        AlertDialog(
            onDismissRequest = { showAllNews = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("MaxPay Bulletins & Events", color = MaxTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    MaxPayRepository.newsArticles.forEach { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showAllNews = false
                                    selectedArticle = item
                                }
                        ) {
                            Text(item.title, color = MaxTextPrimary, fontWeight = FontWeight.SemiBold)
                            Text(item.summary, color = MaxTextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showAllNews = false
                    onOpenEventCenter()
                }) {
                    Text("Event Center", color = MaxBluePrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAllNews = false }) {
                    Text("Close", color = MaxTextSecondary)
                }
            }
        )
    }

    if (showNightInfo) {
        AlertDialog(
            onDismissRequest = { showNightInfo = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("Live Order Rates & ₹5,000 Bonus", color = MaxTextPrimary) },
            text = {
                Text(
                    "Buy orders are available from ₹500 up to ₹5,000 at a 3.5% base reward rate. " +
                        "Orders ₹5,000+ earn 210+ IToken directly, and every ₹5,000 cumulative Buy automatically unlocks an extra +210 Milestone Bonus IToken!",
                    color = MaxTextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showNightInfo = false }) {
                    Text("Got it", color = MaxBluePrimary)
                }
            }
        )
    }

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
}

@Composable
private fun GoldActionChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = Color(0x28664512),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaxCardGoldText, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = MaxCardGoldText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun IndianFlagBadge() {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .border(1.dp, Color(0x44000000), CircleShape)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color(0xFFFF9933)))
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF000080))
                )
            }
            Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color(0xFF138808)))
        }
    }
}

@Composable
fun SellItokenDialog(
    user: UserAccountEntity,
    upiAccounts: List<UpiAccountEntity>,
    onDismiss: () -> Unit,
    onLinkUpi: () -> Unit,
    onConfirmSell: (Double, UpiAccountEntity) -> Unit
) {
    val activeUpis = upiAccounts.filter { it.isActive }
    var selectedUpi by remember { mutableStateOf(activeUpis.firstOrNull { it.mode == "SELL" } ?: activeUpis.firstOrNull()) }
    var amountText by remember { mutableStateOf("100") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaxSurfaceElevated,
        title = { Text("Sell Faster (IToken → INR)", color = MaxTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Available: ${String.format(Locale.US, "%.2f", user.itokenBalance)} IToken",
                    color = MaxBluePrimary,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 13.sp
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("IToken Amount (Min 50)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (activeUpis.isEmpty()) {
                    Text(
                        text = "No active UPI linked. Link a UPI account first.",
                        color = Color(0xFFFF6B6B),
                        fontSize = 13.sp
                    )
                } else {
                    Text("Receive via UPI:", color = MaxTextSecondary, fontSize = 12.sp)
                    activeUpis.forEach { acc ->
                        val isSel = selectedUpi?.id == acc.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) Color(0x18007AFF) else MaxSurfaceDark)
                                .border(1.dp, if (isSel) MaxBluePrimary else MaxBorderDark, RoundedCornerShape(8.dp))
                                .clickable { selectedUpi = acc }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(acc.partnerName, color = MaxTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(acc.upiId, color = MaxTextSecondary, fontSize = 12.sp, fontFamily = JetBrainsMonoFamily)
                            }
                            if (isSel) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaxSuccessGreen, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                Surface(
                    color = Color(0xFFF0F7FF),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaxBluePrimary.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaxBluePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Automatic Sell: Your order will automatically sell & settle to your UPI within 12 hours (+1.5% bonus).",
                            color = MaxBluePrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (activeUpis.isEmpty()) {
                TextButton(onClick = onLinkUpi) {
                    Text("Link UPI", color = MaxBluePrimary)
                }
            } else {
                TextButton(onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    val upi = selectedUpi
                    if (upi != null) onConfirmSell(amt, upi)
                }) {
                    Text("Sell Now (12h)", color = MaxBluePrimary)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaxTextSecondary)
            }
        }
    )
}

@Composable
fun OrderSizeDialog(
    currentMin: Int,
    currentMax: Int,
    onDismiss: () -> Unit,
    onSave: (Int, Int) -> Unit
) {
    var minText by remember { mutableStateOf(currentMin.toString()) }
    var maxText by remember { mutableStateOf(currentMax.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaxSurfaceElevated,
        title = { Text("Set Order Size Range", color = MaxTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = minText,
                    onValueChange = { minText = it.filter { c -> c.isDigit() } },
                    label = { Text("Min Amount (₹)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = maxText,
                    onValueChange = { maxText = it.filter { c -> c.isDigit() } },
                    label = { Text("Max Amount (₹)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(minText.toIntOrNull() ?: 100, maxText.toIntOrNull() ?: 10000)
            }) {
                Text("Save", color = MaxBluePrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaxTextSecondary)
            }
        }
    )
}
