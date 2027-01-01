package com.example

import android.text.InputType
import android.view.inputmethod.EditorInfo
import com.example.ime.KeyboardController
import com.example.ime.KeyboardPanel
import com.example.ime.TextInputTarget
import com.example.settings.KeyboardInputMode
import com.example.settings.KeyboardSettings
import com.example.settings.VibrationIntensity
import com.example.tools.StylishTextEngine
import com.example.tools.StylishTextStyle
import com.example.ui.screens.SettingsSearchIndex
import com.example.ui.screens.SettingsSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MilestoneDTest {

  private class RecordingTarget : TextInputTarget {
    val committed = StringBuilder()
    var composing: String = ""
    var selectedText: String? = null

    override fun commitText(text: CharSequence, newCursorPosition: Int) {
      composing = ""
      selectedText = null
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
      val start = (committed.length - beforeLength).coerceAtLeast(0)
      committed.delete(start, committed.length)
    }

    override fun sendDeleteKeyEvent() = Unit

    override fun performEditorAction(imeAction: Int): Boolean = true

    override fun sendEnterKeyEvent() {
      committed.append("\n")
    }
  }

  private fun editorInfo(inputType: Int): EditorInfo =
    EditorInfo().apply { this.inputType = inputType }

  @Test
  fun stylishTextGeneratesAllSixteenStylesAndPreservesPunctuationAndSpaces() {
    val input = "Yaka 2025!"
    val all = StylishTextEngine.generateAll(input)
    assertEquals(16, all.size)
    assertEquals(input, all.first { it.style == StylishTextStyle.NORMAL }.text)

    val bold = StylishTextEngine.transform(input, StylishTextStyle.BOLD)
    assertNotEquals(input, bold)
    assertTrue("Bold must keep spaces and exclamation mark", bold.contains(" ") && bold.endsWith("!"))

    val sparkle = StylishTextEngine.transform("Hello", StylishTextStyle.SPARKLE)
    assertEquals("✦ Hello ✦", sparkle)

    val circledZero = StylishTextEngine.transform("019", StylishTextStyle.CIRCLED)
    assertEquals("\u24EA\u2460\u2468", circledZero)

    val negativeCircled = StylishTextEngine.transform("a09", StylishTextStyle.NEGATIVE_CIRCLED)
    assertTrue(negativeCircled.contains("⓿"))
    assertTrue(negativeCircled.contains("❾"))
  }

  @Test
  fun stylishTextHandlesUnicodeExceptionsCorrectly() {
    // Mathematical Italic 'h' maps to Planck constant U+210E
    val italicH = StylishTextEngine.transform("h", StylishTextStyle.ITALIC)
    assertEquals(0x210E, italicH.codePointAt(0))

    // Script exceptions B, E, F, H, I, L, M, R, e, g, o
    assertEquals(0x212C, StylishTextEngine.transform("B", StylishTextStyle.SCRIPT).codePointAt(0))
    assertEquals(0x212F, StylishTextEngine.transform("e", StylishTextStyle.SCRIPT).codePointAt(0))
    assertEquals(0x210A, StylishTextEngine.transform("g", StylishTextStyle.SCRIPT).codePointAt(0))
    assertEquals(0x2134, StylishTextEngine.transform("o", StylishTextStyle.SCRIPT).codePointAt(0))

    // Fraktur exceptions C, H, I, R, Z
    assertEquals(0x212D, StylishTextEngine.transform("C", StylishTextStyle.FRAKTUR).codePointAt(0))
    assertEquals(0x2128, StylishTextEngine.transform("Z", StylishTextStyle.FRAKTUR).codePointAt(0))

    // Double-struck exceptions C, H, N, P, Q, R, Z
    assertEquals(0x2102, StylishTextEngine.transform("C", StylishTextStyle.DOUBLE_STRUCK).codePointAt(0))
    assertEquals(0x211D, StylishTextEngine.transform("R", StylishTextStyle.DOUBLE_STRUCK).codePointAt(0))
    assertEquals(0x2124, StylishTextEngine.transform("Z", StylishTextStyle.DOUBLE_STRUCK).codePointAt(0))
  }

  @Test
  fun stylishTextPreservesSinhalaAndConjunctsAcrossEveryStyle() {
    val sinhalaWords =
      listOf(
        "ආයුබෝවන්",
        "කොහොමද",
        "ශ්‍රී ලංකා",
        "ව්‍යාපාර",
        "ක්‍ෂේත්‍රය",
        "කාර්යාලය",
      )
    sinhalaWords.forEach { word ->
      assertTrue("Expected Sinhala detection for $word", StylishTextEngine.containsSinhala(word))
      StylishTextStyle.entries.forEach { style ->
        assertEquals(
          "Style ${style.id} must NOT alter Sinhala word $word",
          word,
          StylishTextEngine.transform(word, style),
        )
      }
    }
    assertFalse(StylishTextEngine.containsSinhala("Yaka Keyboard 123"))
  }

  @Test
  fun stylishTextPreservesEmojisSurrogatePairsAndTransformsMixedText() {
    val mixed = "Yaka 🇱🇰 👨‍👩‍👧‍👦 සිංහල!"
    val bold = StylishTextEngine.transform(mixed, StylishTextStyle.SANS_BOLD)
    assertTrue("Flag emoji preserved", bold.contains("🇱🇰"))
    assertTrue("ZWJ family emoji preserved", bold.contains("👨‍👩‍👧‍👦"))
    assertTrue("Sinhala segment preserved", bold.contains("සිංහල"))
    assertTrue("ASCII exclamation preserved", bold.endsWith("!"))
    assertFalse("ASCII Latin word should be styled", bold.startsWith("Yaka"))
  }

  @Test
  fun keyboardSettingsDefaultsAndEffectiveStartupModeWork() {
    val defaults = KeyboardSettings()
    assertFalse("Keypress sound must default to OFF", defaults.keypressSoundEnabled)
    assertTrue("Remember last layout must default to ON", defaults.rememberLastLayout)
    assertEquals(VibrationIntensity.MEDIUM, defaults.vibrationIntensity)
    assertEquals(VibrationIntensity.MEDIUM, VibrationIntensity.fromKey("unknown_key"))
    assertEquals(VibrationIntensity.STRONG, VibrationIntensity.fromKey("strong"))

    val custom =
      KeyboardSettings(
        defaultInputMode = KeyboardInputMode.SINHALA_PHONETIC,
        lastSelectedInputMode = KeyboardInputMode.SINHALA_WIJESEKARA,
        rememberLastLayout = true,
      )
    assertEquals(KeyboardInputMode.SINHALA_WIJESEKARA, custom.effectiveStartupInputMode)

    val disabledRemember = custom.copy(rememberLastLayout = false)
    assertEquals(KeyboardInputMode.SINHALA_PHONETIC, disabledRemember.effectiveStartupInputMode)
  }

  @Test
  fun controllerSyncsMilestoneDPreferencesAndRespectsRememberLastLayout() {
    val persistedModes = mutableListOf<KeyboardInputMode>()
    val target = RecordingTarget()
    val controller =
      KeyboardController(
        target = target,
        onInputModePersisted = { persistedModes.add(it) },
      )

    val updated =
      KeyboardSettings(
        defaultInputMode = KeyboardInputMode.ENGLISH,
        lastSelectedInputMode = KeyboardInputMode.SINHALA_WIJESEKARA,
        rememberLastLayout = true,
        vibrationIntensity = VibrationIntensity.STRONG,
        keypressSoundEnabled = true,
        showNumberRow = true,
        showSecondaryLabels = false,
        longPressSecondaryEnabled = false,
        customHeightOffsetDp = 6,
        largeKeyLabels = true,
        highContrastMode = true,
        simplifiedAppearance = true,
      )
    controller.updateSettings(updated)

    val st = controller.state.value
    assertEquals(KeyboardInputMode.SINHALA_WIJESEKARA, st.preferredInputMode)
    assertEquals(VibrationIntensity.STRONG, st.vibrationIntensity)
    assertTrue(st.keypressSoundEnabled)
    assertTrue(st.showNumberRow)
    assertFalse(st.showSecondaryLabels)
    assertFalse(st.longPressSecondaryEnabled)
    assertEquals(6, st.customHeightOffsetDp)
    assertTrue(st.largeKeyLabels)
    assertTrue(st.highContrastMode)
    assertTrue(st.simplifiedAppearance)

    controller.onSelectInputMode(KeyboardInputMode.ENGLISH)
    assertEquals(listOf(KeyboardInputMode.ENGLISH), persistedModes)

    // When rememberLastLayout is false, switching layout must NOT persist it
    persistedModes.clear()
    controller.updateSettings(updated.copy(rememberLastLayout = false))
    controller.onSelectInputMode(KeyboardInputMode.SINHALA_PHONETIC)
    assertTrue(persistedModes.isEmpty())
  }

  @Test
  fun stylishPanelCapturesWordInsertsStyledAndBlocksSecureFields() {
    val target = RecordingTarget()
    val controller = KeyboardController(target)

    controller.onStartInput(editorInfo(InputType.TYPE_CLASS_TEXT))
    target.committed.append("Hello SriLanka")
    controller.onSetPanel(KeyboardPanel.STYLISH_TEXT)
    assertEquals(KeyboardPanel.STYLISH_TEXT, controller.state.value.activePanel)
    assertEquals("SriLanka", controller.state.value.stylishSourceWord)

    val styled = StylishTextEngine.transform("SriLanka", StylishTextStyle.BOLD)
    controller.onInsertStyledText(styled)
    assertTrue(target.committed.toString().endsWith(styled))

    // Blocked in password fields
    controller.onStartInput(
      editorInfo(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD),
    )
    controller.onSetPanel(KeyboardPanel.STYLISH_TEXT)
    assertEquals(KeyboardPanel.NONE, controller.state.value.activePanel)
  }

  @Test
  fun settingsSearchIndexOnlyReturnsImplementedSettings() {
    val contrastHits = SettingsSearchIndex.filter("contrast")
    assertTrue(contrastHits.any { it.section == SettingsSection.ACCESSIBILITY })

    val wijesekaraHits = SettingsSearchIndex.filter("wijesekara")
    assertTrue(wijesekaraHits.any { it.section == SettingsSection.LANGUAGE })

    val unknownHits = SettingsSearchIndex.filter("quantum_telepathy_mode")
    assertTrue(unknownHits.isEmpty())
  }
}
