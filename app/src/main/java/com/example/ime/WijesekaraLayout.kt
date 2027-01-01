package com.example.ime

/**
 * Standard Sri Lankan SLS 1134 Sinhala Wijesekara keyboard layout mapping.
 * Each key defines its normal Unicode output and its Shift-layer Unicode output.
 */
data class WijesekaraKey(
  val id: String,
  val normal: String,
  val shifted: String,
  val normalLabel: String = normal,
  val shiftedLabel: String = shifted,
) {
  fun output(isShifted: Boolean): String = if (isShifted) shifted else normal

  fun label(isShifted: Boolean): String = if (isShifted) shiftedLabel else normalLabel

  fun secondaryLabel(isShifted: Boolean): String = if (isShifted) normalLabel else shiftedLabel
}

object WijesekaraLayout {
  const val HAL = "\u0DCA"
  const val KOMBUWA = "\u0DD9"
  const val AELA_PILLA = "\u0DCF"
  const val KET_AEDA_PILLA = "\u0DD0"
  const val DIGA_AEDA_PILLA = "\u0DD1"
  const val ISPILIA = "\u0DD2"
  const val DIGA_ISPILIA = "\u0DD3"
  const val PAPILIA = "\u0DD4"
  const val DIGA_PAPILIA = "\u0DD6"
  const val GAYANUKITTA = "\u0DDF"
  const val GAETA_PILLA = "\u0DD8"
  const val ZWJ = "\u200D"

  /** Row 1 (QWERTY row positions: q w e r t y u i o p) */
  val row1: List<WijesekaraKey> =
    listOf(
      WijesekaraKey("q", normal = "\u0DD4", shifted = "\u0DD6", normalLabel = "ු", shiftedLabel = "ූ"),
      WijesekaraKey("w", normal = "\u0D85", shifted = "\u0D8B", normalLabel = "අ", shiftedLabel = "උ"),
      WijesekaraKey("e", normal = "\u0DD0", shifted = "\u0DD1", normalLabel = "ැ", shiftedLabel = "ෑ"),
      WijesekaraKey("r", normal = "\u0DBB", shifted = "\u0DD8", normalLabel = "ර", shiftedLabel = "ෘ"),
      WijesekaraKey("t", normal = "\u0D91", shifted = "\u0D94", normalLabel = "එ", shiftedLabel = "ඔ"),
      WijesekaraKey("y", normal = "\u0DC4", shifted = "\u0DC1", normalLabel = "හ", shiftedLabel = "ශ"),
      WijesekaraKey("u", normal = "\u0DB8", shifted = "\u0DB9", normalLabel = "ම", shiftedLabel = "ඹ"),
      WijesekaraKey("i", normal = "\u0DC3", shifted = "\u0DC2", normalLabel = "ස", shiftedLabel = "ෂ"),
      WijesekaraKey("o", normal = "\u0DAF", shifted = "\u0DB0", normalLabel = "ද", shiftedLabel = "ධ"),
      WijesekaraKey("p", normal = "\u0DA0", shifted = "\u0DA1", normalLabel = "ච", shiftedLabel = "ඡ"),
    )

  /** Row 2 (ASDF row positions: a s d f g h j k l ;) */
  val row2: List<WijesekaraKey> =
    listOf(
      WijesekaraKey("a", normal = "\u0DCA", shifted = "\u0DDF", normalLabel = "්", shiftedLabel = "ෟ"),
      WijesekaraKey("s", normal = "\u0DD2", shifted = "\u0DD3", normalLabel = "ි", shiftedLabel = "ී"),
      WijesekaraKey("d", normal = "\u0DCF", shifted = "\u0DD8", normalLabel = "ා", shiftedLabel = "ෘ"),
      WijesekaraKey("f", normal = "\u0DD9", shifted = "\u0DC6", normalLabel = "ෙ", shiftedLabel = "ෆ"),
      WijesekaraKey("g", normal = "\u0DA7", shifted = "\u0DA8", normalLabel = "ට", shiftedLabel = "ඨ"),
      WijesekaraKey("h", normal = "\u0DBA", shifted = "$HAL$ZWJ\u0DBA", normalLabel = "ය", shiftedLabel = "්‍ය"),
      WijesekaraKey("j", normal = "\u0DC0", shifted = "\u0DC5", normalLabel = "ව", shiftedLabel = "ළ"),
      WijesekaraKey("k", normal = "\u0DB1", shifted = "\u0DAB", normalLabel = "න", shiftedLabel = "ණ"),
      WijesekaraKey("l", normal = "\u0D9A", shifted = "\u0D9B", normalLabel = "ක", shiftedLabel = "ඛ"),
      WijesekaraKey("semi", normal = "\u0DAD", shifted = "\u0DAE", normalLabel = "ත", shiftedLabel = "ථ"),
    )

