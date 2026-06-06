package com.example.financeku.ViewModel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeku.Supabase.supabase
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class DetailTransaksiState {
    object Idle    : DetailTransaksiState()
    object Loading : DetailTransaksiState()
    object Deleted : DetailTransaksiState()
    data class Error(val message: String) : DetailTransaksiState()
}

class DetailTransaksiViewModel : ViewModel() {

    private val _state = MutableStateFlow<DetailTransaksiState>(DetailTransaksiState.Idle)
    val state: StateFlow<DetailTransaksiState> = _state

    fun deleteTransaction(transactionId: String) {
        viewModelScope.launch {
            _state.value = DetailTransaksiState.Loading
            try {
                supabase.postgrest["transactions"]
                    .delete {
                        filter { eq("id", transactionId) }
                    }
                _state.value = DetailTransaksiState.Deleted
            } catch (e: Exception) {
                _state.value = DetailTransaksiState.Error(
                    "Gagal menghapus transaksi: ${e.message}"
                )
            }
        }
    }

    fun resetState() {
        _state.value = DetailTransaksiState.Idle
    }
}