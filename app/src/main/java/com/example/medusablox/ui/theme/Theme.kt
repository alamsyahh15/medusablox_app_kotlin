package com.example.medusablox.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// The Christmas theme is permanent and always dark (no dynamic color), to match the website.
private val MedusaColorScheme = darkColorScheme(
    primary = Cranberry2,
    onPrimary = Color.White,
    primaryContainer = Cranberry3,
    onPrimaryContainer = GoldPale,
    secondary = Gold,
    onSecondary = PineBackground,
    secondaryContainer = Gold.copy(alpha = 0.14f),
    onSecondaryContainer = Gold,
    tertiary = Emerald,
    onTertiary = PineBackground,
    background = PineBackground,
    onBackground = Cream,
    surface = PineCard,
    onSurface = Cream,
    surfaceVariant = PineCard2,
    onSurfaceVariant = Muted,
    surfaceContainerLowest = PineDeep,
    surfaceContainerLow = PineCard2,
    surfaceContainer = PineCard,
    surfaceContainerHigh = PineCard3,
    surfaceContainerHighest = PineCard3,
    inverseSurface = Cream,
    inverseOnSurface = PineBackground,
    outline = OutlineMid,
    outlineVariant = OutlineSoft,
    error = Rose300,
    onError = PineBackground,
    scrim = Color.Black,
)

@Composable
fun MedusabloxTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MedusaColorScheme,
        typography = Typography,
        content = content,
    )
}
