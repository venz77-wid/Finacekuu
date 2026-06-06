package com.example.financeku.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeku.Model.Transaction
import com.example.financeku.Supabase.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

// Data class dengan join ke categories
@Serializable
data class TransactionWithCategory(
    val id: String? = null,
    @SerialName("user_id")         val userId: String = "",
    @SerialName("category_id")     val categoryId: Int? = null,
    val title: String = "",
    val amount: Long = 0L,
    val type: String = "",
    @SerialName("transaction_date") val transactionDate: String = "",
    val note: String? = null,
    @SerialName("receipt_url")     val receiptUrl: String? = null,
    @SerialName("is_routine")      val isRoutine: Boolean = false,
    val categories: CategoryName? = null
)

@Serializable
data class CategoryName(
    val name: String? = null
)

class HomeViewModel : ViewModel() {

    private val _transactions  = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions

    private val _totalBalance  = MutableStateFlow(0L)
    val totalBalance: StateFlow<Long> = _totalBalance

    private val _totalIncome   = MutableStateFlow(0L)
    val totalIncome: StateFlow<Long> = _totalIncome

    private val _totalExpense  = MutableStateFlow(0L)
    val totalExpense: StateFlow<Long> = _totalExpense

    private val _isLoading     = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage  = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun loadData() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val userId = supabase.auth.currentUserOrNull()?.id ?: return@launch

                // Fetch transaksi + nama kategori via foreign key
                val result = supabase.postgrest["transactions"]
                    .select(columns = io.github.jan.supabase.postgrest.query.Columns.raw(
                        "id, user_id, category_id, title, amount, type, transaction_date, note, receipt_url, is_routine, categories(name)"
                    )) {
                        filter {
                            eq("user_id", userId)
                        }
                        order("transaction_date", Order.DESCENDING)
                        order("created_at", Order.DESCENDING)
                        limit(50)
                    }
                    .decodeList<TransactionWithCategory>()

                // Map ke Transaction model
                val mapped = result.map { it.toTransaction() }
                _transactions.value = mapped

                // Hitung summary
                _totalIncome.value  = mapped.filter { it.type == "pemasukan"    }.sumOf { it.amount }
                _totalExpense.value = mapped.filter { it.type == "pengeluaran"  }.sumOf { it.amount }
                _totalBalance.value = _totalIncome.value - _totalExpense.value

            } catch (e: Exception) {
                _errorMessage.value = "Gagal memuat data: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun refresh() = loadData()
}

// Extension mapper
fun TransactionWithCategory.toTransaction(): Transaction = Transaction(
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