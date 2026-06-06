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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.financeku.R
import com.example.financeku.ViewModel.StatistikViewModel
import com.example.financeku.ViewModel.CategoryStat
import java.text.NumberFormat
import java.util.Locale

// ─── Warna ───────────────────────────────────────────────────────────────────
private val BgColor       = Color(0xFFF5F6FA)
private val White         = Color(0xFFFFFFFF)
private val TextPrimary   = Color(0xFF0D0D0D)
private val TextSecondary = Color(0xFF6B7280)
private val PrimaryBlue   = Color(0xFF1A56DB)
private val GreenLine     = Color(0xFF22C55E)
private val GreenBadgeBg  = Color(0xFFDCFCE7)
private val GreenBadgeTxt = Color(0xFF16A34A)
private val CardBorder    = Color(0xFFEEEFF4)

// Bar colors per kategori (urutan sesuai CATEGORIES)
private val barColors = listOf(
    Color(0xFF8B5CF6), // Gaya Hidup
    Color(0xFFF59E0B), // Makanan
    Color(0xFF3B82F6), // Transportasi
    Color(0xFFEF4444), // Tagihan
    Color(0xFFEC4899), // Belanja
    Color(0xFF14B8A6), // Hiburan
    Color(0xFF10B981), // Kesehatan
    Color(0xFFF97316), // Tempat Tinggal
    Color(0xFF22C55E), // Pemasukan
    Color(0xFF6B7280)  // Lainnya
)

fun getBarColor(categoryId: Int?): Color {
    return barColors.getOrElse((categoryId ?: 10) - 1) { Color(0xFF6B7280) }
}

