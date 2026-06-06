package com.example.financeku.ui.theme.Screen

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import com.example.financeku.R
import com.example.financeku.ViewModel.AuthState
import com.example.financeku.ViewModel.AuthViewModel
import androidx.compose.ui.graphics.painter.Painter

// ─── Warna ───────────────────────────────────────────────────────────────────
private val BackgroundColor   = Color(0xFFF0F4F8)
private val SurfaceColor      = Color(0xFFFFFFFF)
private val PrimaryBlue       = Color(0xFF1A56DB)
private val PrimaryBlueDark   = Color(0xFF1648C0)
private val LabelGray         = Color(0xFF6B7280)
private val InputBackground   = Color(0xFFF3F4F6)
private val InputBorder       = Color(0xFFE5E7EB)
private val TextPrimary       = Color(0xFF111827)
private val TextSecondary     = Color(0xFF6B7280)
private val AccentBlue        = Color(0xFF1A56DB)
private val ErrorRed          = Color(0xFFEF4444)
private val DividerColor      = Color(0xFFD1D5DB)

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AuthScreen(
    onLoginSuccess: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    // Tab: 0 = Masuk, 1 = Daftar
    var selectedTab by remember { mutableIntStateOf(0) }

    // Login fields
    var loginEmail    by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var loginPwVisible by remember { mutableStateOf(false) }

    // Register fields
    var regName            by remember { mutableStateOf("") }
    var regEmail           by remember { mutableStateOf("") }
    var regPassword        by remember { mutableStateOf("") }
    var regConfirmPassword by remember { mutableStateOf("") }
    var regPwVisible       by remember { mutableStateOf(false) }
    var regConfirmVisible  by remember { mutableStateOf(false) }

    val authState by viewModel.authState.collectAsState()
    val focusManager = LocalFocusManager.current

    // Navigasi saat sukses
    LaunchedEffect(authState) {
        if (authState is AuthState.Success) {
            onLoginSuccess()
            viewModel.resetState()
        }
    }

    // Snackbar
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(authState) {
        if (authState is AuthState.Error) {
            snackbarHostState.showSnackbar((authState as AuthState.Error).message)
            viewModel.resetState()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ErrorRed,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        containerColor = BackgroundColor
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(56.dp))

            // ── Logo ──────────────────────────────────────────────────────────
            Image(
                painter = painterResource(R.drawable.financeku),
                contentDescription = "Logo Financeku",
                modifier = Modifier.size(50.dp)
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Financeku",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                letterSpacing = (-0.5).sp
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Kurasi kekayaan Anda dengan presisi.",
                fontSize = 14.sp,
                color = TextSecondary
            )

            Spacer(Modifier.height(32.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp)
                ) {
                    // ── Tab Switcher ─────────────────────────────────────────
                    TabSwitcher(
                        selectedTab = selectedTab,
                        onTabSelected = { selectedTab = it }
                    )

                    Spacer(Modifier.height(28.dp))

                    // ── Form Area ─────────────────────────────────────────────
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            if (targetState > initialState) {
                                slideInHorizontally { it } + fadeIn() togetherWith
                                        slideOutHorizontally { -it } + fadeOut()
                            } else {
                                slideInHorizontally { -it } + fadeIn() togetherWith
                                        slideOutHorizontally { it } + fadeOut()
                            }
                        },
                        label = "form_anim"
                    ) { tab ->
                        if (tab == 0) {
                            LoginForm(
                                email = loginEmail,
                                onEmailChange = { loginEmail = it },
                                password = loginPassword,
                                onPasswordChange = { loginPassword = it },
                                passwordVisible = loginPwVisible,
                                onPasswordVisibleChange = { loginPwVisible = it },
                                isLoading = authState is AuthState.Loading,
                                onLogin = {
                                    focusManager.clearFocus()
                                    viewModel.login(loginEmail, loginPassword)
                                },
                                onForgotPassword = { /* TODO */ }
                            )
                        } else {
                            RegisterForm(
                                name = regName,
                                onNameChange = { regName = it },
                                email = regEmail,
                                onEmailChange = { regEmail = it },
                                password = regPassword,
                                onPasswordChange = { regPassword = it },
                                confirmPassword = regConfirmPassword,
                                onConfirmPasswordChange = { regConfirmPassword = it },
                                passwordVisible = regPwVisible,
                                onPasswordVisibleChange = { regPwVisible = it },
                                confirmVisible = regConfirmVisible,
                                onConfirmVisibleChange = { regConfirmVisible = it },
                                isLoading = authState is AuthState.Loading,
                                onRegister = {
                                    focusManager.clearFocus()
                                    viewModel.register(
                                        regName, regEmail, regPassword, regConfirmPassword
                                    )
                                }
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // ── Divider ───────────────────────────────────────────────
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = DividerColor)
                        Text(
                            text = "  ATAU LANJUT DENGAN  ",
                            fontSize = 10.sp,
                            color = TextSecondary,
                            letterSpacing = 1.sp
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = DividerColor)
                    }

                    Spacer(Modifier.height(16.dp))

                    // ── Social Buttons ────────────────────────────────────────
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SocialButton(
                            modifier = Modifier.weight(1f),
                            text = "Google",
                            onClick = { /* TODO: Google OAuth */ }
                        )
                        SocialButton(
                            modifier = Modifier.weight(1f),
                            text = "Apple ID",
                            onClick = { /* TODO: Apple OAuth */ }
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Bottom Link ───────────────────────────────────────────────────
            Row {
                Text(
                    text = if (selectedTab == 0) "Baru di Financeku? " else "Sudah punya akun? ",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
                Text(
                    text = if (selectedTab == 0) "Buat akun" else "Masuk",
                    fontSize = 13.sp,
                    color = AccentBlue,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable {
                        selectedTab = if (selectedTab == 0) 1 else 0
                    }
                )
            }

            Spacer(Modifier.height(32.dp))

            // ── Bottom bar chart decoration ───────────────────────────────────
            BarChartDecoration()

            Spacer(Modifier.height(24.dp))
        }
    }
}

// ─── Tab Switcher ─────────────────────────────────────────────────────────────
@Composable
private fun TabSwitcher(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(50))
            .background(InputBackground)
    ) {
        // Sliding indicator
        val indicatorOffset by animateFloatAsState(
            targetValue = if (selectedTab == 0) 0f else 1f,
            animationSpec = spring(dampingRatio = 0.75f, stiffness = 400f),
            label = "tab_slide"
        )
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val halfWidth = this.maxWidth / 2
            Box(
                modifier = Modifier
                    .offset(x = halfWidth * indicatorOffset)
                    .width(halfWidth)
                    .fillMaxHeight()
                    .padding(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(SurfaceColor)
                    .shadow(elevation = 2.dp, shape = RoundedCornerShape(50))
            )
        }

        Row(modifier = Modifier.fillMaxSize()) {
            listOf("Masuk", "Daftar").forEachIndexed { index, label ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            indication = null,
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        ) { onTabSelected(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 14.sp,
                        fontWeight = if (selectedTab == index) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selectedTab == index) AccentBlue else TextSecondary
                    )
                }
            }
        }
    }
}

