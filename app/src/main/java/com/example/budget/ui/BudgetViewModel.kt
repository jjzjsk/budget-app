package com.example.budget.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.budget.data.AccountTotal
import com.example.budget.data.AccountType
import com.example.budget.data.BackupResult
import com.example.budget.data.BudgetRepository
import com.example.budget.data.Category
import com.example.budget.data.CategoryTotal
import com.example.budget.data.Transaction
import com.example.budget.data.TransactionWithCategory
import com.example.budget.util.DateRange
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth

data class MonthSummary(
    val incomeCents: Long = 0,
    val expenseCents: Long = 0,
) {
    val balanceCents: Long get() = incomeCents - expenseCents
}

data class BackupState(
    val busy: Boolean = false,
    val message: String? = null,
    val error: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetViewModel(private val repository: BudgetRepository) : ViewModel() {

    private val _month = MutableStateFlow(DateRange.currentMonth())
    val month: StateFlow<YearMonth> = _month.asStateFlow()

    private val _isExpenseTab = MutableStateFlow(true)
    val isExpenseTab: StateFlow<Boolean> = _isExpenseTab.asStateFlow()

    private val _searchKeyword = MutableStateFlow("")
    val searchKeyword: StateFlow<String> = _searchKeyword.asStateFlow()

    private val _searchAccount = MutableStateFlow("")
    val searchAccount: StateFlow<String> = _searchAccount.asStateFlow()

    private val _searchIsExpense = MutableStateFlow(-1)
    val searchIsExpense: StateFlow<Int> = _searchIsExpense.asStateFlow()

    private val _backupState = MutableStateFlow(BackupState())
    val backupState: StateFlow<BackupState> = _backupState.asStateFlow()

    val expenseCategories: StateFlow<List<Category>> = repository
        .observeCategories(true)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val incomeCategories: StateFlow<List<Category>> = repository
        .observeCategories(false)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allCategories: StateFlow<List<Category>> = repository
        .observeAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val monthTransactions: StateFlow<List<TransactionWithCategory>> = _month
        .flatMapLatest { repository.observeTransactions(DateRange.monthStartMillis(it), DateRange.monthEndMillis(it)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val summary: StateFlow<MonthSummary> = _month
        .flatMapLatest { month ->
            combine(
                repository.observeSum(false, month),
                repository.observeSum(true, month),
            ) { income, expense -> MonthSummary(income, expense) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MonthSummary())

    val categoryTotals: StateFlow<List<CategoryTotal>> = combine(_month, _isExpenseTab) { month, isExpense ->
        month to isExpense
    }.flatMapLatest { (month, isExpense) ->
        repository.observeCategoryTotals(isExpense, month)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val accountTotals: StateFlow<List<AccountTotal>> = combine(_month, _isExpenseTab) { month, isExpense ->
        month to isExpense
    }.flatMapLatest { (month, isExpense) ->
        repository.observeAccountTotals(isExpense, month)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val searchResults: StateFlow<List<TransactionWithCategory>> = combine(
        _searchKeyword,
        _searchAccount,
        _searchIsExpense,
    ) { keyword, account, isExpense -> Triple(keyword, account, isExpense) }
        .flatMapLatest { (keyword, account, isExpense) ->
            repository.searchTransactions(keyword, account, isExpense)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch { repository.seedDefaultCategoriesIfNeeded() }
    }

    fun previousMonth() { _month.value = _month.value.minusMonths(1) }

    fun nextMonth() { _month.value = _month.value.plusMonths(1) }

    fun jumpToCurrentMonth() { _month.value = DateRange.currentMonth() }

    fun setExpenseTab(isExpense: Boolean) { _isExpenseTab.value = isExpense }

    fun setSearchKeyword(value: String) { _searchKeyword.value = value }

    fun setSearchAccount(value: String) { _searchAccount.value = value }

    fun setSearchIsExpense(value: Int) { _searchIsExpense.value = value }

    fun resetSearchFilters() {
        _searchKeyword.value = ""
        _searchAccount.value = ""
        _searchIsExpense.value = -1
    }

    fun saveTransaction(
        existing: Transaction?,
        amountCents: Long,
        isExpense: Boolean,
        categoryId: Long,
        accountType: AccountType,
        date: Long,
        note: String,
    ) {
        viewModelScope.launch {
            if (existing == null) {
                repository.addTransaction(amountCents, isExpense, categoryId, accountType, date, note)
            } else {
                repository.updateTransaction(
                    existing.id,
                    amountCents,
                    isExpense,
                    categoryId,
                    accountType,
                    date,
                    note,
                )
            }
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch { repository.deleteTransaction(transaction) }
    }

    fun addCategory(name: String, isExpense: Boolean, icon: String) {
        viewModelScope.launch { repository.addCategory(name, isExpense, icon) }
    }

    fun renameCategory(category: Category, name: String, icon: String) {
        viewModelScope.launch { repository.renameCategory(category, name, icon) }
    }

    fun deleteCategory(category: Category, onResult: (Boolean) -> Unit) {
        viewModelScope.launch { onResult(repository.deleteCategory(category)) }
    }

    fun exportBackup(context: Context, uri: Uri) {
        viewModelScope.launch {
            _backupState.value = BackupState(busy = true)
            _backupState.value = when (val result = repository.exportJson(context, uri)) {
                is BackupResult.Success -> BackupState(
                    message = "已导出 ${result.categoryCount} 个分类、${result.transactionCount} 笔账目",
                )
                is BackupResult.Failure -> BackupState(error = result.message)
            }
        }
    }

    fun exportCsv(context: Context, uri: Uri) {
        viewModelScope.launch {
            _backupState.value = BackupState(busy = true)
            _backupState.value = when (val result = repository.exportCsv(context, uri)) {
                is BackupResult.Success -> BackupState(message = "已导出 ${result.transactionCount} 笔账目为 CSV")
                is BackupResult.Failure -> BackupState(error = result.message)
            }
        }
    }

    fun importBackup(context: Context, uri: Uri) {
        viewModelScope.launch {
            _backupState.value = BackupState(busy = true)
            _backupState.value = when (val result = repository.importJson(context, uri)) {
                is BackupResult.Success -> BackupState(
                    message = "已导入 ${result.categoryCount} 个分类、${result.transactionCount} 笔账目",
                )
                is BackupResult.Failure -> BackupState(error = result.message)
            }
        }
    }

    fun clearBackupMessage() { _backupState.value = BackupState() }

    companion object {
        fun factory(repository: BudgetRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    BudgetViewModel(repository) as T
            }
    }
}
