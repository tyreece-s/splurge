package com.group3.splurge.ui.components.charts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.group3.splurge.ui.components.picker.BottomSheetDatePicker
import com.group3.splurge.ui.theme.AppTypography
import java.time.LocalDate
import java.time.OffsetDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseFilterSheet(
    state: ExpenseFilterState
) {
    val today = LocalDate.now()

    if (state.showFilterSheet.value) {
        ModalBottomSheet(
            onDismissRequest = { state.showFilterSheet.value = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = { BottomSheetDefaults.DragHandle() },
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    text = "View By",
                    style = AppTypography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 24.dp, top = 8.dp, bottom = 8.dp)
                )

                LineChartFilter.entries.forEach { option ->
                    val isSelected = state.filter.value == option
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                state.filter.value = option
                                state.customError.value = null
                                state.showFilterSheet.value = false
                                if (option == LineChartFilter.CUSTOM) {
                                    state.showStartPicker.value = true
                                }
                            }
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option.label,
                            style = AppTypography.bodyLarge,
                            color = if (isSelected)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                        if (isSelected) {
                            Text(
                                text = "✓",
                                color = MaterialTheme.colorScheme.primary,
                                style = AppTypography.bodyLarge
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }

    if (state.showStartPicker.value) {
        BottomSheetDatePicker(
            title = "Select Start Date",
            initialDate = OffsetDateTime.now(),
            onDismiss = { state.showStartPicker.value = false },
            onConfirm = { date ->
                val selected = date.toLocalDate()
                if (selected.isAfter(today)) {
                    state.customError.value = "Start date cannot be in the future"
                } else {
                    state.customStart.value = selected
                    state.customError.value = null
                    state.showStartPicker.value = false
                    state.showEndPicker.value = true
                }
            }
        )
    }

    if (state.showEndPicker.value) {
        BottomSheetDatePicker(
            title = "Select End Date",
            initialDate = OffsetDateTime.now(),
            onDismiss = { state.showEndPicker.value = false },
            onConfirm = { date ->
                val selected = date.toLocalDate()
                val start = state.customStart.value
                when {
                    selected.isAfter(today) ->
                        state.customError.value = "End date cannot be in the future"
                    start != null && selected.isBefore(start) ->
                        state.customError.value = "End date must be after start date"
                    start != null && selected == start ->
                        state.customError.value = "Start and end date cannot be the same"
                    else -> {
                        state.customEnd.value = selected
                        state.customError.value = null
                        state.showEndPicker.value = false
                    }
                }
            }
        )
    }
}