// ─── Login Form ───────────────────────────────────────────────────────────────
@Composable
private fun LoginForm(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onPasswordVisibleChange: (Boolean) -> Unit,
    isLoading: Boolean,
    onLogin: () -> Unit,
    onForgotPassword: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column {
        // Email
        FieldLabel(text = "ALAMAT EMAIL")
        Spacer(Modifier.height(6.dp))
        FinanceTextField(
            value = email,
            onValueChange = onEmailChange,
            placeholder = "name@gmail.com",
            leadingIcon = painterResource(R.drawable.email),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            )
        )

        Spacer(Modifier.height(16.dp))

        // Password row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FieldLabel(text = "KATA SANDI")
            Text(
                text = "LUPA?",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = AccentBlue,
                letterSpacing = 0.5.sp,
                modifier = Modifier.clickable { onForgotPassword() }
            )
        }
        Spacer(Modifier.height(6.dp))
        FinanceTextField(
            value = password,
            onValueChange = onPasswordChange,
            placeholder = "••••••••",
            leadingIcon = painterResource(R.drawable.gembok_tutup),
            isPassword = true,
            passwordVisible = passwordVisible,
            onPasswordVisibleToggle = { onPasswordVisibleChange(!passwordVisible) },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus(); onLogin() }
            )
        )

        Spacer(Modifier.height(24.dp))

        // CTA Button
        PrimaryButton(
            text = "Masuk ke Dasbor",
            isLoading = isLoading,
            onClick = onLogin
        )
    }
}

