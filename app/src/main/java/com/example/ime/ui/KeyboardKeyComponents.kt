package com.example.ime.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.theme.AkuraAmber
import com.example.ui.theme.AkuraAmberMuted
import com.example.ui.theme.AkuraAmberOnContainer
import com.example.ui.theme.AkuraObsidian
import com.example.ui.theme.AkuraOutlineSubtle
import com.example.ui.theme.AkuraTextPrimary
import com.example.ui.theme.AkuraTextSecondary
import com.example.ui.theme.AkuraTextTertiary
import com.example.ui.theme.KeyCapBorder
import com.example.ui.theme.KeyCapFunction
import com.example.ui.theme.KeyCapFunctionPressed
import com.example.ui.theme.KeyCapNormal
import com.example.ui.theme.KeyCapPressed
import com.example.ui.theme.KeyStripBg
import com.example.ui.theme.SinhalaSafeFamily

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KeyCap(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  onLongClick: (() -> Unit)? = null,
  backgroundColor: Color = KeyCapNormal,
  pressedColor: Color = KeyCapPressed,
  textColor: Color = AkuraTextPrimary,
  borderColor: Color = KeyCapBorder,
  fontSize: TextUnit = 20.sp,
  fontWeight: FontWeight = FontWeight.Medium,
  height: Dp = 48.dp,
  cornerRadius: Dp = 9.dp,
  subtitle: String? = null,
  testTag: String? = null,
  accessibilityLabel: String = label,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.94f else 1f,
    animationSpec = spring(stiffness = 700f),
    label = "key_scale",
  )
  val bgColor by animateColorAsState(
    targetValue = if (isPressed) pressedColor else backgroundColor,
    label = "key_bg",
  )
  val shape = RoundedCornerShape(cornerRadius)

  Box(
    modifier =
      modifier
        .height(height)
        .scale(scale)
        .clip(shape)
        .background(bgColor)
        .border(width = 0.5.dp, color = if (isPressed) AkuraAmber.copy(alpha = 0.55f) else borderColor, shape = shape)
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
    Text(
      text = label,
      color = textColor,
      fontSize = fontSize,
      fontWeight = fontWeight,
      fontFamily = SinhalaSafeFamily,
      maxLines = 1,
    )
    if (subtitle != null) {
      Text(
        text = subtitle,
        color = AkuraTextTertiary,
        fontSize = 9.sp,
        modifier = Modifier.align(Alignment.TopEnd).padding(top = 3.dp, end = 5.dp),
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
  backgroundColor: Color = KeyCapFunction,
  pressedColor: Color = KeyCapFunctionPressed,
  iconTint: Color = AkuraTextPrimary,
  borderColor: Color = AkuraOutlineSubtle,
  height: Dp = 48.dp,
  cornerRadius: Dp = 9.dp,
  iconSize: Dp = 21.dp,
  testTag: String? = null,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.94f else 1f,
    animationSpec = spring(stiffness = 700f),
    label = "icon_key_scale",
  )
  val bgColor by animateColorAsState(
    targetValue = if (isPressed) pressedColor else backgroundColor,
    label = "icon_key_bg",
  )
  val shape = RoundedCornerShape(cornerRadius)

  Box(
    modifier =
      modifier
        .height(height)
        .scale(scale)
        .clip(shape)
        .background(bgColor)
        .border(width = 0.5.dp, color = if (isPressed) AkuraAmber.copy(alpha = 0.55f) else borderColor, shape = shape)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .combinedClickable(
          interactionSource = interactionSource,
          indication = null,
          onClick = onClick,
          onLongClick = onLongClick,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = iconTint,
      modifier = Modifier.size(iconSize),
    )
  }
}

@Composable
fun EnterKeyCap(
  enterAction: EnterAction,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  height: Dp = 48.dp,
) {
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
    backgroundColor = AkuraAmber,
    pressedColor = AkuraAmber.copy(alpha = 0.8f),
    iconTint = AkuraObsidian,
    borderColor = AkuraAmber,
    height = height,
    testTag = "key_enter",
  )
}

