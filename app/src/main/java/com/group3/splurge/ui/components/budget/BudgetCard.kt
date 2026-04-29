package com.group3.splurge.ui.components.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme

@Composable
fun BudgetCard(
    categoryName: String,
    dateRange: String,
    spentAmount: Double,
    budgetMinAmount: Double,
    budgetMaxAmount: Double,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val progress = if (budgetMaxAmount > 0) {
        (spentAmount / budgetMaxAmount).coerceIn(0.0, 1.0).toFloat()
    } else {
        0f
    }

    val difference = budgetMaxAmount - spentAmount

    val statusText = when {
        spentAmount < budgetMinAmount -> "Below minimum goal"
        spentAmount > budgetMaxAmount -> "ZAR ${kotlin.math.abs(difference).toInt()} over limit"
        else -> "Within goal range"
    }

    val statusColor = when {
        spentAmount > budgetMaxAmount -> MaterialTheme.colorScheme.error
        spentAmount < budgetMinAmount -> MaterialTheme.colorScheme.tertiary
        else -> iconColor
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(iconColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = categoryName,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = categoryName,
                    style = AppTypography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = dateRange,
                    style = AppTypography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Open budget details",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "ZAR ${spentAmount.toInt()} spent",
            style = AppTypography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = "Goal: ZAR ${budgetMinAmount.toInt()} — ZAR ${budgetMaxAmount.toInt()}",
            style = AppTypography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50.dp)),
            color = statusColor,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (spentAmount in budgetMinAmount..budgetMaxAmount) {
                "ZAR ${difference.toInt()} remaining"
            } else {
                statusText
            },
            style = AppTypography.bodyMedium,
            color = statusColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun BudgetCardPreview() {
    SplurgeTheme {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            BudgetCard(
                categoryName = "Food",
                dateRange = "Mar 1 — Mar 31",
                spentAmount = 1550.0,
                budgetMaxAmount = 1500.0,
                budgetMinAmount = 500.0,
                icon = Icons.Default.Restaurant,
                iconColor = Color(0xFFFF9800)
            )
        }
    }
}