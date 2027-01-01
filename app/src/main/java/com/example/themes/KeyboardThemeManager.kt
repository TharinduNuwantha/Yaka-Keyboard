package com.example.themes

import android.content.Context
import android.graphics.Bitmap
import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import android.os.Build
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Runtime appearance bundle shared by both the real IME keyboard and Theme Studio previews. */
@Immutable
data class KeyboardAppearance(
  val theme: KeyboardThemeConfig,
  val backgroundBitmap: Bitmap? = null,
  val isVisible: Boolean = true,
)

/** Reads Android's system animator scale so animations automatically respect reduced-motion preferences. */
fun Context.isSystemAnimationEnabled(): Boolean =
  runCatching {
    Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
  }.getOrDefault(true)

/**
 * Lightweight RGB color calculator producing smooth HSV/gradient border accents without heavy GPU shaders.
 */
object RGBEffectManager {

  fun shouldAnimateRgb(theme: KeyboardThemeConfig, isVisible: Boolean, systemAnimEnabled: Boolean): Boolean =
    isVisible &&
      systemAnimEnabled &&
      !theme.reducedEffects &&
      theme.rgbAnimationEnabled &&
      theme.rgbMode != RgbEffectMode.NONE &&
      theme.rgbMode != RgbEffectMode.STATIC_NEON

  /** Returns an animated border Color for the current phase (0f..1f) and optional key column fraction. */
  fun computeBorderColor(
    theme: KeyboardThemeConfig,
    phase: Float,
    positionFraction: Float = 0.5f,
  ): Color {
    val brightness = theme.rgbBrightness.coerceIn(0.25f, 1f)
    return when (theme.rgbMode) {
      RgbEffectMode.NONE -> Color(theme.keyBorderColor)
      RgbEffectMode.STATIC_NEON ->
        Color(theme.accentColor).copy(alpha = (0.85f * brightness).coerceIn(0.25f, 1f))
      RgbEffectMode.RAINBOW -> {
        val hue = ((phase * 360f) + (positionFraction * 180f)) % 360f
        Color.hsv(hue, 0.85f, brightness)
      }
      RgbEffectMode.NEON_PULSE -> {
        val pulse = 0.4f + 0.6f * ((sin(phase * 2f * PI).toFloat() + 1f) / 2f)
        Color(theme.accentColor).copy(alpha = (pulse * brightness).coerceIn(0.25f, 1f))
      }
      RgbEffectMode.COLOR_WAVE -> {
        val t = (sin((phase * 2f * PI) + (positionFraction * PI)).toFloat() + 1f) / 2f
        lerpColor(Color(theme.accentColor), Color(theme.accentSecondaryColor), t)
          .copy(alpha = (0.85f * brightness).coerceIn(0.3f, 1f))
      }
      RgbEffectMode.AURORA_GLOW -> {
        val t = (sin((phase * 2f * PI) + (positionFraction * 1.4f * PI)).toFloat() + 1f) / 2f
        val c1 = Color(0xFF2DD4BFL)
        val c2 = Color(0xFF818CF8L)
        val c3 = Color(0xFFA78BFAL)
        val blended =
          if (t < 0.5f) lerpColor(c1, c2, t * 2f) else lerpColor(c2, c3, (t - 0.5f) * 2f)
        blended.copy(alpha = (0.8f * brightness).coerceIn(0.25f, 1f))
      }
    }
  }

  private fun lerpColor(start: Color, end: Color, fraction: Float): Color {
    val t = fraction.coerceIn(0f, 1f)
    return Color(
      red = start.red + (end.red - start.red) * t,
      green = start.green + (end.green - start.green) * t,
      blue = start.blue + (end.blue - start.blue) * t,
      alpha = start.alpha + (end.alpha - start.alpha) * t,
    )
  }
}

/** Shared phase helper driving both RGB border glow and Live Canvas backgrounds efficiently. */
@Composable
fun rememberEffectPhase(enabled: Boolean, speed: Float): Float {
  if (!enabled) return 0f
  val durationMs = (5600f / speed.coerceIn(0.15f, 1.5f)).toInt().coerceIn(2200, 18000)
  val transition = rememberInfiniteTransition(label = "yaka_theme_phase")
  val phase by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec =
      infiniteRepeatable(
        animation = tween(durationMillis = durationMs, easing = LinearEasing),
        repeatMode = RepeatMode.Restart,
      ),
    label = "yaka_phase_value",
  )
  return phase
}

