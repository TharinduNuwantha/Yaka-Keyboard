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
import com.example.ui.theme.AkuraAmber
import com.example.ui.theme.AkuraAmberMuted
import com.example.ui.theme.AkuraObsidian
import com.example.ui.theme.AkuraOutlineSubtle
import com.example.ui.theme.AkuraSurface
import com.example.ui.theme.AkuraSurfaceElevated
import com.example.ui.theme.AkuraTextPrimary
import com.example.ui.theme.AkuraTextSecondary
import com.example.ui.theme.SinhalaSafeFamily

@Composable
fun SettingsScreen(
  settings: KeyboardSettings,
  onSelectDefaultLanguage: (KeyboardLanguage) -> Unit,
  onToggleVibration: (Boolean) -> Unit,
  onOpenPrivacy: () -> Unit,
  modifier: Modifier = Modifier,
) {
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
        color = AkuraTextPrimary,
      )

      // Default Language Card
      Card(
        colors = CardDefaults.cardColors(containerColor = AkuraSurface),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth().border(1.dp, AkuraOutlineSubtle, RoundedCornerShape(20.dp)),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(40.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(AkuraAmberMuted),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Language,
                contentDescription = null,
                tint = AkuraAmber,
                modifier = Modifier.size(21.dp),
              )
            }
            Column {
              Text(
                text = stringResource(R.string.settings_default_lang),
                style = MaterialTheme.typography.titleMedium,
                color = AkuraTextPrimary,
              )
              Text(
                text = stringResource(R.string.settings_default_lang_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = AkuraTextSecondary,
              )
            }
          }

          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(AkuraSurfaceElevated)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            LanguageOptionButton(
              label = stringResource(R.string.settings_lang_sinhala),
              selected = settings.defaultLanguage == KeyboardLanguage.SINHALA,
              testTag = "setting_lang_sinhala",
              onClick = { onSelectDefaultLanguage(KeyboardLanguage.SINHALA) },
              modifier = Modifier.weight(1f),
            )
            LanguageOptionButton(
              label = stringResource(R.string.settings_lang_english),
              selected = settings.defaultLanguage == KeyboardLanguage.ENGLISH,
              testTag = "setting_lang_english",
              onClick = { onSelectDefaultLanguage(KeyboardLanguage.ENGLISH) },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Keypress Vibration Card
      Card(
        colors = CardDefaults.cardColors(containerColor = AkuraSurface),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth().border(1.dp, AkuraOutlineSubtle, RoundedCornerShape(20.dp)),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier.size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AkuraAmberMuted),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Vibration,
              contentDescription = null,
              tint = AkuraAmber,
              modifier = Modifier.size(21.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.settings_vibration),
              style = MaterialTheme.typography.titleMedium,
              color = AkuraTextPrimary,
            )
            Text(
              text = stringResource(R.string.settings_vibration_desc),
              style = MaterialTheme.typography.bodyMedium,
              color = AkuraTextSecondary,
            )
          }
          Switch(
            checked = settings.hapticFeedbackEnabled,
            onCheckedChange = onToggleVibration,
            colors =
              SwitchDefaults.colors(
                checkedThumbColor = AkuraObsidian,
                checkedTrackColor = AkuraAmber,
                uncheckedTrackColor = AkuraSurfaceElevated,
              ),
            modifier = Modifier.testTag("setting_vibration_switch"),
          )
        }
      }

      // Privacy Information Card
      Card(
        colors = CardDefaults.cardColors(containerColor = AkuraSurface),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.dp, AkuraOutlineSubtle, RoundedCornerShape(20.dp))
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
              Modifier.size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AkuraAmberMuted),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Shield,
              contentDescription = null,
              tint = AkuraAmber,
              modifier = Modifier.size(21.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.settings_privacy_row),
              style = MaterialTheme.typography.titleMedium,
              color = AkuraTextPrimary,
            )
            Text(
              text = stringResource(R.string.settings_privacy_row_desc),
              style = MaterialTheme.typography.bodyMedium,
              color = AkuraTextSecondary,
            )
          }
          Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = AkuraTextSecondary,
          )
        }
      }

      // Version Card
      Card(
        colors = CardDefaults.cardColors(containerColor = AkuraSurface),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth().border(1.dp, AkuraOutlineSubtle, RoundedCornerShape(20.dp)),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier.size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AkuraSurfaceElevated),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Info,
              contentDescription = null,
              tint = AkuraTextSecondary,
              modifier = Modifier.size(21.dp),
            )
          }
          Column {
            Text(
              text = stringResource(R.string.settings_about),
              style = MaterialTheme.typography.titleMedium,
              color = AkuraTextPrimary,
              fontFamily = SinhalaSafeFamily,
            )
            Text(
              text = stringResource(R.string.settings_about_desc),
              style = MaterialTheme.typography.bodyMedium,
              color = AkuraTextSecondary,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun LanguageOptionButton(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .height(48.dp)
        .clip(RoundedCornerShape(11.dp))
        .background(if (selected) AkuraAmber else Color.Transparent)
        .testTag(testTag)
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      color = if (selected) AkuraObsidian else AkuraTextSecondary,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.SemiBold,
      fontFamily = SinhalaSafeFamily,
    )
  }
}
