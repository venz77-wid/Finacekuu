package com.example.financeku.ui.theme.Screen

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.financeku.ViewModel.HomeViewModel
import com.example.financeku.Model.Transaction
import com.example.financeku.R
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.ui.graphics.vector.rememberVectorPainter

// ─── Warna ───────────────────────────────────────────────────────────────────
private val BgColor        = Color(0xFFF5F6FA)
private val White          = Color(0xFFFFFFFF)
private val TextPrimary    = Color(0xFF0D0D0D)
private val TextSecondary  = Color(0xFF6B7280)
private val PrimaryBlue    = Color(0xFF1A56DB)
private val GreenIncome    = Color(0xFF16A34A)
private val GreenBg        = Color(0xFFDCFCE7)
private val RedExpense     = Color(0xFFDC2626)
private val RedBg          = Color(0xFFFFE4E6)
private val MintBg         = Color(0xFFE8F8F0)
private val MintLine       = Color(0xFF22C55E)
private val CardBorder     = Color(0xFFEEEFF4)

// ─── Format Rupiah ────────────────────────────────────────────────────────────
fun formatRupiah(amount: Long): String {
    val fmt = NumberFormat.getNumberInstance(Locale("id", "ID"))
    return "Rp ${fmt.format(amount)}"
}

// ─── Bottom Nav Item ──────────────────────────────────────────────────────────
enum class BottomNavItem(val label: String) {
    BERANDA("BERANDA"),
    STATISTIK("STATISTIK"),
    PROFIL("PROFIL")
}

// ─── HomeScreen ───────────────────────────────────────────────────────────────
@Composable
fun HomeScreen(
    onAddTransaction: () -> Unit = {},
    onTransactionClick: (Transaction) -> Unit = {},
    onNavigateStatistik: () -> Unit = {},
    onNavigateSearch: () -> Unit = {},
    onNavigateProfil: () -> Unit = {},
    viewModel: HomeViewModel = viewModel()
) {
    val transactions by viewModel.transactions.collectAsState()
    val totalBalance by viewModel.totalBalance.collectAsState()
    val totalIncome  by viewModel.totalIncome.collectAsState()
    val totalExpense by viewModel.totalExpense.collectAsState()
    val isLoading    by viewModel.isLoading.collectAsState()

    var selectedNav by remember { mutableStateOf(BottomNavItem.BERANDA) }

    // ── Draggable FAB state ───────────────────────────────────────────────────
    // Posisi awal: kanan bawah (akan di-update setelah kita tahu ukuran layar)
    var fabOffsetX by remember { mutableFloatStateOf(-1f) }
    var fabOffsetY by remember { mutableFloatStateOf(-1f) }
    var screenWidth  by remember { mutableFloatStateOf(0f) }
    var screenHeight by remember { mutableFloatStateOf(0f) }
    val fabSize = 56.dp
    val density = LocalDensity.current
    val fabSizePx = with(density) { fabSize.toPx() }

    LaunchedEffect(Unit) { viewModel.loadData() }

    Scaffold(
        containerColor = BgColor,
        // FAB dimatikan di Scaffold — kita render sendiri supaya bisa drag
        bottomBar = {
            BottomNavBar(
                selected = selectedNav,
                onSelect = { item ->
                    selectedNav = item
                    when (item) {
                        BottomNavItem.STATISTIK -> onNavigateStatistik()
                        BottomNavItem.PROFIL    -> onNavigateProfil()
                        else -> {}
                    }
                }
            )
        }
    ) { innerPadding ->

        // Box luar: menampung LazyColumn + FAB draggable sekaligus
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .onGloballyPositioned { coords ->
                    screenWidth  = coords.size.width.toFloat()
                    screenHeight = coords.size.height.toFloat()
                    // Set posisi awal FAB ke pojok kanan bawah sekali saja
                    if (fabOffsetX < 0f && screenWidth > 0f) {
                        fabOffsetX = screenWidth  - fabSizePx - with(density) { 16.dp.toPx() }
                        fabOffsetY = screenHeight - fabSizePx - with(density) { 16.dp.toPx() }
                    }
                }
        ) {
            // ── Konten utama ─────────────────────────────────────────────────
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 88.dp)
            ) {
                item { TopBar( onNavigateSearch = onNavigateSearch ) }
                item { SaldoSection(totalBalance = totalBalance) }
                item { IncomeExpenseRow(totalIncome = totalIncome, totalExpense = totalExpense) }
                item { MomentumCard() }
                item { AktivitasHeader(onLihatSemua = { }) }

                if (isLoading) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = PrimaryBlue, strokeWidth = 2.dp)
                        }
                    }
                } else if (transactions.isEmpty()) {
                    item { EmptyTransactions() }
                } else {
                    items(transactions.take(10)) { trx ->
                        TransactionItem(
                            transaction = trx,
                            onClick = { onTransactionClick(trx) }
                        )
                    }
                }
            }

            // ── Draggable FAB ─────────────────────────────────────────────────
            if (fabOffsetX >= 0f) {
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(fabOffsetX.toInt(), fabOffsetY.toInt())
                        }
                        .size(fabSize)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                // Geser posisi
                                val newX = fabOffsetX + dragAmount.x
                                val newY = fabOffsetY + dragAmount.y
                                // Batasi dalam layar
                                fabOffsetX = newX.coerceIn(0f, screenWidth  - fabSizePx)
                                fabOffsetY = newY.coerceIn(0f, screenHeight - fabSizePx)
                            }
                        }
                ) {
                    FloatingActionButton(
                        onClick = onAddTransaction,
                        containerColor = PrimaryBlue,
                        contentColor = White,
                        shape = CircleShape,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Tambah Transaksi",
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}

// ─── Top Bar ──────────────────────────────────────────────────────────────────
@Composable
private fun TopBar( onNavigateSearch: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFF334155)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.financeku),
                contentDescription = "Logo Financeku",
                modifier = Modifier.size(46.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Text("Financeku", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(Modifier.weight(1f))
        Icon(Icons.Default.Search, contentDescription = "Cari",
            tint = TextPrimary, modifier = Modifier.size(24.dp).clickable { onNavigateSearch() })
    }
}

