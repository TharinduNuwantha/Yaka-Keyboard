package com.example.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.YakaBrandEmblem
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

private data class YakaNavDestination(
  val tab: AppTab,
  val labelRes: Int,
  @DrawableRes val iconRes: Int,
)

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
      YakaNavDestination(AppTab.SETUP, R.string.nav_setup, R.drawable.ic_yaka_privacy),
      YakaNavDestination(AppTab.THEMES, R.string.nav_themes, R.drawable.ic_yaka_themes),
      YakaNavDestination(AppTab.TEST, R.string.nav_test, R.drawable.ic_yaka_keyboard),
      YakaNavDestination(AppTab.TOOLS, R.string.nav_tools, R.drawable.ic_yaka_tools),
      YakaNavDestination(AppTab.SETTINGS, R.string.nav_settings, R.drawable.ic_yaka_settings),
    )

  BoxWithConstraints(modifier = Modifier.fillMaxSize().background(palette.background)) {
    val useRail = maxWidth >= 600.dp

    if (useRail) {
      Scaffold(containerColor = palette.background) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          if (!hideChrome) {
            Row {
              NavigationRail(
                containerColor = palette.surfaceLow,
                header = {
                  YakaBrandEmblem(
                    size = 34.dp,
                    modifier = Modifier.padding(top = 8.dp, bottom = 6.dp),
                  )
                },
              ) {
                navItems.forEach { dest ->
                  val selected = state.selectedTab == dest.tab
                  NavigationRailItem(
                    selected = selected,
                    onClick = { onSelectTab(dest.tab) },
                    icon = {
                      Icon(
                        painter = painterResource(dest.iconRes),
                        contentDescription = stringResource(dest.labelRes),
                        modifier = Modifier.size(22.dp),
                      )
                    },
                    label = {
                      Text(
                        text = stringResource(dest.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                      )
                    },
                    colors =
                      NavigationRailItemDefaults.colors(
                        selectedIconColor = palette.accent,
                        selectedTextColor = palette.accent,
                        indicatorColor = palette.accentContainer,
                        unselectedIconColor = palette.textSecondary,
                        unselectedTextColor = palette.textSecondary,
                      ),
                    modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}"),
                  )
                }
              }
              Box(modifier = Modifier.width(1.dp).fillMaxSize().background(palette.outlineSubtle))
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
            Column(modifier = Modifier.fillMaxWidth()) {
              Box(
                modifier =
                  Modifier.fillMaxWidth()
                    .height(1.dp)
                    .background(palette.outlineSubtle)
              )
              NavigationBar(
                containerColor = palette.surfaceLow,
                tonalElevation = 0.dp,
              ) {
                navItems.forEach { dest ->
                  val selected = state.selectedTab == dest.tab
                  NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(dest.tab) },
                    icon = {
                      Icon(
                        painter = painterResource(dest.iconRes),
                        contentDescription = stringResource(dest.labelRes),
                        modifier = Modifier.size(22.dp),
                      )
                    },
                    label = {
                      Text(
                        text = stringResource(dest.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                      )
                    },
                    colors =
                      NavigationBarItemDefaults.colors(
                        selectedIconColor = palette.accent,
                        selectedTextColor = palette.accent,
                        indicatorColor = palette.accentContainer,
                        unselectedIconColor = palette.textSecondary,
                        unselectedTextColor = palette.textSecondary,
                      ),
                    modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}"),
                  )
                }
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
