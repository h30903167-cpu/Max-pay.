package com.example.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MarketOrderEntity
import com.example.data.local.UpiAccountEntity
import com.example.data.repository.MaxPayRepository
import com.example.ui.components.FloatingSupportButton
import com.example.ui.components.MaxPayTopBar
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MaxBgDark
import com.example.ui.theme.MaxBluePrimary
import com.example.ui.theme.MaxBorderDark
import com.example.ui.theme.MaxCyanAccent
import com.example.ui.theme.MaxDividerDark
import com.example.ui.theme.MaxGoldText
import com.example.ui.theme.MaxPriceRed
import com.example.ui.theme.MaxSuccessGreen
import com.example.ui.theme.MaxSurfaceDark
import com.example.ui.theme.MaxSurfaceElevated
import com.example.ui.theme.MaxTextMuted
import com.example.ui.theme.MaxTextPrimary
import com.example.ui.theme.MaxTextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private enum class UpiPayOutcome {
    SUCCESS,
    FAILED,
    CANCELLED
}

private fun parseUpiPaymentResult(resultCode: Int, data: Intent?): UpiPayOutcome {
    val rawResponse = data?.getStringExtra("response")
        ?: data?.getStringExtra("Status")
        ?: ""
    val lower = rawResponse.lowercase(Locale.US)
    val statusToken = lower
        .split("&")
        .firstOrNull { it.startsWith("status=") }
        ?.substringAfter("status=")
        ?.trim()
        ?: lower.trim()

    return when {
        statusToken == "success" || lower.contains("status=success") -> UpiPayOutcome.SUCCESS
        statusToken == "failure" || statusToken == "failed" ||
            lower.contains("status=failure") || lower.contains("status=failed") -> UpiPayOutcome.FAILED
        resultCode == Activity.RESULT_OK && statusToken == "submitted" -> UpiPayOutcome.SUCCESS
        resultCode == Activity.RESULT_OK && rawResponse.isBlank() -> UpiPayOutcome.SUCCESS
        else -> UpiPayOutcome.CANCELLED
    }
}

