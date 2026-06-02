package com.group3.splurge.ui.components.expense

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.Recurrence
import com.group3.splurge.ui.helpers.sortedForDisplay
import com.group3.splurge.ui.converters.hexToColor
import com.group3.splurge.ui.converters.textToIcon
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import androidx.compose.ui.platform.LocalLocale

@Composable
fun DateGroupedExpenseList(
    expenses: List<Expense>,
    categories: List<Category>,
    onExpenseClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (expenses.isEmpty()) {
        Text(
            text = "No expenses to display.",
            style = AppTypography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(vertical = 16.dp)
        )
        return
    }

    val today = LocalDate.now()
    val yesterday = today.minusDays(1)

    // Newest first: expense date, then when it was added, then id.
    val grouped = expenses
        .sortedForDisplay()
        .groupBy { it.date.toLocalDate() }
        .entries
        .sortedByDescending { it.key }

    Column(modifier = modifier.fillMaxWidth()) {
        grouped.forEach { (date, dayExpenses) ->
            val dateLabel = when (date) {
                today -> "TODAY"
                yesterday -> "YESTERDAY"
                else -> date.format(
                    DateTimeFormatter.ofPattern("d MMM yyyy").withLocale(LocalLocale.current.platformLocale)
                ).uppercase()
            }

            // Date header
            Text(
                text = dateLabel,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )

            // Expenses for this date
            Column {
                dayExpenses.forEach { expense ->
                    val category = categories.find { it.categoryId == expense.categoryId }
                    ExpenseRow(
                        title = category?.name ?: "Unknown",
                        description = expense.description ?: "No description",
                        amount = "R${"%.2f".format(expense.value)}",
                        icon = textToIcon(category?.icon ?: ""),
                        iconColor = hexToColor(category?.color ?: "#FF888888"),
                        photoUrl = expense.photoUrl,
                        onClick = { onExpenseClick(expense.expenseId) }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DateGroupedExpenseListPreview() {
    val now = OffsetDateTime.now()
    val expenses = listOf(
        Expense(1, 1, 185.0, now, "Lunch at The Grind", "exampleurl", Recurrence.NEVER),
        Expense(2, 2, 1200.0, now, "New Sneakers", null, Recurrence.NEVER),
        Expense(3, 1, 65.0, now.minusDays(1), "Uber to Office", null, Recurrence.NEVER),
        Expense(4, 2, 450.0, now.minusDays(3), "Weekly shop", null, Recurrence.NEVER),
        Expense(5, 1, 320.0, now.minusDays(3), "Dinner", null, Recurrence.NEVER),
    )

    val categories = listOf(
        Category(1, "user1", "Food & Dining", "DINING", "#FFDB2777"),
        Category(2, "user1", "Shopping", "GROCERIES", "#FF2563EB"),
    )

    SplurgeTheme {
        DateGroupedExpenseList(
            expenses = expenses,
            categories = categories,
            onExpenseClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DateGroupedExpenseListEmptyPreview() {
    SplurgeTheme {
        DateGroupedExpenseList(
            expenses = emptyList(),
            categories = emptyList(),
            onExpenseClick = {}
        )
    }
}