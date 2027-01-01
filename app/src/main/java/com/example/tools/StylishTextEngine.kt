package com.example.tools

import androidx.compose.runtime.Immutable

/**
 * Decorative Unicode text style presets.
 * NOTE: These are Unicode codepoint substitutions (e.g. Mathematical Alphanumeric Symbols),
 * NOT true font changes. Unsupported scripts (including Sinhala) and emojis are preserved safely.
 */
enum class StylishTextStyle(
  val id: String,
  val displayName: String,
  val description: String,
) {
  NORMAL("normal", "Normal", "Original unmodified text"),
  BOLD("bold", "Bold", "Mathematical bold Unicode letters & digits"),
  ITALIC("italic", "Italic", "Mathematical italic Unicode letters"),
  BOLD_ITALIC("bold_italic", "Bold Italic", "Mathematical bold italic letters"),
  SANS_BOLD("sans_bold", "Sans Bold", "Sans-serif bold Unicode letters & digits"),
  SANS_ITALIC("sans_italic", "Sans Italic", "Sans-serif italic Unicode letters"),
  SANS_BOLD_ITALIC("sans_bold_italic", "Sans Bold Italic", "Sans-serif bold italic letters"),
  MONOSPACE("monospace", "Monospace", "Fixed-width monospace Unicode letters & digits"),
  SCRIPT("script", "Script", "Calligraphic script Unicode letters"),
  BOLD_SCRIPT("bold_script", "Bold Script", "Bold calligraphic script letters"),
  FRAKTUR("fraktur", "Fraktur", "Gothic / blackletter Unicode letters"),
  DOUBLE_STRUCK("double_struck", "Double-Struck", "Hollow blackboard bold letters & digits"),
  CIRCLED("circled", "Circled", "Enclosed circled letters & digits"),
  NEGATIVE_CIRCLED("negative_circled", "Dark Circled", "Filled dark-circle enclosed letters & digits"),
  SMALL_CAPS("small_caps", "Small Caps", "Unicode small-capital Latin approximations"),
  SPARKLE("sparkle", "Sparkle Frame", "Decorative star accents around text"),
}

@Immutable
data class StyledTextPreview(
  val style: StylishTextStyle,
  val text: String,
)

/**
 * Pure Kotlin, allocation-light, codepoint-safe Unicode text transformation engine.
 * - Preserves Sinhala (U+0D80..U+0DFF), ZWJ/ZWNJ, emojis, surrogate pairs, spaces, and punctuation.
 * - Only substitutes ASCII Latin letters (and digits where Unicode defines matching symbols).
 */
object StylishTextEngine {

  private const val SINHALA_START = 0x0D80
  private const val SINHALA_END = 0x0DFF

  private val scriptUpperExceptions =
    mapOf(
      'B' to 0x212C,
      'E' to 0x2130,
      'F' to 0x2131,
      'H' to 0x210B,
      'I' to 0x2110,
      'L' to 0x2112,
      'M' to 0x2133,
      'R' to 0x211B,
    )

  private val scriptLowerExceptions =
    mapOf(
      'e' to 0x212F,
      'g' to 0x210A,
      'o' to 0x2134,
    )

  private val frakturUpperExceptions =
    mapOf(
      'C' to 0x212D,
      'H' to 0x210C,
      'I' to 0x2111,
      'R' to 0x211C,
      'Z' to 0x2128,
    )

  private val doubleStruckUpperExceptions =
    mapOf(
      'C' to 0x2102,
      'H' to 0x210D,
      'N' to 0x2115,
      'P' to 0x2119,
      'Q' to 0x211A,
      'R' to 0x211D,
      'Z' to 0x2124,
    )

  private val smallCapsMap =
    mapOf(
      'a' to 'ᴀ', 'b' to 'ʙ', 'c' to 'ᴄ', 'd' to 'ᴅ', 'e' to 'ᴇ',
      'f' to 'ꜰ', 'g' to 'ɢ', 'h' to 'ʜ', 'i' to 'ɪ', 'j' to 'ᴊ',
      'k' to 'ᴋ', 'l' to 'ʟ', 'm' to 'ᴍ', 'n' to 'ɴ', 'o' to 'ᴏ',
      'p' to 'ᴘ', 'q' to 'ǫ', 'r' to 'ʀ', 's' to 'ꜱ', 't' to 'ᴛ',
      'u' to 'ᴜ', 'v' to 'ᴠ', 'w' to 'ᴡ', 'x' to 'x', 'y' to 'ʏ',
      'z' to 'ᴢ',
    )

  private val negativeCircledDigits =
    charArrayOf('⓿', '❶', '❷', '❸', '❹', '❺', '❻', '❼', '❽', '❾')

  /** Transforms input safely by Unicode codepoint; leaves Sinhala & emojis untouched. */
  fun transform(input: String, style: StylishTextStyle): String {
    if (input.isEmpty() || style == StylishTextStyle.NORMAL) return input
    if (style == StylishTextStyle.SPARKLE) {
      val trimmed = input.trim()
      if (trimmed.isEmpty()) return input
      if (containsOnlySinhalaOrMarks(trimmed)) return input
      return "✦ $trimmed ✦"
    }

    val sb = StringBuilder(input.length * 2)
    var index = 0
    while (index < input.length) {
      val cp = input.codePointAt(index)
      index += Character.charCount(cp)

      if (cp in SINHALA_START..SINHALA_END || cp == 0x200D || cp == 0x200C) {
        sb.appendCodePoint(cp)
      } else if (cp in 'A'.code..'Z'.code || cp in 'a'.code..'z'.code || cp in '0'.code..'9'.code) {
        val mapped = mapAsciiCodePoint(cp.toChar(), style)
        sb.appendCodePoint(mapped)
      } else {
        // Preserve emojis, combining marks, punctuation, spaces, and non-Latin scripts verbatim.
        sb.appendCodePoint(cp)
      }
    }
    return sb.toString()
  }

