package com.group3.splurge.ui.converters

import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt

fun colorToHex(color: Color): String {
    return String.format("#%08X", (color.value shr 32).toInt())
}

fun hexToColor(hexString: String): Color {
    return Color(hexString.toColorInt())
}