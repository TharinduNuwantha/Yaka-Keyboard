package com.example.ime.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ime.EnterAction
import com.example.ime.InputFieldMode
import com.example.ime.KeyboardLayout
import com.example.ime.KeyboardPanel
import com.example.ime.KeyboardUiState
import com.example.ime.ShiftState
import com.example.ime.WijesekaraKey
import com.example.ime.WijesekaraLayout
import com.example.settings.KeyboardInputMode
import com.example.themes.KeyboardThemeBackdrop
import com.example.themes.KeyboardThemeConfig
import com.example.themes.LiveBackgroundMode
import com.example.themes.RGBEffectManager
import com.example.themes.RgbEffectMode
import com.example.themes.isSystemAnimationEnabled
import com.example.themes.rememberEffectPhase
import com.example.tools.ClipboardItem
import com.example.tools.TextShortcut
import com.example.ui.theme.LocalYakaPalette
import com.example.ui.theme.SinhalaSafeFamily
import com.example.ui.theme.YakaThemeTokens

@Composable
fun KeyboardRootView(
  state: KeyboardUiState,
  onCharacter: (String) -> Unit,
  onWijesekaraKey: (WijesekaraKey) -> Unit,
  onPunctuation: (String) -> Unit,
  onShortcut: (String) -> Unit,
  onExpandQuickText: (TextShortcut) -> Unit,
  onSpace: () -> Unit,
  onBackspace: () -> Unit,
  onEnter: () -> Unit,
  onShiftTap: () -> Unit,
  onShiftLongPress: () -> Unit,
  onCycleInputMode: () -> Unit,
  onSelectInputMode: (KeyboardInputMode) -> Unit,
  onSelectSuggestion: (String) -> Unit,
  onSetLayout: (KeyboardLayout) -> Unit,
  onSetPanel: (KeyboardPanel) -> Unit,
  onCalculatorKey: (String) -> Unit,
  onInsertCalculatorResult: () -> Unit,
  onSaveCurrentClipboard: () -> Unit,
  onPasteClipboardItem: (ClipboardItem) -> Unit,
  onCopyClipboardItem: (ClipboardItem) -> Unit,
  onPinClipboardItem: (ClipboardItem) -> Unit,
  onDeleteClipboardItem: (ClipboardItem) -> Unit,
  onClearAllClipboard: () -> Unit,
  onClipboardSearchChange: (String) -> Unit,
  onSelectEmojiCategory: (Int) -> Unit,
  onEmojiSearchChange: (String) -> Unit,
  onEmojiSelected: (String) -> Unit,
  onToggleEmojiFavorite: (String) -> Unit,
  onAppSearchChange: (String) -> Unit,
  onLaunchApp: (String) -> Unit,
  onVoiceStart: (String) -> Unit,
  onVoiceStop: () -> Unit,
  onVoiceCancel: () -> Unit,
  onVoiceSetLocale: (String) -> Unit,
  onVoiceInsert: (String) -> Unit,
  onInsertStyledText: (String) -> Unit = {},
  onSwitchIme: () -> Unit,
  onOpenSettings: () -> Unit,
  onHideKeyboard: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val baseTheme = state.activeTheme
  val theme =
    remember(baseTheme, state.highContrastMode, state.simplifiedAppearance) {
      var t = baseTheme
      if (state.simplifiedAppearance) {
        t = t.copy(
          keyShadowIntensity = 0f,
          keyOpacity = 1f,
          reducedEffects = true,
          rgbMode = RgbEffectMode.NONE,
          liveMode = LiveBackgroundMode.NONE,
          backgroundGradientEnd = null,
        )
      }
      if (state.highContrastMode) {
        t =
          if (t.isDark) {
            t.copy(
              backgroundColor = 0xFF000000L,
              backgroundGradientEnd = null,
              keyBackgroundColor = 0xFF0B0B0DL,
              keyPressedColor = 0xFF2B2B30L,
              keyTextColor = 0xFFFFFFFFL,
              keySecondaryTextColor = 0xFFFDE047L,
              specialKeyColor = 0xFF141418L,
              specialKeyTextColor = 0xFFFFFFFFL,
              spacebarColor = 0xFF0B0B0DL,
              accentColor = 0xFFFACC15L,
              onAccentColor = 0xFF000000L,
              keyBorderColor = 0xFFFFFFFFL,
              keyBorderWidthDp = maxOf(t.keyBorderWidthDp, 1.4f),
              keyOpacity = 1f,
            )
          } else {
            t.copy(
              backgroundColor = 0xFFFFFFFFL,
              backgroundGradientEnd = null,
              keyBackgroundColor = 0xFFFFFFFFL,
              keyPressedColor = 0xFFE2E8F0L,
              keyTextColor = 0xFF000000L,
              keySecondaryTextColor = 0xFF1E3A8AL,
              specialKeyColor = 0xFFE4E4E7L,
              specialKeyTextColor = 0xFF000000L,
              spacebarColor = 0xFFFFFFFFL,
              accentColor = 0xFF000000L,
              onAccentColor = 0xFFFFFFFFL,
              keyBorderColor = 0xFF000000L,
              keyBorderWidthDp = maxOf(t.keyBorderWidthDp, 1.4f),
              keyOpacity = 1f,
            )
          }
      }
      t
    }
  val activePalette = remember(theme) { theme.toYakaPalette() }
  val context = LocalContext.current
  val systemAnimEnabled = remember(context) { context.isSystemAnimationEnabled() }
  val animateRgb =
    RGBEffectManager.shouldAnimateRgb(
      theme = theme,
      isVisible = state.isKeyboardVisible,
      systemAnimEnabled = systemAnimEnabled,
    )
  val animateLive =
    state.isKeyboardVisible &&
      systemAnimEnabled &&
      !theme.reducedEffects &&
      theme.liveAnimationEnabled &&
      theme.liveMode != LiveBackgroundMode.NONE
  val effectSpeed =
    when {
      animateRgb && animateLive -> maxOf(theme.rgbSpeed, theme.liveSpeed)
      animateRgb -> theme.rgbSpeed
      else -> theme.liveSpeed
    }
  val effectPhase = rememberEffectPhase(enabled = animateRgb || animateLive, speed = effectSpeed)
  val cornerRadius = theme.keyCornerRadiusDp.coerceIn(2f, 20f).dp
  val borderWidth = theme.keyBorderWidthDp.coerceIn(0f, 3f).dp
  val lipDepth = if (state.simplifiedAppearance) 0.dp else (theme.keyShadowIntensity.coerceIn(0f, 1f) * 3f).dp
  val hasRgbBorder = theme.rgbMode != RgbEffectMode.NONE
  val effectiveEffectsEnabled = state.keypressEffectsEnabled && !state.simplifiedAppearance

  CompositionLocalProvider(LocalYakaPalette provides activePalette) {
    val palette = YakaThemeTokens.palette

    BoxWithConstraints(
      modifier = modifier.fillMaxWidth().background(palette.keySurfaceBg),
      contentAlignment = Alignment.BottomCenter,
    ) {
      KeyboardThemeBackdrop(
        theme = theme,
        backgroundBitmap = if (state.simplifiedAppearance) null else state.backgroundBitmap,
        isVisible = state.isKeyboardVisible,
        livePhase = effectPhase,
        modifier = Modifier.matchParentSize(),
      )

      val baseHeight =
        when {
          maxWidth < 340.dp -> 46
          maxWidth >= 600.dp -> 52
          else -> 50
        }
      val keyHeight: Dp =
        (baseHeight + state.heightPreset.heightOffsetDp + state.customHeightOffsetDp + theme.keyHeightOffsetDp)
          .coerceIn(40, 64)
          .dp
      val rowGap: Dp = theme.rowGapDp.coerceIn(4f, 11f).dp
      val keyGap: Dp = theme.keySpacingDp.coerceIn(2f, 10f).dp

      Column(modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp).navigationBarsPadding()) {
      if (state.isNumericPad) {
        if (state.isSecureField) {
          SuggestionStrip(
            state = state,
            onSelectSuggestion = onSelectSuggestion,
            onExpandQuickText = onExpandQuickText,
            onCycleInputMode = onCycleInputMode,
            onOpenPanel = onSetPanel,
            onOpenEmoji = { onSetLayout(KeyboardLayout.EMOJI) },
            onShortcut = onShortcut,
            onOpenSettings = onOpenSettings,
            onHideKeyboard = onHideKeyboard,
          )
        } else {
          Box(modifier = Modifier.fillMaxWidth().height(0.75.dp).background(palette.keyDivider))
        }
        NumericPadLayout(
          isPhone = state.fieldMode == InputFieldMode.PHONE,
          isPin = state.fieldMode == InputFieldMode.NUMBER_PASSWORD,
          enterAction = state.enterAction,
          theme = theme,
          effectPhase = effectPhase,
          hasRgbBorder = hasRgbBorder,
          cornerRadius = cornerRadius,
          borderWidth = borderWidth,
          lipDepth = lipDepth,
          animateEffects = effectiveEffectsEnabled,
          longPressDelayMs = state.longPressDurationMs.toLong(),
          onCharacter = onCharacter,
          onBackspace = onBackspace,
          onEnter = onEnter,
        )
      } else {
        SuggestionStrip(
          state = state,
          onSelectSuggestion = onSelectSuggestion,
          onExpandQuickText = onExpandQuickText,
          onCycleInputMode = onCycleInputMode,
          onOpenPanel = onSetPanel,
          onOpenEmoji = { onSetLayout(KeyboardLayout.EMOJI) },
          onShortcut = onShortcut,
          onOpenSettings = onOpenSettings,
          onHideKeyboard = onHideKeyboard,
        )

        when (state.activePanel) {
          KeyboardPanel.TOOLS_DRAWER ->
            ToolsDrawerPanel(
              state = state,
              onSelectInputMode = onSelectInputMode,
              onOpenPanel = onSetPanel,
              onOpenEmoji = { onSetLayout(KeyboardLayout.EMOJI) },
              onOpenSettings = onOpenSettings,
              onClose = { onSetPanel(KeyboardPanel.NONE) },
            )
          KeyboardPanel.CALCULATOR ->
            CalculatorPanel(
              state = state,
              onKey = onCalculatorKey,
              onInsertResult = onInsertCalculatorResult,
              onClose = { onSetPanel(KeyboardPanel.NONE) },
            )
          KeyboardPanel.QUICK_TEXT ->
            QuickTextPanel(
              shortcuts = state.allShortcuts,
              onExpand = onExpandQuickText,
              onClose = { onSetPanel(KeyboardPanel.NONE) },
            )
          KeyboardPanel.CLIPBOARD ->
            ClipboardPanel(
              items = state.clipboardItems,
              searchQuery = state.clipboardSearchQuery,
              statusMessage = state.clipboardStatusMessage,
              onSearchChange = onClipboardSearchChange,
              onSaveCurrent = onSaveCurrentClipboard,
              onPaste = onPasteClipboardItem,
              onCopy = onCopyClipboardItem,
              onTogglePin = onPinClipboardItem,
              onDelete = onDeleteClipboardItem,
              onClearAll = onClearAllClipboard,
              onClose = { onSetPanel(KeyboardPanel.NONE) },
            )
          KeyboardPanel.APP_SEARCH ->
            AppSearchPanel(
              state = state,
              onQueryChange = onAppSearchChange,
              onLaunchApp = onLaunchApp,
              onClose = { onSetPanel(KeyboardPanel.NONE) },
            )
          KeyboardPanel.VOICE ->
            VoiceTypingPanel(
              state = state,
              onStart = onVoiceStart,
              onStop = onVoiceStop,
              onCancel = onVoiceCancel,
              onSetLocale = onVoiceSetLocale,
              onInsert = onVoiceInsert,
              onClose = { onSetPanel(KeyboardPanel.NONE) },
            )
          KeyboardPanel.STYLISH_TEXT ->
            StylishTextPanel(
              sourceWord = state.stylishSourceWord,
              onInsertStyled = onInsertStyledText,
              onClose = { onSetPanel(KeyboardPanel.NONE) },
            )
          KeyboardPanel.NONE ->
            when (state.layout) {
              KeyboardLayout.LETTERS ->
                if (state.isWijesekaraActive) {
                  WijesekaraLettersLayout(
                    state = state,
                    theme = theme,
                    effectPhase = effectPhase,
                    hasRgbBorder = hasRgbBorder,
                    cornerRadius = cornerRadius,
                    borderWidth = borderWidth,
                    lipDepth = lipDepth,
                    keyHeight = keyHeight,
                    rowGap = rowGap,
                    keyGap = keyGap,
                    onWijesekaraKey = onWijesekaraKey,
                    onPunctuation = onPunctuation,
                    onSpace = onSpace,
                    onBackspace = onBackspace,
                    onEnter = onEnter,
                    onShiftTap = onShiftTap,
                    onShiftLongPress = onShiftLongPress,
                    onOpenSymbols = { onSetLayout(KeyboardLayout.SYMBOLS_1) },
                    onOpenEmoji = { onSetLayout(KeyboardLayout.EMOJI) },
                    onSwitchIme = onSwitchIme,
                  )
                } else {
                  LettersLayout(
                    state = state,
                    theme = theme,
                    effectPhase = effectPhase,
                    hasRgbBorder = hasRgbBorder,
                    cornerRadius = cornerRadius,
                    borderWidth = borderWidth,
                    lipDepth = lipDepth,
                    keyHeight = keyHeight,
                    rowGap = rowGap,
                    keyGap = keyGap,
                    onCharacter = onCharacter,
                    onPunctuation = onPunctuation,
                    onSpace = onSpace,
                    onBackspace = onBackspace,
                    onEnter = onEnter,
                    onShiftTap = onShiftTap,
                    onShiftLongPress = onShiftLongPress,
                    onOpenSymbols = { onSetLayout(KeyboardLayout.SYMBOLS_1) },
                    onOpenEmoji = { onSetLayout(KeyboardLayout.EMOJI) },
                    onSwitchIme = onSwitchIme,
                  )
                }
              KeyboardLayout.SYMBOLS_1 ->
                SymbolsLayout(
                  state = state,
                  theme = theme,
                  effectPhase = effectPhase,
                  hasRgbBorder = hasRgbBorder,
                  cornerRadius = cornerRadius,
                  borderWidth = borderWidth,
                  lipDepth = lipDepth,
                  keyHeight = keyHeight,
                  rowGap = rowGap,
                  keyGap = keyGap,
                  row1 = KeyboardData.symbols1Row1,
                  row2 = KeyboardData.symbols1Row2,
                  row3 = KeyboardData.symbols1Row3,
                  altToggleLabel = "=\\<",
                  onAltToggle = { onSetLayout(KeyboardLayout.SYMBOLS_2) },
                  onOpenLetters = { onSetLayout(KeyboardLayout.LETTERS) },
                  onCharacter = onCharacter,
                  onPunctuation = onPunctuation,
                  onSpace = onSpace,
                  onBackspace = onBackspace,
                  onEnter = onEnter,
                  onSwitchIme = onSwitchIme,
                )
              KeyboardLayout.SYMBOLS_2 ->
                SymbolsLayout(
                  state = state,
                  theme = theme,
                  effectPhase = effectPhase,
                  hasRgbBorder = hasRgbBorder,
                  cornerRadius = cornerRadius,
                  borderWidth = borderWidth,
                  lipDepth = lipDepth,
                  keyHeight = keyHeight,
                  rowGap = rowGap,
                  keyGap = keyGap,
                  row1 = KeyboardData.symbols2Row1,
                  row2 = KeyboardData.symbols2Row2,
                  row3 = KeyboardData.symbols2Row3,
                  altToggleLabel = "?123",
                  onAltToggle = { onSetLayout(KeyboardLayout.SYMBOLS_1) },
                  onOpenLetters = { onSetLayout(KeyboardLayout.LETTERS) },
                  onCharacter = onCharacter,
                  onPunctuation = onPunctuation,
                  onSpace = onSpace,
                  onBackspace = onBackspace,
                  onEnter = onEnter,
                  onSwitchIme = onSwitchIme,
                )
              KeyboardLayout.EMOJI ->
                EmojiPickerLayout(
                  state = state,
                  onSelectCategory = onSelectEmojiCategory,
                  onSearchChange = onEmojiSearchChange,
                  onEmojiSelected = onEmojiSelected,
                  onToggleFavorite = onToggleEmojiFavorite,
                  onBackToLetters = { onSetLayout(KeyboardLayout.LETTERS) },
                  onBackspace = onBackspace,
                )
            }
        }
      }
      }
    }
  }
}