@Composable
fun BuyDetailsScreen(
    order: MarketOrderEntity,
    registeredUpiId: String,
    upiAccounts: List<UpiAccountEntity>,
    onBack: () -> Unit,
    onOpenSupport: () -> Unit,
    onShowMessage: (String) -> Unit,
    onCompleteOrder: (bankLabel: String) -> Unit,
    onCancelOrder: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val banks = remember(order.priceInr) {
        MaxPayRepository.getBanksForOrderAmount(order.priceInr)
    }
    val initialBankIndex = remember(order.orderNo, banks) {
        kotlin.math.abs(order.orderNo.hashCode()) % banks.size
    }
    var selectedBankIndex by remember(order.orderNo, banks) { mutableIntStateOf(initialBankIndex) }
    val selectedBank = banks.getOrElse(selectedBankIndex) { banks.first() }

    val activeUpis = upiAccounts.filter { it.isActive }
    var selectedUpiIndex by remember { mutableIntStateOf(0) }
    val activeUpi = activeUpis.getOrNull(selectedUpiIndex)

    val displayRegisteredUpi = registeredUpiId.ifBlank { activeUpi?.upiId ?: "Not set" }
    val activeUpiLabel = when {
        registeredUpiId.isNotBlank() -> registeredUpiId
        activeUpi != null -> "${activeUpi.partnerName.lowercase(Locale.US)}(${activeUpi.upiId})"
        else -> "UPI app"
    }

    // 30-minute live countdown timer matching "00 : 29 : 50 Please pay in time"
    var remainingSeconds by remember(order.orderNo) { mutableIntStateOf(29 * 60 + 50) }
    LaunchedEffect(order.orderNo) {
        while (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
    }

    var currentStep by remember(order.orderNo) { mutableIntStateOf(1) } // 1 = Payment info, 2 = Complete Buy
    var paymentVerified by remember(order.orderNo) { mutableStateOf(false) }
    var paymentAttemptNotice by remember(order.orderNo) { mutableStateOf<String?>(null) }
    var showBankPickerDialog by remember { mutableStateOf(false) }
    var showOrderInfoDialog by remember { mutableStateOf(false) }
    var showCancelConfirmDialog by remember { mutableStateOf(false) }
    var showGoPayFallbackDialog by remember { mutableStateOf(false) }
    var isCompleting by remember { mutableStateOf(false) }

    val upiPayLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        when (parseUpiPaymentResult(activityResult.resultCode, activityResult.data)) {
            UpiPayOutcome.SUCCESS -> {
                paymentVerified = true
                currentStep = 2
                paymentAttemptNotice = "UPI payment received! Tap 'Complete Buy' below to finish."
                onShowMessage("UPI payment successful! Now tap 'Complete Buy'.")
            }
            UpiPayOutcome.FAILED -> {
                paymentVerified = false
                currentStep = 1
                paymentAttemptNotice = "Payment failed in UPI app. Cannot complete without payment."
                onShowMessage("Payment failed. Order cannot be completed without payment.")
            }
            UpiPayOutcome.CANCELLED -> {
                paymentVerified = false
                currentStep = 1
                paymentAttemptNotice = "Payment was not completed. Please finish payment in 'Go pay' first."
                onShowMessage("Payment cancelled. Complete 'Go pay' payment first.")
            }
        }
    }

    val hrs = remainingSeconds / 3600
    val mins = (remainingSeconds % 3600) / 60
    val secs = remainingSeconds % 60
    val formattedTimer = String.format(Locale.US, "%02d : %02d : %02d", hrs, mins, secs)

    fun copyToClipboard(label: String, value: String) {
        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cb.setPrimaryClip(ClipData.newPlainText(label, value))
        onShowMessage("Copied $label: $value")
    }

    fun launchGoPay() {
        val upiUri = Uri.parse(
            "upi://pay?pa=${Uri.encode("${selectedBank.accountNumber}@${selectedBank.ifscCode.lowercase(Locale.US)}.ifsc.npci")}" +
                "&pn=${Uri.encode(selectedBank.accountHolderName)}" +
                "&tr=${Uri.encode(order.orderNo)}" +
                "&am=${String.format(Locale.US, "%.2f", order.priceInr)}" +
                "&cu=INR" +
                "&tn=${Uri.encode("MaxPay ${order.orderNo.takeLast(6)}")}"
        )
        val upiIntent = Intent(Intent.ACTION_VIEW, upiUri)
        val matchingApps = context.packageManager.queryIntentActivities(upiIntent, 0)
        if (matchingApps.size == 1) {
            upiIntent.setPackage(matchingApps[0].activityInfo.packageName)
        }
        try {
            upiPayLauncher.launch(upiIntent)
        } catch (_: Exception) {
            showGoPayFallbackDialog = true
        }
    }

    fun triggerCompleteOrder() {
        if (!paymentVerified) {
            paymentAttemptNotice = "Complete payment using 'Go pay' first before completing order."
            onShowMessage("Pay via 'Go pay' first. Cannot complete without payment.")
            return
        }
        if (isCompleting) return
        isCompleting = true
        currentStep = 2
        scope.launch {
            delay(350L)
            val bankSummary = "${selectedBank.bankName} • ${selectedBank.accountHolderName} (${selectedBank.accountNumber})"
            onCompleteOrder(bankSummary)
            isCompleting = false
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
                title = "Buy Itoken details",
                showBack = true,
                onBack = onBack,
                trailing = {
                    IconButton(
                        onClick = { showOrderInfoDialog = true },
                        modifier = Modifier.testTag("buy_details_info_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assignment,
                            contentDescription = "Order summary",
                            tint = MaxBluePrimary
                        )
                    }
                }
            )

            // Red Countdown Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFF1F2))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = MaxPriceRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$formattedTimer  Please pay in time",
                        color = MaxPriceRed,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = JetBrainsMonoFamily
                    )
                }
                IconButton(
                    onClick = { showOrderInfoDialog = true },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = "Payment instructions",
                        tint = MaxGoldText,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            // 2-Step Progress Header: Payment info -> Complete Buy
            PaymentStepperBar(
                currentStep = currentStep,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaxBgDark)
                    .padding(horizontal = 24.dp, vertical = 14.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp)
            ) {
                // Red UPI Choice Instruction Banner
                item {
                    Text(
                        text = "Please use $activeUpiLabel to pay",
                        color = MaxPriceRed,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 22.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = activeUpis.size > 1) {
                                selectedUpiIndex = (selectedUpiIndex + 1) % activeUpis.size
                            }
                            .padding(vertical = 6.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Receiving Bank Switcher Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Receiving Account (${selectedBankIndex + 1}/${banks.size})",
                            color = MaxTextSecondary,
                            fontSize = 12.sp
                        )
                        Surface(
                            onClick = { showBankPickerDialog = true },
                            color = MaxSurfaceElevated,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .border(1.dp, MaxBorderDark, RoundedCornerShape(8.dp))
                                .testTag("switch_bank_account_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = null,
                                    tint = MaxCyanAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Change Bank",
                                    color = MaxCyanAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Bank Detail Copy Rows
                item {
                    BankCopyFieldRow(
                        label = "Name",
                        value = selectedBank.accountHolderName,
                        onCopy = { copyToClipboard("Name", selectedBank.accountHolderName) },
                        testTag = "copy_bank_name"
                    )
                    BankCopyFieldRow(
                        label = "Account",
                        value = selectedBank.accountNumber,
                        onCopy = { copyToClipboard("Account", selectedBank.accountNumber) },
                        testTag = "copy_bank_account"
                    )
                    BankCopyFieldRow(
                        label = "IFSC",
                        value = selectedBank.ifscCode,
                        onCopy = { copyToClipboard("IFSC", selectedBank.ifscCode) },
                        testTag = "copy_bank_ifsc"
                    )
                    BankCopyFieldRow(
                        label = "Bank",
                        value = selectedBank.bankName,
                        onCopy = { copyToClipboard("Bank", selectedBank.bankName) },
                        testTag = "copy_bank_name_title"
                    )
                    BankCopyFieldRow(
                        label = "Amount",
                        value = "${order.priceInr.toInt()}",
                        onCopy = { copyToClipboard("Amount", "${order.priceInr.toInt()}") },
                        testTag = "copy_bank_amount"
                    )
                }

                // Payment Requirement Status + Red Notice Block + Inline Cancel Link
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = if (paymentVerified) Color(0xFFECFDF5) else Color(0xFFFFFBEB),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = if (paymentVerified) MaxSuccessGreen.copy(alpha = 0.4f) else MaxGoldText.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(10.dp)
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (paymentVerified) Icons.Default.CheckCircle else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (paymentVerified) MaxSuccessGreen else MaxGoldText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = paymentAttemptNotice
                                    ?: "Complete ₹${order.priceInr.toInt()} payment via 'Go pay' first to unlock Complete Buy.",
                                color = if (paymentVerified) MaxSuccessGreen else MaxGoldText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 17.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Notice: The remittance amount must be consistent, otherwise the transaction will not be completed.",
                        color = MaxPriceRed,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Notice: Orders cannot be completed without completing payment through 'Go pay'.",
                        color = MaxPriceRed,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    val cancelText = buildAnnotatedString {
                        withStyle(SpanStyle(color = MaxTextSecondary)) {
                            append("Unable to complete payment ")
                        }
                        withStyle(
                            SpanStyle(
                                color = MaxPriceRed,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = TextDecoration.Underline
                            )
                        ) {
                            append("Cancel")
                        }
                        withStyle(SpanStyle(color = MaxTextSecondary)) {
                            append(" my order.")
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isCompleting) { showCancelConfirmDialog = true }
                            .padding(vertical = 8.dp)
                            .testTag("cancel_buy_order_inline"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = cancelText, fontSize = 14.sp)
                    }
                }
            }

            // Bottom Fixed Section: Action Buttons + Registered UPI ID at the very bottom
            HorizontalDivider(color = MaxDividerDark)
            Surface(
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        OutlinedButton(
                            onClick = { launchGoPay() },
                            enabled = !isCompleting,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaxBluePrimary.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("go_pay_button")
                        ) {
                            Text(
                                text = "Go pay",
                                color = MaxBluePrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Button(
                            onClick = { triggerCompleteOrder() },
                            enabled = paymentVerified && !isCompleting,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaxBluePrimary,
                                disabledContainerColor = Color(0xFFCBD5E1),
                                disabledContentColor = Color(0xFF64748B)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("complete_buy_button")
                        ) {
                            if (isCompleting) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            } else if (!paymentVerified) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Pay first",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = when {
                                    isCompleting -> "Confirming..."
                                    !paymentVerified -> "Pay First"
                                    else -> "Complete Buy"
                                },
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Registered UPI ID Card shown at the very bottom
                    Surface(
                        color = Color(0xFFF0F7FF),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaxBluePrimary.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                            .clickable(enabled = registeredUpiId.isNotBlank() || activeUpi != null) {
                                copyToClipboard("Registered UPI ID", displayRegisteredUpi)
                            }
                            .testTag("buy_registered_upi_bottom")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalanceWallet,
                                    contentDescription = "Registered UPI ID",
                                    tint = MaxBluePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Your Registered UPI ID",
                                        color = MaxTextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = displayRegisteredUpi,
                                        color = MaxTextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = JetBrainsMonoFamily,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (registeredUpiId.isNotBlank() || activeUpi != null) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy UPI ID",
                                    tint = MaxBluePrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingSupportButton(
            onClick = onOpenSupport,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 160.dp)
        )
    }

    // Eligible Receiving Bank Accounts Switcher Dialog for this order tier
    if (showBankPickerDialog) {
        AlertDialog(
            onDismissRequest = { showBankPickerDialog = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("Select Receiving Bank Account", color = MaxTextPrimary, fontSize = 17.sp) },
            text = {
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(banks.size) { idx ->
                        val bank = banks[idx]
                        val isSelected = idx == selectedBankIndex
                        Surface(
                            onClick = {
                                selectedBankIndex = idx
                                showBankPickerDialog = false
                            },
                            color = if (isSelected) Color(0x220091FF) else MaxSurfaceDark,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, if (isSelected) MaxBluePrimary else MaxBorderDark, RoundedCornerShape(10.dp))
                                .testTag("select_bank_${bank.id}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(bank.bankName, color = MaxTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    if (isSelected) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaxSuccessGreen, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text("Name: ${bank.accountHolderName}", color = MaxTextSecondary, fontSize = 12.sp)
                                Text(
                                    text = "A/C: ${bank.accountNumber}  •  IFSC: ${bank.ifscCode}",
                                    color = MaxCyanAccent,
                                    fontSize = 11.sp,
                                    fontFamily = JetBrainsMonoFamily
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBankPickerDialog = false }) {
                    Text("Close", color = MaxBluePrimary)
                }
            }
        )
    }

    if (showOrderInfoDialog) {
        AlertDialog(
            onDismissRequest = { showOrderInfoDialog = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("Order Summary", color = MaxTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Order No: ${order.orderNo}", color = MaxTextSecondary, fontFamily = JetBrainsMonoFamily, fontSize = 12.sp)
                    Text("Pay Amount: ₹ ${String.format(Locale.US, "%.2f", order.priceInr)}", color = MaxPriceRed, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFamily)
                    Text("Reward Rate: ${order.rewardLabel} (+${String.format(Locale.US, "%.2f", order.rewardAmount)})", color = MaxGoldText, fontSize = 13.sp)
                    Text("Credit IToken: ${String.format(Locale.US, "%.2f", order.itokenTotal)} IToken", color = MaxBluePrimary, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFamily)
                    HorizontalDivider(color = MaxDividerDark)
                    Text("Payee: ${selectedBank.accountHolderName}", color = MaxTextPrimary, fontSize = 13.sp)
                    Text("Bank: ${selectedBank.bankName}", color = MaxTextSecondary, fontSize = 12.sp)
                    Text("A/C: ${selectedBank.accountNumber} (${selectedBank.ifscCode})", color = MaxTextSecondary, fontSize = 12.sp, fontFamily = JetBrainsMonoFamily)
                    Text("Your UPI: $displayRegisteredUpi", color = MaxBluePrimary, fontSize = 12.sp, fontFamily = JetBrainsMonoFamily)
                }
            },
            confirmButton = {
                TextButton(onClick = { showOrderInfoDialog = false }) {
                    Text("OK", color = MaxBluePrimary)
                }
            }
        )
    }

    if (showCancelConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showCancelConfirmDialog = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("Cancel this order?", color = MaxTextPrimary) },
            text = {
                Text(
                    "If you have already paid, do NOT cancel this order. Cancel only if no payment was sent.",
                    color = MaxTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCancelConfirmDialog = false
                        onCancelOrder()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaxPriceRed)
                ) {
                    Text("Cancel Order", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelConfirmDialog = false }) {
                    Text("Keep Order", color = MaxTextSecondary)
                }
            }
        )
    }

    if (showGoPayFallbackDialog) {
        AlertDialog(
            onDismissRequest = { showGoPayFallbackDialog = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("No UPI App Found", color = MaxTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "No UPI payment app (PhonePe, GPay, Paytm, BHIM) is installed on this device to process 'Go pay'.",
                        color = MaxPriceRed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "Orders cannot be completed without an actual UPI payment via 'Go pay'. Install/open a UPI app on a real phone to complete payment.",
                        color = MaxTextSecondary,
                        fontSize = 12.sp
                    )
                    HorizontalDivider(color = MaxDividerDark)
                    Text("Payee: ${selectedBank.accountHolderName}", color = MaxTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text("A/C: ${selectedBank.accountNumber}", color = MaxCyanAccent, fontFamily = JetBrainsMonoFamily, fontSize = 12.sp)
                    Text("IFSC: ${selectedBank.ifscCode}", color = MaxCyanAccent, fontFamily = JetBrainsMonoFamily, fontSize = 12.sp)
                    Text("Bank: ${selectedBank.bankName}", color = MaxTextSecondary, fontSize = 12.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showGoPayFallbackDialog = false }) {
                    Text("OK", color = MaxBluePrimary)
                }
            }
        )
    }
}

