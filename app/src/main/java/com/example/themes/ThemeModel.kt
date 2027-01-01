package com.example.themes

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.YakaPalette
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

enum class ThemeCategory(val label: String) {
  FEATURED("Featured"),
  HERITAGE("Heritage"),
  POPULAR("Popular"),
  MINIMALIST("Minimalist"),
  DARK("Dark"),
  LIGHT("Light"),
  GRADIENT("Gradient"),
  NEON("Neon"),
  GAMING("Gaming"),
  NATURE("Nature"),
  AESTHETIC("Aesthetic"),
  CUTE("Cute"),
  PROFESSIONAL("Professional"),
  COLORFUL("Colorful"),
  RGB("RGB"),
  LIVE("Live"),
}

enum class RgbEffectMode(val storageKey: String, val label: String) {
  NONE("none", "Off"),
  RAINBOW("rainbow", "RGB Rainbow"),
  NEON_PULSE("neon_pulse", "Neon Pulse"),
  COLOR_WAVE("color_wave", "Color Wave"),
  AURORA_GLOW("aurora_glow", "Aurora Glow"),
  STATIC_NEON("static_neon", "Static Neon");

  companion object {
    fun fromKey(key: String?): RgbEffectMode =
      entries.firstOrNull { it.storageKey == key } ?: NONE
  }
}

enum class LiveBackgroundMode(val storageKey: String, val label: String) {
  NONE("none", "Static"),
  MOVING_GALAXY("moving_galaxy", "Moving Galaxy"),
  OCEAN_WAVES("ocean_waves", "Ocean Waves"),
  AURORA_LIGHTS("aurora_lights", "Aurora Lights"),
  FALLING_STARS("falling_stars", "Falling Stars"),
  GENTLE_SAKURA("gentle_sakura", "Gentle Sakura"),
  NEON_MOTION("neon_motion", "Neon Motion");

  companion object {
    fun fromKey(key: String?): LiveBackgroundMode =
      entries.firstOrNull { it.storageKey == key } ?: NONE
  }
}

enum class OverlayTone(val storageKey: String, val label: String) {
  DARK("dark", "Dark overlay"),
  LIGHT("light", "Light overlay");

  companion object {
    fun fromKey(key: String?): OverlayTone =
      entries.firstOrNull { it.storageKey == key } ?: DARK
  }
}

/**
 * Pure Kotlin, JSON-serializable appearance configuration driving both the live preview renderer
 * and the real Android InputMethodService keyboard. All colors use 0xAARRGGBB Long values.
 */
