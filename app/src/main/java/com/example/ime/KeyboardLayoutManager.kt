package com.example.ime

import com.example.ime.ui.KeyboardData
import com.example.settings.KeyboardInputMode

/** Metadata descriptor for a primary keyboard input layout. */
interface KeyboardLayoutDefinition {
  val mode: KeyboardInputMode
  val title: String
  val shortLabel: String
  val usesTransliteration: Boolean
  val isDirectSinhala: Boolean
}

object SinhalaPhoneticLayout : KeyboardLayoutDefinition {
  override val mode: KeyboardInputMode = KeyboardInputMode.SINHALA_PHONETIC
  override val title: String = "Sinhala Phonetic (Singlish)"
  override val shortLabel: String = "සිං"
  override val usesTransliteration: Boolean = true
  override val isDirectSinhala: Boolean = false

  val row1: List<String> = KeyboardData.letterRow1
  val row2: List<String> = KeyboardData.letterRow2
  val row3: List<String> = KeyboardData.letterRow3
}

object SinhalaWijesekaraLayout : KeyboardLayoutDefinition {
  override val mode: KeyboardInputMode = KeyboardInputMode.SINHALA_WIJESEKARA
  override val title: String = "Sinhala Wijesekara (SLS 1134)"
  override val shortLabel: String = "විජේ"
  override val usesTransliteration: Boolean = false
  override val isDirectSinhala: Boolean = true

  val row1: List<WijesekaraKey> = WijesekaraLayout.row1
  val row2: List<WijesekaraKey> = WijesekaraLayout.row2
  val row3: List<WijesekaraKey> = WijesekaraLayout.row3
  val quickBar: List<WijesekaraKey> = WijesekaraLayout.quickBar
  val allKeys: List<WijesekaraKey> = WijesekaraLayout.allKeys
}

object EnglishQwertyLayout : KeyboardLayoutDefinition {
  override val mode: KeyboardInputMode = KeyboardInputMode.ENGLISH
  override val title: String = "English (US)"
  override val shortLabel: String = "EN"
  override val usesTransliteration: Boolean = false
  override val isDirectSinhala: Boolean = false

  val row1: List<String> = KeyboardData.letterRow1
  val row2: List<String> = KeyboardData.letterRow2
  val row3: List<String> = KeyboardData.letterRow3
}

/**
 * Central coordinator for Yaka Keyboard's three primary layouts:
 * Sinhala Phonetic, Sinhala Wijesekara, and English QWERTY.
 */
object KeyboardLayoutManager {
  val allLayouts: List<KeyboardLayoutDefinition> =
    listOf(SinhalaPhoneticLayout, SinhalaWijesekaraLayout, EnglishQwertyLayout)

  fun definitionFor(mode: KeyboardInputMode): KeyboardLayoutDefinition =
    when (mode) {
      KeyboardInputMode.SINHALA_PHONETIC -> SinhalaPhoneticLayout
      KeyboardInputMode.SINHALA_WIJESEKARA -> SinhalaWijesekaraLayout
      KeyboardInputMode.ENGLISH -> EnglishQwertyLayout
    }

  /** Selects the safe initial input mode for the given Android editor field type. */
  fun resolveInitialMode(
    fieldMode: InputFieldMode,
    preferredMode: KeyboardInputMode,
  ): KeyboardInputMode =
    when (fieldMode) {
      InputFieldMode.TEXT -> preferredMode
      InputFieldMode.PASSWORD,
      InputFieldMode.NUMBER_PASSWORD,
      InputFieldMode.EMAIL,
      InputFieldMode.URL,
      InputFieldMode.NUMBER,
      InputFieldMode.PHONE -> KeyboardInputMode.ENGLISH
    }

  /** Cycles cleanly: Sinhala Phonetic -> Sinhala Wijesekara -> English -> Sinhala Phonetic. */
  fun nextMode(current: KeyboardInputMode): KeyboardInputMode = current.next()

  /** Toggles between English and the user's preferred Sinhala layout. */
  fun toggleSinhalaEnglish(
    current: KeyboardInputMode,
    preferredMode: KeyboardInputMode,
  ): KeyboardInputMode =
    if (current == KeyboardInputMode.ENGLISH) {
      if (preferredMode == KeyboardInputMode.SINHALA_WIJESEKARA) {
        KeyboardInputMode.SINHALA_WIJESEKARA
      } else {
        KeyboardInputMode.SINHALA_PHONETIC
      }
    } else {
      KeyboardInputMode.ENGLISH
    }
}
