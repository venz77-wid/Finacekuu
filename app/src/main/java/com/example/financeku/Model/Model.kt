package com.example.financeku.Model

import com.example.financeku.ViewModel.CategoryName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Transaction(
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
    // Hasil join — tidak dari DB langsung
    val categoryName: String? = null
)

@Serializable
data class Category(
    val id: Int,
    val name: String,
    @SerialName("icon_name") val iconName: String? = null,
    @SerialName("color_hex") val colorHex: String = "#6366F1"
)

@Serializable
data class Profile(
    val id: String,
    @SerialName("full_name") val fullName: String,
    @SerialName("avatar_url") val avatarUrl: String? = null
)