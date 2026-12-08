package com.example.budget.data

import androidx.room.ColumnInfo
import androidx.room.Embedded

data class TransactionWithCategory(
    @Embedded
    val transaction: Transaction,
    @ColumnInfo(name = "category_name")
    val categoryName: String,
    @ColumnInfo(name = "category_icon")
    val categoryIcon: String,
)
