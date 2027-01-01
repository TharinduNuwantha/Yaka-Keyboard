package com.example.tools

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class VoiceStatus {
  IDLE,
  PERMISSION_NEEDED,
  UNAVAILABLE,
  LISTENING,
  READY,
  ERROR,
}

data class VoiceTypingState(
  val status: VoiceStatus = VoiceStatus.IDLE,
  val localeTag: String = "si-LK",
  val partialText: String = "",
  val recognizedText: String = "",
  val errorMessage: String? = null,
)

/**
 * Explicit, user-triggered Android SpeechRecognizer wrapper.
 * - Never listens in the background.
 * - Never records or stores audio files.
 * - Reports missing RECORD_AUDIO permission or missing system recognition service honestly.
 * - Does not claim offline Sinhala recognition; delegates to the device's installed speech service.
 */
class VoiceTypingManager(private val context: Context) {

  private var recognizer: SpeechRecognizer? = null

  private val _state = MutableStateFlow(VoiceTypingState())
  val state: StateFlow<VoiceTypingState> = _state.asStateFlow()

  fun hasRecordAudioPermission(): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
      PackageManager.PERMISSION_GRANTED

  fun isRecognitionServiceAvailable(): Boolean =
    runCatching { SpeechRecognizer.isRecognitionAvailable(context) }.getOrDefault(false)

  fun setLocale(localeTag: String) {
    _state.value = _state.value.copy(localeTag = localeTag)
  }

  fun startListening(localeTag: String = _state.value.localeTag) {
    if (!hasRecordAudioPermission()) {
      _state.value =
        VoiceTypingState(
          status = VoiceStatus.PERMISSION_NEEDED,
          localeTag = localeTag,
          errorMessage = "Allow Microphone access in Yaka Keyboard Home or Android Settings to use voice typing.",
        )
      return
    }
    if (!isRecognitionServiceAvailable()) {
      _state.value =
        VoiceTypingState(
          status = VoiceStatus.UNAVAILABLE,
          localeTag = localeTag,
          errorMessage = "No speech recognition service is installed on this device.",
        )
      return
    }

    stopAndDestroyRecognizer()
    _state.value =
      VoiceTypingState(
        status = VoiceStatus.LISTENING,
        localeTag = localeTag,
        partialText = "",
        recognizedText = "",
        errorMessage = null,
      )

    val sr =
      runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrElse {
        _state.value =
          VoiceTypingState(
            status = VoiceStatus.UNAVAILABLE,
            localeTag = localeTag,
            errorMessage = "Could not start the device speech recognition service.",
          )
        return
      }
    recognizer = sr
    sr.setRecognitionListener(
      object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
          _state.value = _state.value.copy(status = VoiceStatus.LISTENING, errorMessage = null)
        }

        override fun onBeginningOfSpeech() = Unit

        override fun onRmsChanged(rmsdB: Float) = Unit

        override fun onBufferReceived(buffer: ByteArray?) = Unit

        override fun onEndOfSpeech() = Unit

        override fun onError(error: Int) {
          val msg = mapErrorMessage(error, localeTag)
          _state.value =
            _state.value.copy(
              status = VoiceStatus.ERROR,
              errorMessage = msg,
            )
        }

        override fun onResults(results: Bundle?) {
          val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
          val best = matches?.firstOrNull()?.trim().orEmpty()
          if (best.isEmpty()) {
            _state.value =
              _state.value.copy(
                status = VoiceStatus.ERROR,
                errorMessage = "No speech recognized. Tap Mic to try again.",
              )
          } else {
            _state.value =
              _state.value.copy(
                status = VoiceStatus.READY,
                recognizedText = best,
                partialText = "",
                errorMessage = null,
              )
          }
        }

        override fun onPartialResults(partialResults: Bundle?) {
          val partial =
            partialResults
              ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
              ?.firstOrNull()
              ?.trim()
              .orEmpty()
          if (partial.isNotEmpty()) {
            _state.value = _state.value.copy(partialText = partial)
          }
        }

        override fun onEvent(eventType: Int, params: Bundle?) = Unit
      }
    )

    val intent =
      Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
      }
    runCatching { sr.startListening(intent) }
      .onFailure {
        _state.value =
          VoiceTypingState(
            status = VoiceStatus.ERROR,
            localeTag = localeTag,
            errorMessage = "Unable to start speech recognition for $localeTag.",
          )
      }
  }

  fun stopListening() {
    runCatching { recognizer?.stopListening() }
  }

  fun cancel() {
    stopAndDestroyRecognizer()
    _state.value = VoiceTypingState(status = VoiceStatus.IDLE, localeTag = _state.value.localeTag)
  }

  fun clearRecognized() {
    _state.value = VoiceTypingState(status = VoiceStatus.IDLE, localeTag = _state.value.localeTag)
  }

  fun release() {
    stopAndDestroyRecognizer()
  }

  private fun stopAndDestroyRecognizer() {
    val sr = recognizer ?: return
    recognizer = null
    runCatching { sr.cancel() }
    runCatching { sr.destroy() }
  }

  private fun mapErrorMessage(error: Int, localeTag: String): String =
    when (error) {
      SpeechRecognizer.ERROR_AUDIO -> "Audio capture error. Check your microphone."
      SpeechRecognizer.ERROR_CLIENT -> "Speech request cancelled."
      SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
        "Microphone permission is required for voice typing."
      SpeechRecognizer.ERROR_NETWORK,
      SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
        "Network required by the speech service. Check your connection."
      SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that. Tap Mic to try again."
      SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech service is busy. Try again shortly."
      SpeechRecognizer.ERROR_SERVER -> "Speech service reported an error."
      SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected. Tap Mic to retry."
      SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
      SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
        "$localeTag speech pack isn't available on this device's speech service."
      else -> "Voice recognition failed. Please try again."
    }
}
