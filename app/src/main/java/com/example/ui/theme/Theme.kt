package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = ObsidianBlack,
    onPrimary = IvoryWhite,
    primaryContainer = ChampagneGoldTint,
    onPrimaryContainer = DeepBronze,
    secondary = ImperialGold,
    onSecondary = IvoryWhite,
    secondaryContainer = WarmCreamLow,
    onSecondaryContainer = DeepBronze,
    tertiary = PalaceEmerald,
    onTertiary = IvoryWhite,
    tertiaryContainer = EmeraldTint,
    onTertiaryContainer = DeepEmerald,
    background = IvoryWhite,
    onBackground = ObsidianBlack,
    surface = AlabasterSurface,
    onSurface = CharcoalInk,
    surfaceVariant = WarmSandContainer,
    onSurfaceVariant = EspressoMuted,
    surfaceContainerLowest = IvoryWhite,
    surfaceContainerLow = WarmCreamLow,
    surfaceContainer = WarmSandContainer,
    surfaceContainerHigh = WarmLinenHigh,
    outline = ChampagneBorder,
    outlineVariant = SubtleHairline,
    error = CrimsonAlert,
    onError = IvoryWhite,
    errorContainer = CrimsonTint,
    onErrorContainer = CrimsonAlert,
)

private val DarkColorScheme = darkColorScheme(
    primary = BrightGold,
    onPrimary = ObsidianBlack,
    primaryContainer = DarkGoldContainer,
    onPrimaryContainer = ChampagneGoldTint,
    secondary = ImperialGold,
    onSecondary = IvoryWhite,
    secondaryContainer = DarkContainer,
    onSecondaryContainer = ChampagneGoldTint,
    tertiary = PalaceEmerald,
    onTertiary = IvoryWhite,
    tertiaryContainer = DeepEmerald,
    onTertiaryContainer = EmeraldTint,
    background = DarkObsidian,
    onBackground = IvoryText,
    surface = DarkSurface,
    onSurface = IvoryText,
    surfaceVariant = DarkContainer,
    onSurfaceVariant = MutedSandText,
    surfaceContainerLowest = DarkObsidian,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkContainer,
    surfaceContainerHigh = DarkContainerHigh,
    outline = DarkContainerHigh,
    outlineVariant = DarkContainer,
    error = CrimsonTint,
    onError = CrimsonAlert,
)

val ThreeEsShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ThreeEsEventsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ThreeEsTypography,
        shapes = ThreeEsShapes,
        content = content
    )
}
