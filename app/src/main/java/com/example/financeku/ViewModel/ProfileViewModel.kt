package com.example.financeku.ViewModel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeku.Supabase.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data class ProfileData(
    val id: String,
    val full_name: String,
    val avatar_url: String? = null
) {
    val fullName get() = full_name
    val avatarUrl get() = avatar_url
    // Email diambil dari auth session
    var email: String = ""
}

class ProfileViewModel : ViewModel() {

    private val _profile = MutableStateFlow<ProfileData?>(null)
    val profile: StateFlow<ProfileData?> = _profile

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            try {
                val userId = supabase.auth.currentUserOrNull()?.id ?: return@launch
                val email  = supabase.auth.currentUserOrNull()?.email ?: ""

                val data = supabase.postgrest["profiles"]
                    .select(Columns.list("id", "full_name", "avatar_url")) {
                        filter { eq("id", userId) }
                    }
                    .decodeSingle<ProfileData>()

                _profile.value = data.apply { this.email = email }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun refresh() {
        loadProfile()
    }


    fun logout() {
        viewModelScope.launch {
            try {
                supabase.auth.signOut()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}