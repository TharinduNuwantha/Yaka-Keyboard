package com.example

import android.content.Intent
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
import com.example.ui.AppTab
import com.example.ui.MainViewModel
import com.example.ui.YakaAppRoot
import com.example.ui.screens.ThemeStudioActions
import com.example.ui.theme.YakaTheme

class MainActivity : ComponentActivity() {

  private val viewModel: MainViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    handleOpenTabIntent(intent)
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
          onToggleToolbar = viewModel::setShowToolbar,
          onToggleVoiceShortcut = viewModel::setShowVoiceShortcut,
          onToggleEmojiShortcut = viewModel::setShowEmojiShortcut,
          onToggleCalculatorShortcut = viewModel::setShowCalculatorShortcut,
          onToggleAutoCap = viewModel::setAutoCapitalizationEnabled,
          onSelectLongPressMs = viewModel::setLongPressDurationMs,
          onSelectClipboardRetention = viewModel::setClipboardRetentionLimit,
          onSaveShortcut = { t, e, id -> viewModel.saveShortcut(t, e, id) },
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
          themeStudioActions =
            ThemeStudioActions(
              onApplyTheme = viewModel::applyTheme,
              onSaveCustomTheme = viewModel::saveCustomTheme,
              onRenameTheme = viewModel::renameCustomTheme,
              onDuplicateTheme = viewModel::duplicateTheme,
              onDeleteTheme = viewModel::deleteCustomTheme,
              onResetDefault = viewModel::resetThemeToDefault,
              onToggleGlobalReducedEffects = viewModel::setGlobalReducedEffects,
              onImportPhoto = viewModel::importPhotoForTheme,
              onLoadPreviewBitmap = viewModel::loadThemePreviewBitmap,
              onRemovePhotoFile = viewModel::removeThemePhotoFile,
              onCopyExportJson = viewModel::copyThemeJsonToClipboard,
              onImportJson = viewModel::importThemeJson,
              onClearFeedback = viewModel::clearThemeFeedback,
            ),
        )
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    handleOpenTabIntent(intent)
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

  private fun handleOpenTabIntent(intent: Intent?) {
    val tabName = intent?.getStringExtra(EXTRA_OPEN_TAB) ?: return
    val tab = AppTab.entries.firstOrNull { it.name.equals(tabName, ignoreCase = true) } ?: return
    viewModel.selectTab(tab)
  }

  companion object {
    const val EXTRA_OPEN_TAB = "extra_open_tab"
  }
}
