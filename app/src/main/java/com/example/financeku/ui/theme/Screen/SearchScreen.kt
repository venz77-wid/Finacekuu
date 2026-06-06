package com.example.financeku.ui.theme.Screen


import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.financeku.Model.Transaction
import com.example.financeku.Navigation.Routes
import com.example.financeku.R
import com.example.financeku.ViewModel.SearchViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// ─── Warna ───────────────────────────────────────────────────────────────────
private val BgColor       = Color(0xFFF5F6FA)
private val White         = Color(0xFFFFFFFF)
private val TextPrimary   = Color(0xFF0D0D0D)
private val TextSecondary = Color(0xFF6B7280)
private val PrimaryBlue   = Color(0xFF1A56DB)
private val CardBorder    = Color(0xFFEEEFF4)
private val GreenIncome   = Color(0xFF16A34A)
private val GreenBg       = Color(0xFFDCFCE7)
private val RedExpense    = Color(0xFFDC2626)
private val InputBorder   = Color(0xFFE5E7EB)

// ─── Kategori chip data ───────────────────────────────────────────────────────
data class CategoryChip(val id: Int, val name: String, val iconRes: Int)

@Composable
fun SearchScreen(
    navController: NavController,
    onTransactionClick: (Transaction) -> Unit = {},
    viewModel: SearchViewModel = viewModel()
) {
    // ── Filter state ──────────────────────────────────────────────────────────
    var query              by remember { mutableStateOf("") }
    var selectedType       by remember { mutableStateOf("Semua") } // Semua | Pemasukan | Pengeluaran
    var selectedCategoryIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var showDatePicker     by remember { mutableStateOf(false) }

    val today       = remember { LocalDate.now() }
    var startDate   by remember { mutableStateOf(today.withDayOfMonth(1)) }
    var endDate     by remember { mutableStateOf(today) }

    val results    by viewModel.results.collectAsState()
    val isLoading  by viewModel.isLoading.collectAsState()

    // Reload saat filter berubah
    LaunchedEffect(query, selectedType, selectedCategoryIds, startDate, endDate) {
        viewModel.search(
            query       = query,
            type        = selectedType,
            categoryIds = selectedCategoryIds,
            startDate   = startDate.toString(),
            endDate     = endDate.toString()
        )
    }

    val categories = listOf(
        CategoryChip(1, "Gaya Hidup",     R.drawable.gaya_hidup),
        CategoryChip(2, "Makanan",        R.drawable.makanan),
        CategoryChip(3, "Transportasi",   R.drawable.transportasi),
        CategoryChip(4, "Tagihan",        R.drawable.tagihan),
        CategoryChip(5, "Belanja",        R.drawable.belanja),
        CategoryChip(6, "Hiburan",        R.drawable.hiburan),
        CategoryChip(7, "Kesehatan",      R.drawable.kesehatan),
        CategoryChip(8, "Tempat Tinggal", R.drawable.tempat_tinggal),
        CategoryChip(10,"Lainnya",        R.drawable.lainnya)
    )

    // Group hasil berdasarkan tanggal
    val grouped = remember(results) {
        results.groupBy { it.transactionDate }
            .toSortedMap(compareByDescending { it })
    }

    // ── Date range picker dialog ──────────────────────────────────────────────
    if (showDatePicker) {
        DateRangePickerDialog(
            initialStart = startDate,
            initialEnd   = endDate,
            onConfirm    = { s, e -> startDate = s; endDate = e; showDatePicker = false },
            onDismiss    = { showDatePicker = false }
        )
    }

    Scaffold(
        containerColor = BgColor,
        bottomBar = {
            BottomNavBar(navController = navController, currentRoute = Routes.BERANDA)
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {

            // ── Top Bar ───────────────────────────────────────────────────────
            item {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape)
                            .background(Color(0xFF334155)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null,
                            tint = White, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("Financeku", fontSize = 18.sp,
                        fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.Search, contentDescription = null,
                        tint = PrimaryBlue, modifier = Modifier.size(24.dp))
                }
            }

            // ── Page Header ───────────────────────────────────────────────────
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    Text("Cari Transaksi", fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text("Temukan narasi di balik pola pengeluaran Anda.",
                        fontSize = 13.sp, color = TextSecondary)
                }
                Spacer(Modifier.height(20.dp))
            }

            // ── Search Bar ────────────────────────────────────────────────────
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text("Cari merchant, tag, atau nominal...",
                            color = Color(0xFFBEC3CC), fontSize = 14.sp)
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null,
                            tint = TextSecondary, modifier = Modifier.size(20.dp))
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Hapus",
                                    tint = TextSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(50),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = InputBorder,
                        focusedContainerColor = White,
                        unfocusedContainerColor = White,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = PrimaryBlue
                    )
                )
                Spacer(Modifier.height(16.dp))
            }

            // ── Filter: Jenis Transaksi ───────────────────────────────────────
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(0.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "JENIS TRANSAKSI", fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold, color = TextSecondary,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Semua", "Pemasukan", "Pengeluaran").forEach { type ->
                                val isActive = type == selectedType
                                Box(
                                    modifier = Modifier
                                        .weight(1f)                          // ← tambah weight
                                        .clip(RoundedCornerShape(50))
                                        .background(if (isActive) PrimaryBlue else Color(0xFFF3F4F6))
                                        .clickable { selectedType = type }
                                        .padding(horizontal = 8.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        type, fontSize = 12.sp,
                                        fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (isActive) White else TextSecondary,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // ── Filter: Pilih Periode ─────────────────────────────────────────
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(0.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("PILIH PERIODE", fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold, color = TextSecondary,
                                letterSpacing = 1.2.sp)
                            Spacer(Modifier.height(8.dp))
                            val fmt = DateTimeFormatter.ofPattern("dd MMM, yyyy",
                                Locale("id", "ID"))
                            Text(
                                "${startDate.format(fmt)} — ${endDate.format(fmt)}",
                                fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = "Pilih tanggal",
                                tint = PrimaryBlue, modifier = Modifier.size(24.dp))
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // ── Filter: Fokus Kategori ────────────────────────────────────────
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(0.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("FOKUS KATEGORI", fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold, color = TextSecondary,
                                letterSpacing = 1.2.sp, modifier = Modifier.weight(1f))
                            if (selectedCategoryIds.isNotEmpty()) {
                                Text("${selectedCategoryIds.size} TERPILIH", fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold, color = PrimaryBlue,
                                    letterSpacing = 0.5.sp)
                            }
                        }
                        Spacer(Modifier.height(12.dp))

                        // Chip grid (wrap row pakai FlowRow alternatif manual)
                        val rows = categories.chunked(2)
                        rows.forEach { rowCats ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowCats.forEach { cat ->
                                    val isSelected = selectedCategoryIds.contains(cat.id)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                if (isSelected) GreenBg else Color(0xFFF3F4F6)
                                            )
                                            .border(
                                                BorderStroke(
                                                    1.dp,
                                                    if (isSelected) GreenIncome else Color.Transparent
                                                ),
                                                shape = RoundedCornerShape(50)
                                            )
                                            .clickable {
                                                selectedCategoryIds =
                                                    if (isSelected) selectedCategoryIds - cat.id
                                                    else selectedCategoryIds + cat.id
                                            }
                                            .padding(horizontal = 12.dp, vertical = 7.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                painter = painterResource(cat.iconRes),
                                                contentDescription = null,
                                                tint = if (isSelected) GreenIncome else TextSecondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(Modifier.width(5.dp))
                                            Text(cat.name, fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.SemiBold
                                                else FontWeight.Normal,
                                                color = if (isSelected) GreenIncome else TextSecondary)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            // ── Header Hasil ──────────────────────────────────────────────────
            item {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Hasil", fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold, color = TextPrimary,
                        modifier = Modifier.weight(1f))
                    Text("Menampilkan ${results.size} transaksi",
                        fontSize = 12.sp, color = TextSecondary)
                }
                Spacer(Modifier.height(12.dp))
            }

            // ── Loading ───────────────────────────────────────────────────────
            if (isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryBlue, strokeWidth = 2.dp)
                    }
                }
            } else if (results.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.SearchOff, contentDescription = null,
                            tint = Color(0xFFD1D5DB), modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("Tidak ada transaksi ditemukan", fontSize = 15.sp,
                            color = TextSecondary, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(4.dp))
                        Text("Coba ubah filter atau kata kunci pencarian",
                            fontSize = 13.sp, color = Color(0xFFBEC3CC))
                    }
                }
            } else {
                // ── Grouped by date ───────────────────────────────────────────
                grouped.forEach { (date, trxList) ->
                    // Date header
                    item(key = "header_$date") {
                        Text(
                            text = formatDateHeader(date),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                        )
                    }
                    // Transaction items
                    items(items = trxList, key = { it.id ?: it.hashCode().toString() }) { trx ->
                        SearchTransactionItem(
                            transaction = trx,
                            onClick = { onTransactionClick(trx) }
                        )
                    }
                }
            }
        }
    }
}

