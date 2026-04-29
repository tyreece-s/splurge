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
import com.group3.splurge.ui.components.expense.ExpenseRow
import com.group3.splurge.ui.converters.hexToColor
import com.group3.splurge.ui.converters.textToIcon
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme
import com.group3.splurge.viewmodel.HomeViewModel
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

    val userExpenses = expenses.filter { expense ->
        categories.any { it.categoryId == expense.categoryId }
    }

    HomeScreenContent(
        displayName = displayName,
        expenses = userExpenses,
        categories = categories,
        onLogout = {
            viewModel.logout()
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    )
}

@Composable
fun HomeScreenContent(
    displayName: String,
    expenses: List<Expense>,
    categories: List<Category>,
    onLogout: () -> Unit
) {
    val greeting = when (LocalTime.now().hour) {
        in 0..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        else -> "Good evening"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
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

            IconButton(onClick = onLogout) {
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
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "ZAR 0.00 spent",
                    style = AppTypography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "of ZAR 0.00 budget",
                    style = AppTypography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        )
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "// TODO: Daily allowance",
                    style = AppTypography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Month selector placeholder
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "// TODO: Month selector + spending chart",
                    style = AppTypography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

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
            val sortedExpenses = expenses.sortedBy { it.createdAt }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                sortedExpenses.forEach { expense ->
                    val category = categories.find { it.categoryId == expense.categoryId }

                    ExpenseRow(
                        title = category?.name ?: "Unknown",
                        description = expense.description ?: "No description",
                        amount = "R ${"%.2f".format(expense.value)}",
                        icon = textToIcon(category?.icon ?: ""),
                        iconColor = hexToColor(category?.color ?: "#888888"),
                        modifier = Modifier.padding(8.dp)
                    )
                }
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
            userId = "7fp8BT7hQRcsWZntyJxZZfmgX0g1",
            name = "Transport",
            icon = "TRANSPORT",
            color = "#FF2563EB"
        ),
        Category(
            categoryId = 3,
            userId = "7fp8BT7hQRcsWZntyJxZZfmgX0g1",
            name = "Dining",
            icon = "DINING",
            color = "#FFDB2777"
        ),
        Category(
            categoryId = 4,
            userId = "7fp8BT7hQRcsWZntyJxZZfmgX0g1",
            name = "Health",
            icon = "HEALTH",
            color = "#FF16A34A"
        ),
        Category(
            categoryId = 5,
            userId = "C2oL7JvQleVNL0vE2N0HHGDanEi1",
            name = "Housing",
            icon = "HOUSING",
            color = "#FF4F46E5"
        ),
        Category(
            categoryId = 6,
            userId = "C2oL7JvQleVNL0vE2N0HHGDanEi1",
            name = "Groceries",
            icon = "GROCERIES",
            color = "#FFEA580C"
        ),
        Category(
            categoryId = 7,
            userId = "C2oL7JvQleVNL0vE2N0HHGDanEi1",
            name = "Entertainment",
            icon = "ENTERTAINMENT",
            color = "#FF9333EA"
        ),
        Category(
            categoryId = 8,
            userId = "C2oL7JvQleVNL0vE2N0HHGDanEi1",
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
            onLogout = {}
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
            userId = "7fp8BT7hQRcsWZntyJxZZfmgX0g1",
            name = "Transport",
            icon = "TRANSPORT",
            color = "#FF2563EB"
        ),
        Category(
            categoryId = 3,
            userId = "7fp8BT7hQRcsWZntyJxZZfmgX0g1",
            name = "Dining",
            icon = "DINING",
            color = "#FFDB2777"
        ),
        Category(
            categoryId = 4,
            userId = "7fp8BT7hQRcsWZntyJxZZfmgX0g1",
            name = "Health",
            icon = "HEALTH",
            color = "#FF16A34A"
        ),
        Category(
            categoryId = 5,
            userId = "C2oL7JvQleVNL0vE2N0HHGDanEi1",
            name = "Housing",
            icon = "HOUSING",
            color = "#FF4F46E5"
        ),
        Category(
            categoryId = 6,
            userId = "C2oL7JvQleVNL0vE2N0HHGDanEi1",
            name = "Groceries",
            icon = "GROCERIES",
            color = "#FFEA580C"
        ),
        Category(
            categoryId = 7,
            userId = "C2oL7JvQleVNL0vE2N0HHGDanEi1",
            name = "Entertainment",
            icon = "ENTERTAINMENT",
            color = "#FF9333EA"
        ),
        Category(
            categoryId = 8,
            userId = "C2oL7JvQleVNL0vE2N0HHGDanEi1",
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
            onLogout = {}
        )
    }
}