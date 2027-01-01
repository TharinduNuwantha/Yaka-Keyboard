package com.example.themes.ui

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.themes.KeyboardThemeBackdrop
import com.example.themes.KeyboardThemeConfig
import com.example.themes.LiveBackgroundMode
import com.example.themes.RGBEffectManager
import com.example.themes.RgbEffectMode
import com.example.themes.ThemeCategory
import com.example.themes.isSystemAnimationEnabled
import com.example.themes.rememberEffectPhase
import com.example.ui.components.YakaBrandEmblem
import com.example.ui.theme.SinhalaSafeFamily
import com.example.ui.theme.YakaThemeTokens

enum class PreviewLayoutMode(val label: String) {
  ENGLISH("EN"),
  PHONETIC("සිං"),
  WIJESEKARA("විජේ"),
  SYMBOLS("?123"),
}

/**
 * Shared authentic keyboard preview rendered with the exact same backdrop, photo transforms,
 * Live Canvas, RGB border math, and key geometry as the real Android InputMethodService.
 */
@Composable
fun KeyboardLivePreview(
  theme: KeyboardThemeConfig,
  backgroundBitmap: Bitmap?,
  layoutMode: PreviewLayoutMode,
  modifier: Modifier = Modifier,
  animateEffects: Boolean = true,
  compact: Boolean = false,
) {
  val context = LocalContext.current
  val systemAnimEnabled = remember(context) { context.isSystemAnimationEnabled() }
  val canAnimateRgb =
    animateEffects && RGBEffectManager.shouldAnimateRgb(theme, isVisible = true, systemAnimEnabled = systemAnimEnabled)
  val canAnimateLive =
    animateEffects &&
      systemAnimEnabled &&
      !theme.reducedEffects &&
      theme.liveAnimationEnabled &&
      theme.liveMode != LiveBackgroundMode.NONE
  val phaseSpeed =
    when {
      canAnimateRgb && canAnimateLive -> maxOf(theme.rgbSpeed, theme.liveSpeed)
      canAnimateRgb -> theme.rgbSpeed
      else -> theme.liveSpeed
    }
  val phase = rememberEffectPhase(enabled = canAnimateRgb || canAnimateLive, speed = phaseSpeed)
  val palette = remember(theme) { theme.toYakaPalette() }
  val hasBackdrop = backgroundBitmap != null || theme.liveMode != LiveBackgroundMode.NONE
  val hasRgbBorder = theme.rgbMode != RgbEffectMode.NONE

  val cornerDp = (theme.keyCornerRadiusDp * if (compact) 0.55f else 0.85f).coerceIn(2f, 14f).dp
  val borderDp = (theme.keyBorderWidthDp * if (compact) 0.7f else 1f).coerceIn(0f, 2.5f).dp
  val lipDp = (theme.keyShadowIntensity.coerceIn(0f, 1f) * if (compact) 1.2f else 2.2f).dp
  val keyGap = (theme.keySpacingDp * if (compact) 0.5f else 0.8f).coerceIn(2f, 6f).dp
  val rowGap = (theme.rowGapDp * if (compact) 0.5f else 0.75f).coerceIn(3f, 7f).dp
  val keyHeight = if (compact) 18.dp else (30 + (theme.keyHeightOffsetDp / 2)).coerceIn(25, 36).dp

  val row1: List<String>
  val row2: List<String>
  val row3: List<String>
  val spaceLabel: String
  when (layoutMode) {
    PreviewLayoutMode.ENGLISH -> {
      row1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
      row2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
      row3 = listOf("z", "x", "c", "v", "b", "n", "m")
      spaceLabel = "English"
    }
    PreviewLayoutMode.PHONETIC -> {
      row1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
      row2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
      row3 = listOf("z", "x", "c", "v", "b", "n", "m")
      spaceLabel = "සිංහල Singlish"
    }
    PreviewLayoutMode.WIJESEKARA -> {
      row1 = listOf("ු", "අ", "ැ", "ර", "එ", "හ", "ම", "ස", "ද", "ච")
      row2 = listOf("්", "ි", "ා", "ෙ", "ට", "ය", "ව", "න", "ක", "ත")
      row3 = listOf("ං", "ජ", "ඩ", "ඉ", "බ", "ප", "ල", "ග")
      spaceLabel = "විජේසේකර"
    }
    PreviewLayoutMode.SYMBOLS -> {
      row1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
      row2 = listOf("@", "#", "Rs", "_", "&", "-", "+", "(", ")", "/")
      row3 = listOf("*", "\"", "'", ":", ";", "!", "?")
      spaceLabel = "Symbols"
    }
  }

  val containerRadius = if (compact) 12.dp else 18.dp

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(containerRadius))
        .border(1.dp, palette.keyDivider.copy(alpha = 0.8f), RoundedCornerShape(containerRadius)),
  ) {
    KeyboardThemeBackdrop(
      theme = theme,
      backgroundBitmap = backgroundBitmap,
      isVisible = true,
      livePhase = phase,
      modifier = Modifier.matchParentSize(),
    )

    Column(modifier = Modifier.fillMaxWidth()) {
      if (!compact) {
        // Subtle top lacquer hairline for Heritage themes
        if (ThemeCategory.HERITAGE in theme.categories) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(2.dp)
                .background(
                  androidx.compose.ui.graphics.Brush.horizontalGradient(
                    listOf(Color.Transparent, palette.accent.copy(alpha = 0.78f), palette.accentSecondary.copy(alpha = 0.78f), Color.Transparent)
                  )
                )
          )
        }
        // Preview suggestion / toolbar strip
        val stripColor =
          Color(if (layoutMode == PreviewLayoutMode.PHONETIC) theme.suggestionBgColor else theme.toolbarBgColor)
            .copy(alpha = if (hasBackdrop) 0.78f else 1f)
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .background(stripColor)
              .padding(horizontal = 10.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            YakaBrandEmblem(
              size = 16.dp,
              monochrome = true,
              tint = palette.accent.copy(alpha = 0.85f),
            )
            if (layoutMode == PreviewLayoutMode.PHONETIC) {
              listOf("ආයුබෝවන්", "කොහොමද", "ලංකා").forEachIndexed { idx, word ->
                Box(
                  modifier =
                    Modifier.clip(RoundedCornerShape(8.dp))
                      .background(if (idx == 0) Color(theme.suggestionSelectedBgColor) else Color.Transparent)
                      .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                  Text(
                    text = word,
                    color =
                      if (idx == 0) Color(theme.suggestionSelectedTextColor)
                      else Color(theme.suggestionTextColor),
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    fontFamily = SinhalaSafeFamily,
                    fontWeight = if (idx == 0) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                  )
                }
              }
            } else {
              listOf("Tools", "Voice", "Emoji", "Clipboard").forEach { item ->
                Text(
                  text = item,
                  color = Color(theme.toolbarIconColor),
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Medium,
                )
              }
            }
          }
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(10.dp))
                .background(if (layoutMode != PreviewLayoutMode.ENGLISH) palette.accent else palette.keyCapNormal)
                .padding(horizontal = 7.dp, vertical = 2.dp),
          ) {
            Text(
              text = layoutMode.label,
              color = if (layoutMode != PreviewLayoutMode.ENGLISH) palette.onAccent else palette.textPrimary,
              fontSize = 10.sp,
              lineHeight = 14.sp,
              fontFamily = SinhalaSafeFamily,
              fontWeight = FontWeight.Bold,
            )
          }
        }
        Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).background(palette.keyDivider))
      }

      Column(
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = if (compact) 5.dp else 7.dp, vertical = if (compact) 6.dp else 8.dp),
        verticalArrangement = Arrangement.spacedBy(rowGap),
      ) {
        // Row 1
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
          row1.forEachIndexed { idx, label ->
            val borderCol =
              if (hasRgbBorder) RGBEffectManager.computeBorderColor(theme, phase, idx.toFloat() / row1.size)
              else palette.keyCapBorder
            PreviewKeyCap(
              label = if (compact) "" else label,
              faceColor = palette.keyCapNormal,
              lipColor = palette.keyCapLip,
              borderColor = borderCol,
              textColor = palette.textPrimary,
              cornerRadius = cornerDp,
              borderWidth = borderDp,
              lipDepth = lipDp,
              height = keyHeight,
              modifier = Modifier.weight(1f),
            )
          }
        }

        // Row 2
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = if (layoutMode == PreviewLayoutMode.WIJESEKARA) 0.dp else if (compact) 6.dp else 10.dp),
          horizontalArrangement = Arrangement.spacedBy(keyGap),
        ) {
          row2.forEachIndexed { idx, label ->
            val borderCol =
              if (hasRgbBorder) RGBEffectManager.computeBorderColor(theme, phase, idx.toFloat() / row2.size)
              else palette.keyCapBorder
            PreviewKeyCap(
              label = if (compact) "" else label,
              faceColor = palette.keyCapNormal,
              lipColor = palette.keyCapLip,
              borderColor = borderCol,
              textColor = palette.textPrimary,
              cornerRadius = cornerDp,
              borderWidth = borderDp,
              lipDepth = lipDp,
              height = keyHeight,
              modifier = Modifier.weight(1f),
            )
          }
        }

        // Row 3
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
          val shiftBorder =
            if (hasRgbBorder) RGBEffectManager.computeBorderColor(theme, phase, 0f) else palette.keyCapBorder
          PreviewIconKeyCap(
            faceColor = palette.keyCapFunction,
            lipColor = palette.keyCapLipFunction,
            borderColor = shiftBorder,
            cornerRadius = cornerDp,
            borderWidth = borderDp,
            lipDepth = lipDp,
            height = keyHeight,
            modifier = Modifier.weight(1.3f),
          ) {
            if (!compact) {
              Icon(
                imageVector = Icons.Rounded.KeyboardArrowUp,
                contentDescription = null,
                tint = Color(theme.specialKeyTextColor),
                modifier = Modifier.size(14.dp),
              )
            }
          }
          row3.forEachIndexed { idx, label ->
            val borderCol =
              if (hasRgbBorder) RGBEffectManager.computeBorderColor(theme, phase, (idx + 1f) / (row3.size + 2f))
              else palette.keyCapBorder
            PreviewKeyCap(
              label = if (compact) "" else label,
              faceColor = palette.keyCapNormal,
              lipColor = palette.keyCapLip,
              borderColor = borderCol,
              textColor = palette.textPrimary,
              cornerRadius = cornerDp,
              borderWidth = borderDp,
              lipDepth = lipDp,
              height = keyHeight,
              modifier = Modifier.weight(1f),
            )
          }
          val backBorder =
            if (hasRgbBorder) RGBEffectManager.computeBorderColor(theme, phase, 1f) else palette.keyCapBorder
          PreviewIconKeyCap(
            faceColor = palette.keyCapFunction,
            lipColor = palette.keyCapLipFunction,
            borderColor = backBorder,
            cornerRadius = cornerDp,
            borderWidth = borderDp,
            lipDepth = lipDp,
            height = keyHeight,
            modifier = Modifier.weight(1.3f),
          ) {
            if (!compact) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = null,
                tint = Color(theme.specialKeyTextColor),
                modifier = Modifier.size(13.dp),
              )
            }
          }
        }

        // Row 4
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
          val symBorder =
            if (hasRgbBorder) RGBEffectManager.computeBorderColor(theme, phase, 0.08f) else palette.keyCapBorder
          PreviewKeyCap(
            label = if (compact) "" else if (layoutMode == PreviewLayoutMode.SYMBOLS) "ABC" else "?123",
            faceColor = palette.keyCapFunction,
            lipColor = palette.keyCapLipFunction,
            borderColor = symBorder,
            textColor = Color(theme.specialKeyTextColor),
            cornerRadius = cornerDp,
            borderWidth = borderDp,
            lipDepth = lipDp,
            height = keyHeight,
            fontSize = 9.sp,
            modifier = Modifier.weight(1.4f),
          )
          val spaceBorder =
            when {
              hasRgbBorder -> RGBEffectManager.computeBorderColor(theme, phase, 0.5f)
              theme.spacebarShowAccentBorder && layoutMode != PreviewLayoutMode.ENGLISH ->
                palette.accent.copy(alpha = 0.55f)
              else -> palette.keyCapBorder
            }
          PreviewKeyCap(
            label = if (compact) "" else spaceLabel,
            faceColor = palette.keySpacebarBg,
            lipColor = palette.keyCapLip,
            borderColor = spaceBorder,
            textColor = palette.textSecondary,
            cornerRadius = cornerDp,
            borderWidth = borderDp,
            lipDepth = lipDp,
            height = keyHeight,
            fontSize = 10.sp,
            modifier = Modifier.weight(4.2f),
          )
          PreviewKeyCap(
            label = if (compact) "" else ".",
            faceColor = palette.keyCapFunction,
            lipColor = palette.keyCapLipFunction,
            borderColor = palette.keyCapBorder,
            textColor = Color(theme.specialKeyTextColor),
            cornerRadius = cornerDp,
            borderWidth = borderDp,
            lipDepth = lipDp,
            height = keyHeight,
            fontSize = 11.sp,
            modifier = Modifier.weight(0.9f),
          )
          PreviewIconKeyCap(
            faceColor = palette.accent,
            lipColor = palette.keyCapLipAccent,
            borderColor = palette.accent,
            cornerRadius = cornerDp,
            borderWidth = borderDp,
            lipDepth = lipDp,
            height = keyHeight,
            modifier = Modifier.weight(1.45f),
          ) {
            if (!compact) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                contentDescription = null,
                tint = palette.onAccent,
                modifier = Modifier.size(14.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PreviewKeyCap(
  label: String,
  faceColor: Color,
  lipColor: Color,
  borderColor: Color,
  textColor: Color,
  cornerRadius: Dp,
  borderWidth: Dp,
  lipDepth: Dp,
  height: Dp,
  modifier: Modifier = Modifier,
  fontSize: androidx.compose.ui.unit.TextUnit = 11.sp,
) {
  Box(
    modifier =
      modifier
        .height(height)
        .drawBehind {
          val r = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
          val lip = lipDepth.toPx()
          val fh = (size.height - lip).coerceAtLeast(1f)
          if (lip > 0.25f) {
            drawRoundRect(lipColor, Offset(0f, lip), Size(size.width, fh), r)
          }
          drawRoundRect(faceColor, Offset.Zero, Size(size.width, fh), r)
          if (borderWidth > 0.dp) {
            drawRoundRect(borderColor, Offset.Zero, Size(size.width, fh), r, style = Stroke(borderWidth.toPx()))
          }
        },
    contentAlignment = Alignment.Center,
  ) {
    if (label.isNotEmpty()) {
      Text(
        text = label,
        color = textColor,
        fontSize = fontSize,
        lineHeight = (fontSize.value + 5f).sp,
        fontFamily = SinhalaSafeFamily,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        modifier = Modifier.padding(bottom = lipDepth),
      )
    }
  }
}

@Composable
private fun PreviewIconKeyCap(
  faceColor: Color,
  lipColor: Color,
  borderColor: Color,
  cornerRadius: Dp,
  borderWidth: Dp,
  lipDepth: Dp,
  height: Dp,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Box(
    modifier =
      modifier
        .height(height)
        .drawBehind {
          val r = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
          val lip = lipDepth.toPx()
          val fh = (size.height - lip).coerceAtLeast(1f)
          if (lip > 0.25f) {
            drawRoundRect(lipColor, Offset(0f, lip), Size(size.width, fh), r)
          }
          drawRoundRect(faceColor, Offset.Zero, Size(size.width, fh), r)
          if (borderWidth > 0.dp) {
            drawRoundRect(borderColor, Offset.Zero, Size(size.width, fh), r, style = Stroke(borderWidth.toPx()))
          }
        },
    contentAlignment = Alignment.Center,
  ) {
    Box(modifier = Modifier.padding(bottom = lipDepth)) { content() }
  }
}

/** Gallery thumbnail card rendering an authentic mini preview of each built-in or custom theme. */
@Composable
fun ThemeThumbnailCard(
  theme: KeyboardThemeConfig,
  isActive: Boolean,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = YakaThemeTokens.palette
  val isHeritage = ThemeCategory.HERITAGE in theme.categories
  val borderColor =
    when {
      isSelected -> palette.accent
      isActive -> palette.success
      isHeritage -> Color(theme.accentColor).copy(alpha = 0.42f)
      else -> palette.outlineSubtle
    }
  val hasEffect = theme.rgbMode != RgbEffectMode.NONE || theme.liveMode != LiveBackgroundMode.NONE

  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(palette.surfaceLow)
        .border(width = if (isSelected || isActive) 1.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(16.dp))
        .testTag("theme_card_${theme.id}")
        .clickable(onClick = onClick)
        .padding(8.dp),
    verticalArrangement = Arrangement.spacedBy(7.dp),
  ) {
    KeyboardLivePreview(
      theme = theme,
      backgroundBitmap = null,
      layoutMode = PreviewLayoutMode.ENGLISH,
      animateEffects = false,
      compact = true,
    )

    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = theme.name,
          color = palette.textPrimary,
          fontSize = 13.sp,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // 3-dot lacquer palette swatch so every theme reads distinctly at a glance
          Row(horizontalArrangement = Arrangement.spacedBy((-2).dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier =
                Modifier.size(8.dp)
                  .clip(CircleShape)
                  .background(Color(theme.backgroundColor))
                  .border(0.75.dp, palette.outline, CircleShape)
            )
            Box(
              modifier =
                Modifier.size(8.dp)
                  .clip(CircleShape)
                  .background(Color(theme.accentColor))
            )
            Box(
              modifier =
                Modifier.size(8.dp)
                  .clip(CircleShape)
                  .background(Color(theme.accentSecondaryColor))
            )
          }
          val tag =
            when {
              theme.isCustom -> "Custom"
              theme.rgbMode != RgbEffectMode.NONE && theme.liveMode != LiveBackgroundMode.NONE -> "RGB • Live"
              theme.rgbMode != RgbEffectMode.NONE -> "RGB"
              theme.liveMode != LiveBackgroundMode.NONE -> "Live"
              theme.photoFileName != null -> "Photo"
              isHeritage && theme.isDark -> "Heritage"
              isHeritage -> "Heritage • Light"
              theme.isDark -> "Dark"
              else -> "Light"
            }
          Text(
            text = tag,
            color = if (isHeritage) palette.accent else palette.textTertiary,
            fontSize = 10.sp,
            fontWeight = if (isHeritage) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      Spacer(modifier = Modifier.width(4.dp))
      when {
        isActive ->
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = "Active theme",
            tint = palette.success,
            modifier = Modifier.size(18.dp),
          )
        hasEffect ->
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = "Dynamic theme",
            tint = Color(theme.accentColor),
            modifier = Modifier.size(16.dp),
          )
      }
    }
  }
}
