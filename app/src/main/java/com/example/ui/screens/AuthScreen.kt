package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.MaxBgDark
import com.example.ui.theme.MaxBluePrimary
import com.example.ui.theme.MaxBorderDark
import com.example.ui.theme.MaxDividerDark
import com.example.ui.theme.MaxPriceRed
import com.example.ui.theme.MaxSuccessBg
import com.example.ui.theme.MaxSuccessGreen
import com.example.ui.theme.MaxSurfaceDark
import com.example.ui.theme.MaxSurfaceElevated
import com.example.ui.theme.MaxSurfaceGlass
import com.example.ui.theme.MaxTextMuted
import com.example.ui.theme.MaxTextPrimary
import com.example.ui.theme.MaxTextSecondary
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

private enum class AuthMode { LOGIN, REGISTER }

@Composable
fun AuthScreen(
    initialSavedPhone: String,
    initialSavedPassword: String,
    initialSavePassword: Boolean,
    authError: String?,
    duplicatePhoneForLogin: String?,
    onConsumeDuplicatePhone: () -> Unit,
    onClearAuthError: () -> Unit,
    onLogin: (phone: String, password: String, savePassword: Boolean) -> Unit,
    onRegister: (phone: String, password: String, confirmPassword: String, upiId: String, inviterCode: String) -> Unit,
    onResetPassword: (phone: String, newPassword: String, confirmPassword: String, onDone: () -> Unit) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var mode by rememberSaveable { mutableStateOf(AuthMode.LOGIN) }
    var redirectedLoginPhone by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(duplicatePhoneForLogin) {
        if (!duplicatePhoneForLogin.isNullOrBlank()) {
            redirectedLoginPhone = duplicatePhoneForLogin
            mode = AuthMode.LOGIN
            onConsumeDuplicatePhone()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
            .imePadding()
    ) {
        AnimatedContent(
            targetState = mode,
            label = "auth_mode_transition"
        ) { targetMode ->
            when (targetMode) {
                AuthMode.LOGIN -> LoginContent(
                    initialSavedPhone = redirectedLoginPhone ?: initialSavedPhone,
                    initialSavedPassword = if (redirectedLoginPhone != null && redirectedLoginPhone != initialSavedPhone) {
                        ""
                    } else {
                        initialSavedPassword
                    },
                    initialSavePassword = initialSavePassword,
                    authError = authError,
                    onClearAuthError = onClearAuthError,
                    onLogin = onLogin,
                    onResetPassword = onResetPassword,
                    onGoRegister = {
                        redirectedLoginPhone = null
                        onClearAuthError()
                        mode = AuthMode.REGISTER
                    },
                    onShowMessage = onShowMessage
                )

                AuthMode.REGISTER -> RegisterContent(
                    authError = authError,
                    onClearAuthError = onClearAuthError,
                    onRegister = onRegister,
                    onGoLogin = {
                        redirectedLoginPhone = null
                        onClearAuthError()
                        mode = AuthMode.LOGIN
                    },
                    onShowMessage = onShowMessage
                )
            }
        }
    }
}

@Composable
private fun LoginContent(
    initialSavedPhone: String,
    initialSavedPassword: String,
    initialSavePassword: Boolean,
    authError: String?,
    onClearAuthError: () -> Unit,
    onLogin: (phone: String, password: String, savePassword: Boolean) -> Unit,
    onResetPassword: (phone: String, newPassword: String, confirmPassword: String, onDone: () -> Unit) -> Unit,
    onGoRegister: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var phone by rememberSaveable(initialSavedPhone) { mutableStateOf(initialSavedPhone) }
    var password by rememberSaveable(initialSavedPhone, initialSavedPassword) { mutableStateOf(initialSavedPassword) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var savePassword by rememberSaveable { mutableStateOf(initialSavePassword) }
    var agreedToPrivacy by rememberSaveable { mutableStateOf(true) }
    var localError by remember { mutableStateOf<String?>(null) }

    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showForgotDialog by remember { mutableStateOf(false) }

    val displayError = localError ?: authError

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // Crisp Brand Logo Header Card matching the top logo banner style
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaxSurfaceElevated,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaxDividerDark, RoundedCornerShape(18.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_maxpay_icon),
                        contentDescription = "MaxPay Logo",
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "MaxPay",
                            color = Color(0xFF0052A3),
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "Agent Payment Gateway",
                            color = MaxTextMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            // Pill-shaped Phone Input
            AuthPillInput(
                value = phone,
                onValueChange = { input ->
                    val digits = input.filter { it.isDigit() }.take(10)
                    phone = digits
                    localError = null
                    onClearAuthError()
                },
                placeholder = "Enter phone number",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.PhoneAndroid,
                        contentDescription = "Phone number",
                        tint = MaxBluePrimary,
                        modifier = Modifier.size(22.dp)
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                testTag = "login_phone_input"
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Pill-shaped Password Input
            AuthPillInput(
                value = password,
                onValueChange = {
                    password = it
                    localError = null
                    onClearAuthError()
                },
                placeholder = "Enter password",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = "Password",
                        tint = MaxBluePrimary,
                        modifier = Modifier.size(22.dp)
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            tint = MaxTextMuted
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                testTag = "login_password_input"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Save Password & Forgot Password row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { savePassword = !savePassword }
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularToggleIndicator(
                        checked = savePassword,
                        size = 18.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Save Password",
                        color = MaxBluePrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = "Forgot password",
                    color = MaxBluePrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showForgotDialog = true }
                        .padding(vertical = 4.dp, horizontal = 4.dp)
                )
            }

            if (displayError != null) {
                Spacer(modifier = Modifier.height(12.dp))
                AuthErrorBanner(message = displayError)
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Primary Login Button
            Button(
                onClick = {
                    when {
                        phone.length != 10 -> {
                            localError = "Please enter a valid 10-digit phone number."
                        }
                        password.isEmpty() -> {
                            localError = "Please enter your password."
                        }
                        !agreedToPrivacy -> {
                            localError = "Please agree to the User Privacy Agreement."
                            onShowMessage("Please agree to the User Privacy Agreement.")
                        }
                        else -> {
                            localError = null
                            onLogin(phone, password, savePassword)
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("login_submit_button")
            ) {
                Text(
                    text = "Login",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Agree "User Privacy Agreement" Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { agreedToPrivacy = !agreedToPrivacy }
                        .padding(4.dp)
                ) {
                    CircularToggleIndicator(
                        checked = agreedToPrivacy,
                        size = 20.dp,
                        showInnerCheck = true
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Agree ",
                    color = MaxTextMuted,
                    fontSize = 13.sp
                )
                Text(
                    text = "\"User Privacy Agreement\"",
                    color = MaxBluePrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { showPrivacyDialog = true }
                        .padding(horizontal = 2.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Switch to Register CTA
            androidx.compose.material3.OutlinedButton(
                onClick = onGoRegister,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaxBluePrimary.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("go_register_button")
            ) {
                Text(
                    text = "Don't have an account? Register",
                    color = MaxBluePrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = MaxSurfaceElevated,
            title = {
                Text(
                    text = "User Privacy Agreement",
                    color = MaxTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "MaxPay Agent Portal keeps your phone number, unique Agent ID, registered UPI ID, and order records strictly tied to your registered account on this device. Always verify incoming settlement credits before releasing tokens.",
                    color = MaxTextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        agreedToPrivacy = true
                        showPrivacyDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary)
                ) {
                    Text("Agree & Close", color = Color.White)
                }
            }
        )
    }

    if (showForgotDialog) {
        ForgotPasswordDialog(
            initialPhone = phone,
            onDismiss = { showForgotDialog = false },
            onSubmit = { targetPhone, newPass, confirmPass ->
                onResetPassword(targetPhone, newPass, confirmPass) {
                    phone = targetPhone
                    password = newPass
                    showForgotDialog = false
                }
            }
        )
    }
}

@Composable
private fun RegisterContent(
    authError: String?,
    onClearAuthError: () -> Unit,
    onRegister: (phone: String, password: String, confirmPassword: String, upiId: String, inviterCode: String) -> Unit,
    onGoLogin: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onGoLogin)

    var phone by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var upiId by rememberSaveable { mutableStateOf("") }
    var inviterCode by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmVisible by rememberSaveable { mutableStateOf(false) }

    var captchaSeed by remember { mutableIntStateOf(Random.nextInt(1000, 999999)) }
    var isCaptchaVerified by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val displayError = localError ?: authError

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Blue "welcome" Illustration Banner matching Register reference
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(192.dp)
                .background(Color(0xFF0A24D6))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_welcome_banner),
                contentDescription = "Welcome to MaxPay",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xCC0618A8),
                                Color(0x660618A8),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.Center
            ) {
                IconButton(
                    onClick = onGoLogin,
                    modifier = Modifier
                        .offset(x = (-10).dp)
                        .size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Login",
                        tint = Color.White
                    )
                }
                Text(
                    text = "welcome",
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Create your MaxPay Agent account",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Structured 4-row Registration Card matching Screenshot 2
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaxSurfaceElevated,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaxDividerDark, RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    RegisterFormRow(
                        label = "Phone",
                        value = phone,
                        onValueChange = { input ->
                            phone = input.filter { it.isDigit() }.take(10)
                            localError = null
                            onClearAuthError()
                        },
                        placeholder = "Enter phone number",
                        keyboardType = KeyboardType.Phone,
                        testTag = "register_phone_input"
                    )
                    HorizontalDivider(color = MaxDividerDark, thickness = 1.dp)

                    RegisterFormRow(
                        label = "Password",
                        value = password,
                        onValueChange = {
                            password = it
                            localError = null
                            onClearAuthError()
                        },
                        placeholder = "Enter password",
                        keyboardType = KeyboardType.Password,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = "Toggle password",
                                    tint = MaxTextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        testTag = "register_password_input"
                    )
                    HorizontalDivider(color = MaxDividerDark, thickness = 1.dp)

                    RegisterFormRow(
                        label = "Confirm",
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            localError = null
                            onClearAuthError()
                        },
                        placeholder = "Password, Again",
                        keyboardType = KeyboardType.Password,
                        visualTransformation = if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(
                                onClick = { confirmVisible = !confirmVisible },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (confirmVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = "Toggle confirm password",
                                    tint = MaxTextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        testTag = "register_confirm_input"
                    )
                    HorizontalDivider(color = MaxDividerDark, thickness = 1.dp)

                    RegisterFormRow(
                        label = "UPI ID",
                        value = upiId,
                        onValueChange = {
                            upiId = it.trim().take(60)
                            localError = null
                            onClearAuthError()
                        },
                        placeholder = "Enter UPI ID (e.g. 98xxxx@ybl)",
                        keyboardType = KeyboardType.Email,
                        testTag = "register_upi_input"
                    )
                    HorizontalDivider(color = MaxDividerDark, thickness = 1.dp)

                    RegisterFormRow(
                        label = "Invitercode",
                        value = inviterCode,
                        onValueChange = {
                            inviterCode = it.trim().take(16)
                            localError = null
                            onClearAuthError()
                        },
                        placeholder = "Enter invite code (Optional)",
                        keyboardType = KeyboardType.Ascii,
                        testTag = "register_inviter_input"
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Slider Verification Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Slider verification",
                    color = MaxTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "*",
                    color = MaxPriceRed,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                if (isCaptchaVerified) {
                    Text(
                        text = "Verified",
                        color = MaxSuccessGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Interactive Puzzle Slider Captcha matching Screenshot 2
            PuzzleSliderCaptcha(
                seed = captchaSeed,
                isVerified = isCaptchaVerified,
                onVerified = {
                    isCaptchaVerified = true
                    localError = null
                },
                onRefresh = {
                    captchaSeed = Random.nextInt(1000, 999999)
                    isCaptchaVerified = false
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Already have an account, Go login
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Already have an account, Go login",
                    color = MaxBluePrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onGoLogin)
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                        .testTag("go_login_button")
                )
            }

            if (displayError != null) {
                Spacer(modifier = Modifier.height(10.dp))
                AuthErrorBanner(message = displayError)
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Primary Register Button
            Button(
                onClick = {
                    val cleanUpi = upiId.trim()
                    when {
                        phone.length != 10 -> {
                            localError = "Please enter a valid 10-digit phone number."
                        }
                        password.length < 6 -> {
                            localError = "Password must be at least 6 characters."
                        }
                        password != confirmPassword -> {
                            localError = "Passwords do not match."
                        }
                        !cleanUpi.contains("@") ||
                            cleanUpi.contains(" ") ||
                            cleanUpi.startsWith("@") ||
                            cleanUpi.endsWith("@") ||
                            cleanUpi.length < 5 -> {
                            localError = "Please enter a valid UPI ID (e.g. 98xxxx@ybl)."
                        }
                        !isCaptchaVerified -> {
                            localError = "Please complete Slider verification first."
                            onShowMessage("Drag the puzzle piece to fit the gap.")
                        }
                        else -> {
                            localError = null
                            onRegister(phone, password, confirmPassword, cleanUpi, inviterCode)
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("register_submit_button")
            ) {
                Text(
                    text = "Register",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AuthPillInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: @Composable () -> Unit,
    trailingIcon: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaxSurfaceDark)
            .border(1.dp, MaxBorderDark, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        leadingIcon()
        Spacer(modifier = Modifier.width(14.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = MaxTextMuted,
                    fontSize = 15.sp
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = MaxTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(MaxBluePrimary),
                visualTransformation = visualTransformation,
                keyboardOptions = keyboardOptions,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag)
            )
        }
        if (trailingIcon != null) {
            trailingIcon()
        }
    }
}

@Composable
private fun RegisterFormRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = MaxTextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(96.dp)
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = MaxTextMuted,
                    fontSize = 14.sp
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = MaxTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(MaxBluePrimary),
                visualTransformation = visualTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag)
            )
        }
        if (trailingIcon != null) {
            trailingIcon()
        }
    }
}

@Composable
private fun CircularToggleIndicator(
    checked: Boolean,
    size: androidx.compose.ui.unit.Dp,
    showInnerCheck: Boolean = false
) {
    if (checked) {
        if (showInnerCheck) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Checked",
                tint = MaxBluePrimary,
                modifier = Modifier.size(size)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(MaxBluePrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Checked",
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.68f)
                )
            }
        }
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(1.5.dp, MaxBluePrimary, CircleShape)
        )
    }
}

@Composable
private fun AuthErrorBanner(message: String) {
    Surface(
        color = Color(0xFFFEF2F2),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaxPriceRed.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = "Error",
                tint = MaxPriceRed,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                color = MaxPriceRed,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun PuzzleSliderCaptcha(
    seed: Int,
    isVerified: Boolean,
    onVerified: () -> Unit,
    onRefresh: () -> Unit
) {
    val targetFraction = remember(seed) {
        val rng = Random(seed)
        0.48f + rng.nextFloat() * 0.30f // Target between 48% and 78%
    }
    var rawFraction by remember(seed) { mutableFloatStateOf(0f) }
    val animatedFraction by animateFloatAsState(
        targetValue = if (isVerified) targetFraction else rawFraction,
        animationSpec = tween(durationMillis = 120),
        label = "puzzle_piece_pos"
    )

    val circles = remember(seed) {
        val rng = Random(seed + 17)
        val palette = listOf(
            Color(0xFF93C5FD),
            Color(0xFFFDE68A),
            Color(0xFFA7F3D0),
            Color(0xFFFBCFE8),
            Color(0xFFC4B5FD),
            Color(0xFFBAE6FD)
        )
        List(28) {
            Triple(
                Offset(rng.nextFloat(), rng.nextFloat()),
                10f + rng.nextFloat() * 26f,
                palette[rng.nextInt(palette.size)].copy(alpha = 0.55f)
            )
        }
    }
    val lines = remember(seed) {
        val rng = Random(seed + 43)
        val lineColors = listOf(
            Color(0xFF38BDF8),
            Color(0xFFF472B6),
            Color(0xFF34D399),
            Color(0xFF818CF8),
            Color(0xFFFBBF24)
        )
        List(14) {
            Triple(
                Offset(rng.nextFloat(), rng.nextFloat()),
                Offset(rng.nextFloat(), rng.nextFloat()),
                lineColors[rng.nextInt(lineColors.size)].copy(alpha = 0.45f)
            )
        }
    }

    val density = LocalDensity.current
    val pieceSize = 48.dp
    val piecePx = with(density) { pieceSize.toPx() }

    Column(modifier = Modifier.fillMaxWidth()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(
                    width = 1.dp,
                    color = if (isVerified) MaxSuccessGreen else MaxBorderDark,
                    shape = RoundedCornerShape(10.dp)
                )
                .pointerInput(seed, isVerified) {
                    if (isVerified) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (abs(rawFraction - targetFraction) <= 0.065f) {
                                rawFraction = targetFraction
                                onVerified()
                            } else {
                                rawFraction = 0f
                            }
                        },
                        onDragCancel = {
                            if (!isVerified) rawFraction = 0f
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            if (!isVerified) {
                                val travel = (size.width - piecePx - 12.dp.toPx()).coerceAtLeast(1f)
                                rawFraction = (rawFraction + dragAmount / travel).coerceIn(0f, 1f)
                            }
                        }
                    )
                }
        ) {
            val canvasWidthPx = with(density) { maxWidth.toPx() }
            val maxTravelPx = (canvasWidthPx - piecePx - with(density) { 12.dp.toPx() }).coerceAtLeast(1f)
            val startOffsetPx = with(density) { 6.dp.toPx() }
            val currentPieceXPx = startOffsetPx + animatedFraction * maxTravelPx
            val targetXPx = startOffsetPx + targetFraction * maxTravelPx

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF4F7FC))
            ) {
                // Soft pastel geometric bokeh pattern
                circles.forEach { (normCenter, radiusDp, color) ->
                    drawCircle(
                        color = color,
                        radius = radiusDp * density.density * 0.65f,
                        center = Offset(normCenter.x * size.width, normCenter.y * size.height)
                    )
                }
                lines.forEach { (start, end, color) ->
                    drawLine(
                        color = color,
                        start = Offset(start.x * size.width, start.y * size.height),
                        end = Offset(end.x * size.width, end.y * size.height),
                        strokeWidth = 2.2f * density.density
                    )
                }

                val slotTop = (size.height - piecePx) / 2f
                val corner = CornerRadius(8.dp.toPx(), 8.dp.toPx())

                // Target gap slot
                drawRoundRect(
                    color = Color(0x660F172A),
                    topLeft = Offset(targetXPx, slotTop),
                    size = Size(piecePx, piecePx),
                    cornerRadius = corner
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.85f),
                    topLeft = Offset(targetXPx, slotTop),
                    size = Size(piecePx, piecePx),
                    cornerRadius = corner,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawRoundRect(
                    color = Color(0x55334155),
                    topLeft = Offset(targetXPx + 6.dp.toPx(), slotTop + 6.dp.toPx()),
                    size = Size(piecePx - 12.dp.toPx(), piecePx - 12.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            // Draggable Puzzle Piece Overlay
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = currentPieceXPx.roundToInt(),
                            y = ((116.dp.toPx() - piecePx) / 2f).roundToInt()
                        )
                    }
                    .size(pieceSize)
                    .shadow(6.dp, RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (isVerified) MaxSuccessBg.copy(alpha = 0.92f)
                        else Color.White.copy(alpha = 0.82f)
                    )
                    .border(
                        width = 2.dp,
                        color = if (isVerified) MaxSuccessGreen else Color(0xFF475569),
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isVerified) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Verified",
                        tint = MaxSuccessGreen,
                        modifier = Modifier.size(26.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .border(1.5.dp, Color(0xFF64748B), RoundedCornerShape(4.dp))
                    )
                }
            }

            // "Slide to fit" label near left when idle
            if (!isVerified && rawFraction < 0.08f) {
                Surface(
                    color = Color(0xCC0F172A),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 8.dp, bottom = 6.dp)
                ) {
                    Text(
                        text = "Slide to fit",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Refresh puzzle button
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.88f))
                    .clickable(onClick = onRefresh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "Refresh Puzzle",
                    tint = MaxTextPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Slider Track + Blue Pill Thumb
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .pointerInput(seed, isVerified) {
                    if (isVerified) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (abs(rawFraction - targetFraction) <= 0.065f) {
                                rawFraction = targetFraction
                                onVerified()
                            } else {
                                rawFraction = 0f
                            }
                        },
                        onDragCancel = {
                            if (!isVerified) rawFraction = 0f
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            if (!isVerified) {
                                val thumbPx = 42.dp.toPx()
                                val trackWidth = (size.width - thumbPx).coerceAtLeast(1f)
                                rawFraction = (rawFraction + dragAmount / trackWidth).coerceIn(0f, 1f)
                            }
                        }
                    )
                },
            contentAlignment = Alignment.CenterStart
        ) {
            val thumbWidth = 42.dp
            val thumbWidthPx = with(density) { thumbWidth.toPx() }
            val trackTravelPx = (with(density) { maxWidth.toPx() } - thumbWidthPx).coerceAtLeast(1f)
            val thumbOffsetPx = animatedFraction * trackTravelPx

            // Horizontal track line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (isVerified) MaxSuccessGreen.copy(alpha = 0.35f) else MaxSurfaceGlass)
            )
            // Filled progress behind thumb
            Box(
                modifier = Modifier
                    .width(with(density) { (thumbOffsetPx + thumbWidthPx / 2f).toDp() })
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (isVerified) MaxSuccessGreen else MaxBluePrimary.copy(alpha = 0.55f))
            )

            // Draggable blue pill thumb
            Box(
                modifier = Modifier
                    .offset { IntOffset(thumbOffsetPx.roundToInt(), 0) }
                    .size(width = thumbWidth, height = 22.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (isVerified) MaxSuccessGreen else Color(0xFF4F7CFF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isVerified) Icons.Default.Check else Icons.Outlined.Menu,
                    contentDescription = "Drag Slider",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isVerified) {
                "Slider verification completed"
            } else {
                "Drag the puzzle piece horizontally to fit the gap"
            },
            color = if (isVerified) MaxSuccessGreen else MaxTextMuted,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun ForgotPasswordDialog(
    initialPhone: String,
    onDismiss: () -> Unit,
    onSubmit: (phone: String, newPassword: String, confirmPassword: String) -> Unit
) {
    var phone by remember { mutableStateOf(initialPhone) }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaxSurfaceElevated,
        title = {
            Text(
                text = "Reset Password",
                color = MaxTextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter your registered 10-digit phone number and set a new password.",
                    color = MaxTextSecondary,
                    fontSize = 13.sp
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                    label = { Text("Registered Phone (10 digits)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("New Password (min 6 chars)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Confirm New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(phone, newPassword, confirmPassword) },
                colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary)
            ) {
                Text("Update Password", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaxTextSecondary)
            }
        }
    )
}
