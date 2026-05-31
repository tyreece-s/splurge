package com.group3.splurge.ui.components.expense

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.group3.splurge.ui.components.common.SplurgeSurfaceCard
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme

@Composable
fun ExpenseSummaryCard(
    totalSpent: Double,
    modifier: Modifier = Modifier
) {
    SplurgeSurfaceCard(modifier = modifier) {
        Text(
            text = "Total Expenses",
            style = AppTypography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "ZAR ${"%.2f".format(totalSpent)}",
            style = AppTypography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ExpenseSummaryCardPreview() {
    SplurgeTheme {
        ExpenseSummaryCard(totalSpent = 1950.00, modifier = Modifier.padding(16.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun ExpenseSummaryCardZeroPreview() {
    SplurgeTheme {
        ExpenseSummaryCard(totalSpent = 0.0, modifier = Modifier.padding(16.dp))
    }
}
