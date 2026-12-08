package com.example.budget.data

data class CategoryTotal(
    @androidx.room.ColumnInfo(name = "category_id")
    val categoryId: Long,
    @androidx.room.ColumnInfo(name = "category_name")
    val categoryName: String,
    @androidx.room.ColumnInfo(name = "total_cents")
    val totalCents: Long,
    @androidx.room.ColumnInfo(name = "count")
    val count: Int,
)
