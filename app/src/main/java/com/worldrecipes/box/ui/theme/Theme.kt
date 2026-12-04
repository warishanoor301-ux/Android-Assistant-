package com.worldrecipes.box.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---- Brand: exactly TWO colors (solid, no gradients) ----
val Terracotta = Color(0xFFC96F4A)
val Cream = Color(0xFFFFF9F1)

// Neutrals (text / dark mode surfaces): not brand colors
private val Ink = Color(0xFF2B2522)
private val InkSoft = Color(0xFF6E625B)
private val Night = Color(0xFF1B1816)
private val NightCard = Color(0xFF26221F)

private val LightColors = lightColorScheme(
    primary = Terracotta,
    onPrimary = Cream,
    primaryContainer = Terracotta.copy(alpha = 0.14f),
    onPrimaryContainer = Terracotta,
    secondary = Terracotta,
    onSecondary = Cream,
    tertiary = Terracotta,
    background = Cream,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Terracotta.copy(alpha = 0.08f),
    onSurfaceVariant = InkSoft,
    outline = Terracotta.copy(alpha = 0.35f),
    outlineVariant = Terracotta.copy(alpha = 0.15f)
)

private val DarkColors = darkColorScheme(
    primary = Terracotta,
    onPrimary = Cream,
    primaryContainer = Terracotta.copy(alpha = 0.22f),
    onPrimaryContainer = Cream,
    secondary = Terracotta,
    onSecondary = Cream,
    tertiary = Terracotta,
    background = Night,
    onBackground = Cream,
    surface = NightCard,
    onSurface = Cream,
    surfaceVariant = Terracotta.copy(alpha = 0.16f),
    onSurfaceVariant = Cream.copy(alpha = 0.7f),
    outline = Terracotta.copy(alpha = 0.5f),
    outlineVariant = Terracotta.copy(alpha = 0.25f)
)

private val AppTypography = Typography(
    displaySmall = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, lineHeight = 38.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, lineHeight = 32.sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 24.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 18.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp)
)

/** "en" or "ur" */
val LocalLanguage = compositionLocalOf { "en" }

@Composable
fun tr(en: String, ur: String): String = if (LocalLanguage.current == "ur") ur else en

@Composable
fun WorldRecipesTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
