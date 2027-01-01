package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Semantic color palette for Yaka Keyboard (යකා Keyboard), inspired by traditional Sri Lankan
 * carved-wood mask craftsmanship and hand-painted Laksha lacquer colors:
 * deep lacquered wood, muted vermilion red, warm turmeric ochre, natural ivory, and leaf green.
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
  // Sri Lankan lacquer craft accent tokens (used with discipline, never all at once)
  val vermilion: Color = Color(0xFFB83B2A),
  val vermilionContainer: Color = Color(0xFF3A1A16),
  val turmeric: Color = Color(0xFFE59B2C),
  val leafGreen: Color = Color(0xFF3C8D5B),
  val deepIndigo: Color = Color(0xFF2B4666),
  val ivory: Color = Color(0xFFF4EDE0),
  // Keyboard surface & keycap tokens
  val keySurfaceBg: Color,
  val keyStripBg: Color,
  val keyCapNormal: Color,
  val keyCapPressed: Color,
  val keyCapFunction: Color,
  val keyCapFunctionPressed: Color,
  val keyCapBorder: Color,
  val keyCapLip: Color,
  val keyCapLipFunction: Color,
  val keyCapLipAccent: Color,
  val keyDivider: Color,
  val keySpacebarBg: Color,
)

val YakaDarkPalette =
  YakaPalette(
    isDark = true,
    background = Color(0xFF14100E), // Deep lacquered ebony-wood charcoal
    surfaceLow = Color(0xFF1B1512), // Oiled dark teak
    surface = Color(0xFF231B17), // Carved mahogany-charcoal
    surfaceElevated = Color(0xFF2F241E), // Warm raised wood surface
    outline = Color(0xFF4D3B30), // Hand-carved edge highlight
    outlineSubtle = Color(0xFF352922), // Hairline carved groove
    accent = Color(0xFFE59B2C), // Warm turmeric ochre / Laksha gold
    accentSecondary = Color(0xFFB83B2A), // Muted lacquer vermilion
    accentContainer = Color(0xFF3A2317), // Lacquer-stained timber tint
    onAccent = Color(0xFF19110B), // Deep wood black
    onAccentContainer = Color(0xFFF6E2B3), // Warm ivory-turmeric
    textPrimary = Color(0xFFF4EDE0), // Natural Hela ivory
    textSecondary = Color(0xFFBAAB99), // Warm sandalwood ash
    textTertiary = Color(0xFF877666), // Aged teak
    success = Color(0xFF47A36B), // Traditional leaf green
    successContainer = Color(0xFF162E20),
    vermilion = Color(0xFFB83B2A),
    vermilionContainer = Color(0xFF3A1A16),
    turmeric = Color(0xFFE59B2C),
    leafGreen = Color(0xFF3C8D5B),
    deepIndigo = Color(0xFF2B4666),
    ivory = Color(0xFFF4EDE0),
    keySurfaceBg = Color(0xFF16110F),
    keyStripBg = Color(0xFF1C1613),
    keyCapNormal = Color(0xFF2C221D),
    keyCapPressed = Color(0xFF46352C),
    keyCapFunction = Color(0xFF201814),
    keyCapFunctionPressed = Color(0xFF392B24),
    keyCapBorder = Color(0xFF44342B),
    keyCapLip = Color(0xFF0B0807),
    keyCapLipFunction = Color(0xFF080605),
    keyCapLipAccent = Color(0xFF9E6414),
    keyDivider = Color(0xFF332720),
    keySpacebarBg = Color(0xFF302520),
  )

val YakaLightPalette =
  YakaPalette(
    isDark = false,
    background = Color(0xFFF5EFE3), // Warm natural Hela ivory / ola parchment
    surfaceLow = Color(0xFFECE3D2), // Soft sandstone ivory
    surface = Color(0xFFFCF8F0), // Crisp warm parchment card
    surfaceElevated = Color(0xFFE6DBC6), // Aged ivory elevation
    outline = Color(0xFFC8B69D), // Soft carved border
    outlineSubtle = Color(0xFFDDD2BE), // Delicate groove
    accent = Color(0xFFA83224), // Restrained lacquer vermilion for daylight clarity
    accentSecondary = Color(0xFFB87818), // Warm turmeric ochre
    accentContainer = Color(0xFFF5E1DA), // Soft vermilion wash
    onAccent = Color(0xFFFCF8F0), // Natural ivory
    onAccentContainer = Color(0xFF6B1E14), // Deep lacquer crimson
    textPrimary = Color(0xFF211813), // Deep carved ironwood
    textSecondary = Color(0xFF5F4D40), // Warm cinnamon umber
    textTertiary = Color(0xFF867262), // Soft wood taupe
    success = Color(0xFF2B6E45), // Traditional leaf green
    successContainer = Color(0xFFDCEDE2),
    vermilion = Color(0xFFA83224),
    vermilionContainer = Color(0xFFF5E1DA),
    turmeric = Color(0xFFB87818),
    leafGreen = Color(0xFF2B6E45),
    deepIndigo = Color(0xFF263E5B),
    ivory = Color(0xFFFCF8F0),
    keySurfaceBg = Color(0xFFE7DECD),
    keyStripBg = Color(0xFFEEE6D8),
    keyCapNormal = Color(0xFFFCF8F0),
    keyCapPressed = Color(0xFFF4DFCE),
    keyCapFunction = Color(0xFFD9CEBA),
    keyCapFunctionPressed = Color(0xFFC8B9A0),
    keyCapBorder = Color(0xFFCFC1AA),
    keyCapLip = Color(0xFFB8A990),
    keyCapLipFunction = Color(0xFFA6967D),
    keyCapLipAccent = Color(0xFF7B2117),
    keyDivider = Color(0xFFD5C8B3),
    keySpacebarBg = Color(0xFFFCF8F0),
  )
