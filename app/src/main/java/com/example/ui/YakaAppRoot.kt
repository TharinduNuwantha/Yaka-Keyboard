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
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.SettingsActions
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SettingsSection
import com.example.ui.screens.SetupScreen
import com.example.ui.screens.StylishTextScreen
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
  onOpenSettingsSection: (SettingsSection?) -> Unit,
  onConsumeSettingsFocus: () -> Unit,
  onSaveShortcut: (String, String, String?) -> Unit,
  onDeleteShortcut: (String) -> Unit,
  onSaveCurrentClipboard: () -> Unit,
  onCopyClip: (String) -> Unit,
  onTogglePinClip: (String) -> Unit,
  onDeleteClip: (String) -> Unit,
  onClearClipboard: () -> Unit,
  onClearShortcuts: () -> Unit,
  onClearEmojiHistory: () -> Unit,
  onVoicePermissionResult: () -> Unit,
  onOpenPrivacy: () -> Unit,
  onClosePrivacy: () -> Unit,
  onOpenStylishText: () -> Unit,
  onCloseStylishText: () -> Unit,
  onCopyPlainText: (String) -> Unit,
  onShareText: (String) -> Unit,
  settingsActions: SettingsActions,
  themeStudioActions: ThemeStudioActions,
) {
  val palette = YakaThemeTokens.palette
  val hideChrome = state.showPrivacy || state.showStylishText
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
          if (!hideChrome) {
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
          }
          AppTabContent(
            state = state,
            onEnableKeyboard = onEnableKeyboard,
            onSelectDefaultKeyboard = onSelectDefaultKeyboard,
            onOpenTest = { onSelectTab(AppTab.TEST) },
            onOpenThemeStudio = { onSelectTab(AppTab.THEMES) },
            onOpenStylishText = onOpenStylishText,
            onCloseStylishText = onCloseStylishText,
            onOpenSettingsSection = onOpenSettingsSection,
            onConsumeSettingsFocus = onConsumeSettingsFocus,
            onSaveShortcut = onSaveShortcut,
            onDeleteShortcut = onDeleteShortcut,
            onSaveCurrentClipboard = onSaveCurrentClipboard,
            onCopyClip = onCopyClip,
            onTogglePinClip = onTogglePinClip,
            onDeleteClip = onDeleteClip,
            onClearClipboard = onClearClipboard,
            onClearShortcuts = onClearShortcuts,
            onClearEmojiHistory = onClearEmojiHistory,
            onVoicePermissionResult = onVoicePermissionResult,
            onOpenPrivacy = onOpenPrivacy,
            onClosePrivacy = onClosePrivacy,
            onCopyPlainText = onCopyPlainText,
            onShareText = onShareText,
            settingsActions = settingsActions,
            themeStudioActions = themeStudioActions,
            modifier = Modifier.weight(1f),
          )
        }
      }
    } else {
      Scaffold(
        containerColor = palette.background,
        bottomBar = {
          if (!hideChrome) {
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
          onOpenThemeStudio = { onSelectTab(AppTab.THEMES) },
          onOpenStylishText = onOpenStylishText,
          onCloseStylishText = onCloseStylishText,
          onOpenSettingsSection = onOpenSettingsSection,
          onConsumeSettingsFocus = onConsumeSettingsFocus,
          onSaveShortcut = onSaveShortcut,
          onDeleteShortcut = onDeleteShortcut,
          onSaveCurrentClipboard = onSaveCurrentClipboard,
          onCopyClip = onCopyClip,
          onTogglePinClip = onTogglePinClip,
          onDeleteClip = onDeleteClip,
          onClearClipboard = onClearClipboard,
          onClearShortcuts = onClearShortcuts,
          onClearEmojiHistory = onClearEmojiHistory,
          onVoicePermissionResult = onVoicePermissionResult,
          onOpenPrivacy = onOpenPrivacy,
          onClosePrivacy = onClosePrivacy,
          onCopyPlainText = onCopyPlainText,
          onShareText = onShareText,
          settingsActions = settingsActions,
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
  onOpenThemeStudio: () -> Unit,
  onOpenStylishText: () -> Unit,
  onCloseStylishText: () -> Unit,
  onOpenSettingsSection: (SettingsSection?) -> Unit,
  onConsumeSettingsFocus: () -> Unit,
  onSaveShortcut: (String, String, String?) -> Unit,
  onDeleteShortcut: (String) -> Unit,
  onSaveCurrentClipboard: () -> Unit,
  onCopyClip: (String) -> Unit,
  onTogglePinClip: (String) -> Unit,
  onDeleteClip: (String) -> Unit,
  onClearClipboard: () -> Unit,
  onClearShortcuts: () -> Unit,
  onClearEmojiHistory: () -> Unit,
  onVoicePermissionResult: () -> Unit,
  onOpenPrivacy: () -> Unit,
  onClosePrivacy: () -> Unit,
  onCopyPlainText: (String) -> Unit,
  onShareText: (String) -> Unit,
  settingsActions: SettingsActions,
  themeStudioActions: ThemeStudioActions,
  modifier: Modifier = Modifier,
) {
  when {
    state.showPrivacy ->
      PrivacyScreen(
        hasMicPermission = state.hasMicPermission,
        clipboardRetentionLimit = state.settings.clipboardRetentionLimit,
        onClearClipboard = onClearClipboard,
        onClearShortcuts = onClearShortcuts,
        onClearEmojiHistory = onClearEmojiHistory,
        onBack = onClosePrivacy,
        modifier = modifier,
      )
    state.showStylishText ->
      StylishTextScreen(
        onBack = onCloseStylishText,
        onCopyText = onCopyPlainText,
        onShareText = onShareText,
        modifier = modifier,
      )
    else ->
      when (state.selectedTab) {
        AppTab.SETUP ->
          SetupScreen(
            status = state.setupStatus,
            settings = state.settings,
            activeTheme = state.themePrefs.activeTheme,
            onEnableKeyboard = onEnableKeyboard,
            onSelectDefault = onSelectDefaultKeyboard,
            onOpenTest = onOpenTest,
            onOpenThemeStudio = onOpenThemeStudio,
            onOpenStylishText = onOpenStylishText,
            onOpenSettingsSection = onOpenSettingsSection,
            onOpenPrivacy = onOpenPrivacy,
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
            onOpenStylishText = onOpenStylishText,
            modifier = modifier,
          )
        AppTab.SETTINGS ->
          SettingsScreen(
            settings = state.settings,
            activeTheme = state.themePrefs.activeTheme,
            globalReducedEffects = state.themePrefs.globalReducedEffects,
            focusSection = state.settingsFocusSection,
            onFocusConsumed = onConsumeSettingsFocus,
            actions = settingsActions,
            modifier = modifier,
          )
      }
  }
}
