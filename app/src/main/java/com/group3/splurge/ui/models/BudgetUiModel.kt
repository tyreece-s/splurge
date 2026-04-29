package com.group3.splurge.ui.models

data class BudgetUiModel(
    val budgetId: Int,
    val categoryId: Int,
    val categoryName: String,
    val month: Int,
    val year: Int,
    val isActive: Boolean,
    val spentAmount: Double,
    val budgetMinAmount: Double,
    val budgetMaxAmount: Double,
    val iconName: String,
    val iconColorHex: String
)