package com.example.budget.data

object DefaultCategories {
    val expense: List<Category> = listOf(
        Category(name = "餐饮", isExpense = true, icon = "🍜", sortOrder = 1),
        Category(name = "交通", isExpense = true, icon = "🚇", sortOrder = 2),
        Category(name = "购物", isExpense = true, icon = "🛍️", sortOrder = 3),
        Category(name = "居住", isExpense = true, icon = "🏠", sortOrder = 4),
        Category(name = "娱乐", isExpense = true, icon = "🎮", sortOrder = 5),
        Category(name = "医疗", isExpense = true, icon = "💊", sortOrder = 6),
        Category(name = "学习", isExpense = true, icon = "📚", sortOrder = 7),
        Category(name = "人情", isExpense = true, icon = "🎁", sortOrder = 8),
        Category(name = "其他", isExpense = true, icon = "📦", sortOrder = 99),
    )

    val income: List<Category> = listOf(
        Category(name = "工资", isExpense = false, icon = "💼", sortOrder = 1),
        Category(name = "兼职", isExpense = false, icon = "💻", sortOrder = 2),
        Category(name = "理财", isExpense = false, icon = "📈", sortOrder = 3),
        Category(name = "其他", isExpense = false, icon = "📦", sortOrder = 99),
    )

    val all: List<Category> = expense + income
}
