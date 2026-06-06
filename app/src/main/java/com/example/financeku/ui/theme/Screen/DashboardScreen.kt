package com.example.financeku.ui.theme.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.financeku.Supabase.supabase
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

private val BackgroundColor = Color(0xFFF0F4F8)
private val PrimaryBlue     = Color(0xFF1A56DB)
private val TextPrimary     = Color(0xFF111827)
private val TextSecondary   = Color(0xFF6B7280)
private val GreenSuccess    = Color(0xFF22C55E)

@Composable
fun DashboardScreen(onLogout: () -> Unit) {
    val user = supabase.auth.currentUserOrNull()
    val email = user?.email ?: "Pengguna"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Icon sukses
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(GreenSuccess.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = GreenSuccess,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Login Berhasil!",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Selamat datang di Financeku",
                    fontSize = 14.sp,
                    color = TextSecondary
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = email,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryBlue
                )

                Spacer(Modifier.height(28.dp))

                Button(
                    onClick = {
                        kotlinx.coroutines.GlobalScope.launch {
                            supabase.auth.signOut()
                        }
                        onLogout()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Keluar", fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }
        }
    }
}
