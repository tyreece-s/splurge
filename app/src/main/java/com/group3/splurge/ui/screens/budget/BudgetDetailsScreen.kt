package com.group3.splurge.ui.screens.budget

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.Recurrence
import com.group3.splurge.navigation.Screen
import com.group3.splurge.ui.components.charts.BudgetMonthSpendingBarChart
import com.group3.splurge.ui.components.expense.DateGroupedExpenseList
import com.group3.splurge.ui.converters.hexToColor
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme
import com.group3.splurge.viewmodel.BudgetViewModel
import java.time.OffsetDateTime

@Composable
fun BudgetDetailsScreen(
    budgetId: Int,
    navController: NavController,
    viewModel: BudgetViewModel = hiltViewModel()
) {
    val budgets by viewModel.budgetUiModels.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val categories by viewModel.getAllCategories().collectAsState(initial = emptyList())

    val budget = budgets.find { it.budgetId == budgetId }

    if (budget == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val budgetExpenses = expenses.filter {
                it.categoryId == budget.categoryId &&
                it.date.year == budget.year &&
                it.date.monthValue == budget.month
    }

    val remainingAmount = budget.budgetMaxAmount - budget.spentAmount

    BudgetDetailsContent(
        categoryName = budget.categoryName,
        categoryColor = hexToColor(budget.iconColorHex),
        dateRange = formatBudgetMonth(budget.month, budget.year),
        budgetMinAmount = budget.budgetMinAmount,
        budgetMaxAmount = budget.budgetMaxAmount,
        spentAmount = budget.spentAmount,
        remainingAmount = remainingAmount,
        isActiveBudget = budget.isActive,
        budgetYear = budget.year,
        budgetMonth = budget.month,
        expenses = budgetExpenses,
        categories = categories.filter { it.categoryId != -1 },
        onNavigateBack = { navController.popBackStack() },
        onExpenseClick = { expenseId ->
            navController.navigate(Screen.ExpenseDetails.createRoute(expenseId))
        },
        onEditClick = {
            navController.navigate(Screen.BudgetEdit.createRoute(budget.budgetId))
        },
        onDeleteConfirm = {
            viewModel.deleteBudgetById(budget.budgetId)
            navController.popBackStack()
        }
    )
}

@Composable
fun BudgetDetailsContent(
    categoryName: String,
    categoryColor: Color,
    dateRange: String,
    budgetMinAmount: Double,
    budgetMaxAmount: Double,
    spentAmount: Double,
    remainingAmount: Double,
    isActiveBudget: Boolean,
    budgetYear: Int,
    budgetMonth: Int,
    expenses: List<Expense>,
    categories: List<Category>,
    onNavigateBack: () -> Unit,
    onExpenseClick: (Int) -> Unit = {},
    onEditClick: () -> Unit,
    onDeleteConfirm: () -> Unit
) {
    var showOptionsMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(categoryName, style = AppTypography.titleMedium)
                        Text(dateRange, style = AppTypography.bodySmall)
                    }

                    Box {
                        IconButton(onClick = { showOptionsMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Options")
                        }

                        DropdownMenu(
                            expanded = showOptionsMenu,
                            onDismissRequest = { showOptionsMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit") },
                                enabled = isActiveBudget,
                                onClick = {
                                    showOptionsMenu = false
                                    onEditClick()
                                }
                            )

                            HorizontalDivider()

                            DropdownMenuItem(
                                text = { Text("Delete") },
                                onClick = {
                                    showOptionsMenu = false
                                    showDeleteDialog = true
                                }
                            )
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "ZAR ${"%.0f".format(remainingAmount)} left",
                        style = AppTypography.headlineMedium,
                        color = categoryColor
                    )
                    Text(
                        text = "Target: ZAR ${"%.0f".format(budgetMinAmount)} - ZAR ${"%.0f".format(budgetMaxAmount)}",
                        style = AppTypography.bodySmall
                    )
                }
            }

            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    LinearProgressIndicator(
                        progress = {
                            if (budgetMaxAmount > 0) {
                                (spentAmount / budgetMaxAmount).toFloat().coerceIn(0f, 1f)
                            } else 0f
                        },
                        color = categoryColor,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${"%.1f".format((spentAmount / budgetMaxAmount) * 100)}% used",
                        style = AppTypography.bodySmall
                    )
                }
            }

            item {
                BudgetMonthSpendingBarChart(
                    expenses = expenses,
                    year = budgetYear,
                    month = budgetMonth,
                    barColor = categoryColor,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text(
                    text = "Expenses",
                    style = AppTypography.titleMedium
                )
                DateGroupedExpenseList(
                    expenses = expenses,
                    categories = categories,
                    onExpenseClick = onExpenseClick
                )
            }
        }
    }
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Budget?") },
            text = { Text("Are you sure you want to delete this budget? This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteConfirm()
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun BudgetDetailsContentPreview() {
    SplurgeTheme {
        BudgetDetailsContent(
            categoryName = "Food",
            categoryColor = Color(0xFFEA580C),
            dateRange = "March 1, 2026 — March 31, 2026",
            budgetMinAmount = 1000.0,
            budgetMaxAmount = 1500.0,
            spentAmount = 1450.0,
            remainingAmount = 50.0,
            isActiveBudget = true,
            budgetYear = 2026,
            budgetMonth = 3,
            categories = listOf(
                Category(1, "user1", "Food", "DINING", "#FFEA580C")
            ),
            expenses = listOf(
                Expense(
                    expenseId = 1,
                    categoryId = 1,
                    value = 120.0,
                    createdAt = OffsetDateTime.now(),
                    description = "Grocery shopping",
                    photoUrl = null,
                    recurrence = Recurrence.NEVER,
                    date = OffsetDateTime.now()
                ),
                Expense(
                    expenseId = 2,
                    categoryId = 1,
                    value = 45.0,
                    createdAt = OffsetDateTime.now(),
                    description = "Morning coffee & snack",
                    photoUrl = null,
                    recurrence = Recurrence.NEVER,
                    date = OffsetDateTime.now().minusDays(1)
                ),
                Expense(
                    expenseId = 3,
                    categoryId = 1,
                    value = 85.0,
                    createdAt = OffsetDateTime.now(),
                    description = "Quick lunch",
                    photoUrl = null,
                    recurrence = Recurrence.NEVER,
                    date = OffsetDateTime.now().minusDays(3)
                )
            ),
            onNavigateBack = {},
            onExpenseClick = {},
            onEditClick = {},
            onDeleteConfirm = {}
        )
    }
}