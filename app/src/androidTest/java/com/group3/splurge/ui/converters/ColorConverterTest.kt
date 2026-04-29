package com.group3.splurge.ui.converters

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.test.ext.junit.runners.AndroidJUnit4
import junit.framework.TestCase.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ColorConverterTest {

    @Test
    fun colorToHex_convertsCorrectly() {
        val red = Color.Red // #FFFF0000
        val blue = Color.Blue // #FF0000FF
        val transparentGreen = Color(0x8800FF00)

        assertEquals("#FFFF0000", colorToHex(red))
        assertEquals("#FF0000FF", colorToHex(blue))
        assertEquals("#8800FF00", colorToHex(transparentGreen))
    }

    @Test
    fun hexToColor_convertsCorrectly() {
        val hex = "#FF00FF00" // Green
        val expected = Color.Green
        val result = hexToColor(hex)

        assertEquals(expected.toArgb(), result.toArgb())
    }

    @Test
    fun colorConversion_isIdempotent() {
        val originalColor = Color(0xFF123456)
        val hex = colorToHex(originalColor)
        val resultColor = hexToColor(hex)

        assertEquals(originalColor.toArgb(), resultColor.toArgb())
    }

    @Test(expected = IllegalArgumentException::class)
    fun hexToColor_invalidHex_throwsException() {
        hexToColor("not-a-color")
    }
}