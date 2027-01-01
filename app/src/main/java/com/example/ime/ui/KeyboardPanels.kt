package com.example.ime.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.annotation.DrawableRes
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ime.KeyboardPanel
import com.example.ime.KeyboardUiState
import com.example.settings.KeyboardInputMode
import com.example.tools.ClipboardItem
import com.example.tools.StylishTextEngine
import com.example.tools.TextShortcut
import com.example.tools.VoiceStatus
import com.example.ui.theme.SinhalaSafeFamily
import com.example.ui.theme.YakaThemeTokens

@Composable
fun ToolsDrawerPanel(
  state: KeyboardUiState,
  onSelectInputMode: (KeyboardInputMode) -> Unit,
  onOpenPanel: (KeyboardPanel) -> Unit,
  onOpenEmoji: () -> Unit,
  onOpenSettings: () -> Unit,
  onClose: () -> Unit,
) {
  val palette = YakaThemeTokens.palette

  Column(
    modifier = Modifier.fillMaxWidth().height(252.dp).padding(horizontal = 8.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    PanelHeader(title = "Yaka Tools & Layouts", onClose = onClose)

    // 3-mode instant selector row
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      KeyboardInputMode.entries.forEach { mode ->
        val selected = state.inputMode == mode
        Box(
          modifier =
            Modifier.weight(1f)
              .height(40.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(if (selected) palette.accent else palette.keyCapNormal)
              .border(
                width = 0.75.dp,
                color = if (selected) palette.accent else palette.keyCapBorder,
                shape = RoundedCornerShape(10.dp),
              )
              .clickable(enabled = !state.isSecureField && !state.isNumericPad) {
                onSelectInputMode(mode)
              },
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text =
              when (mode) {
                KeyboardInputMode.SINHALA_PHONETIC -> "Phonetic"
                KeyboardInputMode.SINHALA_WIJESEKARA -> "විජේසේකර"
                KeyboardInputMode.ENGLISH -> "English"
              },
            color = if (selected) palette.onAccent else palette.textPrimary,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = SinhalaSafeFamily,
            maxLines = 1,
          )
        }
      }
    }

    // Tool grid (all 7 real working utilities including Keyboard Settings)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      ToolGridDrawableTile(
        drawableRes = R.drawable.ic_yaka_voice,
        label = "Voice",
        enabled = !state.isSecureField && state.showVoiceShortcut,
        onClick = { onOpenPanel(KeyboardPanel.VOICE) },
        modifier = Modifier.weight(1f),
        testTag = "tool_voice",
      )
      ToolGridDrawableTile(
        drawableRes = R.drawable.ic_yaka_emoji,
        label = "Emoji",
        enabled = true,
        onClick = onOpenEmoji,
        modifier = Modifier.weight(1f),
        testTag = "tool_emoji",
      )
      ToolGridDrawableTile(
        drawableRes = R.drawable.ic_yaka_calculator,
        label = "Calculator",
        enabled = state.showCalculatorShortcut,
        onClick = { onOpenPanel(KeyboardPanel.CALCULATOR) },
        modifier = Modifier.weight(1f),
        testTag = "tool_calculator",
      )
      ToolGridDrawableTile(
        drawableRes = R.drawable.ic_yaka_settings,
        label = "Settings",
        enabled = true,
        onClick = onOpenSettings,
        modifier = Modifier.weight(1f),
        testTag = "tool_settings",
      )
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      ToolGridDrawableTile(
        drawableRes = R.drawable.ic_yaka_quick_text,
        label = "Quick Text",
        enabled = !state.isSecureField,
        onClick = { onOpenPanel(KeyboardPanel.QUICK_TEXT) },
        modifier = Modifier.weight(1f),
        testTag = "tool_quick_text",
      )
      ToolGridDrawableTile(
        drawableRes = R.drawable.ic_yaka_clipboard,
        label = "Clipboard",
        enabled = !state.isSecureField,
        onClick = { onOpenPanel(KeyboardPanel.CLIPBOARD) },
        modifier = Modifier.weight(1f),
        testTag = "tool_clipboard",
      )
      ToolGridDrawableTile(
        drawableRes = R.drawable.ic_yaka_stylish,
        label = "Stylish Text",
        enabled = !state.isSecureField,
        onClick = { onOpenPanel(KeyboardPanel.STYLISH_TEXT) },
        modifier = Modifier.weight(1f),
        testTag = "tool_stylish_text",
      )
      ToolGridTile(
        icon = Icons.Rounded.Apps,
        label = "Apps",
        enabled = true,
        onClick = { onOpenPanel(KeyboardPanel.APP_SEARCH) },
        modifier = Modifier.weight(1f),
        testTag = "tool_apps",
      )
    }
  }
}

