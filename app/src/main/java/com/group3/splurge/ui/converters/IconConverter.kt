package com.group3.splurge.ui.converters

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

public fun textToIcon(name: String): ImageVector {
    return when (name) {
        "GROCERIES" -> Icons.Outlined.ShoppingCart
        "HOUSING" -> Icons.Outlined.Home
        "TRANSPORT" -> Icons.Outlined.DirectionsCar
        "DINING" -> Icons.Outlined.Restaurant
        "ENTERTAINMENT" -> Icons.Outlined.ConfirmationNumber
        "HEALTH" -> Icons.Outlined.MedicalServices
        "UTILITIES" -> Icons.Outlined.Lightbulb
        "SAVINGS" -> Icons.Outlined.Savings
        else -> Icons.Outlined.QuestionMark
    }
}