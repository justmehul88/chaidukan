package com.chaidukan.stock.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Green = Color(0xFF52B374)
val Blue = Color(0xFF4A90E2)
val Ink = Color(0xFF2B2D3A)
val Gray = Color(0xFF9A9CA5)
val Placeholder = Color(0xFFF3F3F3)
val Line = Color(0xFFE3E3E6)

@Composable
fun ChaiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Green,
            onPrimary = Color.White,
            background = Color.White,
            surface = Color.White,
            onBackground = Ink,
            onSurface = Ink,
        ),
        content = content,
    )
}
