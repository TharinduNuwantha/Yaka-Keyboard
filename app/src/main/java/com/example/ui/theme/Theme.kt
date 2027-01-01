package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AkuraDarkColorScheme =
  darkColorScheme(
    primary = AkuraAmber,
    onPrimary = AkuraObsidian,
    primaryContainer = AkuraAmberMuted,
    onPrimaryContainer = AkuraAmberOnContainer,
    secondary = AkuraAmberBright,
    onSecondary = AkuraObsidian,
    secondaryContainer = AkuraSurfaceElevated,
    onSecondaryContainer = AkuraTextPrimary,
    tertiary = AkuraSuccess,
    onTertiary = AkuraObsidian,
    tertiaryContainer = AkuraSuccessContainer,
    onTertiaryContainer = AkuraSuccess,
    background = AkuraObsidian,
    onBackground = AkuraTextPrimary,
    surface = AkuraCharcoal,
    onSurface = AkuraTextPrimary,
    surfaceVariant = AkuraSurface,
    onSurfaceVariant = AkuraTextSecondary,
    surfaceContainerLowest = AkuraObsidian,
    surfaceContainerLow = AkuraCharcoal,
    surfaceContainer = AkuraSurface,
    surfaceContainerHigh = AkuraSurfaceElevated,
    outline = AkuraOutline,
    outlineVariant = AkuraOutlineSubtle,
  )

val AkuraShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun AkuraTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = AkuraDarkColorScheme,
    typography = AkuraTypography,
    shapes = AkuraShapes,
    content = content,
  )
}
