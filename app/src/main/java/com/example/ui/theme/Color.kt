package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Semantic color palette for Yaka Keyboard (යකා Keyboard) supporting both bold dark mode
 * (obsidian charcoal + flame amber/vermilion) and crisp daylight mode (warm alabaster + amber).
 */
@Immutable
data class YakaPalette(
  val isDark: Boolean,
  val background: Color,
  val surfaceLow: Color,
  val surface: Color,
  val surfaceElevated: Color,
  val outline: Color,
  val outlineSubtle: Color,
  val accent: Color,
  val accentSecondary: Color,
  val accentContainer: Color,
  val onAccent: Color,
  val onAccentContainer: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val textTertiary: Color,
  val success: Color,
  val successContainer: Color,
  val keySurfaceBg: Color,
  val keyStripBg: Color,
  val keyCapNormal: Color,
  val keyCapPressed: Color,
  val keyCapFunction: Color,
  val keyCapFunctionPressed: Color,
  val keyCapBorder: Color,
  val keySpacebarBg: Color,
)

val YakaDarkPalette =
  YakaPalette(
    isDark = true,
    background = Color(0xFF121114),
    surfaceLow = Color(0xFF17161B),
    surface = Color(0xFF1D1B22),
    surfaceElevated = Color(0xFF27242D),
    outline = Color(0xFF393541),
    outlineSubtle = Color(0xFF2B2832),
    accent = Color(0xFFF59E0B),
    accentSecondary = Color(0xFFEA580C),
    accentContainer = Color(0xFF3A240E),
    onAccent = Color(0xFF14110D),
    onAccentContainer = Color(0xFFFDE68A),
    textPrimary = Color(0xFFF5F3F0),
    textSecondary = Color(0xFFA9A39B),
    textTertiary = Color(0xFF79736D),
    success = Color(0xFF10B981),
    successContainer = Color(0xFF0E2A22),
    keySurfaceBg = Color(0xFF141317),
    keyStripBg = Color(0xFF1A191F),
    keyCapNormal = Color(0xFF292630),
    keyCapPressed = Color(0xFF3F3A48),
    keyCapFunction = Color(0xFF1F1D25),
    keyCapFunctionPressed = Color(0xFF332F3B),
    keyCapBorder = Color(0xFF383442),
    keySpacebarBg = Color(0xFF2E2A36),
  )

val YakaLightPalette =
  YakaPalette(
    isDark = false,
    background = Color(0xFFF5F2EC),
    surfaceLow = Color(0xFFEDE8DF),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFEBE6DD),
    outline = Color(0xFFCFC7BA),
    outlineSubtle = Color(0xFFDFD8CC),
    accent = Color(0xFFD97706),
    accentSecondary = Color(0xFFDC2626),
    accentContainer = Color(0xFFFEF0D4),
    onAccent = Color(0xFFFFFFFF),
    onAccentContainer = Color(0xFF78350F),
    textPrimary = Color(0xFF1B1917),
    textSecondary = Color(0xFF5C554C),
    textTertiary = Color(0xFF8A8175),
    success = Color(0xFF059669),
    successContainer = Color(0xFFD1FAE5),
    keySurfaceBg = Color(0xFFE7E2D9),
    keyStripBg = Color(0xFFEFECE5),
    keyCapNormal = Color(0xFFFFFFFF),
    keyCapPressed = Color(0xFFFCEBC9),
    keyCapFunction = Color(0xFFD7D0C4),
    keyCapFunctionPressed = Color(0xFFC7BFAF),
    keyCapBorder = Color(0xFFCEC6B9),
    keySpacebarBg = Color(0xFFFFFFFF),
  )
