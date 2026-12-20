package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val GoldenFairchildDarkColorScheme = darkColorScheme(
    primary = GoldenStar,
    secondary = FairStarCyan,
    tertiary = StarchildPurple,
    background = CosmicDarkBackground,
    surface = CosmicSurface,
    surfaceVariant = CosmicSurfaceVariant,
    onPrimary = CosmicDarkBackground,
    onSecondary = CosmicDarkBackground,
    onTertiary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    error = NullBlockRed
)

@Composable
fun GoldenFairchildTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GoldenFairchildDarkColorScheme,
        typography = Typography,
        content = content
    )
}
