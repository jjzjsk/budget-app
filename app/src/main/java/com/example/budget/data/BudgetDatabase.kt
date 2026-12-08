package com.example.budget.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Category::class, Transaction::class],
    version = 1,
    exportSchema = true,
)
abstract class BudgetDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        private const val DB_NAME = "budget.db"

        @Volatile
        private var instance: BudgetDatabase? = null

        fun get(context: Context): BudgetDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context).also { instance = it }
            }

        private fun build(context: Context): BudgetDatabase =
            Room.databaseBuilder(context.applicationContext, BudgetDatabase::class.java, DB_NAME)
                .build()
    }
}
