package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RockyDarkColorScheme = darkColorScheme(
    primary = RockyCoral,
    onPrimary = RockyOnCoral,
    primaryContainer = RockyCoralContainer,
    onPrimaryContainer = RockyCoralBright,
    secondary = RockyAmber,
    onSecondary = RockyObsidian,
    secondaryContainer = RockyAmberContainer,
    onSecondaryContainer = RockyAmber,
    tertiary = RockyEmerald,
    onTertiary = RockyObsidian,
    tertiaryContainer = RockyEmeraldContainer,
    onTertiaryContainer = RockyEmerald,
    background = RockyObsidian,
    onBackground = RockyTextPrimary,
    surface = RockyNavy,
    onSurface = RockyTextPrimary,
    surfaceVariant = RockySlate,
    onSurfaceVariant = RockyTextSecondary,
    surfaceContainerLowest = RockyObsidian,
    surfaceContainerLow = RockyNavy,
    surfaceContainer = RockySlateDark,
    surfaceContainerHigh = RockySlate,
    surfaceContainerHighest = RockySlateElevated,
    outline = RockySlateOutline,
    outlineVariant = RockySlateOutlineSoft,
    error = RockyError,
    onError = RockyObsidian,
    errorContainer = RockyErrorContainer,
    onErrorContainer = RockyError,
)

private val RockyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = RockyDarkColorScheme,
        typography = AppTypography,
        shapes = RockyShapes,
        content = content,
    )
}
