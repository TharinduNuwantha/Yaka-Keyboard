package com.example.transliteration

import java.text.BreakIterator
import java.util.Locale

/**
 * Unicode-aware helper for safe deletion of Sinhala grapheme clusters (base consonant +
 * combining pillam/hal kirima + ZWJ conjuncts like රකාරාංශය/යංශය) and multi-codepoint emojis.
 */
object UnicodeGraphemeHelper {

  private const val ZWJ = '\u200D'
  private const val ZWNJ = '\u200C'

  /**
   * Returns the number of UTF-16 code units to delete from the end of [textBeforeCursor]
   * so an entire Sinhala syllable/combining sequence or emoji grapheme cluster is removed cleanly.
   */
  fun lengthOfLastGraphemeCluster(textBeforeCursor: CharSequence): Int {
    if (textBeforeCursor.isEmpty()) return 0
    val str = textBeforeCursor.toString()

    // Use locale-aware BreakIterator as the primary boundary detector
    val iterator = BreakIterator.getCharacterInstance(Locale.forLanguageTag("si-LK"))
    iterator.setText(str)
    val end = iterator.last()
    val prev = iterator.previous()
    var count = if (prev != BreakIterator.DONE) end - prev else 1

    // Safeguard Sinhala combining marks & ZWJ conjuncts across older ICU implementations
    var startIndex = (str.length - count).coerceAtLeast(0)
    while (startIndex > 0) {
      val chBefore = str[startIndex - 1]
      val chAt = str[startIndex]
      if (isSinhalaCombiningMark(chAt) || chAt == ZWJ || chAt == ZWNJ || chBefore == ZWJ) {
        startIndex--
        // Step back over an entire surrogate pair if encountered
        if (startIndex > 0 && Character.isLowSurrogate(str[startIndex]) && Character.isHighSurrogate(str[startIndex - 1])) {
          startIndex--
        }
      } else {
        break
      }
    }
    return (str.length - startIndex).coerceAtLeast(1)
  }

  /** Returns true if [ch] is a Sinhala dependent vowel sign, hal kirima, anusvara, or visarga. */
  fun isSinhalaCombiningMark(ch: Char): Boolean {
    val code = ch.code
    return code in 0x0D82..0x0D83 || code in 0x0DCA..0x0DDF || code in 0x0DF2..0x0DF3
  }
}
