package com.group3.splurge.ui.screens.expense

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.Recurrence
import com.group3.splurge.ui.components.charts.ExpenseFilterSheet
import com.group3.splurge.ui.components.charts.LineChartFilter
import com.group3.splurge.ui.components.charts.SpendingDonutChart
import com.group3.splurge.ui.components.charts.SpendingLineChart
import com.group3.splurge.ui.components.charts.rememberExpenseFilterState
import com.group3.splurge.ui.components.common.SplurgeCenteredTopBar
import com.group3.splurge.ui.components.expense.DateGroupedExpenseList
import com.group3.splurge.ui.components.home.FloatingAddButton
import com.group3.splurge.ui.components.expense.ExpenseSummaryCard
import com.group3.splurge.ui.theme.SplurgeTheme
import com.group3.splurge.viewmodel.ExpenseViewModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.temporal.TemporalAdjusters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseOverviewScreen(
    onAddExpense: () -> Unit = {},
    onNavigateToExpenseDetails: (Int) -> Unit = {},
    viewModel: ExpenseViewModel = hiltViewModel()
) {
    val expenses by viewModel.expenses.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val categories by viewModel.getAllCategories().collectAsState(initial = emptyList())

    ExpenseOverviewContent(
        expenses = expenses,
        isLoading = isLoading,
        categories = categories,
        onAddExpense = onAddExpense,
        onNavigateToExpenseDetails = onNavigateToExpenseDetails
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseOverviewContent(
    expenses: List<Expense>,
    isLoading: Boolean,
    categories: List<Category>,
    onAddExpense: () -> Unit = {},
    onNavigateToExpenseDetails: (Int) -> Unit = {}
) {
    val filterState = rememberExpenseFilterState()

    val realCategories = categories.filter { it.categoryId != -1 }
    val userExpenses = expenses.filter { expense ->
        realCategories.any { it.categoryId == expense.categoryId }
    }

    val today = LocalDate.now()
    val filteredExpenses = remember(
        userExpenses,
        filterState.filter.value,
        filterState.customStart.value,
        filterState.customEnd.value
    ) {
        filterExpensesByPeriod(
            expenses = userExpenses,
            filter = filterState.filter.value,
            today = today,
            customStart = filterState.customStart.value,
            customEnd = filterState.customEnd.value
        )
    }

    val totalSpent = filteredExpenses.sumOf { it.value }

    Scaffold(
        topBar = {
            SplurgeCenteredTopBar(title = "Expenses")
        },
        floatingActionButton = {
            FloatingAddButton(onClick = onAddExpense)
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
        )
    ) { paddingValues ->
        val listContentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 16.dp,
            bottom = paddingValues.calculateBottomPadding() + 16.dp
        )

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding()),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            userExpenses.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding()),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No expenses yet.\nTap + to add one.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding()),
                    contentPadding = listContentPadding,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        SpendingLineChart(
                            expenses = userExpenses,
                            filter = filterState.filter.value,
                            customStart = filterState.customStart.value,
                            customEnd = filterState.customEnd.value,
                            customError = filterState.customError.value,
                            onFilterClick = { filterState.showFilterSheet.value = true }
                        )
                    }

                    item {
                        ExpenseSummaryCard(totalSpent = totalSpent)
                    }

                    item {
                        SpendingDonutChart(
                            expenses = filteredExpenses,
                            categories = realCategories
                        )
                    }

                    item {
                        DateGroupedExpenseList(
                            expenses = filteredExpenses,
                            categories = realCategories,
                            onExpenseClick = { onNavigateToExpenseDetails(it) }
                        )
                    }
                }
            }
        }
    }

    ExpenseFilterSheet(state = filterState)
}

private fun filterExpensesByPeriod(
    expenses: List<Expense>,
    filter: LineChartFilter,
    today: LocalDate,
    customStart: LocalDate?,
    customEnd: LocalDate?
): List<Expense> {
    return when (filter) {
        LineChartFilter.THIS_WEEK -> {
            val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val sunday = monday.plusDays(6)
            expenses.filter { it.date.toLocalDate() in monday..sunday }
        }
        LineChartFilter.THIS_MONTH -> {
            val first = today.withDayOfMonth(1)
            val last = today.with(TemporalAdjusters.lastDayOfMonth())
            expenses.filter { it.date.toLocalDate() in first..last }
        }
        LineChartFilter.THIS_YEAR -> {
            expenses.filter { it.date.year == today.year }
        }
        LineChartFilter.ALL_TIME -> expenses
        LineChartFilter.CUSTOM -> {
            if (customStart == null || customEnd == null) expenses
            else expenses.filter { it.date.toLocalDate() in customStart..customEnd }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExpenseOverviewScreenWithDataPreview() {
    val now = OffsetDateTime.now()
    val expenses = listOf(
        Expense(1, 1, 185.0, now, "Lunch at The Grind", null, Recurrence.NEVER),
        Expense(2, 2, 1200.0, now, "New Sneakers", null, Recurrence.NEVER),
        Expense(3, 1, 65.0, now.minusDays(1), "Uber to Office", null, Recurrence.NEVER),
        Expense(4, 2, 450.0, now.minusDays(3), "Weekly shop", null, Recurrence.NEVER),
    )
    val categories = listOf(
        Category(1, "user1", "Food & Dining", "DINING", "#FFDB2777"),
        Category(2, "user1", "Shopping", "GROCERIES", "#FF2563EB"),
    )
    SplurgeTheme {
        ExpenseOverviewContent(
            expenses = expenses,
            isLoading = false,
            categories = categories
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ExpenseOverviewScreenEmptyPreview() {
    SplurgeTheme {
        ExpenseOverviewContent(
            expenses = emptyList(),
            isLoading = false,
            categories = emptyList()
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ExpenseOverviewScreenLoadingPreview() {
    SplurgeTheme {
        ExpenseOverviewContent(
            expenses = emptyList(),
            isLoading = true,
            categories = emptyList()
        )
    }
}