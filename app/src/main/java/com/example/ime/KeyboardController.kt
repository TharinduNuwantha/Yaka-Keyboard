package com.example.ime

import android.graphics.Bitmap
import android.text.InputType
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import com.example.settings.KeyboardInputMode
import com.example.settings.KeyboardSettings
import com.example.themes.KeyboardThemeConfig
import com.example.tools.CalculatorEngine
import com.example.tools.ClipboardItem
import com.example.tools.EmojiHistoryState
import com.example.tools.LaunchableApp
import com.example.tools.QuickTextManager
import com.example.tools.TextShortcut
import com.example.tools.VoiceTypingState
import com.example.transliteration.SinhalaTransliterator
import com.example.transliteration.UnicodeGraphemeHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Minimal abstraction over Android InputConnection so keyboard logic is fully unit-testable. */
interface TextInputTarget {
  fun commitText(text: CharSequence, newCursorPosition: Int = 1)

  fun setComposingText(text: CharSequence, newCursorPosition: Int = 1)

  fun finishComposingText()

  fun getSelectedText(): CharSequence?

  fun getTextBeforeCursor(n: Int): CharSequence?

  fun deleteSurroundingText(beforeLength: Int, afterLength: Int)

  fun sendDeleteKeyEvent()

  fun performEditorAction(imeAction: Int): Boolean

  fun sendEnterKeyEvent()
}

class InputConnectionTarget(private val provider: () -> InputConnection?) : TextInputTarget {
  override fun commitText(text: CharSequence, newCursorPosition: Int) {
    provider()?.commitText(text, newCursorPosition)
  }

  override fun setComposingText(text: CharSequence, newCursorPosition: Int) {
    provider()?.setComposingText(text, newCursorPosition)
  }

  override fun finishComposingText() {
    provider()?.finishComposingText()
  }

  override fun getSelectedText(): CharSequence? = provider()?.getSelectedText(0)

  override fun getTextBeforeCursor(n: Int): CharSequence? = provider()?.getTextBeforeCursor(n, 0)

  override fun deleteSurroundingText(beforeLength: Int, afterLength: Int) {
    provider()?.deleteSurroundingText(beforeLength, afterLength)
  }

  override fun sendDeleteKeyEvent() {
    val ic = provider() ?: return
    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL))
    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL))
  }

  override fun performEditorAction(imeAction: Int): Boolean =
    provider()?.performEditorAction(imeAction) ?: false

  override fun sendEnterKeyEvent() {
    val ic = provider() ?: return
    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
  }
}

/**
 * Core keyboard state machine managing smart field detection, Sinhala Phonetic, Sinhala
 * Wijesekara, English QWERTY, double-space period, auto-capitalization, quick text expansion,
 * calculator state, clipboard drawer, emoji history, voice, and Unicode-safe backspace.
 * Never logs or persists user-typed content or passwords.
 */
