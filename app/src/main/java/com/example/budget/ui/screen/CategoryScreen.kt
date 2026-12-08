package com.example.budget.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.budget.data.Category

private val IconChoices = listOf("🍜", "🚇", "🛍️", "🏠", "🎮", "💊", "📚", "🎁", "💼", "💻", "📈", "📦", "☕", "🐾", "✈️", "🎵")

@Composable
fun CategoryScreen(
    categories: List<Category>,
    onAdd: (name: String, isExpense: Boolean, icon: String) -> Unit,
    onRename: (category: Category, name: String, icon: String) -> Unit,
    onDelete: (category: Category, onResult: (Boolean) -> Unit) -> Unit,
    contentPadding: PaddingValues,
) {
    var editing by remember { mutableStateOf<Category?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }

    if (showDialog) {
        CategoryDialog(
            editing = editing,
            onDismiss = { showDialog = false; editing = null },
            onConfirm = { name, isExpense, icon ->
                val target = editing
                if (target == null) {
                    onAdd(name, isExpense, icon)
                } else {
                    onRename(target, name, icon)
                }
                showDialog = false
                editing = null
            },
        )
    }

    notice?.let { message ->
        AlertDialog(
            onDismissRequest = { notice = null },
            confirmButton = { TextButton(onClick = { notice = null }) { Text("知道了") } },
            text = { Text(message) },
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(contentPadding)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("分类管理", style = MaterialTheme.typography.titleMedium)
            Button(onClick = { editing = null; showDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text("新增")
            }
        }
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            val expense = categories.filter { it.isExpense }
            val income = categories.filter { !it.isExpense }
            item { SectionTitle("支出分类") }
            items(expense, key = { "e-${it.id}" }) { category ->
                CategoryRow(
                    category = category,
                    onEdit = { editing = category; showDialog = true },
                    onDelete = {
                        onDelete(category) { ok ->
                            notice = if (ok) null else "「${category.name}」下还有账目，不能删除"
                        }
                    },
                )
            }
            item { SectionTitle("收入分类") }
            items(income, key = { "i-${it.id}" }) { category ->
                CategoryRow(
                    category = category,
                    onEdit = { editing = category; showDialog = true },
                    onDelete = {
                        onDelete(category) { ok ->
                            notice = if (ok) null else "「${category.name}」下还有账目，不能删除"
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(16.dp, 12.dp, 16.dp, 4.dp),
    )
}

@Composable
private fun CategoryRow(category: Category, onEdit: () -> Unit, onDelete: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = category.icon, style = MaterialTheme.typography.titleMedium)
            Text(
                text = category.name,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f).padding(start = 12.dp),
            )
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "编辑")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "删除")
            }
        }
        HorizontalDivider()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryDialog(
    editing: Category?,
    onDismiss: () -> Unit,
    onConfirm: (name: String, isExpense: Boolean, icon: String) -> Unit,
) {
    var name by remember { mutableStateOf(editing?.name ?: "") }
    var isExpense by remember { mutableStateOf(editing?.isExpense ?: true) }
    var icon by remember { mutableStateOf(editing?.icon ?: IconChoices.first()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editing == null) "新增分类" else "编辑分类") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 12) { name = it; error = null } },
                    label = { Text("名称") },
                    singleLine = true,
                    isError = error != null,
                    supportingText = error?.let { { Text(it) } },
                )
                if (editing == null) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = isExpense,
                            onClick = { isExpense = true },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        ) { Text("支出") }
                        SegmentedButton(
                            selected = !isExpense,
                            onClick = { isExpense = false },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        ) { Text("收入") }
                    }
                }
                Text("图标", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconChoices.forEach { choice ->
                        TextButton(
                            onClick = { icon = choice },
                            colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                                containerColor = if (icon == choice) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    androidx.compose.ui.graphics.Color.Transparent
                                },
                            ),
                        ) { Text(choice) }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val trimmed = name.trim()
                when {
                    trimmed.isEmpty() -> error = "名称不能为空"
                    else -> onConfirm(trimmed, isExpense, icon)
                }
            }) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
    )
}