@Composable
private fun keyBorderFor(
  theme: KeyboardThemeConfig,
  effectPhase: Float,
  hasRgbBorder: Boolean,
  positionFraction: Float,
  fallback: Color = YakaThemeTokens.palette.keyCapBorder,
): Color =
  if (hasRgbBorder) RGBEffectManager.computeBorderColor(theme, effectPhase, positionFraction)
  else fallback

@Composable
private fun WijesekaraLettersLayout(
  state: KeyboardUiState,
  theme: KeyboardThemeConfig,
  effectPhase: Float,
  hasRgbBorder: Boolean,
  cornerRadius: Dp,
  borderWidth: Dp,
  lipDepth: Dp,
  keyHeight: Dp,
  rowGap: Dp,
  keyGap: Dp,
  onWijesekaraKey: (WijesekaraKey) -> Unit,
  onPunctuation: (String) -> Unit,
  onSpace: () -> Unit,
  onBackspace: () -> Unit,
  onEnter: () -> Unit,
  onShiftTap: () -> Unit,
  onShiftLongPress: () -> Unit,
  onOpenSymbols: () -> Unit,
  onOpenEmoji: () -> Unit,
  onSwitchIme: () -> Unit,
) {
  val palette = YakaThemeTokens.palette
  val isShifted = state.isUppercase
  val compactHeight = (keyHeight - 5.dp).coerceAtLeast(36.dp)

  Column(
    modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 5.dp, bottom = 9.dp),
    verticalArrangement = Arrangement.spacedBy(rowGap - 1.dp),
  ) {
    // Extra Wijesekara vowel/conjunct quick bar
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      WijesekaraLayout.quickBar.forEach { wKey ->
        Box(
          modifier =
            Modifier.clip(RoundedCornerShape(8.dp))
              .background(palette.keyCapFunction)
              .border(0.75.dp, palette.keyCapBorder, RoundedCornerShape(8.dp))
              .clickable { onWijesekaraKey(wKey) }
              .padding(horizontal = 10.dp, vertical = 5.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = wKey.label(isShifted),
            color = palette.onAccentContainer,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            fontFamily = SinhalaSafeFamily,
            fontWeight = FontWeight.Medium,
          )
        }
      }
    }

    // Optional dedicated Number Row
    if (state.showNumberRow) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").forEachIndexed { idx, digit ->
          KeyCap(
            label = digit,
            onClick = { onPunctuation(digit) },
            modifier = Modifier.weight(1f),
            borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, idx / 10f),
            borderWidth = borderWidth,
            lipDepth = lipDepth,
            cornerRadius = cornerRadius,
            height = (compactHeight - 8.dp).coerceAtLeast(32.dp),
            fontSize = if (state.largeKeyLabels) 17.sp else 14.sp,
            animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
            testTag = "numrow_$digit",
          )
        }
      }
    }

    // Row 1
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
      val rowCount = WijesekaraLayout.row1.size.coerceAtLeast(1)
      WijesekaraLayout.row1.forEachIndexed { idx, wKey ->
        KeyCap(
          label = wKey.label(isShifted),
          subtitle = if (state.showSecondaryLabels && !state.simplifiedAppearance) wKey.secondaryLabel(isShifted) else null,
          onClick = { onWijesekaraKey(wKey) },
          onLongClick =
            if (state.longPressSecondaryEnabled) {
              { onPunctuation(wKey.output(!isShifted)) }
            } else null,
          modifier = Modifier.weight(1f),
          borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, idx.toFloat() / rowCount),
          borderWidth = borderWidth,
          lipDepth = lipDepth,
          cornerRadius = cornerRadius,
          height = compactHeight,
          fontSize = if (state.largeKeyLabels) 20.sp else 17.sp,
          animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
          testTag = "wkey_${wKey.id}",
        )
      }
    }

    // Row 2
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
      val rowCount = WijesekaraLayout.row2.size.coerceAtLeast(1)
      WijesekaraLayout.row2.forEachIndexed { idx, wKey ->
        KeyCap(
          label = wKey.label(isShifted),
          subtitle = if (state.showSecondaryLabels && !state.simplifiedAppearance) wKey.secondaryLabel(isShifted) else null,
          onClick = { onWijesekaraKey(wKey) },
          onLongClick =
            if (state.longPressSecondaryEnabled) {
              { onPunctuation(wKey.output(!isShifted)) }
            } else null,
          modifier = Modifier.weight(1f),
          borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, idx.toFloat() / rowCount),
          borderWidth = borderWidth,
          lipDepth = lipDepth,
          cornerRadius = cornerRadius,
          height = compactHeight,
          fontSize = if (state.largeKeyLabels) 20.sp else 17.sp,
          animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
          testTag = "wkey_${wKey.id}",
        )
      }
    }

    // Row 3: Shift + 8 Wijesekara keys (incl. ල & ග unshifted) + Backspace
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
      val shiftBg =
        when (state.shiftState) {
          ShiftState.OFF -> palette.keyCapFunction
          ShiftState.SHIFTED -> palette.accentContainer
          ShiftState.CAPS_LOCK -> palette.accent
        }
      val shiftTint =
        when (state.shiftState) {
          ShiftState.OFF -> palette.textPrimary
          ShiftState.SHIFTED -> palette.accent
          ShiftState.CAPS_LOCK -> palette.onAccent
        }
      IconKeyCap(
        icon =
          if (state.shiftState == ShiftState.CAPS_LOCK) Icons.Rounded.Upload
          else Icons.Rounded.KeyboardArrowUp,
        contentDescription = stringResource(R.string.cd_shift),
        onClick = onShiftTap,
        onLongClick = onShiftLongPress,
        modifier = Modifier.weight(1.25f),
        backgroundColor = shiftBg,
        iconTint = shiftTint,
        borderColor =
          if (state.shiftState != ShiftState.OFF) palette.accent
          else keyBorderFor(theme, effectPhase, hasRgbBorder, 0f),
        borderWidth = borderWidth,
        lipDepth = lipDepth,
        cornerRadius = cornerRadius,
        height = compactHeight,
        showActiveDot = state.shiftState == ShiftState.CAPS_LOCK,
        animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
        testTag = "key_shift",
      )

      val row3Count = WijesekaraLayout.row3.size.coerceAtLeast(1)
      WijesekaraLayout.row3.forEachIndexed { idx, wKey ->
        KeyCap(
          label = wKey.label(isShifted),
          subtitle = if (state.showSecondaryLabels && !state.simplifiedAppearance) wKey.secondaryLabel(isShifted) else null,
          onClick = { onWijesekaraKey(wKey) },
          onLongClick =
            if (state.longPressSecondaryEnabled) {
              { onPunctuation(wKey.output(!isShifted)) }
            } else null,
          modifier = Modifier.weight(1f),
          borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, (idx + 1f) / (row3Count + 2f)),
          borderWidth = borderWidth,
          lipDepth = lipDepth,
          cornerRadius = cornerRadius,
          height = compactHeight,
          fontSize = if (state.largeKeyLabels) 20.sp else 17.sp,
          animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
          testTag = "wkey_${wKey.id}",
        )
      }

      RepeatableIconKeyCap(
        icon = Icons.AutoMirrored.Rounded.Backspace,
        contentDescription = stringResource(R.string.cd_backspace),
        onTrigger = onBackspace,
        modifier = Modifier.weight(1.25f),
        borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 1f),
        borderWidth = borderWidth,
        lipDepth = lipDepth,
        cornerRadius = cornerRadius,
        height = compactHeight,
        longPressDelayMs = state.longPressDurationMs.toLong(),
        animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
        testTag = "key_backspace",
      )
    }

    // Bottom row
    BottomActionRow(
      state = state,
      theme = theme,
      effectPhase = effectPhase,
      hasRgbBorder = hasRgbBorder,
      cornerRadius = cornerRadius,
      borderWidth = borderWidth,
      lipDepth = lipDepth,
      keyHeight = compactHeight,
      keyGap = keyGap,
      onOpenSymbols = onOpenSymbols,
      onPunctuation = onPunctuation,
      onSwitchIme = onSwitchIme,
      onOpenEmoji = onOpenEmoji,
      onSpace = onSpace,
      onEnter = onEnter,
    )
  }
}

