package com.example.budget.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.budget.data.AccountType
import com.example.budget.data.CategoryTotal
import com.example.budget.data.TransactionWithCategory
import com.example.budget.ui.MonthSummary
import com.example.budget.util.DateRange
import com.example.budget.util.Money

@Composable
fun HomeScreen(
    monthLabel: String,
    summary: MonthSummary,
    transactions: List<TransactionWithCategory>,
    categoryTotals: List<CategoryTotal>,
    isExpenseTab: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onTabChange: (Boolean) -> Unit,
    onTransactionClick: (TransactionWithCategory) -> Unit,
    contentPadding: PaddingValues,
) {
    val totalCents = categoryTotals.sumOf { it.totalCents }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            MonthHeader(monthLabel, onPreviousMonth, onNextMonth)
        }
        item {
            SummaryCard(summary)
        }
        item {
            TabRow(selectedTabIndex = if (isExpenseTab) 0 else 1) {
                Tab(selected = isExpenseTab, onClick = { onTabChange(true) }, text = { Text("支出") })
                Tab(selected = !isExpenseTab, onClick = { onTabChange(false) }, text = { Text("收入") })
            }
        }
        if (categoryTotals.isNotEmpty()) {
            item {
                CategoryBreakdownCard(categoryTotals, totalCents)
            }
        }
        item {
            Text(
                text = "本月账目（${transactions.size} 笔）",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        if (transactions.isEmpty()) {
            item {
                Text(
                    text = "还没有记账，点右下角的 + 记第一笔",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp),
                )
            }
        } else {
            items(transactions, key = { it.transaction.id }) { item ->
                TransactionRow(
                    item = item,
                    onClick = { onTransactionClick(item) },
                    modifier = Modifier.padding(end = 72.dp),
                )
            }
        }
        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun MonthHeader(monthLabel: String, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "上个月")
        }
        Text(text = monthLabel, style = MaterialTheme.typography.titleMedium)
        IconButton(onClick = onNext) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "下个月")
        }
    }
}

@Composable
private fun SummaryCard(summary: MonthSummary) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("结余", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = "¥${Money.format(summary.balanceCents)}",
                style = MaterialTheme.typography.headlineMedium,
                color = if (summary.balanceCents < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("收入", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("¥${Money.format(summary.incomeCents)}", style = MaterialTheme.typography.titleSmall)
                }
                Column {
                    Text("支出", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("¥${Money.format(summary.expenseCents)}", style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}

@Composable
private fun CategoryBreakdownCard(totals: List<CategoryTotal>, totalCents: Long) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("分类占比", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                DonutChart(
                    slices = totals.map { it.categoryName to it.totalCents },
                    totalCents = totalCents,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            totals.forEachIndexed { index, total ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .then(Modifier),
                    ) {
                        Surface(color = sliceColor(index), modifier = Modifier.fillMaxSize()) {}
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = total.categoryName,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${total.count} 笔",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "¥${Money.format(total.totalCents)}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = percentText(total.totalCents, totalCents),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun percentText(part: Long, total: Long): String {
    if (total <= 0) return "0%"
    val pct = part.toDouble() / total.toDouble() * 100.0
    return "%.1f%%".format(pct)
}

@Composable
fun TransactionRow(
    item: TransactionWithCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = item.transaction
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = item.categoryIcon, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.categoryName, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = buildString {
                        append(DateRange.dayLabel(t.date))
                        append(" · ")
                        append(AccountType.fromName(t.accountType).label)
                        if (t.note.isNotBlank()) {
                            append(" · ")
                            append(t.note)
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = (if (t.isExpense) "-" else "+") + "¥" + Money.format(t.amountCents),
                style = MaterialTheme.typography.bodyLarge,
                color = if (t.isExpense) MaterialTheme.colorScheme.error else Color(0xFF2E6B4F),
            )
        }
        HorizontalDivider()
    }
}
