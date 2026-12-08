package com.example.budget.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "is_expense")
    val isExpense: Boolean,
    val icon: String,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int = 0,
)
