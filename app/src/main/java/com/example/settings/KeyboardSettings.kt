package com.example.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class KeyboardLanguage(val storageKey: String, val shortLabel: String, val displayLabel: String) {
  SINHALA(storageKey = "si", shortLabel = "සිං", displayLabel = "Sinhala"),
  ENGLISH(storageKey = "en", shortLabel = "EN", displayLabel = "English");

  companion object {
    fun fromKey(key: String?): KeyboardLanguage =
      entries.firstOrNull { it.storageKey == key } ?: SINHALA
  }
}

/** Three primary real typing modes supported by Yaka Keyboard. */
enum class KeyboardInputMode(
  val storageKey: String,
  val shortLabel: String,
  val displayLabel: String,
  val spacebarLabel: String,
  val language: KeyboardLanguage,
) {
  SINHALA_PHONETIC(
    storageKey = "si_phonetic",
    shortLabel = "සිං",
    displayLabel = "Sinhala Phonetic",
    spacebarLabel = "සිංහල • Singlish",
    language = KeyboardLanguage.SINHALA,
  ),
  SINHALA_WIJESEKARA(
    storageKey = "si_wijesekara",
    shortLabel = "විජේ",
    displayLabel = "Sinhala Wijesekara",
    spacebarLabel = "විජේසේකර",
    language = KeyboardLanguage.SINHALA,
  ),
  ENGLISH(
    storageKey = "en",
    shortLabel = "EN",
    displayLabel = "English (US)",
    spacebarLabel = "English",
    language = KeyboardLanguage.ENGLISH,
  );

  fun next(): KeyboardInputMode =
    when (this) {
      SINHALA_PHONETIC -> SINHALA_WIJESEKARA
      SINHALA_WIJESEKARA -> ENGLISH
      ENGLISH -> SINHALA_PHONETIC
    }

  companion object {
    fun fromKey(key: String?, fallbackLang: KeyboardLanguage = KeyboardLanguage.SINHALA): KeyboardInputMode =
      entries.firstOrNull { it.storageKey == key }
        ?: if (fallbackLang == KeyboardLanguage.ENGLISH) ENGLISH else SINHALA_PHONETIC
  }
}

enum class KeyboardHeightPreset(val storageKey: String, val label: String, val heightOffsetDp: Int) {
  COMPACT("compact", "Compact", -4),
  NORMAL("normal", "Normal", 0),
  TALL("tall", "Tall", 6);

  companion object {
    fun fromKey(key: String?): KeyboardHeightPreset =
      entries.firstOrNull { it.storageKey == key } ?: NORMAL
  }
}

enum class ThemeMode(val storageKey: String) {
  SYSTEM("system"),
  LIGHT("light"),
  DARK("dark");

  companion object {
    fun fromKey(key: String?): ThemeMode =
      entries.firstOrNull { it.storageKey == key } ?: SYSTEM
  }
}

enum class VibrationIntensity(
  val storageKey: String,
  val label: String,
  val durationMs: Long,
  val amplitude: Int,
) {
  LIGHT("light", "Light", 8L, 80),
  MEDIUM("medium", "Medium", 13L, 150),
  STRONG("strong", "Strong", 20L, 255);

  companion object {
    fun fromKey(key: String?): VibrationIntensity =
      entries.firstOrNull { it.storageKey == key } ?: MEDIUM
  }
}

data class KeyboardSettings(
  val defaultLanguage: KeyboardLanguage = KeyboardLanguage.SINHALA,
  val defaultInputMode: KeyboardInputMode =
    if (defaultLanguage == KeyboardLanguage.ENGLISH) KeyboardInputMode.ENGLISH
    else KeyboardInputMode.SINHALA_PHONETIC,
  val rememberLastLayout: Boolean = true,
  val lastSelectedInputMode: KeyboardInputMode = defaultInputMode,
  val hapticFeedbackEnabled: Boolean = true,
  val vibrationIntensity: VibrationIntensity = VibrationIntensity.MEDIUM,
  val keypressSoundEnabled: Boolean = false,
  val keypressEffectsEnabled: Boolean = true,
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
  val heightPreset: KeyboardHeightPreset = KeyboardHeightPreset.NORMAL,
  val customHeightOffsetDp: Int = 0, // -6..10 fine adjustment
  val largeKeyLabels: Boolean = false,
  val highContrastMode: Boolean = false,
  val simplifiedAppearance: Boolean = false,
  val clipboardRetentionLimit: Int = 25,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
) {
  /** Effective startup mode respecting the user's remember-last-layout toggle. */
  val effectiveStartupInputMode: KeyboardInputMode
    get() = if (rememberLastLayout) lastSelectedInputMode else defaultInputMode
}

