package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CafeGhazalColorScheme = darkColorScheme(
    primary = GhazalGold,
    onPrimary = OnGhazalGold,
    primaryContainer = GhazalGoldContainer,
    onPrimaryContainer = GhazalGoldBright,
    secondary = EmeraldMint,
    onSecondary = DeepTealObsidian,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = EmeraldMint,
    tertiary = SkyPaidBlue,
    onTertiary = DeepTealObsidian,
    tertiaryContainer = SkyPaidContainer,
    onTertiaryContainer = SkyPaidBlue,
    background = DeepTealObsidian,
    onBackground = IvoryCream,
    surface = MidnightSlate,
    onSurface = IvoryCream,
    surfaceVariant = ElevatedCardTeal,
    onSurfaceVariant = MutedMist,
    surfaceContainerLow = MidnightSlate,
    surfaceContainer = ElevatedCardTeal,
    surfaceContainerHigh = ElevatedCardHighlight,
    outline = SubtleBorderTeal,
    outlineVariant = SubtleBorderTeal,
    error = RoseCrimson,
    onError = DeepTealObsidian,
    errorContainer = RoseContainer,
    onErrorContainer = RoseCrimson
)

val CafeGhazalShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CafeGhazalTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CafeGhazalColorScheme,
        typography = CafeGhazalTypography,
        shapes = CafeGhazalShapes,
        content = content
    )
}
