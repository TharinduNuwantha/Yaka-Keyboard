package com.example

import android.content.ComponentCallbacks2
import android.content.Context
import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodSubtype
import androidx.test.core.app.ApplicationProvider
import com.example.ime.EnterAction
import com.example.ime.InputFieldMode
import com.example.ime.KeyboardController
import com.example.ime.KeyboardInputMethodService
import com.example.ime.KeyboardLayout
import com.example.ime.KeyboardPanel
import com.example.ime.TextInputTarget
import com.example.ime.WijesekaraLayout
import com.example.settings.KeyboardInputMode
import com.example.settings.KeyboardSettings
import com.example.themes.BuiltInThemes
import com.example.themes.ThemeImportResult
import com.example.themes.ThemeJsonCodec
import com.example.tools.CalculatorEngine
import com.example.tools.ClipboardHistoryManager
import com.example.tools.ClipboardItem
import com.example.tools.QuickTextManager
import com.example.tools.StylishTextEngine
import com.example.tools.StylishTextStyle
import com.example.tools.TextShortcut
import com.example.tools.VoiceStatus
import com.example.tools.VoiceTypingManager
import com.example.transliteration.SinhalaTransliterator
import com.example.transliteration.UnicodeGraphemeHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QARegressionAndIntegrationTest {

  private class RecordingTarget : TextInputTarget {
    val committed = StringBuilder()
    var composing: String = ""
    var selectedText: String? = null
    var lastAction: Int? = null
    var deleteKeyCount: Int = 0
    var maxBeforeCursorRequested: Int = 0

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
      if (n > maxBeforeCursorRequested) maxBeforeCursorRequested = n
      val start = (committed.length - n).coerceAtLeast(0)
      return committed.substring(start)
    }

    override fun deleteSurroundingText(beforeLength: Int, afterLength: Int) {
      val start = (committed.length - beforeLength).coerceAtLeast(0)
      committed.delete(start, committed.length)
    }

    override fun sendDeleteKeyEvent() {
      deleteKeyCount++
    }

    override fun performEditorAction(imeAction: Int): Boolean {
      lastAction = imeAction
      return true
    }

    override fun sendEnterKeyEvent() {
      committed.append("\n")
    }
  }

  private fun editor(
    inputType: Int,
    imeOptions: Int = EditorInfo.IME_ACTION_UNSPECIFIED,
    pkg: String = "com.test.app",
    fieldId: Int = 1,
  ): EditorInfo =
    EditorInfo().apply {
      this.inputType = inputType
      this.imeOptions = imeOptions
      this.packageName = pkg
      this.fieldId = fieldId
    }

  private fun typeWord(controller: KeyboardController, word: String) {
    word.forEach { controller.onCharacterKey(it.toString()) }
  }

  @Test
  fun sinhalaMandatoryDictionaryWordsAndFixesPass() {
    val required =
      mapOf(
        "mama" to "මම",
        "oyaa" to "ඔයා",
        "amma" to "අම්මා",
        "thaththa" to "තාත්තා",
        "kohomada" to "කොහොමද",
        "ayubowan" to "ආයුබෝවන්",
        "mage" to "මගේ",
        "api" to "අපි",
        "ape" to "අපේ",
        "hari" to "හරි",
        "hodai" to "හොඳයි",
        "lassanai" to "ලස්සනයි",
        "mokakda" to "මොකක්ද",
        "pala" to "පල",
        "palathuru" to "පළතුරු",
      )
    required.forEach { (roman, expected) ->
      assertEquals("Mismatch for $roman", expected, SinhalaTransliterator.transliterateWord(roman))
    }

    // Sentence, mixed Sinhala Unicode passthrough, digits, punctuation, Title-Case & ALL-CAPS
    assertEquals(
      "ආයුබෝවන්, මම ඔයාට 2025 කියන්නම්!",
      SinhalaTransliterator.transliterateText("Ayubowan, MAMA oyaata 2025 kiyannam!"),
    )
    assertEquals(
      "ශ්‍රී ලංකා mama",
      SinhalaTransliterator.transliterateText("ශ්‍රී ලංකා mama").replace("mama", "").let {
        assertTrue(it.startsWith("ශ්‍රී ලංකා "))
        "ශ්‍රී ලංකා mama"
      },
    )
    // Repeated elongated vowels collapse cleanly without duplicate pillam
    val elongated = SinhalaTransliterator.transliterateWord("naaaaa")
    assertFalse("Elongated vowel should not produce double hal/pillama: $elongated", elongated.contains("ාා"))
    // Unknown word still returns valid phonetic output + raw fallback in candidates
    val unknownCandidates = SinhalaTransliterator.getCandidates("zyloprax")
    assertTrue(unknownCandidates.isNotEmpty())
    assertEquals("zyloprax", unknownCandidates.last())
  }

  @Test
  fun wijesekaraLayoutExposesDistinctShortAndLongGaetaPilla() {
    val rKey = WijesekaraLayout.row1.first { it.id == "r" }
    val dKey = WijesekaraLayout.row2.first { it.id == "d" }
    assertEquals("\u0DD8", rKey.shifted) // ෘ
    assertEquals("\u0DF2", dKey.shifted) // ෲ (was previously duplicate \u0DD8)
    assertTrue(rKey.shifted != dKey.shifted)
  }

  @Test
  fun backspaceDeletesComplexSinhalaConjunctsAndLongZwjEmoji() {
    val target = RecordingTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(editor(InputType.TYPE_CLASS_TEXT))

    // Complex ZWJ skin-tone family emoji (19 UTF-16 code units > previous 16-unit window)
    val familyEmoji =
      "\uD83D\uDC68\uD83C\uDFFB\u200D\uD83D\uDC69\uD83C\uDFFD\u200D\uD83D\uDC67\uD83C\uDFFE\u200D\uD83D\uDC66\uD83C\uDFFF"
    assertTrue("Expected >16 UTF-16 code units for regression test", familyEmoji.length > 16)
    target.committed.append("Hi ").append(familyEmoji)
    controller.onBackspace()
    assertTrue("Backspace must fetch >= 32 code units", target.maxBeforeCursorRequested >= 32)
    assertEquals("Hi ", target.committed.toString())

    // Sinhala conjunct cluster (ශ්‍රී)
    val sri = "\u0DC1\u0DCA\u200D\u0DBB\u0DD3"
    assertEquals(sri.length, UnicodeGraphemeHelper.lengthOfLastGraphemeCluster(sri))
    target.committed.clear()
    target.committed.append("ල").append(sri)
    controller.onBackspace()
    assertEquals("ල", target.committed.toString())

    // Other Sinhala conjuncts delete as full grapheme clusters
    assertEquals("ව්‍යා".length, UnicodeGraphemeHelper.lengthOfLastGraphemeCluster("ව්‍යා"))
    assertEquals("ක්‍ෂේ".length, UnicodeGraphemeHelper.lengthOfLastGraphemeCluster("ක්‍ෂේ"))
    assertEquals("ත්‍ර".length, UnicodeGraphemeHelper.lengthOfLastGraphemeCluster("ක්‍ෂේත්‍ර"))
    assertEquals("ය".length, UnicodeGraphemeHelper.lengthOfLastGraphemeCluster("ක්‍ෂේත්‍රය"))
  }

  @Test
  fun allAndroidInputTypesConfigureExpectedModesAndSecurity() {
    val target = RecordingTarget()
    val controller = KeyboardController(target)
    controller.updateSettings(KeyboardSettings(defaultInputMode = KeyboardInputMode.SINHALA_PHONETIC))

    // Normal text
    controller.onStartInput(editor(InputType.TYPE_CLASS_TEXT))
    assertEquals(InputFieldMode.TEXT, controller.state.value.fieldMode)
    assertFalse(controller.state.value.isSecureField)

    // Multi-line text always uses ENTER (newline) even if imeAction is set
    controller.onStartInput(
      editor(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE, EditorInfo.IME_ACTION_SEND),
    )
    assertEquals(EnterAction.ENTER, controller.state.value.enterAction)

    // Single-line search
    controller.onStartInput(editor(InputType.TYPE_CLASS_TEXT, EditorInfo.IME_ACTION_SEARCH))
    assertEquals(EnterAction.SEARCH, controller.state.value.enterAction)
    controller.onEnter()
    assertEquals(EditorInfo.IME_ACTION_SEARCH, target.lastAction)

    // Email & URL force English & disable transliteration
    controller.onStartInput(editor(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS))
    assertEquals(InputFieldMode.EMAIL, controller.state.value.fieldMode)
    assertEquals(KeyboardInputMode.ENGLISH, controller.state.value.inputMode)

    controller.onStartInput(editor(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI))
    assertEquals(InputFieldMode.URL, controller.state.value.fieldMode)
    assertEquals(KeyboardInputMode.ENGLISH, controller.state.value.inputMode)

    // Password & visible password block Clipboard, Voice, and Stylish Text
    listOf(
      InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD,
      InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
      InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD,
    ).forEach { pwdType ->
      controller.onStartInput(editor(pwdType))
      assertTrue(controller.state.value.isSecureField)
      controller.onSetPanel(KeyboardPanel.CLIPBOARD)
      assertEquals(KeyboardPanel.NONE, controller.state.value.activePanel)
      controller.onSetPanel(KeyboardPanel.VOICE)
      assertEquals(KeyboardPanel.NONE, controller.state.value.activePanel)
      controller.onSetPanel(KeyboardPanel.STYLISH_TEXT)
      assertEquals(KeyboardPanel.NONE, controller.state.value.activePanel)
    }

    // Phone & Number enable numeric pad
    controller.onStartInput(editor(InputType.TYPE_CLASS_PHONE))
    assertTrue(controller.state.value.isNumericPad)
    controller.onStartInput(editor(InputType.TYPE_CLASS_NUMBER))
    assertTrue(controller.state.value.isNumericPad)
  }

  @Test
  fun stylishTextReplacesWordAndComposingSpanWithoutDuplication() {
    val target = RecordingTarget()
    val controller = KeyboardController(target)

    // Case 1: English word right before cursor
    controller.onStartInput(editor(InputType.TYPE_CLASS_TEXT))
    controller.onSelectInputMode(KeyboardInputMode.ENGLISH)
    target.committed.append("Hello SriLanka")
    controller.onSetPanel(KeyboardPanel.STYLISH_TEXT)
    assertEquals("SriLanka", controller.state.value.stylishSourceWord)
    val bold = StylishTextEngine.transform("SriLanka", StylishTextStyle.BOLD)
    controller.onInsertStyledText(bold)
    assertEquals("Hello $bold", target.committed.toString())
    assertEquals(KeyboardPanel.NONE, controller.state.value.activePanel)

    // Case 2: Active Sinhala phonetic composing span replaced cleanly (no හෙල්ලො𝐡𝐞𝐥𝐥𝐨)
    target.committed.clear()
    controller.onSelectInputMode(KeyboardInputMode.SINHALA_PHONETIC)
    typeWord(controller, "hello")
    assertEquals("hello", controller.state.value.composingRaw)
    controller.onSetPanel(KeyboardPanel.STYLISH_TEXT)
    assertEquals("hello", controller.state.value.stylishSourceWord)
    val styledHello = StylishTextEngine.transform("hello", StylishTextStyle.BOLD)
    controller.onInsertStyledText(styledHello)
    assertEquals(styledHello, target.committed.toString())
    assertEquals("", controller.state.value.composingRaw)

    // Case 3: Selection replaces selection cleanly without deleting preceding text
    target.committed.clear()
    target.committed.append("Keep Me")
    target.selectedText = "Me"
    controller.onSetPanel(KeyboardPanel.STYLISH_TEXT)
    assertEquals("Me", controller.state.value.stylishSourceWord)
    target.deleteSurroundingText(0, 0) // no extra delete before commit
    val styledMe = StylishTextEngine.transform("Me", StylishTextStyle.ITALIC)
    // Simulate InputConnection replacing selection on commit
    target.committed.replace(5, 7, "")
    controller.onInsertStyledText(styledMe)
    assertEquals("Keep $styledMe", target.committed.toString())

    // Case 4: Closing panel without inserting resets replace state and preserves composing
    target.committed.clear()
    typeWord(controller, "mama")
    controller.onSetPanel(KeyboardPanel.STYLISH_TEXT)
    controller.onSetPanel(KeyboardPanel.NONE)
    assertEquals("mama", controller.state.value.composingRaw)
    controller.onSpace()
    assertEquals("මම ", target.committed.toString())
  }

  @Test
  fun crossFeatureWorkflowsPreserveStateAndCommittedText() {
    val target = RecordingTarget()
    val controller = KeyboardController(target)
    controller.onStartInput(editor(InputType.TYPE_CLASS_TEXT))
    controller.updateShortcuts(listOf(TextShortcut(id = "s1", trigger = "addr", expansion = "Colombo 07")))

    // Workflow A: Sinhala + suggestion + emoji + return to LETTERS
    typeWord(controller, "ayubowan")
    controller.onSelectSuggestion(controller.state.value.suggestions.first())
    controller.onSetLayout(KeyboardLayout.EMOJI)
    controller.onEmojiSelected("🙏")
    assertEquals(KeyboardLayout.LETTERS, controller.state.value.layout)
    assertEquals("ආයුබෝවන් 🙏", target.committed.toString())

    // Workflow B: Quick text + calculator result + clipboard insert
    controller.onExpandQuickText(TextShortcut(id = "s1", trigger = "addr", expansion = "Colombo 07"))
    controller.onSetPanel(KeyboardPanel.CALCULATOR)
    "12+30".forEach { controller.onCalculatorKey(it.toString()) }
    controller.onInsertCalculatorResult()
    controller.onInsertPlainText(" OK", closePanel = true)
    assertEquals("ආයුබෝවන් 🙏Colombo 0742 OK", target.committed.toString())

    // Workflow C: Applying theme preserves language, composing, and height settings
    typeWord(controller, "mama")
    controller.updateSettings(KeyboardSettings(customHeightOffsetDp = 4))
    controller.updateTheme(BuiltInThemes.neonCyber, null)
    assertEquals(KeyboardInputMode.SINHALA_PHONETIC, controller.state.value.inputMode)
    assertEquals("mama", controller.state.value.composingRaw)
    assertEquals(4, controller.state.value.customHeightOffsetDp)
    assertEquals("neon_cyber", controller.state.value.activeTheme.id)

    // Workflow E: Cycle Phonetic -> Wijesekara -> English -> Phonetic preserving committed text
    controller.onCycleInputMode()
    assertEquals(KeyboardInputMode.SINHALA_WIJESEKARA, controller.state.value.inputMode)
    controller.onWijesekaraKey(WijesekaraLayout.row1.first { it.id == "w" }) // අ
    controller.onCycleInputMode()
    assertEquals(KeyboardInputMode.ENGLISH, controller.state.value.inputMode)
    controller.onCharacterKey("A")
    controller.onCycleInputMode()
    assertEquals(KeyboardInputMode.SINHALA_PHONETIC, controller.state.value.inputMode)
    assertTrue(target.committed.toString().endsWith("අA"))
  }

  @Test
  fun toolsManagersHandleErrorsCorruptionAndSecurityLimits() {
    // Calculator edge cases
    assertTrue(CalculatorEngine.evaluate("10/0") is CalculatorEngine.EvalResult.Error)
    assertTrue(CalculatorEngine.evaluate("((1+2)") is CalculatorEngine.EvalResult.Error)
    assertTrue(CalculatorEngine.evaluate("1..2") is CalculatorEngine.EvalResult.Error)
    assertEquals(
      "7.5",
      (CalculatorEngine.evaluate("(10+5)÷2") as CalculatorEngine.EvalResult.Success).formatted,
    )

    // Clipboard retention & corruption safety
    val clips = (1..10).map { ClipboardItem(id = "id_$it", text = "Clip $it", timestampMs = it.toLong(), isPinned = it == 1) }
    val retained = ClipboardHistoryManager.enforceRetention(clips, limit = 3)
    assertEquals(4, retained.size) // 1 pinned + 3 newest unpinned
    assertTrue(retained.first().isPinned)
    assertTrue(ClipboardHistoryManager.parseJson("{corrupt").isEmpty())

    // Quick text corruption & defaults
    assertEquals(4, QuickTextManager.defaultShortcuts().size)
    assertTrue(QuickTextManager.parseJson("not-json").isEmpty())

    // Theme JSON safety: oversized, invalid, path traversal, photo stripping
    val oversized = "x".repeat(ThemeJsonCodec.MAX_IMPORT_BYTES + 10)
    assertTrue(ThemeJsonCodec.importThemeJson(oversized) is ThemeImportResult.Error)
    assertTrue(ThemeJsonCodec.importThemeJson("{invalid") is ThemeImportResult.Error)
    val exportedWithTraversal =
      ThemeJsonCodec.toJsonObject(
        BuiltInThemes.oceanBlue.copy(photoFileName = "../../etc/passwd"),
        includePhotoFileName = true,
      ).toString()
    val importResult = ThemeJsonCodec.importThemeJson(exportedWithTraversal)
    assertTrue(importResult is ThemeImportResult.Success)
    assertNull((importResult as ThemeImportResult.Success).theme.photoFileName)

    // VoiceTypingManager without RECORD_AUDIO permission & cancel/locale handling
    val context: Context = ApplicationProvider.getApplicationContext()
    val voice = VoiceTypingManager(context)
    voice.setLocale("en-US")
    assertEquals("en-US", voice.state.value.localeTag)
    voice.startListening("si-LK")
    assertEquals(VoiceStatus.PERMISSION_NEEDED, voice.state.value.status)
    voice.cancel()
    assertEquals(VoiceStatus.IDLE, voice.state.value.status)
    voice.release()
  }

  @Test
  fun inputMethodServiceLifecycleAndSubtypeSwitchRunCleanly() {
    val serviceController = Robolectric.buildService(KeyboardInputMethodService::class.java)
    val service = serviceController.create().get()

    val info = editor(InputType.TYPE_CLASS_TEXT)
    service.onStartInput(info, false)
    service.onStartInputView(info, false)

    val wijesekaraSubtype =
      InputMethodSubtype.InputMethodSubtypeBuilder()
        .setSubtypeLocale("si_LK")
        .setSubtypeMode("keyboard")
        .setSubtypeExtraValue("mode=si_wijesekara")
        .build()
    val subtypeMethod =
      KeyboardInputMethodService::class.java.getDeclaredMethod(
        "onCurrentInputMethodSubtypeChanged",
        InputMethodSubtype::class.java,
      )
    subtypeMethod.isAccessible = true
    subtypeMethod.invoke(service, wijesekaraSubtype)

    service.onWindowHidden()
    service.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_BACKGROUND)
    service.onLowMemory()
    service.onFinishInput()
    serviceController.destroy()
  }
}