// ─── Saldo Section ────────────────────────────────────────────────────────────
@Composable
private fun SaldoSection(totalBalance: Long) {
    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
        Text("SALDO TOTAL", fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
            color = TextSecondary, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(8.dp))
        Text("Rp", fontSize = 44.sp, fontWeight = FontWeight.ExtraBold,
            color = PrimaryBlue, lineHeight = 48.sp)
        Text(
            text = formatRupiah(totalBalance).removePrefix("Rp "),
            fontSize = 44.sp, fontWeight = FontWeight.ExtraBold,
            color = PrimaryBlue, lineHeight = 52.sp
        )
    }
}

// ─── Income / Expense Row ─────────────────────────────────────────────────────
@Composable
private fun IncomeExpenseRow(totalIncome: Long, totalExpense: Long) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Pemasukan — background hijau muda
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFe7fbe7)),
            border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Icon(painter = painterResource(R.drawable.down_sign),
                    contentDescription = null, tint = GreenIncome,
                    modifier = Modifier.size(18.dp))
                Spacer(Modifier.height(6.dp))
                Text("PEMASUKAN", fontSize = 9.sp, fontWeight = FontWeight.Bold,
                    color = GreenIncome, letterSpacing = 1.sp)
                Spacer(Modifier.height(4.dp))
                Text("+${formatRupiah(totalIncome)}", fontSize = 14.sp,
                    fontWeight = FontWeight.Bold, color = GreenIncome,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        // Pengeluaran — background merah muda
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFfbf4f4)),
            border = BorderStroke(1.dp, Color(0xFFFECACA)),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Icon(painter = painterResource(R.drawable.up_sign),
                    contentDescription = null, tint = RedExpense,
                    modifier = Modifier.size(18.dp))
                Spacer(Modifier.height(6.dp))
                Text("PENGELUARAN", fontSize = 9.sp, fontWeight = FontWeight.Bold,
                    color = RedExpense, letterSpacing = 1.sp)
                Spacer(Modifier.height(4.dp))
                Text("-${formatRupiah(totalExpense)}", fontSize = 14.sp,
                    fontWeight = FontWeight.Bold, color = RedExpense,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

// ─── Momentum Keuangan Card ───────────────────────────────────────────────────
@Composable
private fun MomentumCard() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MintBg),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(110.dp)) {
            Column(
                modifier = Modifier.weight(1f)
                    .padding(start = 20.dp, top = 20.dp, bottom = 16.dp)
            ) {
                Text("Momentum Keuangan", fontSize = 15.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                Text("Tabungan Anda tumbuh\n12% lebih cepat dibanding\nbulan lalu.",
                    fontSize = 11.sp, color = TextSecondary, lineHeight = 16.sp)
            }
            Canvas(
                modifier = Modifier.width(120.dp).fillMaxHeight()
                    .padding(end = 8.dp, bottom = 8.dp, top = 28.dp)
            ) {
                val w = size.width; val h = size.height
                val path = Path().apply {
                    moveTo(0f, h * 0.75f)
                    cubicTo(w*0.2f, h*0.80f, w*0.35f, h*0.60f, w*0.5f, h*0.45f)
                    cubicTo(w*0.65f, h*0.30f, w*0.80f, h*0.20f, w, h*0.05f)
                }
                val fillPath = Path().apply {
                    addPath(path); lineTo(w, h); lineTo(0f, h); close()
                }
                drawPath(fillPath, color = MintLine.copy(alpha = 0.15f))
                drawPath(path, color = MintLine, style = Stroke(width = 2.5f))
            }
        }
    }
}

