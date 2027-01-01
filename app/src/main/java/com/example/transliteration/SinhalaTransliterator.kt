package com.example.transliteration

/** Confidence source used to rank local transliteration candidates cleanly. */
enum class CandidateSource {
  DICTIONARY_EXACT,
  PHONETIC,
  DICTIONARY_PREFIX,
  RAW_FALLBACK,
}

data class TransliterationCandidate(
  val text: String,
  val confidence: Float,
  val source: CandidateSource,
)

/**
 * Offline rule-based Roman (Singlish) to Sinhala Unicode transliteration engine.
 * Combines curated dictionary lookup for exact common words with greedy longest-match
 * phonetic rules covering Sinhala vowels, pillam, consonants, digraphs, sanyaka letters,
 * conjuncts, repeated-vowel collapsing, and ALL-CAPS/Title-Case normalization.
 */
object SinhalaTransliterator {

  private const val HAL = "\u0DCA"
  private const val ZWJ = "\u200D"
  private const val RAKARANSAYA = "$HAL$ZWJ\u0DBB"
  private const val YANSAYA = "$HAL$ZWJ\u0DBA"
  private const val MAX_SUGGESTIONS = 4

  /** Independent vowels used at word start or immediately following another vowel. */
  private val independentVowels: List<Pair<String, String>> =
    listOf(
      "aae" to "ඈ",
      "aee" to "ඈ",
      "aE" to "ඈ",
      "aa" to "ආ",
      "ae" to "ඇ",
      "ai" to "ඓ",
      "au" to "ඖ",
      "ou" to "ඖ",
      "ee" to "ඒ",
      "ii" to "ඊ",
      "oo" to "ඕ",
      "uu" to "ඌ",
      "A" to "ආ",
      "E" to "ඒ",
      "I" to "ඊ",
      "O" to "ඕ",
      "U" to "ඌ",
      "a" to "අ",
      "e" to "එ",
      "i" to "ඉ",
      "o" to "ඔ",
      "u" to "උ",
    )

  /** Dependent vowel signs (pillam) appended after a consonant base. Empty string = inherent 'a'. */
  private val dependentVowels: List<Pair<String, String>> =
    listOf(
      "aae" to "ෑ",
      "aee" to "ෑ",
      "aE" to "ෑ",
      "aa" to "ා",
      "ae" to "ැ",
      "ai" to "ෛ",
      "au" to "ෞ",
      "ou" to "ෞ",
      "ee" to "ේ",
      "ii" to "ී",
      "oo" to "ෝ",
      "uu" to "ූ",
      "A" to "ා",
      "E" to "ේ",
      "I" to "ී",
      "O" to "ෝ",
      "U" to "ූ",
      "a" to "",
      "e" to "ෙ",
      "i" to "ි",
      "o" to "ො",
      "u" to "ු",
    )

  /** Consonants ordered longest-match first to properly resolve digraphs, aspirated & sanyaka letters. */
  private val consonants: List<Pair<String, String>> =
    listOf(
      "nndh" to "ඬ",
      "nnd" to "ඳ",
      "nng" to "ඟ",
      "mmb" to "ඹ",
      "chh" to "ඡ",
      "gn" to "ඥ",
      "ny" to "ඤ",
      "ch" to "ච",
      "Ch" to "ඡ",
      "sh" to "ශ",
      "Sh" to "ෂ",
      "th" to "ත",
      "Th" to "ථ",
      "dh" to "ද",
      "Dh" to "ධ",
      "kh" to "ඛ",
      "gh" to "ඝ",
      "jh" to "ඣ",
      "ph" to "ඵ",
      "bh" to "භ",
      "ng" to "ං",
      "k" to "ක",
      "g" to "ග",
      "c" to "ච",
      "j" to "ජ",
      "t" to "ට",
      "T" to "ඨ",
      "d" to "ද",
      "D" to "ඩ",
      "n" to "න",
      "N" to "ණ",
      "p" to "ප",
      "P" to "ඵ",
      "f" to "ෆ",
      "F" to "ෆ",
      "b" to "බ",
      "B" to "භ",
      "m" to "ම",
      "y" to "ය",
      "r" to "ර",
      "l" to "ල",
      "ḷ" to "ළ",
      "L" to "ළ",
      "v" to "ව",
      "w" to "ව",
      "s" to "ස",
      "S" to "ෂ",
      "h" to "හ",
      "H" to "ඃ",
      "z" to "ස",
      "q" to "ක",
      "x" to "ක්‍ෂ",
    )

