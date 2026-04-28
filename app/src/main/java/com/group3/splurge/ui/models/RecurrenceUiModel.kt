package com.group3.splurge.ui.models

import androidx.compose.ui.graphics.vector.ImageVector
import com.group3.splurge.data.local.entities.Recurrence

data class RecurrenceUiModel(
    val label: String,
    val icon: ImageVector,
    val recurrence: Recurrence
)
