package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val HomadeDarkColorScheme = darkColorScheme(
    primary = ScholarGold,
    onPrimary = Color(0xFF1A1400),
    primaryContainer = ScholarGoldSoft,
    onPrimaryContainer = ScholarGold,
    secondary = CampusMint,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = CampusMintSoft,
    onSecondaryContainer = CampusMintLight,
    tertiary = CampusMintLight,
    onTertiary = Color(0xFF062118),
    background = MidnightBackground,
    onBackground = PrimaryText,
    surface = ElevatedCharcoal,
    onSurface = PrimaryText,
    surfaceVariant = ElevatedSurface,
    onSurfaceVariant = SecondaryText,
    surfaceContainerLowest = MidnightBackground,
    surfaceContainerLow = Color(0xFF151515),
    surfaceContainer = ElevatedCharcoal,
    surfaceContainerHigh = ElevatedSurface,
    surfaceContainerHighest = CharcoalBorder,
    outline = CharcoalBorder,
    outlineVariant = Color(0xFF232323),
    error = StatusDanger,
    onError = Color(0xFF1C0404),
)

val HomadeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun HomadeTheme(content: @Composable () -> Unit) {
    // Deliberately dark-mode only to preserve the nocturnal "midnight study session" identity.
    MaterialTheme(
        colorScheme = HomadeDarkColorScheme,
        typography = HomadeTypography,
        shapes = HomadeShapes,
        content = content,
    )
}
