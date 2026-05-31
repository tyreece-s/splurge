package com.group3.splurge.ui.converters

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.core.graphics.toColorInt

fun colorToHex(color: Color): String {
    return String.format("#%08X", (color.value shr 32).toInt())
}

fun hexToColor(hexString: String): Color {
    return Color(hexString.toColorInt())
}

/**
 * Returns a readable foreground colour (white or near-black) to place on top of an
 * arbitrary background colour, based on its perceived luminance. Used for dynamic
 * category-coloured banners/buttons where the background is not a fixed theme role.
 */
fun onColorFor(background: Color): Color {
    return if (background.luminance() > 0.5f) Color(0xFF1B1B1C) else Color.White
}