  /**
   * Returns confidence-ranked candidates for [rawWord].
   * Keeps the list concise (max 4 entries) and always preserves the raw Roman token as fallback.
   */
  fun getRankedCandidates(rawWord: String): List<TransliterationCandidate> {
    if (rawWord.isBlank()) return emptyList()
    val seen = LinkedHashSet<String>()
    val ranked = mutableListOf<TransliterationCandidate>()
    val lower = rawWord.lowercase()

    fun addCandidate(text: String, confidence: Float, source: CandidateSource) {
      if (text.isNotEmpty() && seen.add(text)) {
        ranked.add(TransliterationCandidate(text = text, confidence = confidence, source = source))
      }
    }

    // 1. Exact dictionary matches take top priority
    SinhalaDictionary.exactWords[lower]?.forEachIndexed { idx, word ->
      addCandidate(word, confidence = (1.0f - idx * 0.05f).coerceAtLeast(0.85f), CandidateSource.DICTIONARY_EXACT)
    }

    // 2. Phonetic conversion (for unknown words or alternate spelling)
    val phonetic = applyPhoneticRules(normalizeCaseForPhonetics(rawWord))
    if (phonetic.isNotEmpty() && phonetic != rawWord) {
      addCandidate(
        text = phonetic,
        confidence = if (ranked.isEmpty()) 0.85f else 0.72f,
        source = CandidateSource.PHONETIC,
      )
    }

    // 3. Up to 1-2 short prefix completions when user is mid-word and slots remain
    if (ranked.size < MAX_SUGGESTIONS - 1 && lower.length >= 2) {
      val remaining = (MAX_SUGGESTIONS - 1) - ranked.size
      SinhalaDictionary.findPrefixMatches(lower, limit = remaining).forEach { match ->
        addCandidate(match, confidence = 0.65f, CandidateSource.DICTIONARY_PREFIX)
      }
    }

    // 4. Trim before appending raw fallback so total never exceeds MAX_SUGGESTIONS
    val trimmed =
      if (ranked.size >= MAX_SUGGESTIONS) {
        ranked.take(MAX_SUGGESTIONS - 1).toMutableList()
      } else {
        ranked
      }
    if (trimmed.none { it.text == rawWord }) {
      trimmed.add(TransliterationCandidate(rawWord, confidence = 0.1f, source = CandidateSource.RAW_FALLBACK))
    }
    return trimmed
  }

  /**
   * Returns ordered candidate strings for the keyboard suggestion strip (max 4 entries).
   * Primary Sinhala candidate is first; raw Roman token is always preserved last as fallback.
   */
  fun getCandidates(rawWord: String): List<String> = getRankedCandidates(rawWord).map { it.text }

  /** Converts a single Roman word token into its best Sinhala Unicode representation. */
  fun transliterateWord(rawWord: String): String {
    if (rawWord.isEmpty()) return ""
    val lower = rawWord.lowercase()
    SinhalaDictionary.exactWords[lower]?.firstOrNull()?.let {
      return it
    }
    val converted = applyPhoneticRules(normalizeCaseForPhonetics(rawWord))
    return if (converted.isNotEmpty()) converted else rawWord
  }

  /**
   * Converts a full Roman phrase containing spaces and punctuation into Sinhala Unicode,
   * preserving whitespace, digits, and punctuation verbatim.
   */
  fun transliterateText(input: String): String {
    if (input.isEmpty()) return ""
    val result = StringBuilder()
    val word = StringBuilder()

    fun flushWord() {
      if (word.isNotEmpty()) {
        result.append(transliterateWord(word.toString()))
        word.clear()
      }
    }

    for (ch in input) {
      if (isTransliteratableLetter(ch)) {
        word.append(ch)
      } else {
        flushWord()
        result.append(ch)
      }
    }
    flushWord()
    return result.toString()
  }

