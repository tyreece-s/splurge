package com.group3.splurge.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.Recurrence
import com.group3.splurge.ui.converters.hexToColor
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme
import java.time.OffsetDateTime

data class DonutSlice(
    val categoryName: String,
    val color: Color,
    val amount: Double,
    val percentage: Float
)

@Composable
fun SpendingDonutChart(
    expenses: List<Expense>,
    categories: List<Category>,
    modifier: Modifier = Modifier
) {
    // Group expenses by category and compute totals
    val realCategories = categories.filter { it.categoryId != -1 }
    val total = expenses.sumOf { it.value }

    if (total == 0.0 || realCategories.isEmpty()) {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Text(
                text = "No category data to display.",
                style = AppTypography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(20.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }
        return
    }

    val slices = realCategories.mapNotNull { category ->
        val categoryTotal = expenses
            .filter { it.categoryId == category.categoryId }
            .sumOf { it.value }
        if (categoryTotal == 0.0) null
        else DonutSlice(
            categoryName = category.name,
            color = hexToColor(category.color),
            amount = categoryTotal,
            percentage = (categoryTotal / total * 100).toFloat()
        )
    }.sortedByDescending { it.amount }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {

            Text(
                text = "Categories",
                style = AppTypography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Donut chart
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(200.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                val strokeWidth = 48f
                val gapDegrees = 2f

                Canvas(modifier = Modifier.size(200.dp)) {
                    var startAngle = -90f
                    slices.forEach { slice ->
                        val sweepAngle = (slice.percentage / 100f) * 360f - gapDegrees
                        drawArc(
                            color = slice.color,
                            startAngle = startAngle,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            style = Stroke(width = strokeWidth)
                        )
                        startAngle += sweepAngle + gapDegrees
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Legend
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                slices.forEach { slice ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(slice.color, CircleShape)
                            )
                            Column {
                                Text(
                                    text = slice.categoryName,
                                    style = AppTypography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${"%.1f".format(slice.percentage)}%",
                                    style = AppTypography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = "ZAR ${"%.2f".format(slice.amount)}",
                            style = AppTypography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SpendingDonutChartPreview() {
    val now = OffsetDateTime.now()
    val expenses = listOf(
        Expense(1, 1, 780.0, now, null, null, Recurrence.NEVER),
        Expense(2, 1, 120.0, now.minusDays(1), null, null, Recurrence.NEVER),
        Expense(3, 2, 487.0, now.minusDays(2), null, null, Recurrence.NEVER),
        Expense(4, 3, 390.0, now.minusDays(3), null, null, Recurrence.NEVER),
        Expense(5, 4, 293.0, now.minusDays(4), null, null, Recurrence.NEVER),
    )
    val categories = listOf(
        Category(1, "user1", "Food & Dining", "DINING", "#FFDB2777"),
        Category(2, "user1", "Shopping", "GROCERIES", "#FF2563EB"),
        Category(3, "user1", "Transport", "TRANSPORT", "#FF7C3AED"),
        Category(4, "user1", "Housing", "HOUSING", "#FF4F46E5"),
    )
    SplurgeTheme {
        SpendingDonutChart(expenses = expenses, categories = categories)
    }
}

@Preview(showBackground = true)
@Composable
fun SpendingDonutChartEmptyPreview() {
    SplurgeTheme {
        SpendingDonutChart(expenses = emptyList(), categories = emptyList())
    }
}