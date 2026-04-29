package com.group3.splurge.ui.screens.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.group3.splurge.navigation.Screen
import com.group3.splurge.ui.components.budget.BudgetCard
import com.group3.splurge.ui.components.budget.TotalBudgetCard
import com.group3.splurge.ui.converters.hexToColor
import com.group3.splurge.ui.converters.textToIcon
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme
import com.group3.splurge.viewmodel.BudgetViewModel

data class BudgetCardUiModel(
    val budgetId: Int,
    val categoryName: String,
    val dateRange: String,
    val spentAmount: Double,
    val budgetAmount: Double,
    val icon: ImageVector,
    val iconColor: Color
)

@Composable
fun BudgetIndexScreen(
    navController: NavController,
    viewModel: BudgetViewModel = hiltViewModel()
) {
    val budgets by viewModel.budgets.collectAsState()
    val categories by viewModel.getAllCategories().collectAsState(initial = emptyList())
    val expenses by viewModel.expenses.collectAsState()

    BudgetIndexContent(
        budgets = budgets.mapNotNull { budget ->
            val category = categories.find { it.categoryId == budget.categoryId }

            if (category == null){
                null
            } else {
                val spentAmount = expenses
                    .filter { // filter checks for expenses created this year and current month
                        it.categoryId == budget.categoryId && it.createdAt.year == budget.year && it.createdAt.monthValue == budget.month
                    }
                    .sumOf { it.value }

                BudgetCardUiModel(
                    budgetId = budget.budgetId,
                    categoryName = category.name,
                    dateRange = "${budget.month}/${budget.year}", // need to fix this one
                    spentAmount = spentAmount,
                    budgetAmount = budget.value,
                    icon = textToIcon(category.icon),
                    iconColor = hexToColor(category.color)
                )
            }
        },
        onCreateBudgetClick = {
            navController.navigate(Screen.BudgetCreate.route)
        },
        onBudgetClick = { budget ->
            navController.navigate(Screen.BudgetDetails.createRoute(budget.budgetId))
        }
    )
}

@Composable
fun BudgetIndexContent(
    budgets: List<BudgetCardUiModel>,
    onCreateBudgetClick: () -> Unit,
    onBudgetClick: (BudgetCardUiModel) -> Unit
) {
    val totalBudget = budgets.sumOf { it.budgetAmount }
    val totalSpent = budgets.sumOf { it.spentAmount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "Budgets",
            style = AppTypography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        TotalBudgetCard(
            totalSpent = totalSpent,
            totalBudget = totalBudget,
            dateRange = "March 1, 2026 — March 31, 2026"
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Category Budgets",
            style = AppTypography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(budgets.size) { index ->
                val budget = budgets[index]

                BudgetCard(
                    categoryName = budget.categoryName,
                    dateRange = budget.dateRange,
                    spentAmount = budget.spentAmount,
                    budgetAmount = budget.budgetAmount,
                    icon = budget.icon,
                    iconColor = budget.iconColor,
                    onClick = { onBudgetClick(budget) }
                )
            }

            item {
                Button(
                    onClick = onCreateBudgetClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text("Create a New Budget")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BudgetIndexScreenPreview() {
    SplurgeTheme {
        BudgetIndexContent(
            budgets = listOf(
                BudgetCardUiModel(
                    budgetId = 1,
                    categoryName = "Food",
                    dateRange = "Mar 1 — Mar 31",
                    spentAmount = 1550.0,
                    budgetAmount = 1500.0,
                    icon = Icons.Default.Restaurant,
                    iconColor = Color(0xFFEA580C)
                ),
                BudgetCardUiModel(
                    budgetId = 2,
                    categoryName = "Shopping",
                    dateRange = "Mar 1 — Mar 31",
                    spentAmount = 400.0,
                    budgetAmount = 1000.0,
                    icon = Icons.Default.ShoppingBag,
                    iconColor = Color(0xFF16A34A)
                ),
                BudgetCardUiModel(
                    budgetId = 3,
                    categoryName = "Transport",
                    dateRange = "Mar 1 — Mar 31",
                    spentAmount = 1200.0,
                    budgetAmount = 2200.0,
                    icon = Icons.Default.DirectionsCar,
                    iconColor = Color(0xFF2563EB)
                )
            ),
            onCreateBudgetClick = {},
            onBudgetClick = {}
        )
    }
}