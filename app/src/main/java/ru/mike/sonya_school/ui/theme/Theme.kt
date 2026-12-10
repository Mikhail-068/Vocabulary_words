package ru.mike.sonya_school.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

private val WordGameColors = lightColorScheme(
    primary = IslandTeal,
    onPrimary = Color.White,
    primaryContainer = IslandShore,
    onPrimaryContainer = IslandInk,
    background = IslandMist,
    onBackground = IslandInk,
    surface = IslandPaper,
    onSurface = IslandInk,
    surfaceVariant = IslandFoam,
    onSurfaceVariant = IslandMuted,
    outlineVariant = IslandEdge,
    secondaryContainer = IslandFoam,
    onSecondaryContainer = IslandInk,
    tertiaryContainer = IslandGold,
    onTertiaryContainer = IslandGoldInk,
)

@Composable
fun Sonya_schoolTheme(textScale: Float, content: @Composable () -> Unit) {
    val appTypography = remember(textScale) { IslandTypography.scaledBy(textScale) }
    MaterialTheme(
        colorScheme = WordGameColors,
        typography = appTypography,
        content = content,
    )
}

private fun Typography.scaledBy(scale: Float): Typography = copy(
    displayLarge = displayLarge.scaledBy(scale),
    displayMedium = displayMedium.scaledBy(scale),
    displaySmall = displaySmall.scaledBy(scale),
    headlineLarge = headlineLarge.scaledBy(scale),
    headlineMedium = headlineMedium.scaledBy(scale),
    headlineSmall = headlineSmall.scaledBy(scale),
    titleLarge = titleLarge.scaledBy(scale),
    titleMedium = titleMedium.scaledBy(scale),
    titleSmall = titleSmall.scaledBy(scale),
    bodyLarge = bodyLarge.scaledBy(scale),
    bodyMedium = bodyMedium.scaledBy(scale),
    bodySmall = bodySmall.scaledBy(scale),
    labelLarge = labelLarge.scaledBy(scale),
    labelMedium = labelMedium.scaledBy(scale),
    labelSmall = labelSmall.scaledBy(scale),
)

private fun TextStyle.scaledBy(scale: Float): TextStyle = copy(
    fontFamily = IslandFont,
    fontSize = fontSize * scale,
    lineHeight = lineHeight * scale,
    letterSpacing = letterSpacing * scale,
)