  /**
   * Pure phonetic greedy longest-match transliteration without dictionary overrides.
   * Collapses excessive repeated vowels (e.g., "naaaa" -> "නා") to prevent broken combining marks.
   */
  internal fun applyPhoneticRules(rawWord: String): String {
    val word = normalizeCaseForPhonetics(rawWord)
    val collapsed = collapseExcessRepeatedVowels(word)
    val out = StringBuilder()
    var i = 0
    val len = collapsed.length

    while (i < len) {
      if (!isTransliteratableLetter(collapsed[i])) {
        out.append(collapsed[i])
        i++
        continue
      }

      val consMatch = matchLongest(collapsed, i, consonants)
      if (consMatch != null) {
        val (token, sinhalaCons) = consMatch
        i += token.length

        // Anusvara/visarga do not take hal kirima or vowel pillam
        if (sinhalaCons == "ං" || sinhalaCons == "ඃ") {
          out.append(sinhalaCons)
          continue
        }

        // Optional rakaransaya ('r') or yansaya ('y') before a vowel
        var conjunct = ""
        if (
          i < len &&
            collapsed[i].lowercaseChar() == 'r' &&
            i + 1 < len &&
            startsWithVowel(collapsed, i + 1) &&
            token.lowercase() != "r"
        ) {
          conjunct = RAKARANSAYA
          i++
        } else if (
          i < len &&
            collapsed[i].lowercaseChar() == 'y' &&
            i + 1 < len &&
            startsWithVowel(collapsed, i + 1) &&
            token.lowercase() != "y"
        ) {
          conjunct = YANSAYA
          i++
        }

        val vowelMatch = matchLongest(collapsed, i, dependentVowels)
        if (vowelMatch != null) {
          val (vToken, pillama) = vowelMatch
          out.append(sinhalaCons).append(conjunct).append(pillama)
          i += vToken.length
        } else {
          out.append(sinhalaCons)
          if (conjunct.isNotEmpty()) {
            out.append(conjunct)
          } else {
            out.append(HAL)
          }
        }
        continue
      }

      val indVowel = matchLongest(collapsed, i, independentVowels)
      if (indVowel != null) {
        val (vToken, sinhalaVowel) = indVowel
        out.append(sinhalaVowel)
        i += vToken.length
        continue
      }

      // Preserve unrecognized characters untouched rather than outputting corrupted glyphs
      out.append(collapsed[i])
      i++
    }
    return sanitizeCombiningMarks(out.toString())
  }

  /**
   * Normalizes ALL-CAPS (e.g. "MAMA") and Title-Case ("Tharindu", "Kohomada") to lowercase so
   * uppercase letters are not misread as retroflex/long markers, while keeping intentional
   * mixed-case Singlish (e.g. "maTa", "koLamba") intact.
   */
  private fun normalizeCaseForPhonetics(word: String): String {
    val letters = word.filter { it.isLetter() }
    if (letters.isEmpty()) return word
    val allUpper = letters.all { it.isUpperCase() }
    val titleCase = letters.first().isUpperCase() && letters.drop(1).all { it.isLowerCase() }
    return if (allUpper || titleCase) word.lowercase() else word
  }

  /**
   * Collapses runs of 3+ identical ASCII vowels into 2 (e.g. "naaaa" -> "naa", "koooo" -> "koo")
   * so elongated casual typing produces valid long Sinhala vowels without broken duplicate pillam.
   */
  private fun collapseExcessRepeatedVowels(word: String): String {
    if (word.length < 3) return word
    val sb = StringBuilder(word.length)
    var runChar = '\u0000'
    var runCount = 0
    for (ch in word) {
      val lower = ch.lowercaseChar()
      if (lower == 'a' || lower == 'e' || lower == 'i' || lower == 'o' || lower == 'u') {
        if (lower == runChar) {
          runCount++
          if (runCount <= 2) sb.append(ch)
        } else {
          runChar = lower
          runCount = 1
          sb.append(ch)
        }
      } else {
        runChar = '\u0000'
        runCount = 0
        sb.append(ch)
      }
    }
    return sb.toString()
  }

  /** Prevents adjacent duplicate Sinhala dependent vowel signs or duplicate hal kirima. */
  private fun sanitizeCombiningMarks(text: String): String {
    if (text.length < 2) return text
    val sb = StringBuilder(text.length)
    var prev: Char? = null
    for (ch in text) {
      val isMark = UnicodeGraphemeHelper.isSinhalaCombiningMark(ch)
      if (isMark && prev == ch) {
        continue
      }
      // Collapse consecutive dependent vowel signs (keep the first valid pillama)
      if (isDependentVowelSign(ch) && prev != null && isDependentVowelSign(prev)) {
        continue
      }
      sb.append(ch)
      prev = ch
    }
    return sb.toString()
  }

  private fun isDependentVowelSign(ch: Char): Boolean {
    val code = ch.code
    return code in 0x0DCF..0x0DDF || code in 0x0DF2..0x0DF3
  }

  private fun isTransliteratableLetter(ch: Char): Boolean =
    ch in 'a'..'z' || ch in 'A'..'Z' || ch == 'ḷ'

  private fun startsWithVowel(text: String, index: Int): Boolean =
    matchLongest(text, index, independentVowels) != null

  private fun matchLongest(
    text: String,
    startIndex: Int,
    table: List<Pair<String, String>>,
  ): Pair<String, String>? {
    for ((key, value) in table) {
      if (startIndex + key.length <= text.length && text.startsWith(key, startIndex)) {
        return key to value
      }
    }
    val lowerSlice = text.substring(startIndex).lowercase()
    for ((key, value) in table) {
      if (key == key.lowercase() && lowerSlice.startsWith(key)) {
        return key to value
      }
    }
    return null
  }
}
