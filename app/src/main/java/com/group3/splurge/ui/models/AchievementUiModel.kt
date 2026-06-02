package com.group3.splurge.ui.models

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

private val Gold = Color(0xFFFFD700)
private val Blue = Color(0xFF64B5F6)
private val Purple = Color(0xFFCE93D8)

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
                tint = Gold
            ),
            "first_budget" to AchievementUiModel(
                name = "First Budget",
                icon = Icons.Filled.EmojiEvents,
                description = "Enter your first budget",
                tint = Gold
            ),
            "first_photo" to AchievementUiModel(
                name = "Photographer",
                icon = Icons.Filled.EmojiEvents,
                description = "Add your first receipt photo to the app",
                tint = Blue
            ),
            "custom_category" to AchievementUiModel(
                name = "Customizer",
                icon = Icons.Filled.EmojiEvents,
                description = "Create your own custom category",
                tint = Purple
            ),
            "five_entries" to AchievementUiModel(
                name = "5 Entries",
                icon = Icons.Filled.EmojiEvents,
                description = "Enter five expenses",
                tint = Blue
            ),
            "ten_entries" to AchievementUiModel(
                name = "10 Entries",
                icon = Icons.Filled.EmojiEvents,
                description = "Enter ten expenses",
                tint = Blue
            ),
            "twenty_entries" to AchievementUiModel(
                name = "20 Entries",
                icon = Icons.Filled.EmojiEvents,
                description = "Enter twenty expenses",
                tint = Blue
            ),
            "fifty_entries" to AchievementUiModel(
                name = "50 Entries",
                icon = Icons.Filled.EmojiEvents,
                description = "Enter fifty expenses",
                tint = Gold
            ),
            "hundred_entries" to AchievementUiModel(
                name = "100 Entries",
                icon = Icons.Filled.EmojiEvents,
                description = "Enter one hundred expenses",
                tint = Gold
            ),
            "one_budget_streak" to AchievementUiModel(
                name = "Basic Budgeteer",
                icon = Icons.Filled.EmojiEvents,
                description = "Meet all your budgets for one month",
                tint = Purple
            ),
            "three_budget_streak" to AchievementUiModel(
                name = "Advanced Accountant",
                icon = Icons.Filled.EmojiEvents,
                description = "Meet all your budgets for three months",
                tint = Purple
            ),
            "12_budget_streak" to AchievementUiModel(
                name = "Master of Coin",
                icon = Icons.Filled.EmojiEvents,
                description = "Meet all your budgets for a year",
                tint = Gold
            ),
        )
    }
}