  /** Generates previews for every supported style at once. */
  fun generateAll(input: String): List<StyledTextPreview> =
    StylishTextStyle.entries.map { style ->
      StyledTextPreview(style = style, text = transform(input, style))
    }

  /** Returns true when input contains any Sinhala Unicode character (U+0D80..U+0DFF). */
  fun containsSinhala(input: String): Boolean {
    var i = 0
    while (i < input.length) {
      val cp = input.codePointAt(i)
      if (cp in SINHALA_START..SINHALA_END) return true
      i += Character.charCount(cp)
    }
    return false
  }

  private fun containsOnlySinhalaOrMarks(input: String): Boolean {
    var i = 0
    var sawSinhala = false
    while (i < input.length) {
      val cp = input.codePointAt(i)
      i += Character.charCount(cp)
      if (cp in SINHALA_START..SINHALA_END) {
        sawSinhala = true
      } else if (cp in 'A'.code..'Z'.code || cp in 'a'.code..'z'.code || cp in '0'.code..'9'.code) {
        return false
      }
    }
    return sawSinhala
  }

  private fun mapAsciiCodePoint(ch: Char, style: StylishTextStyle): Int =
    when (style) {
      StylishTextStyle.NORMAL,
      StylishTextStyle.SPARKLE -> ch.code
      StylishTextStyle.BOLD ->
        when (ch) {
          in 'A'..'Z' -> 0x1D400 + (ch - 'A')
          in 'a'..'z' -> 0x1D41A + (ch - 'a')
          in '0'..'9' -> 0x1D7CE + (ch - '0')
          else -> ch.code
        }
      StylishTextStyle.ITALIC ->
        when (ch) {
          in 'A'..'Z' -> 0x1D434 + (ch - 'A')
          'h' -> 0x210E // Planck constant fills the reserved hole in Mathematical Italic
          in 'a'..'z' -> 0x1D44E + (ch - 'a')
          else -> ch.code
        }
      StylishTextStyle.BOLD_ITALIC ->
        when (ch) {
          in 'A'..'Z' -> 0x1D468 + (ch - 'A')
          in 'a'..'z' -> 0x1D482 + (ch - 'a')
          else -> ch.code
        }
      StylishTextStyle.SANS_BOLD ->
        when (ch) {
          in 'A'..'Z' -> 0x1D5D4 + (ch - 'A')
          in 'a'..'z' -> 0x1D5EE + (ch - 'a')
          in '0'..'9' -> 0x1D7EC + (ch - '0')
          else -> ch.code
        }
      StylishTextStyle.SANS_ITALIC ->
        when (ch) {
          in 'A'..'Z' -> 0x1D608 + (ch - 'A')
          in 'a'..'z' -> 0x1D622 + (ch - 'a')
          else -> ch.code
        }
      StylishTextStyle.SANS_BOLD_ITALIC ->
        when (ch) {
          in 'A'..'Z' -> 0x1D63C + (ch - 'A')
          in 'a'..'z' -> 0x1D656 + (ch - 'a')
          else -> ch.code
        }
      StylishTextStyle.MONOSPACE ->
        when (ch) {
          in 'A'..'Z' -> 0x1D670 + (ch - 'A')
          in 'a'..'z' -> 0x1D68A + (ch - 'a')
          in '0'..'9' -> 0x1D7F6 + (ch - '0')
          else -> ch.code
        }
      StylishTextStyle.SCRIPT ->
        when (ch) {
          in 'A'..'Z' -> scriptUpperExceptions[ch] ?: (0x1D49C + (ch - 'A'))
          in 'a'..'z' -> scriptLowerExceptions[ch] ?: (0x1D4B6 + (ch - 'a'))
          else -> ch.code
        }
      StylishTextStyle.BOLD_SCRIPT ->
        when (ch) {
          in 'A'..'Z' -> 0x1D4D0 + (ch - 'A')
          in 'a'..'z' -> 0x1D4EA + (ch - 'a')
          else -> ch.code
        }
      StylishTextStyle.FRAKTUR ->
        when (ch) {
          in 'A'..'Z' -> frakturUpperExceptions[ch] ?: (0x1D504 + (ch - 'A'))
          in 'a'..'z' -> 0x1D51E + (ch - 'a')
          else -> ch.code
        }
      StylishTextStyle.DOUBLE_STRUCK ->
        when (ch) {
          in 'A'..'Z' -> doubleStruckUpperExceptions[ch] ?: (0x1D538 + (ch - 'A'))
          in 'a'..'z' -> 0x1D552 + (ch - 'a')
          in '0'..'9' -> 0x1D7D8 + (ch - '0')
          else -> ch.code
        }
      StylishTextStyle.CIRCLED ->
        when (ch) {
          in 'A'..'Z' -> 0x24B6 + (ch - 'A')
          in 'a'..'z' -> 0x24D0 + (ch - 'a')
          '0' -> 0x24EA
          in '1'..'9' -> 0x2460 + (ch - '1')
          else -> ch.code
        }
      StylishTextStyle.NEGATIVE_CIRCLED ->
        when (ch) {
          in 'A'..'Z' -> 0x1F150 + (ch - 'A')
          in 'a'..'z' -> 0x1F150 + (ch - 'a')
          in '0'..'9' -> negativeCircledDigits[ch - '0'].code
          else -> ch.code
        }
      StylishTextStyle.SMALL_CAPS ->
        when (ch) {
          in 'a'..'z' -> (smallCapsMap[ch] ?: ch).code
          else -> ch.code // Keep uppercase capitals intact for authentic small-caps look
        }
    }
}