// ─── Aktivitas Header ─────────────────────────────────────────────────────────
@Composable
private fun AktivitasHeader(onLihatSemua: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Text("Aktivitas\nTerbaru", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold,
            color = TextPrimary, lineHeight = 30.sp, modifier = Modifier.weight(1f))
        Text("Lihat\nSemua", fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            color = PrimaryBlue, textAlign = TextAlign.End, lineHeight = 18.sp,
            modifier = Modifier.padding(bottom = 2.dp).clickable { onLihatSemua() })
    }
}

// ─── Transaction Item — dibungkus Card ───────────────────────────────────────
@Composable
private fun TransactionItem(transaction: Transaction, onClick: () -> Unit = {}) {
    val isPemasukan = transaction.type == "pemasukan"
    val amountColor = if (isPemasukan) GreenIncome else RedExpense
    val amountText  = if (isPemasukan) "+${formatRupiah(transaction.amount)}"
    else "-${formatRupiah(transaction.amount)}"

    val iconRes: Int = when (transaction.categoryId) {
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isPemasukan) GreenBg else Color(0xFFF3F4F6)),
                contentAlignment = Alignment.Center
            ) {
                Icon(painter = painterResource(id = iconRes), contentDescription = null,
                    tint = if (isPemasukan) GreenIncome else TextSecondary,
                    modifier = Modifier.size(22.dp))
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(transaction.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                    color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(3.dp))
                Text(
                    "${transaction.categoryName ?: if (isPemasukan) "Pemasukan" else "Pengeluaran"} • ${transaction.transactionDate}",
                    fontSize = 12.sp, color = TextSecondary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            Text(amountText, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                color = amountColor, textAlign = TextAlign.End)
        }
    }
}

// ─── Empty State ──────────────────────────────────────────────────────────────
@Composable
private fun EmptyTransactions() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(painter = painterResource(R.drawable.receipt), contentDescription = null,
            tint = Color(0xFFD1D5DB), modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        Text("Belum ada transaksi", fontSize = 15.sp,
            color = TextSecondary, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        Text("Ketuk + untuk mencatat transaksi pertama",
            fontSize = 13.sp, color = Color(0xFFBEC3CC))
    }
}

// ─── Bottom Nav Bar ───────────────────────────────────────────────────────────
@Composable
private fun BottomNavBar(
    selected: BottomNavItem,
    onSelect: (BottomNavItem) -> Unit
) {
    NavigationBar(
        containerColor = White,
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .border(BorderStroke(1.dp, CardBorder), shape = RectangleShape)
    ) {
        BottomNavItem.entries.forEach { item ->
            val isSelected = item == selected
            NavigationBarItem(
                selected = isSelected,
                onClick = { onSelect(item) },
                icon = {
                    Box(
                        modifier = if (isSelected)
                            Modifier.clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFEEF2FF))
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        else Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = when (item) {
                                BottomNavItem.BERANDA   -> rememberVectorPainter(Icons.Default.Home)
                                BottomNavItem.STATISTIK -> painterResource(R.drawable.statistik)
                                BottomNavItem.PROFIL    -> rememberVectorPainter(Icons.Default.Person)
                            },
                            contentDescription = item.label,
                            modifier = Modifier.size(22.dp),
                            tint = if (isSelected) PrimaryBlue else Color(0xFF9CA3AF)
                        )
                    }
                },
                label = {
                    Text(item.label, fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) PrimaryBlue else Color(0xFF9CA3AF),
                        letterSpacing = 0.5.sp)
                },
                colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent)
            )
        }
    }
}