@Immutable
data class KeyboardThemeConfig(
  val id: String,
  val name: String,
  val description: String,
  val categories: List<ThemeCategory> = listOf(ThemeCategory.POPULAR),
  val isCustom: Boolean = false,
  val isDefault: Boolean = false,
  val isDark: Boolean = true,
  val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
  // Keyboard surface background
  val backgroundColor: Long = 0xFF121115L,
  val backgroundGradientEnd: Long? = null,
  // Primary keys
  val keyBackgroundColor: Long = 0xFF2B2832L,
  val keyPressedColor: Long = 0xFF423D4DL,
  val keyTextColor: Long = 0xFFF6F4F0L,
  val keySecondaryTextColor: Long = 0xFF9A938BL,
  // Special / function keys (Shift, Backspace, ?123, comma, period)
  val specialKeyColor: Long = 0xFF1E1C24L,
  val specialKeyPressedColor: Long = 0xFF34303EL,
  val specialKeyTextColor: Long = 0xFFE6E1DAL,
  // Spacebar & primary accent (Enter, active pill, shift active)
  val spacebarColor: Long = 0xFF2F2B38L,
  val spacebarShowAccentBorder: Boolean = true,
  val accentColor: Long = 0xFFF59E0BL,
  val accentSecondaryColor: Long = 0xFFEA580CL,
  val onAccentColor: Long = 0xFF16110BL,
  // Physical keycap bottom lips
  val lipColor: Long = 0xFF09080BL,
  val lipFunctionColor: Long = 0xFF070609L,
  val lipAccentColor: Long = 0xFFB45309L,
  // Suggestion bar & toolbar
  val suggestionBgColor: Long = 0xFF18171DL,
  val suggestionTextColor: Long = 0xFFF6F4F0L,
  val suggestionSelectedBgColor: Long = 0xFF38240EL,
  val suggestionSelectedTextColor: Long = 0xFFFDE68AL,
  val dividerColor: Long = 0xFF2E2A37L,
  val toolbarBgColor: Long = 0xFF18171DL,
  val toolbarIconColor: Long = 0xFFACA69EL,
  val toolbarSelectedIconColor: Long = 0xFFF59E0BL,
  // Key geometry & opacity
  val keyBorderColor: Long = 0xFF3A3646L,
  val keyBorderWidthDp: Float = 0.75f,
  val keyCornerRadiusDp: Float = 9f,
  val keyShadowIntensity: Float = 0.65f, // 0f..1f controls lip depth & elevation contrast
  val keyOpacity: Float = 1f, // 0.35f..1f
  val keySpacingDp: Float = 5f, // 2f..10f
  val rowGapDp: Float = 7f, // 4f..11f
  val keyHeightOffsetDp: Int = 0, // -6..10
  // Optional user-selected photo background (stored strictly inside filesDir/theme_backgrounds)
  val photoFileName: String? = null,
  val photoBrightness: Float = 1f, // 0.35f..1.4f
  val photoOverlayOpacity: Float = 0.38f, // 0f..0.85f
  val photoOverlayTone: OverlayTone = OverlayTone.DARK,
  val photoBlurRadiusDp: Float = 0f, // 0f..18f (applied on API 31+)
  val photoCropOffsetX: Float = 0f, // -1f..1f
  val photoCropOffsetY: Float = 0f, // -1f..1f
  val photoScale: Float = 1f, // 1f..2.5f
  // Optional RGB lighting effects
  val rgbMode: RgbEffectMode = RgbEffectMode.NONE,
  val rgbSpeed: Float = 0.55f, // 0.1f..1.5f
  val rgbBrightness: Float = 0.9f, // 0.25f..1f
  val rgbAnimationEnabled: Boolean = true,
  // Optional Live animated Canvas background
  val liveMode: LiveBackgroundMode = LiveBackgroundMode.NONE,
  val liveSpeed: Float = 0.55f, // 0.1f..1.5f
  val liveAnimationEnabled: Boolean = true,
  val reducedEffects: Boolean = false,
) {
  companion object {
    const val CURRENT_SCHEMA_VERSION = 1
    const val DEFAULT_THEME_ID = "yaka_obsidian"
  }

  /** Converts ARGB Long values into a YakaPalette so existing keyboard & preview components share tokens. */
  fun toYakaPalette(): YakaPalette =
    YakaPalette(
      isDark = isDark,
      background = Color(backgroundColor),
      surfaceLow = Color(suggestionBgColor),
      surface = Color(keyBackgroundColor),
      surfaceElevated = Color(specialKeyColor),
      outline = Color(keyBorderColor),
      outlineSubtle = Color(dividerColor),
      accent = Color(accentColor),
      accentSecondary = Color(accentSecondaryColor),
      accentContainer = Color(suggestionSelectedBgColor),
      onAccent = Color(onAccentColor),
      onAccentContainer = Color(suggestionSelectedTextColor),
      textPrimary = Color(keyTextColor),
      textSecondary = Color(toolbarIconColor),
      textTertiary = Color(keySecondaryTextColor),
      success = if (isDark) Color(0xFF10B981) else Color(0xFF059669),
      successContainer = if (isDark) Color(0xFF0E2A22) else Color(0xFFD1FAE5),
      keySurfaceBg = Color(backgroundColor),
      keyStripBg = Color(toolbarBgColor),
      keyCapNormal = Color(keyBackgroundColor).copy(alpha = keyOpacity.coerceIn(0.35f, 1f)),
      keyCapPressed = Color(keyPressedColor),
      keyCapFunction = Color(specialKeyColor).copy(alpha = keyOpacity.coerceIn(0.35f, 1f)),
      keyCapFunctionPressed = Color(specialKeyPressedColor),
      keyCapBorder = Color(keyBorderColor),
      keyCapLip = Color(lipColor).copy(alpha = keyShadowIntensity.coerceIn(0f, 1f)),
      keyCapLipFunction = Color(lipFunctionColor).copy(alpha = keyShadowIntensity.coerceIn(0f, 1f)),
      keyCapLipAccent = Color(lipAccentColor).copy(alpha = keyShadowIntensity.coerceIn(0f, 1f)),
      keyDivider = Color(dividerColor),
      keySpacebarBg = Color(spacebarColor).copy(alpha = keyOpacity.coerceIn(0.35f, 1f)),
    )
}

