package com.example.financeku.ui.theme.Screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.financeku.R
import com.example.financeku.ViewModel.AddTransactionViewModel
import com.example.financeku.ViewModel.AddTransactionState
import java.text.SimpleDateFormat
import java.util.*


private val BgColor       = Color(0xFFF5F6FA)
private val White         = Color(0xFFFFFFFF)
private val TextPrimary   = Color(0xFF0D0D0D)
private val TextSecondary = Color(0xFF6B7280)
private val PrimaryBlue   = Color(0xFF1A56DB)
private val InputBg       = Color(0xFFFFFFFF)
private val InputBorder   = Color(0xFFE5E7EB)
private val LabelColor    = Color(0xFF6B7280)
private val ErrorRed      = Color(0xFFEF4444)

data class CategoryItem(val id: Int, val name: String)

val CATEGORIES = listOf(
    CategoryItem(1,  "Gaya Hidup"),
    CategoryItem(2,  "Makanan"),
    CategoryItem(3,  "Transportasi"),
    CategoryItem(4,  "Tagihan"),
    CategoryItem(5,  "Belanja"),
    CategoryItem(6,  "Hiburan"),
    CategoryItem(7,  "Kesehatan"),
    CategoryItem(8,  "Tempat Tinggal"),
    CategoryItem(9,  "Pemasukan"),
    CategoryItem(10, "Lainnya")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    onClose: () -> Unit,
    onSaved: () -> Unit,
    existingTransaction: com.example.financeku.Model.Transaction? = null,
    viewModel: AddTransactionViewModel = viewModel()
) {
    val isEditMode = existingTransaction != null

    var selectedType     by remember { mutableStateOf(existingTransaction?.type ?: "pengeluaran") }
    var amountInput      by remember { mutableStateOf(existingTransaction?.amount?.toString() ?: "") }
    var titleInput       by remember { mutableStateOf(existingTransaction?.title ?: "") }
    var selectedCategory by remember {
        mutableStateOf(
            CATEGORIES.firstOrNull { it.id == existingTransaction?.categoryId } ?: CATEGORIES[0]
        )
    }
    var selectedDate     by remember { mutableStateOf(
        existingTransaction?.transactionDate
            ?: SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).format(Date())
    )}
    var imageUri         by remember { mutableStateOf<Uri?>(null) }

    var showDatePicker   by remember { mutableStateOf(false) }
    var showCategoryDrop by remember { mutableStateOf(false) }

    val saveState by viewModel.saveState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(selectedType) {
        if (selectedType == "pemasukan") {
            selectedCategory = CATEGORIES.first { it.id == 9 }
        } else {
            if (selectedCategory.id == 9) selectedCategory = CATEGORIES[0]
        }
    }

    LaunchedEffect(saveState) {
        when (saveState) {
            is AddTransactionState.Success -> {
                onSaved()
                viewModel.resetState()
            }
            is AddTransactionState.Error -> {
                snackbarHostState.showSnackbar((saveState as AddTransactionState.Error).message)
                viewModel.resetState()
            }
            else -> {}
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> uri?.let { imageUri = it } }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                        cal.timeInMillis = millis
                        selectedDate = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
                            .format(cal.time)
                    }
                    showDatePicker = false
                }) {
                    Text("OK", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal", color = TextSecondary)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = White)
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    selectedDayContainerColor = PrimaryBlue,
                    todayDateBorderColor = PrimaryBlue
                )
            )
        }
    }

    Scaffold(
        containerColor = BgColor,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ErrorRed,
                    contentColor = White,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = White,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .border(BorderStroke(1.dp, Color(0xFFEEEFF4)), shape = RectangleShape)
            ) {
                listOf("BERANDA" to Icons.Default.Home,
                    "STATISTIK" to Icons.Default.BarChart,
                    "PROFIL" to Icons.Default.Person).forEachIndexed { index, (label, icon) ->
                    NavigationBarItem(
                        selected = index == 0,
                        onClick = { if (index == 0) onClose() },
                        icon = {
                            Box(
                                modifier = if (index == 0)
                                    Modifier.clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFEEF2FF))
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                else Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = label,
                                    modifier = Modifier.size(22.dp),
                                    tint = if (index == 0) PrimaryBlue else Color(0xFF9CA3AF))
                            }
                        },
                        label = {
                            Text(label, fontSize = 10.sp,
                                fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Normal,
                                color = if (index == 0) PrimaryBlue else Color(0xFF9CA3AF),
                                letterSpacing = 0.5.sp)
                        },
                        colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup",
                        tint = TextPrimary, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text("Financeku", fontSize = 18.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape)
                        .background(Color(0xFF334155)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.financeku),
                        contentDescription = "Logo Financeku",
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = if (isEditMode) "UBAH TRANSAKSI" else "BUKU TRANSAKSI",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold, color = TextSecondary,
                    letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isEditMode) "Ubah detail\ntransaksi Anda." else "Catat kisah\nkeuangan Anda.",
                    fontSize = 30.sp, fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF005BBF), lineHeight = 36.sp)
            }

            Spacer(Modifier.height(24.dp))

            TypeTabSwitcher(
                selected = selectedType,
                onSelect = { selectedType = it }
            )

            Spacer(Modifier.height(20.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(0.dp),
                border = BorderStroke(1.dp, InputBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("JUMLAH ENTRI", fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold, color = TextSecondary,
                        letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Rp", fontSize = 28.sp,
                            fontWeight = FontWeight.Bold, color = TextPrimary)
                        Spacer(Modifier.width(12.dp))
                        BasicAmountInput(
                            value = amountInput,
                            onValueChange = { new ->
                                val filtered = new.filter { it.isDigit() }
                                amountInput = filtered
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                FormLabel("JUDUL")
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    placeholder = {
                        Text("misal: Langganan Kopi Bulanan",
                            color = Color(0xFFBEC3CC), fontSize = 14.sp)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = InputBorder,
                        focusedContainerColor = InputBg,
                        unfocusedContainerColor = InputBg,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = PrimaryBlue
                    )
                )

                Spacer(Modifier.height(16.dp))

                // Kategori Dropdown
                FormLabel("KATEGORI")
                Spacer(Modifier.height(6.dp))
                ExposedDropdownMenuBox(
                    expanded = showCategoryDrop,
                    onExpandedChange = { showCategoryDrop = it }
                ) {
                    OutlinedTextField(
                        value = selectedCategory.name,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = {
                            Icon(
                                if (showCategoryDrop) Icons.Default.KeyboardArrowUp
                                else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = TextSecondary
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = InputBorder,
                            focusedContainerColor = InputBg,
                            unfocusedContainerColor = InputBg,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = showCategoryDrop,
                        onDismissRequest = { showCategoryDrop = false },
                        modifier = Modifier.background(White)
                    ) {
                        // Filter kategori: sembunyikan "Pemasukan" di tab pengeluaran
                        val filteredCategories = if (selectedType == "pengeluaran")
                            CATEGORIES.filter { it.id != 9 }
                        else
                            CATEGORIES

                        filteredCategories.forEach { cat ->
                            DropdownMenuItem(
                                text = {
                                    Text(cat.name, fontSize = 14.sp,
                                        color = if (cat == selectedCategory) PrimaryBlue
                                        else TextPrimary,
                                        fontWeight = if (cat == selectedCategory)
                                            FontWeight.SemiBold else FontWeight.Normal)
                                },
                                onClick = {
                                    selectedCategory = cat
                                    showCategoryDrop = false
                                },
                                modifier = Modifier.background(
                                    if (cat == selectedCategory)
                                        Color(0xFFEEF2FF) else White
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Tanggal
                FormLabel("TANGGAL")
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = selectedDate,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = {
                        Icon(Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.clickable { showDatePicker = true })
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = InputBorder,
                        focusedContainerColor = InputBg,
                        unfocusedContainerColor = InputBg,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    enabled = false // readOnly + clickable via Box workaround
                )
                // Invisible clickable overlay supaya tap anywhere buka calendar
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .height(0.dp) // zero height, overlay di atas TextField
                )

                Spacer(Modifier.height(20.dp))

                // Resi & Media
                FormLabel("RESI & MEDIA")
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Upload box
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                BorderStroke(1.5.dp, Color(0xFFD1D5DB)),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .background(White)
                            .clickable { imagePickerLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddAPhoto,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(28.dp))
                            Spacer(Modifier.height(6.dp))
                            Text("Unggah Gambar",
                                fontSize = 11.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium)
                        }
                    }

                    // Preview gambar yang dipilih
                    if (imageUri != null) {
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1F2937))
                        ) {
                            AsyncImage(
                                model = imageUri,
                                contentDescription = "Resi",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            // Tombol hapus gambar
                            IconButton(
                                onClick = { imageUri = null },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(24.dp)
                                    .padding(4.dp)
                            ) {
                                Icon(Icons.Default.Close,
                                    contentDescription = "Hapus",
                                    tint = White,
                                    modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            // ── Simpan Transaksi Button ───────────────────────────────────────
            val context = LocalContext.current
            val isLoading = saveState is AddTransactionState.Loading
            Button(
                onClick = {
                    val amount = amountInput.toLongOrNull() ?: 0L
                    viewModel.saveTransaction(
                        type            = selectedType,
                        amount          = amount,
                        title           = titleInput,
                        categoryId      = selectedCategory.id,
                        transactionDate = selectedDate,
                        imageUri        = imageUri,
                        context         = context,
                        existingId      = existingTransaction?.id
                    )
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBlue,
                    disabledContainerColor = PrimaryBlue.copy(alpha = 0.6f)
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = White,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = if (isEditMode) "Simpan Perubahan" else "Simpan Transaksi",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = White)
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

// ─── Tab Switcher Pengeluaran / Pemasukan ─────────────────────────────────────
@Composable
private fun TypeTabSwitcher(selected: String, onSelect: (String) -> Unit) {
    Box(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFFE5E7EB))
    ) {
        // Sliding pill
        val offsetFraction = if (selected == "pengeluaran") 0f else 1f
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // Gunakan scope BoxWithConstraints secara eksplisit
            val halfW = this.maxWidth / 2
            val anim by animateFloatAsState(
                targetValue = offsetFraction,
                animationSpec = spring(dampingRatio = 0.75f, stiffness = 400f),
                label = "tab"
            )

            Box(
                modifier = Modifier
                    .offset(x = halfW * anim)
                    .width(halfW)
                    .fillMaxHeight()
                    .padding(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(White)
            )
        }


        Row(Modifier.fillMaxSize()) {
            listOf("pengeluaran" to "Pengeluaran", "pemasukan" to "Pemasukan").forEach { (key, label) ->
                val isActive = selected == key
                val textColor by animateColorAsState(
                    if (isActive) TextPrimary else TextSecondary, label = "color"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            indication = null,
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        ) { onSelect(key) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, fontSize = 15.sp,
                        fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                        color = textColor)
                }
            }
        }
    }
}

// ─── Amount Input ─────────────────────────────────────────────────────────────
@Composable
private fun BasicAmountInput(value: String, onValueChange: (String) -> Unit) {
    val display = if (value.isEmpty()) "0" else value
    OutlinedTextField(
        value = if (value.isEmpty()) "" else value,
        onValueChange = onValueChange,
        placeholder = {
            Text("0", fontSize = 44.sp,
                fontWeight = FontWeight.Light,
                color = Color(0xFFD1D5DB))
        },
        textStyle = androidx.compose.ui.text.TextStyle(
            fontSize = 44.sp,
            fontWeight = FontWeight.Light,
            color = if (value.isEmpty()) Color(0xFFD1D5DB) else TextPrimary
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.width(200.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            cursorColor = PrimaryBlue,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = if (value.isEmpty()) Color(0xFFD1D5DB) else TextPrimary
        )
    )
}

// ─── Form Label ───────────────────────────────────────────────────────────────
@Composable
private fun FormLabel(text: String) {
    Text(text = text, fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        color = LabelColor,
        letterSpacing = 1.2.sp)
}