package com.example.financeku.ui.theme.Screen


import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.financeku.Model.Transaction
import com.example.financeku.R
import com.example.financeku.ViewModel.DetailTransaksiViewModel
import com.example.financeku.ViewModel.DetailTransaksiState
import androidx.compose.ui.graphics.vector.rememberVectorPainter

// ─── Warna ───────────────────────────────────────────────────────────────────
private val BgColor       = Color(0xFFF5F6FA)
private val White         = Color(0xFFFFFFFF)
private val TextPrimary   = Color(0xFF0D0D0D)
private val TextSecondary = Color(0xFF6B7280)
private val PrimaryBlue   = Color(0xFF1A56DB)
private val RedExpense    = Color(0xFFDC2626)
private val GreenIncome   = Color(0xFF16A34A)
private val CardBorder    = Color(0xFFEEEFF4)
private val DeleteBg      = Color(0xFFF3F4F6)
private val DeleteText    = Color(0xFF6B7280)

// ─── DetailTransaksiScreen ────────────────────────────────────────────────────
@Composable
fun DetailTransaksiScreen(
    transaction: Transaction,
    onBack: () -> Unit,
    onEdit: (Transaction) -> Unit,
    onDeleted: () -> Unit,
    viewModel: DetailTransaksiViewModel = viewModel()
) {
    val detailState by viewModel.state.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val isPemasukan = transaction.type == "pemasukan"
    val amountColor = if (isPemasukan) PrimaryBlue else PrimaryBlue
    val amountSign  = if (isPemasukan) "+" else "-"

    // Handle state
    LaunchedEffect(detailState) {
        when (detailState) {
            is DetailTransaksiState.Deleted -> {
                onDeleted()
                viewModel.resetState()
            }
            is DetailTransaksiState.Error -> {
                snackbarHostState.showSnackbar((detailState as DetailTransaksiState.Error).message)
                viewModel.resetState()
            }
            else -> {}
        }
    }

    // ── Dialog konfirmasi hapus ───────────────────────────────────────────────
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = White,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text("Hapus Transaksi?", fontWeight = FontWeight.Bold,
                    fontSize = 18.sp, color = TextPrimary)
            },
            text = {
                Text("Transaksi \"${transaction.title}\" akan dihapus permanen dan tidak bisa dikembalikan.",
                    fontSize = 14.sp, color = TextSecondary, lineHeight = 20.sp)
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        transaction.id?.let { viewModel.deleteTransaction(it) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Hapus", color = White, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDeleteDialog = false },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    Scaffold(
        containerColor = BgColor,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(snackbarData = data,
                    containerColor = Color(0xFFEF4444),
                    contentColor = White,
                    shape = RoundedCornerShape(12.dp))
            }
        },
        bottomBar = {
            // Bottom Navbar konsisten
            NavigationBar(
                containerColor = White, tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth().height(72.dp)
                    .border(BorderStroke(1.dp, CardBorder), shape = RectangleShape)
            ) {
                listOf("BERANDA" to Icons.Default.Home,
                    "STATISTIK" to Icons.Default.BarChart,
                    "PROFIL" to Icons.Default.Person).forEachIndexed { index, (label, icon) ->
                    NavigationBarItem(
                        selected = index == 0,
                        onClick = { if (index == 0) onBack() },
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
            // ── Top Bar ───────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Kembali",
                        tint = TextPrimary, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text("Detail", fontSize = 18.sp,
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

            // ── Header: Badge + Judul + Nominal ──────────────────────────────
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                // Badge kategori
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFE5E7EB))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = transaction.categoryName?.uppercase()
                            ?: if (isPemasukan) "PEMASUKAN" else "PENGELUARAN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary,
                        letterSpacing = 0.8.sp
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Judul transaksi
                Text(
                    text = transaction.title,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    lineHeight = 32.sp
                )

                Spacer(Modifier.height(8.dp))

                // Nominal
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$amountSign${formatRupiah(transaction.amount)}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryBlue
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "IDR",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Card: Tanggal & Waktu ─────────────────────────────────────────
            DetailCard(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null,
                        tint = TextSecondary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("TANGGAL & WAKTU", fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold, color = TextSecondary,
                        letterSpacing = 1.2.sp)
                }
                Spacer(Modifier.height(12.dp))
                Text(transaction.transactionDate, fontSize = 17.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (transaction.isRoutine) "• Rutin" else "• Tidak Rutin",
                    fontSize = 13.sp, color = TextSecondary
                )
            }

            // ── Card: Tipe Transaksi ──────────────────────────────────────────
            DetailCard(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(
                            if (isPemasukan) R.drawable.pemasukan_ else R.drawable.tagihan
                        ),
                        contentDescription = null,
                        tint = if (isPemasukan) GreenIncome else PrimaryBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("TIPE TRANSAKSI", fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold, color = TextSecondary,
                        letterSpacing = 1.2.sp)
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (isPemasukan) "Pemasukan" else "Pengeluaran",
                    fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = transaction.categoryName ?: "-",
                    fontSize = 13.sp, color = TextSecondary
                )
            }

            // ── Card: Lampiran / Resi ─────────────────────────────────────────
            if (!transaction.receiptUrl.isNullOrBlank()) {
                DetailCard(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = null,
                            tint = TextSecondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("LAMPIRAN", fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold, color = TextSecondary,
                            letterSpacing = 1.2.sp)
                        Spacer(Modifier.weight(1f))
                        Text("Lihat Kwitansi Lengkap", fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold, color = PrimaryBlue,
                            modifier = Modifier.clickable { /* TODO: buka full screen */ })
                    }
                    Spacer(Modifier.height(12.dp))
                    // Preview gambar resi
                    AsyncImage(
                        model = transaction.receiptUrl,
                        contentDescription = "Resi",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1F2937))
                    )
                }
            }

            // ── Card: Catatan ─────────────────────────────────────────────────
            if (!transaction.note.isNullOrBlank()) {
                DetailCard(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Notes, contentDescription = null,
                            tint = TextSecondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("CATATAN", fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold, color = TextSecondary,
                            letterSpacing = 1.2.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = transaction.note,
                        fontSize = 15.sp,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        color = TextPrimary,
                        lineHeight = 22.sp
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Tombol Ubah Transaksi ─────────────────────────────────────────
            Button(
                onClick = { onEdit(transaction) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(54.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = null,
                    tint = White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Ubah Transaksi", fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold, color = White)
            }

            Spacer(Modifier.height(10.dp))

            // ── Tombol Hapus Rekaman ──────────────────────────────────────────
            val isDeleting = detailState is DetailTransaksiState.Loading
            Button(
                onClick = { showDeleteDialog = true },
                enabled = !isDeleting,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(54.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE1E3E4),
                    disabledContainerColor = Color(0xFFE1E3E4).copy(alpha = 0.6f)
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                if (isDeleting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp),
                        color = TextSecondary, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null,
                        tint = DeleteText, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Hapus Rekaman", fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold, color = DeleteText)
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

// ─── Detail Card wrapper ──────────────────────────────────────────────────────
@Composable
private fun DetailCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, Color(0xFFEEEFF4))
    ) {
        Column(modifier = Modifier.padding(18.dp), content = content)
    }
}