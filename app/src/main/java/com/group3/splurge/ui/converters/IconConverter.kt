package com.group3.splurge.ui.converters

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

public fun textToIcon(name: String): ImageVector {
    return when (name) {
        "Groceries" -> Icons.Outlined.ShoppingCart
        "Housing" -> Icons.Outlined.Home
        "Transport" -> Icons.Outlined.DirectionsCar
        "Dining" -> Icons.Outlined.Restaurant
        "Entertainment" -> Icons.Outlined.ConfirmationNumber
        "Health" -> Icons.Outlined.MedicalServices
        "Utilities" -> Icons.Outlined.Lightbulb
        "Savings" -> Icons.Outlined.Savings
        else -> Icons.Outlined.QuestionMark
    }
}