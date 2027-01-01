package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NoAccounts
import androidx.compose.material.icons.rounded.PhonelinkLock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.YakaThemeTokens

@Composable
fun PrivacyScreen(
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)
  val palette = YakaThemeTokens.palette

  val commitments =
    listOf(
      Triple(
        Icons.Rounded.WifiOff,
        "No Internet Permission",
        "Yaka Keyboard itself does not request the INTERNET permission. All typing, Phonetic & Wijesekara engines, calculator, emoji search, and shortcuts stay completely offline.",
      ),
      Triple(
        Icons.Rounded.Mic,
        "Optional Voice Typing",
        "Microphone access (RECORD_AUDIO) is requested only when you tap Voice Typing. Yaka delegates speech recognition to your device's system speech service (which may use a network depending on that provider), never listens in the background, and stores zero audio files.",
      ),
      Triple(
        Icons.Rounded.ContentPaste,
        "User-Controlled Smart Clipboard",
        "Yaka does not run a background clipboard listener. Items are saved locally only when you explicitly tap Save copied, items flagged sensitive (Android 13+) are skipped, and retention is strictly capped on-device.",
      ),
      Triple(
        Icons.Rounded.Apps,
        "Minimal App Launcher Queries",
        "App Search queries only launchable home-screen apps via Android package visibility (<queries>) — never broad QUERY_ALL_PACKAGES access — and never uploads your app list.",
      ),
      Triple(
        Icons.Rounded.CloudOff,
        "No Accounts or Cloud Backup",
        "Settings, shortcuts, clipboard saves, and emoji history live strictly in local Android DataStore with automatic cloud backup disabled (allowBackup=false) and zero remote analytics.",
      ),
      Triple(
        Icons.Rounded.PhonelinkLock,
        "Zero Keystroke Logging",
        "Your typed text goes straight to the focused app via Android's InputConnection and is never recorded or stored.",
      ),
      Triple(
        Icons.Rounded.Lock,
        "Password & PIN Protection",
        "Transliteration, composing buffers, suggestions, Smart Clipboard, and Voice Typing turn off automatically in password and PIN fields.",
      ),
      Triple(
        Icons.Rounded.NoAccounts,
        "No Sign-In Required",
        "Start typing immediately without creating an account or sharing personal details.",
      ),
      Triple(
        Icons.Rounded.Shield,
        "Offline Sinhala Engines",
        "Both the Singlish phonetic engine and the SLS 1134 Sinhala Wijesekara layout run locally on your device.",
      ),
    )

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 600.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("privacy_back_button")) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.cd_back),
            tint = palette.textPrimary,
          )
        }
        Text(
          text = stringResource(R.string.privacy_title),
          style = MaterialTheme.typography.titleLarge,
          color = palette.textPrimary,
        )
      }

      Card(
        colors = CardDefaults.cardColors(containerColor = palette.successContainer),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.dp, palette.success.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = stringResource(R.string.privacy_headline),
            style = MaterialTheme.typography.titleMedium,
            color = palette.success,
          )
          Text(
            text = stringResource(R.string.privacy_body),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textPrimary,
          )
        }
      }

      commitments.forEach { (icon, title, detail) ->
        PrivacyPointCard(icon = icon, title = title, detail = detail)
      }

      Text(
        text =
          "Note: This release is designed around offline, local processing and has not undergone independent third-party security certification.",
        style = MaterialTheme.typography.bodySmall,
        color = palette.textTertiary,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
      )

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun PrivacyPointCard(icon: ImageVector, title: String, detail: String) {
  val palette = YakaThemeTokens.palette
  Card(
    colors = CardDefaults.cardColors(containerColor = palette.surface),
    shape = RoundedCornerShape(18.dp),
    modifier =
      Modifier.fillMaxWidth().border(1.dp, palette.outlineSubtle, RoundedCornerShape(18.dp)),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(palette.accentContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = palette.accent,
          modifier = Modifier.size(20.dp),
        )
      }
      Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
        Text(text = detail, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
      }
    }
  }
}
