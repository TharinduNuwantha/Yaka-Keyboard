package com.example

import com.example.transliteration.CandidateSource
import com.example.transliteration.SinhalaDictionary
import com.example.transliteration.SinhalaTransliterator
import com.example.transliteration.UnicodeGraphemeHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SinhalaTransliteratorTest {

  @Test
  fun allMandatoryDictionaryExamplesConvertAccurately() {
    val mandatoryCases =
      listOf(
        "mama" to "මම",
        "oyaa" to "ඔයා",
        "oya" to "ඔයා",
        "amma" to "අම්මා",
        "thaththa" to "තාත්තා",
        "kohomada" to "කොහොමද",
        "ayubowan" to "ආයුබෝවන්",
        "mage" to "මගේ",
        "oyaage" to "ඔයාගේ",
        "api" to "අපි",
        "ape" to "අපේ",
        "hari" to "හරි",
        "hodai" to "හොඳයි",
        "lassanai" to "ලස්සනයි",
        "mokakda" to "මොකක්ද",
        "mokada" to "මොකද",
        "ehema" to "එහෙම",
        "na" to "නෑ",
        "ow" to "ඔව්",
        "issarahata" to "ඉස්සරහට",
        "suba" to "සුබ",
        "dawasak" to "දවසක්",
        "podi" to "පොඩි",
        "loku" to "ලොකු",
        "gedara" to "ගෙදර",
        "kaemathi" to "කැමති",
      )

    mandatoryCases.forEach { (roman, expectedSinhala) ->
      assertEquals(
        "Failed dictionary conversion for '$roman'",
        expectedSinhala,
        SinhalaTransliterator.transliterateWord(roman),
      )
    }
    assertTrue("Expected curated offline dictionary with >= 250 entries", SinhalaDictionary.entryCount >= 250)
  }

  @Test
  fun continuousSentencesAndMultiWordPhrasesConvertCleanly() {
    assertEquals("මම ගෙදර යනවා", SinhalaTransliterator.transliterateText("mama gedara yanawa"))
    assertEquals("කොහොමද ඔයාට", SinhalaTransliterator.transliterateText("kohomada oyata"))
    assertEquals("සුබ උදෑසනක්", SinhalaTransliterator.transliterateText("suba udasanak"))
    assertEquals("සුබ දවසක්", SinhalaTransliterator.transliterateText("suba dawasak"))
    assertEquals("මගේ නම තරින්දු", SinhalaTransliterator.transliterateText("mage nama tharindu"))
  }

  @Test
  fun vowelsAndDigraphsAndRetroflexLettersConvertCorrectly() {
    // Independent vowels
    assertEquals("අ", SinhalaTransliterator.applyPhoneticRules("a"))
    assertEquals("ආ", SinhalaTransliterator.applyPhoneticRules("aa"))
    assertEquals("ඇ", SinhalaTransliterator.applyPhoneticRules("ae"))
    assertEquals("ඈ", SinhalaTransliterator.applyPhoneticRules("aee"))
    assertEquals("ඉ", SinhalaTransliterator.applyPhoneticRules("i"))
    assertEquals("ඊ", SinhalaTransliterator.applyPhoneticRules("ii"))
    assertEquals("උ", SinhalaTransliterator.applyPhoneticRules("u"))
    assertEquals("ඌ", SinhalaTransliterator.applyPhoneticRules("uu"))
    assertEquals("එ", SinhalaTransliterator.applyPhoneticRules("e"))
    assertEquals("ඒ", SinhalaTransliterator.applyPhoneticRules("ee"))
    assertEquals("ඓ", SinhalaTransliterator.applyPhoneticRules("ai"))
    assertEquals("ඔ", SinhalaTransliterator.applyPhoneticRules("o"))
    assertEquals("ඕ", SinhalaTransliterator.applyPhoneticRules("oo"))
    assertEquals("ඖ", SinhalaTransliterator.applyPhoneticRules("au"))

    // Digraphs, sanyaka & retroflex ḷ
    assertEquals("ඡ", SinhalaTransliterator.applyPhoneticRules("chha"))
    assertEquals("ච", SinhalaTransliterator.applyPhoneticRules("cha"))
    assertEquals("ඛ", SinhalaTransliterator.applyPhoneticRules("kha"))
    assertEquals("ඝ", SinhalaTransliterator.applyPhoneticRules("gha"))
    assertEquals("ඣ", SinhalaTransliterator.applyPhoneticRules("jha"))
    assertEquals("ඤ", SinhalaTransliterator.applyPhoneticRules("nya"))
    assertEquals("ඵ", SinhalaTransliterator.applyPhoneticRules("pha"))
    assertEquals("භ", SinhalaTransliterator.applyPhoneticRules("bha"))
    assertEquals("ශ", SinhalaTransliterator.applyPhoneticRules("sha"))
    assertEquals("පළ", SinhalaTransliterator.applyPhoneticRules("paḷa"))
    assertEquals("ප්‍රිය", SinhalaTransliterator.applyPhoneticRules("priya"))
    assertEquals("කෑම", SinhalaTransliterator.applyPhoneticRules("kaeema"))
  }

  @Test
  fun uppercaseTitleCaseAndMixedCaseSinglishHandledProperly() {
    // Regression: ALL-CAPS "MAMA" must NOT treat uppercase 'A' as long 'ා' (මාමා)
    assertEquals("මම", SinhalaTransliterator.transliterateWord("MAMA"))
    assertEquals("මම", SinhalaTransliterator.applyPhoneticRules("MAMA"))
    assertEquals("කොහොමද", SinhalaTransliterator.transliterateWord("KOHOMADA"))
    assertEquals("තරින්දු", SinhalaTransliterator.transliterateWord("Tharindu"))
    // Intentional mixed case preserves retroflex 'L' (ළ)
    assertEquals("පළ", SinhalaTransliterator.applyPhoneticRules("paLa"))
  }

  @Test
  fun repeatedVowelsCollapseWithoutBrokenDuplicatePillam() {
    val elongated = SinhalaTransliterator.applyPhoneticRules("naaaa")
    assertEquals("නා", elongated)
    assertFalse("Must never emit duplicate vowel sign ාා", elongated.contains("\u0DCF\u0DCF"))

    val elongatedEnding = SinhalaTransliterator.applyPhoneticRules("kohomadaaa")
    assertEquals("කොහොමදා", elongatedEnding)
    assertFalse(elongatedEnding.contains("\u0DCF\u0DCF"))
  }

  @Test
  fun emptyInputSpacesUnknownWordsAndPunctuationAreSafe() {
    assertEquals("", SinhalaTransliterator.transliterateWord(""))
    assertEquals("", SinhalaTransliterator.transliterateText(""))
    assertEquals("   ", SinhalaTransliterator.transliterateText("   "))
    assertTrue(SinhalaTransliterator.getCandidates("").isEmpty())
    assertTrue(SinhalaTransliterator.getCandidates("   ").isEmpty())

    // Unknown word uses phonetic rules and keeps raw fallback
    val unknown = SinhalaTransliterator.getRankedCandidates("samanala")
    assertEquals("සමනල", unknown.first().text)
    assertEquals(CandidateSource.PHONETIC, unknown.first().source)
    assertEquals("samanala", unknown.last().text)
    assertEquals(CandidateSource.RAW_FALLBACK, unknown.last().source)
    assertTrue(unknown.size <= 4)

    // Exact punctuation preservation
    assertEquals(
      "ආයුබෝවන්, කොහොමද? මම හොඳයි!",
      SinhalaTransliterator.transliterateText("ayubowan, kohomada? mama hodai!"),
    )
    assertEquals("12345", SinhalaTransliterator.transliterateText("12345"))
  }

  @Test
  fun rankedCandidatesPrioritizeDictionaryAndStayCompact() {
    val ranked = SinhalaTransliterator.getRankedCandidates("mama")
    assertEquals("මම", ranked.first().text)
    assertEquals(CandidateSource.DICTIONARY_EXACT, ranked.first().source)
    assertEquals(1.0f, ranked.first().confidence, 0.001f)
    assertTrue("Suggestions should remain compact (<= 4)", ranked.size <= 4)
    assertEquals("mama", ranked.last().text)
    assertEquals(CandidateSource.RAW_FALLBACK, ranked.last().source)
  }

  @Test
  fun unicodeGraphemeHelperDeletesFullSinhalaClustersAndEmojis() {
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
    // Empty string = 0
    assertEquals(0, UnicodeGraphemeHelper.lengthOfLastGraphemeCluster(""))
  }
}
