package com.group3.splurge.ui.components.budget

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.group3.splurge.ui.components.common.SplurgeSurfaceCard
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.group3.splurge.ui.helpers.BudgetCardStatus
import com.group3.splurge.ui.helpers.budgetTotalRemainingText
import com.group3.splurge.ui.helpers.budgetStatusColor
import com.group3.splurge.ui.helpers.calculateTotalBudgetStatus
import com.group3.splurge.ui.helpers.formatDailySpendMessage
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme
import java.time.LocalDate

private val DailySpendAccentPink = Color(0xFFDB2777)

@Composable
private fun PulsingInfoIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "dailySpendPulse")
    val scale by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dailySpendPulseScale"
    )
    val alpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dailySpendPulseAlpha"
    )

    Icon(
        imageVector = Icons.Outlined.Info,
        contentDescription = null,
        tint = tint.copy(alpha = alpha),
        modifier = modifier
            .size(16.dp)
            .scale(scale)
    )
}

@Composable
fun TotalBudgetCard(
    totalSpent: Double,
    totalBudget: Double,
    dateRange: String,
    month: Int = LocalDate.now().monthValue,
    year: Int = LocalDate.now().year,
    modifier: Modifier = Modifier
) {
    val progress = if (totalBudget > 0) {
        (totalSpent / totalBudget).coerceIn(0.0, 1.0).toFloat()
    } else 0f

    val remaining = totalBudget - totalSpent
    val status = calculateTotalBudgetStatus(totalSpent, totalBudget)
    val statusColor = budgetStatusColor(status)
    val dailySpendMessage = formatDailySpendMessage(remaining, month, year)

    SplurgeSurfaceCard(modifier = modifier) {
        Text(
            text = "TOTAL MONTHLY BUDGET",
            style = AppTypography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "R${totalSpent.toInt()} of R${totalBudget.toInt()}",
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
            color = statusColor,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )

        if (status == BudgetCardStatus.APPROACHING_MAX) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Approaching max",
                style = AppTypography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = statusColor
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        val remainingText = budgetTotalRemainingText(status, totalSpent, totalBudget)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dateRange,
                style = AppTypography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = remainingText,
                style = AppTypography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = statusColor
            )
        }

        dailySpendMessage?.let { message ->
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PulsingInfoIcon(tint = DailySpendAccentPink)
                Text(
                    text = message,
                    style = AppTypography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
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
                dateRange = "Mar 2026"
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TotalBudgetCardApproachingPreview() {
    SplurgeTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            TotalBudgetCard(
                totalSpent = 4400.0,
                totalBudget = 5000.0,
                dateRange = "Mar 2026"
            )
        }
    }
}
