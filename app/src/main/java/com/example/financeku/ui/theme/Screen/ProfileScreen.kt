package com.example.financeku.ui.theme.Screen


import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.financeku.Navigation.Routes
import com.example.financeku.R
import com.example.financeku.ViewModel.ProfileViewModel

// ─── Warna (konsisten dengan AuthScreen) ─────────────────────────────────────
private val BackgroundColor = Color(0xFFF0F4F8)
private val SurfaceColor    = Color(0xFFFFFFFF)
private val PrimaryBlue     = Color(0xFF1A56DB)
private val TextPrimary     = Color(0xFF111827)
private val TextSecondary   = Color(0xFF6B7280)
private val InputBorder     = Color(0xFFE5E7EB)
private val DangerRed       = Color(0xFFEF4444)
private val IconTeal        = Color(0xFF0D9488)
private val IconBlue        = Color(0xFF3B82F6)
private val IconAmber       = Color(0xFFF59E0B)

@Composable
fun ProfileScreen(
    navController: NavController,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val profile by viewModel.profile.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        containerColor = BackgroundColor,
        bottomBar = { BottomNavBar(navController = navController, currentRoute = "profil") }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // ── Top App Bar ────────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.financeku),
                    contentDescription = "Logo Financeku",
                    modifier = Modifier.size(36.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Financeku",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            // ── Avatar + Name + Email ─────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFE5E7EB)),
                    contentAlignment = Alignment.Center
                ) {
                    if (profile?.avatarUrl != null) {
                        AsyncImage(
                            model = "${profile?.avatarUrl}?t=${System.currentTimeMillis()}",
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            painter = painterResource(R.drawable.person),
                            contentDescription = "Avatar",
                            tint = TextSecondary,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = profile?.fullName ?: "Memuat...",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    letterSpacing = (-0.5).sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = profile?.email ?: "",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }

            // ── Pengaturan Akun Card ───────────────────────────────────────────
            SectionCard(title = "Pengaturan Akun") {

                // Edit Profil
                SettingsItem(
                    iconBg = Color(0xFFEFF6FF),
                    iconTint = IconBlue,
                    iconRes = R.drawable.person,
                    title = "Edit Profil",
                    subtitle = "Ubah nama dan foto profil Anda",
                    trailing = { ChevronTrailing() },
                    onClick = { navController.navigate("edit_profil") }
                )

                ItemDivider()

                // Privasi & Keamanan
                SettingsItem(
                    iconBg = Color(0xFFF0FDF4),
                    iconTint = IconTeal,
                    iconRes = R.drawable.gembok_tutup,
                    title = "Privasi & Keamanan",
                    subtitle = "Kunci biometrik dan enkripsi",
                    trailing = { ChevronTrailing() },
                    onClick = { navController.navigate(Routes.PRIVASI_KEAMANAN) }
                )

                ItemDivider()

                // Notifikasi
                SettingsItem(
                    iconBg = Color(0xFFFFFBEB),
                    iconTint = IconAmber,
                    iconRes = R.drawable.notification,
                    title = "Notifikasi",
                    subtitle = "Peringatan anggaran dan ringkasan mingguan",
                    trailing = { ChevronTrailing() },
                    onClick = { /* TODO */ }
                )
            }

            Spacer(Modifier.height(20.dp))

            // ── Zona Bahaya Card ──────────────────────────────────────────────
            SectionCard(title = "Zona Bahaya", titleColor = DangerRed) {
                SettingsItem(
                    iconBg = Color(0xFFFEF2F2),
                    iconTint = DangerRed,
                    iconRes = R.drawable.logout,
                    title = "Keluar",
                    subtitle = null,
                    trailing = {
                        Text(
                            text = "SESI AKTIF",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DangerRed,
                            letterSpacing = 0.5.sp
                        )
                    },
                    titleColor = DangerRed,
                    onClick = {
                        viewModel.logout()
                        onLogout()
                    }
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

// ─── Section Card ─────────────────────────────────────────────────────────────
@Composable
private fun SectionCard(
    title: String,
    titleColor: Color = Color(0xFF374151),
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = titleColor,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                content()
            }
        }
    }
}

// ─── Settings Item ────────────────────────────────────────────────────────────
@Composable
private fun SettingsItem(
    iconBg: Color,
    iconTint: Color,
    iconRes: Int,
    title: String,
    subtitle: String?,
    trailing: @Composable () -> Unit,
    titleColor: Color = TextPrimary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = titleColor
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(Modifier.width(8.dp))
        trailing()
    }
}

@Composable
private fun ChevronTrailing() {
    Icon(
        painter = painterResource(R.drawable.panah),
        contentDescription = null,
        tint = Color(0xFFD1D5DB),
        modifier = Modifier.size(15.dp)
    )
}

@Composable
private fun ItemDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 70.dp),
        color = InputBorder,
        thickness = 0.5.dp
    )
}

// ─── Bottom Nav Bar ───────────────────────────────────────────────────────────
@Composable
fun BottomNavBar(navController: NavController, currentRoute: String) {
    val items = listOf(
        Routes.BERANDA   to "BERANDA",
        Routes.STATISTIK to "STATISTIK",
        Routes.PROFIL    to "PROFIL"
    )

    NavigationBar(
        containerColor = SurfaceColor,
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .border(BorderStroke(1.dp, Color(0xFFEEEFF4)), shape = RectangleShape)
    ) {
        items.forEach { (route, label) ->
            val selected = currentRoute == route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (!selected) navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Box(
                        modifier = if (selected) Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFEEF2FF))
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                        else Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = when (route) {
                                Routes.BERANDA   -> rememberVectorPainter(Icons.Default.Home)
                                Routes.STATISTIK -> painterResource(R.drawable.statistik)
                                else             -> rememberVectorPainter(Icons.Default.Person)
                            },
                            contentDescription = label,
                            tint = if (selected) PrimaryBlue else Color(0xFF9CA3AF),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                label = {
                    Text(label, fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) PrimaryBlue else Color(0xFF9CA3AF),
                        letterSpacing = 0.5.sp)
                },
                colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfileScreenPreview() {
    ProfileScreen(
        navController = rememberNavController(),
        onLogout = {}
    )
}