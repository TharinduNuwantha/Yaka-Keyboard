package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.FrauncesDisplayFamily
import com.example.ui.theme.NotoSinhalaFamily
import com.example.ui.theme.SinhalaSafeFamily
import com.example.ui.theme.YakaThemeTokens

/**
 * Original geometric emblem inspired by traditional Sri Lankan carved mask silhouettes and Laksha
 * lacquerwork. Available in full-color lacquer or single-color tintable monochrome mode.
 */
@Composable
fun YakaBrandEmblem(
  modifier: Modifier = Modifier,
  size: Dp = 56.dp,
  monochrome: Boolean = false,
  tint: Color? = null,
  contentDescription: String? = stringResource(R.string.cd_app_logo),
) {
  val resId = if (monochrome) R.drawable.ic_yaka_emblem_monochrome else R.drawable.ic_yaka_emblem
  val colorFilter =
    if (monochrome && tint != null) ColorFilter.tint(tint) else null
  Image(
    painter = painterResource(resId),
    contentDescription = contentDescription,
    contentScale = ContentScale.Fit,
    colorFilter = colorFilter,
    modifier = modifier.size(size),
  )
}

/**
 * Reusable Yaka Keyboard brand lockup combining the carved emblem, Fraunces wordmark, and crisp
 * Sinhala subtitle rendered via real bundled Noto Sans Sinhala OpenType typography.
 */
