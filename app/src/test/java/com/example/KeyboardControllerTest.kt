package com.example

import android.text.InputType
import android.view.inputmethod.EditorInfo
import com.example.ime.EnterAction
import com.example.ime.InputFieldMode
import com.example.ime.KeyboardController
import com.example.ime.KeyboardLayout
import com.example.ime.KeyboardPanel
import com.example.ime.ShiftState
import com.example.ime.TextInputTarget
import com.example.ime.WijesekaraLayout
import com.example.settings.KeyboardInputMode
import com.example.settings.KeyboardLanguage
import com.example.settings.KeyboardSettings
import com.example.settings.ThemeMode
import com.example.tools.TextShortcut
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class FakeTextInputTarget : TextInputTarget {
  val committed = StringBuilder()
  var composing: String = ""
  var selectedText: String? = null
  var lastActionPerformed: Int? = null
  var deleteKeySentCount = 0

  override fun commitText(text: CharSequence, newCursorPosition: Int) {
    composing = ""
    if (selectedText != null) {
      selectedText = null
    }
    committed.append(text)
  }

  override fun setComposingText(text: CharSequence, newCursorPosition: Int) {
    composing = text.toString()
  }

  override fun finishComposingText() {
    committed.append(composing)
    composing = ""
  }

  override fun getSelectedText(): CharSequence? = selectedText

  override fun getTextBeforeCursor(n: Int): CharSequence? {
    val start = (committed.length - n).coerceAtLeast(0)
    return committed.substring(start)
  }

  override fun deleteSurroundingText(beforeLength: Int, afterLength: Int) {
    val end = committed.length
    val start = (end - beforeLength).coerceAtLeast(0)
    committed.delete(start, end)
  }

  override fun sendDeleteKeyEvent() {
    deleteKeySentCount++
  }

  override fun performEditorAction(imeAction: Int): Boolean {
    lastActionPerformed = imeAction
    return true
  }

  override fun sendEnterKeyEvent() {
    committed.append("\n")
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KeyboardControllerTest {

  private fun editorInfo(inputType: Int, imeOptions: Int = EditorInfo.IME_ACTION_NONE): EditorInfo =
    EditorInfo().apply {
      this.inputType = inputType
      this.imeOptions = imeOptions
    }

  @Test
  fun sinhalaComposingAndSpaceCommitWork() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(editorInfo(InputType.TYPE_CLASS_TEXT))

    "mama".forEach { controller.onCharacterKey(it.toString()) }
    assertEquals("mama", controller.state.value.composingRaw)
    assertEquals("මම", target.composing)

    controller.onSpace()
    assertEquals("", controller.state.value.composingRaw)
    assertEquals("මම ", target.committed.toString())
  }

  @Test
  fun punctuationCommitsCurrentSinhalaWordFirst() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(editorInfo(InputType.TYPE_CLASS_TEXT))

    "kohomada".forEach { controller.onCharacterKey(it.toString()) }
    controller.onPunctuationKey("?")
    assertEquals("කොහොමද?", target.committed.toString())
    assertEquals("", controller.state.value.composingRaw)
  }

  @Test
  fun suggestionSelectionCommitsChosenCandidate() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(editorInfo(InputType.TYPE_CLASS_TEXT))

    "mama".forEach { controller.onCharacterKey(it.toString()) }
    controller.onSelectSuggestion("මාමා")
    assertEquals("මාමා ", target.committed.toString())
  }

  @Test
  fun backspaceDeletesSelectedTextOrUnicodeCluster() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(editorInfo(InputType.TYPE_CLASS_TEXT))

    // Deleting highlighted selection clears selection without eating preceding chars
    target.committed.append("hello")
    target.selectedText = "world"
    controller.onBackspace()
    assertEquals(null, target.selectedText)
    assertEquals("hello", target.committed.toString())

    // Deleting committed Sinhala cluster removes full base+pillama syllable
    controller.onToggleLanguage()
    target.committed.clear()
    target.committed.append("මගේ")
    controller.onBackspace()
    assertEquals("ම", target.committed.toString())
  }

  @Test
  fun selectionJumpClearsStaleComposingBuffer() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(editorInfo(InputType.TYPE_CLASS_TEXT))

    "mama".forEach { controller.onCharacterKey(it.toString()) }
    assertEquals("mama", controller.state.value.composingRaw)

    // User taps elsewhere in editor (outside composing span 0..2)
    controller.onSelectionChanged(newSelStart = 5, newSelEnd = 5, candidatesStart = 0, candidatesEnd = 2)
    assertEquals("", controller.state.value.composingRaw)
    assertTrue(controller.state.value.suggestions.isEmpty())
  }

  @Test
  fun passwordAndNumberPasswordDisableTransliteration() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(
      editorInfo(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
    )
    assertEquals(InputFieldMode.PASSWORD, controller.state.value.fieldMode)
    assertTrue(controller.state.value.isSecureField)
    assertFalse(controller.state.value.isTransliterationActive)

    controller.onToggleLanguage()
    assertEquals(KeyboardLanguage.ENGLISH, controller.state.value.language)
    "mama".forEach { controller.onCharacterKey(it.toString()) }
    assertEquals("mama", target.committed.toString())

    controller.onStartInput(
      editorInfo(InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD)
    )
    assertEquals(InputFieldMode.NUMBER_PASSWORD, controller.state.value.fieldMode)
    assertTrue(controller.state.value.isNumericPad)
    assertTrue(controller.state.value.isSecureField)
  }

  @Test
  fun multilineFieldUsesNewlineEnterAndThemeSyncs() {
    val target = FakeTextInputTarget()
    var hideCalled = false
    val controller = KeyboardController(target, onHideKeyboard = { hideCalled = true })

    controller.updateSettings(
      KeyboardSettings(
        defaultLanguage = KeyboardLanguage.ENGLISH,
        hapticFeedbackEnabled = false,
        themeMode = ThemeMode.LIGHT,
      )
    )
    assertEquals(ThemeMode.LIGHT, controller.state.value.themeMode)
    assertEquals(KeyboardLanguage.ENGLISH, controller.state.value.language)

    controller.onStartInput(
      editorInfo(
        InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE,
        EditorInfo.IME_ACTION_SEND,
      )
    )
    assertEquals(EnterAction.ENTER, controller.state.value.enterAction)
    controller.onEnter()
    assertEquals("\n", target.committed.toString())

    controller.onDismissKeyboard()
    assertTrue(hideCalled)
  }

  @Test
  fun smartFieldModesAndShiftWork() {
    assertEquals(
      InputFieldMode.EMAIL,
      KeyboardController.detectFieldMode(
        InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
      ),
    )
    assertEquals(
      InputFieldMode.URL,
      KeyboardController.detectFieldMode(
        InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
      ),
    )
    assertEquals(
      InputFieldMode.NUMBER,
      KeyboardController.detectFieldMode(InputType.TYPE_CLASS_NUMBER),
    )
    assertEquals(
      InputFieldMode.PHONE,
      KeyboardController.detectFieldMode(InputType.TYPE_CLASS_PHONE),
    )

    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(
      editorInfo(
        InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
        EditorInfo.IME_ACTION_SEND,
      )
    )
    controller.onShiftTap()
    assertEquals(ShiftState.SHIFTED, controller.state.value.shiftState)
    controller.onCharacterKey("y")
    controller.onCharacterKey("k")
    assertEquals("Yk", target.committed.toString())
    assertEquals(ShiftState.OFF, controller.state.value.shiftState)
    controller.onEnter()
    assertEquals(EditorInfo.IME_ACTION_SEND, target.lastActionPerformed)
  }

  @Test
  fun continuousSentencesAndMixedLanguageNeverReconvertCommittedText() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(editorInfo(InputType.TYPE_CLASS_TEXT))

    // Type "mama gedara yanawa"
    listOf("mama", "gedara", "yanawa").forEach { word ->
      word.forEach { controller.onCharacterKey(it.toString()) }
      controller.onSpace()
    }
    assertEquals("මම ගෙදර යනවා ", target.committed.toString())

    // Switch to English without losing previously committed Sinhala text
    controller.onToggleLanguage()
    "Colombo".forEach { controller.onCharacterKey(it.toString()) }
    controller.onSpace()
    assertEquals("මම ගෙදර යනවා Colombo ", target.committed.toString())

    // Switch back to Sinhala and finish with punctuation
    controller.onToggleLanguage()
    "hodai".forEach { controller.onCharacterKey(it.toString()) }
    controller.onPunctuationKey("!")
    assertEquals("මම ගෙදර යනවා Colombo හොඳයි!", target.committed.toString())
  }

  @Test
  fun clearingSingleComposingLetterDoesNotDeleteCommittedText() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(editorInfo(InputType.TYPE_CLASS_TEXT))

    "mama".forEach { controller.onCharacterKey(it.toString()) }
    controller.onSpace()
    assertEquals("මම ", target.committed.toString())

    controller.onCharacterKey("k")
    assertEquals("k", controller.state.value.composingRaw)
    controller.onBackspace()
    assertEquals("", controller.state.value.composingRaw)
    assertEquals("මම ", target.committed.toString())
  }

  @Test
  fun longComposingBufferAutoCommitsSafely() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(editorInfo(InputType.TYPE_CLASS_TEXT))

    repeat(70) { controller.onCharacterKey("a") }
    assertTrue(controller.state.value.composingRaw.length < 64)
    assertTrue(target.committed.isNotEmpty())
  }

  @Test
  fun threeModeCyclingSwitchesPhoneticWijesekaraAndEnglish() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(editorInfo(InputType.TYPE_CLASS_TEXT))

    assertEquals(KeyboardInputMode.SINHALA_PHONETIC, controller.state.value.inputMode)
    controller.onCycleInputMode()
    assertEquals(KeyboardInputMode.SINHALA_WIJESEKARA, controller.state.value.inputMode)
    controller.onCycleInputMode()
    assertEquals(KeyboardInputMode.ENGLISH, controller.state.value.inputMode)
    controller.onCycleInputMode()
    assertEquals(KeyboardInputMode.SINHALA_PHONETIC, controller.state.value.inputMode)
  }

  @Test
  fun wijesekaraCommitsDirectUnicodeAndIsBlockedInSecureFields() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(editorInfo(InputType.TYPE_CLASS_TEXT))
    controller.onSelectInputMode(KeyboardInputMode.SINHALA_WIJESEKARA)

    val kaKey = WijesekaraLayout.row2.first { it.id == "l" }
    val halKey = WijesekaraLayout.row2.first { it.id == "a" }
    controller.onWijesekaraKey(kaKey)
    controller.onWijesekaraKey(halKey)
    assertEquals("ක්", target.committed.toString())

    // Shifted Wijesekara produces ඛ and resets single-shot shift
    controller.onShiftTap()
    controller.onWijesekaraKey(kaKey)
    assertEquals("ක්ඛ", target.committed.toString())
    assertEquals(ShiftState.OFF, controller.state.value.shiftState)

    // Blocked in password field
    controller.onStartInput(
      editorInfo(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
    )
    target.committed.clear()
    controller.onWijesekaraKey(kaKey)
    assertEquals("", target.committed.toString())
  }

  @Test
  fun quickTextExpansionWorksInSinhalaAndEnglishModes() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    val shortcuts = listOf(TextShortcut(id = "1", trigger = "mk", expansion = "මොකද කරන්නේ?"))
    controller.updateShortcuts(shortcuts)
    controller.onStartInput(editorInfo(InputType.TYPE_CLASS_TEXT))

    // Sinhala phonetic composing buffer match
    "mk".forEach { controller.onCharacterKey(it.toString()) }
    assertEquals(1, controller.state.value.shortcutSuggestions.size)
    controller.onExpandQuickText(controller.state.value.shortcutSuggestions.first())
    assertEquals("මොකද කරන්නේ?", target.committed.toString())

    // English mode match replaces the typed trigger word
    target.committed.clear()
    controller.onSelectInputMode(KeyboardInputMode.ENGLISH)
    "mk".forEach { controller.onCharacterKey(it.toString()) }
    assertEquals(1, controller.state.value.shortcutSuggestions.size)
    controller.onExpandQuickText(controller.state.value.shortcutSuggestions.first())
    assertEquals("මොකද කරන්නේ?", target.committed.toString())
  }

  @Test
  fun doubleSpacePeriodAndAutoCapitalizationWorkInEnglishMode() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.updateSettings(
      KeyboardSettings(
        defaultInputMode = KeyboardInputMode.ENGLISH,
        doubleSpacePeriodEnabled = true,
        autoCapitalizationEnabled = true,
      )
    )
    controller.onStartInput(editorInfo(InputType.TYPE_CLASS_TEXT))
    assertEquals(ShiftState.SHIFTED, controller.state.value.shiftState)

    controller.onCharacterKey("h")
    controller.onCharacterKey("i")
    assertEquals("Hi", target.committed.toString())

    controller.onSpace(nowMs = 1000L)
    controller.onSpace(nowMs = 1200L)
    assertEquals("Hi. ", target.committed.toString())
    assertEquals(ShiftState.SHIFTED, controller.state.value.shiftState)
  }

  @Test
  fun calculatorEvaluatesInsertsAndHandlesDivideByZero() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(editorInfo(InputType.TYPE_CLASS_TEXT))
    controller.onSetPanel(KeyboardPanel.CALCULATOR)
    assertEquals(KeyboardPanel.CALCULATOR, controller.state.value.activePanel)

    listOf("1", "0", "0", "+", "5", "0").forEach { controller.onCalculatorKey(it) }
    assertEquals("150", controller.state.value.calculatorPreview)
    controller.onInsertCalculatorResult()
    assertEquals("150", target.committed.toString())

    controller.onCalculatorKey("C")
    listOf("8", "/", "0", "=").forEach { controller.onCalculatorKey(it) }
    assertEquals("Cannot divide by zero", controller.state.value.calculatorError)
  }

  @Test
  fun secureFieldsBlockClipboardAndVoicePanels() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(
      editorInfo(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
    )

    controller.onSetPanel(KeyboardPanel.CLIPBOARD)
    assertEquals(KeyboardPanel.NONE, controller.state.value.activePanel)
    controller.onSetPanel(KeyboardPanel.VOICE)
    assertEquals(KeyboardPanel.NONE, controller.state.value.activePanel)
  }

  @Test
  fun emojiSelectionInsertsUnicodeAndReturnsToLetters() {
    val target = FakeTextInputTarget()
    var recordedEmoji: String? = null
    val controller = KeyboardController(target, onEmojiUsed = { recordedEmoji = it })
    controller.onStartInput(editorInfo(InputType.TYPE_CLASS_TEXT))
    controller.onSetLayout(KeyboardLayout.EMOJI)
    assertEquals(KeyboardLayout.EMOJI, controller.state.value.layout)

    controller.onEmojiSelected("🇱🇰")
    assertEquals("🇱🇰", target.committed.toString())
    assertEquals("🇱🇰", recordedEmoji)
    assertEquals(KeyboardLayout.LETTERS, controller.state.value.layout)
  }

  @Test
  fun toolbarAndShortcutVisibilitySettingsSyncToKeyboardState() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.updateSettings(
      KeyboardSettings(
        showToolbar = false,
        showVoiceShortcut = false,
        showEmojiShortcut = false,
        showCalculatorShortcut = false,
      )
    )
    assertFalse(controller.state.value.showToolbar)
    assertFalse(controller.state.value.showVoiceShortcut)
    assertFalse(controller.state.value.showEmojiShortcut)
    assertFalse(controller.state.value.showCalculatorShortcut)
  }
}
