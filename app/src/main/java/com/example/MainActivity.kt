package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ime.ImeStatusHelper
import com.example.ui.AkuraAppRoot
import com.example.ui.MainViewModel
import com.example.ui.theme.AkuraTheme

class MainActivity : ComponentActivity() {

  private val viewModel: MainViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
    setContent {
      AkuraTheme {
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        AkuraAppRoot(
          state = state,
          onSelectTab = viewModel::selectTab,
          onEnableKeyboard = { ImeStatusHelper.openInputMethodSettings(this) },
          onSelectDefaultKeyboard = { ImeStatusHelper.showKeyboardPicker(this) },
          onSelectDefaultLanguage = viewModel::setDefaultLanguage,
          onToggleVibration = viewModel::setHapticFeedbackEnabled,
          onOpenPrivacy = viewModel::openPrivacy,
          onClosePrivacy = viewModel::closePrivacy,
        )
      }
    }
  }

  override fun onResume() {
    super.onResume()
    viewModel.refreshImeStatus()
  }

  override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    // Refresh after dismissing the system InputMethod picker dialog
    if (hasFocus) {
      viewModel.refreshImeStatus()
    }
  }
}
