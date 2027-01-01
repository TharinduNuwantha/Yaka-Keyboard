package com.example.ui

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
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
import com.example.tools.ClipboardHistoryManager
import com.example.tools.ClipboardItem
import com.example.tools.QuickTextManager
import com.example.tools.TextShortcut
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
  SETUP,
  TEST,
  TOOLS,
  SETTINGS,
}

data class MainUiState(
  val selectedTab: AppTab = AppTab.SETUP,
  val showPrivacy: Boolean = false,
  val setupStatus: ImeSetupStatus = ImeSetupStatus(),
  val settings: KeyboardSettings = KeyboardSettings(),
  val shortcuts: List<TextShortcut> = emptyList(),
  val clipboardItems: List<ClipboardItem> = emptyList(),
  val clipboardFeedback: String? = null,
  val hasMicPermission: Boolean = false,
  val hasSpeechService: Boolean = false,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = KeyboardSettingsRepository(application.applicationContext)
  private val quickTextManager = QuickTextManager(application.applicationContext)
  private val clipboardManager = ClipboardHistoryManager(application.applicationContext)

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
    _uiState.update { it.copy(selectedTab = tab, showPrivacy = false, clipboardFeedback = null) }
  }

  fun openPrivacy() {
    _uiState.update { it.copy(showPrivacy = true) }
  }

  fun closePrivacy() {
    _uiState.update { it.copy(showPrivacy = false) }
  }

  fun setDefaultLanguage(language: KeyboardLanguage) {
    viewModelScope.launch { repository.setDefaultLanguage(language) }
  }

  fun setDefaultInputMode(mode: KeyboardInputMode) {
    viewModelScope.launch { repository.setDefaultInputMode(mode) }
  }

  fun setHapticFeedbackEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setHapticFeedbackEnabled(enabled) }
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

  fun setLongPressDurationMs(ms: Int) {
    viewModelScope.launch { repository.setLongPressDurationMs(ms) }
  }

  fun setClipboardRetentionLimit(limit: Int) {
    viewModelScope.launch { repository.setClipboardRetentionLimit(limit) }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { repository.setThemeMode(mode) }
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

  // ---- Smart Clipboard ----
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
}