@Composable
fun StatistikScreen(
    navController: NavController,
    viewModel: StatistikViewModel = viewModel()
) {
    var selectedPeriod by remember { mutableStateOf("Mingguan") }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadData(selectedPeriod)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val totalExpense     by viewModel.totalExpense.collectAsState()
    val categoryStats    by viewModel.categoryStats.collectAsState()
    val weeklyPoints     by viewModel.weeklyPoints.collectAsState()
    val isLoading        by viewModel.isLoading.collectAsState()

    LaunchedEffect(selectedPeriod) {
        viewModel.loadData(selectedPeriod)
    }

    val topCategory = categoryStats.firstOrNull()

    Scaffold(
        containerColor = BgColor,
        bottomBar = {
            BottomNavBar(navController = navController, currentRoute = "statistik")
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
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape)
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
                Text("Financeku", fontSize = 18.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)
            }

            // ── Header + Period Toggle ────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("WAWASAN KEUANGAN", fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold, color = TextSecondary,
                        letterSpacing = 1.2.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Statistik", fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                }
                // Period toggle
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFE5E7EB))
                        .padding(4.dp)
                ) {
                    listOf("Mingguan", "Bulanan").forEach { period ->
                        val isActive = period == selectedPeriod
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (isActive) White else Color.Transparent)
                                .clickable { selectedPeriod = period }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(period, fontSize = 13.sp,
                                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isActive) TextPrimary else TextSecondary)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(48.dp),
                    contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryBlue, strokeWidth = 2.dp)
                }
            } else {
                // ── Chart Card ────────────────────────────────────────────────
                Card(
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(0.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        // Header card
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Total Pengeluaran", fontSize = 13.sp,
                                    color = TextSecondary)
                                Spacer(Modifier.height(4.dp))
                                Text(formatRupiah(totalExpense), fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold, color = TextPrimary)
                            }
                            // Badge persentase
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(GreenBadgeBg)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.ArrowDownward, contentDescription = null,
                                        tint = GreenBadgeTxt, modifier = Modifier.size(12.dp))
                                    Spacer(Modifier.width(2.dp))
                                    Text("12.5%", fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold, color = GreenBadgeTxt)
                                }
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        // Line Chart
                        LineChart(
                            points = weeklyPoints,
                            modifier = Modifier.fillMaxWidth().height(140.dp)
                        )

                        Spacer(Modifier.height(8.dp))

                        // Label hari
                        Row(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            val labels = if (selectedPeriod == "Mingguan") {
                                val monday = java.time.LocalDate.now()
                                    .with(java.time.DayOfWeek.MONDAY)
                                val fmt = java.time.format.DateTimeFormatter.ofPattern("dd")
                                (0..6).map {
                                    listOf("SEN","SEL","RAB","KAM","JUM","SAB","MIN")[it] +
                                            "\n${monday.plusDays(it.toLong()).format(fmt)}"
                                }
                            }
                            else
                                listOf("MG1", "MG2", "MG3", "MG4")
                            labels.forEach { label ->
                                Text(label, fontSize = 10.sp, color = TextSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // ── Highlight Pengeluaran Terbesar ────────────────────────────
                if (topCategory != null) {
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(PrimaryBlue)
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Teks kiri
                            Column(modifier = Modifier.weight(1f)) {
                                Text("PENGELUARAN\nTERBESAR", fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = White.copy(alpha = 0.75f),
                                    letterSpacing = 1.sp, lineHeight = 14.sp)
                                Spacer(Modifier.height(8.dp))
                                Text(topCategory.categoryName, fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold, color = White,
                                    lineHeight = 26.sp)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "${topCategory.percentage.toInt()}% dari total anggaran bulan ini",
                                    fontSize = 12.sp, color = White.copy(alpha = 0.75f),
                                    lineHeight = 16.sp
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            // Kotak nominal kanan
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(White.copy(alpha = 0.2f))
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Rp", fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold, color = White)
                                    Text(
                                        formatRupiah(topCategory.totalAmount)
                                            .removePrefix("Rp "),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold, color = White,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // ── Rincian Pengeluaran ───────────────────────────────────────
                Text("RINCIAN PENGELUARAN", fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold, color = TextSecondary,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(horizontal = 20.dp))

                Spacer(Modifier.height(12.dp))

                categoryStats.forEach { stat ->
                    CategoryStatItem(stat = stat)
                }

                Spacer(Modifier.height(20.dp))

                // ── Saran Editorial ───────────────────────────────────────────
                Card(
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                    elevation = CardDefaults.cardElevation(0.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null,
                                tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Saran Editorial", fontSize = 15.sp,
                                fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                        Spacer(Modifier.height(12.dp))

                        if (topCategory != null) {
                            val pct = topCategory.percentage.toInt()
                            androidx.compose.ui.text.buildAnnotatedString {
                                append("Pengeluaran terbesar kamu ada di kategori ")
                                pushStyle(androidx.compose.ui.text.SpanStyle(
                                    fontWeight = FontWeight.Bold, color = TextPrimary))
                                append(topCategory.categoryName)
                                pop()
                                append(" sebesar ")
                                pushStyle(androidx.compose.ui.text.SpanStyle(
                                    fontWeight = FontWeight.Bold, color = PrimaryBlue))
                                append("$pct% dari total")
                                pop()
                                append(". Pertimbangkan untuk mengalokasikan sebagian ke ")
                                pushStyle(androidx.compose.ui.text.SpanStyle(
                                    fontWeight = FontWeight.Bold, color = GreenBadgeTxt))
                                append("tabungan")
                                pop()
                                append(" agar keuangan tetap sehat.")
                            }.let { annotated ->
                                Text(text = annotated, fontSize = 13.sp,
                                    color = TextSecondary, lineHeight = 20.sp)
                            }
                        } else {
                            Text("Belum ada data pengeluaran untuk periode ini.",
                                fontSize = 13.sp, color = TextSecondary, lineHeight = 20.sp)
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

// ─── Line Chart ───────────────────────────────────────────────────────────────
@Composable
fun LineChart(points: List<Float>, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas

        val w = size.width
        val h = size.height
        val maxVal = points.max().coerceAtLeast(1f)
        val minVal = 0f
        val range  = (maxVal - minVal).coerceAtLeast(1f)

        val stepX = w / (points.size - 1).toFloat()

        fun xAt(i: Int) = i * stepX
        fun yAt(v: Float) = h - ((v - minVal) / range) * h * 0.85f - h * 0.05f

        val coords = points.mapIndexed { i, v -> Offset(xAt(i), yAt(v)) }

        // Fill area
        val fillPath = Path().apply {
            moveTo(coords.first().x, h)
            coords.forEachIndexed { i, pt ->
                if (i == 0) lineTo(pt.x, pt.y)
                else {
                    val prev = coords[i - 1]
                    val cx = (prev.x + pt.x) / 2f
                    cubicTo(cx, prev.y, cx, pt.y, pt.x, pt.y)
                }
            }
            lineTo(coords.last().x, h)
            close()
        }
        drawPath(fillPath, brush = Brush.verticalGradient(
            colors = listOf(GreenLine.copy(alpha = 0.18f), Color.Transparent),
            startY = 0f, endY = h
        ))

        // Line
        val linePath = Path().apply {
            coords.forEachIndexed { i, pt ->
                if (i == 0) moveTo(pt.x, pt.y)
                else {
                    val prev = coords[i - 1]
                    val cx = (prev.x + pt.x) / 2f
                    cubicTo(cx, prev.y, cx, pt.y, pt.x, pt.y)
                }
            }
        }
        drawPath(linePath, color = GreenLine, style = Stroke(width = 2.5f,
            cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Dot di titik tertinggi
        coords.forEachIndexed { i, pt ->
            if (points[i] > 0f) {
                drawCircle(color = GreenLine, radius = 5f, center = pt)
                drawCircle(color = Color.White, radius = 3f, center = pt)
            }
        }
    }
}

// ─── Category Stat Item ───────────────────────────────────────────────────────
@Composable
private fun CategoryStatItem(stat: CategoryStat) {
    val barColor = getBarColor(stat.categoryId)

    Card(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
        border = BorderStroke(1.dp, Color(0xFFEEEFF4))
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Icon kategori
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape)
                        .background(barColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    val iconRes = when (stat.categoryId) {
                        1 -> R.drawable.gaya_hidup
                        2 -> R.drawable.makanan
                        3 -> R.drawable.transportasi
                        4 -> R.drawable.tagihan
                        5 -> R.drawable.belanja
                        6 -> R.drawable.hiburan
                        7 -> R.drawable.kesehatan
                        8 -> R.drawable.tempat_tinggal
                        else -> R.drawable.lainnya
                    }
                    Icon(painter = painterResource(iconRes), contentDescription = null,
                        tint = barColor, modifier = Modifier.size(20.dp))
                }

                Spacer(Modifier.width(12.dp))

                Text(stat.categoryName, fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold, color = Color(0xFF0D0D0D),
                    modifier = Modifier.weight(1f))

                Column(horizontalAlignment = Alignment.End) {
                    Text("${stat.percentage.toInt()}%", fontSize = 14.sp,
                        fontWeight = FontWeight.Bold, color = Color(0xFF0D0D0D))
                    Text(formatRupiah(stat.totalAmount), fontSize = 11.sp,
                        color = Color(0xFF6B7280))
                }
            }

            Spacer(Modifier.height(10.dp))

            // Progress bar
            Box(
                modifier = Modifier.fillMaxWidth().height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFE5E7EB))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = (stat.percentage / 100f).coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(barColor)
                )
            }
        }
    }
}