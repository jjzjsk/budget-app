package com.example.budget

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.budget.data.BudgetDatabase
import com.example.budget.data.BudgetRepository
import com.example.budget.data.TransactionWithCategory
import com.example.budget.ui.BudgetViewModel
import com.example.budget.ui.screen.BackupScreen
import com.example.budget.ui.screen.CategoryScreen
import com.example.budget.ui.screen.EditTransactionScreen
import com.example.budget.ui.screen.HomeScreen
import com.example.budget.ui.screen.SearchScreen
import com.example.budget.ui.theme.BudgetTheme
import com.example.budget.util.DateRange

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val database = BudgetDatabase.get(this)
        val repository = BudgetRepository(database.categoryDao(), database.transactionDao())
        setContent {
            BudgetTheme {
                BudgetApp(repository)
            }
        }
    }
}

private enum class Tab(val label: String, val icon: ImageVector) {
    Home("账本", Icons.Filled.Home),
    Search("搜索", Icons.Filled.Search),
    Category("分类", Icons.AutoMirrored.Filled.List),
    Backup("备份", Icons.Filled.Settings),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BudgetApp(repository: BudgetRepository) {
    val viewModel: BudgetViewModel = viewModel(factory = BudgetViewModel.factory(repository))
    val context = LocalContext.current

    var currentTab by remember { mutableStateOf(Tab.Home) }
    var editing by remember { mutableStateOf<TransactionWithCategory?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var transactionCount by remember { mutableStateOf(0) }

    val month by viewModel.month.collectAsState()
    val summary by viewModel.summary.collectAsState()
    val monthTransactions by viewModel.monthTransactions.collectAsState()
    val categoryTotals by viewModel.categoryTotals.collectAsState()
    val isExpenseTab by viewModel.isExpenseTab.collectAsState()
    val expenseCategories by viewModel.expenseCategories.collectAsState()
    val incomeCategories by viewModel.incomeCategories.collectAsState()
    val allCategories by viewModel.allCategories.collectAsState()
    val searchKeyword by viewModel.searchKeyword.collectAsState()
    val searchAccount by viewModel.searchAccount.collectAsState()
    val searchIsExpense by viewModel.searchIsExpense.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val backupState by viewModel.backupState.collectAsState()

    if (showEditor) {
        EditTransactionScreen(
            existing = editing?.transaction,
            expenseCategories = expenseCategories,
            incomeCategories = incomeCategories,
            onSave = { cents, isExpense, categoryId, account, date, note ->
                viewModel.saveTransaction(
                    editing?.transaction,
                    cents,
                    isExpense,
                    categoryId,
                    account,
                    date,
                    note,
                )
                showEditor = false
                editing = null
            },
            onDelete = editing?.let { target ->
                {
                    viewModel.deleteTransaction(target.transaction)
                    showEditor = false
                    editing = null
                }
            },
            onBack = { showEditor = false; editing = null },
        )
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
        floatingActionButton = {
            if (currentTab == Tab.Home) {
                FloatingActionButton(onClick = { editing = null; showEditor = true }) {
                    Icon(Icons.Filled.Add, contentDescription = "记一笔")
                }
            }
        },
    ) { padding ->
        when (currentTab) {
            Tab.Home -> HomeScreen(
                monthLabel = DateRange.monthLabel(month),
                summary = summary,
                transactions = monthTransactions,
                categoryTotals = categoryTotals,
                isExpenseTab = isExpenseTab,
                onPreviousMonth = viewModel::previousMonth,
                onNextMonth = viewModel::nextMonth,
                onTabChange = viewModel::setExpenseTab,
                onTransactionClick = { editing = it; showEditor = true },
                contentPadding = padding,
            )

            Tab.Search -> SearchScreen(
                keyword = searchKeyword,
                accountFilter = searchAccount,
                typeFilter = searchIsExpense,
                results = searchResults,
                onKeywordChange = viewModel::setSearchKeyword,
                onAccountChange = viewModel::setSearchAccount,
                onTypeChange = viewModel::setSearchIsExpense,
                onReset = viewModel::resetSearchFilters,
                onTransactionClick = { editing = it; showEditor = true },
                contentPadding = padding,
            )

            Tab.Category -> CategoryScreen(
                categories = allCategories,
                onAdd = viewModel::addCategory,
                onRename = viewModel::renameCategory,
                onDelete = viewModel::deleteCategory,
                contentPadding = padding,
            )

            Tab.Backup -> {
                androidx.compose.runtime.LaunchedEffect(backupState) {
                    transactionCount = repository.transactionCount()
                }
                BackupScreen(
                    state = backupState,
                    transactionCount = transactionCount,
                    onExportJson = { uri -> viewModel.exportBackup(context, uri) },
                    onExportCsv = { uri -> viewModel.exportCsv(context, uri) },
                    onImport = { uri -> viewModel.importBackup(context, uri) },
                    onClearMessage = viewModel::clearBackupMessage,
                    contentPadding = padding,
                )
            }
        }
    }
}
