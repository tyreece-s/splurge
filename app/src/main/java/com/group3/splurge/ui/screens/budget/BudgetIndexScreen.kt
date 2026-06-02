package com.group3.splurge.ui.screens.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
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
import com.group3.splurge.ui.components.common.SplurgeCenteredTopBar
import com.group3.splurge.ui.components.home.FloatingAddButton
import com.group3.splurge.ui.converters.hexToColor
import com.group3.splurge.ui.converters.textToIcon
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme
import com.group3.splurge.viewmodel.BudgetViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class BudgetCardUiModel(
    val budgetId: Int,
    val categoryId: Int,
    val categoryName: String,
    val month: Int,
    val year: Int,
    val isActive: Boolean,
    val spentAmount: Double,
    val budgetMaxAmount: Double,
    val budgetMinAmount: Double,
    val icon: ImageVector,
    val iconColor: Color
)

@Composable
fun BudgetIndexScreen(
    navController: NavController,
    viewModel: BudgetViewModel = hiltViewModel()
) {
    val budgets by viewModel.budgetUiModels.collectAsState()

    BudgetIndexContent(
        budgets = budgets.map {
            BudgetCardUiModel(
                budgetId = it.budgetId,
                categoryId = it.categoryId,
                categoryName = it.categoryName,
                month = it.month,
                year = it.year,
                isActive = it.isActive,
                spentAmount = it.spentAmount,
                budgetMaxAmount = it.budgetMaxAmount,
                budgetMinAmount = it.budgetMinAmount,
                icon = textToIcon(it.iconName),
                iconColor = hexToColor(it.iconColorHex)
            )
        },
        onCreateBudgetClick = {
            navController.navigate(Screen.BudgetCreate.route)
        },
        onBudgetClick = { budget ->
            navController.navigate(Screen.BudgetDetails.createRoute(budget.budgetId))
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetIndexContent(
    budgets: List<BudgetCardUiModel>,
    onCreateBudgetClick: () -> Unit,
    onBudgetClick: (BudgetCardUiModel) -> Unit
) {
    val activeBudgets = budgets.filter { it.isActive }
    val expiredBudgets = budgets.filter { !it.isActive }

    val totalBudget = activeBudgets.sumOf { it.budgetMaxAmount }
    val totalSpent = activeBudgets.sumOf { it.spentAmount }

    val totalDateRange = activeBudgets.firstOrNull()
        ?.let { formatBudgetMonth(it.month, it.year) }
        ?: formatBudgetMonth(LocalDate.now().monthValue, LocalDate.now().year)

    val budgetMonth = activeBudgets.firstOrNull()?.month ?: LocalDate.now().monthValue
    val budgetYear = activeBudgets.firstOrNull()?.year ?: LocalDate.now().year

    Scaffold(
        topBar = {
            SplurgeCenteredTopBar(title = "Budgets")
        },
        floatingActionButton = {
            FloatingAddButton(onClick = onCreateBudgetClick)
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
        )
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding()),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = paddingValues.calculateBottomPadding() + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TotalBudgetCard(
                    totalSpent = totalSpent,
                    totalBudget = totalBudget,
                    dateRange = totalDateRange,
                    month = budgetMonth,
                    year = budgetYear
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Active Budgets",
                    style = AppTypography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(activeBudgets) { budget ->
                BudgetCard(
                    categoryName = budget.categoryName,
                    dateRange = formatBudgetMonth(budget.month, budget.year),
                    spentAmount = budget.spentAmount,
                    budgetMinAmount = budget.budgetMinAmount,
                    budgetMaxAmount = budget.budgetMaxAmount,
                    icon = budget.icon,
                    iconColor = budget.iconColor,
                    onClick = { onBudgetClick(budget) }
                )
            }

            if (expiredBudgets.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Expired Budgets",
                        style = AppTypography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(expiredBudgets) { budget ->
                    BudgetCard(
                        categoryName = budget.categoryName,
                        dateRange = formatBudgetMonth(budget.month, budget.year),
                        spentAmount = budget.spentAmount,
                        budgetMinAmount = budget.budgetMinAmount,
                        budgetMaxAmount = budget.budgetMaxAmount,
                        icon = budget.icon,
                        iconColor = MaterialTheme.colorScheme.outline,
                        onClick = { onBudgetClick(budget) }
                    )
                }
            }
        }
    }
}

fun formatBudgetMonth(month: Int, year: Int): String {
    val date = LocalDate.of(year, month, 1)
    val formatter = DateTimeFormatter.ofPattern("MMM yyyy")
    return date.format(formatter)
}
@Preview(showBackground = true)
@Composable
fun BudgetIndexScreenPreview() {
    SplurgeTheme {
        BudgetIndexContent(
            budgets = listOf(
                BudgetCardUiModel(
                    budgetId = 1,
                    categoryId = 1,
                    categoryName = "Food",
                    month = LocalDate.now().monthValue,
                    year = LocalDate.now().year,
                    isActive = true,
                    spentAmount = 1550.0,
                    budgetMaxAmount = 1500.0,
                    budgetMinAmount = 1000.0,
                    icon = Icons.Default.Restaurant,
                    iconColor = Color(0xFFEA580C)
                ),
                BudgetCardUiModel(
                    budgetId = 2,
                    categoryId = 2,
                    categoryName = "Shopping",
                    month = LocalDate.now().monthValue,
                    year = LocalDate.now().year,
                    isActive = true,
                    spentAmount = 400.0,
                    budgetMaxAmount = 1000.0,
                    budgetMinAmount = 300.0,
                    icon = Icons.Default.ShoppingBag,
                    iconColor = Color(0xFF16A34A)
                ),
                BudgetCardUiModel(
                    budgetId = 3,
                    categoryId = 3,
                    categoryName = "Transport",
                    month = LocalDate.now().minusMonths(1).monthValue,
                    year = LocalDate.now().minusMonths(1).year,
                    isActive = false,
                    spentAmount = 1200.0,
                    budgetMaxAmount = 2200.0,
                    budgetMinAmount = 1700.0,
                    icon = Icons.Default.DirectionsCar,
                    iconColor = Color(0xFF2563EB)
                )
            ),
            onCreateBudgetClick = {},
            onBudgetClick = {}
        )
    }
}