package com.example.ime.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardHide
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ime.EnterAction
import com.example.ime.InputFieldMode
import com.example.ime.KeyboardUiState
import com.example.settings.KeyboardLanguage
import com.example.ui.theme.SinhalaSafeFamily
import com.example.ui.theme.YakaThemeTokens
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Draws a crisp, zero-allocation physical keycap base lip underneath the face surface so keys
 * feel tactile and commercial without GPU blur shadows or typing lag.
 */
private fun Modifier.tactileKeyCap(
  faceColor: Color,
  lipColor: Color,
  borderColor: Color,
  cornerRadius: Dp,
  lipDepth: Dp,
  pressedOffset: Dp,
): Modifier =
  this.drawBehind {
    val radiusPx = cornerRadius.toPx()
    val lipPx = lipDepth.toPx()
    val pressPx = pressedOffset.toPx()
    val corner = CornerRadius(radiusPx, radiusPx)
    val faceHeight = (size.height - lipPx).coerceAtLeast(1f)

    // Physical keycap bottom lip / shadow base
    drawRoundRect(
      color = lipColor,
      topLeft = Offset(0f, lipPx),
      size = Size(size.width, faceHeight),
      cornerRadius = corner,
    )

    // Keycap top face that physically depresses on tap
    drawRoundRect(
      color = faceColor,
      topLeft = Offset(0f, pressPx),
      size = Size(size.width, faceHeight),
      cornerRadius = corner,
    )

    // Subtle crisp edge hairline
    drawRoundRect(
      color = borderColor,
      topLeft = Offset(0f, pressPx),
      size = Size(size.width, faceHeight),
      cornerRadius = corner,
      style = androidx.compose.ui.graphics.drawscope.Stroke(width = 0.75.dp.toPx()),
    )
  }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KeyCap(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  onLongClick: (() -> Unit)? = null,
  backgroundColor: Color = YakaThemeTokens.palette.keyCapNormal,
  pressedColor: Color = YakaThemeTokens.palette.keyCapPressed,
  lipColor: Color = YakaThemeTokens.palette.keyCapLip,
  textColor: Color = YakaThemeTokens.palette.textPrimary,
  borderColor: Color = YakaThemeTokens.palette.keyCapBorder,
  fontSize: TextUnit = 21.sp,
  fontWeight: FontWeight = FontWeight.Medium,
  height: Dp = 50.dp,
  cornerRadius: Dp = 9.dp,
  subtitle: String? = null,
  showHomingBar: Boolean = false,
  homingBarColor: Color = YakaThemeTokens.palette.accent,
  testTag: String? = null,
  accessibilityLabel: String = label,
) {
  val palette = YakaThemeTokens.palette
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.965f else 1f,
    animationSpec = spring(stiffness = 1200f),
    label = "key_scale",
  )
  val lipDepth = 2.dp
  val pressOffset by animateDpAsState(
    targetValue = if (isPressed) lipDepth else 0.dp,
    animationSpec = spring(stiffness = 1400f),
    label = "key_press_offset",
  )
  val bgColor by animateColorAsState(
    targetValue = if (isPressed) pressedColor else backgroundColor,
    label = "key_bg",
  )
  val activeBorder = if (isPressed) palette.accent.copy(alpha = 0.65f) else borderColor

  Box(
    modifier =
      modifier
        .height(height)
        .scale(scale)
        .tactileKeyCap(
          faceColor = bgColor,
          lipColor = lipColor,
          borderColor = activeBorder,
          cornerRadius = cornerRadius,
          lipDepth = lipDepth,
          pressedOffset = pressOffset,
        )
        .semantics { contentDescription = accessibilityLabel }
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .combinedClickable(
          interactionSource = interactionSource,
          indication = null,
          onClick = onClick,
          onLongClick = onLongClick,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.padding(bottom = lipDepth - pressOffset),
    ) {
      Text(
        text = label,
        color = textColor,
        fontSize = fontSize,
        lineHeight = (fontSize.value + 5f).sp,
        fontWeight = fontWeight,
        fontFamily = SinhalaSafeFamily,
        maxLines = 1,
      )
      if (showHomingBar) {
        Spacer(modifier = Modifier.height(2.dp))
        Box(
          modifier =
            Modifier.width(22.dp)
              .height(2.5.dp)
              .clip(RoundedCornerShape(2.dp))
              .background(homingBarColor)
        )
      }
    }
    if (subtitle != null) {
      Text(
        text = subtitle,
        color = palette.textTertiary,
        fontSize = 9.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp + pressOffset, end = 5.dp),
      )
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IconKeyCap(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  onLongClick: (() -> Unit)? = null,
  backgroundColor: Color = YakaThemeTokens.palette.keyCapFunction,
  pressedColor: Color = YakaThemeTokens.palette.keyCapFunctionPressed,
  lipColor: Color = YakaThemeTokens.palette.keyCapLipFunction,
  iconTint: Color = YakaThemeTokens.palette.textPrimary,
  borderColor: Color = YakaThemeTokens.palette.keyCapBorder,
  height: Dp = 50.dp,
  cornerRadius: Dp = 9.dp,
  iconSize: Dp = 21.dp,
  showActiveDot: Boolean = false,
  activeDotColor: Color = YakaThemeTokens.palette.onAccent,
  testTag: String? = null,
) {
  val palette = YakaThemeTokens.palette
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.96f else 1f,
    animationSpec = spring(stiffness = 1200f),
    label = "icon_key_scale",
  )
  val lipDepth = 2.dp
  val pressOffset by animateDpAsState(
    targetValue = if (isPressed) lipDepth else 0.dp,
    animationSpec = spring(stiffness = 1400f),
    label = "icon_press_offset",
  )
  val bgColor by animateColorAsState(
    targetValue = if (isPressed) pressedColor else backgroundColor,
    label = "icon_key_bg",
  )
  val activeBorder = if (isPressed) palette.accent.copy(alpha = 0.65f) else borderColor

  Box(
    modifier =
      modifier
        .height(height)
        .scale(scale)
        .tactileKeyCap(
          faceColor = bgColor,
          lipColor = lipColor,
          borderColor = activeBorder,
          cornerRadius = cornerRadius,
          lipDepth = lipDepth,
          pressedOffset = pressOffset,
        )
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .combinedClickable(
          interactionSource = interactionSource,
          indication = null,
          onClick = onClick,
          onLongClick = onLongClick,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.padding(bottom = lipDepth - pressOffset),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = iconTint,
        modifier = Modifier.size(iconSize),
      )
      if (showActiveDot) {
        Spacer(modifier = Modifier.height(2.dp))
        Box(
          modifier =
            Modifier.width(12.dp)
              .height(2.5.dp)
              .clip(RoundedCornerShape(2.dp))
              .background(activeDotColor)
        )
      }
    }
  }
}

