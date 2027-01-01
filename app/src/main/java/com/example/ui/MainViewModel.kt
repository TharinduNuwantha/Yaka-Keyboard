package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ime.ImeSetupStatus
import com.example.ime.ImeStatusHelper
import com.example.settings.KeyboardLanguage
import com.example.settings.KeyboardSettings
import com.example.settings.KeyboardSettingsRepository
import com.example.settings.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
  SETUP,
  TEST,
  SETTINGS,
}

data class MainUiState(
  val selectedTab: AppTab = AppTab.SETUP,
  val showPrivacy: Boolean = false,
  val setupStatus: ImeSetupStatus = ImeSetupStatus(),
  val settings: KeyboardSettings = KeyboardSettings(),
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = KeyboardSettingsRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(MainUiState())
  val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

  init {
    refreshImeStatus()
    viewModelScope.launch {
      repository.settingsFlow.collect { loaded ->
        _uiState.update { it.copy(settings = loaded) }
      }
    }
  }

  fun refreshImeStatus() {
    val status = ImeStatusHelper.queryStatus(getApplication())
    _uiState.update { it.copy(setupStatus = status) }
  }

  fun selectTab(tab: AppTab) {
    _uiState.update { it.copy(selectedTab = tab, showPrivacy = false) }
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

  fun setHapticFeedbackEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setHapticFeedbackEnabled(enabled) }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { repository.setThemeMode(mode) }
  }
}
