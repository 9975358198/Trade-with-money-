package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SudarshanDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = ObsidianBlack,
    primaryContainer = GoldContainer,
    onPrimaryContainer = GoldBright,
    secondary = BullEmerald,
    onSecondary = ObsidianBlack,
    secondaryContainer = BullEmeraldContainer,
    onSecondaryContainer = BullEmerald,
    tertiary = AmberWarning,
    onTertiary = ObsidianBlack,
    tertiaryContainer = AmberWarningContainer,
    onTertiaryContainer = AmberWarning,
    background = ObsidianBlack,
    onBackground = IvoryText,
    surface = OnyxSurface,
    onSurface = IvoryText,
    surfaceVariant = GraphiteCard,
    onSurfaceVariant = SilverMuted,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = OnyxSurface,
    surfaceContainer = GraphiteCard,
    surfaceContainerHigh = SlateElevated,
    surfaceContainerHighest = HairlineBorder,
    outline = HairlineBorder,
    outlineVariant = GoldHairline,
    error = BearCrimson,
    onError = IvoryText,
    errorContainer = BearCrimsonContainer,
    onErrorContainer = BearCrimson
)

val SudarshanShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun TradeWithSudarshanTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SudarshanDarkColorScheme,
        typography = AppTypography,
        shapes = SudarshanShapes,
        content = content
    )
}
