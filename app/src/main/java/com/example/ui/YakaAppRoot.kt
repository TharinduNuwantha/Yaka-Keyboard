package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.settings.KeyboardHeightPreset
import com.example.settings.KeyboardInputMode
import com.example.settings.ThemeMode
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.screens.TestScreen
import com.example.ui.screens.ThemeStudioActions
import com.example.ui.screens.ThemeStudioScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.YakaThemeTokens

@Composable
fun YakaAppRoot(
  state: MainUiState,
  onSelectTab: (AppTab) -> Unit,
  onEnableKeyboard: () -> Unit,
  onSelectDefaultKeyboard: () -> Unit,
  onSelectDefaultInputMode: (KeyboardInputMode) -> Unit,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onSelectHeightPreset: (KeyboardHeightPreset) -> Unit,
  onToggleVibration: (Boolean) -> Unit,
  onToggleKeypressEffects: (Boolean) -> Unit,
  onToggleDoubleSpacePeriod: (Boolean) -> Unit,
  onToggleSuggestionBar: (Boolean) -> Unit,
  onToggleToolbar: (Boolean) -> Unit,
  onToggleVoiceShortcut: (Boolean) -> Unit,
  onToggleEmojiShortcut: (Boolean) -> Unit,
  onToggleCalculatorShortcut: (Boolean) -> Unit,
  onToggleAutoCap: (Boolean) -> Unit,
  onSelectLongPressMs: (Int) -> Unit,
  onSelectClipboardRetention: (Int) -> Unit,
  onSaveShortcut: (String, String, String?) -> Unit,
  onDeleteShortcut: (String) -> Unit,
  onClearShortcuts: () -> Unit,
  onSaveCurrentClipboard: () -> Unit,
  onCopyClip: (String) -> Unit,
  onTogglePinClip: (String) -> Unit,
  onDeleteClip: (String) -> Unit,
  onClearClipboard: () -> Unit,
  onVoicePermissionResult: () -> Unit,
  onOpenPrivacy: () -> Unit,
  onClosePrivacy: () -> Unit,
  themeStudioActions: ThemeStudioActions,
) {
  val palette = YakaThemeTokens.palette
  val navItems =
    listOf(
      Triple(AppTab.SETUP, R.string.nav_setup, Icons.Rounded.VerifiedUser to Icons.Outlined.VerifiedUser),
      Triple(AppTab.THEMES, R.string.nav_themes, Icons.Rounded.Palette to Icons.Outlined.Palette),
      Triple(AppTab.TEST, R.string.nav_test, Icons.Rounded.Keyboard to Icons.Outlined.Keyboard),
      Triple(AppTab.TOOLS, R.string.nav_tools, Icons.Rounded.Build to Icons.Outlined.Build),
      Triple(AppTab.SETTINGS, R.string.nav_settings, Icons.Rounded.Settings to Icons.Outlined.Settings),
    )

  BoxWithConstraints(modifier = Modifier.fillMaxSize().background(palette.background)) {
    val useRail = maxWidth >= 600.dp

    if (useRail) {
      Scaffold(containerColor = palette.background) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          NavigationRail(containerColor = palette.surfaceLow) {
            navItems.forEach { (tab, labelRes, icons) ->
              val selected = state.selectedTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) icons.first else icons.second,
                    contentDescription = stringResource(labelRes),
                  )
                },
                label = { Text(stringResource(labelRes)) },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = palette.accent,
                    selectedTextColor = palette.accent,
                    indicatorColor = palette.accentContainer,
                    unselectedIconColor = palette.textSecondary,
                    unselectedTextColor = palette.textSecondary,
                  ),
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
              )
            }
          }
          AppTabContent(
            state = state,
            onEnableKeyboard = onEnableKeyboard,
            onSelectDefaultKeyboard = onSelectDefaultKeyboard,
            onOpenTest = { onSelectTab(AppTab.TEST) },
            onOpenTools = { onSelectTab(AppTab.TOOLS) },
            onOpenSettings = { onSelectTab(AppTab.SETTINGS) },
            onSelectDefaultInputMode = onSelectDefaultInputMode,
            onSelectThemeMode = onSelectThemeMode,
            onSelectHeightPreset = onSelectHeightPreset,
            onToggleVibration = onToggleVibration,
            onToggleKeypressEffects = onToggleKeypressEffects,
            onToggleDoubleSpacePeriod = onToggleDoubleSpacePeriod,
            onToggleSuggestionBar = onToggleSuggestionBar,
            onToggleToolbar = onToggleToolbar,
            onToggleVoiceShortcut = onToggleVoiceShortcut,
            onToggleEmojiShortcut = onToggleEmojiShortcut,
            onToggleCalculatorShortcut = onToggleCalculatorShortcut,
            onToggleAutoCap = onToggleAutoCap,
            onSelectLongPressMs = onSelectLongPressMs,
            onSelectClipboardRetention = onSelectClipboardRetention,
            onSaveShortcut = onSaveShortcut,
            onDeleteShortcut = onDeleteShortcut,
            onClearShortcuts = onClearShortcuts,
            onSaveCurrentClipboard = onSaveCurrentClipboard,
            onCopyClip = onCopyClip,
            onTogglePinClip = onTogglePinClip,
            onDeleteClip = onDeleteClip,
            onClearClipboard = onClearClipboard,
            onVoicePermissionResult = onVoicePermissionResult,
            onOpenPrivacy = onOpenPrivacy,
            onClosePrivacy = onClosePrivacy,
            themeStudioActions = themeStudioActions,
            modifier = Modifier.weight(1f),
          )
        }
      }
    } else {
      Scaffold(
        containerColor = palette.background,
        bottomBar = {
          if (!state.showPrivacy) {
            NavigationBar(containerColor = palette.surfaceLow) {
              navItems.forEach { (tab, labelRes, icons) ->
                val selected = state.selectedTab == tab
                NavigationBarItem(
                  selected = selected,
                  onClick = { onSelectTab(tab) },
                  icon = {
                    Icon(
                      imageVector = if (selected) icons.first else icons.second,
                      contentDescription = stringResource(labelRes),
                    )
                  },
                  label = { Text(stringResource(labelRes)) },
                  colors =
                    NavigationBarItemDefaults.colors(
                      selectedIconColor = palette.accent,
                      selectedTextColor = palette.accent,
                      indicatorColor = palette.accentContainer,
                      unselectedIconColor = palette.textSecondary,
                      unselectedTextColor = palette.textSecondary,
                    ),
                  modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        AppTabContent(
          state = state,
          onEnableKeyboard = onEnableKeyboard,
          onSelectDefaultKeyboard = onSelectDefaultKeyboard,
          onOpenTest = { onSelectTab(AppTab.TEST) },
          onOpenTools = { onSelectTab(AppTab.TOOLS) },
          onOpenSettings = { onSelectTab(AppTab.SETTINGS) },
          onSelectDefaultInputMode = onSelectDefaultInputMode,
          onSelectThemeMode = onSelectThemeMode,
          onSelectHeightPreset = onSelectHeightPreset,
          onToggleVibration = onToggleVibration,
          onToggleKeypressEffects = onToggleKeypressEffects,
          onToggleDoubleSpacePeriod = onToggleDoubleSpacePeriod,
          onToggleSuggestionBar = onToggleSuggestionBar,
          onToggleToolbar = onToggleToolbar,
          onToggleVoiceShortcut = onToggleVoiceShortcut,
          onToggleEmojiShortcut = onToggleEmojiShortcut,
          onToggleCalculatorShortcut = onToggleCalculatorShortcut,
          onToggleAutoCap = onToggleAutoCap,
          onSelectLongPressMs = onSelectLongPressMs,
          onSelectClipboardRetention = onSelectClipboardRetention,
          onSaveShortcut = onSaveShortcut,
          onDeleteShortcut = onDeleteShortcut,
          onClearShortcuts = onClearShortcuts,
          onSaveCurrentClipboard = onSaveCurrentClipboard,
          onCopyClip = onCopyClip,
          onTogglePinClip = onTogglePinClip,
          onDeleteClip = onDeleteClip,
          onClearClipboard = onClearClipboard,
          onVoicePermissionResult = onVoicePermissionResult,
          onOpenPrivacy = onOpenPrivacy,
          onClosePrivacy = onClosePrivacy,
          themeStudioActions = themeStudioActions,
          modifier = Modifier.fillMaxSize().padding(innerPadding),
        )
      }
    }
  }
}

@Composable
private fun AppTabContent(
  state: MainUiState,
  onEnableKeyboard: () -> Unit,
  onSelectDefaultKeyboard: () -> Unit,
  onOpenTest: () -> Unit,
  onOpenTools: () -> Unit,
  onOpenSettings: () -> Unit,
  onSelectDefaultInputMode: (KeyboardInputMode) -> Unit,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onSelectHeightPreset: (KeyboardHeightPreset) -> Unit,
  onToggleVibration: (Boolean) -> Unit,
  onToggleKeypressEffects: (Boolean) -> Unit,
  onToggleDoubleSpacePeriod: (Boolean) -> Unit,
  onToggleSuggestionBar: (Boolean) -> Unit,
  onToggleToolbar: (Boolean) -> Unit,
  onToggleVoiceShortcut: (Boolean) -> Unit,
  onToggleEmojiShortcut: (Boolean) -> Unit,
  onToggleCalculatorShortcut: (Boolean) -> Unit,
  onToggleAutoCap: (Boolean) -> Unit,
  onSelectLongPressMs: (Int) -> Unit,
  onSelectClipboardRetention: (Int) -> Unit,
  onSaveShortcut: (String, String, String?) -> Unit,
  onDeleteShortcut: (String) -> Unit,
  onClearShortcuts: () -> Unit,
  onSaveCurrentClipboard: () -> Unit,
  onCopyClip: (String) -> Unit,
  onTogglePinClip: (String) -> Unit,
  onDeleteClip: (String) -> Unit,
  onClearClipboard: () -> Unit,
  onVoicePermissionResult: () -> Unit,
  onOpenPrivacy: () -> Unit,
  onClosePrivacy: () -> Unit,
  themeStudioActions: ThemeStudioActions,
  modifier: Modifier = Modifier,
) {
  if (state.showPrivacy) {
    PrivacyScreen(onBack = onClosePrivacy, modifier = modifier)
  } else {
    when (state.selectedTab) {
      AppTab.SETUP ->
        SetupScreen(
          status = state.setupStatus,
          onEnableKeyboard = onEnableKeyboard,
          onSelectDefault = onSelectDefaultKeyboard,
          onOpenTest = onOpenTest,
          onOpenSettings = onOpenSettings,
          modifier = modifier,
        )
      AppTab.THEMES ->
        ThemeStudioScreen(
          themePrefs = state.themePrefs,
          previewBitmap = state.themePreviewBitmap,
          feedback = state.themeFeedback,
          actions = themeStudioActions,
          modifier = modifier,
        )
      AppTab.TEST ->
        TestScreen(
          status = state.setupStatus,
          onPickKeyboard = onSelectDefaultKeyboard,
          modifier = modifier,
        )
      AppTab.TOOLS ->
        ToolsScreen(
          shortcuts = state.shortcuts,
          clipboardItems = state.clipboardItems,
          clipboardFeedback = state.clipboardFeedback,
          hasMicPermission = state.hasMicPermission,
          hasSpeechService = state.hasSpeechService,
          onSaveShortcut = onSaveShortcut,
          onDeleteShortcut = onDeleteShortcut,
          onSaveCurrentClipboard = onSaveCurrentClipboard,
          onCopyClip = onCopyClip,
          onTogglePinClip = onTogglePinClip,
          onDeleteClip = onDeleteClip,
          onClearClipboard = onClearClipboard,
          onVoicePermissionResult = onVoicePermissionResult,
          modifier = modifier,
        )
      AppTab.SETTINGS ->
        SettingsScreen(
          settings = state.settings,
          onSelectDefaultInputMode = onSelectDefaultInputMode,
          onSelectThemeMode = onSelectThemeMode,
          onSelectHeightPreset = onSelectHeightPreset,
          onToggleVibration = onToggleVibration,
          onToggleKeypressEffects = onToggleKeypressEffects,
          onToggleDoubleSpacePeriod = onToggleDoubleSpacePeriod,
          onToggleSuggestionBar = onToggleSuggestionBar,
          onToggleToolbar = onToggleToolbar,
          onToggleVoiceShortcut = onToggleVoiceShortcut,
          onToggleEmojiShortcut = onToggleEmojiShortcut,
          onToggleCalculatorShortcut = onToggleCalculatorShortcut,
          onToggleAutoCap = onToggleAutoCap,
          onSelectLongPressMs = onSelectLongPressMs,
          onSelectClipboardRetention = onSelectClipboardRetention,
          onOpenTools = onOpenTools,
          onClearClipboard = onClearClipboard,
          onClearShortcuts = onClearShortcuts,
          onOpenPrivacy = onOpenPrivacy,
          modifier = modifier,
        )
    }
  }
}