class KeyboardController(
  private val target: TextInputTarget,
  private val onSwitchIme: () -> Unit = {},
  private val onHideKeyboard: () -> Unit = {},
  private val onEmojiUsed: (String) -> Unit = {},
  private val onInputModePersisted: (KeyboardInputMode) -> Unit = {},
) {

  private val _state = MutableStateFlow(KeyboardUiState())
  val state: StateFlow<KeyboardUiState> = _state.asStateFlow()

  private var currentImeActionId: Int = EditorInfo.IME_ACTION_NONE
  private var lastSpaceTapMs: Long = 0L
  private var lastWordBufferForEnglishShortcuts: String = ""
  private var stylishReplaceBeforeLength: Int = 0
  private var stylishFromComposing: Boolean = false

  fun updateSettings(settings: KeyboardSettings) {
    _state.update { current ->
      val startupMode = settings.effectiveStartupInputMode
      val shouldSyncActiveMode =
        current.fieldMode == InputFieldMode.TEXT &&
          current.composingRaw.isEmpty() &&
          current.preferredInputMode != startupMode
      current.copy(
        preferredInputMode = startupMode,
        rememberLastLayout = settings.rememberLastLayout,
        inputMode = if (shouldSyncActiveMode) startupMode else current.inputMode,
        hapticFeedbackEnabled = settings.hapticFeedbackEnabled,
        vibrationIntensity = settings.vibrationIntensity,
        keypressSoundEnabled = settings.keypressSoundEnabled,
        keypressEffectsEnabled = settings.keypressEffectsEnabled,
        longPressDurationMs = settings.longPressDurationMs,
        doubleSpacePeriodEnabled = settings.doubleSpacePeriodEnabled,
        showSuggestionBar = settings.showSuggestionBar,
        showToolbar = settings.showToolbar,
        showNumberRow = settings.showNumberRow,
        showSecondaryLabels = settings.showSecondaryLabels,
        longPressSecondaryEnabled = settings.longPressSecondaryEnabled,
        showVoiceShortcut = settings.showVoiceShortcut,
        showEmojiShortcut = settings.showEmojiShortcut,
        showCalculatorShortcut = settings.showCalculatorShortcut,
        autoCapitalizationEnabled = settings.autoCapitalizationEnabled,
        heightPreset = settings.heightPreset,
        customHeightOffsetDp = settings.customHeightOffsetDp,
        largeKeyLabels = settings.largeKeyLabels,
        highContrastMode = settings.highContrastMode,
        simplifiedAppearance = settings.simplifiedAppearance,
        themeMode = settings.themeMode,
      )
    }
  }

  fun updateShortcuts(shortcuts: List<TextShortcut>) {
    _state.update { current ->
      val activeQuery =
        current.composingRaw.ifEmpty { lastWordBufferForEnglishShortcuts }
      val matches =
        if (current.isSecureField) emptyList()
        else QuickTextManager.findMatches(shortcuts, activeQuery)
      current.copy(allShortcuts = shortcuts, shortcutSuggestions = matches)
    }
  }

  fun updateClipboardItems(items: List<ClipboardItem>) {
    _state.update { it.copy(clipboardItems = items) }
  }

  fun setClipboardStatusMessage(message: String?) {
    _state.update { it.copy(clipboardStatusMessage = message) }
  }

  fun updateClipboardSearch(query: String) {
    _state.update { it.copy(clipboardSearchQuery = query) }
  }

  fun updateEmojiHistory(history: EmojiHistoryState) {
    _state.update { it.copy(emojiHistory = history) }
  }

  fun updateEmojiSearch(query: String) {
    _state.update { it.copy(emojiSearchQuery = query) }
  }

  fun updateLaunchableApps(apps: List<LaunchableApp>) {
    _state.update { it.copy(launchableApps = apps) }
  }

  fun updateAppSearch(query: String) {
    _state.update { it.copy(appSearchQuery = query) }
  }

  fun updateVoiceState(voiceState: VoiceTypingState) {
    _state.update { it.copy(voiceState = voiceState) }
  }

  fun setHasNextInputMethod(hasNext: Boolean) {
    _state.update { it.copy(hasNextInputMethod = hasNext) }
  }

  /** Applies a new keyboard theme strictly visually — never alters language, composing text, or layout. */
  fun updateTheme(theme: KeyboardThemeConfig, backgroundBitmap: Bitmap? = _state.value.backgroundBitmap) {
    _state.update { it.copy(activeTheme = theme, backgroundBitmap = backgroundBitmap) }
  }

  /** Controls whether RGB/Live animations are permitted to run (stopped immediately when hidden). */
  fun setKeyboardVisible(visible: Boolean) {
    _state.update { it.copy(isKeyboardVisible = visible) }
  }

  fun onStartInput(editorInfo: EditorInfo?, restarting: Boolean = false) {
    val inputType = editorInfo?.inputType ?: InputType.TYPE_CLASS_TEXT
    val mode = detectFieldMode(inputType)
    val enterAction = detectEnterAction(editorInfo)

    if (restarting && mode == _state.value.fieldMode && _state.value.composingRaw.isNotEmpty()) {
      _state.update { it.copy(enterAction = enterAction) }
      return
    }

    lastSpaceTapMs = 0L
    lastWordBufferForEnglishShortcuts = ""
    stylishReplaceBeforeLength = 0
    stylishFromComposing = false
    val initialMode = KeyboardLayoutManager.resolveInitialMode(mode, _state.value.preferredInputMode)
    val autoShift = shouldAutoCapitalize(mode, initialMode)
    _state.update {
      it.copy(
        fieldMode = mode,
        inputMode = initialMode,
        layout = KeyboardLayout.LETTERS,
        activePanel = KeyboardPanel.NONE,
        shiftState = if (autoShift) ShiftState.SHIFTED else ShiftState.OFF,
        enterAction = enterAction,
        composingRaw = "",
        suggestions = emptyList(),
        shortcutSuggestions = emptyList(),
        clipboardSearchQuery = "",
        clipboardStatusMessage = null,
        emojiSearchQuery = "",
        appSearchQuery = "",
      )
    }
  }

  /** Clears stale composing state if the user moves the cursor outside the composing span. */
  fun onSelectionChanged(
    newSelStart: Int,
    newSelEnd: Int,
    candidatesStart: Int,
    candidatesEnd: Int,
  ) {
    if (_state.value.composingRaw.isEmpty()) return
    val cursorLeftComposingSpan =
      candidatesStart == -1 ||
        candidatesEnd == -1 ||
        newSelStart < candidatesStart ||
        newSelEnd > candidatesEnd ||
        newSelStart != newSelEnd
    if (cursorLeftComposingSpan) {
      _state.update {
        it.copy(composingRaw = "", suggestions = emptyList(), shortcutSuggestions = emptyList())
      }
    }
  }

  fun onFinishInput() {
    lastSpaceTapMs = 0L
    lastWordBufferForEnglishShortcuts = ""
    stylishReplaceBeforeLength = 0
    stylishFromComposing = false
    _state.update {
      it.copy(
        composingRaw = "",
        suggestions = emptyList(),
        shortcutSuggestions = emptyList(),
        activePanel = KeyboardPanel.NONE,
      )
    }
  }

  fun onCharacterKey(rawChar: String) {
    lastSpaceTapMs = 0L
    stylishReplaceBeforeLength = 0
    stylishFromComposing = false
    val current = _state.value

    if (
      current.layout == KeyboardLayout.LETTERS &&
        current.isTransliterationActive &&
        isAsciiLetter(rawChar)
    ) {
      if (current.composingRaw.length >= MAX_COMPOSING_LENGTH) {
        commitActiveComposing()
      }
      val baseRaw = _state.value.composingRaw
      val nextRaw = baseRaw + rawChar
      val candidates = SinhalaTransliterator.getCandidates(nextRaw)
      val shortcutMatches = QuickTextManager.findMatches(current.allShortcuts, nextRaw)
      val preview = candidates.firstOrNull() ?: nextRaw
      _state.update {
        it.copy(
          composingRaw = nextRaw,
          suggestions = candidates,
          shortcutSuggestions = shortcutMatches,
          shiftState = if (it.shiftState == ShiftState.SHIFTED) ShiftState.OFF else it.shiftState,
        )
      }
      target.setComposingText(preview, 1)
      return
    }

    if (current.composingRaw.isNotEmpty()) {
      commitActiveComposing()
    }

    val output =
      if (
        current.layout == KeyboardLayout.LETTERS &&
          current.inputMode == KeyboardInputMode.ENGLISH &&
          current.isUppercase &&
          rawChar.length == 1
      ) {
        rawChar.uppercase()
      } else {
        rawChar
      }
    target.commitText(output, 1)

    if (!current.isSecureField && isAsciiLetter(rawChar)) {
      lastWordBufferForEnglishShortcuts = (lastWordBufferForEnglishShortcuts + rawChar).takeLast(24)
      val matches = QuickTextManager.findMatches(current.allShortcuts, lastWordBufferForEnglishShortcuts)
      _state.update {
        it.copy(
          shortcutSuggestions = matches,
          shiftState = if (it.shiftState == ShiftState.SHIFTED) ShiftState.OFF else it.shiftState,
        )
      }
    } else {
      lastWordBufferForEnglishShortcuts = ""
      _state.update {
        it.copy(
          shortcutSuggestions = emptyList(),
          shiftState = if (it.shiftState == ShiftState.SHIFTED) ShiftState.OFF else it.shiftState,
        )
      }
    }
  }

  /** Commits a direct Unicode string from the Sinhala Wijesekara layout. */
  fun onWijesekaraKey(key: WijesekaraKey) {
    lastSpaceTapMs = 0L
    stylishReplaceBeforeLength = 0
    stylishFromComposing = false
    val current = _state.value
    if (current.isSecureField) return
    val text = key.output(current.isUppercase)
    target.commitText(text, 1)
    if (current.shiftState == ShiftState.SHIFTED) {
      _state.update { it.copy(shiftState = ShiftState.OFF) }
    }
  }

  fun onShortcutSnippet(snippet: String) {
    lastSpaceTapMs = 0L
    lastWordBufferForEnglishShortcuts = ""
    if (_state.value.composingRaw.isNotEmpty()) {
      commitActiveComposing()
    }
    target.commitText(snippet, 1)
    _state.update { it.copy(shortcutSuggestions = emptyList()) }
  }

  /** Replaces the active quick-text trigger word (or composing buffer) with the expanded phrase. */
  fun onExpandQuickText(shortcut: TextShortcut) {
    lastSpaceTapMs = 0L
    val current = _state.value
    if (current.composingRaw.isNotEmpty()) {
      _state.update {
        it.copy(composingRaw = "", suggestions = emptyList(), shortcutSuggestions = emptyList())
      }
      target.commitText(shortcut.expansion, 1)
    } else if (lastWordBufferForEnglishShortcuts.equals(shortcut.trigger, ignoreCase = true)) {
      target.deleteSurroundingText(lastWordBufferForEnglishShortcuts.length, 0)
      target.commitText(shortcut.expansion, 1)
      _state.update { it.copy(shortcutSuggestions = emptyList()) }
    } else {
      target.commitText(shortcut.expansion, 1)
      _state.update { it.copy(shortcutSuggestions = emptyList()) }
    }
    lastWordBufferForEnglishShortcuts = ""
  }

  fun onInsertPlainText(text: String, closePanel: Boolean = false) {
    if (text.isEmpty()) return
    lastSpaceTapMs = 0L
    lastWordBufferForEnglishShortcuts = ""
    if (_state.value.composingRaw.isNotEmpty()) {
      commitActiveComposing()
    }
    target.commitText(text, 1)
    if (closePanel) {
      _state.update { it.copy(activePanel = KeyboardPanel.NONE) }
    }
  }

  fun onPunctuationKey(punctuation: String) {
    lastSpaceTapMs = 0L
    lastWordBufferForEnglishShortcuts = ""
    stylishReplaceBeforeLength = 0
    stylishFromComposing = false
    if (_state.value.composingRaw.isNotEmpty()) {
      commitActiveComposing()
    }
    target.commitText(punctuation, 1)
    _state.update { it.copy(shortcutSuggestions = emptyList()) }
  }

  fun onSpace(nowMs: Long = System.currentTimeMillis()) {
    val current = _state.value
    lastWordBufferForEnglishShortcuts = ""
    stylishReplaceBeforeLength = 0
    stylishFromComposing = false
    if (current.composingRaw.isNotEmpty()) {
      val wordToCommit = current.primarySuggestion ?: current.composingRaw
      _state.update {
        it.copy(composingRaw = "", suggestions = emptyList(), shortcutSuggestions = emptyList())
      }
      target.commitText("$wordToCommit ", 1)
      lastSpaceTapMs = nowMs
      return
    }

    // Optional double-space period in normal English/Wijesekara typing
    if (
      current.doubleSpacePeriodEnabled &&
        !current.isSecureField &&
        current.fieldMode == InputFieldMode.TEXT &&
        nowMs - lastSpaceTapMs in 1L..420L
    ) {
      val before = target.getTextBeforeCursor(2)
      if (before != null && before.endsWith(" ") && (before.length < 2 || before[before.length - 2] !in " .!?")) {
        target.deleteSurroundingText(1, 0)
        target.commitText(". ", 1)
        lastSpaceTapMs = 0L
        if (shouldAutoCapitalize(current.fieldMode, current.inputMode)) {
          _state.update { it.copy(shiftState = ShiftState.SHIFTED, shortcutSuggestions = emptyList()) }
        } else {
          _state.update { it.copy(shortcutSuggestions = emptyList()) }
        }
        return
      }
    }

    target.commitText(" ", 1)
    lastSpaceTapMs = nowMs
    _state.update { it.copy(shortcutSuggestions = emptyList()) }
  }

  fun onSelectSuggestion(candidate: String) {
    lastSpaceTapMs = 0L
    lastWordBufferForEnglishShortcuts = ""
    if (_state.value.composingRaw.isEmpty()) return
    _state.update {
      it.copy(composingRaw = "", suggestions = emptyList(), shortcutSuggestions = emptyList())
    }
    target.commitText("$candidate ", 1)
  }

  fun onBackspace() {
    lastSpaceTapMs = 0L
    stylishReplaceBeforeLength = 0
    stylishFromComposing = false
    val current = _state.value
    if (current.composingRaw.isNotEmpty()) {
      val nextRaw = current.composingRaw.dropLast(1)
      if (nextRaw.isEmpty()) {
        _state.update {
          it.copy(
            composingRaw = "",
            suggestions = emptyList(),
            shortcutSuggestions = emptyList(),
            shiftState = ShiftState.OFF,
          )
        }
        target.setComposingText("", 1)
        target.finishComposingText()
      } else {
        val candidates = SinhalaTransliterator.getCandidates(nextRaw)
        val shortcutMatches = QuickTextManager.findMatches(current.allShortcuts, nextRaw)
        val preview = candidates.firstOrNull() ?: nextRaw
        _state.update {
          it.copy(
            composingRaw = nextRaw,
            suggestions = candidates,
            shortcutSuggestions = shortcutMatches,
          )
        }
        target.setComposingText(preview, 1)
      }
      return
    }

    if (lastWordBufferForEnglishShortcuts.isNotEmpty()) {
      lastWordBufferForEnglishShortcuts = lastWordBufferForEnglishShortcuts.dropLast(1)
      val matches = QuickTextManager.findMatches(current.allShortcuts, lastWordBufferForEnglishShortcuts)
      _state.update { it.copy(shortcutSuggestions = matches) }
    }

    val selected = target.getSelectedText()
    if (!selected.isNullOrEmpty()) {
      target.commitText("", 1)
      return
    }

    val before = target.getTextBeforeCursor(32)
    if (!before.isNullOrEmpty()) {
      val deleteLen = UnicodeGraphemeHelper.lengthOfLastGraphemeCluster(before)
      target.deleteSurroundingText(deleteLen, 0)
    } else {
      target.sendDeleteKeyEvent()
    }
  }

  fun onEnter() {
    lastSpaceTapMs = 0L
    lastWordBufferForEnglishShortcuts = ""
    stylishReplaceBeforeLength = 0
    stylishFromComposing = false
    if (_state.value.composingRaw.isNotEmpty()) {
      commitActiveComposing()
    }
    val action = _state.value.enterAction
    if (action != EnterAction.ENTER && currentImeActionId != EditorInfo.IME_ACTION_NONE) {
      val handled = target.performEditorAction(currentImeActionId)
      if (!handled) {
        target.sendEnterKeyEvent()
      }
    } else {
      target.commitText("\n", 1)
    }
  }

  /** Instant toggle between Sinhala and English (keeps legacy behavior compatible for tests). */
  fun onToggleLanguage() {
    val current = _state.value
    if (current.isSecureField || current.isNumericPad) return
    val nextMode =
      KeyboardLayoutManager.toggleSinhalaEnglish(current.inputMode, current.preferredInputMode)
    onSelectInputMode(nextMode)
  }

  /** Cycles cleanly through Sinhala Phonetic -> Sinhala Wijesekara -> English. */
  fun onCycleInputMode() {
    val current = _state.value
    if (current.isSecureField || current.isNumericPad) return
    onSelectInputMode(KeyboardLayoutManager.nextMode(current.inputMode))
  }

  fun onSystemSubtypeChanged(mode: KeyboardInputMode) {
    val current = _state.value
    if (current.isSecureField || current.isNumericPad || current.inputMode == mode) return
    onSelectInputMode(mode)
  }

  fun onSelectInputMode(mode: KeyboardInputMode) {
    val current = _state.value
    if (current.isSecureField || current.isNumericPad) return
    if (current.composingRaw.isNotEmpty()) {
      commitActiveComposing()
    }
    lastWordBufferForEnglishShortcuts = ""
    stylishReplaceBeforeLength = 0
    stylishFromComposing = false
    _state.update {
      it.copy(
        inputMode = mode,
        preferredInputMode = if (it.rememberLastLayout) mode else it.preferredInputMode,
        layout = KeyboardLayout.LETTERS,
        activePanel = KeyboardPanel.NONE,
        shiftState = ShiftState.OFF,
        composingRaw = "",
        suggestions = emptyList(),
        shortcutSuggestions = emptyList(),
      )
    }
    if (current.rememberLastLayout) {
      onInputModePersisted(mode)
    }
  }

  fun onShiftTap() {
    _state.update {
      val next =
        when (it.shiftState) {
          ShiftState.OFF -> ShiftState.SHIFTED
          ShiftState.SHIFTED -> ShiftState.OFF
          ShiftState.CAPS_LOCK -> ShiftState.OFF
        }
      it.copy(shiftState = next)
    }
  }

  fun onShiftLongPress() {
    _state.update {
      val next = if (it.shiftState == ShiftState.CAPS_LOCK) ShiftState.OFF else ShiftState.CAPS_LOCK
      it.copy(shiftState = next)
    }
  }

  fun onSetLayout(layout: KeyboardLayout) {
    stylishReplaceBeforeLength = 0
    stylishFromComposing = false
    if (_state.value.composingRaw.isNotEmpty()) {
      commitActiveComposing()
    }
    _state.update { it.copy(layout = layout, activePanel = KeyboardPanel.NONE) }
  }

  fun onSetPanel(panel: KeyboardPanel) {
    val current = _state.value
    if (current.isSecureField && (panel == KeyboardPanel.CLIPBOARD || panel == KeyboardPanel.VOICE || panel == KeyboardPanel.STYLISH_TEXT)) {
      return
    }
    val next = if (current.activePanel == panel) KeyboardPanel.NONE else panel
    val candidateWord =
      if (next == KeyboardPanel.STYLISH_TEXT) {
        val selected = target.getSelectedText()?.toString()?.trim().orEmpty()
        val beforeWord =
          target.getTextBeforeCursor(32)?.toString()
            ?.substringAfterLast(' ')
            ?.substringAfterLast('\n')
            .orEmpty()
        when {
          selected.isNotEmpty() -> {
            stylishReplaceBeforeLength = 0
            stylishFromComposing = false
            selected
          }
          current.composingRaw.isNotEmpty() -> {
            stylishReplaceBeforeLength = 0
            stylishFromComposing = true
            current.composingRaw
          }
          beforeWord.isNotBlank() && beforeWord.any { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' } -> {
            stylishReplaceBeforeLength = beforeWord.length
            stylishFromComposing = false
            beforeWord
          }
          else -> {
            stylishReplaceBeforeLength = 0
            stylishFromComposing = false
            current.stylishSourceWord.ifBlank { "Yaka" }
          }
        }
      } else {
        stylishReplaceBeforeLength = 0
        stylishFromComposing = false
        current.stylishSourceWord
      }

    if (current.composingRaw.isNotEmpty() && next != KeyboardPanel.NONE && next != KeyboardPanel.STYLISH_TEXT) {
      commitActiveComposing()
    }
    _state.update {
      it.copy(
        activePanel = next,
        layout = if (next != KeyboardPanel.NONE) KeyboardLayout.LETTERS else it.layout,
        clipboardStatusMessage = null,
        stylishSourceWord = candidateWord,
      )
    }
  }

  /** Inserts a decorated Unicode string, cleanly replacing the captured word or composing span. */
  fun onInsertStyledText(styledText: String) {
    if (styledText.isEmpty() || _state.value.isSecureField) return
    val replaceLen = stylishReplaceBeforeLength
    val fromComposing = stylishFromComposing
    stylishReplaceBeforeLength = 0
    stylishFromComposing = false
    lastSpaceTapMs = 0L
    lastWordBufferForEnglishShortcuts = ""
    if (fromComposing) {
      _state.update {
        it.copy(
          composingRaw = "",
          suggestions = emptyList(),
          shortcutSuggestions = emptyList(),
          activePanel = KeyboardPanel.NONE,
        )
      }
      target.commitText(styledText, 1)
    } else {
      if (replaceLen > 0) {
        target.deleteSurroundingText(replaceLen, 0)
      }
      onInsertPlainText(styledText, closePanel = true)
    }
  }

  // ---- Built-in safe Calculator actions ----
  fun onCalculatorKey(token: String) {
    val current = _state.value
    val expr =
      when (token) {
        "C" -> ""
        "DEL" -> current.calculatorExpression.dropLast(1)
        "=" -> {
          when (val eval = CalculatorEngine.evaluate(current.calculatorExpression)) {
            is CalculatorEngine.EvalResult.Success -> eval.formatted
            is CalculatorEngine.EvalResult.Error -> {
              _state.update { it.copy(calculatorError = eval.message, calculatorPreview = null) }
              return
            }
          }
        }
        else -> (current.calculatorExpression + token).take(60)
      }
    val preview = CalculatorEngine.evaluatePreview(expr)
    _state.update {
      it.copy(calculatorExpression = expr, calculatorPreview = preview, calculatorError = null)
    }
  }

  fun onInsertCalculatorResult() {
    val current = _state.value
    val valueToInsert = current.calculatorPreview ?: current.calculatorExpression.trim()
    if (valueToInsert.isEmpty()) return
    onInsertPlainText(valueToInsert, closePanel = false)
  }

  fun onSelectEmojiCategory(index: Int) {
    _state.update { it.copy(emojiCategoryIndex = index, emojiSearchQuery = "") }
  }

  fun onEmojiSelected(emoji: String) {
    if (_state.value.composingRaw.isNotEmpty()) {
      commitActiveComposing()
    }
    target.commitText(emoji, 1)
    onEmojiUsed(emoji)
    _state.update { it.copy(layout = KeyboardLayout.LETTERS, emojiSearchQuery = "") }
  }

  fun onSwitchToNextIme() {
    if (_state.value.composingRaw.isNotEmpty()) {
      commitActiveComposing()
    }
    onSwitchIme()
  }

  fun onDismissKeyboard() {
    if (_state.value.composingRaw.isNotEmpty()) {
      commitActiveComposing()
    }
    onHideKeyboard()
  }

  private fun commitActiveComposing() {
    val current = _state.value
    if (current.composingRaw.isEmpty()) return
    val text = current.primarySuggestion ?: current.composingRaw
    _state.update {
      it.copy(composingRaw = "", suggestions = emptyList(), shortcutSuggestions = emptyList())
    }
    target.commitText(text, 1)
  }

  private fun shouldAutoCapitalize(fieldMode: InputFieldMode, inputMode: KeyboardInputMode): Boolean {
    if (!_state.value.autoCapitalizationEnabled) return false
    if (fieldMode != InputFieldMode.TEXT || inputMode != KeyboardInputMode.ENGLISH) return false
    val before = target.getTextBeforeCursor(4)
    return before.isNullOrEmpty() || before.trimEnd().let { it.isEmpty() || it.last() in ".!?\n" }
  }

  private fun isAsciiLetter(s: String): Boolean =
    s.length == 1 && (s[0] in 'a'..'z' || s[0] in 'A'..'Z')

  private fun detectEnterAction(editorInfo: EditorInfo?): EnterAction {
    if (editorInfo == null) {
      currentImeActionId = EditorInfo.IME_ACTION_NONE
      return EnterAction.ENTER
    }
    val isMultiLine = (editorInfo.inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
    val noEnterAction = (editorInfo.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
    if (isMultiLine || noEnterAction) {
      currentImeActionId = EditorInfo.IME_ACTION_NONE
      return EnterAction.ENTER
    }
    val action = editorInfo.imeOptions and EditorInfo.IME_MASK_ACTION
    return when (action) {
      EditorInfo.IME_ACTION_SEARCH -> {
        currentImeActionId = action
        EnterAction.SEARCH
      }
      EditorInfo.IME_ACTION_SEND -> {
        currentImeActionId = action
        EnterAction.SEND
      }
      EditorInfo.IME_ACTION_GO -> {
        currentImeActionId = action
        EnterAction.GO
      }
      EditorInfo.IME_ACTION_NEXT -> {
        currentImeActionId = action
        EnterAction.NEXT
      }
      EditorInfo.IME_ACTION_DONE -> {
        currentImeActionId = action
        EnterAction.DONE
      }
      else -> {
        currentImeActionId = EditorInfo.IME_ACTION_NONE
        EnterAction.ENTER
      }
    }
  }

  companion object {
    private const val MAX_COMPOSING_LENGTH = 64

    fun detectFieldMode(inputType: Int): InputFieldMode {
      val cls = inputType and InputType.TYPE_MASK_CLASS
      val variation = inputType and InputType.TYPE_MASK_VARIATION
      return when (cls) {
        InputType.TYPE_CLASS_NUMBER,
        InputType.TYPE_CLASS_DATETIME -> {
          if (variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD) {
            InputFieldMode.NUMBER_PASSWORD
          } else {
            InputFieldMode.NUMBER
          }
        }
        InputType.TYPE_CLASS_PHONE -> InputFieldMode.PHONE
        InputType.TYPE_CLASS_TEXT -> {
          when (variation) {
            InputType.TYPE_TEXT_VARIATION_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD -> InputFieldMode.PASSWORD
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
            InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS -> InputFieldMode.EMAIL
            InputType.TYPE_TEXT_VARIATION_URI -> InputFieldMode.URL
            else -> InputFieldMode.TEXT
          }
        }
        else -> InputFieldMode.TEXT
      }
    }
  }
}
