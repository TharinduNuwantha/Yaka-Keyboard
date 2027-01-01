package com.example

import android.text.InputType
import android.view.inputmethod.EditorInfo
import com.example.ime.EnterAction
import com.example.ime.InputFieldMode
import com.example.ime.KeyboardController
import com.example.ime.ShiftState
import com.example.ime.TextInputTarget
import com.example.settings.KeyboardLanguage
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
  var lastActionPerformed: Int? = null
  var deleteKeySentCount = 0

  override fun commitText(text: CharSequence, newCursorPosition: Int) {
    composing = ""
    committed.append(text)
  }

  override fun setComposingText(text: CharSequence, newCursorPosition: Int) {
    composing = text.toString()
  }

  override fun finishComposingText() {
    committed.append(composing)
    composing = ""
  }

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
  fun backspaceUpdatesComposingThenDeletesUnicodeCluster() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(editorInfo(InputType.TYPE_CLASS_TEXT))

    "mage".forEach { controller.onCharacterKey(it.toString()) }
    assertEquals("මගේ", target.composing)

    controller.onBackspace()
    assertEquals("mag", controller.state.value.composingRaw)

    controller.onSpace()
    val committedBeforeDelete = target.committed.toString()
    assertTrue(committedBeforeDelete.endsWith(" "))

    // Commit a Sinhala syllable with pillama and verify single backspace removes full cluster
    controller.onToggleLanguage()
    target.committed.clear()
    target.committed.append("මගේ")
    controller.onBackspace()
    assertEquals("ම", target.committed.toString())
  }

  @Test
  fun passwordFieldDisablesTransliterationAndLocksEnglish() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(
      editorInfo(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
    )

    assertEquals(InputFieldMode.PASSWORD, controller.state.value.fieldMode)
    assertEquals(KeyboardLanguage.ENGLISH, controller.state.value.language)
    assertFalse(controller.state.value.isTransliterationActive)

    // Attempt to toggle language inside password field — must remain English
    controller.onToggleLanguage()
    assertEquals(KeyboardLanguage.ENGLISH, controller.state.value.language)

    "mama".forEach { controller.onCharacterKey(it.toString()) }
    assertEquals("", controller.state.value.composingRaw)
    assertEquals("mama", target.committed.toString())
  }

  @Test
  fun smartFieldModesDetectedCorrectly() {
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
  }

  @Test
  fun englishShiftAndEnterActionWork() {
    val target = FakeTextInputTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(
      editorInfo(
        InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
        EditorInfo.IME_ACTION_SEND,
      )
    )
    assertEquals(EnterAction.SEND, controller.state.value.enterAction)

    controller.onShiftTap()
    assertEquals(ShiftState.SHIFTED, controller.state.value.shiftState)
    controller.onCharacterKey("h")
    controller.onCharacterKey("i")
    assertEquals("Hi", target.committed.toString())
    assertEquals(ShiftState.OFF, controller.state.value.shiftState)

    controller.onEnter()
    assertEquals(EditorInfo.IME_ACTION_SEND, target.lastActionPerformed)
  }
}
