package com.example.financeku.Navigation

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.financeku.Model.Transaction
import com.example.financeku.Supabase.supabase
import com.example.financeku.ui.theme.Screen.AddTransactionScreen
import com.example.financeku.ui.theme.Screen.AuthScreen
import com.example.financeku.ui.theme.Screen.DetailTransaksiScreen
import com.example.financeku.ui.theme.Screen.HomeScreen
import com.example.financeku.ui.theme.Screen.ProfileScreen
import com.example.financeku.ui.theme.Screen.EditProfileScreen
import com.example.financeku.ui.theme.Screen.PrivasiKeamananScreen
import com.example.financeku.ui.theme.Screen.SearchScreen
import io.github.jan.supabase.auth.auth
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.net.URLEncoder
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

private val AppJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults    = true
    isLenient         = true
}

object Routes {
    const val AUTH             = "auth"
    const val BERANDA          = "beranda"
    const val STATISTIK        = "statistik"
    const val PROFIL           = "profil"
    const val EDIT_PROFIL      = "edit_profil"
    const val TAMBAH_TRANSAKSI = "tambah_transaksi"
    const val SEARCH           = "search"
    const val PRIVASI_KEAMANAN = "privasi_keamanan"

    // Route dengan argument
    const val DETAIL_TRANSAKSI = "detail_transaksi/{trxJson}"
    const val EDIT_TRANSAKSI   = "edit_transaksi/{trxJson}"

    // Builder — encode Transaction jadi URL-safe string
    fun detailTransaksi(trx: Transaction): String {
        val json    = AppJson.encodeToString(trx)
        val encoded = URLEncoder.encode(json, StandardCharsets.UTF_8.toString())
        return "detail_transaksi/$encoded"
    }

    fun editTransaksi(trx: Transaction): String {
        val json    = AppJson.encodeToString(trx)
        val encoded = URLEncoder.encode(json, StandardCharsets.UTF_8.toString())
        return "edit_transaksi/$encoded"
    }
}

// ─── Helper decode ────────────────────────────────────────────────────────────
private fun decodeTransaction(encoded: String): Transaction? {
    return try {
        val json = URLDecoder.decode(encoded, StandardCharsets.UTF_8.toString())
        AppJson.decodeFromString<Transaction>(json)
    } catch (e: Exception) {
        null
    }
}

@Composable
fun AppNavigation() {
    val navController: NavHostController = rememberNavController()

    val startDestination = if (supabase.auth.currentSessionOrNull() != null)
        Routes.BERANDA else Routes.AUTH

    NavHost(navController = navController, startDestination = startDestination) {

        // ── Auth ──────────────────────────────────────────────────────────
        composable(Routes.AUTH) {
            AuthScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.BERANDA) {
                        popUpTo(Routes.AUTH) { inclusive = true }
                    }
                }
            )
        }

        // ── Beranda ───────────────────────────────────────────────────────
        composable(Routes.BERANDA) {
            HomeScreen(
                onAddTransaction = {
                    navController.navigate(Routes.TAMBAH_TRANSAKSI)
                },
                onTransactionClick = { trx ->
                    navController.navigate(Routes.detailTransaksi(trx))
                },
                onNavigateStatistik = {
                    navController.navigate(Routes.STATISTIK)
                },
                onNavigateProfil = {
                    navController.navigate(Routes.PROFIL)
                },
                onNavigateSearch = {
                    navController.navigate(Routes.SEARCH)
                }
            )
        }

        // ── Search ────────────────────────────────────────────────────────
        composable(Routes.SEARCH) {
            SearchScreen(
                navController = navController,
                onTransactionClick = { trx ->
                    navController.navigate(Routes.detailTransaksi(trx))
                }
            )
        }

        // ── Tambah Transaksi ──────────────────────────────────────────────
        composable(Routes.TAMBAH_TRANSAKSI) {
            AddTransactionScreen(
                onClose = { navController.popBackStack() },
                onSaved = {
                    navController.navigate(Routes.BERANDA) {
                        popUpTo(Routes.BERANDA) { inclusive = false }
                    }
                }
            )
        }

        // ── Detail Transaksi ──────────────────────────────────────────────
        composable(Routes.DETAIL_TRANSAKSI) { backStackEntry ->
            val encoded = backStackEntry.arguments?.getString("trxJson") ?: ""
            val trx     = decodeTransaction(encoded)

            if (trx != null) {
                DetailTransaksiScreen(
                    transaction = trx,
                    onBack      = { navController.popBackStack() },
                    onEdit      = { editTrx ->
                        navController.navigate(Routes.editTransaksi(editTrx))
                    },
                    onDeleted   = {
                        navController.navigate(Routes.BERANDA) {
                            popUpTo(Routes.BERANDA) { inclusive = false }
                        }
                    }
                )
            } else {
                // Fallback kalau decode gagal — balik ke home
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        // ── Edit Transaksi ────────────────────────────────────────────────
        composable(Routes.EDIT_TRANSAKSI) { backStackEntry ->
            val encoded = backStackEntry.arguments?.getString("trxJson") ?: ""
            val trx     = decodeTransaction(encoded)

            AddTransactionScreen(
                existingTransaction = trx,
                onClose = { navController.popBackStack() },
                onSaved = {
                    navController.navigate(Routes.BERANDA) {
                        popUpTo(Routes.BERANDA) { inclusive = false }
                    }
                }
            )
        }

        // ── Statistik ─────────────────────────────────────────────────────
        composable(Routes.STATISTIK) {
            com.example.financeku.ui.theme.Screen.StatistikScreen(
                navController = navController
            )
        }

        // ── Profil ────────────────────────────────────────────────────────
        composable(Routes.PROFIL) {
            ProfileScreen(
                navController = navController,
                onLogout = {
                    navController.navigate(Routes.AUTH) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // ── Edit Profil ───────────────────────────────────────────────────
        composable(Routes.EDIT_PROFIL) {
            EditProfileScreen(navController = navController)
        }

        composable(Routes.PRIVASI_KEAMANAN) {
            PrivasiKeamananScreen(navController = navController)
        }
    }
}