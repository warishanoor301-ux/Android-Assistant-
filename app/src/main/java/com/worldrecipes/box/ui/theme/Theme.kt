package com.worldrecipes.box.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ---- Warm Organic Culinary palette (solid colors, NO gradients) ----
val CreamWhite = Color(0xFFFFF9F1)
val Terracotta = Color(0xFFC96F4A)
val SageGreen  = Color(0xFF87977A)
val DeepOlive  = Color(0xFF394B35)
val WarmBeige  = Color(0xFFEDE1D1)
val SoftCoral  = Color(0xFFE99A7B)

val DarkBg      = Color(0xFF2A2420)
val DarkSurface = Color(0xFF3A322C)
val DarkText    = Color(0xFFF3EADF)

enum class ThemeColor { TERRA, SAGE, OLIVE }

@Composable
fun WorldRecipesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeColor: ThemeColor = ThemeColor.TERRA,
    content: @Composable () -> Unit
) {
    val primary = when (themeColor) {
        ThemeColor.TERRA -> Terracotta
        ThemeColor.SAGE  -> SageGreen
        ThemeColor.OLIVE -> DeepOlive
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primary,
            secondary = SageGreen,
            tertiary = SoftCoral,
            background = DarkBg,
            surface = DarkSurface,
            onBackground = DarkText,
            onSurface = DarkText,
            onPrimary = Color.White
        )
    } else {
        lightColorScheme(
            primary = primary,
            secondary = SageGreen,
            tertiary = SoftCoral,
            background = CreamWhite,
            surface = WarmBeige,
            onBackground = DeepOlive,
            onSurface = DeepOlive,
            onPrimary = Color.White
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MaterialTheme.typography,
        content = content
    )
}