// ─── Search Transaction Item ──────────────────────────────────────────────────
@Composable
private fun SearchTransactionItem(
    transaction: Transaction,
    onClick: () -> Unit
) {
    val isPemasukan = transaction.type == "pemasukan"
    val amountColor = if (isPemasukan) GreenIncome else RedExpense
    val amountText  = if (isPemasukan) "+${formatRupiah(transaction.amount)}"
    else "-${formatRupiah(transaction.amount)}"

    val iconRes = when (transaction.categoryId) {
        1 -> R.drawable.gaya_hidup
        2 -> R.drawable.makanan
        3 -> R.drawable.transportasi
        4 -> R.drawable.tagihan
        5 -> R.drawable.belanja
        6 -> R.drawable.hiburan
        7 -> R.drawable.kesehatan
        8 -> R.drawable.tempat_tinggal
        9 -> R.drawable.pemasukan_
        else -> R.drawable.lainnya
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(1.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape)
                    .background(if (isPemasukan) GreenBg else Color(0xFFF3F4F6)),
                contentAlignment = Alignment.Center
            ) {
                Icon(painter = painterResource(iconRes), contentDescription = null,
                    tint = if (isPemasukan) GreenIncome else TextSecondary,
                    modifier = Modifier.size(22.dp))
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(transaction.title, fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold, color = TextPrimary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(3.dp))
                Text(
                    "${transaction.categoryName ?: if (isPemasukan) "Pemasukan" else "Pengeluaran"} • ${transaction.transactionDate}",
                    fontSize = 12.sp, color = TextSecondary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            Text(amountText, fontSize = 14.sp,
                fontWeight = FontWeight.Bold, color = amountColor)
        }
    }
}