internal val Context.yakaSettingsDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "yaka_keyboard_settings")

class KeyboardSettingsRepository(private val context: Context) {

  private object Keys {
    val DEFAULT_LANGUAGE = stringPreferencesKey("default_language")
    val DEFAULT_INPUT_MODE = stringPreferencesKey("default_input_mode")
    val REMEMBER_LAST_LAYOUT = booleanPreferencesKey("remember_last_layout")
    val LAST_SELECTED_INPUT_MODE = stringPreferencesKey("last_selected_input_mode")
    val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback_enabled")
    val VIBRATION_INTENSITY = stringPreferencesKey("vibration_intensity")
    val KEYPRESS_SOUND = booleanPreferencesKey("keypress_sound_enabled")
    val KEYPRESS_EFFECTS = booleanPreferencesKey("keypress_effects_enabled")
    val LONG_PRESS_DURATION_MS = intPreferencesKey("long_press_duration_ms")
    val DOUBLE_SPACE_PERIOD = booleanPreferencesKey("double_space_period_enabled")
    val SHOW_SUGGESTION_BAR = booleanPreferencesKey("show_suggestion_bar")
    val SHOW_TOOLBAR = booleanPreferencesKey("show_toolbar")
    val SHOW_NUMBER_ROW = booleanPreferencesKey("show_number_row")
    val SHOW_SECONDARY_LABELS = booleanPreferencesKey("show_secondary_labels")
    val LONG_PRESS_SECONDARY = booleanPreferencesKey("long_press_secondary_enabled")
    val SHOW_VOICE_SHORTCUT = booleanPreferencesKey("show_voice_shortcut")
    val SHOW_EMOJI_SHORTCUT = booleanPreferencesKey("show_emoji_shortcut")
    val SHOW_CALCULATOR_SHORTCUT = booleanPreferencesKey("show_calculator_shortcut")
    val AUTO_CAPITALIZATION = booleanPreferencesKey("auto_capitalization_enabled")
    val HEIGHT_PRESET = stringPreferencesKey("height_preset")
    val CUSTOM_HEIGHT_OFFSET_DP = intPreferencesKey("custom_height_offset_dp")
    val LARGE_KEY_LABELS = booleanPreferencesKey("large_key_labels")
    val HIGH_CONTRAST_MODE = booleanPreferencesKey("high_contrast_mode")
    val SIMPLIFIED_APPEARANCE = booleanPreferencesKey("simplified_appearance")
    val CLIPBOARD_RETENTION = intPreferencesKey("clipboard_retention_limit")
    val THEME_MODE = stringPreferencesKey("theme_mode")
  }

