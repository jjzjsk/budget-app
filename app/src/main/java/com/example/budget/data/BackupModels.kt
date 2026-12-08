package com.example.budget.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BackupFile(
    @SerialName("format")
    val format: String = FORMAT,
    @SerialName("version")
    val version: Int = VERSION,
    @SerialName("exported_at")
    val exportedAt: Long,
    @SerialName("categories")
    val categories: List<BackupCategory>,
    @SerialName("transactions")
    val transactions: List<BackupTransaction>,
) {
    companion object {
        const val FORMAT = "budget-app-backup"
        const val VERSION = 1
    }
}

@Serializable
data class BackupCategory(
    @SerialName("id")
    val id: Long,
    @SerialName("name")
    val name: String,
    @SerialName("is_expense")
    val isExpense: Boolean,
    @SerialName("icon")
    val icon: String,
    @SerialName("sort_order")
    val sortOrder: Int,
)

@Serializable
data class BackupTransaction(
    @SerialName("id")
    val id: Long,
    @SerialName("amount_cents")
    val amountCents: Long,
    @SerialName("is_expense")
    val isExpense: Boolean,
    @SerialName("category_id")
    val categoryId: Long,
    @SerialName("account_type")
    val accountType: String,
    @SerialName("date")
    val date: Long,
    @SerialName("note")
    val note: String,
    @SerialName("created_at")
    val createdAt: Long,
)
