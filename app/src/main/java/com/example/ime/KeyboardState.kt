package com.example.ime

import com.example.settings.KeyboardLanguage
import com.example.settings.ThemeMode

enum class InputFieldMode {
  TEXT,
  PASSWORD,
  NUMBER_PASSWORD,
  EMAIL,
  URL,
  NUMBER,
  PHONE,
}

enum class KeyboardLayout {
  LETTERS,
  SYMBOLS_1,
  SYMBOLS_2,
  EMOJI,
}

enum class ShiftState {
  OFF,
  SHIFTED,
  CAPS_LOCK,
}

enum class EnterAction {
  ENTER,
  DONE,
  SEARCH,
  SEND,
  GO,
  NEXT,
}

data class KeyboardUiState(
  val language: KeyboardLanguage = KeyboardLanguage.SINHALA,
  val preferredLanguage: KeyboardLanguage = KeyboardLanguage.SINHALA,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val fieldMode: InputFieldMode = InputFieldMode.TEXT,
  val layout: KeyboardLayout = KeyboardLayout.LETTERS,
  val shiftState: ShiftState = ShiftState.OFF,
  val enterAction: EnterAction = EnterAction.ENTER,
  val composingRaw: String = "",
  val suggestions: List<String> = emptyList(),
  val hapticFeedbackEnabled: Boolean = true,
  val emojiCategoryIndex: Int = 0,
  val hasNextInputMethod: Boolean = false,
) {
  val isTransliterationActive: Boolean
    get() = language == KeyboardLanguage.SINHALA && fieldMode == InputFieldMode.TEXT

  val isNumericPad: Boolean
    get() =
      fieldMode == InputFieldMode.NUMBER ||
        fieldMode == InputFieldMode.PHONE ||
        fieldMode == InputFieldMode.NUMBER_PASSWORD

  val isSecureField: Boolean
    get() = fieldMode == InputFieldMode.PASSWORD || fieldMode == InputFieldMode.NUMBER_PASSWORD

  val isUppercase: Boolean
    get() = shiftState != ShiftState.OFF

  val primarySuggestion: String?
    get() = suggestions.firstOrNull()
}
