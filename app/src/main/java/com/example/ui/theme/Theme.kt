package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VioletContainer = androidx.compose.ui.graphics.Color(0xFF2B1E5C)
private val PinkContainer = androidx.compose.ui.graphics.Color(0xFF4A1B3B)

private val HyperDarkColorScheme = darkColorScheme(
    primary = AccentGlowViolet,
    onPrimary = TextPrimary,
    primaryContainer = VioletContainer,
    onPrimaryContainer = TextPrimary,
    secondary = AccentGlowPink,
    onSecondary = TextPrimary,
    secondaryContainer = PinkContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = AccentGlowBlue,
    onTertiary = ObsidianNight,
    background = ObsidianNight,
    onBackground = TextPrimary,
    surface = DeepIndigoSurface,
    onSurface = TextPrimary,
    surfaceVariant = GlassCardFill,
    onSurfaceVariant = TextSecondary,
    outline = HairlineLight,
    outlineVariant = HairlineSoft,
    error = DangerRose,
    onError = TextPrimary
)

val HyperShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun HyperMusicTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HyperDarkColorScheme,
        typography = HyperTypography,
        shapes = HyperShapes,
        content = content
    )
}
