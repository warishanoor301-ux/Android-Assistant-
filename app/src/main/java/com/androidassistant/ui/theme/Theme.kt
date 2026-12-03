package com.androidassistant.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Background = Color(0xFF06141A)
val Surface = Color(0xFF12292D)
val Accent = Color(0xFF00E5C7)
val Aqua = Color(0xFF22D3EE)
val Muted = Color(0xFFB4C9C9)
val Outline = Color(0xFF385458)
val TextPrimary = Color(0xFFF1FAF8)

private val Colors = darkColorScheme(
    primary = Accent,
    onPrimary = Color(0xFF00332D),
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFF1A3439),
    onSurfaceVariant = Muted,
    outline = Outline,
    error = Color(0xFFFFB4AB),
)

@Composable
fun AndroidAssistantTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
