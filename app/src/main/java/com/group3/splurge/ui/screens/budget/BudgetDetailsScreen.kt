package com.group3.splurge.ui.screens.budget

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.Recurrence
import com.group3.splurge.ui.components.expense.ExpenseRow
import com.group3.splurge.ui.converters.hexToColor
import com.group3.splurge.ui.converters.textToIcon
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
    val budgets by viewModel.budgets.collectAsState()
    val categories by viewModel.getAllCategories().collectAsState(initial = emptyList())
    val expenses by viewModel.expenses.collectAsState()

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

    val category = categories.find { it.categoryId == budget.categoryId }

    val budgetExpenses = expenses.filter {
        it.categoryId == budget.categoryId &&
                it.createdAt.year == budget.year &&
                it.createdAt.monthValue == budget.month
    }

    val spentAmount = budgetExpenses.sumOf { it.value }
    val remainingAmount = budget.value - spentAmount

    BudgetDetailsContent(
        categoryName = category?.name ?: "Unknown Category",
        categoryIcon = category?.let { textToIcon(it.icon) } ?: Icons.Default.Receipt,
        categoryColor = category?.let { hexToColor(it.color) } ?: MaterialTheme.colorScheme.primary,
        dateRange = "${budget.month}/${budget.year}",
        budgetAmount = budget.value,
        spentAmount = spentAmount,
        remainingAmount = remainingAmount,
        expenses = budgetExpenses,
        onNavigateBack = { navController.popBackStack() },
        onOptionsClick = {
            // Later: show edit/delete bottom sheet
        }
    )
}

@Composable
fun BudgetDetailsContent(
    categoryName: String,
    categoryIcon: ImageVector,
    categoryColor: Color,
    dateRange: String,
    budgetAmount: Double,
    spentAmount: Double,
    remainingAmount: Double,
    expenses: List<Expense>,
    onNavigateBack: () -> Unit,
    onOptionsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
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

            IconButton(onClick = onOptionsClick) {
                Icon(Icons.Default.MoreVert, contentDescription = "Options")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "ZAR ${"%.0f".format(remainingAmount)} left",
            style = AppTypography.headlineMedium,
            color = categoryColor,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Text(
            text = "of ZAR ${"%.0f".format(budgetAmount)} budget",
            style = AppTypography.bodySmall,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(24.dp))

        LinearProgressIndicator(
            progress = {
                if (budgetAmount > 0) (spentAmount / budgetAmount).toFloat().coerceIn(0f, 1f) else 0f
            },
            color = categoryColor,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "${"%.1f".format((spentAmount / budgetAmount) * 100)}% used",
            style = AppTypography.bodySmall
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Spending",
            style = AppTypography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(expenses) { expense ->
                ExpenseRow(
                    title = categoryName,
                    description = expense.description ?: "No Description",
                    amount = "ZAR ${"%.2f".format(expense.value)}",
                    icon = categoryIcon,
                    iconColor = categoryColor
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BudgetDetailsContentPreview() {
    SplurgeTheme {
        BudgetDetailsContent(
            categoryName = "Food",
            categoryIcon = Icons.Default.Restaurant,
            categoryColor = Color(0xFFEA580C),
            dateRange = "March 1, 2026 — March 31, 2026",
            budgetAmount = 1500.0,
            spentAmount = 1450.0,
            remainingAmount = 50.0,
            expenses = listOf(
                Expense(
                    expenseId = 1,
                    categoryId = 1,
                    value = 120.0,
                    createdAt = OffsetDateTime.now(),
                    description = "Grocery shopping",
                    photoUrl = null,
                    recurrence = Recurrence.NEVER
                ),
                Expense(
                    expenseId = 2,
                    categoryId = 1,
                    value = 45.0,
                    createdAt = OffsetDateTime.now(),
                    description = "Morning coffee & snack",
                    photoUrl = null,
                    recurrence = Recurrence.NEVER
                ),
                Expense(
                    expenseId = 3,
                    categoryId = 1,
                    value = 85.0,
                    createdAt = OffsetDateTime.now(),
                    description = "Quick lunch",
                    photoUrl = null,
                    recurrence = Recurrence.NEVER
                )
            ),
            onNavigateBack = {},
            onOptionsClick = {}
        )
    }
}