@Composable
private fun ToolGridDrawableTile(
  @DrawableRes drawableRes: Int,
  label: String,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String,
) {
  val palette = YakaThemeTokens.palette
  Column(
    modifier =
      modifier
        .height(68.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(if (enabled) palette.keyCapNormal else palette.keyCapFunction.copy(alpha = 0.5f))
        .border(0.75.dp, palette.keyCapBorder, RoundedCornerShape(14.dp))
        .testTag(testTag)
        .clickable(enabled = enabled, onClick = onClick),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Icon(
      painter = painterResource(id = drawableRes),
      contentDescription = label,
      tint = if (enabled) palette.accent else palette.textTertiary,
      modifier = Modifier.size(22.dp),
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = label,
      color = if (enabled) palette.textPrimary else palette.textTertiary,
      fontSize = 11.sp,
      fontWeight = FontWeight.Medium,
      maxLines = 1,
    )
  }
}

@Composable
private fun ToolGridTile(
  icon: ImageVector,
  label: String,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String,
) {
  val palette = YakaThemeTokens.palette
  Column(
    modifier =
      modifier
        .height(68.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(if (enabled) palette.keyCapNormal else palette.keyCapFunction.copy(alpha = 0.5f))
        .border(0.75.dp, palette.keyCapBorder, RoundedCornerShape(14.dp))
        .testTag(testTag)
        .clickable(enabled = enabled, onClick = onClick),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = if (enabled) palette.accent else palette.textTertiary,
      modifier = Modifier.size(22.dp),
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = label,
      color = if (enabled) palette.textPrimary else palette.textTertiary,
      fontSize = 11.sp,
      fontWeight = FontWeight.Medium,
      maxLines = 1,
    )
  }
}

@Composable
fun CalculatorPanel(
  state: KeyboardUiState,
  onKey: (String) -> Unit,
  onInsertResult: () -> Unit,
  onClose: () -> Unit,
) {
  val palette = YakaThemeTokens.palette

  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    // Display bar + Insert result button
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .height(48.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(palette.keyCapNormal)
          .border(0.75.dp, palette.keyCapBorder, RoundedCornerShape(12.dp))
          .padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = state.calculatorExpression.ifEmpty { "0" },
          color = palette.textPrimary,
          fontSize = 15.sp,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.StartEllipsis,
        )
        val subText = state.calculatorError ?: state.calculatorPreview?.let { "= $it" }
        if (subText != null) {
          Text(
            text = subText,
            color = if (state.calculatorError != null) palette.accentSecondary else palette.accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
          )
        }
      }
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .height(34.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(palette.accent)
            .testTag("calc_insert_button")
            .clickable(onClick = onInsertResult)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "Insert",
          color = palette.onAccent,
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
        )
      }
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .size(34.dp)
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = "Close calculator",
          tint = palette.textSecondary,
          modifier = Modifier.size(18.dp),
        )
      }
    }

    val rows =
      listOf(
        listOf("7", "8", "9", "÷", "C"),
        listOf("4", "5", "6", "×", "("),
        listOf("1", "2", "3", "-", ")"),
        listOf("0", ".", "=", "+", "DEL"),
      )
    rows.forEach { row ->
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        row.forEach { token ->
          val isOp = token in listOf("÷", "×", "-", "+", "C", "(", ")")
          val isEq = token == "="
          if (token == "DEL") {
            RepeatableIconKeyCap(
              icon = Icons.AutoMirrored.Rounded.Backspace,
              contentDescription = "Delete",
              onTrigger = { onKey("DEL") },
              height = 44.dp,
              animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
              modifier = Modifier.weight(1f),
            )
          } else {
            KeyCap(
              label = token,
              onClick = { onKey(token) },
              modifier = Modifier.weight(1f),
              height = 44.dp,
              fontSize = if (token == "C") 14.sp else 18.sp,
              backgroundColor =
                when {
                  isEq -> palette.accent
                  isOp -> palette.keyCapFunction
                  else -> palette.keyCapNormal
                },
              lipColor =
                when {
                  isEq -> palette.keyCapLipAccent
                  isOp -> palette.keyCapLipFunction
                  else -> palette.keyCapLip
                },
              textColor =
                when {
                  isEq -> palette.onAccent
                  isOp -> palette.onAccentContainer
                  else -> palette.textPrimary
                },
              animateEffects = state.keypressEffectsEnabled && !state.simplifiedAppearance,
              testTag = "calc_key_$token",
            )
          }
        }
      }
    }
  }
}

