package com.example

import com.example.transliteration.SinhalaTransliterator
import com.example.transliteration.UnicodeGraphemeHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SinhalaTransliteratorTest {

  @Test
  fun requestedCoreExamplesTransliterateAccurately() {
    assertEquals("මම", SinhalaTransliterator.transliterateWord("mama"))
    assertEquals("අම්මා", SinhalaTransliterator.transliterateWord("amma"))
    assertEquals("කොහොමද", SinhalaTransliterator.transliterateWord("kohomada"))
    assertEquals("ආයුබෝවන්", SinhalaTransliterator.transliterateWord("ayubowan"))
    assertEquals("මගේ", SinhalaTransliterator.transliterateWord("mage"))
    assertEquals("සුබ දවසක්", SinhalaTransliterator.transliterateText("suba dawasak"))
  }

  @Test
  fun phoneticRulesHandleWordsOutsideDictionary() {
    // Novel Singlish syllables should convert cleanly without dictionary entries
    assertEquals("කපට", SinhalaTransliterator.applyPhoneticRules("kapata"))
    assertEquals("සමනල", SinhalaTransliterator.applyPhoneticRules("samanala"))
    assertEquals("රත්නපුර", SinhalaTransliterator.applyPhoneticRules("rathnapura"))
    assertEquals("ගෙදර", SinhalaTransliterator.applyPhoneticRules("gedara"))
    assertEquals("ප්‍රිය", SinhalaTransliterator.applyPhoneticRules("priya"))
    assertEquals("ආ", SinhalaTransliterator.applyPhoneticRules("aa"))
    assertEquals("ඇ", SinhalaTransliterator.applyPhoneticRules("ae"))
  }

  @Test
  fun candidatesIncludePrimarySinhalaAndRawFallback() {
    val candidates = SinhalaTransliterator.getCandidates("mama")
    assertEquals("මම", candidates.first())
    assertTrue(candidates.contains("මාමා"))
    assertEquals("mama", candidates.last())
  }

  @Test
  fun transliterateTextPreservesPunctuationAndSpaces() {
    assertEquals(
      "ආයුබෝවන්, කොහොමද?",
      SinhalaTransliterator.transliterateText("ayubowan, kohomada?"),
    )
    assertEquals(
      "මම හොඳයි!",
      SinhalaTransliterator.transliterateText("mama hondai!"),
    )
  }

  @Test
  fun unicodeGraphemeHelperDeletesFullSinhalaClusters() {
    // "ගෙ" = ග + ෙ (2 UTF-16 code units)
    assertEquals(2, UnicodeGraphemeHelper.lengthOfLastGraphemeCluster("මගෙ"))
    // "ක්" = ක + ් (2 UTF-16 code units)
    assertEquals(2, UnicodeGraphemeHelper.lengthOfLastGraphemeCluster("දවසක්"))
    // "ප්‍ර" = ප + ් + ZWJ + ර (4 UTF-16 code units)
    assertEquals(4, UnicodeGraphemeHelper.lengthOfLastGraphemeCluster("ප\u0DCA\u200Dර"))
    // Surrogate-pair emoji "😀" = 2 UTF-16 code units
    assertEquals(2, UnicodeGraphemeHelper.lengthOfLastGraphemeCluster("hi 😀"))
    // Simple ASCII char = 1
    assertEquals(1, UnicodeGraphemeHelper.lengthOfLastGraphemeCluster("abc"))
  }
}
