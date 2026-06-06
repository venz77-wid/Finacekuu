package com.example.financeku.ViewModel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeku.Model.Transaction
import com.example.financeku.Supabase.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class SearchTransactionRaw(
    val id: String? = null,
    @SerialName("user_id")          val userId: String = "",
    @SerialName("category_id")      val categoryId: Int? = null,
    val title: String = "",
    val amount: Long = 0L,
    val type: String = "",
    @SerialName("transaction_date") val transactionDate: String = "",
    val note: String? = null,
    @SerialName("receipt_url")      val receiptUrl: String? = null,
    @SerialName("is_routine")       val isRoutine: Boolean = false,
    val categories: SearchCategoryName? = null
)

@Serializable
data class SearchCategoryName(val name: String? = null)

class SearchViewModel : ViewModel() {

    private val _results   = MutableStateFlow<List<Transaction>>(emptyList())
    val results: StateFlow<List<Transaction>> = _results

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun search(
        query: String,
        type: String,
        categoryIds: Set<Int>,
        startDate: String,
        endDate: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val userId = supabase.auth.currentUserOrNull()?.id ?: return@launch

                val raw = supabase.postgrest["transactions"]
                    .select(columns = io.github.jan.supabase.postgrest.query.Columns.raw(
                        "id, user_id, category_id, title, amount, type, transaction_date, note, receipt_url, is_routine, categories(name)"
                    )) {
                        filter {
                            eq("user_id", userId)
                            gte("transaction_date", startDate)
                            lte("transaction_date", endDate)
                            if (type != "Semua") {
                                eq("type", if (type == "Pemasukan") "pemasukan" else "pengeluaran")
                            }
                        }
                        order("transaction_date", Order.DESCENDING)
                        limit(200)
                    }
                    .decodeList<SearchTransactionRaw>()

                var filtered = raw.map { it.toTransaction() }

                // Filter by kategori
                if (categoryIds.isNotEmpty()) {
                    filtered = filtered.filter { it.categoryId in categoryIds }
                }

                // Filter by query teks (judul)
                if (query.isNotBlank()) {
                    val q = query.lowercase()
                    filtered = filtered.filter {
                        it.title.lowercase().contains(q) ||
                                it.categoryName?.lowercase()?.contains(q) == true ||
                                it.amount.toString().contains(q)
                    }
                }

                _results.value = filtered

            } catch (e: Exception) {
                e.printStackTrace()
                _results.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
}

private fun SearchTransactionRaw.toTransaction() = Transaction(
    id              = this.id,
    userId          = this.userId,
    categoryId      = this.categoryId,
    title           = this.title,
    amount          = this.amount,
    type            = this.type,
    transactionDate = this.transactionDate,
    note            = this.note,
    receiptUrl      = this.receiptUrl,
    isRoutine       = this.isRoutine,
    categoryName    = this.categories?.name
)