@Composable
fun QuickTextPanel(
  shortcuts: List<TextShortcut>,
  onExpand: (TextShortcut) -> Unit,
  onClose: () -> Unit,
) {
  val palette = YakaThemeTokens.palette

  Column(
    modifier = Modifier.fillMaxWidth().height(242.dp).padding(horizontal = 8.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    PanelHeader(title = "Quick Text Shortcuts", onClose = onClose)

    if (shortcuts.isEmpty()) {
      Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
        Text(
          text = "No shortcuts yet. Add them in the Yaka Keyboard app → Tools.",
          color = palette.textSecondary,
          fontSize = 13.sp,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 16.dp),
        )
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxWidth().weight(1f),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        items(shortcuts, key = { it.id }) { shortcut ->
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.keyCapNormal)
                .border(0.75.dp, palette.keyCapBorder, RoundedCornerShape(12.dp))
                .clickable { onExpand(shortcut) }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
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
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }
}

@Composable
fun ClipboardPanel(
  items: List<ClipboardItem>,
  searchQuery: String,
  statusMessage: String?,
  onSearchChange: (String) -> Unit,
  onSaveCurrent: () -> Unit,
  onPaste: (ClipboardItem) -> Unit,
  onCopy: (ClipboardItem) -> Unit,
  onTogglePin: (ClipboardItem) -> Unit,
  onDelete: (ClipboardItem) -> Unit,
  onClearAll: () -> Unit,
  onClose: () -> Unit,
) {
  val palette = YakaThemeTokens.palette
  var confirmClear by remember { mutableStateOf(false) }
  val filtered =
    if (searchQuery.isBlank()) items
    else items.filter { it.text.lowercase().contains(searchQuery.trim().lowercase()) }

  Column(
    modifier = Modifier.fillMaxWidth().height(250.dp).padding(horizontal = 8.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = "Smart Clipboard",
        color = palette.textPrimary,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.weight(1f),
      )
      if (items.isNotEmpty()) {
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .height(32.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(if (confirmClear) palette.accentSecondary else palette.keyCapFunction)
              .testTag("clipboard_clear_all_button")
              .clickable {
                if (confirmClear) {
                  onClearAll()
                  confirmClear = false
                } else {
                  confirmClear = true
                }
              }
              .padding(horizontal = 9.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (confirmClear) "Tap to clear" else "Clear all",
            color = if (confirmClear) palette.onAccent else palette.textSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
          )
        }
      }
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .height(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(palette.accent)
            .testTag("clipboard_save_button")
            .clickable {
              confirmClear = false
              onSaveCurrent()
            }
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "Save copied",
          color = palette.onAccent,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
        )
      }
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = "Close clipboard",
          tint = palette.textSecondary,
          modifier = Modifier.size(18.dp),
        )
      }
    }

    if (statusMessage != null) {
      Text(
        text = statusMessage,
        color = palette.accent,
        fontSize = 11.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    // Filter chips (All / Pinned) — avoids nested IME input conflicts
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      listOf("" to "All (${items.size})", "__PINNED__" to "Pinned (${items.count { it.isPinned }})").forEach { (key, label) ->
        val selected = searchQuery == key
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(8.dp))
              .background(if (selected) palette.accentContainer else palette.keyCapFunction)
              .clickable { onSearchChange(key) }
              .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
          Text(
            text = label,
            color = if (selected) palette.onAccentContainer else palette.textSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
          )
        }
      }
    }

    val displayed =
      if (searchQuery == "__PINNED__") items.filter { it.isPinned } else filtered

    if (displayed.isEmpty()) {
      Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
        Text(
          text =
            if (searchQuery == "__PINNED__") {
              "No pinned clips yet. Tap the pin icon on any saved item."
            } else {
              "Tap \"Save copied\" to save non-sensitive text locally. Never stores passwords or monitors in background."
            },
          color = palette.textSecondary,
          fontSize = 12.sp,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 14.dp),
        )
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxWidth().weight(1f),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        items(displayed, key = { it.id }) { item ->
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(11.dp))
                .background(palette.keyCapNormal)
                .border(
                  0.75.dp,
                  if (item.isPinned) palette.accent.copy(alpha = 0.6f) else palette.keyCapBorder,
                  RoundedCornerShape(11.dp),
                )
                .clickable { onPaste(item) }
                .padding(start = 11.dp, end = 2.dp, top = 5.dp, bottom = 5.dp),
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
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(32.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { onCopy(item) },
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = "Copy clip again",
                tint = palette.textSecondary,
                modifier = Modifier.size(15.dp),
              )
            }
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(32.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { onTogglePin(item) },
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.PushPin,
                contentDescription = if (item.isPinned) "Unpin" else "Pin",
                tint = if (item.isPinned) palette.accent else palette.textTertiary,
                modifier = Modifier.size(15.dp),
              )
            }
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(32.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { onDelete(item) },
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Delete clip",
                tint = palette.textTertiary,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun AppSearchPanel(
  state: KeyboardUiState,
  onQueryChange: (String) -> Unit,
  onLaunchApp: (String) -> Unit,
  onClose: () -> Unit,
) {
  val palette = YakaThemeTokens.palette
  val apps =
    if (state.appSearchQuery.isBlank()) state.launchableApps
    else state.launchableApps.filter { it.label.startsWith(state.appSearchQuery, ignoreCase = true) }

  Column(
    modifier = Modifier.fillMaxWidth().height(246.dp).padding(horizontal = 8.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    PanelHeader(title = "Quick App Launcher", onClose = onClose)

    // Alphabet quick-filter pills (works smoothly inside IME without spawning a second keyboard)
    val letters =
      listOf("") + state.launchableApps.mapNotNull { it.label.firstOrNull()?.uppercase() }.distinct().sorted()
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      letters.forEach { ch ->
        val selected = state.appSearchQuery == ch
        Box(
          modifier =
            Modifier.clip(RoundedCornerShape(8.dp))
              .background(if (selected) palette.accent else palette.keyCapFunction)
              .clickable { onQueryChange(ch) }
              .padding(horizontal = 9.dp, vertical = 5.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (ch.isEmpty()) "All" else ch,
            color = if (selected) palette.onAccent else palette.textSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }

    if (apps.isEmpty()) {
      Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
        Text(
          text = if (state.launchableApps.isEmpty()) "Loading launchable apps…" else "No matching apps",
          color = palette.textSecondary,
          fontSize = 13.sp,
        )
      }
    } else {
      LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier.fillMaxWidth().weight(1f),
        contentPadding = PaddingValues(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        items(apps, key = { it.packageName }) { app ->
          Column(
            modifier =
              Modifier.clip(RoundedCornerShape(11.dp))
                .background(palette.keyCapNormal)
                .clickable { onLaunchApp(app.packageName) }
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            if (app.icon != null) {
              Image(
                bitmap = app.icon.asImageBitmap(),
                contentDescription = app.label,
                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)),
              )
            } else {
              Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = app.label,
                tint = palette.accent,
                modifier = Modifier.size(28.dp),
              )
            }
            Text(
              text = app.label,
              color = palette.textPrimary,
              fontSize = 10.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }
  }
}

@Composable
fun VoiceTypingPanel(
  state: KeyboardUiState,
  onStart: (String) -> Unit,
  onStop: () -> Unit,
  onCancel: () -> Unit,
  onSetLocale: (String) -> Unit,
  onInsert: (String) -> Unit,
  onClose: () -> Unit,
) {
  val palette = YakaThemeTokens.palette
  val voice = state.voiceState
  val isListening = voice.status == VoiceStatus.LISTENING

  Column(
    modifier = Modifier.fillMaxWidth().height(236.dp).padding(horizontal = 12.dp, vertical = 10.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("si-LK" to "සිංහල", "en-US" to "English").forEach { (locale, label) ->
          val selected = voice.localeTag == locale
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(10.dp))
                .background(if (selected) palette.accent else palette.keyCapFunction)
                .clickable { onSetLocale(locale) }
                .padding(horizontal = 10.dp, vertical = 5.dp)
          ) {
            Text(
              text = label,
              color = if (selected) palette.onAccent else palette.textSecondary,
              fontSize = 12.sp,
              lineHeight = 17.sp,
              fontWeight = FontWeight.SemiBold,
              fontFamily = SinhalaSafeFamily,
            )
          }
        }
      }

      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .size(34.dp)
            .clip(RoundedCornerShape(9.dp))
            .clickable {
              onCancel()
              onClose()
            },
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = "Close voice typing",
          tint = palette.textSecondary,
          modifier = Modifier.size(18.dp),
        )
      }
    }

    // Center mic trigger & live recognized text
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Box(
        modifier =
          Modifier.size(62.dp)
            .clip(CircleShape)
            .background(if (isListening) palette.accentSecondary else palette.accent)
            .testTag("voice_mic_button")
            .clickable {
              if (isListening) onStop() else onStart(voice.localeTag)
            },
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
          contentDescription = if (isListening) "Stop listening" else "Start voice typing",
          tint = palette.onAccent,
          modifier = Modifier.size(28.dp),
        )
      }

      val statusText =
        when {
          voice.recognizedText.isNotEmpty() -> voice.recognizedText
          voice.partialText.isNotEmpty() -> voice.partialText
          voice.errorMessage != null -> voice.errorMessage
          isListening -> "Listening (${voice.localeTag})… Tap to stop"
          else -> "Uses device speech service (may require internet). No audio stored."
        }
      Text(
        text = statusText,
        color =
          when {
            voice.recognizedText.isNotEmpty() -> palette.textPrimary
            voice.errorMessage != null -> palette.accentSecondary
            else -> palette.textSecondary
          },
        fontSize = 13.sp,
        lineHeight = 20.sp,
        fontFamily = SinhalaSafeFamily,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(horizontal = 12.dp),
      )
    }

    // Bottom action row
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.weight(1f)
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(palette.keyCapFunction)
            .clickable {
              onCancel()
              onClose()
            },
        contentAlignment = Alignment.Center,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Keyboard,
            contentDescription = null,
            tint = palette.textPrimary,
            modifier = Modifier.size(16.dp),
          )
          Text(text = "Keyboard", color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
      }

      if (voice.recognizedText.isNotEmpty()) {
        Box(
          modifier =
            Modifier.weight(1f)
              .height(38.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(palette.accent)
              .testTag("voice_insert_button")
              .clickable { onInsert(voice.recognizedText) },
          contentAlignment = Alignment.Center,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
              contentDescription = null,
              tint = palette.onAccent,
              modifier = Modifier.size(16.dp),
            )
            Text(text = "Insert", color = palette.onAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
private fun PanelHeader(title: String, onClose: () -> Unit) {
  val palette = YakaThemeTokens.palette
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = title,
      color = palette.textPrimary,
      fontSize = 13.sp,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(start = 4.dp),
    )
    Box(
      modifier =
        Modifier.minimumInteractiveComponentSize()
          .size(32.dp)
          .clip(RoundedCornerShape(8.dp))
          .clickable(onClick = onClose),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Close,
        contentDescription = "Close panel",
        tint = palette.textSecondary,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
fun StylishTextPanel(
  sourceWord: String,
  onInsertStyled: (String) -> Unit,
  onClose: () -> Unit,
) {
  val palette = YakaThemeTokens.palette
  val previewInput = sourceWord.ifBlank { "Yaka" }
  val hasSinhala = remember(previewInput) { StylishTextEngine.containsSinhala(previewInput) }
  val items = remember(previewInput) { StylishTextEngine.generateAll(previewInput) }

  Column(
    modifier = Modifier.fillMaxWidth().height(252.dp).padding(horizontal = 8.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    PanelHeader(title = "Stylish Text (Unicode) • \"$previewInput\"", onClose = onClose)
    if (hasSinhala) {
      Text(
        text = "Sinhala characters stay unchanged; decorative Unicode styles apply to English letters only.",
        color = palette.textTertiary,
        fontSize = 10.sp,
        lineHeight = 14.sp,
      )
    }
    LazyColumn(
      modifier = Modifier.fillMaxWidth().weight(1f),
      verticalArrangement = Arrangement.spacedBy(5.dp),
      contentPadding = PaddingValues(vertical = 2.dp),
    ) {
      items(items) { preview ->
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(palette.keyCapNormal)
              .border(0.75.dp, palette.keyCapBorder, RoundedCornerShape(10.dp))
              .clickable { onInsertStyled(preview.text) }
              .padding(horizontal = 12.dp, vertical = 9.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = preview.text,
              color = palette.textPrimary,
              fontSize = 15.sp,
              lineHeight = 20.sp,
              fontFamily = SinhalaSafeFamily,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = preview.style.displayName,
              color = palette.textTertiary,
              fontSize = 10.sp,
            )
          }
          Text(
            text = "Insert",
            color = palette.accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}
