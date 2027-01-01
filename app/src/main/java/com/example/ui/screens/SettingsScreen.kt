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
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.settings.KeyboardLanguage
import com.example.settings.KeyboardSettings
import com.example.settings.ThemeMode
import com.example.ui.theme.SinhalaSafeFamily
import com.example.ui.theme.YakaThemeTokens

@Composable
fun SettingsScreen(
  settings: KeyboardSettings,
  onSelectDefaultLanguage: (KeyboardLanguage) -> Unit,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onToggleVibration: (Boolean) -> Unit,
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
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text(
        text = stringResource(R.string.settings_title),
        style = MaterialTheme.typography.headlineMedium,
        color = palette.textPrimary,
      )

      // Default Language
      Card(
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth().border(1.dp, palette.outlineSubtle, RoundedCornerShape(20.dp)),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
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
                imageVector = Icons.Rounded.Language,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(21.dp),
              )
            }
            Column {
              Text(
                text = stringResource(R.string.settings_default_lang),
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
              )
              Text(
                text = stringResource(R.string.settings_default_lang_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
              )
            }
          }

          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.surfaceElevated)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            SegmentedOptionButton(
              label = stringResource(R.string.settings_lang_sinhala),
              selected = settings.defaultLanguage == KeyboardLanguage.SINHALA,
              testTag = "setting_lang_sinhala",
              onClick = { onSelectDefaultLanguage(KeyboardLanguage.SINHALA) },
              modifier = Modifier.weight(1f),
            )
            SegmentedOptionButton(
              label = stringResource(R.string.settings_lang_english),
              selected = settings.defaultLanguage == KeyboardLanguage.ENGLISH,
              testTag = "setting_lang_english",
              onClick = { onSelectDefaultLanguage(KeyboardLanguage.ENGLISH) },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Appearance (System / Light / Dark)
      Card(
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth().border(1.dp, palette.outlineSubtle, RoundedCornerShape(20.dp)),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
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
                imageVector = Icons.Rounded.Contrast,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(21.dp),
              )
            }
            Column {
              Text(
                text = stringResource(R.string.settings_theme),
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
              )
              Text(
                text = stringResource(R.string.settings_theme_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
              )
            }
          }

          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.surfaceElevated)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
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
      }

      // Keypress Vibration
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
              Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(palette.accentContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Vibration,
              contentDescription = null,
              tint = palette.accent,
              modifier = Modifier.size(21.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.settings_vibration),
              style = MaterialTheme.typography.titleMedium,
              color = palette.textPrimary,
            )
            Text(
              text = stringResource(R.string.settings_vibration_desc),
              style = MaterialTheme.typography.bodyMedium,
              color = palette.textSecondary,
            )
          }
          Switch(
            checked = settings.hapticFeedbackEnabled,
            onCheckedChange = onToggleVibration,
            colors =
              SwitchDefaults.colors(
                checkedThumbColor = palette.onAccent,
                checkedTrackColor = palette.accent,
                uncheckedTrackColor = palette.surfaceElevated,
              ),
            modifier = Modifier.testTag("setting_vibration_switch"),
          )
        }
      }

      // Privacy Information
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