@Composable
private fun LettersLayout(
  state: KeyboardUiState,
  theme: KeyboardThemeConfig,
  effectPhase: Float,
  hasRgbBorder: Boolean,
  cornerRadius: Dp,
  borderWidth: Dp,
  lipDepth: Dp,
  keyHeight: Dp,
  rowGap: Dp,
  keyGap: Dp,
  onCharacter: (String) -> Unit,
  onPunctuation: (String) -> Unit,
  onSpace: () -> Unit,
  onBackspace: () -> Unit,
  onEnter: () -> Unit,
  onShiftTap: () -> Unit,
  onShiftLongPress: () -> Unit,
  onOpenSymbols: () -> Unit,
  onOpenEmoji: () -> Unit,
  onSwitchIme: () -> Unit,
) {
  val palette = YakaThemeTokens.palette

  Column(
    modifier = Modifier.fillMaxWidth().padding(start = 5.dp, end = 5.dp, top = 8.dp, bottom = 10.dp),
    verticalArrangement = Arrangement.spacedBy(rowGap),
  ) {
    // Optional dedicated Number Row
    if (state.showNumberRow) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").forEachIndexed { idx, digit ->
          KeyCap(
            label = digit,
            onClick = { onPunctuation(digit) },
            modifier = Modifier.weight(1f),
            borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, idx / 10f),
            borderWidth = borderWidth,
            lipDepth = lipDepth,
            cornerRadius = cornerRadius,
            height = (keyHeight - 10.dp).coerceAtLeast(34.dp),
            fontSize = if (state.largeKeyLabels) 18.sp else 15.sp,
            animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
            testTag = "numrow_$digit",
          )
        }
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
      val rowCount = KeyboardData.letterRow1.size.coerceAtLeast(1)
      KeyboardData.letterRow1.forEachIndexed { idx, letter ->
        val display = if (state.isUppercase) letter.uppercase() else letter
        val digit = ((idx + 1) % 10).toString()
        KeyCap(
          label = display,
          subtitle = if (!state.showNumberRow && state.showSecondaryLabels && !state.simplifiedAppearance) digit else null,
          onClick = { onCharacter(letter) },
          onLongClick =
            if (state.longPressSecondaryEnabled) {
              { onPunctuation(digit) }
            } else null,
          modifier = Modifier.weight(1f),
          borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, idx.toFloat() / rowCount),
          borderWidth = borderWidth,
          lipDepth = lipDepth,
          cornerRadius = cornerRadius,
          height = keyHeight,
          fontSize = if (state.largeKeyLabels) 24.sp else 21.sp,
          animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
          testTag = "key_$letter",
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(keyGap),
    ) {
      val rowCount = KeyboardData.letterRow2.size.coerceAtLeast(1)
      KeyboardData.letterRow2.forEachIndexed { idx, letter ->
        val display = if (state.isUppercase) letter.uppercase() else letter
        KeyCap(
          label = display,
          onClick = { onCharacter(letter) },
          modifier = Modifier.weight(1f),
          borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, idx.toFloat() / rowCount),
          borderWidth = borderWidth,
          lipDepth = lipDepth,
          cornerRadius = cornerRadius,
          height = keyHeight,
          fontSize = if (state.largeKeyLabels) 24.sp else 21.sp,
          animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
          testTag = "key_$letter",
        )
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
      val shiftBg =
        when (state.shiftState) {
          ShiftState.OFF -> palette.keyCapFunction
          ShiftState.SHIFTED -> palette.accentContainer
          ShiftState.CAPS_LOCK -> palette.accent
        }
      val shiftTint =
        when (state.shiftState) {
          ShiftState.OFF -> palette.textPrimary
          ShiftState.SHIFTED -> palette.accent
          ShiftState.CAPS_LOCK -> palette.onAccent
        }
      val shiftLip =
        when (state.shiftState) {
          ShiftState.OFF -> palette.keyCapLipFunction
          ShiftState.SHIFTED -> palette.keyCapLipAccent.copy(alpha = 0.55f)
          ShiftState.CAPS_LOCK -> palette.keyCapLipAccent
        }
      IconKeyCap(
        icon =
          if (state.shiftState == ShiftState.CAPS_LOCK) Icons.Rounded.Upload
          else Icons.Rounded.KeyboardArrowUp,
        contentDescription = stringResource(R.string.cd_shift),
        onClick = onShiftTap,
        onLongClick = onShiftLongPress,
        modifier = Modifier.weight(1.45f),
        backgroundColor = shiftBg,
        lipColor = shiftLip,
        iconTint = shiftTint,
        borderColor =
          if (state.shiftState != ShiftState.OFF) palette.accent
          else keyBorderFor(theme, effectPhase, hasRgbBorder, 0f),
        borderWidth = borderWidth,
        lipDepth = lipDepth,
        cornerRadius = cornerRadius,
        height = keyHeight,
        iconSize = 23.dp,
        showActiveDot = state.shiftState == ShiftState.CAPS_LOCK,
        activeDotColor = palette.onAccent,
        animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
        testTag = "key_shift",
      )

      val row3Count = KeyboardData.letterRow3.size.coerceAtLeast(1)
      KeyboardData.letterRow3.forEachIndexed { idx, letter ->
        val display = if (state.isUppercase) letter.uppercase() else letter
        KeyCap(
          label = display,
          onClick = { onCharacter(letter) },
          modifier = Modifier.weight(1f),
          borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, (idx + 1f) / (row3Count + 2f)),
          borderWidth = borderWidth,
          lipDepth = lipDepth,
          cornerRadius = cornerRadius,
          height = keyHeight,
          fontSize = if (state.largeKeyLabels) 24.sp else 21.sp,
          animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
          testTag = "key_$letter",
        )
      }

      RepeatableIconKeyCap(
        icon = Icons.AutoMirrored.Rounded.Backspace,
        contentDescription = stringResource(R.string.cd_backspace),
        onTrigger = onBackspace,
        modifier = Modifier.weight(1.45f),
        borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 1f),
        borderWidth = borderWidth,
        lipDepth = lipDepth,
        cornerRadius = cornerRadius,
        height = keyHeight,
        longPressDelayMs = state.longPressDurationMs.toLong(),
        animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
        testTag = "key_backspace",
      )
    }

    BottomActionRow(
      state = state,
      theme = theme,
      effectPhase = effectPhase,
      hasRgbBorder = hasRgbBorder,
      cornerRadius = cornerRadius,
      borderWidth = borderWidth,
      lipDepth = lipDepth,
      keyHeight = keyHeight,
      keyGap = keyGap,
      onOpenSymbols = onOpenSymbols,
      onPunctuation = onPunctuation,
      onSwitchIme = onSwitchIme,
      onOpenEmoji = onOpenEmoji,
      onSpace = onSpace,
      onEnter = onEnter,
    )
  }
}