@Composable
private fun PaymentStepperBar(
    currentStep: Int,
    modifier: Modifier = Modifier
) {
    val steps = listOf("Payment info", "Complete Buy")
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.indices.forEach { idx ->
                val stepNum = idx + 1
                val active = stepNum <= currentStep
                if (active && stepNum == currentStep) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaxBluePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(if (active) 12.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (active) MaxBluePrimary else MaxTextMuted)
                    )
                }
                if (idx < steps.lastIndex) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.5.dp)
                            .padding(horizontal = 8.dp)
                            .background(if (currentStep > stepNum) MaxBluePrimary else MaxDividerDark)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            steps.forEachIndexed { idx, label ->
                val active = (idx + 1) <= currentStep
                Text(
                    text = label,
                    color = if (active) MaxBluePrimary else MaxTextMuted,
                    fontSize = 13.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    textAlign = if (idx == 0) TextAlign.Start else TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BankCopyFieldRow(
    label: String,
    value: String,
    onCopy: () -> Unit,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = MaxTextSecondary,
                fontSize = 15.sp,
                modifier = Modifier.width(86.dp)
            )
            Text(
                text = value,
                color = MaxTextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = if (label == "Account" || label == "IFSC" || label == "Amount") JetBrainsMonoFamily else null,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
                onClick = onCopy,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, MaxBluePrimary.copy(alpha = 0.65f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                modifier = Modifier
                    .height(32.dp)
                    .testTag(testTag)
            ) {
                Text(
                    text = "Copy",
                    color = MaxBluePrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        HorizontalDivider(color = MaxDividerDark)
    }
}
