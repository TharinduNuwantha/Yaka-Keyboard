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
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardHide
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TextFields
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.annotation.DrawableRes
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.ime.KeyboardPanel
import com.example.ime.KeyboardUiState
import com.example.settings.KeyboardInputMode
import com.example.tools.TextShortcut
import com.example.ui.components.YakaBrandEmblem
import com.example.ui.theme.SinhalaSafeFamily
import com.example.ui.theme.YakaThemeTokens
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun Modifier.tactileKeyCap(
  faceColor: Color,
  lipColor: Color,
  borderColor: Color,
  borderWidth: Dp,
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

    if (lipPx > 0.25f) {
      drawRoundRect(
        color = lipColor,
        topLeft = Offset(0f, lipPx),
        size = Size(size.width, faceHeight),
        cornerRadius = corner,
      )
    }
    drawRoundRect(
      color = faceColor,
      topLeft = Offset(0f, pressPx),
      size = Size(size.width, faceHeight),
      cornerRadius = corner,
    )
    if (borderWidth > 0.dp) {
      drawRoundRect(
        color = borderColor,
        topLeft = Offset(0f, pressPx),
        size = Size(size.width, faceHeight),
        cornerRadius = corner,
        style = Stroke(width = borderWidth.toPx()),
      )
    }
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
  borderWidth: Dp = 0.75.dp,
  lipDepth: Dp = 2.dp,
  fontSize: TextUnit = 21.sp,
  fontWeight: FontWeight = FontWeight.Medium,
  height: Dp = 50.dp,
  cornerRadius: Dp = 9.dp,
  subtitle: String? = null,
  showHomingBar: Boolean = false,
  homingBarColor: Color = YakaThemeTokens.palette.accent,
  animateEffects: Boolean = true,
  testTag: String? = null,
  accessibilityLabel: String = label,
) {
  val palette = YakaThemeTokens.palette
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed && animateEffects) 0.965f else 1f,
    animationSpec = spring(stiffness = 1200f),
    label = "key_scale",
  )
  val pressOffset by animateDpAsState(
    targetValue = if (isPressed && animateEffects) lipDepth else 0.dp,
    animationSpec = spring(stiffness = 1400f),
    label = "key_press_offset",
  )
  val bgColor by animateColorAsState(
    targetValue = if (isPressed) pressedColor else backgroundColor,
    label = "key_bg",
  )
  val activeBorder = if (isPressed) palette.accent.copy(alpha = 0.75f) else borderColor

  Box(
    modifier =
      modifier
        .height(height)
        .scale(scale)
        .tactileKeyCap(
          faceColor = bgColor,
          lipColor = lipColor,
          borderColor = activeBorder,
          borderWidth = borderWidth,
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
        lineHeight = (fontSize.value + 6f).sp,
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
        lineHeight = 11.sp,
        fontWeight = FontWeight.Medium,
        fontFamily = SinhalaSafeFamily,
        modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp + pressOffset, end = 4.dp),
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
  borderWidth: Dp = 0.75.dp,
  lipDepth: Dp = 2.dp,
  height: Dp = 50.dp,
  cornerRadius: Dp = 9.dp,
  iconSize: Dp = 21.dp,
  showActiveDot: Boolean = false,
  activeDotColor: Color = YakaThemeTokens.palette.onAccent,
  animateEffects: Boolean = true,
  testTag: String? = null,
) {
  val palette = YakaThemeTokens.palette
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed && animateEffects) 0.96f else 1f,
    animationSpec = spring(stiffness = 1200f),
    label = "icon_key_scale",
  )
  val pressOffset by animateDpAsState(
    targetValue = if (isPressed && animateEffects) lipDepth else 0.dp,
    animationSpec = spring(stiffness = 1400f),
    label = "icon_press_offset",
  )
  val bgColor by animateColorAsState(
    targetValue = if (isPressed) pressedColor else backgroundColor,
    label = "icon_key_bg",
  )
  val activeBorder = if (isPressed) palette.accent.copy(alpha = 0.75f) else borderColor

  Box(
    modifier =
      modifier
        .height(height)
        .scale(scale)
        .tactileKeyCap(
          faceColor = bgColor,
          lipColor = lipColor,
          borderColor = activeBorder,
          borderWidth = borderWidth,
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

@Composable
fun RepeatableIconKeyCap(
  icon: ImageVector,
  contentDescription: String,
  onTrigger: () -> Unit,
  modifier: Modifier = Modifier,
  height: Dp = 50.dp,
  cornerRadius: Dp = 9.dp,
  borderColor: Color = YakaThemeTokens.palette.keyCapBorder,
  borderWidth: Dp = 0.75.dp,
  lipDepth: Dp = 2.dp,
  longPressDelayMs: Long = 380L,
  animateEffects: Boolean = true,
  testTag: String? = null,
) {
  val palette = YakaThemeTokens.palette
  val latestTrigger by rememberUpdatedState(onTrigger)
  var isPressed by remember { mutableStateOf(false) }
  val scale by animateFloatAsState(
    targetValue = if (isPressed && animateEffects) 0.955f else 1f,
    animationSpec = spring(stiffness = 1200f),
    label = "repeat_key_scale",
  )
  val pressOffset by animateDpAsState(
    targetValue = if (isPressed && animateEffects) lipDepth else 0.dp,
    animationSpec = spring(stiffness = 1400f),
    label = "repeat_press_offset",
  )
  val bgColor by animateColorAsState(
    targetValue = if (isPressed) palette.keyCapFunctionPressed else palette.keyCapFunction,
    label = "repeat_key_bg",
  )
  val activeBorder = if (isPressed) palette.accent.copy(alpha = 0.75f) else borderColor

  Box(
    modifier =
      modifier
        .height(height)
        .scale(scale)
        .tactileKeyCap(
          faceColor = bgColor,
          lipColor = palette.keyCapLipFunction,
          borderColor = activeBorder,
          borderWidth = borderWidth,
          cornerRadius = cornerRadius,
          lipDepth = lipDepth,
          pressedOffset = pressOffset,
        )
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .semantics { this.contentDescription = contentDescription }
        .pointerInput(longPressDelayMs) {
          detectTapGestures(
            onPress = {
              isPressed = true
              latestTrigger()
              try {
                coroutineScope {
                  val repeatJob = launch {
                    delay(longPressDelayMs.coerceIn(200L, 700L))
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
  cornerRadius: Dp = 9.dp,
  borderWidth: Dp = 0.75.dp,
  lipDepth: Dp = 2.dp,
  animateEffects: Boolean = true,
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
    borderWidth = borderWidth,
    lipDepth = lipDepth,
    cornerRadius = cornerRadius,
    height = height,
    iconSize = 22.dp,
    animateEffects = animateEffects,
    testTag = "key_enter",
  )
}

@Composable
fun SuggestionStrip(
  state: KeyboardUiState,
  onSelectSuggestion: (String) -> Unit,
  onExpandQuickText: (TextShortcut) -> Unit,
  onCycleInputMode: () -> Unit,
  onOpenPanel: (KeyboardPanel) -> Unit,
  onOpenEmoji: () -> Unit,
  onShortcut: (String) -> Unit,
  onOpenSettings: () -> Unit,
  onHideKeyboard: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = YakaThemeTokens.palette
  val theme = state.activeTheme
  val hasBackdrop = state.backgroundBitmap != null || theme.liveMode != com.example.themes.LiveBackgroundMode.NONE
  val isShowingSuggestions = state.composingRaw.isNotEmpty() || state.shortcutSuggestions.isNotEmpty()
  val stripColor =
    Color(if (isShowingSuggestions) theme.suggestionBgColor else theme.toolbarBgColor)
      .copy(alpha = if (hasBackdrop) 0.78f else 1f)
  val canToggleLang = !state.isSecureField && !state.isNumericPad

  Column(modifier = modifier.fillMaxWidth().background(stripColor)) {
    Box(modifier = Modifier.fillMaxWidth().height(0.75.dp).background(palette.keyDivider))

    Row(
      modifier = Modifier.fillMaxWidth().height(50.dp).padding(horizontal = 6.dp),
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
                    "Password • Tools disabled"
                  },
                color = palette.textSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          state.showSuggestionBar && state.shortcutSuggestions.isNotEmpty() -> {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              state.shortcutSuggestions.forEach { shortcut ->
                Row(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .height(36.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(palette.accentContainer)
                      .border(1.dp, palette.accent.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                      .clickable { onExpandQuickText(shortcut) }
                      .padding(horizontal = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.ElectricBolt,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(13.dp),
                  )
                  Text(
                    text = shortcut.expansion,
                    color = palette.onAccentContainer,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = SinhalaSafeFamily,
                    maxLines = 1,
                  )
                }
              }
              state.suggestions.take(2).forEachIndexed { index, candidate ->
                Box(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .height(36.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .testTag("suggestion_chip_$index")
                      .clickable { onSelectSuggestion(candidate) }
                      .padding(horizontal = 10.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = candidate,
                    color = palette.textPrimary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = SinhalaSafeFamily,
                    maxLines = 1,
                  )
                }
              }
            }
          }
          state.fieldMode == InputFieldMode.EMAIL -> {
            ShortcutChipRow(items = KeyboardData.emailShortcuts, onSelect = onShortcut)
          }
          state.fieldMode == InputFieldMode.URL -> {
            ShortcutChipRow(items = KeyboardData.urlShortcuts, onSelect = onShortcut)
          }
          state.showSuggestionBar && state.composingRaw.isNotEmpty() && state.suggestions.isNotEmpty() -> {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              state.suggestions.forEachIndexed { index, candidate ->
                val isPrimary = index == 0
                if (index > 1) {
                  Box(
                    modifier = Modifier.width(1.dp).height(18.dp).background(palette.keyDivider)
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
          state.showToolbar -> {
            // Clean, horizontally scrollable expandable keyboard toolbar with Yaka carved icons
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Box(
                modifier = Modifier.padding(start = 2.dp, end = 3.dp),
                contentAlignment = Alignment.Center,
              ) {
                YakaBrandEmblem(
                  size = 18.dp,
                  monochrome = true,
                  tint = palette.accent.copy(alpha = 0.78f),
                )
              }
              ToolbarDrawableButton(
                drawableRes = R.drawable.ic_yaka_tools,
                contentDescription = "Open tools",
                active = state.activePanel == KeyboardPanel.TOOLS_DRAWER,
                onClick = { onOpenPanel(KeyboardPanel.TOOLS_DRAWER) },
                testTag = "toolbar_tools",
              )
              if (state.showVoiceShortcut) {
                ToolbarDrawableButton(
                  drawableRes = R.drawable.ic_yaka_voice,
                  contentDescription = "Voice typing",
                  active = state.activePanel == KeyboardPanel.VOICE,
                  onClick = { onOpenPanel(KeyboardPanel.VOICE) },
                  testTag = "toolbar_voice",
                )
              }
              if (state.showEmojiShortcut) {
                ToolbarDrawableButton(
                  drawableRes = R.drawable.ic_yaka_emoji,
                  contentDescription = stringResource(R.string.cd_emoji),
                  active = false,
                  onClick = onOpenEmoji,
                  testTag = "toolbar_emoji",
                )
              }
              ToolbarDrawableButton(
                drawableRes = R.drawable.ic_yaka_clipboard,
                contentDescription = "Clipboard",
                active = state.activePanel == KeyboardPanel.CLIPBOARD,
                onClick = { onOpenPanel(KeyboardPanel.CLIPBOARD) },
                testTag = "toolbar_clipboard",
              )
              if (state.showCalculatorShortcut) {
                ToolbarDrawableButton(
                  drawableRes = R.drawable.ic_yaka_calculator,
                  contentDescription = "Calculator",
                  active = state.activePanel == KeyboardPanel.CALCULATOR,
                  onClick = { onOpenPanel(KeyboardPanel.CALCULATOR) },
                  testTag = "toolbar_calculator",
                )
              }
              ToolbarDrawableButton(
                drawableRes = R.drawable.ic_yaka_quick_text,
                contentDescription = "Quick text shortcuts",
                active = state.activePanel == KeyboardPanel.QUICK_TEXT,
                onClick = { onOpenPanel(KeyboardPanel.QUICK_TEXT) },
                testTag = "toolbar_quick_text",
              )
              ToolbarDrawableButton(
                drawableRes = R.drawable.ic_yaka_stylish,
                contentDescription = "Stylish text",
                active = state.activePanel == KeyboardPanel.STYLISH_TEXT,
                onClick = { onOpenPanel(KeyboardPanel.STYLISH_TEXT) },
                testTag = "toolbar_stylish_text",
              )
              ToolbarIconButton(
                icon = Icons.Rounded.Apps,
                contentDescription = "Search installed apps",
                active = state.activePanel == KeyboardPanel.APP_SEARCH,
                onClick = { onOpenPanel(KeyboardPanel.APP_SEARCH) },
                testTag = "toolbar_apps",
              )
              ToolbarDrawableButton(
                drawableRes = R.drawable.ic_yaka_settings,
                contentDescription = "Keyboard settings",
                active = false,
                onClick = onOpenSettings,
                testTag = "toolbar_settings",
              )
            }
          }
          else -> {
            // Toolbar hidden by user preference — keep minimal drawer trigger only
            ToolbarDrawableButton(
              drawableRes = R.drawable.ic_yaka_tools,
              contentDescription = "Open tools",
              active = state.activePanel == KeyboardPanel.TOOLS_DRAWER,
              onClick = { onOpenPanel(KeyboardPanel.TOOLS_DRAWER) },
              testTag = "toolbar_tools",
            )
          }
        }
      }

      if (canToggleLang) {
        Spacer(modifier = Modifier.width(4.dp))
        InputModeCyclePill(inputMode = state.inputMode, onClick = onCycleInputMode)
      }

      if (state.composingRaw.isEmpty()) {
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(34.dp)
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

    Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).background(palette.keyDivider.copy(alpha = 0.65f)))
  }
}

@Composable
private fun ToolbarIconButton(
  icon: ImageVector,
  contentDescription: String,
  active: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  val palette = YakaThemeTokens.palette
  Box(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .size(36.dp)
        .clip(RoundedCornerShape(9.dp))
        .background(if (active) palette.accentContainer else Color.Transparent)
        .testTag(testTag)
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = if (active) palette.accent else palette.textSecondary,
      modifier = Modifier.size(19.dp),
    )
  }
}

@Composable
private fun ToolbarDrawableButton(
  @DrawableRes drawableRes: Int,
  contentDescription: String,
  active: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  val palette = YakaThemeTokens.palette
  Box(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .size(36.dp)
        .clip(RoundedCornerShape(9.dp))
        .background(if (active) palette.accentContainer else Color.Transparent)
        .testTag(testTag)
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      painter = painterResource(id = drawableRes),
      contentDescription = contentDescription,
      tint = if (active) palette.accent else palette.textSecondary,
      modifier = Modifier.size(19.dp),
    )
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

/** Compact pill cycling cleanly between Sinhala Phonetic (සිං), Wijesekara (විජේ), and English (EN). */
@Composable
fun InputModeCyclePill(inputMode: KeyboardInputMode, onClick: () -> Unit) {
  val palette = YakaThemeTokens.palette
  val cd = stringResource(R.string.cd_language_switch)
  val isSinhala = inputMode != KeyboardInputMode.ENGLISH

  Box(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .height(34.dp)
        .clip(RoundedCornerShape(17.dp))
        .background(if (isSinhala) palette.accent else palette.keyCapNormal)
        .border(
          width = 1.dp,
          color = if (isSinhala) palette.accent else palette.keyCapBorder,
          shape = RoundedCornerShape(17.dp),
        )
        .semantics { contentDescription = cd }
        .testTag("key_language_toggle")
        .clickable(onClick = onClick)
        .padding(horizontal = 12.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      if (isSinhala) {
        Box(
          modifier =
            Modifier.size(5.dp)
              .background(palette.onAccent.copy(alpha = 0.85f), RoundedCornerShape(1.dp))
        )
      }
      Text(
        text = inputMode.shortLabel,
        color = if (isSinhala) palette.onAccent else palette.textPrimary,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = SinhalaSafeFamily,
        maxLines = 1,
      )
    }
  }
}