// ─── Register Form ─────────────────────────────────────────────────────────────
@Composable
private fun RegisterForm(
    name: String,
    onNameChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onPasswordVisibleChange: (Boolean) -> Unit,
    confirmVisible: Boolean,
    onConfirmVisibleChange: (Boolean) -> Unit,
    isLoading: Boolean,
    onRegister: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column {
        FieldLabel(text = "NAMA LENGKAP")
        Spacer(Modifier.height(6.dp))
        FinanceTextField(
            value = name,
            onValueChange = onNameChange,
            placeholder = "Nama kamu",
            leadingIcon = painterResource(R.drawable.person),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
        )

        Spacer(Modifier.height(16.dp))

        FieldLabel(text = "ALAMAT EMAIL")
        Spacer(Modifier.height(6.dp))
        FinanceTextField(
            value = email,
            onValueChange = onEmailChange,
            placeholder = "name@gmail.com",
            leadingIcon = painterResource(R.drawable.email),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
        )

        Spacer(Modifier.height(16.dp))

        FieldLabel(text = "KATA SANDI")
        Spacer(Modifier.height(6.dp))
        FinanceTextField(
            value = password,
            onValueChange = onPasswordChange,
            placeholder = "Min. 6 karakter",
            leadingIcon = painterResource(R.drawable.gembok_tutup),
            isPassword = true,
            passwordVisible = passwordVisible,
            onPasswordVisibleToggle = { onPasswordVisibleChange(!passwordVisible) },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
        )

        Spacer(Modifier.height(16.dp))

        FieldLabel(text = "KONFIRMASI KATA SANDI")
        Spacer(Modifier.height(6.dp))
        FinanceTextField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            placeholder = "Ulangi kata sandi",
            leadingIcon = painterResource(R.drawable.gembok_tutup),
            isPassword = true,
            passwordVisible = confirmVisible,
            onPasswordVisibleToggle = { onConfirmVisibleChange(!confirmVisible) },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); onRegister() })
        )

        Spacer(Modifier.height(24.dp))

        PrimaryButton(
            text = "Buat Akun",
            isLoading = isLoading,
            onClick = onRegister
        )
    }
}

// ─── Reusable Components ──────────────────────────────────────────────────────

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        color = LabelGray,
        letterSpacing = 1.2.sp
    )
}

@Composable
private fun FinanceTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: Painter,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordVisibleToggle: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val visualTransformation = if (isPassword && !passwordVisible)
        PasswordVisualTransformation() else VisualTransformation.None

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(text = placeholder, color = Color(0xFFBEC3CC), fontSize = 14.sp)
        },
        leadingIcon = {
            Icon(
                painter = leadingIcon,
                contentDescription = null,
                tint = Color(0xFFBEC3CC),
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = if (isPassword && onPasswordVisibleToggle != null) {
            {
                IconButton(onClick = onPasswordVisibleToggle) {
                    Icon(
                        painter = if (passwordVisible) painterResource(R.drawable.eye_off)
                        else painterResource(R.drawable.eye_open),
                        contentDescription = null,
                        tint = Color(0xFFBEC3CC),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        } else null,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AccentBlue,
            unfocusedBorderColor = InputBorder,
            focusedContainerColor = InputBackground,
            unfocusedContainerColor = InputBackground,
            cursorColor = AccentBlue,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
        )
    )
}

@Composable
private fun PrimaryButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = PrimaryBlue,
            disabledContainerColor = PrimaryBlue.copy(alpha = 0.7f)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color.White,
                strokeWidth = 2.5.dp
            )
        } else {
            Text(
                text = text,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                letterSpacing = 0.2.sp
            )
        }
    }
}

@Composable
private fun SocialButton(
    modifier: Modifier = Modifier,
    text: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceColor),
        border = BorderStroke(1.dp, InputBorder)
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
    }
}

// ─── Bar chart decoration (bottom) ───────────────────────────────────────────
@Composable
private fun BarChartDecoration() {
    val bars = listOf(
        Triple(0.55f, Color(0xFF6366F1), 28.dp),
        Triple(0.80f, Color(0xFF6366F1), 28.dp),
        Triple(0.40f, Color(0xFF22C55E), 28.dp),
        Triple(0.65f, Color(0xFF22C55E), 28.dp),
        Triple(0.90f, Color(0xFF6366F1), 28.dp),
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.height(44.dp)
    ) {
        bars.forEach { (heightFraction, color, maxH) ->
            val barHeight = (maxH.value * heightFraction).dp
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height(barHeight)
                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                    .background(color.copy(alpha = 0.7f))
            )
        }
    }
}

// ─── Extension (shadow workaround) ───────────────────────────────────────────
private fun Modifier.shadow(elevation: Dp, shape: Shape): Modifier = this