/**
 * Unified keyboard backdrop layer rendering:
 * 1. Solid or gradient background color
 * 2. Optional user-selected cropped/positioned/brightened/blurred photo
 * 3. Optional lightweight Live Canvas animation (stops immediately when hidden or reduced effects on)
 * 4. Optional dark/light readability overlay scrim
 */
@Composable
fun KeyboardThemeBackdrop(
  theme: KeyboardThemeConfig,
  backgroundBitmap: Bitmap?,
  isVisible: Boolean,
  livePhase: Float,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val sysAnim = remember(context) { context.isSystemAnimationEnabled() }
  val animateLive =
    isVisible &&
      sysAnim &&
      !theme.reducedEffects &&
      theme.liveAnimationEnabled &&
      theme.liveMode != LiveBackgroundMode.NONE

  Box(modifier = modifier.fillMaxSize()) {
    // 1. Base solid or gradient fill
    val bgBrush =
      theme.backgroundGradientEnd?.let { endHex ->
        Brush.linearGradient(listOf(Color(theme.backgroundColor), Color(endHex)))
      }
    if (bgBrush != null) {
      Box(modifier = Modifier.fillMaxSize().background(bgBrush))
    } else {
      Box(modifier = Modifier.fillMaxSize().background(Color(theme.backgroundColor)))
    }

    // 2. Optional custom photo background (crop, scale, offset, brightness, optional API 31+ blur)
    if (backgroundBitmap != null && !backgroundBitmap.isRecycled) {
      val b = theme.photoBrightness.coerceIn(0.35f, 1.4f)
      val colorMatrix =
        remember(b) {
          ColorMatrix(
            floatArrayOf(
              b, 0f, 0f, 0f, 0f,
              0f, b, 0f, 0f, 0f,
              0f, 0f, b, 0f, 0f,
              0f, 0f, 0f, 1f, 0f,
            )
          )
        }
      val blurMod =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && theme.photoBlurRadiusDp > 0.5f) {
          Modifier.blur(theme.photoBlurRadiusDp.coerceIn(0f, 18f).dp)
        } else {
          Modifier
        }
      Image(
        bitmap = backgroundBitmap.asImageBitmap(),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        colorFilter = ColorFilter.colorMatrix(colorMatrix),
        modifier =
          Modifier.fillMaxSize()
            .then(blurMod)
            .graphicsLayer {
              val s = theme.photoScale.coerceIn(1f, 2.5f)
              scaleX = s
              scaleY = s
              translationX = theme.photoCropOffsetX.coerceIn(-1f, 1f) * size.width * 0.25f * s
              translationY = theme.photoCropOffsetY.coerceIn(-1f, 1f) * size.height * 0.25f * s
            },
      )
      // Readability overlay scrim
      val overlayColor =
        if (theme.photoOverlayTone == OverlayTone.DARK) Color.Black else Color.White
      Box(
        modifier =
          Modifier.fillMaxSize().background(overlayColor.copy(alpha = theme.photoOverlayOpacity.coerceIn(0f, 0.85f)))
      )
    }

    // 3. Optional lightweight Live Canvas animated background
    if (theme.liveMode != LiveBackgroundMode.NONE) {
      val effectivePhase = if (animateLive) livePhase else 0.18f
      LiveThemeCanvas(mode = theme.liveMode, phase = effectivePhase, modifier = Modifier.fillMaxSize())
    }
  }
}

