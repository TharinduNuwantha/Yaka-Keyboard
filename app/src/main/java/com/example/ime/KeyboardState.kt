package com.example.ime

import android.graphics.Bitmap
import com.example.settings.KeyboardHeightPreset
import com.example.settings.KeyboardInputMode
import com.example.settings.KeyboardLanguage
import com.example.settings.ThemeMode
import com.example.settings.VibrationIntensity
import com.example.themes.BuiltInThemes
import com.example.themes.KeyboardThemeConfig
import com.example.tools.ClipboardItem
import com.example.tools.EmojiHistoryState
import com.example.tools.LaunchableApp
import com.example.tools.TextShortcut
import com.example.tools.VoiceTypingState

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

enum class KeyboardPanel {
  NONE,
  TOOLS_DRAWER,
  CALCULATOR,
  QUICK_TEXT,
  CLIPBOARD,
  APP_SEARCH,
  VOICE,
  STYLISH_TEXT,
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
  val inputMode: KeyboardInputMode = KeyboardInputMode.SINHALA_PHONETIC,
  val preferredInputMode: KeyboardInputMode = KeyboardInputMode.SINHALA_PHONETIC,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val rememberLastLayout: Boolean = true,
  val heightPreset: KeyboardHeightPreset = KeyboardHeightPreset.NORMAL,
  val customHeightOffsetDp: Int = 0,
  val keypressEffectsEnabled: Boolean = true,
  val vibrationIntensity: VibrationIntensity = VibrationIntensity.MEDIUM,
  val keypressSoundEnabled: Boolean = false,
  val longPressDurationMs: Int = 380,
  val doubleSpacePeriodEnabled: Boolean = true,
  val showSuggestionBar: Boolean = true,
  val showToolbar: Boolean = true,
  val showNumberRow: Boolean = false,
  val showSecondaryLabels: Boolean = true,
  val longPressSecondaryEnabled: Boolean = true,
  val showVoiceShortcut: Boolean = true,
  val showEmojiShortcut: Boolean = true,
  val showCalculatorShortcut: Boolean = true,
  val autoCapitalizationEnabled: Boolean = false,
  val largeKeyLabels: Boolean = false,
  val highContrastMode: Boolean = false,
  val simplifiedAppearance: Boolean = false,
  val fieldMode: InputFieldMode = InputFieldMode.TEXT,
  val layout: KeyboardLayout = KeyboardLayout.LETTERS,
  val activePanel: KeyboardPanel = KeyboardPanel.NONE,
  val shiftState: ShiftState = ShiftState.OFF,
  val enterAction: EnterAction = EnterAction.ENTER,
  val composingRaw: String = "",
  val suggestions: List<String> = emptyList(),
  val shortcutSuggestions: List<TextShortcut> = emptyList(),
  val allShortcuts: List<TextShortcut> = emptyList(),
  val clipboardItems: List<ClipboardItem> = emptyList(),
  val clipboardSearchQuery: String = "",
  val clipboardStatusMessage: String? = null,
  val emojiHistory: EmojiHistoryState = EmojiHistoryState(),
  val emojiSearchQuery: String = "",
  val emojiCategoryIndex: Int = 0, // -3=Recent, -2=Frequent, -1=Favorites, 0..8=9 categories
  val calculatorExpression: String = "",
  val calculatorPreview: String? = null,
  val calculatorError: String? = null,
  val launchableApps: List<LaunchableApp> = emptyList(),
  val appSearchQuery: String = "",
  val voiceState: VoiceTypingState = VoiceTypingState(),
  val hapticFeedbackEnabled: Boolean = true,
  val hasNextInputMethod: Boolean = false,
  val activeTheme: KeyboardThemeConfig = BuiltInThemes.yakaObsidian,
  val backgroundBitmap: Bitmap? = null,
  val isKeyboardVisible: Boolean = true,
  val stylishSourceWord: String = "Yaka",
) {
  /** Backward-compatible view of the active language. */
  val language: KeyboardLanguage
    get() = inputMode.language

  val preferredLanguage: KeyboardLanguage
    get() = preferredInputMode.language

  val isTransliterationActive: Boolean
    get() = inputMode == KeyboardInputMode.SINHALA_PHONETIC && fieldMode == InputFieldMode.TEXT

  val isWijesekaraActive: Boolean
    get() = inputMode == KeyboardInputMode.SINHALA_WIJESEKARA && fieldMode == InputFieldMode.TEXT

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
