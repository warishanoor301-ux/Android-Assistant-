package com.androidassistant.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Background = Color(0xFF0B1013)
val Surface = Color(0xFF151E23)
val Accent = Color(0xFF5ED7D1)
val Muted = Color(0xFF9BAEB5)
val Outline = Color(0xFF304047)

private val Colors = darkColorScheme(
    primary = Accent,
    onPrimary = Color(0xFF06201F),
    background = Background,
    onBackground = Color(0xFFE8F0F0),
    surface = Surface,
    onSurface = Color(0xFFE8F0F0),
    surfaceVariant = Surface,
    onSurfaceVariant = Muted,
    outline = Outline,
)

@Composable
fun AndroidAssistantTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
