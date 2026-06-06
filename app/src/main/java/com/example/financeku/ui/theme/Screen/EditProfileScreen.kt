package com.example.financeku.ui.theme.Screen


import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.financeku.R
import com.example.financeku.ViewModel.EditProfileViewModel

// ─── Warna (konsisten dengan seluruh proyek) ──────────────────────────────────
private val BackgroundColor = Color(0xFFF0F4F8)
private val SurfaceColor    = Color(0xFFFFFFFF)
private val PrimaryBlue     = Color(0xFF1A56DB)
private val TextPrimary     = Color(0xFF111827)
private val TextSecondary   = Color(0xFF6B7280)
private val InputBackground = Color(0xFFF3F4F6)
private val InputBorder     = Color(0xFFE5E7EB)
private val LabelGray       = Color(0xFF6B7280)
private val ErrorRed        = Color(0xFFEF4444)
private val DangerRed       = Color(0xFFEF4444)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    viewModel: EditProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Image picker
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            viewModel.onAvatarSelected(it)
        }
    }

    // Snackbar untuk error / sukses
    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    // Navigasi balik setelah sukses simpan
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            navController.popBackStack()
        }
    }

    Scaffold(
        containerColor = BackgroundColor,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = if (uiState.isError) ErrorRed else Color(0xFF22C55E),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // ── Top Bar ──────────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Kembali",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Financeku",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE5E7EB)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.financeku),
                        contentDescription = "Logo Financeku",
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            // ── Page Title ───────────────────────────────────────────────────
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                Text(
                    text = "EDIT PROFIL",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary,
                    letterSpacing = 1.5.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Perbarui informasi\nprofil Anda.",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    lineHeight = 32.sp,
                    letterSpacing = (-0.5).sp
                )
            }

            Spacer(Modifier.height(28.dp))

            // ── Avatar Section ────────────────────────────────────────────────
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFFE5E7EB))
                            .clickable { imagePickerLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selectedImageUri != null || uiState.currentAvatarUrl != null) {
                            AsyncImage(
                                model = selectedImageUri ?: uiState.currentAvatarUrl,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                painter = painterResource(R.drawable.person),
                                contentDescription = "Foto Profil",
                                tint = TextSecondary,
                                modifier = Modifier.size(50.dp)
                            )
                        }
                    }

                    // Badge kamera
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(PrimaryBlue)
                            .border(2.dp, SurfaceColor, CircleShape)
                            .clickable { imagePickerLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.camera), // ganti ic_camera
                            contentDescription = "Unggah foto",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "Ketuk untuk mengganti foto",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Spacer(Modifier.height(28.dp))

            // ── Form Fields ───────────────────────────────────────────────────
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {

                    // Nama Lengkap
                    EditFieldLabel(text = "NAMA LENGKAP")
                    Spacer(Modifier.height(6.dp))
                    EditTextField(
                        value = uiState.fullName,
                        onValueChange = viewModel::onFullNameChange,
                        placeholder = "Nama lengkap Anda",
                        iconRes = R.drawable.person,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.clearFocus() }
                        )
                    )

                    Spacer(Modifier.height(20.dp))

                    // Email (read-only)
                    EditFieldLabel(text = "ALAMAT EMAIL")
                    Spacer(Modifier.height(6.dp))
                    EditTextField(
                        value = uiState.email,
                        onValueChange = {},
                        placeholder = "",
                        iconRes = R.drawable.email,
                        readOnly = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Email tidak dapat diubah",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Ganti Password Section ────────────────────────────────────────
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {
                    Text(
                        text = "Ganti Kata Sandi",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Biarkan kosong jika tidak ingin mengubah kata sandi",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 16.sp
                    )

                    Spacer(Modifier.height(16.dp))

                    // Password baru
                    EditFieldLabel(text = "KATA SANDI BARU")
                    Spacer(Modifier.height(6.dp))
                    EditTextField(
                        value = uiState.newPassword,
                        onValueChange = viewModel::onNewPasswordChange,
                        placeholder = "Min. 6 karakter",
                        iconRes = R.drawable.gembok_tutup,
                        isPassword = true,
                        passwordVisible = uiState.newPasswordVisible,
                        onPasswordVisibleToggle = viewModel::toggleNewPasswordVisibility,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.clearFocus() })
                    )

                    Spacer(Modifier.height(16.dp))

                    // Konfirmasi password
                    EditFieldLabel(text = "KONFIRMASI KATA SANDI")
                    Spacer(Modifier.height(6.dp))
                    EditTextField(
                        value = uiState.confirmPassword,
                        onValueChange = viewModel::onConfirmPasswordChange,
                        placeholder = "Ulangi kata sandi baru",
                        iconRes = R.drawable.gembok_tutup,
                        isPassword = true,
                        passwordVisible = uiState.confirmPasswordVisible,
                        onPasswordVisibleToggle = viewModel::toggleConfirmPasswordVisibility,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // ── Simpan Button ─────────────────────────────────────────────────
            val context = LocalContext.current
            Button(
                onClick = {
                    focusManager.clearFocus()
                    viewModel.saveProfile(context)
                },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBlue,
                    disabledContainerColor = PrimaryBlue.copy(alpha = 0.7f)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = "Simpan Perubahan",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        letterSpacing = 0.2.sp
                    )
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

// ─── Field Label ─────────────────────────────────────────────────────────────
@Composable
private fun EditFieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        color = LabelGray,
        letterSpacing = 1.2.sp
    )
}

// ─── Text Field ───────────────────────────────────────────────────────────────
@Composable
private fun EditTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    iconRes: Int,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordVisibleToggle: (() -> Unit)? = null,
    readOnly: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val visualTransformation = if (isPassword && !passwordVisible)
        androidx.compose.ui.text.input.PasswordVisualTransformation()
    else
        androidx.compose.ui.text.input.VisualTransformation.None

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        readOnly = readOnly,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(text = placeholder, color = Color(0xFFBEC3CC), fontSize = 14.sp)
        },
        leadingIcon = {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = if (readOnly) Color(0xFFD1D5DB) else Color(0xFFBEC3CC),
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
            focusedBorderColor = PrimaryBlue,
            unfocusedBorderColor = InputBorder,
            disabledBorderColor = InputBorder,
            focusedContainerColor = InputBackground,
            unfocusedContainerColor = InputBackground,
            disabledContainerColor = Color(0xFFF9FAFB),
            cursorColor = PrimaryBlue,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = if (readOnly) TextSecondary else TextPrimary,
            disabledTextColor = TextSecondary
        )
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EditProfileScreenPreview() {
    EditProfileScreen(
        navController = rememberNavController()
    )
}