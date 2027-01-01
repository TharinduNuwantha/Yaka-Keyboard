package com.example.ui

import android.Manifest
import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ime.ImeSetupStatus
import com.example.ime.ImeStatusHelper
import com.example.settings.KeyboardHeightPreset
import com.example.settings.KeyboardInputMode
import com.example.settings.KeyboardLanguage
import com.example.settings.KeyboardSettings
import com.example.settings.KeyboardSettingsRepository
import com.example.settings.ThemeMode
import com.example.settings.VibrationIntensity
import com.example.themes.KeyboardBackgroundManager
import com.example.themes.KeyboardThemeConfig
import com.example.themes.ThemeImportResult
import com.example.themes.ThemeJsonCodec
import com.example.themes.ThemePreferencesState
import com.example.themes.ThemeRepository
import com.example.tools.ClipboardHistoryManager
import com.example.tools.ClipboardItem
import com.example.tools.EmojiHistoryManager
import com.example.tools.QuickTextManager
import com.example.tools.TextShortcut
import com.example.ui.screens.SettingsSection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
  SETUP,
  THEMES,
  TEST,
  TOOLS,
  SETTINGS,
}

data class MainUiState(
  val selectedTab: AppTab = AppTab.SETUP,
  val showPrivacy: Boolean = false,
  val showStylishText: Boolean = false,
  val settingsFocusSection: SettingsSection? = null,
  val setupStatus: ImeSetupStatus = ImeSetupStatus(),
  val settings: KeyboardSettings = KeyboardSettings(),
  val themePrefs: ThemePreferencesState = ThemePreferencesState(),
  val themePreviewBitmap: Bitmap? = null,
  val themeFeedback: String? = null,
  val shortcuts: List<TextShortcut> = emptyList(),
  val clipboardItems: List<ClipboardItem> = emptyList(),
  val clipboardFeedback: String? = null,
  val hasMicPermission: Boolean = false,
  val hasSpeechService: Boolean = false,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = KeyboardSettingsRepository(application.applicationContext)
  private val themeRepository = ThemeRepository(application.applicationContext)
  private val backgroundManager = KeyboardBackgroundManager(application.applicationContext)
  private val quickTextManager = QuickTextManager(application.applicationContext)
  private val clipboardManager = ClipboardHistoryManager(application.applicationContext)
  private val emojiHistoryManager = EmojiHistoryManager(application.applicationContext)

  private val _uiState = MutableStateFlow(MainUiState())
  val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

  init {
    refreshImeStatus()
    refreshVoiceStatus()
    viewModelScope.launch {
      repository.settingsFlow.collect { loaded ->
        _uiState.update { it.copy(settings = loaded) }
      }
    }
    viewModelScope.launch {
      themeRepository.themeStateFlow.collect { loaded ->
        _uiState.update { it.copy(themePrefs = loaded) }
      }
    }
    viewModelScope.launch {
      quickTextManager.shortcutsFlow.collect { loaded ->
        _uiState.update { it.copy(shortcuts = loaded) }
      }
    }
    viewModelScope.launch {
      clipboardManager.itemsFlow.collect { loaded ->
        _uiState.update { it.copy(clipboardItems = loaded) }
      }
    }
  }

  fun refreshImeStatus() {
    val status = ImeStatusHelper.queryStatus(getApplication())
    _uiState.update { it.copy(setupStatus = status) }
  }

  fun refreshVoiceStatus() {
    val ctx = getApplication<Application>()
    val micOk =
      ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) ==
        PackageManager.PERMISSION_GRANTED
    val serviceOk = runCatching { SpeechRecognizer.isRecognitionAvailable(ctx) }.getOrDefault(false)
    _uiState.update { it.copy(hasMicPermission = micOk, hasSpeechService = serviceOk) }
  }

  fun selectTab(tab: AppTab) {
    _uiState.update {
      it.copy(
        selectedTab = tab,
        showPrivacy = false,
        showStylishText = false,
        clipboardFeedback = null,
        themeFeedback = null,
      )
    }
  }

  fun openSettingsSection(section: SettingsSection?) {
    _uiState.update {
      it.copy(
        selectedTab = AppTab.SETTINGS,
        showPrivacy = false,
        showStylishText = false,
        settingsFocusSection = section,
      )
    }
  }

  fun consumeSettingsFocus() {
    _uiState.update { it.copy(settingsFocusSection = null) }
  }

  fun openPrivacy() {
    _uiState.update { it.copy(showPrivacy = true, showStylishText = false) }
  }

  fun closePrivacy() {
    _uiState.update { it.copy(showPrivacy = false) }
  }

  fun openStylishText() {
    _uiState.update { it.copy(showStylishText = true, showPrivacy = false) }
  }

  fun closeStylishText() {
    _uiState.update { it.copy(showStylishText = false) }
  }

  fun setDefaultLanguage(language: KeyboardLanguage) {
    viewModelScope.launch { repository.setDefaultLanguage(language) }
  }

  fun setDefaultInputMode(mode: KeyboardInputMode) {
    viewModelScope.launch { repository.setDefaultInputMode(mode) }
  }

  fun setRememberLastLayout(enabled: Boolean) {
    viewModelScope.launch { repository.setRememberLastLayout(enabled) }
  }

  fun setHapticFeedbackEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setHapticFeedbackEnabled(enabled) }
  }

  fun setVibrationIntensity(intensity: VibrationIntensity) {
    viewModelScope.launch { repository.setVibrationIntensity(intensity) }
  }

  fun setKeypressSoundEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setKeypressSoundEnabled(enabled) }
  }

  fun setKeypressEffectsEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setKeypressEffectsEnabled(enabled) }
  }

  fun setDoubleSpacePeriodEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setDoubleSpacePeriodEnabled(enabled) }
  }

  fun setShowSuggestionBar(show: Boolean) {
    viewModelScope.launch { repository.setShowSuggestionBar(show) }
  }

  fun setShowToolbar(show: Boolean) {
    viewModelScope.launch { repository.setShowToolbar(show) }
  }

  fun setShowNumberRow(show: Boolean) {
    viewModelScope.launch { repository.setShowNumberRow(show) }
  }

  fun setShowSecondaryLabels(show: Boolean) {
    viewModelScope.launch { repository.setShowSecondaryLabels(show) }
  }

  fun setLongPressSecondaryEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setLongPressSecondaryEnabled(enabled) }
  }

  fun setShowVoiceShortcut(show: Boolean) {
    viewModelScope.launch { repository.setShowVoiceShortcut(show) }
  }

  fun setShowEmojiShortcut(show: Boolean) {
    viewModelScope.launch { repository.setShowEmojiShortcut(show) }
  }

  fun setShowCalculatorShortcut(show: Boolean) {
    viewModelScope.launch { repository.setShowCalculatorShortcut(show) }
  }

  fun setAutoCapitalizationEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setAutoCapitalizationEnabled(enabled) }
  }

  fun setHeightPreset(preset: KeyboardHeightPreset) {
    viewModelScope.launch { repository.setHeightPreset(preset) }
  }

  fun setCustomHeightOffsetDp(offsetDp: Int) {
    viewModelScope.launch { repository.setCustomHeightOffsetDp(offsetDp) }
  }

  fun setLongPressDurationMs(ms: Int) {
    viewModelScope.launch { repository.setLongPressDurationMs(ms) }
  }

  fun setLargeKeyLabels(enabled: Boolean) {
    viewModelScope.launch { repository.setLargeKeyLabels(enabled) }
  }

  fun setHighContrastMode(enabled: Boolean) {
    viewModelScope.launch { repository.setHighContrastMode(enabled) }
  }

  fun setSimplifiedAppearance(enabled: Boolean) {
    viewModelScope.launch { repository.setSimplifiedAppearance(enabled) }
  }

  fun setClipboardRetentionLimit(limit: Int) {
    viewModelScope.launch { repository.setClipboardRetentionLimit(limit) }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { repository.setThemeMode(mode) }
  }

  // ---- Separate Safe Resets ----
  fun resetTypingPreferences() {
    viewModelScope.launch { repository.resetTypingPreferences() }
  }

  fun resetLanguagePreferences() {
    viewModelScope.launch { repository.resetLanguagePreferences() }
  }

  fun resetAccessibilityPreferences() {
    viewModelScope.launch { repository.resetAccessibilityPreferences() }
  }

  fun resetAllSettings() {
    viewModelScope.launch { repository.resetAllSettings() }
  }

  // ---- Emoji History ----
  fun clearEmojiHistory() {
    viewModelScope.launch { emojiHistoryManager.clearHistory() }
  }

  // ---- Quick Text Shortcuts ----
  fun saveShortcut(trigger: String, expansion: String, existingId: String? = null) {
    viewModelScope.launch {
      quickTextManager.addOrUpdate(
        if (existingId != null) TextShortcut(id = existingId, trigger = trigger, expansion = expansion)
        else TextShortcut(trigger = trigger, expansion = expansion)
      )
    }
  }

  fun deleteShortcut(id: String) {
    viewModelScope.launch { quickTextManager.delete(id) }
  }

  fun clearAllShortcuts() {
    viewModelScope.launch { quickTextManager.clearAll() }
  }

  // ---- Smart Clipboard & Plain Copy ----
  fun copyPlainText(text: String) {
    val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText("Yaka Text", text))
  }

  fun saveCurrentClipboard() {
    viewModelScope.launch {
      val saved = clipboardManager.saveCurrentClipboard(_uiState.value.settings.clipboardRetentionLimit)
      _uiState.update {
        it.copy(
          clipboardFeedback =
            if (saved) "Saved current clipboard text locally."
            else "No non-sensitive copied text found on the clipboard."
        )
      }
    }
  }

  fun copyClipboardItem(text: String) {
    clipboardManager.copyToSystemClipboard(text)
    _uiState.update { it.copy(clipboardFeedback = "Copied to system clipboard.") }
  }

  fun togglePinClipboardItem(id: String) {
    viewModelScope.launch { clipboardManager.togglePin(id) }
  }

  fun deleteClipboardItem(id: String) {
    viewModelScope.launch { clipboardManager.delete(id) }
  }

  fun clearClipboardHistory() {
    viewModelScope.launch {
      clipboardManager.clearAll()
      _uiState.update { it.copy(clipboardFeedback = "Cleared saved clipboard history.") }
    }
  }

  // ---- Theme Studio ----
  fun applyTheme(themeId: String) {
    viewModelScope.launch {
      themeRepository.applyTheme(themeId)
      _uiState.update { it.copy(themeFeedback = "Theme applied to Yaka Keyboard.") }
    }
  }

  fun saveCustomTheme(theme: KeyboardThemeConfig, applyImmediately: Boolean) {
    viewModelScope.launch {
      val saved = themeRepository.saveCustomTheme(theme, applyImmediately)
      _uiState.update {
        it.copy(
          themeFeedback =
            if (applyImmediately) "Saved and applied \"${saved.name}\"."
            else "Saved \"${saved.name}\" to My Themes."
        )
      }
    }
  }

  fun renameCustomTheme(themeId: String, newName: String) {
    viewModelScope.launch {
      themeRepository.renameCustomTheme(themeId, newName)
      _uiState.update { it.copy(themeFeedback = "Theme renamed.") }
    }
  }

  fun duplicateTheme(source: KeyboardThemeConfig) {
    viewModelScope.launch {
      val copy = themeRepository.duplicateTheme(source)
      _uiState.update { it.copy(themeFeedback = "Duplicated as \"${copy.name}\".") }
    }
  }

  fun deleteCustomTheme(themeId: String) {
    viewModelScope.launch {
      themeRepository.deleteCustomTheme(themeId, backgroundManager)
      _uiState.update { it.copy(themeFeedback = "Custom theme deleted.") }
    }
  }

  fun resetThemeToDefault() {
    viewModelScope.launch {
      themeRepository.resetToDefault()
      _uiState.update { it.copy(themeFeedback = "Reset to Yaka Obsidian default.") }
    }
  }

  fun setGlobalReducedEffects(enabled: Boolean) {
    viewModelScope.launch { themeRepository.setGlobalReducedEffects(enabled) }
  }

  fun importPhotoForTheme(uri: Uri, onImported: (String?) -> Unit) {
    viewModelScope.launch {
      val fileName = backgroundManager.importPhoto(uri)
      if (fileName == null) {
        _uiState.update { it.copy(themeFeedback = "Could not import image. Please pick another photo.") }
      } else {
        _uiState.update { it.copy(themeFeedback = "Background photo imported locally.") }
      }
      onImported(fileName)
    }
  }

  fun loadThemePreviewBitmap(fileName: String?) {
    viewModelScope.launch {
      val bmp = backgroundManager.loadBitmap(fileName)
      _uiState.update { it.copy(themePreviewBitmap = bmp) }
    }
  }

  fun removeThemePhotoFile(fileName: String?) {
    backgroundManager.deletePhoto(fileName)
  }

  fun copyThemeJsonToClipboard(json: String) {
    val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText("Yaka Theme JSON", json))
    _uiState.update { it.copy(themeFeedback = "Theme JSON copied to clipboard.") }
  }

  fun importThemeJson(rawJson: String, onSuccess: (KeyboardThemeConfig) -> Unit) {
    when (val result = ThemeJsonCodec.importThemeJson(rawJson)) {
      is ThemeImportResult.Error -> _uiState.update { it.copy(themeFeedback = result.reason) }
      is ThemeImportResult.Success -> {
        viewModelScope.launch {
          val saved = themeRepository.saveCustomTheme(result.theme, applyImmediately = false)
          _uiState.update { it.copy(themeFeedback = "Imported \"${saved.name}\" into My Themes.") }
          onSuccess(saved)
        }
      }
    }
  }

  fun clearThemeFeedback() {
    _uiState.update { it.copy(themeFeedback = null) }
  }

  override fun onCleared() {
    backgroundManager.releaseCache()
    super.onCleared()
  }
}