/** Backspace key cap supporting both single tap and smooth press-and-hold repeat deletion. */
@Composable
fun RepeatableIconKeyCap(
  icon: ImageVector,
  contentDescription: String,
  onTrigger: () -> Unit,
  modifier: Modifier = Modifier,
  height: Dp = 50.dp,
  cornerRadius: Dp = 9.dp,
  testTag: String? = null,
) {
  val palette = YakaThemeTokens.palette
  val latestTrigger by rememberUpdatedState(onTrigger)
  var isPressed by remember { mutableStateOf(false) }
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.955f else 1f,
    animationSpec = spring(stiffness = 1200f),
    label = "repeat_key_scale",
  )
  val lipDepth = 2.dp
  val pressOffset by animateDpAsState(
    targetValue = if (isPressed) lipDepth else 0.dp,
    animationSpec = spring(stiffness = 1400f),
    label = "repeat_press_offset",
  )
  val bgColor by animateColorAsState(
    targetValue = if (isPressed) palette.keyCapFunctionPressed else palette.keyCapFunction,
    label = "repeat_key_bg",
  )
  val activeBorder = if (isPressed) palette.accent.copy(alpha = 0.65f) else palette.keyCapBorder

  Box(
    modifier =
      modifier
        .height(height)
        .scale(scale)
        .tactileKeyCap(
          faceColor = bgColor,
          lipColor = palette.keyCapLipFunction,
          borderColor = activeBorder,
          cornerRadius = cornerRadius,
          lipDepth = lipDepth,
          pressedOffset = pressOffset,
        )
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .semantics { this.contentDescription = contentDescription }
        .pointerInput(Unit) {
          detectTapGestures(
            onPress = {
              isPressed = true
              latestTrigger()
              try {
                coroutineScope {
                  val repeatJob = launch {
                    delay(380L)
                    while (true) {
                      latestTrigger()
                      delay(58L)
                    }
                  }
                  tryAwaitRelease()
                  repeatJob.cancel()
                }
              } finally {
                isPressed = false
              }
            }
          )
        },
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = palette.textPrimary,
      modifier = Modifier.padding(bottom = lipDepth - pressOffset).size(21.dp),
    )
  }
}

