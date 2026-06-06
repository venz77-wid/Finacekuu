package com.example.financeku.ViewModel


import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeku.Supabase.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

data class EditProfileUiState(
    val fullName: String = "",
    val email: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val newPasswordVisible: Boolean = false,
    val confirmPasswordVisible: Boolean = false,
    val currentAvatarUrl: String? = null,
    val selectedAvatarUri: Uri? = null,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false
)

class EditProfileViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState

    init {
        loadCurrentProfile()
    }

    private fun loadCurrentProfile() {
        viewModelScope.launch {
            try {
                val user = supabase.auth.currentUserOrNull() ?: return@launch
                val data = supabase.postgrest["profiles"]
                    .select(Columns.list("full_name", "avatar_url")) {
                        filter { eq("id", user.id) }
                    }
                    .decodeSingle<ProfileData>()

                _uiState.update {
                    it.copy(
                        fullName = data.full_name,
                        email = user.email ?: "",
                        currentAvatarUrl = data.avatar_url
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun onFullNameChange(value: String) = _uiState.update { it.copy(fullName = value) }
    fun onNewPasswordChange(value: String) = _uiState.update { it.copy(newPassword = value) }
    fun onConfirmPasswordChange(value: String) = _uiState.update { it.copy(confirmPassword = value) }
    fun toggleNewPasswordVisibility() = _uiState.update { it.copy(newPasswordVisible = !it.newPasswordVisible) }
    fun toggleConfirmPasswordVisibility() = _uiState.update { it.copy(confirmPasswordVisible = !it.confirmPasswordVisible) }
    fun onAvatarSelected(uri: Uri) = _uiState.update { it.copy(selectedAvatarUri = uri) }
    fun clearMessage() = _uiState.update { it.copy(message = null) }

    fun saveProfile(context: Context) {
        val state = _uiState.value

        if (state.fullName.isBlank()) {
            _uiState.update { it.copy(message = "Nama tidak boleh kosong", isError = true) }
            return
        }

        if (state.newPassword.isNotBlank()) {
            if (state.newPassword.length < 6) {
                _uiState.update { it.copy(message = "Kata sandi minimal 6 karakter", isError = true) }
                return
            }
            if (state.newPassword != state.confirmPassword) {
                _uiState.update { it.copy(message = "Konfirmasi kata sandi tidak cocok", isError = true) }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val userId = supabase.auth.currentUserOrNull()?.id ?: return@launch

                // 1. Upload avatar jika ada
                var newAvatarUrl = state.currentAvatarUrl
                state.selectedAvatarUri?.let { uri ->
                    // Contoh upload ke Supabase Storage bucket "avatars"
                     val bytes = context.contentResolver.openInputStream(uri)?.readBytes() ?: return@let
                    val path = "$userId/$userId.jpg"
                     supabase.storage.from("avatars").upload(path, bytes)
                     {
                         upsert = true
                     }
                     newAvatarUrl = supabase.storage.from("avatars").publicUrl(path)
                }

                // 2. Update profil di tabel profiles
                supabase.postgrest["profiles"].update(
                    {
                        set("full_name", state.fullName.trim())
                        newAvatarUrl?.let { set("avatar_url", it) }
                    }
                ) {
                    filter { eq("id", userId) }
                }

                // 3. Update password jika diisi
                if (state.newPassword.isNotBlank()) {
                    supabase.auth.updateUser {
                        password = state.newPassword
                    }
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSaved = true,
                        message = "Profil berhasil diperbarui",
                        isError = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = "Gagal menyimpan: ${e.message}",
                        isError = true
                    )
                }
            }
        }
    }
}