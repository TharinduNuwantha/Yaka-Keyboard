package com.example.ime

import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.ime.ui.KeyboardRootView
import com.example.settings.KeyboardSettingsRepository
import com.example.ui.theme.AkuraTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Real Android InputMethodService for Akurā Keyboard (අකුර).
 * Hosts the Jetpack Compose keyboard UI with proper Lifecycle, ViewModelStore, and
 * SavedStateRegistry owners attached to the IME window decorView.
 */
class KeyboardInputMethodService :
  InputMethodService(), LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {

  private val lifecycleRegistry = LifecycleRegistry(this)
  private val store = ViewModelStore()
  private val savedStateRegistryController = SavedStateRegistryController.create(this)
  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  override val lifecycle: Lifecycle
    get() = lifecycleRegistry

  override val viewModelStore: ViewModelStore
    get() = store

  override val savedStateRegistry: SavedStateRegistry
    get() = savedStateRegistryController.savedStateRegistry

  private lateinit var settingsRepository: KeyboardSettingsRepository
  private lateinit var controller: KeyboardController

  override fun onCreate() {
    super.onCreate()
    savedStateRegistryController.performRestore(null)
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

    settingsRepository = KeyboardSettingsRepository(applicationContext)
    controller =
      KeyboardController(
        target = InputConnectionTarget { currentInputConnection },
        onSwitchIme = { switchToNextKeyboard() },
      )

    serviceScope.launch {
      settingsRepository.settingsFlow.collect { settings -> controller.updateSettings(settings) }
    }
  }

  override fun onCreateInputView(): View {
    val decorView = window?.window?.decorView
    decorView?.let {
      it.setViewTreeLifecycleOwner(this)
      it.setViewTreeViewModelStoreOwner(this)
      it.setViewTreeSavedStateRegistryOwner(this)
    }

    val composeView =
      ComposeView(this).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setViewTreeLifecycleOwner(this@KeyboardInputMethodService)
        setViewTreeViewModelStoreOwner(this@KeyboardInputMethodService)
        setViewTreeSavedStateRegistryOwner(this@KeyboardInputMethodService)
        setContent {
          AkuraTheme {
            val uiState by controller.state.collectAsState()
            KeyboardRootView(
              state = uiState,
              onCharacter = {
                performKeyHaptic()
                controller.onCharacterKey(it)
              },
              onPunctuation = {
                performKeyHaptic()
                controller.onPunctuationKey(it)
              },
              onShortcut = {
                performKeyHaptic()
                controller.onShortcutSnippet(it)
              },
              onSpace = {
                performKeyHaptic()
                controller.onSpace()
              },
              onBackspace = {
                performKeyHaptic()
                controller.onBackspace()
              },
              onEnter = {
                performKeyHaptic()
                controller.onEnter()
              },
              onShiftTap = {
                performKeyHaptic()
                controller.onShiftTap()
              },
              onShiftLongPress = {
                performKeyHaptic()
                controller.onShiftLongPress()
              },
              onToggleLanguage = {
                performKeyHaptic()
                controller.onToggleLanguage()
              },
              onSelectSuggestion = {
                performKeyHaptic()
                controller.onSelectSuggestion(it)
              },
              onSetLayout = {
                performKeyHaptic()
                controller.onSetLayout(it)
              },
              onSelectEmojiCategory = { controller.onSelectEmojiCategory(it) },
              onEmojiSelected = {
                performKeyHaptic()
                controller.onEmojiSelected(it)
              },
              onSwitchIme = {
                performKeyHaptic()
                controller.onSwitchToNextIme()
              },
            )
          }
        }
      }
    return composeView
  }

  override fun onWindowShown() {
    super.onWindowShown()
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
  }

  override fun onWindowHidden() {
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
    super.onWindowHidden()
  }

  override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
    super.onStartInput(attribute, restarting)
    controller.setHasNextInputMethod(hasOtherInputMethod())
    controller.onStartInput(attribute)
  }

  override fun onStartInputView(editorInfo: EditorInfo?, restarting: Boolean) {
    super.onStartInputView(editorInfo, restarting)
    controller.setHasNextInputMethod(hasOtherInputMethod())
    controller.onStartInput(editorInfo)
  }

  override fun onFinishInput() {
    controller.onFinishInput()
    super.onFinishInput()
  }

  override fun onEvaluateFullscreenMode(): Boolean = false

  override fun onDestroy() {
    controller.onFinishInput()
    serviceScope.cancel()
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    store.clear()
    super.onDestroy()
  }

  private fun hasOtherInputMethod(): Boolean {
    val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager ?: return false
    return imm.enabledInputMethodList.size > 1
  }

  private fun switchToNextKeyboard() {
    val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager ?: return
    val token = window?.window?.attributes?.token
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
      switchToNextInputMethod(false)
    } else if (token != null) {
      @Suppress("DEPRECATION")
      imm.switchToNextInputMethod(token, false)
    }
  }

  private fun performKeyHaptic() {
    if (!controller.state.value.hapticFeedbackEnabled) return
    val vibrator =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = getSystemService(VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
      } else {
        @Suppress("DEPRECATION")
        getSystemService(VIBRATOR_SERVICE) as? Vibrator
      } ?: return

    if (!vibrator.hasVibrator()) return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      vibrator.vibrate(VibrationEffect.createOneShot(14L, VibrationEffect.DEFAULT_AMPLITUDE))
    } else {
      @Suppress("DEPRECATION")
      vibrator.vibrate(14L)
    }
  }
}
