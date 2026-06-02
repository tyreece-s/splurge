package com.group3.splurge.ui.models

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class AchievementUiModel(
    val name: String,
    val icon: ImageVector,
    val description: String,
    val tint: Color,
    val progress: Int = 0,
) {
    companion object {
        val all: Map<String, AchievementUiModel> = mapOf(
            "first_entry" to AchievementUiModel(
                name = "First Entry",
                icon = Icons.Filled.EmojiEvents,
                description = "Enter your first expense into the app",
                tint = Color.White
            ),
            "first_budget" to AchievementUiModel(
                name = "First Budget",
                icon = Icons.Filled.EmojiEvents,
                description = "Enter your first budget",
                tint = Color.White
            ),
            "first_photo" to AchievementUiModel(
                name = "Photographer",
                icon = Icons.Filled.EmojiEvents,
                description = "Add your first receipt photo to the app",
                tint = Color.White
            ),
            "custom_category" to AchievementUiModel(
                name = "Customizer",
                icon = Icons.Filled.EmojiEvents,
                description = "Create your own custom category",
                tint = Color.White
            ),
            "five_entries" to AchievementUiModel(
                name = "5 Entries",
                icon = Icons.Filled.EmojiEvents,
                description = "Enter five expenses",
                tint = Color.White
            ),
            "ten_entries" to AchievementUiModel(
                name = "10 Entries",
                icon = Icons.Filled.EmojiEvents,
                description = "Enter ten expenses",
                tint = Color.White
            ),
            "twenty_entries" to AchievementUiModel(
                name = "20 Entries",
                icon = Icons.Filled.EmojiEvents,
                description = "Enter twenty expenses",
                tint = Color.White
            ),
            "fifty_entries" to AchievementUiModel(
                name = "50 Entries",
                icon = Icons.Filled.EmojiEvents,
                description = "Enter fifty expenses",
                tint = Color.White
            ),
            "hundred_entries" to AchievementUiModel(
                name = "100 Entries",
                icon = Icons.Filled.EmojiEvents,
                description = "Enter one hundred expenses",
                tint = Color.White
            ),
            "one_budget_streak" to AchievementUiModel(
                name = "Basic Budgeteer",
                icon = Icons.Filled.EmojiEvents,
                description = "Meet all your budgets for one month",
                tint = Color.White
            ),
            "three_budget_streak" to AchievementUiModel(
                name = "Advanced Accountant",
                icon = Icons.Filled.EmojiEvents,
                description = "Meet all your budgets for three months",
                tint = Color.White
            ),
            "12_budget_streak" to AchievementUiModel(
                name = "Master of Coin",
                icon = Icons.Filled.EmojiEvents,
                description = "Meet all your budgets for a year",
                tint = Color.White
            ),
        )
    }
}
