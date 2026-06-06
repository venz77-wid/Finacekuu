package com.example.financeku.ViewModel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeku.Model.Transaction
import com.example.financeku.Supabase.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

sealed class AddTransactionState {
    object Idle    : AddTransactionState()
    object Loading : AddTransactionState()
    object Success : AddTransactionState()
    data class Error(val message: String) : AddTransactionState()
}

class AddTransactionViewModel : ViewModel() {

    private val _saveState = MutableStateFlow<AddTransactionState>(AddTransactionState.Idle)
    val saveState: StateFlow<AddTransactionState> = _saveState

    fun saveTransaction(
        type: String,
        amount: Long,
        title: String,
        categoryId: Int,
        transactionDate: String,
        imageUri: Uri?,
        context: Context? = null,
        existingId: String? = null
    ) {
        if (title.isBlank()) {
            _saveState.value = AddTransactionState.Error("Judul transaksi wajib diisi")
            return
        }
        if (amount <= 0L) {
            _saveState.value = AddTransactionState.Error("Jumlah harus lebih dari 0")
            return
        }

        viewModelScope.launch {
            _saveState.value = AddTransactionState.Loading
            try {
                val userId = supabase.auth.currentUserOrNull()?.id
                    ?: throw Exception("Sesi login habis, silakan login ulang")

                // Upload gambar jika ada
                var receiptUrl: String? = null
                if (imageUri != null && context != null) {
                    try {
                        val bytes = context.contentResolver
                            .openInputStream(imageUri)?.readBytes()
                        if (bytes != null) {
                            val fileName = "receipts/$userId/${UUID.randomUUID()}.jpg"
                            supabase.storage["receipts"].upload(
                                path = fileName, data = bytes
                            ) {
                                upsert = false
                            }
                            receiptUrl = supabase.storage["receipts"].publicUrl(fileName)
                        }
                    } catch (_: Exception) { }
                }

                // Konversi tanggal MM/dd/yyyy → yyyy-MM-dd
                val formattedDate = try {
                    val inputFmt  = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
                    val outputFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    outputFmt.format(inputFmt.parse(transactionDate) ?: Date())
                } catch (_: Exception) {
                    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                }

                if (existingId != null) {
                    // ── MODE UPDATE ────────────────────────────────────────
                    val updateData = Transaction(
                        id              = existingId,
                        userId          = userId,
                        categoryId      = categoryId,
                        title           = title.trim(),
                        amount          = amount,
                        type            = type,
                        transactionDate = formattedDate,
                        receiptUrl      = receiptUrl,
                        isRoutine       = false
                    )
                    supabase.postgrest["transactions"]
                        .update(updateData) {
                            filter { eq("id", existingId) }
                        }
                } else {
                    // ── MODE INSERT ────────────────────────────────────────
                    val newTransaction = Transaction(
                        userId          = userId,
                        categoryId      = categoryId,
                        title           = title.trim(),
                        amount          = amount,
                        type            = type,
                        transactionDate = formattedDate,
                        receiptUrl      = receiptUrl,
                        isRoutine       = false
                    )
                    supabase.postgrest["transactions"].insert(newTransaction)
                }

                _saveState.value = AddTransactionState.Success

            } catch (e: Exception) {
                val message = when {
                    e.message?.contains("session") == true ->
                        "Sesi login habis, silakan login ulang"
                    e.message?.contains("network") == true ->
                        "Tidak ada koneksi internet"
                    else -> "Gagal menyimpan: ${e.message}"
                }
                _saveState.value = AddTransactionState.Error(message)
            }
        }
    }

    fun resetState() {
        _saveState.value = AddTransactionState.Idle
    }
}