@Composable
fun EnterKeyCap(
  enterAction: EnterAction,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  height: Dp = 50.dp,
) {
  val palette = YakaThemeTokens.palette
  val icon =
    when (enterAction) {
      EnterAction.DONE -> Icons.Rounded.Check
      EnterAction.SEARCH -> Icons.Rounded.Search
      EnterAction.SEND -> Icons.AutoMirrored.Rounded.Send
      EnterAction.GO,
      EnterAction.NEXT -> Icons.AutoMirrored.Rounded.ArrowForward
      EnterAction.ENTER -> Icons.AutoMirrored.Rounded.KeyboardReturn
    }

  IconKeyCap(
    icon = icon,
    contentDescription = stringResource(R.string.cd_enter),
    onClick = onClick,
    modifier = modifier,
    backgroundColor = palette.accent,
    pressedColor = palette.accentSecondary,
    lipColor = palette.keyCapLipAccent,
    iconTint = palette.onAccent,
    borderColor = palette.accent,
    height = height,
    iconSize = 22.dp,
    testTag = "key_enter",
  )
}

@Composable
fun SuggestionStrip(
  state: KeyboardUiState,
  onSelectSuggestion: (String) -> Unit,
  onToggleLanguage: () -> Unit,
  onShortcut: (String) -> Unit,
  onHideKeyboard: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = YakaThemeTokens.palette
  val canToggleLang = !state.isSecureField && !state.isNumericPad

  Column(modifier = modifier.fillMaxWidth().background(palette.keyStripBg)) {
    // Crisp hairline separating host app content from keyboard
    Box(modifier = Modifier.fillMaxWidth().height(0.75.dp).background(palette.keyDivider))

    Row(
      modifier = Modifier.fillMaxWidth().height(50.dp).padding(horizontal = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier.weight(1f).fillMaxHeight(),
        contentAlignment = Alignment.CenterStart,
      ) {
        when {
          state.isSecureField -> {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(7.dp),
              modifier = Modifier.padding(horizontal = 6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = palette.textTertiary,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text =
                  if (state.fieldMode == InputFieldMode.NUMBER_PASSWORD) {
                    "Secure PIN • No logging"
                  } else {
                    "Password • Transliteration off"
                  },
                color = palette.textSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          state.fieldMode == InputFieldMode.EMAIL -> {
            ShortcutChipRow(items = KeyboardData.emailShortcuts, onSelect = onShortcut)
          }
          state.fieldMode == InputFieldMode.URL -> {
            ShortcutChipRow(items = KeyboardData.urlShortcuts, onSelect = onShortcut)
          }
          state.composingRaw.isNotEmpty() && state.suggestions.isNotEmpty() -> {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              state.suggestions.forEachIndexed { index, candidate ->
                val isPrimary = index == 0
                if (index > 1) {
                  Box(
                    modifier =
                      Modifier.width(1.dp)
                        .height(18.dp)
                        .background(palette.keyDivider)
                  )
                }
                Box(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .height(38.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(if (isPrimary) palette.accentContainer else Color.Transparent)
                      .border(
                        width = if (isPrimary) 1.dp else 0.dp,
                        color = if (isPrimary) palette.accent.copy(alpha = 0.7f) else Color.Transparent,
                        shape = RoundedCornerShape(10.dp),
                      )
                      .testTag("suggestion_chip_$index")
                      .clickable { onSelectSuggestion(candidate) }
                      .padding(horizontal = if (isPrimary) 14.dp else 11.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = candidate,
                    color = if (isPrimary) palette.onAccentContainer else palette.textPrimary,
                    fontSize = if (isPrimary) 16.sp else 15.sp,
                    lineHeight = 23.sp,
                    fontWeight = if (isPrimary) FontWeight.SemiBold else FontWeight.Normal,
                    fontFamily = SinhalaSafeFamily,
                    maxLines = 1,
                  )
                }
                if (isPrimary && state.suggestions.size > 1) {
                  Spacer(modifier = Modifier.width(4.dp))
                }
              }
            }
          }
          else -> {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.padding(horizontal = 6.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                      if (state.isTransliterationActive) palette.accent else palette.textTertiary
                    )
              )
              Text(
                text =
                  if (state.isTransliterationActive) {
                    "යකා • සිංහල"
                  } else {
                    "Yaka • English"
                  },
                color = palette.textSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = SinhalaSafeFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      if (canToggleLang) {
        Spacer(modifier = Modifier.width(6.dp))
        LanguageTogglePill(language = state.language, onClick = onToggleLanguage)
      }

      if (state.composingRaw.isEmpty()) {
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(36.dp)
              .clip(RoundedCornerShape(10.dp))
              .testTag("key_hide_keyboard")
              .clickable(onClick = onHideKeyboard),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.KeyboardHide,
            contentDescription = stringResource(R.string.cd_hide_keyboard),
            tint = palette.textTertiary,
            modifier = Modifier.size(19.dp),
          )
        }
      }
    }

    // Subtle bottom strip divider
    Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).background(palette.keyDivider.copy(alpha = 0.65f)))
  }
}

@Composable
private fun ShortcutChipRow(items: List<String>, onSelect: (String) -> Unit) {
  val palette = YakaThemeTokens.palette
  Row(
    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    items.forEach { snippet ->
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .height(34.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(palette.keyCapNormal)
            .border(0.75.dp, palette.keyCapBorder, RoundedCornerShape(9.dp))
            .clickable { onSelect(snippet) }
            .padding(horizontal = 11.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = snippet,
          color = palette.onAccentContainer,
          fontSize = 13.sp,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun LanguageTogglePill(language: KeyboardLanguage, onClick: () -> Unit) {
  val palette = YakaThemeTokens.palette
  val cd = stringResource(R.string.cd_language_switch)
  val isSinhala = language == KeyboardLanguage.SINHALA

  val sinhalaBg by animateColorAsState(
    targetValue = if (isSinhala) palette.accent else Color.Transparent,
    label = "lang_si_bg",
  )
  val englishBg by animateColorAsState(
    targetValue = if (!isSinhala) palette.accent else Color.Transparent,
    label = "lang_en_bg",
  )

  Row(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .height(34.dp)
        .clip(RoundedCornerShape(17.dp))
        .background(palette.keyCapNormal)
        .border(1.dp, palette.keyCapBorder, RoundedCornerShape(17.dp))
        .semantics { contentDescription = cd }
        .testTag("key_language_toggle")
        .clickable(onClick = onClick)
        .padding(3.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier.fillMaxHeight()
          .clip(RoundedCornerShape(14.dp))
          .background(sinhalaBg)
          .padding(horizontal = 10.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "සිං",
        color = if (isSinhala) palette.onAccent else palette.textSecondary,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = SinhalaSafeFamily,
      )
    }
    Box(
      modifier =
        Modifier.fillMaxHeight()
          .clip(RoundedCornerShape(14.dp))
          .background(englishBg)
          .padding(horizontal = 9.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "EN",
        color = if (!isSinhala) palette.onAccent else palette.textSecondary,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}
