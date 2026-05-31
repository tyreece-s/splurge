package com.group3.splurge.ui.models

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*

/**
 * Single source of truth for category icon choices shown in Add Category
 * and resolved elsewhere via [com.group3.splurge.ui.converters.textToIcon].
 */
object CategoryIconOptions {
    val all: List<IconUiModel> = listOf(
        IconUiModel("GROCERIES", "Groceries", Icons.Outlined.ShoppingCart),
        IconUiModel("HOUSING", "Housing", Icons.Outlined.Home),
        IconUiModel("TRANSPORT", "Transport", Icons.Outlined.DirectionsCar),
        IconUiModel("DINING", "Dining", Icons.Outlined.Restaurant),
        IconUiModel("ENTERTAINMENT", "Entertainment", Icons.Outlined.ConfirmationNumber),
        IconUiModel("HEALTH", "Health", Icons.Outlined.MedicalServices),
        IconUiModel("UTILITIES", "Utilities", Icons.Outlined.Lightbulb),
        IconUiModel("SAVINGS", "Savings", Icons.Outlined.Savings),
        IconUiModel("EDUCATION", "Education", Icons.Outlined.School),
        IconUiModel("TRAVEL", "Travel", Icons.Outlined.Flight),
        IconUiModel("SHOPPING", "Shopping", Icons.Outlined.ShoppingBag),
        IconUiModel("FITNESS", "Fitness", Icons.Outlined.FitnessCenter),
        IconUiModel("PETS", "Pets", Icons.Outlined.Pets),
        IconUiModel("GIFTS", "Gifts", Icons.Outlined.CardGiftcard),
        IconUiModel("COFFEE", "Coffee", Icons.Outlined.LocalCafe),
        IconUiModel("FUEL", "Fuel", Icons.Outlined.LocalGasStation),
        IconUiModel("PHONE", "Phone", Icons.Outlined.Phone),
        IconUiModel("BEAUTY", "Beauty", Icons.Outlined.Spa),
        IconUiModel("TECH", "Tech", Icons.Outlined.Devices),
        IconUiModel("INSURANCE", "Insurance", Icons.Outlined.Security),
        IconUiModel("SUBSCRIPTIONS", "Subscriptions", Icons.Outlined.Subscriptions),
        IconUiModel("PERSONAL", "Personal", Icons.Outlined.Person),
        IconUiModel("OTHER", "Other", Icons.Outlined.Category),
    )
}
