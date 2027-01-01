package com.example.ime

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager

data class ImeSetupStatus(
  val isEnabled: Boolean = false,
  val isSelectedDefault: Boolean = false,
) {
  val completedSteps: Int
    get() = (if (isEnabled) 1 else 0) + (if (isSelectedDefault) 1 else 0)

  val isReady: Boolean
    get() = isEnabled && isSelectedDefault
}

object ImeStatusHelper {

  fun expectedComponentName(context: Context): ComponentName =
    ComponentName(context.packageName, KeyboardInputMethodService::class.java.name)

  fun queryStatus(context: Context): ImeSetupStatus {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
    val expected = expectedComponentName(context)
    val expectedShort = expected.flattenToShortString()
    val expectedFull = expected.flattenToString()

    val isEnabled =
      imm?.enabledInputMethodList?.any { info ->
        info.packageName == context.packageName &&
          info.serviceName == KeyboardInputMethodService::class.java.name
      } ?: false

    val currentDefault =
      Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
    val isDefault =
      currentDefault != null &&
        (currentDefault == expectedShort || currentDefault == expectedFull)

    return ImeSetupStatus(isEnabled = isEnabled, isSelectedDefault = isDefault)
  }

  fun openInputMethodSettings(context: Context) {
    val intent =
      Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    runCatching { context.startActivity(intent) }
      .onFailure {
        val fallback =
          Intent(Settings.ACTION_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        runCatching { context.startActivity(fallback) }
      }
  }

  fun showKeyboardPicker(context: Context) {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
    runCatching { imm?.showInputMethodPicker() }
  }
}