  val settingsFlow: Flow<KeyboardSettings> =
    context.yakaSettingsDataStore.data.map { prefs ->
      val lang = KeyboardLanguage.fromKey(prefs[Keys.DEFAULT_LANGUAGE])
      val inputMode = KeyboardInputMode.fromKey(prefs[Keys.DEFAULT_INPUT_MODE], lang)
      val lastMode = KeyboardInputMode.fromKey(prefs[Keys.LAST_SELECTED_INPUT_MODE], inputMode.language)
      KeyboardSettings(
        defaultLanguage = inputMode.language,
        defaultInputMode = inputMode,
        rememberLastLayout = prefs[Keys.REMEMBER_LAST_LAYOUT] ?: true,
        lastSelectedInputMode = lastMode,
        hapticFeedbackEnabled = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
        vibrationIntensity = VibrationIntensity.fromKey(prefs[Keys.VIBRATION_INTENSITY]),
        keypressSoundEnabled = prefs[Keys.KEYPRESS_SOUND] ?: false,
        keypressEffectsEnabled = prefs[Keys.KEYPRESS_EFFECTS] ?: true,
        longPressDurationMs = (prefs[Keys.LONG_PRESS_DURATION_MS] ?: 380).coerceIn(200, 700),
        doubleSpacePeriodEnabled = prefs[Keys.DOUBLE_SPACE_PERIOD] ?: true,
        showSuggestionBar = prefs[Keys.SHOW_SUGGESTION_BAR] ?: true,
        showToolbar = prefs[Keys.SHOW_TOOLBAR] ?: true,
        showNumberRow = prefs[Keys.SHOW_NUMBER_ROW] ?: false,
        showSecondaryLabels = prefs[Keys.SHOW_SECONDARY_LABELS] ?: true,
        longPressSecondaryEnabled = prefs[Keys.LONG_PRESS_SECONDARY] ?: true,
        showVoiceShortcut = prefs[Keys.SHOW_VOICE_SHORTCUT] ?: true,
        showEmojiShortcut = prefs[Keys.SHOW_EMOJI_SHORTCUT] ?: true,
        showCalculatorShortcut = prefs[Keys.SHOW_CALCULATOR_SHORTCUT] ?: true,
        autoCapitalizationEnabled = prefs[Keys.AUTO_CAPITALIZATION] ?: false,
        heightPreset = KeyboardHeightPreset.fromKey(prefs[Keys.HEIGHT_PRESET]),
        customHeightOffsetDp = (prefs[Keys.CUSTOM_HEIGHT_OFFSET_DP] ?: 0).coerceIn(-6, 10),
        largeKeyLabels = prefs[Keys.LARGE_KEY_LABELS] ?: false,
        highContrastMode = prefs[Keys.HIGH_CONTRAST_MODE] ?: false,
        simplifiedAppearance = prefs[Keys.SIMPLIFIED_APPEARANCE] ?: false,
        clipboardRetentionLimit = (prefs[Keys.CLIPBOARD_RETENTION] ?: 25).coerceIn(5, 100),
        themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
      )
    }

  suspend fun setDefaultLanguage(language: KeyboardLanguage) {
    val mode =
      if (language == KeyboardLanguage.ENGLISH) KeyboardInputMode.ENGLISH
      else KeyboardInputMode.SINHALA_PHONETIC
    setDefaultInputMode(mode)
  }

