package com.group3.splurge.ui.components.charts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import java.time.LocalDate

data class ExpenseFilterState(
    val filter: MutableState<LineChartFilter>,
    val customStart: MutableState<LocalDate?>,
    val customEnd: MutableState<LocalDate?>,
    val customError: MutableState<String?>,
    val showFilterSheet: MutableState<Boolean>,
    val showStartPicker: MutableState<Boolean>,
    val showEndPicker: MutableState<Boolean>
)

@Composable
fun rememberExpenseFilterState(): ExpenseFilterState {
    return ExpenseFilterState(
        filter = remember { mutableStateOf(LineChartFilter.THIS_MONTH) },
        customStart = remember { mutableStateOf(null) },
        customEnd = remember { mutableStateOf(null) },
        customError = remember { mutableStateOf(null) },
        showFilterSheet = remember { mutableStateOf(false) },
        showStartPicker = remember { mutableStateOf(false) },
        showEndPicker = remember { mutableStateOf(false) }
    )
}