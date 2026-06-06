package com.example.financeku.ViewModel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeku.Supabase.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class CategoryStat(
    val categoryId: Int?,
    val categoryName: String,
    val totalAmount: Long,
    val percentage: Float
)

@Serializable
data class TransactionRaw(
    val id: String? = null,
    @SerialName("category_id")      val categoryId: Int? = null,
    val amount: Long = 0L,
    val type: String = "",
    @SerialName("transaction_date") val transactionDate: String = "",
    val categories: CategoryNameOnly? = null
)

@Serializable
data class CategoryNameOnly(val name: String? = null)

class StatistikViewModel : ViewModel() {

    private val _totalExpense  = MutableStateFlow(0L)
    val totalExpense: StateFlow<Long> = _totalExpense

    private val _categoryStats = MutableStateFlow<List<CategoryStat>>(emptyList())
    val categoryStats: StateFlow<List<CategoryStat>> = _categoryStats

    private val _weeklyPoints  = MutableStateFlow<List<Float>>(List(7) { 0f })
    val weeklyPoints: StateFlow<List<Float>> = _weeklyPoints

    private val _isLoading     = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadData(period: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val userId = supabase.auth.currentUserOrNull()?.id ?: return@launch

                // Tentukan rentang tanggal
                val today = LocalDate.now()
                val startDate = if (period == "Mingguan")
                    today.with(java.time.DayOfWeek.MONDAY)
                else
                    today.withDayOfMonth(1)

                val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")

                // Fetch semua transaksi pengeluaran dalam periode
                val transactions = supabase.postgrest["transactions"]
                    .select(columns = io.github.jan.supabase.postgrest.query.Columns.raw(
                        "id, category_id, amount, type, transaction_date, categories(name)"
                    )) {
                        filter {
                            eq("user_id", userId)
                            eq("type", "pengeluaran")
                            gte("transaction_date", startDate.format(fmt))
                            lte("transaction_date", today.format(fmt))
                        }
                        order("transaction_date", Order.ASCENDING)
                    }
                    .decodeList<TransactionRaw>()

                // Total pengeluaran
                val total = transactions.sumOf { it.amount }
                _totalExpense.value = total

                // Group by kategori → urutkan dari tertinggi
                val grouped = transactions.groupBy { it.categoryId }
                val stats = grouped.map { (catId, trxList) ->
                    val catName = trxList.firstOrNull()?.categories?.name
                        ?: getCategoryName(catId)
                    val catTotal = trxList.sumOf { it.amount }
                    val pct = if (total > 0) (catTotal.toFloat() / total.toFloat()) * 100f else 0f
                    CategoryStat(catId, catName, catTotal, pct)
                }.sortedByDescending { it.totalAmount }

                _categoryStats.value = stats

                // Build chart points
                if (period == "Mingguan") {
                    val monday = today.with(java.time.DayOfWeek.MONDAY)
                    val points = (0..6).map { dayOffset ->
                        val date = monday.plusDays(dayOffset.toLong()).format(fmt)
                        transactions.filter { it.transactionDate == date }
                            .sumOf { it.amount }.toFloat()
                    }
                    _weeklyPoints.value = points
                } else {
                    // 4 titik = 4 minggu dalam bulan
                    val points = (0..3).map { week ->
                        val weekStart = today.withDayOfMonth(1).plusWeeks(week.toLong())
                        val weekEnd   = weekStart.plusDays(6)
                        transactions.filter {
                            try {
                                val d = LocalDate.parse(it.transactionDate, fmt)
                                !d.isBefore(weekStart) && !d.isAfter(weekEnd)
                            } catch (_: Exception) { false }
                        }.sumOf { it.amount }.toFloat()
                    }
                    _weeklyPoints.value = points
                }

            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun getCategoryName(id: Int?): String = when (id) {
        1    -> "Gaya Hidup"
        2    -> "Makanan"
        3    -> "Transportasi"
        4    -> "Tagihan"
        5    -> "Belanja"
        6    -> "Hiburan"
        7    -> "Kesehatan"
        8    -> "Tempat Tinggal"
        9    -> "Pemasukan"
        10   -> "Lainnya"
        else -> "Lainnya"
    }
}