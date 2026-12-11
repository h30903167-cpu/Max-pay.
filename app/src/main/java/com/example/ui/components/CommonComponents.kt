package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.MaxBgDark
import com.example.ui.theme.MaxBluePrimary
import com.example.ui.theme.MaxBorderDark
import com.example.ui.theme.MaxCyanAccent
import com.example.ui.theme.MaxDividerDark
import com.example.ui.theme.MaxSurfaceDark
import com.example.ui.theme.MaxTextMuted
import com.example.ui.theme.MaxTextPrimary

@Composable
fun MaxPayTopBar(
    title: String,
    showBack: Boolean = false,
    onBack: () -> Unit = {},
    trailing: @Composable () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.White, Color(0xFFF8FAFC))
                )
            )
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 8.dp)
        ) {
            if (showBack) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .minimumInteractiveComponentSize()
                        .testTag("topbar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Back",
                        tint = MaxTextPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Text(
                text = title,
                color = MaxTextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                modifier = Modifier.align(Alignment.Center)
            )
            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                trailing()
            }
        }
        HorizontalDivider(color = MaxDividerDark, thickness = 0.8.dp)
    }
}

@Composable
fun UserAvatarBadge(sizeDp: Int = 52) {
    Image(
        painter = painterResource(id = R.drawable.img_user_avatar),
        contentDescription = "Agent Avatar",
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .border(1.5.dp, MaxBluePrimary.copy(alpha = 0.65f), CircleShape),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun FloatingSupportButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .size(52.dp)
            .shadow(12.dp, CircleShape, ambientColor = MaxBluePrimary, spotColor = MaxCyanAccent)
            .border(1.dp, Color(0x55FFFFFF), CircleShape)
            .testTag("floating_support_button"),
        shape = CircleShape,
        color = Color.Transparent
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(MaxCyanAccent, MaxBluePrimary)
                    )
                )
        ) {
            Icon(
                imageVector = Icons.Default.HeadsetMic,
                contentDescription = "Customer Service",
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

enum class MainTab(val route: String, val label: String) {
    HOME("home", "Home"),
    BUY("buy", "Buy"),
    UPI("upi", "UPI"),
    TEAM("team", "Team"),
    MINE("mine", "Mine")
}

@Composable
fun MaxPayBottomBar(
    currentRoute: String,
    onSelectTab: (MainTab) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.White, Color(0xFFF8FAFC))
                )
            )
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = MaxDividerDark, thickness = 0.8.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route
                val tint by animateColorAsState(
                    targetValue = if (selected) MaxBluePrimary else MaxTextMuted,
                    animationSpec = tween(220),
                    label = "tab_tint"
                )
                val pillColor by animateColorAsState(
                    targetValue = if (selected) MaxBluePrimary.copy(alpha = 0.12f) else Color.Transparent,
                    animationSpec = tween(220),
                    label = "tab_pill"
                )
                val icon = when (tab) {
                    MainTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                    MainTab.BUY -> if (selected) Icons.Filled.ConfirmationNumber else Icons.Outlined.ConfirmationNumber
                    MainTab.UPI -> if (selected) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle
                    MainTab.TEAM -> if (selected) Icons.Filled.IosShare else Icons.Outlined.IosShare
                    MainTab.MINE -> if (selected) Icons.Filled.PersonOutline else Icons.Outlined.PersonOutline
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectTab(tab) }
                        .testTag("bottom_tab_${tab.route}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(48.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(pillColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = tab.label,
                        color = if (selected) MaxTextPrimary else MaxTextMuted,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}