@Composable
fun SuggestionStrip(
  state: KeyboardUiState,
  onSelectSuggestion: (String) -> Unit,
  onToggleLanguage: () -> Unit,
  onShortcut: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val canToggleLang =
    state.fieldMode != InputFieldMode.PASSWORD &&
      state.fieldMode != InputFieldMode.NUMBER &&
      state.fieldMode != InputFieldMode.PHONE

  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .height(50.dp)
        .background(KeyStripBg)
        .border(width = 0.5.dp, color = AkuraOutlineSubtle)
        .padding(horizontal = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.CenterStart) {
      when {
        state.fieldMode == InputFieldMode.PASSWORD -> {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Lock,
              contentDescription = null,
              tint = AkuraTextTertiary,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = "Secure password • Transliteration off",
              color = AkuraTextSecondary,
              fontSize = 12.sp,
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
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            // Active Roman input indicator pill
            Box(
              modifier =
                Modifier.clip(RoundedCornerShape(8.dp))
                  .background(KeyCapFunction)
                  .border(0.5.dp, AkuraOutlineSubtle, RoundedCornerShape(8.dp))
                  .padding(horizontal = 8.dp, vertical = 5.dp)
            ) {
              Text(
                text = state.composingRaw,
                color = AkuraTextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
              )
            }

            // Transliterated Sinhala candidates (plus raw English escape hatch last)
            state.suggestions.forEachIndexed { index, candidate ->
              val isPrimary = index == 0
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isPrimary) AkuraAmberMuted else KeyCapNormal)
                    .border(
                      width = if (isPrimary) 1.dp else 0.5.dp,
                      color = if (isPrimary) AkuraAmber else KeyCapBorder,
                      shape = RoundedCornerShape(10.dp),
                    )
                    .testTag("suggestion_chip_$index")
                    .clickable { onSelectSuggestion(candidate) }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = candidate,
                  color = if (isPrimary) AkuraAmberOnContainer else AkuraTextPrimary,
                  fontSize = 15.sp,
                  fontWeight = if (isPrimary) FontWeight.SemiBold else FontWeight.Normal,
                  fontFamily = SinhalaSafeFamily,
                  maxLines = 1,
                )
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
              modifier = Modifier.size(6.dp).clip(RoundedCornerShape(3.dp)).background(
                if (state.isTransliterationActive) AkuraAmber else AkuraTextTertiary
              )
            )
            Text(
              text =
                if (state.isTransliterationActive) {
                  "සිංහල • Type Singlish"
                } else {
                  "Akurā • English"
                },
              color = AkuraTextSecondary,
              fontSize = 12.sp,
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
  }
}

@Composable
private fun ShortcutChipRow(items: List<String>, onSelect: (String) -> Unit) {
  Row(
    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    items.forEach { snippet ->
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .background(KeyCapNormal)
            .border(0.5.dp, KeyCapBorder, RoundedCornerShape(8.dp))
            .clickable { onSelect(snippet) }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = snippet,
          color = AkuraAmberOnContainer,
          fontSize = 13.sp,
          fontWeight = FontWeight.Medium,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun LanguageTogglePill(language: KeyboardLanguage, onClick: () -> Unit) {
  val cd = stringResource(R.string.cd_language_switch)
  val isSinhala = language == KeyboardLanguage.SINHALA

  Row(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .height(36.dp)
        .clip(RoundedCornerShape(18.dp))
        .background(KeyCapNormal)
        .border(1.dp, AkuraAmber.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
        .semantics { contentDescription = cd }
        .testTag("key_language_toggle")
        .clickable(onClick = onClick)
        .padding(3.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier.fillMaxHeight()
          .clip(RoundedCornerShape(15.dp))
          .background(if (isSinhala) AkuraAmber else Color.Transparent)
          .padding(horizontal = 9.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "සිං",
        color = if (isSinhala) AkuraObsidian else AkuraTextSecondary,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = SinhalaSafeFamily,
      )
    }
    Box(
      modifier =
        Modifier.fillMaxHeight()
          .clip(RoundedCornerShape(15.dp))
          .background(if (!isSinhala) AkuraAmber else Color.Transparent)
          .padding(horizontal = 9.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "EN",
        color = if (!isSinhala) AkuraObsidian else AkuraTextSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}
