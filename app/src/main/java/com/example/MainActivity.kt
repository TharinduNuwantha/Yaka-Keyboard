package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ime.ImeStatusHelper
import com.example.settings.ThemeMode
import com.example.ui.MainViewModel
import com.example.ui.YakaAppRoot
import com.example.ui.theme.YakaTheme

class MainActivity : ComponentActivity() {

  private val viewModel: MainViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val state by viewModel.uiState.collectAsStateWithLifecycle()
      val useDarkBars =
        when (state.settings.themeMode) {
          ThemeMode.SYSTEM -> isSystemInDarkTheme()
          ThemeMode.LIGHT -> false
          ThemeMode.DARK -> true
        }
      LaunchedEffect(useDarkBars) {
        val barStyle =
          if (useDarkBars) SystemBarStyle.dark(Color.TRANSPARENT)
          else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
      }

      YakaTheme(themeMode = state.settings.themeMode) {
        YakaAppRoot(
          state = state,
          onSelectTab = viewModel::selectTab,
          onEnableKeyboard = { ImeStatusHelper.openInputMethodSettings(this) },
          onSelectDefaultKeyboard = { ImeStatusHelper.showKeyboardPicker(this) },
          onSelectDefaultInputMode = viewModel::setDefaultInputMode,
          onSelectThemeMode = viewModel::setThemeMode,
          onSelectHeightPreset = viewModel::setHeightPreset,
          onToggleVibration = viewModel::setHapticFeedbackEnabled,
          onToggleKeypressEffects = viewModel::setKeypressEffectsEnabled,
          onToggleDoubleSpacePeriod = viewModel::setDoubleSpacePeriodEnabled,
          onToggleSuggestionBar = viewModel::setShowSuggestionBar,
          onToggleAutoCap = viewModel::setAutoCapitalizationEnabled,
          onSelectLongPressMs = viewModel::setLongPressDurationMs,
          onSelectClipboardRetention = viewModel::setClipboardRetentionLimit,
          onSaveShortcut = { t, e -> viewModel.saveShortcut(t, e) },
          onDeleteShortcut = viewModel::deleteShortcut,
          onClearShortcuts = viewModel::clearAllShortcuts,
          onSaveCurrentClipboard = viewModel::saveCurrentClipboard,
          onCopyClip = viewModel::copyClipboardItem,
          onTogglePinClip = viewModel::togglePinClipboardItem,
          onDeleteClip = viewModel::deleteClipboardItem,
          onClearClipboard = viewModel::clearClipboardHistory,
          onVoicePermissionResult = viewModel::refreshVoiceStatus,
          onOpenPrivacy = viewModel::openPrivacy,
          onClosePrivacy = viewModel::closePrivacy,
        )
      }
    }
  }

  override fun onResume() {
    super.onResume()
    viewModel.refreshImeStatus()
    viewModel.refreshVoiceStatus()
  }

  override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    if (hasFocus) {
      viewModel.refreshImeStatus()
      viewModel.refreshVoiceStatus()
    }
  }
}
