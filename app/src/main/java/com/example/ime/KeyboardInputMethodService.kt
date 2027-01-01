package com.example.ime

import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.view.inputmethod.InputMethodSubtype
import com.example.settings.KeyboardInputMode
import com.example.MainActivity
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
import com.example.themes.KeyboardBackgroundManager
import com.example.themes.ThemeRepository
import com.example.tools.AppSearchManager
import com.example.tools.ClipboardHistoryManager
import com.example.tools.EmojiHistoryManager
import com.example.tools.QuickTextManager
import com.example.tools.VoiceTypingManager
import com.example.ui.theme.YakaTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Real Android InputMethodService for Yaka Keyboard (යකා Keyboard).
 * Connects the 3 typing layouts (Sinhala Phonetic, Sinhala Wijesekara, English),
 * Voice Typing, Emoji History, Calculator, Quick Text, explicit Smart Clipboard, and App Search.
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
  private lateinit var themeRepository: ThemeRepository
  private lateinit var backgroundManager: KeyboardBackgroundManager
  private lateinit var quickTextManager: QuickTextManager
  private lateinit var clipboardManager: ClipboardHistoryManager
  private lateinit var emojiHistoryManager: EmojiHistoryManager
  private lateinit var appSearchManager: AppSearchManager
  private lateinit var voiceTypingManager: VoiceTypingManager
  private lateinit var controller: KeyboardController

  private var cachedVibrator: Vibrator? = null
  private var cachedHasVibrator: Boolean = false
  private var cachedAudioManager: AudioManager? = null
  private var currentRetentionLimit: Int = 25
  private var lastInputFieldSignature: String? = null

  override fun onCreate() {
    super.onCreate()
    savedStateRegistryController.performRestore(null)
    moveLifecycleTo(Lifecycle.State.CREATED)

    cachedVibrator =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (getSystemService(VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
      } else {
        @Suppress("DEPRECATION")
        getSystemService(VIBRATOR_SERVICE) as? Vibrator
      }
    cachedHasVibrator = cachedVibrator?.hasVibrator() == true
    cachedAudioManager = getSystemService(AUDIO_SERVICE) as? AudioManager

    settingsRepository = KeyboardSettingsRepository(applicationContext)
    themeRepository = ThemeRepository(applicationContext)
    backgroundManager = KeyboardBackgroundManager(applicationContext)
    quickTextManager = QuickTextManager(applicationContext)
    clipboardManager = ClipboardHistoryManager(applicationContext)
    emojiHistoryManager = EmojiHistoryManager(applicationContext)
    appSearchManager = AppSearchManager(applicationContext)
    voiceTypingManager = VoiceTypingManager(applicationContext)

    controller =
      KeyboardController(
        target = InputConnectionTarget { currentInputConnection },
        onSwitchIme = { switchToNextKeyboard() },
        onHideKeyboard = { requestHideSelf(0) },
        onEmojiUsed = { emoji -> serviceScope.launch { emojiHistoryManager.recordUsed(emoji) } },
        onInputModePersisted = { mode ->
          serviceScope.launch { settingsRepository.saveLastSelectedInputMode(mode) }
        },
      )

    serviceScope.launch {
      settingsRepository.settingsFlow.collect { settings ->
        currentRetentionLimit = settings.clipboardRetentionLimit
        controller.updateSettings(settings)
      }
    }
    serviceScope.launch {
      themeRepository.themeStateFlow.collect { themePrefs ->
        val theme = themePrefs.activeTheme
        val bitmap = backgroundManager.loadBitmap(theme.photoFileName)
        controller.updateTheme(theme, bitmap)
      }
    }
    serviceScope.launch {
      quickTextManager.shortcutsFlow.collect { controller.updateShortcuts(it) }
    }
    serviceScope.launch {
      clipboardManager.itemsFlow.collect { controller.updateClipboardItems(it) }
    }
    serviceScope.launch {
      emojiHistoryManager.stateFlow.collect { controller.updateEmojiHistory(it) }
    }
    serviceScope.launch {
      voiceTypingManager.state.collect { controller.updateVoiceState(it) }
    }
  }

  override fun onCreateInputView(): View {
    val decorView = window?.window?.decorView
    decorView?.let {
      it.setViewTreeLifecycleOwner(this)
      it.setViewTreeViewModelStoreOwner(this)
      it.setViewTreeSavedStateRegistryOwner(this)
    }

    return ComposeView(this).apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setViewTreeLifecycleOwner(this@KeyboardInputMethodService)
      setViewTreeViewModelStoreOwner(this@KeyboardInputMethodService)
      setViewTreeSavedStateRegistryOwner(this@KeyboardInputMethodService)
      setContent {
        val uiState by controller.state.collectAsState()
        YakaTheme(themeMode = uiState.themeMode) {
          KeyboardRootView(
            state = uiState,
            onCharacter = {
              performKeyHaptic()
              controller.onCharacterKey(it)
            },
            onWijesekaraKey = {
              performKeyHaptic()
              controller.onWijesekaraKey(it)
            },
            onPunctuation = {
              performKeyHaptic()
              controller.onPunctuationKey(it)
            },
            onShortcut = {
              performKeyHaptic()
              controller.onShortcutSnippet(it)
            },
            onExpandQuickText = {
              performKeyHaptic()
              controller.onExpandQuickText(it)
            },
            onSpace = {
              performKeyFeedback(AudioManager.FX_KEYPRESS_SPACEBAR)
              controller.onSpace()
            },
            onBackspace = {
              performKeyFeedback(AudioManager.FX_KEYPRESS_DELETE)
              controller.onBackspace()
            },
            onEnter = {
              performKeyFeedback(AudioManager.FX_KEYPRESS_RETURN)
              controller.onEnter()
            },
            onShiftTap = {
              performKeyFeedback()
              controller.onShiftTap()
            },
            onShiftLongPress = {
              performKeyHaptic()
              controller.onShiftLongPress()
            },
            onCycleInputMode = {
              performKeyHaptic()
              controller.onCycleInputMode()
            },
            onSelectInputMode = {
              performKeyHaptic()
              controller.onSelectInputMode(it)
            },
            onSelectSuggestion = {
              performKeyHaptic()
              controller.onSelectSuggestion(it)
            },
            onSetLayout = {
              performKeyHaptic()
              controller.onSetLayout(it)
            },
            onSetPanel = { panel ->
              performKeyHaptic()
              controller.onSetPanel(panel)
              if (panel == KeyboardPanel.APP_SEARCH) {
                serviceScope.launch {
                  val apps = appSearchManager.loadLaunchableApps()
                  controller.updateLaunchableApps(apps)
                }
              }
            },
            onCalculatorKey = {
              performKeyHaptic()
              controller.onCalculatorKey(it)
            },
            onInsertCalculatorResult = {
              performKeyHaptic()
              controller.onInsertCalculatorResult()
            },
            onSaveCurrentClipboard = {
              serviceScope.launch {
                val saved = clipboardManager.saveCurrentClipboard(currentRetentionLimit)
                controller.setClipboardStatusMessage(
                  if (saved) "Saved copied text locally." else "No non-sensitive copied text found."
                )
              }
            },
            onPasteClipboardItem = {
              performKeyHaptic()
              controller.onInsertPlainText(it.text)
            },
            onCopyClipboardItem = {
              clipboardManager.copyToSystemClipboard(it.text)
              controller.setClipboardStatusMessage("Copied to system clipboard.")
            },
            onPinClipboardItem = {
              serviceScope.launch { clipboardManager.togglePin(it.id) }
            },
            onDeleteClipboardItem = {
              serviceScope.launch { clipboardManager.delete(it.id) }
            },
            onClearAllClipboard = {
              serviceScope.launch {
                clipboardManager.clearAll()
                controller.setClipboardStatusMessage("Cleared saved clipboard items.")
              }
            },
            onClipboardSearchChange = { controller.updateClipboardSearch(it) },
            onSelectEmojiCategory = { controller.onSelectEmojiCategory(it) },
            onEmojiSearchChange = { controller.updateEmojiSearch(it) },
            onEmojiSelected = {
              performKeyHaptic()
              controller.onEmojiSelected(it)
            },
            onToggleEmojiFavorite = { emoji ->
              performKeyHaptic()
              serviceScope.launch { emojiHistoryManager.toggleFavorite(emoji) }
            },
            onAppSearchChange = { controller.updateAppSearch(it) },
            onLaunchApp = { pkg ->
              if (appSearchManager.launchApp(pkg)) {
                controller.onSetPanel(KeyboardPanel.NONE)
              }
            },
            onVoiceStart = { locale -> voiceTypingManager.startListening(locale) },
            onVoiceStop = { voiceTypingManager.stopListening() },
            onVoiceCancel = { voiceTypingManager.cancel() },
            onVoiceSetLocale = { locale -> voiceTypingManager.setLocale(locale) },
            onVoiceInsert = { text ->
              performKeyFeedback()
              controller.onInsertPlainText(text, closePanel = true)
              voiceTypingManager.clearRecognized()
            },
            onInsertStyledText = { styled ->
              performKeyFeedback()
              controller.onInsertStyledText(styled)
            },
            onSwitchIme = {
              performKeyFeedback()
              controller.onSwitchToNextIme()
            },
            onOpenSettings = {
              performKeyHaptic()
              openCompanionSettings()
            },
            onHideKeyboard = {
              performKeyHaptic()
              voiceTypingManager.cancel()
              controller.onDismissKeyboard()
            },
          )
        }
      }
    }
  }

  override fun onWindowShown() {
    super.onWindowShown()
    controller.setKeyboardVisible(true)
    moveLifecycleTo(Lifecycle.State.RESUMED)
  }

  override fun onWindowHidden() {
    controller.setKeyboardVisible(false)
    voiceTypingManager.cancel()
    moveLifecycleTo(Lifecycle.State.CREATED)
    super.onWindowHidden()
  }

  override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
    super.onStartInput(attribute, restarting)
    lastInputFieldSignature = editorSignature(attribute)
    controller.setHasNextInputMethod(hasOtherInputMethod())
    controller.onStartInput(attribute, restarting)
  }

  override fun onStartInputView(editorInfo: EditorInfo?, restarting: Boolean) {
    super.onStartInputView(editorInfo, restarting)
    controller.setKeyboardVisible(true)
    moveLifecycleTo(Lifecycle.State.RESUMED)
    controller.setHasNextInputMethod(hasOtherInputMethod())
    val signature = editorSignature(editorInfo)
    if (signature != lastInputFieldSignature || !restarting) {
      if (signature != lastInputFieldSignature) {
        lastInputFieldSignature = signature
        controller.onStartInput(editorInfo, restarting)
      }
    }
  }

  override fun onCurrentInputMethodSubtypeChanged(newSubtype: InputMethodSubtype?) {
    super.onCurrentInputMethodSubtypeChanged(newSubtype)
    val extra = newSubtype?.extraValue ?: return
    val mode =
      when {
        extra.contains("mode=si_wijesekara") -> KeyboardInputMode.SINHALA_WIJESEKARA
        extra.contains("mode=en") -> KeyboardInputMode.ENGLISH
        extra.contains("mode=si_phonetic") -> KeyboardInputMode.SINHALA_PHONETIC
        else -> null
      } ?: return
    controller.onSystemSubtypeChanged(mode)
  }

  override fun onUpdateSelection(
    oldSelStart: Int,
    oldSelEnd: Int,
    newSelStart: Int,
    newSelEnd: Int,
    candidatesStart: Int,
    candidatesEnd: Int,
  ) {
    super.onUpdateSelection(
      oldSelStart,
      oldSelEnd,
      newSelStart,
      newSelEnd,
      candidatesStart,
      candidatesEnd,
    )
    controller.onSelectionChanged(newSelStart, newSelEnd, candidatesStart, candidatesEnd)
  }

  override fun onFinishInput() {
    controller.setKeyboardVisible(false)
    lastInputFieldSignature = null
    voiceTypingManager.cancel()
    controller.onFinishInput()
    super.onFinishInput()
  }

  override fun onEvaluateFullscreenMode(): Boolean = false

  override fun onLowMemory() {
    super.onLowMemory()
    appSearchManager.releaseCache()
    backgroundManager.releaseCache()
  }

  override fun onTrimMemory(level: Int) {
    super.onTrimMemory(level)
    if (level >= TRIM_MEMORY_BACKGROUND) {
      appSearchManager.releaseCache()
    }
  }

  override fun onDestroy() {
    controller.setKeyboardVisible(false)
    lastInputFieldSignature = null
    voiceTypingManager.release()
    backgroundManager.releaseCache()
    appSearchManager.releaseCache()
    controller.onFinishInput()
    serviceScope.cancel()
    moveLifecycleTo(Lifecycle.State.DESTROYED)
    store.clear()
    super.onDestroy()
  }

  private fun editorSignature(info: EditorInfo?): String? {
    if (info == null) return null
    return "${info.packageName}|${info.fieldId}|${info.inputType}|${info.imeOptions}"
  }

  private fun moveLifecycleTo(target: Lifecycle.State) {
    if (lifecycleRegistry.currentState == Lifecycle.State.DESTROYED) return
    lifecycleRegistry.currentState = target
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

  private fun openCompanionSettings() {
    runCatching {
      val intent =
        Intent(this, MainActivity::class.java).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
          putExtra(MainActivity.EXTRA_OPEN_TAB, "SETTINGS")
        }
      startActivity(intent)
      requestHideSelf(0)
    }
  }

  private fun performKeyHaptic() {
    performKeyFeedback(AudioManager.FX_KEYPRESS_STANDARD)
  }

  private fun performKeyFeedback(soundEffect: Int = AudioManager.FX_KEYPRESS_STANDARD) {
    val snapshot = controller.state.value
    if (snapshot.keypressSoundEnabled) {
      cachedAudioManager?.playSoundEffect(soundEffect, -1f)
    }
    if (!snapshot.hapticFeedbackEnabled || !cachedHasVibrator) return
    val vibrator = cachedVibrator ?: return
    val intensity = snapshot.vibrationIntensity
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val amplitude =
        if (vibrator.hasAmplitudeControl()) intensity.amplitude else VibrationEffect.DEFAULT_AMPLITUDE
      vibrator.vibrate(VibrationEffect.createOneShot(intensity.durationMs, amplitude))
    } else {
      @Suppress("DEPRECATION")
      vibrator.vibrate(intensity.durationMs)
    }
  }
}
