package com.example.ime

import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import com.example.settings.KeyboardLanguage
import com.example.settings.KeyboardSettings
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

  override fun getTextBeforeCursor(n: Int): CharSequence? =
    provider()?.getTextBeforeCursor(n, 0)

  override fun deleteSurroundingText(beforeLength: Int, afterLength: Int) {
    provider()?.deleteSurroundingText(beforeLength, afterLength)
  }

  override fun sendDeleteKeyEvent() {
    val ic = provider() ?: return
    ic.sendKeyEvent(
      android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_DEL)
    )
    ic.sendKeyEvent(
      android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_DEL)
    )
  }

  override fun performEditorAction(imeAction: Int): Boolean =
    provider()?.performEditorAction(imeAction) ?: false

  override fun sendEnterKeyEvent() {
    val ic = provider() ?: return
    ic.sendKeyEvent(
      android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER)
    )
    ic.sendKeyEvent(
      android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_ENTER)
    )
  }
}

/**
 * Core keyboard state machine managing field detection, Sinhala Singlish composing &
 * transliteration, Unicode-safe backspace, punctuation committing, shift, and layouts.
 * Never logs or persists user-typed content.
 */
class KeyboardController(
  private val target: TextInputTarget,
  private val onSwitchIme: () -> Unit = {},
) {

  private val _state = MutableStateFlow(KeyboardUiState())
  val state: StateFlow<KeyboardUiState> = _state.asStateFlow()

  private var currentImeActionId: Int = EditorInfo.IME_ACTION_NONE

  fun updateSettings(settings: KeyboardSettings) {
    _state.update { current ->
      val updatedLang =
        if (current.fieldMode == InputFieldMode.TEXT && current.composingRaw.isEmpty()) {
          current.language
        } else {
          current.language
        }
      current.copy(
        preferredLanguage = settings.defaultLanguage,
        hapticFeedbackEnabled = settings.hapticFeedbackEnabled,
        language = updatedLang,
      )
    }
  }

  fun setHasNextInputMethod(hasNext: Boolean) {
    _state.update { it.copy(hasNextInputMethod = hasNext) }
  }

  fun onStartInput(editorInfo: EditorInfo?) {
    val mode = detectFieldMode(editorInfo?.inputType ?: InputType.TYPE_CLASS_TEXT)
    val enterAction = detectEnterAction(editorInfo)
    val initialLang =
      when (mode) {
        InputFieldMode.TEXT -> _state.value.preferredLanguage
        InputFieldMode.PASSWORD,
        InputFieldMode.EMAIL,
        InputFieldMode.URL,
        InputFieldMode.NUMBER,
        InputFieldMode.PHONE -> KeyboardLanguage.ENGLISH
      }
    _state.update {
      it.copy(
        fieldMode = mode,
        language = initialLang,
        layout = KeyboardLayout.LETTERS,
        shiftState = ShiftState.OFF,
        enterAction = enterAction,
        composingRaw = "",
        suggestions = emptyList(),
      )
    }
  }

  fun onFinishInput() {
    // Discard any transient composing state immediately on input finish for privacy.
    _state.update { it.copy(composingRaw = "", suggestions = emptyList()) }
  }

  fun onCharacterKey(rawChar: String) {
    val current = _state.value

    if (current.layout == KeyboardLayout.LETTERS && current.isTransliterationActive && isAsciiLetter(rawChar)) {
      val nextRaw = current.composingRaw + rawChar
      val candidates = SinhalaTransliterator.getCandidates(nextRaw)
      val preview = candidates.firstOrNull() ?: nextRaw
      _state.update {
        it.copy(
          composingRaw = nextRaw,
          suggestions = candidates,
          shiftState = if (it.shiftState == ShiftState.SHIFTED) ShiftState.OFF else it.shiftState,
        )
      }
      target.setComposingText(preview, 1)
      return
    }

    // Non-letter or non-transliteration mode: commit any active Sinhala word first.
    if (current.composingRaw.isNotEmpty()) {
      commitActiveComposing()
    }

    val output =
      if (current.layout == KeyboardLayout.LETTERS && current.isUppercase && rawChar.length == 1) {
        rawChar.uppercase()
      } else {
        rawChar
      }
    target.commitText(output, 1)

    if (current.shiftState == ShiftState.SHIFTED) {
      _state.update { it.copy(shiftState = ShiftState.OFF) }
    }
  }

  fun onShortcutSnippet(snippet: String) {
    if (_state.value.composingRaw.isNotEmpty()) {
      commitActiveComposing()
    }
    target.commitText(snippet, 1)
  }

  fun onPunctuationKey(punctuation: String) {
    if (_state.value.composingRaw.isNotEmpty()) {
      commitActiveComposing()
    }
    target.commitText(punctuation, 1)
  }

  fun onSpace() {
    val current = _state.value
    if (current.composingRaw.isNotEmpty()) {
      val wordToCommit = current.primarySuggestion ?: current.composingRaw
      _state.update { it.copy(composingRaw = "", suggestions = emptyList()) }
      target.commitText("$wordToCommit ", 1)
    } else {
      target.commitText(" ", 1)
    }
  }

  fun onSelectSuggestion(candidate: String) {
    if (_state.value.composingRaw.isEmpty()) return
    _state.update { it.copy(composingRaw = "", suggestions = emptyList()) }
    target.commitText("$candidate ", 1)
  }

  fun onBackspace() {
    val current = _state.value
    if (current.composingRaw.isNotEmpty()) {
      val nextRaw = current.composingRaw.dropLast(1)
      if (nextRaw.isEmpty()) {
        _state.update { it.copy(composingRaw = "", suggestions = emptyList()) }
        target.setComposingText("", 1)
        target.finishComposingText()
      } else {
        val candidates = SinhalaTransliterator.getCandidates(nextRaw)
        val preview = candidates.firstOrNull() ?: nextRaw
        _state.update { it.copy(composingRaw = nextRaw, suggestions = candidates) }
        target.setComposingText(preview, 1)
      }
      return
    }

    // Unicode-aware deletion for committed Sinhala combining sequences & emojis
    val before = target.getTextBeforeCursor(16)
    if (!before.isNullOrEmpty()) {
      val deleteLen = UnicodeGraphemeHelper.lengthOfLastGraphemeCluster(before)
      target.deleteSurroundingText(deleteLen, 0)
    } else {
      target.sendDeleteKeyEvent()
    }
  }

  fun onEnter() {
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

  fun onToggleLanguage() {
    val current = _state.value
    if (current.fieldMode == InputFieldMode.PASSWORD ||
      current.fieldMode == InputFieldMode.NUMBER ||
      current.fieldMode == InputFieldMode.PHONE
    ) {
      return
    }
    if (current.composingRaw.isNotEmpty()) {
      commitActiveComposing()
    }
    val nextLang =
      if (current.language == KeyboardLanguage.SINHALA) {
        KeyboardLanguage.ENGLISH
      } else {
        KeyboardLanguage.SINHALA
      }
    _state.update {
      it.copy(
        language = nextLang,
        layout = KeyboardLayout.LETTERS,
        composingRaw = "",
        suggestions = emptyList(),
      )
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
    if (_state.value.composingRaw.isNotEmpty()) {
      commitActiveComposing()
    }
    _state.update { it.copy(layout = layout) }
  }

  fun onSelectEmojiCategory(index: Int) {
    _state.update { it.copy(emojiCategoryIndex = index) }
  }

  fun onEmojiSelected(emoji: String) {
    if (_state.value.composingRaw.isNotEmpty()) {
      commitActiveComposing()
    }
    target.commitText(emoji, 1)
  }

  fun onSwitchToNextIme() {
    if (_state.value.composingRaw.isNotEmpty()) {
      commitActiveComposing()
    }
    onSwitchIme()
  }

  private fun commitActiveComposing() {
    val current = _state.value
    if (current.composingRaw.isEmpty()) return
    val text = current.primarySuggestion ?: current.composingRaw
    _state.update { it.copy(composingRaw = "", suggestions = emptyList()) }
    target.commitText(text, 1)
  }

  private fun isAsciiLetter(s: String): Boolean =
    s.length == 1 && (s[0] in 'a'..'z' || s[0] in 'A'..'Z')

  private fun detectEnterAction(editorInfo: EditorInfo?): EnterAction {
    if (editorInfo == null) {
      currentImeActionId = EditorInfo.IME_ACTION_NONE
      return EnterAction.ENTER
    }
    val action = editorInfo.imeOptions and EditorInfo.IME_MASK_ACTION
    val noEnterAction = (editorInfo.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
    if (noEnterAction) {
      currentImeActionId = EditorInfo.IME_ACTION_NONE
      return EnterAction.ENTER
    }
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
    fun detectFieldMode(inputType: Int): InputFieldMode {
      val cls = inputType and InputType.TYPE_MASK_CLASS
      val variation = inputType and InputType.TYPE_MASK_VARIATION
      return when (cls) {
        InputType.TYPE_CLASS_NUMBER,
        InputType.TYPE_CLASS_DATETIME -> {
          if (variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD) {
            InputFieldMode.PASSWORD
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
