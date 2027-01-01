package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.settings.KeyboardHeightPreset
import com.example.settings.KeyboardInputMode
import com.example.settings.KeyboardSettings
import com.example.settings.ThemeMode
import com.example.ui.theme.SinhalaSafeFamily
import com.example.ui.theme.YakaThemeTokens

@Composable
fun SettingsScreen(
  settings: KeyboardSettings,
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
  onOpenTools: () -> Unit,
  onClearClipboard: () -> Unit,
  onClearShortcuts: () -> Unit,
  onOpenPrivacy: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = YakaThemeTokens.palette

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 600.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = stringResource(R.string.settings_title),
        style = MaterialTheme.typography.headlineMedium,
        color = palette.textPrimary,
      )

      // Language & Default Layout (Phonetic / Wijesekara / English)
      SettingsSectionCard(
        icon = Icons.Rounded.Language,
        title = stringResource(R.string.settings_default_lang),
        description = "Starting layout when opening a text field",
      ) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(palette.surfaceElevated)
              .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          SegmentedOptionButton(
            label = "Phonetic",
            selected = settings.defaultInputMode == KeyboardInputMode.SINHALA_PHONETIC,
            testTag = "setting_lang_sinhala",
            onClick = { onSelectDefaultInputMode(KeyboardInputMode.SINHALA_PHONETIC) },
            modifier = Modifier.weight(1f),
          )
          SegmentedOptionButton(
            label = "විජේ",
            selected = settings.defaultInputMode == KeyboardInputMode.SINHALA_WIJESEKARA,
            testTag = "setting_lang_wijesekara",
            onClick = { onSelectDefaultInputMode(KeyboardInputMode.SINHALA_WIJESEKARA) },
            modifier = Modifier.weight(1f),
          )
          SegmentedOptionButton(
            label = "English",
            selected = settings.defaultInputMode == KeyboardInputMode.ENGLISH,
            testTag = "setting_lang_english",
            onClick = { onSelectDefaultInputMode(KeyboardInputMode.ENGLISH) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Appearance (Theme Mode)
      SettingsSectionCard(
        icon = Icons.Rounded.Contrast,
        title = stringResource(R.string.settings_theme),
        description = stringResource(R.string.settings_theme_desc),
      ) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(palette.surfaceElevated)
              .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          SegmentedOptionButton(
            label = stringResource(R.string.settings_theme_system),
            selected = settings.themeMode == ThemeMode.SYSTEM,
            testTag = "setting_theme_system",
            onClick = { onSelectThemeMode(ThemeMode.SYSTEM) },
            modifier = Modifier.weight(1f),
          )
          SegmentedOptionButton(
            label = stringResource(R.string.settings_theme_light),
            selected = settings.themeMode == ThemeMode.LIGHT,
            testTag = "setting_theme_light",
            onClick = { onSelectThemeMode(ThemeMode.LIGHT) },
            modifier = Modifier.weight(1f),
          )
          SegmentedOptionButton(
            label = stringResource(R.string.settings_theme_dark),
            selected = settings.themeMode == ThemeMode.DARK,
            testTag = "setting_theme_dark",
            onClick = { onSelectThemeMode(ThemeMode.DARK) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Keyboard Height
      SettingsSectionCard(
        icon = Icons.Rounded.Height,
        title = "Keyboard height",
        description = "Adjust key row height for one-handed or spacious typing",
      ) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(palette.surfaceElevated)
              .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          KeyboardHeightPreset.entries.forEach { preset ->
            SegmentedOptionButton(
              label = preset.label,
              selected = settings.heightPreset == preset,
              testTag = "setting_height_${preset.storageKey}",
              onClick = { onSelectHeightPreset(preset) },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Keyboard Behavior
      SettingsSectionCard(
        icon = Icons.Rounded.Tune,
        title = "Typing behavior",
        description = "Customize haptics, effects, suggestions, and timing",
      ) {
        SettingToggleRow(
          title = stringResource(R.string.settings_vibration),
          subtitle = stringResource(R.string.settings_vibration_desc),
          checked = settings.hapticFeedbackEnabled,
          testTag = "setting_vibration_switch",
          onCheckedChange = onToggleVibration,
        )
        SettingToggleRow(
          title = "Keypress animation",
          subtitle = "Subtle key press depression effect",
          checked = settings.keypressEffectsEnabled,
          testTag = "setting_effects_switch",
          onCheckedChange = onToggleKeypressEffects,
        )
        SettingToggleRow(
          title = "Show suggestion bar",
          subtitle = "Display live Singlish & shortcut chips while typing",
          checked = settings.showSuggestionBar,
          testTag = "setting_suggestions_switch",
          onCheckedChange = onToggleSuggestionBar,
        )
        SettingToggleRow(
          title = "Double-space period",
          subtitle = "Tap space twice quickly to insert a period",
          checked = settings.doubleSpacePeriodEnabled,
          testTag = "setting_double_space_switch",
          onCheckedChange = onToggleDoubleSpacePeriod,
        )
        SettingToggleRow(
          title = "Auto-capitalization (English)",
          subtitle = "Capitalize first letter after sentence endings",
          checked = settings.autoCapitalizationEnabled,
          testTag = "setting_autocap_switch",
          onCheckedChange = onToggleAutoCap,
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Long-press repeat delay",
            color = palette.textPrimary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
          )
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.surfaceElevated)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            listOf(260 to "Fast", 380 to "Normal", 550 to "Slow").forEach { (ms, label) ->
              SegmentedOptionButton(
                label = label,
                selected = settings.longPressDurationMs == ms,
                testTag = "setting_longpress_$ms",
                onClick = { onSelectLongPressMs(ms) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // Toolbar & Shortcuts
      SettingsSectionCard(
        icon = Icons.Rounded.ViewCarousel,
        title = "Toolbar & shortcuts",
        description = "Control which quick tools appear above the keyboard",
      ) {
        SettingToggleRow(
          title = "Show keyboard toolbar",
          subtitle = "Display quick-access icons when not typing a word",
          checked = settings.showToolbar,
          testTag = "setting_toolbar_switch",
          onCheckedChange = onToggleToolbar,
        )
        SettingToggleRow(
          title = "Voice typing shortcut",
          subtitle = "Show microphone shortcut in toolbar and tools drawer",
          checked = settings.showVoiceShortcut,
          testTag = "setting_voice_shortcut_switch",
          onCheckedChange = onToggleVoiceShortcut,
        )
        SettingToggleRow(
          title = "Emoji shortcut",
          subtitle = "Show emoji key in toolbar and bottom keyboard row",
          checked = settings.showEmojiShortcut,
          testTag = "setting_emoji_shortcut_switch",
          onCheckedChange = onToggleEmojiShortcut,
        )
        SettingToggleRow(
          title = "Calculator shortcut",
          subtitle = "Show built-in calculator in toolbar and tools drawer",
          checked = settings.showCalculatorShortcut,
          testTag = "setting_calc_shortcut_switch",
          onCheckedChange = onToggleCalculatorShortcut,
        )
      }

      // Privacy & Data Retention Controls
      SettingsSectionCard(
        icon = Icons.Rounded.DeleteSweep,
        title = "Clipboard & local data",
        description = "Maximum unpinned clipboard items kept locally",
      ) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(palette.surfaceElevated)
              .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          listOf(10, 25, 50).forEach { limit ->
            SegmentedOptionButton(
              label = "$limit items",
              selected = settings.clipboardRetentionLimit == limit,
              testTag = "setting_retention_$limit",
              onClick = { onSelectClipboardRetention(limit) },
              modifier = Modifier.weight(1f),
            )
          }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = onClearClipboard,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f),
          ) {
            Text("Clear Clipboard", color = palette.textPrimary, fontSize = 12.sp)
          }
          OutlinedButton(
            onClick = onClearShortcuts,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f),
          ) {
            Text("Clear Shortcuts", color = palette.textPrimary, fontSize = 12.sp)
          }
        }
        OutlinedButton(
          onClick = onOpenTools,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("settings_manage_tools_button"),
        ) {
          Text("Manage Clipboard & Quick Text in Tools", color = palette.accent, fontSize = 12.sp)
        }
      }

      // Privacy Information link
      Card(
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.dp, palette.outlineSubtle, RoundedCornerShape(20.dp))
            .testTag("settings_privacy_card")
            .clickable(onClick = onOpenPrivacy),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(palette.accentContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Shield,
              contentDescription = null,
              tint = palette.accent,
              modifier = Modifier.size(21.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.settings_privacy_row),
              style = MaterialTheme.typography.titleMedium,
              color = palette.textPrimary,
            )
            Text(
              text = stringResource(R.string.settings_privacy_row_desc),
              style = MaterialTheme.typography.bodyMedium,
              color = palette.textSecondary,
            )
          }
          Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = palette.textSecondary,
          )
        }
      }

      // About Yaka Keyboard
      Card(
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth().border(1.dp, palette.outlineSubtle, RoundedCornerShape(20.dp)),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(palette.surfaceElevated),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Info,
              contentDescription = null,
              tint = palette.textSecondary,
              modifier = Modifier.size(21.dp),
            )
          }
          Column {
            Text(
              text = stringResource(R.string.settings_about),
              style = MaterialTheme.typography.titleMedium,
              color = palette.textPrimary,
              fontFamily = SinhalaSafeFamily,
            )
            Text(
              text = stringResource(R.string.settings_about_desc),
              style = MaterialTheme.typography.bodyMedium,
              color = palette.textSecondary,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun SettingsSectionCard(
  icon: ImageVector,
  title: String,
  description: String,
  content: @Composable () -> Unit,
) {
  val palette = YakaThemeTokens.palette
  Card(
    colors = CardDefaults.cardColors(containerColor = palette.surface),
    shape = RoundedCornerShape(20.dp),
    modifier =
      Modifier.fillMaxWidth().border(1.dp, palette.outlineSubtle, RoundedCornerShape(20.dp)),
  ) {
    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(palette.accentContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(21.dp),
          )
        }
        Column {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary,
          )
          Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
          )
        }
      }
      content()
    }
  }
}

@Composable
private fun SettingToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  testTag: String,
  onCheckedChange: (Boolean) -> Unit,
) {
  val palette = YakaThemeTokens.palette
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium,
        color = palette.textPrimary,
        fontWeight = FontWeight.Medium,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = palette.textSecondary,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = palette.onAccent,
          checkedTrackColor = palette.accent,
          uncheckedTrackColor = palette.surfaceElevated,
        ),
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
private fun SegmentedOptionButton(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = YakaThemeTokens.palette
  Box(
    modifier =
      modifier
        .height(48.dp)
        .clip(RoundedCornerShape(11.dp))
        .background(if (selected) palette.accent else Color.Transparent)
        .testTag(testTag)
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      color = if (selected) palette.onAccent else palette.textSecondary,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.SemiBold,
      fontFamily = SinhalaSafeFamily,
      maxLines = 1,
    )
  }
}
