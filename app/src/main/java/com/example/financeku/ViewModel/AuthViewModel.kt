package com.example.financeku.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeku.Supabase.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.Google
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Email dan kata sandi tidak boleh kosong")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                supabase.auth.signInWith(Email) {
                    this.email = email.trim()
                    this.password = password
                }
                _authState.value = AuthState.Success
            } catch (e: Exception) {
                val message = when {
                    e.message?.contains("Invalid login credentials") == true ->
                        "Email atau kata sandi salah"
                    e.message?.contains("Email not confirmed") == true ->
                        "Email belum dikonfirmasi, cek inbox kamu"
                    e.message?.contains("network") == true ->
                        "Tidak ada koneksi internet"
                    else -> "Login gagal: ${e.message}"
                }
                _authState.value = AuthState.Error(message)
            }
        }
    }

    fun register(fullName: String, email: String, password: String, confirmPassword: String) {
        if (fullName.isBlank() || email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Semua kolom wajib diisi")
            return
        }
        if (password != confirmPassword) {
            _authState.value = AuthState.Error("Kata sandi tidak cocok")
            return
        }
        if (password.length < 6) {
            _authState.value = AuthState.Error("Kata sandi minimal 6 karakter")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                supabase.auth.signUpWith(Email) {
                    this.email = email.trim()
                    this.password = password
                    data = kotlinx.serialization.json.buildJsonObject {
                        put("full_name", kotlinx.serialization.json.JsonPrimitive(fullName.trim()))
                    }
                }
                _authState.value = AuthState.Success
            } catch (e: Exception) {
                val message = when {
                    e.message?.contains("already registered") == true ->
                        "Email sudah terdaftar"
                    e.message?.contains("invalid email") == true ->
                        "Format email tidak valid"
                    e.message?.contains("Password should be") == true ->
                        "Kata sandi minimal 6 karakter"
                    else -> "Registrasi gagal: ${e.message}"
                }
                _authState.value = AuthState.Error(message)
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}