package com.example

import com.example.ime.InputFieldMode
import com.example.ime.KeyboardLayoutManager
import com.example.ime.WijesekaraLayout
import com.example.ime.ui.KeyboardData
import com.example.settings.KeyboardInputMode
import com.example.tools.CalculatorEngine
import com.example.tools.ClipboardHistoryManager
import com.example.tools.ClipboardItem
import com.example.tools.QuickTextManager
import com.example.tools.TextShortcut
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MilestoneAToolsTest {

  @Test
  fun wijesekaraLayoutHasUniqueIdsAndCorrectSls1134Mappings() {
    val allIds = WijesekaraLayout.allKeys.map { it.id }
    assertEquals("All Wijesekara key IDs must be unique", allIds.size, allIds.toSet().size)

    val byId = WijesekaraLayout.allKeys.associateBy { it.id }
    // Key consonants & shifts
    assertEquals("ක", byId.getValue("l").output(isShifted = false))
    assertEquals("ඛ", byId.getValue("l").output(isShifted = true))
    assertEquals("ල", byId.getValue("m").output(isShifted = false))
    assertEquals("ළ", byId.getValue("m").output(isShifted = true))
    assertEquals("ග", byId.getValue("dot_ga").output(isShifted = false))
    assertEquals("ඝ", byId.getValue("dot_ga").output(isShifted = true))

    // Essential pillam (vowel modifiers) & independent vowels
    assertEquals("\u0DCA", byId.getValue("a").output(isShifted = false)) // hal kireema
    assertEquals("\u0DCF", byId.getValue("d").output(isShifted = false)) // aela pilla
    assertEquals("\u0DD2", byId.getValue("s").output(isShifted = false)) // ispilla
    assertEquals("\u0DD3", byId.getValue("s").output(isShifted = true)) // diga ispilla
    assertEquals("\u0DD4", byId.getValue("q").output(isShifted = false)) // papilla
    assertEquals("\u0DD6", byId.getValue("q").output(isShifted = true)) // diga papilla
    assertEquals("\u0DD9", byId.getValue("f").output(isShifted = false)) // kombuwa
    assertEquals("අ", byId.getValue("w").output(isShifted = false))
    assertEquals("ඉ", byId.getValue("v").output(isShifted = false))
    assertEquals("උ", byId.getValue("w").output(isShifted = true))
    assertEquals("එ", byId.getValue("t").output(isShifted = false))
    assertEquals("ඔ", byId.getValue("t").output(isShifted = true))

    // Conjuncts (rakaransaya & yansaya)
    assertEquals("\u0DCA\u200D\u0DBB", byId.getValue("w_rak").output(isShifted = false))
    assertEquals("\u0DCA\u200D\u0DBA", byId.getValue("w_yan").output(isShifted = false))
  }

  @Test
  fun calculatorEvaluatesArithmeticPrecedenceDecimalsAndErrorsSafely() {
    val add = CalculatorEngine.evaluate("100+50") as CalculatorEngine.EvalResult.Success
    assertEquals("150", add.formatted)

    val mul = CalculatorEngine.evaluate("500×2") as CalculatorEngine.EvalResult.Success
    assertEquals("1000", mul.formatted)

    val div = CalculatorEngine.evaluate("1000÷4") as CalculatorEngine.EvalResult.Success
    assertEquals("250", div.formatted)

    val sub = CalculatorEngine.evaluate("250-75") as CalculatorEngine.EvalResult.Success
    assertEquals("175", sub.formatted)

    val precedence = CalculatorEngine.evaluate("2+3*4") as CalculatorEngine.EvalResult.Success
    assertEquals("14", precedence.formatted)

    val parens = CalculatorEngine.evaluate("(2+3)*4") as CalculatorEngine.EvalResult.Success
    assertEquals("20", parens.formatted)

    val decimals = CalculatorEngine.evaluate("12.5+0.75") as CalculatorEngine.EvalResult.Success
    assertEquals("13.25", decimals.formatted)

    val unary = CalculatorEngine.evaluate("-5+8") as CalculatorEngine.EvalResult.Success
    assertEquals("3", unary.formatted)

    val divZero = CalculatorEngine.evaluate("10/0")
    assertTrue(divZero is CalculatorEngine.EvalResult.Error)

    val badSyntax = CalculatorEngine.evaluate("2+*3")
    assertTrue(badSyntax is CalculatorEngine.EvalResult.Error)

    val unclosed = CalculatorEngine.evaluate("(5+3")
    assertTrue(unclosed is CalculatorEngine.EvalResult.Error)

    assertNull(CalculatorEngine.evaluatePreview("123"))
    assertEquals("150", CalculatorEngine.evaluatePreview("100+50"))
  }

  @Test
  fun quickTextDefaultShortcutsJsonRoundTripAndMatchingWork() {
    val defaults = QuickTextManager.defaultShortcuts()
    assertTrue(defaults.any { it.trigger == "mk" && it.expansion == "මොකද කරන්නේ?" })
    assertTrue(defaults.any { it.trigger == "koh" && it.expansion == "කොහොමද?" })
    assertTrue(defaults.any { it.trigger == "gm" && it.expansion == "Good morning!" })
    assertTrue(defaults.any { it.trigger == "thx" && it.expansion == "Thank you very much." })

    val custom =
      listOf(
        TextShortcut(id = "1", trigger = "addr", expansion = "Colombo 07, Sri Lanka"),
        TextShortcut(id = "2", trigger = "ay", expansion = "ආයුබෝවන්!"),
      )
    val json = QuickTextManager.toJson(custom)
    val parsed = QuickTextManager.parseJson(json)
    assertEquals(custom, parsed)

    val match = QuickTextManager.findMatches(defaults + custom, "MK")
    assertEquals(1, match.size)
    assertEquals("මොකද කරන්නේ?", match.first().expansion)

    assertTrue(QuickTextManager.findMatches(defaults, "zzz").isEmpty())
  }

  @Test
  fun clipboardSortingRetentionAndJsonRoundTripPreservePinnedItems() {
    val items =
      listOf(
        ClipboardItem(id = "u1", text = "old", timestampMs = 10L, isPinned = false),
        ClipboardItem(id = "u2", text = "mid", timestampMs = 20L, isPinned = false),
        ClipboardItem(id = "u3", text = "new", timestampMs = 30L, isPinned = false),
        ClipboardItem(id = "p1", text = "pinned", timestampMs = 5L, isPinned = true),
      )

    val sorted = ClipboardHistoryManager.sortItems(items)
    assertEquals("p1", sorted.first().id)
    assertEquals("u3", sorted[1].id)

    val retained = ClipboardHistoryManager.enforceRetention(sorted, limit = 2)
    assertEquals(3, retained.size)
    assertTrue(retained.any { it.id == "p1" })
    assertTrue(retained.any { it.id == "u3" })
    assertTrue(retained.any { it.id == "u2" })
    assertTrue(retained.none { it.id == "u1" })

    val roundTripped = ClipboardHistoryManager.parseJson(ClipboardHistoryManager.toJson(retained))
    assertEquals(retained, roundTripped)
  }

  @Test
  fun emojiSearchMatchesSriLankanAndEnglishKeywords() {
    val labels = KeyboardData.emojiCategories.map { it.label }
    assertEquals(
      listOf("Smileys", "People", "Animals", "Food", "Travel", "Activities", "Objects", "Symbols", "Flags"),
      labels,
    )
    assertTrue(KeyboardData.searchEmojis("lk").contains("🇱🇰"))
    assertTrue(KeyboardData.searchEmojis("ayubowan").contains("🙏"))
    assertTrue(KeyboardData.searchEmojis("smile").contains("😀"))
    assertTrue(KeyboardData.searchEmojis("fire").contains("🔥"))
    assertTrue(KeyboardData.searchEmojis("animal").contains("🐘"))
    assertTrue(KeyboardData.searchEmojis("travel").contains("✈️"))
    assertTrue(KeyboardData.searchEmojis("sport").contains("🏏"))
    assertTrue(KeyboardData.searchEmojis("object").contains("📱"))
    assertTrue(KeyboardData.searchEmojis("flag").contains("🇱🇰"))
    assertNotNull(KeyboardData.allEmojis.firstOrNull())
    assertEquals(KeyboardData.allEmojis.size, KeyboardData.allEmojis.toSet().size)
  }

  @Test
  fun layoutManagerResolvesAndCyclesAllThreeLayouts() {
    assertEquals(3, KeyboardLayoutManager.allLayouts.size)
    assertEquals(
      KeyboardInputMode.SINHALA_WIJESEKARA,
      KeyboardLayoutManager.resolveInitialMode(
        InputFieldMode.TEXT,
        KeyboardInputMode.SINHALA_WIJESEKARA,
      ),
    )
    assertEquals(
      KeyboardInputMode.ENGLISH,
      KeyboardLayoutManager.resolveInitialMode(
        InputFieldMode.PASSWORD,
        KeyboardInputMode.SINHALA_PHONETIC,
      ),
    )
    assertEquals(
      KeyboardInputMode.ENGLISH,
      KeyboardLayoutManager.resolveInitialMode(
        InputFieldMode.EMAIL,
        KeyboardInputMode.SINHALA_WIJESEKARA,
      ),
    )
    assertEquals(
      KeyboardInputMode.SINHALA_WIJESEKARA,
      KeyboardLayoutManager.nextMode(KeyboardInputMode.SINHALA_PHONETIC),
    )
    assertEquals(
      KeyboardInputMode.ENGLISH,
      KeyboardLayoutManager.nextMode(KeyboardInputMode.SINHALA_WIJESEKARA),
    )
    assertEquals(
      KeyboardInputMode.SINHALA_PHONETIC,
      KeyboardLayoutManager.nextMode(KeyboardInputMode.ENGLISH),
    )
    assertTrue(KeyboardLayoutManager.definitionFor(KeyboardInputMode.SINHALA_PHONETIC).usesTransliteration)
    assertTrue(KeyboardLayoutManager.definitionFor(KeyboardInputMode.SINHALA_WIJESEKARA).isDirectSinhala)
  }
}