@Composable
fun YakaLogo(
  modifier: Modifier = Modifier,
  emblemSize: Dp = 56.dp,
  wordmarkColor: Color = YakaThemeTokens.palette.textPrimary,
  subtitleColor: Color = YakaThemeTokens.palette.onAccentContainer,
  showDescription: Boolean = true,
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    YakaBrandEmblem(size = emblemSize)
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = stringResource(R.string.app_name),
        fontFamily = FrauncesDisplayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp,
        color = wordmarkColor,
      )
      Text(
        text = stringResource(R.string.app_name_sinhala),
        fontFamily = NotoSinhalaFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = subtitleColor,
      )
      if (showDescription) {
        Text(
          text = stringResource(R.string.app_short_desc),
          style = MaterialTheme.typography.bodySmall,
          color = subtitleColor.copy(alpha = 0.84f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

/**
 * Subtle hand-carved ornamental hairline with central lotus-diamond keystone and flanking beads.
 * Use sparingly to separate major hero areas and featured section breaks.
 */
@Composable
fun YakaOrnamentalDivider(
  modifier: Modifier = Modifier,
  lineColor: Color = YakaThemeTokens.palette.outlineSubtle,
  accentColor: Color = YakaThemeTokens.palette.accent,
) {
  Canvas(modifier = modifier.fillMaxWidth().height(12.dp)) {
    val cy = size.height / 2f
    val cx = size.width / 2f
    val gap = 18.dp.toPx()
    val strokeW = 1.dp.toPx()

    // Left & right carved hairline rules
    drawLine(
      color = lineColor,
      start = Offset(0f, cy),
      end = Offset((cx - gap).coerceAtLeast(0f), cy),
      strokeWidth = strokeW,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = lineColor,
      start = Offset((cx + gap).coerceAtMost(size.width), cy),
      end = Offset(size.width, cy),
      strokeWidth = strokeW,
      cap = StrokeCap.Round,
    )

    // Flanking carved beads
    val beadOffset = 11.dp.toPx()
    drawCircle(color = accentColor.copy(alpha = 0.7f), radius = 1.6.dp.toPx(), center = Offset(cx - beadOffset, cy))
    drawCircle(color = accentColor.copy(alpha = 0.7f), radius = 1.6.dp.toPx(), center = Offset(cx + beadOffset, cy))

    // Central diamond keystone
    val r = 4.2.dp.toPx()
    val diamond =
      Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx + r, cy)
        lineTo(cx, cy + r)
        lineTo(cx - r, cy)
        close()
      }
    drawPath(diamond, color = accentColor)
  }
}

/**
 * Pure vector ornamental background art inspired by oiled carved wood grain and subtle
 * low-country palapethi petal arches along the upper edge. Zero bitmaps, zero visual clutter.
 */
@Composable
fun YakaCarvedHeroBackdrop(
  modifier: Modifier = Modifier,
  baseTopColor: Color = Color(0xFF281913),
  baseBottomColor: Color = Color(0xFF16100D),
  accentColor: Color = Color(0xFFE59B2C),
  vermilionColor: Color = Color(0xFFB83B2A),
) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height

    // Deep lacquered wood vertical base
    drawRect(
      brush =
        Brush.verticalGradient(
          colors = listOf(baseTopColor, baseBottomColor),
          startY = 0f,
          endY = h,
        )
    )

    // Subtle lacquer vermilion corner halo behind the emblem axis (restrained, never neon)
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(vermilionColor.copy(alpha = 0.24f), Color.Transparent),
          center = Offset(w * 0.88f, h * 0.22f),
          radius = w * 0.52f,
        ),
      center = Offset(w * 0.88f, h * 0.22f),
      radius = w * 0.52f,
    )

    // Delicate wood-grain contour curves (very low opacity for tactile depth)
    for (i in 0..4) {
      val yBase = h * (0.18f + i * 0.19f)
      val wave =
        Path().apply {
          moveTo(0f, yBase)
          cubicTo(
            w * 0.28f,
            yBase - 14f + i * 3f,
            w * 0.65f,
            yBase + 16f - i * 2f,
            w,
            yBase - 6f,
          )
        }
      drawPath(
        path = wave,
        color = accentColor.copy(alpha = 0.055f),
        style = Stroke(width = 1.dp.toPx()),
      )
    }

    // Repeated subtle palapethi-inspired lotus arch band along the very bottom rim
    val archCount = 9
    val archW = w / archCount
    val archH = 12.dp.toPx()
    val bandPath = Path()
    for (i in 0 until archCount) {
      val x0 = i * archW
      val xm = x0 + archW / 2f
      val x1 = x0 + archW
      if (i == 0) bandPath.moveTo(x0, h)
      bandPath.quadraticTo(xm, h - archH, x1, h)
    }
    drawPath(
      path = bandPath,
      color = accentColor.copy(alpha = 0.18f),
      style = Stroke(width = 1.1.dp.toPx()),
    )

    // Minimalist carved corner inlays (top-right & bottom-left)
    val pad = 12.dp.toPx()
    val arm = 16.dp.toPx()
    val cornerColor = accentColor.copy(alpha = 0.48f)
    val cw = 1.25.dp.toPx()
    drawLine(cornerColor, Offset(w - pad - arm, pad), Offset(w - pad, pad), cw, StrokeCap.Round)
    drawLine(cornerColor, Offset(w - pad, pad), Offset(w - pad, pad + arm), cw, StrokeCap.Round)
    drawLine(cornerColor, Offset(pad, h - pad - arm), Offset(pad, h - pad), cw, StrokeCap.Round)
    drawLine(cornerColor, Offset(pad, h - pad), Offset(pad + arm, h - pad), cw, StrokeCap.Round)
  }
}

/** Section header with carved diamond marker and optional trailing caption. */
@Composable
fun YakaSectionHeader(
  title: String,
  modifier: Modifier = Modifier,
  trailingText: String? = null,
) {
  val palette = YakaThemeTokens.palette
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Canvas(modifier = Modifier.size(9.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val path =
          Path().apply {
            moveTo(cx, 0f)
            lineTo(size.width, cy)
            lineTo(cx, size.height)
            lineTo(0f, cy)
            close()
          }
        drawPath(path, color = palette.accent)
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = palette.textPrimary,
      )
    }
    if (!trailingText.isNullOrBlank()) {
      Text(
        text = trailingText,
        style = MaterialTheme.typography.labelSmall,
        color = palette.textTertiary,
      )
    }
  }
}

