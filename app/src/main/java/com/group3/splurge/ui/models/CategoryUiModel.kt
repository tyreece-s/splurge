package com.group3.splurge.ui.models

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class CategoryUiModel(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val color: Color
)