/** Pure Kotlin color parsing, formatting, and WCAG contrast helpers. */
object ThemeColorUtils {

  fun parseHexColor(raw: String): Long? {
    val clean = raw.trim().removePrefix("#").uppercase()
    if (clean.length != 6 && clean.length != 8) return null
    if (clean.any { it !in '0'..'9' && it !in 'A'..'F' }) return null
    return runCatching {
      val parsed = clean.toLong(16)
      if (clean.length == 6) (0xFF000000L or parsed) else parsed
    }.getOrNull()
  }

  fun formatHexColor(argb: Long, includeAlpha: Boolean = false): String =
    if (includeAlpha) {
      String.format("#%08X", argb and 0xFFFFFFFFL)
    } else {
      String.format("#%06X", argb and 0x00FFFFFFL)
    }

  fun relativeLuminance(argb: Long): Double {
    val r = linearize(((argb shr 16) and 0xFFL) / 255.0)
    val g = linearize(((argb shr 8) and 0xFFL) / 255.0)
    val b = linearize((argb and 0xFFL) / 255.0)
    return 0.2126 * r + 0.7152 * g + 0.0722 * b
  }

  private fun linearize(channel: Double): Double =
    if (channel <= 0.03928) channel / 12.92 else ((channel + 0.055) / 1.055).pow(2.4)

  /** WCAG 2.1 contrast ratio between 1.0 and 21.0. */
  fun contrastRatio(foregroundArgb: Long, backgroundArgb: Long): Double {
    val l1 = relativeLuminance(foregroundArgb)
    val l2 = relativeLuminance(backgroundArgb)
    val lighter = max(l1, l2)
    val darker = min(l1, l2)
    return (lighter + 0.05) / (darker + 0.05)
  }

  fun hasReadableContrast(foregroundArgb: Long, backgroundArgb: Long): Boolean =
    contrastRatio(foregroundArgb, backgroundArgb) >= 3.0

  fun clampColorAlpha(argb: Long, minAlpha: Float = 0.2f): Long {
    val alpha = ((argb shr 24) and 0xFFL).toInt().coerceAtLeast((minAlpha * 255f).toInt())
    return (alpha.toLong() shl 24) or (argb and 0x00FFFFFFL)
  }

  fun darken(argb: Long, factor: Float = 0.72f): Long {
    val f = factor.coerceIn(0f, 1f)
    val a = (argb shr 24) and 0xFFL
    val r = (((argb shr 16) and 0xFFL) * f).toLong().coerceIn(0L, 255L)
    val g = (((argb shr 8) and 0xFFL) * f).toLong().coerceIn(0L, 255L)
    val b = ((argb and 0xFFL) * f).toLong().coerceIn(0L, 255L)
    return (a shl 24) or (r shl 16) or (g shl 8) or b
  }

  fun lighten(argb: Long, amount: Float = 0.2f): Long {
    val t = amount.coerceIn(0f, 1f)
    val a = (argb shr 24) and 0xFFL
    val r0 = (argb shr 16) and 0xFFL
    val g0 = (argb shr 8) and 0xFFL
    val b0 = argb and 0xFFL
    val r = (r0 + (255L - r0) * t).toLong().coerceIn(0L, 255L)
    val g = (g0 + (255L - g0) * t).toLong().coerceIn(0L, 255L)
    val b = (b0 + (255L - b0) * t).toLong().coerceIn(0L, 255L)
    return (a shl 24) or (r shl 16) or (g shl 8) or b
  }
}