// ─── Date Range Picker Dialog ─────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateRangePickerDialog(
    initialStart: LocalDate,
    initialEnd: LocalDate,
    onConfirm: (LocalDate, LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initialStart.toEpochDay() * 86400000L,
        initialSelectedEndDateMillis   = initialEnd.toEpochDay() * 86400000L
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val s = state.selectedStartDateMillis
                val e = state.selectedEndDateMillis
                if (s != null && e != null) {
                    onConfirm(
                        LocalDate.ofEpochDay(s / 86400000L),
                        LocalDate.ofEpochDay(e / 86400000L)
                    )
                } else onDismiss()
            }) {
                Text("OK", color = PrimaryBlue, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextSecondary)
            }
        },
        colors = DatePickerDefaults.colors(containerColor = White)
    ) {
        DateRangePicker(
            state = state,
            modifier = Modifier.height(500.dp),
            colors = DatePickerDefaults.colors(
                selectedDayContainerColor = PrimaryBlue,
                todayDateBorderColor = PrimaryBlue,
                dayInSelectionRangeContainerColor = PrimaryBlue.copy(alpha = 0.15f)
            )
        )
    }
}

// ─── Helpers ──────────────────────────────────────────────────────────────────
private fun formatDateHeader(dateStr: String): String {
    return try {
        val date  = LocalDate.parse(dateStr)
        val today = LocalDate.now()
        when (date) {
            today            -> "HARI INI, ${date.dayOfMonth} ${
                date.month.getDisplayName(TextStyle.SHORT, Locale("id"))
                    .uppercase()}"
            today.minusDays(1) -> "KEMARIN, ${date.dayOfMonth} ${
                date.month.getDisplayName(TextStyle.SHORT, Locale("id"))
                    .uppercase()}"
            else             -> "${date.dayOfMonth} ${
                date.month.getDisplayName(TextStyle.SHORT, Locale("id"))
                    .uppercase()} ${date.year}"
        }
    } catch (_: Exception) { dateStr }
}