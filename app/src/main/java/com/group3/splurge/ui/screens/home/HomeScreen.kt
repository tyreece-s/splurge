package com.group3.splurge.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.group3.splurge.R
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.Recurrence
import com.group3.splurge.navigation.Screen
import com.group3.splurge.ui.components.common.LoadingOverlay
import com.group3.splurge.ui.components.budget.TotalBudgetCard
import com.group3.splurge.ui.components.charts.SpendingBarChart
import com.group3.splurge.ui.components.expense.ExpenseRow
import com.group3.splurge.ui.components.expense.DateGroupedExpenseList
import com.group3.splurge.ui.converters.hexToColor
import com.group3.splurge.ui.converters.textToIcon
import com.group3.splurge.ui.models.BudgetUiModel
import com.group3.splurge.ui.screens.budget.formatBudgetMonth
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme
import com.group3.splurge.viewmodel.HomeViewModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val displayName by viewModel.displayName.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val categories by viewModel.getAllCategories().collectAsState(initial = emptyList())
    val isSyncing by viewModel.isSyncing.collectAsState()
    val isLoggingOut by viewModel.isLoggingOut.collectAsState()

    val budgets by viewModel.budgetUiModels.collectAsState()
    val activeBudgets = budgets.filter { it.isActive }

    val userExpenses = remember(expenses, categories, isSyncing) {
        when {
            isSyncing -> expenses
            categories.isEmpty() -> expenses
            else -> expenses.filter { expense ->
                categories.any { it.categoryId == expense.categoryId }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HomeScreenContent(
            displayName = displayName,
            expenses = userExpenses,
            categories = categories,
            budgets = activeBudgets,
            logoutEnabled = !isLoggingOut && !isSyncing,
            onLogout = {
                viewModel.logout {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            },
        onOpenExpense = { id ->
            navController.navigate(Screen.ExpenseDetails.createRoute(id))
        },
            onAddExpense = {
                navController.navigate(Screen.AddExpense.route)
            }
        )

        if (isSyncing || isLoggingOut) {
            LoadingOverlay(
                message = if (isLoggingOut) "Syncing before logout…" else "Syncing your data…"
            )
        }
    }
}

@Composable
fun HomeScreenContent(
    displayName: String,
    expenses: List<Expense>,
    categories: List<Category>,
    budgets: List<BudgetUiModel>,
    logoutEnabled: Boolean = true,
    onLogout: () -> Unit,
    onOpenExpense: (Int) -> Unit,
    onAddExpense: () -> Unit,
) {
    val greeting = when (LocalTime.now().hour) {
        in 0..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        else -> "Good evening"
    }

    androidx.compose.material3.Scaffold(
        floatingActionButton = {
            com.group3.splurge.ui.components.home.FloatingAddButton(onClick = onAddExpense)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .padding(top = 52.dp, bottom = 32.dp)
        ) {
            // Top bar — logo + logout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.home_splurge_logo),
                    contentDescription = "Splurge logo",
                    modifier = Modifier.size(width = 120.dp, height = 60.dp)
                )

                IconButton(
                    onClick = onLogout,
                    enabled = logoutEnabled
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = "Logout",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Greeting
            Text(
                text = "$greeting, $displayName",
                style = AppTypography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Budget summary placeholder
            TotalBudgetCard(
                totalSpent = budgets.sumOf { it.spentAmount },
                totalBudget = budgets.sumOf { it.budgetMaxAmount },
                dateRange = formatBudgetMonth(
                    month = LocalDate.now().monthValue,
                    year = LocalDate.now().year
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Month selector placeholder
            SpendingBarChart(expenses = expenses)

            Spacer(modifier = Modifier.height(20.dp))

            // Recent expenses placeholder
            Text(
                text = "RECENT",
                style = AppTypography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (expenses.isEmpty()) {
                Text(
                    text = "No recent expenses.",
                    style = AppTypography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                DateGroupedExpenseList(
                    expenses = expenses,
                    categories = categories,
                    onExpenseClick = onOpenExpense
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
        val expenses = listOf(
            Expense(1, 2, 250.0, OffsetDateTime.now(), null, null, Recurrence.NEVER),
            Expense(2, 3, 250.0, OffsetDateTime.now(), null, null, Recurrence.NEVER),
            Expense(3, 4, 250.0, OffsetDateTime.now(), null, null, Recurrence.NEVER),
            Expense(4, 5, 250.0, OffsetDateTime.now(), null, null, Recurrence.NEVER)
        )

        val categories = listOf(
            Category(
                categoryId = 2,
                userId = "843df96c-aaff-4eec-b77f-92c6e354444b",
                name = "Transport",
                icon = "TRANSPORT",
                color = "#FF2563EB"
            ),
            Category(
                categoryId = 3,
                userId = "843df96c-aaff-4eec-b77f-92c6e354444b",
                name = "Dining",
                icon = "DINING",
                color = "#FFDB2777"
            ),
            Category(
                categoryId = 4,
                userId = "843df96c-aaff-4eec-b77f-92c6e354444b",
                name = "Health",
                icon = "HEALTH",
                color = "#FF16A34A"
            ),
            Category(
                categoryId = 5,
                userId = "d3cc2e04-37f9-4f3a-a336-d694d6db1ad8",
                name = "Housing",
                icon = "HOUSING",
                color = "#FF4F46E5"
            ),
            Category(
                categoryId = 6,
                userId = "d3cc2e04-37f9-4f3a-a336-d694d6db1ad8",
                name = "Groceries",
                icon = "GROCERIES",
                color = "#FFEA580C"
            ),
            Category(
                categoryId = 7,
                userId = "d3cc2e04-37f9-4f3a-a336-d694d6db1ad8",
                name = "Entertainment",
                icon = "ENTERTAINMENT",
                color = "#FF9333EA"
            ),
            Category(
                categoryId = 8,
                userId = "d3cc2e04-37f9-4f3a-a336-d694d6db1ad8",
                name = "Savings",
                icon = "SAVINGS",
                color = "#FF059669"
            )
        )

        SplurgeTheme {
            HomeScreenContent(
                displayName = "John",
                expenses = expenses,
                categories = categories,
                budgets = emptyList(),
                onLogout = { },
                onOpenExpense = { },
                onAddExpense = { }
            )
        }
    }

    @Preview(showBackground = true)
    @Composable
    fun HomeScreenDarkPreview() {
        val expenses = listOf(
            Expense(1, 2, 250.0, OffsetDateTime.now(), null, null, Recurrence.NEVER),
            Expense(2, 3, 250.0, OffsetDateTime.now(), null, null, Recurrence.NEVER),
            Expense(3, 4, 250.0, OffsetDateTime.now(), null, null, Recurrence.NEVER),
            Expense(4, 5, 250.0, OffsetDateTime.now(), null, null, Recurrence.NEVER)
        )

        val categories = listOf(
            Category(
                categoryId = 2,
                userId = "843df96c-aaff-4eec-b77f-92c6e354444b",
                name = "Transport",
                icon = "TRANSPORT",
                color = "#FF2563EB"
            ),
            Category(
                categoryId = 3,
                userId = "843df96c-aaff-4eec-b77f-92c6e354444b",
                name = "Dining",
                icon = "DINING",
                color = "#FFDB2777"
            ),
            Category(
                categoryId = 4,
                userId = "843df96c-aaff-4eec-b77f-92c6e354444b",
                name = "Health",
                icon = "HEALTH",
                color = "#FF16A34A"
            ),
            Category(
                categoryId = 5,
                userId = "d3cc2e04-37f9-4f3a-a336-d694d6db1ad8",
                name = "Housing",
                icon = "HOUSING",
                color = "#FF4F46E5"
            ),
            Category(
                categoryId = 6,
                userId = "d3cc2e04-37f9-4f3a-a336-d694d6db1ad8",
                name = "Groceries",
                icon = "GROCERIES",
                color = "#FFEA580C"
            ),
            Category(
                categoryId = 7,
                userId = "d3cc2e04-37f9-4f3a-a336-d694d6db1ad8",
                name = "Entertainment",
                icon = "ENTERTAINMENT",
                color = "#FF9333EA"
            ),
            Category(
                categoryId = 8,
                userId = "d3cc2e04-37f9-4f3a-a336-d694d6db1ad8",
                name = "Savings",
                icon = "SAVINGS",
                color = "#FF059669"
            )
        )

        SplurgeTheme(darkTheme = true) {
            HomeScreenContent(
                displayName = "John",
                expenses = expenses,
                categories = categories,
                budgets = emptyList(),
                onLogout = { },
                onOpenExpense = { },
                onAddExpense = { }
            )
        }
    }