@Composable
private fun BottomActionRow(
  state: KeyboardUiState,
  theme: KeyboardThemeConfig,
  effectPhase: Float,
  hasRgbBorder: Boolean,
  cornerRadius: Dp,
  borderWidth: Dp,
  lipDepth: Dp,
  keyHeight: Dp,
  keyGap: Dp,
  onOpenSymbols: () -> Unit,
  onPunctuation: (String) -> Unit,
  onSwitchIme: () -> Unit,
  onOpenEmoji: () -> Unit,
  onSpace: () -> Unit,
  onEnter: () -> Unit,
) {
  val palette = YakaThemeTokens.palette
  val isSinhalaMode = state.inputMode != KeyboardInputMode.ENGLISH && state.fieldMode == InputFieldMode.TEXT
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(keyGap),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    KeyCap(
      label = "?123",
      onClick = onOpenSymbols,
      modifier = Modifier.weight(1.38f),
      backgroundColor = palette.keyCapFunction,
      lipColor = palette.keyCapLipFunction,
      borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 0.05f),
      borderWidth = borderWidth,
      lipDepth = lipDepth,
      cornerRadius = cornerRadius,
      height = keyHeight,
      fontSize = 13.sp,
      fontWeight = FontWeight.SemiBold,
      animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
      testTag = "key_symbols",
    )

    KeyCap(
      label = if (state.fieldMode == InputFieldMode.EMAIL) "@" else ",",
      onClick = {
        if (state.fieldMode == InputFieldMode.EMAIL) onPunctuation("@") else onPunctuation(",")
      },
      modifier = Modifier.weight(0.95f),
      backgroundColor = palette.keyCapFunction,
      lipColor = palette.keyCapLipFunction,
      borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 0.18f),
      borderWidth = borderWidth,
      lipDepth = lipDepth,
      cornerRadius = cornerRadius,
      height = keyHeight,
      fontSize = 18.sp,
      animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
    )

    if (state.hasNextInputMethod) {
      IconKeyCap(
        icon = Icons.Rounded.Language,
        contentDescription = stringResource(R.string.cd_next_keyboard),
        onClick = onSwitchIme,
        modifier = Modifier.weight(0.95f),
        borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 0.28f),
        borderWidth = borderWidth,
        lipDepth = lipDepth,
        cornerRadius = cornerRadius,
        height = keyHeight,
        iconSize = 19.dp,
        animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
      )
    }

    if (state.showEmojiShortcut) {
      IconKeyCap(
        icon = Icons.Rounded.SentimentSatisfiedAlt,
        contentDescription = stringResource(R.string.cd_emoji),
        onClick = onOpenEmoji,
        modifier = Modifier.weight(0.95f),
        borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 0.36f),
        borderWidth = borderWidth,
        lipDepth = lipDepth,
        cornerRadius = cornerRadius,
        height = keyHeight,
        iconSize = 20.dp,
        animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
        testTag = "key_emoji",
      )
    }

    val spaceWeight =
      when {
        state.hasNextInputMethod && state.showEmojiShortcut -> 3.1f
        state.hasNextInputMethod || state.showEmojiShortcut -> 4.05f
        else -> 5.0f
      }
    val spaceBorder =
      when {
        hasRgbBorder -> keyBorderFor(theme, effectPhase, true, 0.55f)
        isSinhalaMode && theme.spacebarShowAccentBorder -> palette.accent.copy(alpha = 0.45f)
        else -> palette.keyCapBorder
      }
    KeyCap(
      label = if (state.fieldMode == InputFieldMode.TEXT) state.inputMode.spacebarLabel else "English",
      onClick = onSpace,
      modifier = Modifier.weight(spaceWeight),
      backgroundColor = palette.keySpacebarBg,
      textColor = if (isSinhalaMode) palette.textPrimary else palette.textSecondary,
      borderColor = spaceBorder,
      borderWidth = borderWidth,
      lipDepth = lipDepth,
      cornerRadius = cornerRadius,
      height = keyHeight,
      fontSize = 12.sp,
      fontWeight = FontWeight.Medium,
      showHomingBar = true,
      homingBarColor = if (isSinhalaMode) palette.accent else palette.textTertiary.copy(alpha = 0.45f),
      animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
      testTag = "key_space",
      accessibilityLabel = "Space",
    )

    KeyCap(
      label = ".",
      onClick = { onPunctuation(".") },
      modifier = Modifier.weight(0.95f),
      backgroundColor = palette.keyCapFunction,
      lipColor = palette.keyCapLipFunction,
      borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 0.82f),
      borderWidth = borderWidth,
      lipDepth = lipDepth,
      cornerRadius = cornerRadius,
      height = keyHeight,
      fontSize = 20.sp,
      animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
      testTag = "key_period",
    )

    EnterKeyCap(
      enterAction = state.enterAction,
      onClick = onEnter,
      height = keyHeight,
      cornerRadius = cornerRadius,
      borderWidth = borderWidth,
      lipDepth = lipDepth,
      animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
      modifier = Modifier.weight(1.42f),
    )
  }
}

