package com.example

import android.text.InputType
import android.view.inputmethod.EditorInfo
import com.example.ime.EnterAction
import com.example.ime.InputFieldMode
import com.example.ime.KeyboardController
import com.example.ime.ShiftState
import com.example.ime.TextInputTarget
import com.example.settings.KeyboardLanguage
import com.example.settings.KeyboardSettings
import com.example.settings.ThemeMode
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
}
