package com.group3.splurge.ui.components.picker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.group3.splurge.ui.models.CategoryUiModel
import com.group3.splurge.ui.theme.AppTypography
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color

@Composable
fun <T> PickerGrid(
    items: List<T>,
    modifier: Modifier = Modifier,
    columns: Int = 4,
    itemContent: @Composable (T) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items) {
            item -> itemContent(item)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun PickerGridPreview() {
    val sampleCategories = listOf(
        CategoryUiModel("1", "Food", Icons.Default.Restaurant, Color(0xFFEA580C)),
        CategoryUiModel("2", "Shopping", Icons.Default.ShoppingBag, Color(0xFF2563EB)),
        CategoryUiModel("3", "Transport", Icons.Default.DirectionsCar, Color(0xFF7C3AED)),
        CategoryUiModel("4", "Leisure", Icons.Default.Movie, Color(0xFFDB2777)),
        CategoryUiModel("5", "Health", Icons.Default.MedicalServices, Color(0xFF16A34A)),
        CategoryUiModel("6", "Home", Icons.Default.Home, Color(0xFF4F46E5)),
        CategoryUiModel("7", "Education", Icons.Default.School, Color(0xFFD97706)),
        CategoryUiModel("8", "Travel", Icons.Default.Flight, Color(0xFF0891B2)),
        CategoryUiModel("9", "Sports", Icons.Default.FitnessCenter, Color(0xFFDC2626)),
        CategoryUiModel("10", "Finance", Icons.Default.AccountBalance, Color(0xFF059669)),
        CategoryUiModel("11", "Bills", Icons.Default.Payments, Color(0xFF6366F1))
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        PickerGrid(items = sampleCategories) { category ->
            PickerItem(
                label = category.label,
                icon = category.icon,
                color = category.color,
            )
        }
    }
}