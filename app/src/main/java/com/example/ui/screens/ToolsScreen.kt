package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.tools.CalculatorEngine
import com.example.tools.ClipboardItem
import com.example.tools.TextShortcut
import com.example.ui.components.YakaOrnamentalDivider
import com.example.ui.theme.FrauncesDisplayFamily
import com.example.ui.theme.SinhalaSafeFamily
import com.example.ui.theme.YakaThemeTokens

@Composable
fun ToolsScreen(
  shortcuts: List<TextShortcut>,
  clipboardItems: List<ClipboardItem>,
  clipboardFeedback: String?,
  hasMicPermission: Boolean,
  hasSpeechService: Boolean,
  onSaveShortcut: (trigger: String, expansion: String, existingId: String?) -> Unit,
  onDeleteShortcut: (id: String) -> Unit,
  onSaveCurrentClipboard: () -> Unit,
  onCopyClip: (String) -> Unit,
  onTogglePinClip: (String) -> Unit,
  onDeleteClip: (String) -> Unit,
  onClearClipboard: () -> Unit,
  onVoicePermissionResult: () -> Unit,
  onOpenStylishText: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val palette = YakaThemeTokens.palette
  var triggerInput by rememberSaveable { mutableStateOf("") }
  var expansionInput by rememberSaveable { mutableStateOf("") }
  var editingShortcutId by rememberSaveable { mutableStateOf<String?>(null) }
  var shortcutSearch by rememberSaveable { mutableStateOf("") }
  var clipSearch by rememberSaveable { mutableStateOf("") }
  var calcExpr by rememberSaveable { mutableStateOf("100+50") }

  val micPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
      onVoicePermissionResult()
    }

  val fieldColors =
    OutlinedTextFieldDefaults.colors(
      focusedBorderColor = palette.accent,
      unfocusedBorderColor = palette.outline,
      focusedContainerColor = palette.surfaceLow,
      unfocusedContainerColor = palette.surfaceLow,
      cursorColor = palette.accent,
      focusedTextColor = palette.textPrimary,
      unfocusedTextColor = palette.textPrimary,
    )

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 600.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier.size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(palette.vermilionContainer)
                .border(1.dp, palette.vermilion.copy(alpha = 0.45f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              painter = painterResource(id = R.drawable.ic_yaka_tools),
              contentDescription = null,
              tint = palette.accent,
              modifier = Modifier.size(20.dp),
            )
          }
          Text(
            text = "Keyboard Tools",
            style = MaterialTheme.typography.headlineMedium,
            fontFamily = FrauncesDisplayFamily,
            color = palette.textPrimary,
          )
        }
        Text(
          text = "Manage local shortcuts, stylish text, smart clipboard, calculator, and voice typing permissions.",
          style = MaterialTheme.typography.bodyMedium,
          color = palette.textSecondary,
        )
      }

      YakaOrnamentalDivider()

      // 0. Stylish Text Studio shortcut card
      Card(
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.dp, palette.outlineSubtle, RoundedCornerShape(20.dp))
            .testTag("tools_open_stylish_text_card")
            .clickable(onClick = onOpenStylishText),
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
              painter = painterResource(id = R.drawable.ic_yaka_stylish),
              contentDescription = null,
              tint = palette.accent,
              modifier = Modifier.size(21.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Stylish Text Studio",
              style = MaterialTheme.typography.titleMedium,
              color = palette.textPrimary,
            )
            Text(
              text = "16 offline Unicode styles for English text • Sinhala stays untouched",
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
            )
          }
        }
      }

      // 1. Voice Typing Setup & Honest Disclosure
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
                painter = painterResource(id = R.drawable.ic_yaka_voice),
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(21.dp),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Voice Typing (si-LK / en-US)",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
              )
              Text(
                text =
                  when {
                    !hasSpeechService -> "No system speech service detected on this device."
                    hasMicPermission -> "Microphone permission granted. Tap Mic in the keyboard toolbar."
                    else -> "Optional — grant Microphone permission only if you want voice typing."
                  },
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )
            }
          }

          Text(
            text =
              "Voice typing only runs when you tap the mic button and never saves audio. It uses your device's installed speech recognition service, which may require internet access depending on your installed language packs.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textTertiary,
            lineHeight = 18.sp,
          )

          if (!hasMicPermission) {
            Button(
              onClick = { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = palette.accent,
                  contentColor = palette.onAccent,
                ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth().testTag("tools_grant_mic_button"),
            ) {
              Icon(imageVector = Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.size(8.dp))
              Text("Allow Microphone for Voice Typing")
            }
          }
        }
      }

      // 2. Quick Text Shortcuts Manager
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
                painter = painterResource(id = R.drawable.ic_yaka_quick_text),
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(21.dp),
              )
            }
            Column {
              Text(
                text = "Quick Text Shortcuts",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
              )
              Text(
                text = "Type a short trigger (e.g. mk) to expand Sinhala or English phrases.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = triggerInput,
              onValueChange = { triggerInput = it.take(16) },
              label = { Text("Trigger") },
              placeholder = { Text("mk") },
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              colors = fieldColors,
              modifier = Modifier.weight(0.35f).testTag("shortcut_trigger_input"),
            )
            OutlinedTextField(
              value = expansionInput,
              onValueChange = { expansionInput = it.take(240) },
              label = { Text("Expanded text") },
              placeholder = { Text("මොකද කරන්නේ?") },
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              colors = fieldColors,
              modifier = Modifier.weight(0.65f).testTag("shortcut_expansion_input"),
            )
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (editingShortcutId != null) {
              OutlinedButton(
                onClick = {
                  editingShortcutId = null
                  triggerInput = ""
                  expansionInput = ""
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(0.4f),
              ) {
                Text("Cancel", color = palette.textPrimary)
              }
            }
            Button(
              onClick = {
                if (triggerInput.isNotBlank() && expansionInput.isNotBlank()) {
                  onSaveShortcut(triggerInput, expansionInput, editingShortcutId)
                  editingShortcutId = null
                  triggerInput = ""
                  expansionInput = ""
                }
              },
              enabled = triggerInput.isNotBlank() && expansionInput.isNotBlank(),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = palette.accent,
                  contentColor = palette.onAccent,
                ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).testTag("shortcut_add_button"),
            ) {
              Icon(
                imageVector = if (editingShortcutId != null) Icons.Rounded.Edit else Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(if (editingShortcutId != null) "Update Shortcut" else "Save Shortcut")
            }
          }

          if (shortcuts.isNotEmpty()) {
            OutlinedTextField(
              value = shortcutSearch,
              onValueChange = { shortcutSearch = it },
              label = { Text("Search shortcuts") },
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              colors = fieldColors,
              modifier = Modifier.fillMaxWidth().testTag("shortcut_search_input"),
            )
          }

          val filteredShortcuts =
            if (shortcutSearch.isBlank()) shortcuts
            else {
              val q = shortcutSearch.trim().lowercase()
              shortcuts.filter {
                it.trigger.lowercase().contains(q) || it.expansion.lowercase().contains(q)
              }
            }

          filteredShortcuts.forEach { shortcut ->
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(palette.surfaceElevated)
                  .border(
                    0.75.dp,
                    if (editingShortcutId == shortcut.id) palette.accent else palette.outlineSubtle,
                    RoundedCornerShape(12.dp),
                  )
                  .padding(start = 12.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier =
                  Modifier.clip(RoundedCornerShape(7.dp))
                    .background(palette.accentContainer)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
              ) {
                Text(
                  text = shortcut.trigger,
                  color = palette.onAccentContainer,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                )
              }
              Text(
                text = shortcut.expansion,
                color = palette.textPrimary,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                fontFamily = SinhalaSafeFamily,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              IconButton(
                onClick = {
                  editingShortcutId = shortcut.id
                  triggerInput = shortcut.trigger
                  expansionInput = shortcut.expansion
                }
              ) {
                Icon(
                  imageVector = Icons.Rounded.Edit,
                  contentDescription = "Edit shortcut ${shortcut.trigger}",
                  tint = palette.textSecondary,
                  modifier = Modifier.size(18.dp),
                )
              }
              IconButton(
                onClick = {
                  if (editingShortcutId == shortcut.id) {
                    editingShortcutId = null
                    triggerInput = ""
                    expansionInput = ""
                  }
                  onDeleteShortcut(shortcut.id)
                }
              ) {
                Icon(
                  imageVector = Icons.Rounded.DeleteOutline,
                  contentDescription = "Delete shortcut ${shortcut.trigger}",
                  tint = palette.textSecondary,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }

      // 3. Smart Clipboard Manager
      Card(
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth().border(1.dp, palette.outlineSubtle, RoundedCornerShape(20.dp)),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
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
                  painter = painterResource(id = R.drawable.ic_yaka_clipboard),
                  contentDescription = null,
                  tint = palette.accent,
                  modifier = Modifier.size(21.dp),
                )
              }
              Column {
                Text(
                  text = "Smart Clipboard",
                  style = MaterialTheme.typography.titleMedium,
                  color = palette.textPrimary,
                )
                Text(
                  text = "User-controlled • No background monitoring",
                  style = MaterialTheme.typography.bodySmall,
                  color = palette.textSecondary,
                )
              }
            }
            if (clipboardItems.isNotEmpty()) {
              TextButton(onClick = onClearClipboard) {
                Text("Clear", color = palette.accentSecondary)
              }
            }
          }

          OutlinedButton(
            onClick = onSaveCurrentClipboard,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("tools_save_clipboard_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentPaste,
              contentDescription = null,
              tint = palette.accent,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text("Save Current Clipboard Text", color = palette.textPrimary)
          }

          if (clipboardFeedback != null) {
            Text(text = clipboardFeedback, color = palette.accent, style = MaterialTheme.typography.bodySmall)
          }

          if (clipboardItems.isNotEmpty()) {
            OutlinedTextField(
              value = clipSearch,
              onValueChange = { clipSearch = it },
              label = { Text("Search saved clips") },
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              colors = fieldColors,
              modifier = Modifier.fillMaxWidth(),
            )
          }

          val filteredClips =
            if (clipSearch.isBlank()) clipboardItems
            else clipboardItems.filter { it.text.lowercase().contains(clipSearch.trim().lowercase()) }

          filteredClips.forEach { item ->
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(palette.surfaceElevated)
                  .border(
                    0.75.dp,
                    if (item.isPinned) palette.accent.copy(alpha = 0.55f) else palette.outlineSubtle,
                    RoundedCornerShape(12.dp),
                  )
                  .clickable { onCopyClip(item.text) }
                  .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = item.text,
                color = palette.textPrimary,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                fontFamily = SinhalaSafeFamily,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              IconButton(onClick = { onCopyClip(item.text) }) {
                Icon(
                  imageVector = Icons.Rounded.ContentCopy,
                  contentDescription = "Copy clip",
                  tint = palette.textSecondary,
                  modifier = Modifier.size(18.dp),
                )
              }
              IconButton(onClick = { onTogglePinClip(item.id) }) {
                Icon(
                  imageVector = Icons.Rounded.PushPin,
                  contentDescription = if (item.isPinned) "Unpin clip" else "Pin clip",
                  tint = if (item.isPinned) palette.accent else palette.textTertiary,
                  modifier = Modifier.size(18.dp),
                )
              }
              IconButton(onClick = { onDeleteClip(item.id) }) {
                Icon(
                  imageVector = Icons.Rounded.DeleteOutline,
                  contentDescription = "Delete clip",
                  tint = palette.textTertiary,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }

      // 4. Calculator Preview Tester
      Card(
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth().border(1.dp, palette.outlineSubtle, RoundedCornerShape(20.dp)),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                painter = painterResource(id = R.drawable.ic_yaka_calculator),
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(21.dp),
              )
            }
            Column {
              Text(
                text = "Built-in Calculator",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
              )
              Text(
                text = "Safe arithmetic parser • Also inside the keyboard toolbar",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )
            }
          }
          OutlinedTextField(
            value = calcExpr,
            onValueChange = { calcExpr = it },
            label = { Text("Expression (e.g. 500*2)") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth(),
          )
          val calcResult = CalculatorEngine.evaluate(calcExpr)
          Text(
            text =
              when (calcResult) {
                is CalculatorEngine.EvalResult.Success -> "Result: ${calcResult.formatted}"
                is CalculatorEngine.EvalResult.Error -> calcResult.message
              },
            color =
              if (calcResult is CalculatorEngine.EvalResult.Success) palette.accent
              else palette.accentSecondary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}
