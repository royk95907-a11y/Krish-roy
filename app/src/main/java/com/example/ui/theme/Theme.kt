package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RoyalDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianBg,
    primaryContainer = DarkGoldContainer,
    onPrimaryContainer = BrightGold,
    secondary = MintEmerald,
    onSecondary = ObsidianBg,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = MintEmerald,
    tertiary = RoyalViolet,
    onTertiary = IvoryText,
    tertiaryContainer = VioletContainer,
    onTertiaryContainer = IvoryText,
    background = ObsidianBg,
    onBackground = IvoryText,
    surface = VelvetSurface,
    onSurface = IvoryText,
    surfaceVariant = CardSurface,
    onSurfaceVariant = MutedSlate,
    outline = SubtleBorder,
    error = RubyCrimson,
    onError = IvoryText,
    errorContainer = CrimsonContainer,
    onErrorContainer = IvoryText
)

private val RoyalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RoyalAceTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RoyalDarkColorScheme,
        typography = RoyalTypography,
        shapes = RoyalShapes,
        content = content
    )
}
