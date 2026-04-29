package com.group3.splurge.ui.converters

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IconConverterTest {

    // (Ankiersztajn, 2023)
    @Test
    fun textToIcon_validInputs_returnsCorrectIcons() {
        val expectations = mapOf(
            "GROCERIES" to Icons.Outlined.ShoppingCart,
            "HOUSING" to Icons.Outlined.Home,
            "TRANSPORT" to Icons.Outlined.DirectionsCar,
            "DINING" to Icons.Outlined.Restaurant,
            "ENTERTAINMENT" to Icons.Outlined.ConfirmationNumber,
            "HEALTH" to Icons.Outlined.MedicalServices,
            "UTILITIES" to Icons.Outlined.Lightbulb,
            "SAVINGS" to Icons.Outlined.Savings
        )

        expectations.forEach { (input, expectedIcon) ->
            assertEquals(
                "Failed for input: $input",
                expectedIcon,
                textToIcon(input)
            )
        }
    }

    @Test
    fun textToIcon_invalidInput_returnsQuestionMark() {
        val result = textToIcon("NON_EXISTENT_CATEGORY")
        assertEquals(Icons.Outlined.QuestionMark, result)
    }

    @Test
    fun textToIcon_emptyInput_returnsQuestionMark() {
        val result = textToIcon("")
        assertEquals(Icons.Outlined.QuestionMark, result)
    }

    @Test
    fun textToIcon_caseSensitivity_isStrict() {
        val result = textToIcon("groceries")
        assertEquals(Icons.Outlined.QuestionMark, result)
    }
}