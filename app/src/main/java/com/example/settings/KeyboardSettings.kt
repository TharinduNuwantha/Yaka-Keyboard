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

data class KeyboardSettings(
  val defaultLanguage: KeyboardLanguage = KeyboardLanguage.SINHALA,
  val defaultInputMode: KeyboardInputMode =
    if (defaultLanguage == KeyboardLanguage.ENGLISH) KeyboardInputMode.ENGLISH
    else KeyboardInputMode.SINHALA_PHONETIC,
  val hapticFeedbackEnabled: Boolean = true,
  val keypressEffectsEnabled: Boolean = true,
  val longPressDurationMs: Int = 380,
  val doubleSpacePeriodEnabled: Boolean = true,
  val showSuggestionBar: Boolean = true,
  val showToolbar: Boolean = true,
  val showVoiceShortcut: Boolean = true,
  val showEmojiShortcut: Boolean = true,
  val showCalculatorShortcut: Boolean = true,
  val autoCapitalizationEnabled: Boolean = false,
  val heightPreset: KeyboardHeightPreset = KeyboardHeightPreset.NORMAL,
  val clipboardRetentionLimit: Int = 25,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
)

internal val Context.yakaSettingsDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "yaka_keyboard_settings")

class KeyboardSettingsRepository(private val context: Context) {

  private object Keys {
    val DEFAULT_LANGUAGE = stringPreferencesKey("default_language")
    val DEFAULT_INPUT_MODE = stringPreferencesKey("default_input_mode")
    val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback_enabled")
    val KEYPRESS_EFFECTS = booleanPreferencesKey("keypress_effects_enabled")
    val LONG_PRESS_DURATION_MS = intPreferencesKey("long_press_duration_ms")
    val DOUBLE_SPACE_PERIOD = booleanPreferencesKey("double_space_period_enabled")
    val SHOW_SUGGESTION_BAR = booleanPreferencesKey("show_suggestion_bar")
    val SHOW_TOOLBAR = booleanPreferencesKey("show_toolbar")
    val SHOW_VOICE_SHORTCUT = booleanPreferencesKey("show_voice_shortcut")
    val SHOW_EMOJI_SHORTCUT = booleanPreferencesKey("show_emoji_shortcut")
    val SHOW_CALCULATOR_SHORTCUT = booleanPreferencesKey("show_calculator_shortcut")
    val AUTO_CAPITALIZATION = booleanPreferencesKey("auto_capitalization_enabled")
    val HEIGHT_PRESET = stringPreferencesKey("height_preset")
    val CLIPBOARD_RETENTION = intPreferencesKey("clipboard_retention_limit")
    val THEME_MODE = stringPreferencesKey("theme_mode")
  }

  val settingsFlow: Flow<KeyboardSettings> =
    context.yakaSettingsDataStore.data.map { prefs ->
      val lang = KeyboardLanguage.fromKey(prefs[Keys.DEFAULT_LANGUAGE])
      val inputMode = KeyboardInputMode.fromKey(prefs[Keys.DEFAULT_INPUT_MODE], lang)
      KeyboardSettings(
        defaultLanguage = inputMode.language,
        defaultInputMode = inputMode,
        hapticFeedbackEnabled = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
        keypressEffectsEnabled = prefs[Keys.KEYPRESS_EFFECTS] ?: true,
        longPressDurationMs = (prefs[Keys.LONG_PRESS_DURATION_MS] ?: 380).coerceIn(200, 700),
        doubleSpacePeriodEnabled = prefs[Keys.DOUBLE_SPACE_PERIOD] ?: true,
        showSuggestionBar = prefs[Keys.SHOW_SUGGESTION_BAR] ?: true,
        showToolbar = prefs[Keys.SHOW_TOOLBAR] ?: true,
        showVoiceShortcut = prefs[Keys.SHOW_VOICE_SHORTCUT] ?: true,
        showEmojiShortcut = prefs[Keys.SHOW_EMOJI_SHORTCUT] ?: true,
        showCalculatorShortcut = prefs[Keys.SHOW_CALCULATOR_SHORTCUT] ?: true,
        autoCapitalizationEnabled = prefs[Keys.AUTO_CAPITALIZATION] ?: false,
        heightPreset = KeyboardHeightPreset.fromKey(prefs[Keys.HEIGHT_PRESET]),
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
}