@Composable
private fun SymbolsLayout(
  state: KeyboardUiState,
  theme: KeyboardThemeConfig,
  effectPhase: Float,
  hasRgbBorder: Boolean,
  cornerRadius: Dp,
  borderWidth: Dp,
  lipDepth: Dp,
  keyHeight: Dp,
  rowGap: Dp,
  keyGap: Dp,
  row1: List<String>,
  row2: List<String>,
  row3: List<String>,
  altToggleLabel: String,
  onAltToggle: () -> Unit,
  onOpenLetters: () -> Unit,
  onCharacter: (String) -> Unit,
  onPunctuation: (String) -> Unit,
  onSpace: () -> Unit,
  onBackspace: () -> Unit,
  onEnter: () -> Unit,
  onSwitchIme: () -> Unit,
) {
  val palette = YakaThemeTokens.palette

  Column(
    modifier = Modifier.fillMaxWidth().padding(start = 5.dp, end = 5.dp, top = 8.dp, bottom = 10.dp),
    verticalArrangement = Arrangement.spacedBy(rowGap),
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
      val rowCount = row1.size.coerceAtLeast(1)
      row1.forEachIndexed { idx, sym ->
        KeyCap(
          label = sym,
          onClick = { onCharacter(sym) },
          modifier = Modifier.weight(1f),
          borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, idx.toFloat() / rowCount),
          borderWidth = borderWidth,
          lipDepth = lipDepth,
          cornerRadius = cornerRadius,
          height = keyHeight,
          fontSize = if (state.largeKeyLabels) 21.sp else 18.sp,
          animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
        )
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
      val rowCount = row2.size.coerceAtLeast(1)
      row2.forEachIndexed { idx, sym ->
        KeyCap(
          label = sym,
          onClick = { onCharacter(sym) },
          modifier = Modifier.weight(1f),
          borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, idx.toFloat() / rowCount),
          borderWidth = borderWidth,
          lipDepth = lipDepth,
          cornerRadius = cornerRadius,
          height = keyHeight,
          fontSize = if (state.largeKeyLabels) 21.sp else 18.sp,
          animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
        )
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
      KeyCap(
        label = altToggleLabel,
        onClick = onAltToggle,
        modifier = Modifier.weight(1.45f),
        backgroundColor = palette.keyCapFunction,
        lipColor = palette.keyCapLipFunction,
        borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 0f),
        borderWidth = borderWidth,
        lipDepth = lipDepth,
        cornerRadius = cornerRadius,
        height = keyHeight,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
      )
      val row3Count = row3.size.coerceAtLeast(1)
      row3.forEachIndexed { idx, sym ->
        KeyCap(
          label = sym,
          onClick = { onCharacter(sym) },
          modifier = Modifier.weight(1f),
          borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, (idx + 1f) / (row3Count + 2f)),
          borderWidth = borderWidth,
          lipDepth = lipDepth,
          cornerRadius = cornerRadius,
          height = keyHeight,
          fontSize = if (state.largeKeyLabels) 21.sp else 18.sp,
          animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
        )
      }
      RepeatableIconKeyCap(
        icon = Icons.AutoMirrored.Rounded.Backspace,
        contentDescription = stringResource(R.string.cd_backspace),
        onTrigger = onBackspace,
        borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 1f),
        borderWidth = borderWidth,
        lipDepth = lipDepth,
        cornerRadius = cornerRadius,
        height = keyHeight,
        longPressDelayMs = state.longPressDurationMs.toLong(),
        animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
        modifier = Modifier.weight(1.45f),
      )
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
      KeyCap(
        label = state.inputMode.shortLabel,
        onClick = onOpenLetters,
        modifier = Modifier.weight(1.45f),
        backgroundColor = palette.accentContainer,
        lipColor = palette.keyCapLipAccent.copy(alpha = 0.55f),
        textColor = palette.onAccentContainer,
        borderColor = palette.accent.copy(alpha = 0.6f),
        borderWidth = borderWidth,
        lipDepth = lipDepth,
        cornerRadius = cornerRadius,
        height = keyHeight,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
      )
      KeyCap(
        label = ",",
        onClick = { onPunctuation(",") },
        modifier = Modifier.weight(1f),
        backgroundColor = palette.keyCapFunction,
        lipColor = palette.keyCapLipFunction,
        borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 0.2f),
        borderWidth = borderWidth,
        lipDepth = lipDepth,
        cornerRadius = cornerRadius,
        height = keyHeight,
        fontSize = 18.sp,
        animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
      )
      if (state.hasNextInputMethod) {
        IconKeyCap(
          icon = Icons.Rounded.Language,
          contentDescription = stringResource(R.string.cd_next_keyboard),
          onClick = onSwitchIme,
          modifier = Modifier.weight(1f),
          borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 0.3f),
          borderWidth = borderWidth,
          lipDepth = lipDepth,
          cornerRadius = cornerRadius,
          height = keyHeight,
          iconSize = 19.dp,
          animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
        )
      }
      IconKeyCap(
        icon = Icons.Rounded.SpaceBar,
        contentDescription = "Space",
        onClick = onSpace,
        modifier = Modifier.weight(if (state.hasNextInputMethod) 3.4f else 4.4f),
        backgroundColor = palette.keySpacebarBg,
        lipColor = palette.keyCapLip,
        iconTint = palette.textSecondary,
        borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 0.55f),
        borderWidth = borderWidth,
        lipDepth = lipDepth,
        cornerRadius = cornerRadius,
        height = keyHeight,
        animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
      )
      KeyCap(
        label = ".",
        onClick = { onPunctuation(".") },
        modifier = Modifier.weight(1f),
        backgroundColor = palette.keyCapFunction,
        lipColor = palette.keyCapLipFunction,
        borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 0.82f),
        borderWidth = borderWidth,
        lipDepth = lipDepth,
        cornerRadius = cornerRadius,
        height = keyHeight,
        fontSize = 20.sp,
        animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
      )
      EnterKeyCap(
        enterAction = state.enterAction,
        onClick = onEnter,
        height = keyHeight,
        cornerRadius = cornerRadius,
        borderWidth = borderWidth,
        lipDepth = lipDepth,
        animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
        modifier = Modifier.weight(1.45f),
      )
    }
  }
}

