package com.example.transliteration

/**
 * Offline rule-based Roman (Singlish) to Sinhala Unicode transliteration engine.
 * Combines curated dictionary lookup for exact common words with greedy longest-match
 * phonetic rules covering Sinhala vowels, pillam, consonants, sanyaka letters, and conjuncts.
 */
object SinhalaTransliterator {

  private const val HAL = "\u0DCA"
  private const val ZWJ = "\u200D"
  private const val RAKARANSAYA = "$HAL$ZWJ\u0DBB"
  private const val YANSAYA = "$HAL$ZWJ\u0DBA"

  /** Independent vowels used at word start or immediately following another vowel. */
  private val independentVowels: List<Pair<String, String>> =
    listOf(
      "aae" to "ඈ",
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

  /** Consonants ordered longest-match first to properly resolve aspirated & sanyaka clusters. */
  private val consonants: List<Pair<String, String>> =
    listOf(
      "nndh" to "ඬ",
      "nnd" to "ඳ",
      "nng" to "ඟ",
      "mmb" to "ඹ",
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
   * Returns ordered candidate suggestions for a single Roman word token.
   * Primary candidate is always first; the raw Roman token is included last as an escape hatch.
   */
  fun getCandidates(rawWord: String): List<String> {
    if (rawWord.isEmpty()) return emptyList()
    val candidates = LinkedHashSet<String>()
    val lower = rawWord.lowercase()

    SinhalaDictionary.exactWords[lower]?.forEach { candidates.add(it) }

    val phonetic = transliterateWord(rawWord)
    if (phonetic.isNotEmpty()) {
      candidates.add(phonetic)
    }

    // Add brief prefix suggestions from the dictionary when the user is mid-word
    if (candidates.size < 3 && lower.length >= 2) {
      SinhalaDictionary.findPrefixMatches(lower, limit = 2).forEach { candidates.add(it) }
    }

    // Preserve raw English input as a selectable fallback
    candidates.add(rawWord)
    return candidates.toList()
  }

  /** Converts a single Roman word token into its best Sinhala Unicode representation. */
  fun transliterateWord(rawWord: String): String {
    if (rawWord.isEmpty()) return ""
    val lower = rawWord.lowercase()
    SinhalaDictionary.exactWords[lower]?.firstOrNull()?.let {
      return it
    }
    return applyPhoneticRules(rawWord)
  }

  /**
   * Converts a full Roman phrase containing spaces and punctuation into Sinhala Unicode,
   * preserving whitespace and punctuation characters verbatim.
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
      if (ch.isLetter()) {
        word.append(ch)
      } else {
        flushWord()
        result.append(ch)
      }
    }
    flushWord()
    return result.toString()
  }

  /** Pure phonetic greedy longest-match transliteration without dictionary overrides. */
  internal fun applyPhoneticRules(word: String): String {
    val out = StringBuilder()
    var i = 0
    val len = word.length

    while (i < len) {
      // Pass through any non-letter character untouched
      if (!word[i].isLetter()) {
        out.append(word[i])
        i++
        continue
      }

      val consMatch = matchLongest(word, i, consonants)
      if (consMatch != null) {
        val (token, sinhalaCons) = consMatch
        i += token.length

        // Special anusvara/visarga signs do not take hal kirima or vowel pillam
        if (sinhalaCons == "ං" || sinhalaCons == "ඃ") {
          out.append(sinhalaCons)
          continue
        }

        // Check for optional rakaransaya ('r') or yansaya ('y') before a vowel
        var conjunct = ""
        if (i < len && word[i] == 'r' && i + 1 < len && startsWithVowel(word, i + 1) && token != "r") {
          conjunct = RAKARANSAYA
          i++
        } else if (
          i < len && word[i] == 'y' && i + 1 < len && startsWithVowel(word, i + 1) && token != "y"
        ) {
          conjunct = YANSAYA
          i++
        }

        val vowelMatch = matchLongest(word, i, dependentVowels)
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

      val indVowel = matchLongest(word, i, independentVowels)
      if (indVowel != null) {
        val (vToken, sinhalaVowel) = indVowel
        out.append(sinhalaVowel)
        i += vToken.length
        continue
      }

      out.append(word[i])
      i++
    }
    return out.toString()
  }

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
    // Fall back to case-insensitive matching for uppercase start-of-sentence input (e.g., "Mama")
    val lowerSlice = text.substring(startIndex).lowercase()
    for ((key, value) in table) {
      if (key == key.lowercase() && lowerSlice.startsWith(key)) {
        return key to value
      }
    }
    return null
  }
}
