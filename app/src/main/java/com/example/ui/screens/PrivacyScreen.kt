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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NoAccounts
import androidx.compose.material.icons.rounded.PhonelinkLock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.YakaOrnamentalDivider
import com.example.ui.theme.FrauncesDisplayFamily
import com.example.ui.theme.YakaThemeTokens

private enum class PrivacyClearTarget(val title: String, val message: String, val button: String) {
  CLIPBOARD("Clear saved clipboard?", "Removes all saved clipboard items (including pinned items) from this device.", "Clear Clipboard"),
  SHORTCUTS("Clear Quick Text shortcuts?", "Removes all personal triggers and expanded phrases saved locally.", "Clear Shortcuts"),
  EMOJI("Clear emoji history?", "Removes recent, frequent, and favorite emojis stored on this device.", "Clear Emoji History"),
}

@Composable
fun PrivacyScreen(
  hasMicPermission: Boolean = false,
  clipboardRetentionLimit: Int = 25,
  onClearClipboard: () -> Unit = {},
  onClearShortcuts: () -> Unit = {},
  onClearEmojiHistory: () -> Unit = {},
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)
  val palette = YakaThemeTokens.palette
  var pendingClear by remember { mutableStateOf<PrivacyClearTarget?>(null) }
  var feedback by rememberSaveable { mutableStateOf<String?>(null) }

  pendingClear?.let { target ->
    AlertDialog(
      onDismissRequest = { pendingClear = null },
      containerColor = palette.surface,
      title = { Text(target.title, color = palette.textPrimary) },
      text = { Text(target.message, color = palette.textSecondary, lineHeight = 20.sp) },
      confirmButton = {
        TextButton(
          onClick = {
            when (target) {
              PrivacyClearTarget.CLIPBOARD -> {
                onClearClipboard()
                feedback = "Saved clipboard history cleared."
              }
              PrivacyClearTarget.SHORTCUTS -> {
                onClearShortcuts()
                feedback = "Personal Quick Text shortcuts cleared."
              }
              PrivacyClearTarget.EMOJI -> {
                onClearEmojiHistory()
                feedback = "Local emoji history cleared."
              }
            }
            pendingClear = null
          },
          modifier = Modifier.testTag("privacy_confirm_clear_button"),
        ) {
          Text(target.button, color = palette.accent, fontWeight = FontWeight.SemiBold)
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingClear = null }) {
          Text("Cancel", color = palette.textSecondary)
        }
      },
    )
  }

  val commitments =
    listOf(
      Triple(
        Icons.Rounded.WifiOff,
        "100% Offline Core Typing & Tools",
        "Yaka Keyboard does not request the INTERNET permission. Sinhala Phonetic, Sinhala Wijesekara, English QWERTY, Theme Studio, Stylish Text, Calculator, Emoji Search, and Quick Text all run locally on your device.",
      ),
      Triple(
        Icons.Rounded.Mic,
        "Voice Typing (System Speech Service)",
        "Microphone access (RECORD_AUDIO) is requested only when you tap Voice Typing. Speech recognition is delegated to your device's installed speech service (which may use a network depending on your provider). Yaka never listens in the background and saves zero audio files.",
      ),
      Triple(
        Icons.Rounded.Info,
        "GIF Search & Sticker Store",
        "Online GIF search and a Sticker store are NOT implemented in this build. Yaka Keyboard makes zero network calls to third-party media services.",
      ),
      Triple(
        Icons.Rounded.ContentPaste,
        "User-Controlled Smart Clipboard",
        "Yaka never monitors the clipboard in the background. Text is saved locally only when you tap Save copied, items marked sensitive (Android 13+) are skipped, and unpinned history is capped at $clipboardRetentionLimit items.",
      ),
      Triple(
        Icons.Rounded.Apps,
        "Minimal App Launcher Queries",
        "App Search queries only launchable home-screen apps via Android package visibility (<queries>) — never broad QUERY_ALL_PACKAGES access — and never uploads your app list.",
      ),
      Triple(
        Icons.Rounded.CloudOff,
        "No Accounts or Cloud Backup",
        "Settings, themes, shortcuts, clipboard saves, and emoji history live strictly in local Android DataStore / app-private storage with automatic cloud backup disabled (allowBackup=false) and zero analytics.",
      ),
      Triple(
        Icons.Rounded.PhonelinkLock,
        "Zero Keystroke Logging",
        "Your typed text goes straight to the focused app via Android's InputConnection and is never recorded or stored.",
      ),
      Triple(
        Icons.Rounded.Lock,
        "Password & PIN Protection",
        "Transliteration, composing buffers, suggestions, Smart Clipboard, Stylish Text, and Voice Typing turn off automatically in password and PIN fields.",
      ),
      Triple(
        Icons.Rounded.NoAccounts,
        "No Sign-In Required",
        "Start typing immediately without creating an account or sharing personal details.",
      ),
      Triple(
        Icons.Rounded.Shield,
        "Offline Sinhala Engines",
        "Both the Singlish phonetic engine and the SLS 1134 Sinhala Wijesekara layout run locally using Android's built-in HarfBuzz Sinhala shaping.",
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
          fontFamily = FrauncesDisplayFamily,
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
        Row(
          modifier = Modifier.padding(18.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Box(
            modifier =
              Modifier.size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.success.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              painter = painterResource(id = R.drawable.ic_yaka_privacy),
              contentDescription = null,
              tint = palette.success,
              modifier = Modifier.size(21.dp),
            )
          }
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
      }

      YakaOrnamentalDivider()

      // Live Permissions Overview
      Card(
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(18.dp),
        modifier =
          Modifier.fillMaxWidth().border(1.dp, palette.outlineSubtle, RoundedCornerShape(18.dp)),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Permissions overview",
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary,
          )
          PermissionStatusRow(
            icon = Icons.Rounded.Mic,
            name = "RECORD_AUDIO (Optional)",
            status = if (hasMicPermission) "Granted" else "Not granted",
            detail = "Used only while actively voice typing",
            isGranted = hasMicPermission,
          )
          PermissionStatusRow(
            icon = Icons.Rounded.Vibration,
            name = "VIBRATE (Install-time)",
            status = "Active",
            detail = "Provides keypress haptic feedback when enabled",
            isGranted = true,
          )
          PermissionStatusRow(
            icon = Icons.Rounded.WifiOff,
            name = "INTERNET / Storage / Broad App List",
            status = "Not requested",
            detail = "Zero internet, media storage, or QUERY_ALL_PACKAGES permissions",
            isGranted = false,
          )
        }
      }

      // Local Data Controls
      Card(
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(18.dp),
        modifier =
          Modifier.fillMaxWidth().border(1.dp, palette.outlineSubtle, RoundedCornerShape(18.dp)),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = null,
              tint = palette.accent,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = "Manage local data",
              style = MaterialTheme.typography.titleMedium,
              color = palette.textPrimary,
            )
          }
          Text(
            text = "Clipboard retention limit: $clipboardRetentionLimit unpinned items. Clearing items below does not affect your themes.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
          )
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = { pendingClear = PrivacyClearTarget.CLIPBOARD },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).testTag("privacy_clear_clipboard_button"),
            ) {
              Text("Clear Clipboard", color = palette.textPrimary, fontSize = 12.sp)
            }
            OutlinedButton(
              onClick = { pendingClear = PrivacyClearTarget.SHORTCUTS },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).testTag("privacy_clear_shortcuts_button"),
            ) {
              Text("Clear Shortcuts", color = palette.textPrimary, fontSize = 12.sp)
            }
          }
          OutlinedButton(
            onClick = { pendingClear = PrivacyClearTarget.EMOJI },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("privacy_clear_emoji_button"),
          ) {
            Text("Clear Emoji History", color = palette.textPrimary, fontSize = 12.sp)
          }
          if (feedback != null) {
            Text(
              text = feedback ?: "",
              color = palette.accent,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Medium,
            )
          }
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
private fun PermissionStatusRow(
  icon: ImageVector,
  name: String,
  status: String,
  detail: String,
  isGranted: Boolean,
) {
  val palette = YakaThemeTokens.palette
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(palette.surfaceElevated)
        .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Icon(imageVector = icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(19.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(text = name, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary, fontWeight = FontWeight.Medium)
      Text(text = detail, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
    }
    Box(
      modifier =
        Modifier.clip(RoundedCornerShape(8.dp))
          .background(if (isGranted) palette.successContainer else palette.surface)
          .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
      Text(
        text = status,
        color = if (isGranted) palette.success else palette.textSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
      )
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
