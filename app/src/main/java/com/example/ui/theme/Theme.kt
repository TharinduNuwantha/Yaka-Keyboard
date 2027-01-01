package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.settings.ThemeMode

val LocalYakaPalette = staticCompositionLocalOf { YakaDarkPalette }

object YakaThemeTokens {
  val palette: YakaPalette
    @Composable @ReadOnlyComposable get() = LocalYakaPalette.current
}

private fun YakaPalette.toMaterialColorScheme() =
  if (isDark) {
    darkColorScheme(
      primary = accent,
      onPrimary = onAccent,
      primaryContainer = accentContainer,
      onPrimaryContainer = onAccentContainer,
      secondary = accentSecondary,
      onSecondary = ivory,
      secondaryContainer = surfaceElevated,
      onSecondaryContainer = textPrimary,
      tertiary = leafGreen,
      onTertiary = onAccent,
      tertiaryContainer = successContainer,
      onTertiaryContainer = success,
      error = vermilion,
      onError = ivory,
      errorContainer = vermilionContainer,
      onErrorContainer = ivory,
      background = background,
      onBackground = textPrimary,
      surface = surfaceLow,
      onSurface = textPrimary,
      surfaceVariant = surface,
      onSurfaceVariant = textSecondary,
      surfaceContainerLowest = background,
      surfaceContainerLow = surfaceLow,
      surfaceContainer = surface,
      surfaceContainerHigh = surfaceElevated,
      outline = outline,
      outlineVariant = outlineSubtle,
    )
  } else {
    lightColorScheme(
      primary = accent,
      onPrimary = onAccent,
      primaryContainer = accentContainer,
      onPrimaryContainer = onAccentContainer,
      secondary = accentSecondary,
      onSecondary = onAccent,
      secondaryContainer = surfaceElevated,
      onSecondaryContainer = textPrimary,
      tertiary = leafGreen,
      onTertiary = ivory,
      tertiaryContainer = successContainer,
      onTertiaryContainer = success,
      error = vermilion,
      onError = ivory,
      errorContainer = vermilionContainer,
      onErrorContainer = textPrimary,
      background = background,
      onBackground = textPrimary,
      surface = surfaceLow,
      onSurface = textPrimary,
      surfaceVariant = surface,
      onSurfaceVariant = textSecondary,
      surfaceContainerLowest = surface,
      surfaceContainerLow = surfaceLow,
      surfaceContainer = surface,
      surfaceContainerHigh = surfaceElevated,
      outline = outline,
      outlineVariant = outlineSubtle,
    )
  }

val YakaShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun YakaTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  content: @Composable () -> Unit,
) {
  val useDark =
    when (themeMode) {
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }
  val palette = if (useDark) YakaDarkPalette else YakaLightPalette

  CompositionLocalProvider(LocalYakaPalette provides palette) {
    MaterialTheme(
      colorScheme = palette.toMaterialColorScheme(),
      typography = YakaTypography,
      shapes = YakaShapes,
      content = content,
    )
  }
}