/** Pure Compose Canvas animations — lightweight, battery-friendly, zero videos or network streams. */
@Composable
private fun LiveThemeCanvas(
  mode: LiveBackgroundMode,
  phase: Float,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return@Canvas

    when (mode) {
      LiveBackgroundMode.NONE -> Unit
      LiveBackgroundMode.MOVING_GALAXY -> {
        val cx = w * (0.5f + 0.18f * cos(phase * 2f * PI).toFloat())
        val cy = h * (0.5f + 0.15f * sin(phase * 2f * PI).toFloat())
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(Color(0x55C084FC), Color(0x226366F1), Color.Transparent),
              center = Offset(cx, cy),
              radius = w * 0.55f,
            ),
          center = Offset(cx, cy),
          radius = w * 0.55f,
        )
        for (i in 0 until 18) {
          val seed = i * 37.1f
          val x = ((seed * 19f + phase * w * (0.12f + (i % 3) * 0.04f)) % w)
          val y = ((seed * 11f) % h)
          val r = if (i % 4 == 0) 3.2f else 1.8f
          val twinkle = 0.35f + 0.65f * ((sin(phase * 2f * PI + i).toFloat() + 1f) / 2f)
          drawCircle(color = Color.White.copy(alpha = twinkle * 0.65f), radius = r, center = Offset(x, y))
        }
      }
      LiveBackgroundMode.OCEAN_WAVES -> {
        for (layer in 0 until 3) {
          val amp = 10f + layer * 5f
          val baseY = h * (0.48f + layer * 0.16f)
          val wavePath =
            Path().apply {
              moveTo(0f, h)
              val steps = 20
              for (i in 0..steps) {
                val fx = i.toFloat() / steps
                val y = baseY + sin((fx * 2f * PI) + (phase * 2f * PI) + layer * 1.3f).toFloat() * amp
                lineTo(fx * w, y)
              }
              lineTo(w, h)
              close()
            }
          val alpha = 0.12f + layer * 0.06f
          drawPath(wavePath, color = Color(0xFF38BDF8).copy(alpha = alpha))
        }
      }
      LiveBackgroundMode.AURORA_LIGHTS -> {
        for (band in 0 until 3) {
          val shift = sin((phase * 2f * PI) + band * 2.1f).toFloat() * w * 0.16f
          val colors =
            when (band) {
              0 -> listOf(Color.Transparent, Color(0x442DD4BF), Color.Transparent)
              1 -> listOf(Color.Transparent, Color(0x38818CF8), Color.Transparent)
              else -> listOf(Color.Transparent, Color(0x3334D399), Color.Transparent)
            }
          drawRect(
            brush =
              Brush.linearGradient(
                colors = colors,
                start = Offset(shift + band * w * 0.2f, 0f),
                end = Offset(shift + band * w * 0.2f + w * 0.55f, h),
              ),
            size = Size(w, h),
          )
        }
      }
      LiveBackgroundMode.FALLING_STARS -> {
        for (i in 0 until 14) {
          val progress = (phase + i * 0.17f) % 1f
          val sx = ((i * 91f) % w)
          val sy = progress * (h + 40f) - 20f
          val len = 12f + (i % 3) * 8f
          val alpha = (1f - progress).coerceIn(0.15f, 0.75f)
          if (i % 4 == 0) {
            drawLine(
              color = Color(0xFFE0E7FF).copy(alpha = alpha),
              start = Offset(sx - len * 0.5f, sy - len),
              end = Offset(sx, sy),
              strokeWidth = 2f,
            )
          }
          drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = if (i % 3 == 0) 2.6f else 1.5f,
            center = Offset(sx, sy),
          )
        }
      }
      LiveBackgroundMode.GENTLE_SAKURA -> {
        for (i in 0 until 14) {
          val p = (phase + i * 0.13f) % 1f
          val sway = sin((p * 2f * PI) + i).toFloat() * 18f
          val x = (((i * 73f) % w) + sway + w) % w
          val y = p * (h + 24f) - 12f
          drawOval(
            color = Color(0xFFF472B6).copy(alpha = 0.36f),
            topLeft = Offset(x, y),
            size = Size(9f + (i % 3) * 3f, 6f + (i % 2) * 2f),
          )
        }
      }
      LiveBackgroundMode.NEON_MOTION -> {
        for (i in 0 until 4) {
          val offset = (((phase + i * 0.25f) % 1f) * (w + h)) - h * 0.5f
          val col = if (i % 2 == 0) Color(0x40D946EF) else Color(0x3838BDF8)
          drawLine(
            color = col,
            start = Offset(offset, 0f),
            end = Offset(offset - h * 0.65f, h),
            strokeWidth = 26f,
          )
        }
      }
    }
  }
}
