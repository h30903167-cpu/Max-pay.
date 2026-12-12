package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserAccountEntity
import com.example.ui.components.MaxPayTopBar
import com.example.ui.components.UserAvatarBadge
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MaxBgDark
import com.example.ui.theme.MaxBluePrimary
import com.example.ui.theme.MaxDividerDark
import com.example.ui.theme.MaxGoldText
import com.example.ui.theme.MaxOrangeAccent
import com.example.ui.theme.MaxPriceRed
import com.example.ui.theme.MaxSurfaceDark
import com.example.ui.theme.MaxSurfaceElevated
import com.example.ui.theme.MaxTextMuted
import com.example.ui.theme.MaxTextPrimary
import com.example.ui.theme.MaxTextSecondary
import java.util.Locale

private const val APP_INVITE_URL =
    "https://github.com/h30903167-cpu/Max-pay./releases/download/v1.0-build.6/MaxPay-v1.0-build6.apk"

@Composable
fun TeamScreen(
    user: UserAccountEntity,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var hideLink by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var showRewardTierDialog by remember { mutableStateOf(false) }

    val inviteUrl = "https://maxpay.app/#/rs/${user.inviteCodeSelf}"
    val taskGoal = 500.0
    val taskRatio = (user.todayCommission / taskGoal).toFloat().coerceIn(0f, 1f)
    val taskPercent = (taskRatio * 100).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
    ) {
        MaxPayTopBar(title = "Team")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp)
        ) {
            item {
                Surface(
                    color = MaxSurfaceDark,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaxDividerDark, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatarBadge(sizeDp = 50)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Reward Rate ${user.rewardRate}%",
                                color = MaxTextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "ID: ${user.agentId} • Code: ${user.inviteCodeSelf}",
                                color = MaxTextSecondary,
                                fontSize = 12.sp,
                                fontFamily = JetBrainsMonoFamily
                            )
                        }
                        Surface(
                            color = Color(0x220091FF),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "TEAM HUB",
                                color = MaxBluePrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            item {
                TeamMetricRow("Team Count", "${user.teamCount}", showArrow = true) {
                    onShowMessage("Share your invite code ${user.inviteCodeSelf} below to grow your team.")
                }
                TeamMetricRow("Total Commission", String.format(Locale.US, "%.2f", user.totalCommission), showArrow = false)
                TeamMetricRow("My Total Profit", String.format(Locale.US, "%.2f", user.totalProfit), showArrow = true) {
                    onShowMessage("Lifetime IToken rewards earned: ${String.format(Locale.US, "%.2f", user.totalProfit)}")
                }
                TeamMetricRow("Today Direct Buy", String.format(Locale.US, "%.2f", user.todayDirectBuy), showArrow = false)
                TeamMetricRow("Today Direct USDT", String.format(Locale.US, "%.2f", user.todayDirectUsdt), showArrow = false)
                TeamMetricRow("Invite Friends Reward", "+300 IToken", showArrow = true) {
                    showRewardTierDialog = true
                }
                TeamMetricRow("Yesterday Team Commission", String.format(Locale.US, "%.2f", user.yesterdayCommission), showArrow = true) {
                    onShowMessage("Yesterday's settled team commission: ${String.format(Locale.US, "%.2f", user.yesterdayCommission)}")
                }
            }

            item {
                Column(modifier = Modifier.padding(vertical = 14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Today Team Commission", color = MaxTextPrimary, fontSize = 15.sp)
                        Text(
                            text = String.format(Locale.US, "%.2f", user.todayCommission),
                            color = MaxOrangeAccent,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = JetBrainsMonoFamily
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { taskRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = MaxBluePrimary,
                        trackColor = MaxDividerDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("0", color = MaxTextSecondary, fontSize = 12.sp, fontFamily = JetBrainsMonoFamily)
                        Text("Daily Commission Tasks $taskPercent%", color = MaxTextSecondary, fontSize = 12.sp)
                        Text("500", color = MaxTextSecondary, fontSize = 12.sp, fontFamily = JetBrainsMonoFamily)
                    }
                }
                HorizontalDivider(color = MaxDividerDark)
            }

            // Invitation Link & Code Box
            item {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(0xFFEFF6FF),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .width(40.dp)
                            .height(132.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = MaxBluePrimary, modifier = Modifier.size(18.dp))
                            Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = MaxBluePrimary, modifier = Modifier.size(14.dp))
                            Icon(Icons.Default.Group, contentDescription = null, tint = MaxBluePrimary, modifier = Modifier.size(18.dp))
                            Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = MaxBluePrimary, modifier = Modifier.size(14.dp))
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Invite Code: ${user.inviteCodeSelf}",
                                color = MaxTextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFamily
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (hideLink) "Show" else "Hide",
                                color = MaxBluePrimary,
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .clickable { hideLink = !hideLink }
                                    .padding(4.dp)
                                    .testTag("toggle_invite_link")
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = { showQrDialog = true },
                                modifier = Modifier.testTag("invite_qr_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCode2,
                                    contentDescription = "Show QR Code",
                                    tint = MaxPriceRed,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (hideLink) "https://maxpay.app/#/rs/********" else inviteUrl,
                                color = MaxTextSecondary,
                                fontSize = 12.sp,
                                fontFamily = JetBrainsMonoFamily,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cb.setPrimaryClip(ClipData.newPlainText("MaxPay Invite Code", user.inviteCodeSelf))
                                    onShowMessage("Invite code ${user.inviteCodeSelf} copied!")
                                },
                                modifier = Modifier.testTag("copy_invite_link_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy invite code",
                                    tint = MaxBluePrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Invite Reward: +300 IToken • Level 1 = Buy * 0.3%",
                            color = MaxOrangeAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        TextButton(
                            onClick = {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(APP_INVITE_URL)))
                                } catch (_: ActivityNotFoundException) {
                                    onShowMessage("Unable to open app invite link.")
                                }
                            },
                            modifier = Modifier.testTag("app_invite_link_button")
                        ) {
                            Text("Invite Link 🔗", color = MaxBluePrimary)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(color = MaxDividerDark)
            }
        }
    }

    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("MaxPay Invite QR Code", color = MaxTextPrimary) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .size(180.dp)
                            .border(1.dp, MaxDividerDark, RoundedCornerShape(12.dp))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                            val grid = 11
                            val cell = size.width / grid
                            val seed = user.inviteCodeSelf.hashCode()
                            for (r in 0 until grid) {
                                for (c in 0 until grid) {
                                    val isFinder = (r < 3 && c < 3) || (r < 3 && c >= grid - 3) || (r >= grid - 3 && c < 3)
                                    val filled = isFinder || ((r * 31 + c * 17 + seed) % 3 == 0)
                                    if (filled) {
                                        drawRect(
                                            color = Color(0xFF0E1014),
                                            topLeft = Offset(c * cell, r * cell),
                                            size = Size(cell * 0.9f, cell * 0.9f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Invite Code: ${user.inviteCodeSelf}", color = MaxBluePrimary, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFamily)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(inviteUrl, color = MaxTextSecondary, fontSize = 11.sp, fontFamily = JetBrainsMonoFamily)
                }
            },
            confirmButton = {
                TextButton(onClick = { showQrDialog = false }) {
                    Text("Done", color = MaxBluePrimary)
                }
            }
        )
    }

    if (showRewardTierDialog) {
        AlertDialog(
            onDismissRequest = { showRewardTierDialog = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("Invite Friends Reward (+300)", color = MaxTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "• Direct Friend Invite Bonus: +300 IToken per friend!",
                        color = MaxGoldText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("• Level 1 Direct Agent: 0.3% of every Buy order", color = MaxTextSecondary, fontSize = 14.sp)
                    Text("• Level 2 Sub-Agent: 0.1% of every Buy order", color = MaxTextSecondary, fontSize = 14.sp)
                    Text("• Daily 500 Commission Milestone: +25 IToken Bonus", color = MaxOrangeAccent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            },
            confirmButton = {
                TextButton(onClick = { showRewardTierDialog = false }) {
                    Text("Close", color = MaxBluePrimary)
                }
            }
        )
    }
}

@Composable
private fun TeamMetricRow(
    label: String,
    value: String,
    showArrow: Boolean,
    onClick: () -> Unit = {}
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = showArrow, onClick = onClick)
                .padding(vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = MaxTextPrimary,
                fontSize = 15.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = value,
                color = MaxBluePrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = JetBrainsMonoFamily
            )
            if (showArrow) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaxTextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        HorizontalDivider(color = MaxDividerDark)
    }
}
