package com.example.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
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
  val hapticFeedbackEnabled: Boolean = true,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
)

private val Context.yakaSettingsDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "yaka_keyboard_settings")

class KeyboardSettingsRepository(private val context: Context) {

  private object Keys {
    val DEFAULT_LANGUAGE = stringPreferencesKey("default_language")
    val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback_enabled")
    val THEME_MODE = stringPreferencesKey("theme_mode")
  }

  val settingsFlow: Flow<KeyboardSettings> =
    context.yakaSettingsDataStore.data.map { prefs ->
      KeyboardSettings(
        defaultLanguage = KeyboardLanguage.fromKey(prefs[Keys.DEFAULT_LANGUAGE]),
        hapticFeedbackEnabled = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
        themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
      )
    }

  suspend fun setDefaultLanguage(language: KeyboardLanguage) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.DEFAULT_LANGUAGE] = language.storageKey
    }
  }

  suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.HAPTIC_FEEDBACK] = enabled
    }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.THEME_MODE] = mode.storageKey
    }
  }
}
