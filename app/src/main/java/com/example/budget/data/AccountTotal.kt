package com.example.budget.data

data class AccountTotal(
    @androidx.room.ColumnInfo(name = "account_type")
    val accountType: String,
    @androidx.room.ColumnInfo(name = "total_cents")
    val totalCents: Long,
)