  suspend fun setDefaultInputMode(mode: KeyboardInputMode) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.DEFAULT_LANGUAGE] = mode.language.storageKey
      prefs[Keys.DEFAULT_INPUT_MODE] = mode.storageKey
      prefs[Keys.LAST_SELECTED_INPUT_MODE] = mode.storageKey
    }
  }

  suspend fun setRememberLastLayout(enabled: Boolean) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.REMEMBER_LAST_LAYOUT] = enabled
    }
  }

  suspend fun saveLastSelectedInputMode(mode: KeyboardInputMode) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.LAST_SELECTED_INPUT_MODE] = mode.storageKey
    }
  }

  suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.HAPTIC_FEEDBACK] = enabled
    }
  }

  suspend fun setKeypressEffectsEnabled(enabled: Boolean) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.KEYPRESS_EFFECTS] = enabled
    }
  }

  suspend fun setLongPressDurationMs(ms: Int) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.LONG_PRESS_DURATION_MS] = ms.coerceIn(200, 700)
    }
  }

  suspend fun setDoubleSpacePeriodEnabled(enabled: Boolean) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.DOUBLE_SPACE_PERIOD] = enabled
    }
  }

  suspend fun setShowSuggestionBar(show: Boolean) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.SHOW_SUGGESTION_BAR] = show
    }
  }

  suspend fun setShowToolbar(show: Boolean) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.SHOW_TOOLBAR] = show
    }
  }

  suspend fun setShowVoiceShortcut(show: Boolean) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.SHOW_VOICE_SHORTCUT] = show
    }
  }

  suspend fun setShowEmojiShortcut(show: Boolean) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.SHOW_EMOJI_SHORTCUT] = show
    }
  }

  suspend fun setShowCalculatorShortcut(show: Boolean) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.SHOW_CALCULATOR_SHORTCUT] = show
    }
  }

  suspend fun setAutoCapitalizationEnabled(enabled: Boolean) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.AUTO_CAPITALIZATION] = enabled
    }
  }

  suspend fun setHeightPreset(preset: KeyboardHeightPreset) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.HEIGHT_PRESET] = preset.storageKey
    }
  }

  suspend fun setClipboardRetentionLimit(limit: Int) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.CLIPBOARD_RETENTION] = limit.coerceIn(5, 100)
    }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.THEME_MODE] = mode.storageKey
    }
  }

  suspend fun setVibrationIntensity(intensity: VibrationIntensity) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.VIBRATION_INTENSITY] = intensity.storageKey
    }
  }

  suspend fun setKeypressSoundEnabled(enabled: Boolean) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.KEYPRESS_SOUND] = enabled
    }
  }

  suspend fun setShowNumberRow(show: Boolean) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.SHOW_NUMBER_ROW] = show
    }
  }

  suspend fun setShowSecondaryLabels(show: Boolean) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.SHOW_SECONDARY_LABELS] = show
    }
  }

  suspend fun setLongPressSecondaryEnabled(enabled: Boolean) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.LONG_PRESS_SECONDARY] = enabled
    }
  }

  suspend fun setCustomHeightOffsetDp(offsetDp: Int) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.CUSTOM_HEIGHT_OFFSET_DP] = offsetDp.coerceIn(-6, 10)
    }
  }

  suspend fun setLargeKeyLabels(enabled: Boolean) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.LARGE_KEY_LABELS] = enabled
    }
  }

  suspend fun setHighContrastMode(enabled: Boolean) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.HIGH_CONTRAST_MODE] = enabled
    }
  }

  suspend fun setSimplifiedAppearance(enabled: Boolean) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.SIMPLIFIED_APPEARANCE] = enabled
    }
  }

  /** Resets only typing behavior & toolbar settings without touching themes or shortcuts. */
  suspend fun resetTypingPreferences() {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs.remove(Keys.HAPTIC_FEEDBACK)
      prefs.remove(Keys.VIBRATION_INTENSITY)
      prefs.remove(Keys.KEYPRESS_SOUND)
      prefs.remove(Keys.KEYPRESS_EFFECTS)
      prefs.remove(Keys.LONG_PRESS_DURATION_MS)
      prefs.remove(Keys.DOUBLE_SPACE_PERIOD)
      prefs.remove(Keys.SHOW_SUGGESTION_BAR)
      prefs.remove(Keys.SHOW_TOOLBAR)
      prefs.remove(Keys.SHOW_NUMBER_ROW)
      prefs.remove(Keys.SHOW_SECONDARY_LABELS)
      prefs.remove(Keys.LONG_PRESS_SECONDARY)
      prefs.remove(Keys.SHOW_VOICE_SHORTCUT)
      prefs.remove(Keys.SHOW_EMOJI_SHORTCUT)
      prefs.remove(Keys.SHOW_CALCULATOR_SHORTCUT)
      prefs.remove(Keys.AUTO_CAPITALIZATION)
      prefs.remove(Keys.HEIGHT_PRESET)
      prefs.remove(Keys.CUSTOM_HEIGHT_OFFSET_DP)
    }
  }

  /** Resets only language & layout startup preferences. */
  suspend fun resetLanguagePreferences() {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs.remove(Keys.DEFAULT_LANGUAGE)
      prefs.remove(Keys.DEFAULT_INPUT_MODE)
      prefs.remove(Keys.REMEMBER_LAST_LAYOUT)
      prefs.remove(Keys.LAST_SELECTED_INPUT_MODE)
    }
  }

  /** Resets only accessibility display toggles. */
  suspend fun resetAccessibilityPreferences() {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs.remove(Keys.LARGE_KEY_LABELS)
      prefs.remove(Keys.HIGH_CONTRAST_MODE)
      prefs.remove(Keys.SIMPLIFIED_APPEARANCE)
    }
  }

  /** Restores all keyboard settings to factory defaults without touching custom themes or shortcuts. */
  suspend fun resetAllSettings() {
    resetTypingPreferences()
    resetLanguagePreferences()
    resetAccessibilityPreferences()
    context.yakaSettingsDataStore.edit { prefs ->
      prefs.remove(Keys.THEME_MODE)
      prefs.remove(Keys.CLIPBOARD_RETENTION)
    }
  }
}
