package com.group3.splurge.ui.converters

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

fun textToIcon(name: String): ImageVector {
    return when (name) {
        "GROCERIES" -> Icons.Outlined.ShoppingCart
        "HOUSING" -> Icons.Outlined.Home
        "TRANSPORT" -> Icons.Outlined.DirectionsCar
        "DINING" -> Icons.Outlined.Restaurant
        "ENTERTAINMENT" -> Icons.Outlined.ConfirmationNumber
        "HEALTH" -> Icons.Outlined.MedicalServices
        "UTILITIES" -> Icons.Outlined.Lightbulb
        "SAVINGS" -> Icons.Outlined.Savings
        "EDUCATION" -> Icons.Outlined.School
        "TRAVEL" -> Icons.Outlined.Flight
        "SHOPPING" -> Icons.Outlined.ShoppingBag
        "FITNESS" -> Icons.Outlined.FitnessCenter
        "PETS" -> Icons.Outlined.Pets
        "GIFTS" -> Icons.Outlined.CardGiftcard
        "COFFEE" -> Icons.Outlined.LocalCafe
        "FUEL" -> Icons.Outlined.LocalGasStation
        "PHONE" -> Icons.Outlined.Phone
        "BEAUTY" -> Icons.Outlined.Spa
        "TECH" -> Icons.Outlined.Devices
        "INSURANCE" -> Icons.Outlined.Security
        "SUBSCRIPTIONS" -> Icons.Outlined.Subscriptions
        "PERSONAL" -> Icons.Outlined.Person
        "OTHER" -> Icons.Outlined.Category
        else -> Icons.Outlined.QuestionMark
    }
}