/** Status badge inspired by traditional painted lacquer stamps. */
@Composable
fun YakaStatusIndicator(
  label: String,
  isReady: Boolean,
  modifier: Modifier = Modifier,
) {
  val palette = YakaThemeTokens.palette
  val bg = if (isReady) palette.successContainer else palette.accentContainer
  val fg = if (isReady) palette.success else palette.onAccentContainer
  val dot = if (isReady) palette.success else palette.accent

  Row(
    modifier =
      modifier
        .clip(RoundedCornerShape(10.dp))
        .background(bg)
        .border(0.75.dp, dot.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
        .padding(horizontal = 10.dp, vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Canvas(modifier = Modifier.size(6.dp)) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val d =
        Path().apply {
          moveTo(cx, 0f)
          lineTo(size.width, cy)
          lineTo(cx, size.height)
          lineTo(0f, cy)
          close()
        }
      drawPath(d, color = dot)
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
    )
  }
}

/** Feature navigation tile using the custom Yaka carved icon family. */
@Composable
fun YakaFeatureCard(
  @DrawableRes iconRes: Int,
  title: String,
  subtitle: String,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  highlightAccent: Color? = null,
) {
  val palette = YakaThemeTokens.palette
  val iconTint = highlightAccent ?: palette.accent

  Row(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(palette.surface)
        .border(1.dp, palette.outlineSubtle, RoundedCornerShape(16.dp))
        .testTag(testTag)
        .clickable(onClick = onClick)
        .padding(horizontal = 12.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(
      modifier =
        Modifier.size(38.dp)
          .clip(RoundedCornerShape(11.dp))
          .background(palette.accentContainer)
          .border(0.75.dp, iconTint.copy(alpha = 0.28f), RoundedCornerShape(11.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        painter = painterResource(iconRes),
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(20.dp),
      )
    }
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
      Text(
        text = title,
        color = palette.textPrimary,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        lineHeight = 16.sp,
      )
      Text(
        text = subtitle,
        color = palette.textSecondary,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        fontFamily = SinhalaSafeFamily,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

/**
 * Refined Brand Hero composition replacing generic 3D keyboard imagery with authentic Sri Lankan
 * carved-wood geometry, original Yaka emblem, Fraunces wordmark, and crisp offline indicator.
 */
@Composable
fun YakaHeroBanner(
  offlineLabel: String,
  layoutBadge: String,
  modifier: Modifier = Modifier,
) {
  val palette = YakaThemeTokens.palette
  val heroTop = if (palette.isDark) Color(0xFF2B1A13) else Color(0xFF332018)
  val heroBottom = if (palette.isDark) Color(0xFF150E0B) else Color(0xFF1E130E)
  val heroGold = Color(0xFFE59B2C)
  val heroVermilion = Color(0xFFB83B2A)
  val heroIvory = Color(0xFFF4EDE0)

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .border(1.dp, heroGold.copy(alpha = if (palette.isDark) 0.38f else 0.5f), RoundedCornerShape(24.dp)),
  ) {
    YakaCarvedHeroBackdrop(
      baseTopColor = heroTop,
      baseBottomColor = heroBottom,
      accentColor = heroGold,
      vermilionColor = heroVermilion,
      modifier = Modifier.matchParentSize(),
    )

    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(7.dp),
          modifier =
            Modifier.clip(RoundedCornerShape(18.dp))
              .background(Color(0xFF18100C).copy(alpha = 0.78f))
              .border(0.75.dp, heroGold.copy(alpha = 0.48f), RoundedCornerShape(18.dp))
              .padding(horizontal = 11.dp, vertical = 5.dp),
        ) {
          Icon(
            painter = painterResource(R.drawable.ic_yaka_privacy),
            contentDescription = null,
            tint = heroGold,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = offlineLabel,
            style = MaterialTheme.typography.labelSmall,
            color = heroIvory.copy(alpha = 0.92f),
            maxLines = 1,
          )
        }

        Box(
          modifier =
            Modifier.clip(RoundedCornerShape(10.dp))
              .background(heroVermilion.copy(alpha = 0.28f))
              .border(0.75.dp, heroVermilion.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
              .padding(horizontal = 9.dp, vertical = 4.dp),
        ) {
          Text(
            text = layoutBadge,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = SinhalaSafeFamily,
            color = heroIvory,
            maxLines = 1,
          )
        }
      }

      YakaLogo(
        emblemSize = 66.dp,
        wordmarkColor = heroIvory,
        subtitleColor = Color(0xFFF3CFA0),
        showDescription = true,
      )

      Spacer(modifier = Modifier.height(2.dp))
    }
  }
}
