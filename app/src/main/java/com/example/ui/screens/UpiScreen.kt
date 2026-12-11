package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UpiAccountEntity
import com.example.data.model.KycPartner
import com.example.data.repository.MaxPayRepository
import com.example.ui.components.MaxPayTopBar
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
import com.example.ui.theme.MaxWarningRed

@Composable
fun UpiScreen(
    upiAccounts: List<UpiAccountEntity>,
    onOpenTutorial: () -> Unit,
    onOpenLinkNewUpi: () -> Unit,
    onToggleUpiActive: (UpiAccountEntity) -> Unit,
    onActivateAllUpi: () -> Unit,
    onDeleteUpi: (UpiAccountEntity) -> Unit
) {
    var selectedModeIndex by remember { mutableIntStateOf(0) } // 0 = Buy, 1 = Sell
    var operateTarget by remember { mutableStateOf<UpiAccountEntity?>(null) }
    var detailsTarget by remember { mutableStateOf<UpiAccountEntity?>(null) }

    val modeFilter = if (selectedModeIndex == 0) "BUY" else "SELL"
    val filteredAccounts = upiAccounts.filter { it.mode == modeFilter }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
    ) {
        MaxPayTopBar(
            title = "UPI",
            trailing = {
                TextButton(
                    onClick = onActivateAllUpi,
                    modifier = Modifier.testTag("activate_all_upi_button")
                ) {
                    Text(
                        text = "Activate All",
                        color = MaxSuccessGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Action header card with live active channel count
            item {
                val activeCount = upiAccounts.count { it.isActive }
                Surface(
                    color = MaxSurfaceDark,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaxDividerDark, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "UPI Channels ($activeCount/${upiAccounts.size} Active)",
                                color = MaxTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = MaxSuccessBg,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "10 KYC PARTNERS READY",
                                    color = MaxSuccessGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Changed your UPI ID? Please relink right away.",
                            color = MaxWarningRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onOpenTutorial,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("upi_tutorial_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaxSurfaceElevated)
                            ) {
                                Text("UPI Tutorial", color = MaxBluePrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = onOpenLinkNewUpi,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("link_new_upi_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary)
                            ) {
                                Text("Link New UPI", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Modern Segmented Buy | Sell Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaxSurfaceDark)
                        .border(1.dp, MaxDividerDark, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Buy", "Sell").forEachIndexed { idx, label ->
                        val active = selectedModeIndex == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (active) MaxBluePrimary else Color.Transparent)
                                .clickable { selectedModeIndex = idx }
                                .testTag("upi_mode_${label.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else MaxTextSecondary,
                                fontSize = 14.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            if (filteredAccounts.isEmpty()) {
                item {
                    Surface(
                        color = MaxSurfaceDark,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaxDividerDark, RoundedCornerShape(12.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No ${if (selectedModeIndex == 0) "Buy" else "Sell"} UPI IDs linked yet",
                                color = MaxTextSecondary,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            TextButton(onClick = onOpenLinkNewUpi) {
                                Text("Link New UPI", color = MaxBluePrimary)
                            }
                        }
                    }
                }
            } else {
                items(filteredAccounts, key = { it.id }) { account ->
                    UpiAccountCard(
                        account = account,
                        onOperate = { operateTarget = account },
                        onDetails = { detailsTarget = account }
                    )
                }
            }
        }
    }

    operateTarget?.let { acc ->
        AlertDialog(
            onDismissRequest = { operateTarget = null },
            containerColor = MaxSurfaceElevated,
            title = { Text("Operate ${acc.partnerName} UPI", color = MaxTextPrimary) },
            text = {
                Text(
                    text = "Manage ${acc.upiId} (${acc.mode} mode). Pause receiving orders or remove this UPI handle.",
                    color = MaxTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onToggleUpiActive(acc)
                        operateTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary)
                ) {
                    Text(if (acc.isActive) "Pause UPI" else "Activate UPI", color = Color.White)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        onDeleteUpi(acc)
                        operateTarget = null
                    }) {
                        Text("Unlink", color = MaxPriceRed)
                    }
                    TextButton(onClick = { operateTarget = null }) {
                        Text("Close", color = MaxTextSecondary)
                    }
                }
            }
        )
    }

    detailsTarget?.let { acc ->
        AlertDialog(
            onDismissRequest = { detailsTarget = null },
            containerColor = MaxSurfaceElevated,
            title = { Text("${acc.partnerName} UPI Details", color = MaxTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DetailLine("UPI ID", acc.upiId)
                    DetailLine("Mode", acc.mode)
                    DetailLine("Status", if (acc.isActive) "Active" else "Paused")
                    DetailLine("Daily Limit", "₹ ${acc.dailyLimit}")
                    DetailLine("Used Today", "₹ ${acc.usedToday.toInt()}")
                }
            },
            confirmButton = {
                TextButton(onClick = { detailsTarget = null }) {
                    Text("Close", color = MaxBluePrimary)
                }
            }
        )
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaxTextSecondary, fontSize = 13.sp)
        Text(value, color = MaxTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = JetBrainsMonoFamily)
    }
}

@Composable
private fun UpiAccountCard(
    account: UpiAccountEntity,
    onOperate: () -> Unit,
    onDetails: () -> Unit
) {
    Surface(
        color = MaxSurfaceDark,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaxDividerDark, RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PartnerBadgeIcon(account.partnerName, sizeDp = 36)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = account.partnerName,
                                color = MaxTextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = account.maskedPhone,
                                color = MaxTextSecondary,
                                fontSize = 15.sp,
                                fontFamily = JetBrainsMonoFamily
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = account.upiId,
                            color = MaxTextSecondary,
                            fontSize = 14.sp,
                            fontFamily = JetBrainsMonoFamily
                        )
                    }
                }

                Surface(
                    color = if (account.isActive) MaxSuccessBg else Color(0xFFFEF3C7),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (account.isActive) "Active" else "Paused",
                        color = if (account.isActive) MaxSuccessGreen else MaxGoldText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOperate,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("upi_operate_${account.id}"),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaxBorderDark)
                ) {
                    Text("Operate", color = MaxTextPrimary, fontSize = 14.sp)
                }
                OutlinedButton(
                    onClick = onDetails,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("upi_details_${account.id}"),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaxBorderDark)
                ) {
                    Text("Details", color = MaxBluePrimary, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun PartnerBadgeIcon(partnerName: String, sizeDp: Int = 34) {
    val bgColor = when {
        partnerName.contains("Amazon", true) -> Color(0xFFEBD1A7)
        partnerName.contains("Phonepe", true) -> Color(0xFFF3E8FF)
        partnerName.contains("Mobikwik", true) -> Color(0xFFDBEAFE)
        partnerName.contains("Paytm", true) -> Color(0xFF002970)
        partnerName.contains("Freecharge", true) -> Color(0xFF2B1B12)
        partnerName.contains("Airtel", true) -> Color(0xFF3F0E0E)
        partnerName.contains("Google", true) -> Color(0xFF0E2A47)
        partnerName.contains("BHIM", true) -> Color(0xFF0B3B36)
        else -> MaxSurfaceElevated
    }
    val textColor = when {
        partnerName.contains("Amazon", true) -> Color(0xFF1F2937)
        partnerName.contains("Phonepe", true) -> Color(0xFF6739B7)
        partnerName.contains("Mobikwik", true) -> Color(0xFF1D4ED8)
        partnerName.contains("Paytm", true) -> Color(0xFF38BDF8)
        partnerName.contains("Freecharge", true) -> Color(0xFFF97316)
        partnerName.contains("Airtel", true) -> Color(0xFFEF4444)
        partnerName.contains("Google", true) -> Color(0xFF60A5FA)
        partnerName.contains("BHIM", true) -> Color(0xFF2DD4BF)
        else -> MaxTextPrimary
    }
    val glyph = when {
        partnerName.contains("Amazon", true) -> "a"
        partnerName.contains("Phonepe", true) -> "पे"
        partnerName.contains("Mobikwik", true) -> "M"
        partnerName.contains("Paytm", true) -> "P"
        partnerName.contains("Freecharge", true) -> "f"
        partnerName.contains("Airtel", true) -> "A"
        partnerName.contains("Google", true) -> "G"
        partnerName.contains("BHIM", true) -> "B"
        else -> partnerName.take(1)
    }

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = glyph,
            color = textColor,
            fontSize = (sizeDp * 0.45).sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinkNewUpiScreen(
    userPhone: String,
    onBack: () -> Unit,
    onLinkUpi: (partnerName: String, upiId: String, mode: String, onSuccess: () -> Unit) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var selectedPartner by remember { mutableStateOf<KycPartner?>(null) }
    var showPartnerSheet by remember { mutableStateOf(false) }
    var upiIdInput by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf("BUY") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
            .navigationBarsPadding()
    ) {
        MaxPayTopBar(
            title = "Link New UPI",
            showBack = true,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Partner selector row matching Screenshot 6
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clickable { showPartnerSheet = true }
                    .testTag("select_kyc_partner_row"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Partner",
                    color = MaxTextSecondary,
                    fontSize = 15.sp,
                    modifier = Modifier.width(88.dp)
                )
                Text(
                    text = selectedPartner?.name ?: "select the kyc partner",
                    color = if (selectedPartner != null) MaxTextPrimary else MaxTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Choose partner",
                    tint = MaxTextSecondary
                )
            }
            HorizontalDivider(color = MaxDividerDark)

            if (selectedPartner != null) {
                Spacer(modifier = Modifier.height(18.dp))
                OutlinedTextField(
                    value = upiIdInput,
                    onValueChange = { upiIdInput = it },
                    label = { Text("Enter ${selectedPartner!!.name} UPI ID") },
                    placeholder = { Text("${userPhone}${selectedPartner!!.upiHandleSuffix}") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_upi_id_input")
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text("Account Purpose", color = MaxTextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("BUY", "SELL").forEach { mode ->
                        val active = selectedMode == mode
                        Surface(
                            onClick = { selectedMode = mode },
                            color = if (active) Color(0x220B84FF) else MaxSurfaceDark,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, if (active) MaxBluePrimary else MaxBorderDark, RoundedCornerShape(8.dp))
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$mode Mode",
                                    color = if (active) MaxBluePrimary else MaxTextSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        onLinkUpi(selectedPartner!!.name, upiIdInput, selectedMode, onBack)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirm_link_upi_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary)
                ) {
                    Text("Link UPI Account", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showPartnerSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPartnerSheet = false },
            sheetState = sheetState,
            containerColor = MaxBgDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Text(
                    text = "Choose a link authorization partner",
                    color = MaxTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
                HorizontalDivider(color = MaxDividerDark)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(460.dp)
                ) {
                    items(MaxPayRepository.kycPartners, key = { it.id }) { partner ->
                        val isSelected = selectedPartner?.id == partner.id
                        PartnerRowItem(
                            partner = partner,
                            isSelected = isSelected,
                            onSelect = {
                                if (partner.isAvailable) {
                                    selectedPartner = partner
                                    upiIdInput = "$userPhone${partner.upiHandleSuffix}"
                                    showPartnerSheet = false
                                } else {
                                    onShowMessage("${partner.name} channel is currently in maintenance. Select Mobikwik, Phonepe, Airtel, or Amazon Pay.")
                                }
                            }
                        )
                        HorizontalDivider(color = MaxDividerDark)
                    }
                }
            }
        }
    }
}

@Composable
private fun PartnerRowItem(
    partner: KycPartner,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val contentAlpha = if (partner.isAvailable) 1f else 0.45f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("kyc_partner_${partner.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PartnerBadgeIcon(partner.name, sizeDp = 34)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = partner.name,
                    color = MaxTextPrimary.copy(alpha = contentAlpha),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium
                )
                if (partner.tag != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = MaxSuccessBg,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = partner.tag,
                            color = MaxSuccessGreen,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            if (partner.stars > 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = partner.subtitle,
                        color = if (partner.isAvailable) MaxGoldText else MaxGoldText.copy(alpha = 0.55f),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    repeat(partner.stars) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (partner.isAvailable) MaxGoldText else MaxGoldText.copy(alpha = 0.55f),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            } else {
                Text(
                    text = partner.subtitle,
                    color = MaxTextMuted.copy(alpha = contentAlpha),
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Button(
            onClick = onSelect,
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (partner.isAvailable) MaxBluePrimary else Color(0xFFE2E8F0)
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            modifier = Modifier.height(34.dp)
        ) {
            Text(
                text = if (isSelected) "Selected" else if (partner.isAvailable) "Select" else "Download",
                color = if (partner.isAvailable) Color.White else MaxTextMuted,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        if (!partner.isAvailable) {
            Icon(
                imageVector = Icons.Default.Block,
                contentDescription = "Unavailable",
                tint = MaxTextSecondary,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) MaxBluePrimary else Color.Transparent)
                    .border(
                        1.5.dp,
                        if (isSelected) MaxBluePrimary else MaxTextSecondary,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}
