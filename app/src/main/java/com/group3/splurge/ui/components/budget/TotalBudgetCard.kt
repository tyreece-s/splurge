package com.group3.splurge.ui.components.budget

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import com.group3.splurge.ui.components.common.SplurgeSurfaceCard
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme

@Composable
fun TotalBudgetCard(
    totalSpent: Double,
    totalBudget: Double,
    dateRange: String,
    modifier: Modifier = Modifier
) {
    val progress = if (totalBudget > 0) {
        (totalSpent / totalBudget).coerceIn(0.0, 1.0).toFloat()
    } else 0f

    val remaining = totalBudget - totalSpent
    val isOver = remaining < 0

    SplurgeSurfaceCard(modifier = modifier) {
        Text(
            text = "TOTAL MONTHLY BUDGET",
            style = AppTypography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "ZAR ${totalSpent.toInt()} of ZAR ${totalBudget.toInt()}",
            style = AppTypography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50.dp)),
            color = if (isOver) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = dateRange,
            style = AppTypography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (isOver) {
                "ZAR ${kotlin.math.abs(remaining).toInt()} over limit"
            } else {
                "ZAR ${remaining.toInt()} remaining"
            },
            style = AppTypography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (isOver) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TotalBudgetCardPreview() {
    SplurgeTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            TotalBudgetCard(
                totalSpent = 3200.0,
                totalBudget = 5000.0,
                dateRange = "March 1, 2026 — March 31, 2026"
            )
        }
    }
}