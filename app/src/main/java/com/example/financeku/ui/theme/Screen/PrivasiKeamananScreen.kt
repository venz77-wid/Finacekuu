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
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.navigation.NavController

private val BgColor       = Color(0xFFF0F4F8)
private val White         = Color(0xFFFFFFFF)
private val TextPrimary   = Color(0xFF111827)
private val TextSecondary = Color(0xFF6B7280)
private val PrimaryBlue   = Color(0xFF1A56DB)
private val IconTeal      = Color(0xFF0D9488)
private val CardBorder    = Color(0xFFEEEFF4)
private val GreenSafe     = Color(0xFF22C55E)
private val GreenSafeBg   = Color(0xFFDCFCE7)

@Composable
fun PrivasiKeamananScreen(navController: NavController) {
    Scaffold(containerColor = BgColor) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // ── Top Bar ───────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Kembali",
                        tint = TextPrimary, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text("Financeku", fontSize = 18.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)
            }

            // ── Header ────────────────────────────────────────────────────────
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                Text("KEAMANAN DATA", fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold, color = TextSecondary,
                    letterSpacing = 1.5.sp)
                Spacer(Modifier.height(6.dp))
                Text("Privasi &\nKeamanan", fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold, color = TextPrimary,
                    lineHeight = 34.sp)
                Spacer(Modifier.height(6.dp))
                Text("Komitmen kami menjaga data keuangan Anda.",
                    fontSize = 13.sp, color = TextSecondary)
            }

            Spacer(Modifier.height(20.dp))

            // ── Badge aman ────────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(50))
                    .background(GreenSafeBg)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null,
                    tint = GreenSafe, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Data Anda dilindungi & terenkripsi",
                    fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    color = GreenSafe)
            }

            Spacer(Modifier.height(20.dp))

            // ── Seksi konten ──────────────────────────────────────────────────
            val sections = listOf(
                Triple(
                    Icons.Default.Lock,
                    "Enkripsi End-to-End",
                    "Seluruh data transaksi dan informasi pribadi Anda dienkripsi menggunakan standar AES-256 sebelum dikirim ke server kami. Ini berarti bahkan tim teknis Financeku tidak dapat membaca data mentah Anda tanpa kunci dekripsi yang hanya Anda miliki."
                ),
                Triple(
                    Icons.Default.Storage,
                    "Penyimpanan Data yang Aman",
                    "Data Anda disimpan di infrastruktur cloud yang tersertifikasi ISO 27001 dengan sistem backup otomatis setiap 24 jam. Server kami berlokasi di pusat data berkeamanan tinggi dengan pengawasan 24/7 dan akses fisik yang sangat terbatas."
                ),
                Triple(
                    Icons.Default.Visibility,
                    "Tidak Ada Penjualan Data",
                    "Kami berkomitmen penuh untuk tidak pernah menjual, menyewakan, atau berbagi data pribadi dan data keuangan Anda kepada pihak ketiga untuk tujuan komersial. Data Anda adalah milik Anda sepenuhnya."
                ),
                Triple(
                    Icons.Default.PhoneAndroid,
                    "Autentikasi Aman",
                    "Financeku mendukung autentikasi dua faktor (2FA) dan kunci biometrik seperti sidik jari maupun pengenalan wajah untuk memastikan hanya Anda yang dapat mengakses akun. Setiap sesi login dipantau untuk mendeteksi aktivitas mencurigakan."
                ),
                Triple(
                    Icons.Default.History,
                    "Log Aktivitas",
                    "Kami mencatat setiap aktivitas login dan perubahan data secara terperinci sehingga Anda dapat memantau penggunaan akun kapan saja. Jika ada aktivitas yang tidak Anda kenali, Anda dapat melaporkan dan memblokir sesi tersebut secara langsung."
                ),
                Triple(
                    Icons.Default.DeleteForever,
                    "Hak Penghapusan Data",
                    "Anda memiliki hak penuh untuk meminta penghapusan seluruh data pribadi dan data transaksi dari sistem kami kapan saja. Permintaan penghapusan akan diproses dalam 7 hari kerja sesuai regulasi perlindungan data yang berlaku."
                ),
                Triple(
                    Icons.Default.Update,
                    "Pembaruan Keamanan Berkala",
                    "Tim keamanan kami secara rutin melakukan audit, penetration testing, dan pembaruan sistem untuk menutup celah keamanan terbaru. Anda akan diberitahu melalui notifikasi aplikasi jika ada pembaruan keamanan yang penting."
                ),
                Triple(
                    Icons.Default.ContactSupport,
                    "Hubungi Tim Keamanan",
                    "Jika Anda menemukan kerentanan keamanan atau memiliki kekhawatiran terkait privasi data Anda, jangan ragu untuk menghubungi tim keamanan kami melalui email security@financeku.id. Kami berkomitmen merespons setiap laporan dalam 1×24 jam."
                )
            )

            sections.forEach { (icon, title, body) ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(0.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFEFF6FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null,
                                tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(title, fontSize = 14.sp,
                                fontWeight = FontWeight.Bold, color = TextPrimary)
                            Spacer(Modifier.height(6.dp))
                            Text(body, fontSize = 13.sp,
                                color = TextSecondary, lineHeight = 20.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Footer ────────────────────────────────────────────────────────
            Text(
                text = "Kebijakan privasi ini terakhir diperbarui pada 26 Mei 2026. Dengan menggunakan Financeku, Anda menyetujui seluruh ketentuan privasi dan keamanan yang berlaku.",
                fontSize = 11.sp,
                color = Color(0xFF9CA3AF),
                textAlign = TextAlign.Center,
                lineHeight = 16.sp,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}