@Composable
private fun NumericPadLayout(
  isPhone: Boolean,
  isPin: Boolean,
  enterAction: EnterAction,
  theme: KeyboardThemeConfig,
  effectPhase: Float,
  hasRgbBorder: Boolean,
  cornerRadius: Dp,
  borderWidth: Dp,
  lipDepth: Dp,
  animateEffects: Boolean,
  longPressDelayMs: Long,
  onCharacter: (String) -> Unit,
  onBackspace: () -> Unit,
  onEnter: () -> Unit,
) {
  val palette = YakaThemeTokens.palette

  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      listOf("1", "2", "3").forEachIndexed { idx, d ->
        KeyCap(
          label = d,
          onClick = { onCharacter(d) },
          modifier = Modifier.weight(1f),
          borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, idx / 3f),
          borderWidth = borderWidth,
          lipDepth = lipDepth,
          cornerRadius = cornerRadius,
          height = 52.dp,
          fontSize = 22.sp,
          animateEffects = animateEffects,
        )
      }
      if (isPin) {
        Spacer(modifier = Modifier.weight(0.8f))
      } else {
        KeyCap(
          label = if (isPhone) "+" else "-",
          onClick = { onCharacter(if (isPhone) "+" else "-") },
          modifier = Modifier.weight(0.8f),
          backgroundColor = palette.keyCapFunction,
          lipColor = palette.keyCapLipFunction,
          borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 0.95f),
          borderWidth = borderWidth,
          lipDepth = lipDepth,
          cornerRadius = cornerRadius,
          height = 52.dp,
          animateEffects = animateEffects,
        )
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      listOf("4", "5", "6").forEachIndexed { idx, d ->
        KeyCap(
          label = d,
          onClick = { onCharacter(d) },
          modifier = Modifier.weight(1f),
          borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, idx / 3f),
          borderWidth = borderWidth,
          lipDepth = lipDepth,
          cornerRadius = cornerRadius,
          height = 52.dp,
          fontSize = 22.sp,
          animateEffects = animateEffects,
        )
      }
      if (isPin) {
        Spacer(modifier = Modifier.weight(0.8f))
      } else {
        KeyCap(
          label = if (isPhone) "*" else ",",
          onClick = { onCharacter(if (isPhone) "*" else ",") },
          modifier = Modifier.weight(0.8f),
          backgroundColor = palette.keyCapFunction,
          lipColor = palette.keyCapLipFunction,
          borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 0.95f),
          borderWidth = borderWidth,
          lipDepth = lipDepth,
          cornerRadius = cornerRadius,
          height = 52.dp,
          animateEffects = animateEffects,
        )
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      listOf("7", "8", "9").forEachIndexed { idx, d ->
        KeyCap(
          label = d,
          onClick = { onCharacter(d) },
          modifier = Modifier.weight(1f),
          borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, idx / 3f),
          borderWidth = borderWidth,
          lipDepth = lipDepth,
          cornerRadius = cornerRadius,
          height = 52.dp,
          fontSize = 22.sp,
          animateEffects = animateEffects,
        )
      }
      RepeatableIconKeyCap(
        icon = Icons.AutoMirrored.Rounded.Backspace,
        contentDescription = stringResource(R.string.cd_backspace),
        onTrigger = onBackspace,
        modifier = Modifier.weight(0.8f),
        borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 0.95f),
        borderWidth = borderWidth,
        lipDepth = lipDepth,
        cornerRadius = cornerRadius,
        height = 52.dp,
        longPressDelayMs = longPressDelayMs,
        animateEffects = animateEffects,
      )
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      if (isPin) {
        Spacer(modifier = Modifier.weight(1f))
      } else {
        KeyCap(
          label = if (isPhone) "#" else ".",
          onClick = { onCharacter(if (isPhone) "#" else ".") },
          modifier = Modifier.weight(1f),
          backgroundColor = palette.keyCapFunction,
          lipColor = palette.keyCapLipFunction,
          borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 0.1f),
          borderWidth = borderWidth,
          lipDepth = lipDepth,
          cornerRadius = cornerRadius,
          height = 52.dp,
          animateEffects = animateEffects,
        )
      }
      KeyCap(
        label = "0",
        onClick = { onCharacter("0") },
        modifier = Modifier.weight(1f),
        borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 0.45f),
        borderWidth = borderWidth,
        lipDepth = lipDepth,
        cornerRadius = cornerRadius,
        height = 52.dp,
        fontSize = 22.sp,
        animateEffects = animateEffects,
      )
      if (isPin) {
        Spacer(modifier = Modifier.weight(1f))
      } else {
        KeyCap(
          label = "␣",
          onClick = { onCharacter(" ") },
          modifier = Modifier.weight(1f),
          backgroundColor = palette.keyCapFunction,
          lipColor = palette.keyCapLipFunction,
          borderColor = keyBorderFor(theme, effectPhase, hasRgbBorder, 0.72f),
          borderWidth = borderWidth,
          lipDepth = lipDepth,
          cornerRadius = cornerRadius,
          height = 52.dp,
          animateEffects = animateEffects,
        )
      }
      EnterKeyCap(
        enterAction = enterAction,
        onClick = onEnter,
        modifier = Modifier.weight(0.8f),
        height = 52.dp,
        cornerRadius = cornerRadius,
        borderWidth = borderWidth,
        lipDepth = lipDepth,
        animateEffects = animateEffects,
      )
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun EmojiPickerLayout(
  state: KeyboardUiState,
  onSelectCategory: (Int) -> Unit,
  onSearchChange: (String) -> Unit,
  onEmojiSelected: (String) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onBackToLetters: () -> Unit,
  onBackspace: () -> Unit,
) {
  val palette = YakaThemeTokens.palette
  val tabs =
    listOf(
      -3 to "🕒",
      -2 to "🔥",
      -1 to "★",
    ) + KeyboardData.emojiCategories.mapIndexed { idx, cat -> idx to cat.icon }

  val displayedEmojis =
    when {
      state.emojiSearchQuery.isNotBlank() -> KeyboardData.searchEmojis(state.emojiSearchQuery)
      state.emojiCategoryIndex == -3 -> state.emojiHistory.recent
      state.emojiCategoryIndex == -2 -> state.emojiHistory.frequent
      state.emojiCategoryIndex == -1 -> state.emojiHistory.favorites
      else ->
        KeyboardData.emojiCategories.getOrElse(state.emojiCategoryIndex) {
          KeyboardData.emojiCategories.first()
        }.emojis
    }

  val tabLabel =
    when {
      state.emojiSearchQuery.isNotBlank() -> "Tag: ${state.emojiSearchQuery}"
      state.emojiCategoryIndex == -3 -> "Recent"
      state.emojiCategoryIndex == -2 -> "Frequent"
      state.emojiCategoryIndex == -1 -> "Favorites (long-press emoji)"
      else -> KeyboardData.emojiCategories.getOrNull(state.emojiCategoryIndex)?.label ?: "Emojis"
    }

  Column(modifier = Modifier.fillMaxWidth().height(250.dp).padding(horizontal = 6.dp, vertical = 6.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).height(40.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      tabs.forEach { (id, icon) ->
        val selected = state.emojiSearchQuery.isBlank() && state.emojiCategoryIndex == id
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(width = 38.dp, height = 34.dp)
              .clip(RoundedCornerShape(9.dp))
              .background(if (selected) palette.accentContainer else Color.Transparent)
              .border(
                width = if (selected) 0.75.dp else 0.dp,
                color = if (selected) palette.accent.copy(alpha = 0.6f) else Color.Transparent,
                shape = RoundedCornerShape(9.dp),
              )
              .clickable { onSelectCategory(id) },
          contentAlignment = Alignment.Center,
        ) {
          Text(text = icon, fontSize = 16.sp)
        }
      }
    }

    // Quick keyword search chips (avoids nested IME focus conflict)
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 3.dp),
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      listOf("smile", "love", "lk", "animal", "food", "travel", "sport", "party", "object", "symbol", "flag").forEach { tag ->
        val active = state.emojiSearchQuery == tag
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(8.dp))
              .background(if (active) palette.accent else palette.keyCapFunction)
              .clickable { onSearchChange(if (active) "" else tag) }
              .padding(horizontal = 9.dp, vertical = 3.dp)
        ) {
          Text(
            text = tag,
            color = if (active) palette.onAccent else palette.textSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
          )
        }
      }
    }

    if (displayedEmojis.isEmpty()) {
      Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
        Text(
          text = "No emojis here yet. Long-press any emoji to favorite it.",
          color = palette.textSecondary,
          fontSize = 12.sp,
        )
      }
    } else {
      LazyVerticalGrid(
        columns = GridCells.Fixed(8),
        modifier = Modifier.fillMaxWidth().weight(1f),
        contentPadding = PaddingValues(vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        items(displayedEmojis) { emoji ->
          val isFav = emoji in state.emojiHistory.favorites
          Box(
            modifier =
              Modifier.height(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (isFav) palette.accentContainer.copy(alpha = 0.5f) else Color.Transparent)
                .combinedClickable(
                  onClick = { onEmojiSelected(emoji) },
                  onLongClick = { onToggleFavorite(emoji) },
                ),
            contentAlignment = Alignment.Center,
          ) {
            Text(text = emoji, fontSize = 22.sp)
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(3.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      KeyCap(
        label = state.inputMode.shortLabel,
        onClick = onBackToLetters,
        backgroundColor = palette.accentContainer,
        lipColor = palette.keyCapLipAccent.copy(alpha = 0.55f),
        textColor = palette.onAccentContainer,
        borderColor = palette.accent.copy(alpha = 0.6f),
        height = 42.dp,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
        modifier = Modifier.size(width = 66.dp, height = 42.dp),
      )

      Text(text = tabLabel, color = palette.textSecondary, fontSize = 11.sp, maxLines = 1)

      RepeatableIconKeyCap(
        icon = Icons.AutoMirrored.Rounded.Backspace,
        contentDescription = stringResource(R.string.cd_backspace),
        onTrigger = onBackspace,
        height = 42.dp,
        longPressDelayMs = state.longPressDurationMs.toLong(),
        animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
        modifier = Modifier.size(width = 64.dp, height = 42.dp),
      )
    }
  }
}