  /** Row 3 (ZXCV row positions: z x c v b n m + ග/ඝ for unshifted SLS 1134 comfort) */
  val row3: List<WijesekaraKey> =
    listOf(
      WijesekaraKey("z", normal = "\u0DA2", shifted = "\u0DA3", normalLabel = "ජ", shiftedLabel = "ඣ"),
      WijesekaraKey("x", normal = "\u0D82", shifted = "\u0D83", normalLabel = "ං", shiftedLabel = "ඃ"),
      WijesekaraKey("c", normal = "\u0DA9", shifted = "\u0DAA", normalLabel = "ඩ", shiftedLabel = "ඪ"),
      WijesekaraKey("v", normal = "\u0D89", shifted = "\u0D8A", normalLabel = "ඉ", shiftedLabel = "ඊ"),
      WijesekaraKey("b", normal = "\u0DB6", shifted = "\u0DB7", normalLabel = "බ", shiftedLabel = "භ"),
      WijesekaraKey("n", normal = "\u0DB4", shifted = "\u0DB5", normalLabel = "ප", shiftedLabel = "ඵ"),
      WijesekaraKey("m", normal = "\u0DBD", shifted = "\u0DC5", normalLabel = "ල", shiftedLabel = "ළ"),
      WijesekaraKey("dot_ga", normal = "\u0D9C", shifted = "\u0D9D", normalLabel = "ග", shiftedLabel = "ඝ"),
    )

  /** Extra quick-access Wijesekara vowels, sanyaka & conjunct bar shown above rows in Wijesekara mode. */
  val quickBar: List<WijesekaraKey> =
    listOf(
      WijesekaraKey("w_gn", normal = "\u0DA5", shifted = "\u0DA4", normalLabel = "ඥ", shiftedLabel = "ඤ"),
      WijesekaraKey("w_gh", normal = "\u0D9D", shifted = "\u0D9F", normalLabel = "ඝ", shiftedLabel = "ඟ"),
      WijesekaraKey("w_nd", normal = "\u0DB3", shifted = "\u0DAC", normalLabel = "ඳ", shiftedLabel = "ඬ"),
      WijesekaraKey("w_rak", normal = "$HAL$ZWJ\u0DBB", shifted = "\u0DBB$HAL$ZWJ", normalLabel = "්‍ර", shiftedLabel = "ර්"),
      WijesekaraKey("w_yan", normal = "$HAL$ZWJ\u0DBA", shifted = "\u0DC6", normalLabel = "්‍ය", shiftedLabel = "ෆ"),
      WijesekaraKey("w_aa", normal = "\u0D86", shifted = "\u0D87", normalLabel = "ආ", shiftedLabel = "ඇ"),
      WijesekaraKey("w_aee", normal = "\u0D88", shifted = "\u0D92", normalLabel = "ඈ", shiftedLabel = "ඒ"),
      WijesekaraKey("w_ai", normal = "\u0D93", shifted = "\u0D95", normalLabel = "ඓ", shiftedLabel = "ඕ"),
      WijesekaraKey("w_au", normal = "\u0D96", shifted = "\u0D8C", normalLabel = "ඖ", shiftedLabel = "ඌ"),
      WijesekaraKey("w_ch", normal = "\u0DA6", shifted = "\u0D9E", normalLabel = "ඦ", shiftedLabel = "ඞ"),
    )

  /** All keys indexed for mapping verification and tests. */
  val allKeys: List<WijesekaraKey> = row1 + row2 + row3 + quickBar
}
