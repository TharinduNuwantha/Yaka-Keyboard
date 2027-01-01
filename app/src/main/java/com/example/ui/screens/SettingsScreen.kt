package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.settings.KeyboardHeightPreset
import com.example.settings.KeyboardInputMode
import com.example.settings.KeyboardSettings
import com.example.settings.ThemeMode
import com.example.settings.VibrationIntensity
import com.example.themes.KeyboardThemeConfig
import com.example.themes.LiveBackgroundMode
import com.example.themes.RgbEffectMode
import com.example.themes.ui.KeyboardLivePreview
import com.example.themes.ui.PreviewLayoutMode
import com.example.ui.components.YakaBrandEmblem
import com.example.ui.theme.FrauncesDisplayFamily
import com.example.ui.theme.SinhalaSafeFamily
import com.example.ui.theme.YakaThemeTokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class PendingResetAction(
  val title: String,
  val message: String,
  val confirmLabel: String,
) {
  TYPING(
    title = "Reset typing preferences?",
    message = "Restores vibration, sound, height, number row, secondary labels, timing, and toolbar shortcuts to defaults. Your themes and saved shortcuts stay untouched.",
    confirmLabel = "Reset Typing",
  ),
  LANGUAGE(
    title = "Reset language preferences?",
    message = "Restores default layout to Sinhala Phonetic and turns Remember Last Layout back on.",
    confirmLabel = "Reset Language",
  ),
  ACCESSIBILITY(
    title = "Reset accessibility settings?",
    message = "Turns off Large Key Labels, High Contrast Mode, Simplified Appearance, and global Reduced Animation Effects.",
    confirmLabel = "Reset Accessibility",
  ),
  THEME(
    title = "Reset active theme to default?",
    message = "Switches Yaka Keyboard back to Yaka Obsidian. Your custom saved themes and imported photos will NOT be deleted.",
    confirmLabel = "Reset Theme",
  ),
  ALL_SETTINGS(
    title = "Restore all keyboard settings?",
    message = "Resets typing, language, accessibility, app theme mode, and clipboard retention limit to defaults. Custom themes, Quick Text shortcuts, and saved clipboard items stay safe.",
    confirmLabel = "Restore All",
  ),
  CLEAR_SHORTCUTS(
    title = "Clear all Quick Text shortcuts?",
    message = "Deletes all saved personal Quick Text triggers and expansions stored on this device.",
    confirmLabel = "Clear Shortcuts",
  ),
  CLEAR_CLIPBOARD(
    title = "Clear saved clipboard history?",
    message = "Deletes all saved clipboard items (including pinned items) from Yaka Keyboard.",
    confirmLabel = "Clear Clipboard",
  ),
  CLEAR_EMOJI(
    title = "Clear emoji history?",
    message = "Clears recent, frequent, and favorite emojis stored locally on this device.",
    confirmLabel = "Clear Emoji History",
  ),
}

@Composable
fun SettingsScreen(
  settings: KeyboardSettings,
  activeTheme: KeyboardThemeConfig,
  globalReducedEffects: Boolean,
  focusSection: SettingsSection?,
  onFocusConsumed: () -> Unit,
  actions: SettingsActions,
  modifier: Modifier = Modifier,
) {
  val palette = YakaThemeTokens.palette
  val scope = rememberCoroutineScope()
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var highlightedSection by remember { mutableStateOf<SettingsSection?>(null) }
  var pendingReset by remember { mutableStateOf<PendingResetAction?>(null) }
  var resetFeedback by rememberSaveable { mutableStateOf<String?>(null) }

  val requesters = remember {
    SettingsSection.entries.associateWith { BringIntoViewRequester() }
  }

  val scrollToSection: (SettingsSection) -> Unit = { section ->
    scope.launch {
      highlightedSection = section
      delay(80)
      requesters[section]?.bringIntoView()
      delay(1800)
      if (highlightedSection == section) highlightedSection = null
    }
  }

  LaunchedEffect(focusSection) {
    if (focusSection != null) {
      delay(120)
      highlightedSection = focusSection
      requesters[focusSection]?.bringIntoView()
      onFocusConsumed()
      delay(1800)
      if (highlightedSection == focusSection) highlightedSection = null
    }
  }

  val previewTheme =
    remember(activeTheme, settings.highContrastMode, settings.simplifiedAppearance, settings.heightPreset, settings.customHeightOffsetDp) {
      var t =
        activeTheme.copy(
          keyHeightOffsetDp = (settings.heightPreset.heightOffsetDp + settings.customHeightOffsetDp).coerceIn(-8, 14),
        )
      if (settings.simplifiedAppearance) {
        t = t.copy(
          keyShadowIntensity = 0f,
          keyOpacity = 1f,
          reducedEffects = true,
          rgbMode = RgbEffectMode.NONE,
          liveMode = LiveBackgroundMode.NONE,
          backgroundGradientEnd = null,
        )
      }
      if (settings.highContrastMode) {
        t =
          if (t.isDark) {
            t.copy(
              backgroundColor = 0xFF000000L,
              backgroundGradientEnd = null,
              keyBackgroundColor = 0xFF0B0B0DL,
              keyTextColor = 0xFFFFFFFFL,
              specialKeyColor = 0xFF141418L,
              specialKeyTextColor = 0xFFFFFFFFL,
              spacebarColor = 0xFF0B0B0DL,
              accentColor = 0xFFFACC15L,
              onAccentColor = 0xFF000000L,
              keyBorderColor = 0xFFFFFFFFL,
              keyBorderWidthDp = maxOf(t.keyBorderWidthDp, 1.4f),
              keyOpacity = 1f,
            )
          } else {
            t.copy(
              backgroundColor = 0xFFFFFFFFL,
              backgroundGradientEnd = null,
              keyBackgroundColor = 0xFFFFFFFFL,
              keyTextColor = 0xFF000000L,
              specialKeyColor = 0xFFE4E4E7L,
              specialKeyTextColor = 0xFF000000L,
              spacebarColor = 0xFFFFFFFFL,
              accentColor = 0xFF000000L,
              onAccentColor = 0xFFFFFFFFL,
              keyBorderColor = 0xFF000000L,
              keyBorderWidthDp = maxOf(t.keyBorderWidthDp, 1.4f),
              keyOpacity = 1f,
            )
          }
      }
      t
    }

  val previewLayoutMode =
    when (settings.effectiveStartupInputMode) {
      KeyboardInputMode.SINHALA_PHONETIC -> PreviewLayoutMode.PHONETIC
      KeyboardInputMode.SINHALA_WIJESEKARA -> PreviewLayoutMode.WIJESEKARA
      KeyboardInputMode.ENGLISH -> PreviewLayoutMode.ENGLISH
    }

  val searchMatches = remember(searchQuery) { SettingsSearchIndex.filter(searchQuery) }

  pendingReset?.let { action ->
    AlertDialog(
      onDismissRequest = { pendingReset = null },
      containerColor = palette.surface,
      title = { Text(action.title, color = palette.textPrimary) },
      text = { Text(action.message, color = palette.textSecondary, lineHeight = 20.sp) },
      confirmButton = {
        TextButton(
          onClick = {
            when (action) {
              PendingResetAction.TYPING -> {
                actions.onResetTypingPreferences()
                resetFeedback = "Typing preferences reset to defaults."
              }
              PendingResetAction.LANGUAGE -> {
                actions.onResetLanguagePreferences()
                resetFeedback = "Language preferences reset to defaults."
              }
              PendingResetAction.ACCESSIBILITY -> {
                actions.onResetAccessibilityPreferences()
                actions.onToggleGlobalReducedEffects(false)
                resetFeedback = "Accessibility settings reset to defaults."
              }
              PendingResetAction.THEME -> {
                actions.onResetThemeToDefault()
                resetFeedback = "Active theme reset to Yaka Obsidian (custom themes kept)."
              }
              PendingResetAction.ALL_SETTINGS -> {
                actions.onResetAllSettings()
                resetFeedback = "All keyboard settings restored to defaults."
              }
              PendingResetAction.CLEAR_SHORTCUTS -> {
                actions.onClearShortcuts()
                resetFeedback = "Cleared personal Quick Text shortcuts."
              }
              PendingResetAction.CLEAR_CLIPBOARD -> {
                actions.onClearClipboard()
                resetFeedback = "Cleared saved clipboard history."
              }
              PendingResetAction.CLEAR_EMOJI -> {
                actions.onClearEmojiHistory()
                resetFeedback = "Cleared emoji history."
              }
            }
            pendingReset = null
          },
          modifier = Modifier.testTag("settings_confirm_reset_button"),
        ) {
          Text(action.confirmLabel, color = palette.accent, fontWeight = FontWeight.SemiBold)
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingReset = null }) {
          Text("Cancel", color = palette.textSecondary)
        }
      },
    )
  }

  val fieldColors =
    OutlinedTextFieldDefaults.colors(
      focusedBorderColor = palette.accent,
      unfocusedBorderColor = palette.outline,
      focusedContainerColor = palette.surface,
      unfocusedContainerColor = palette.surface,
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
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
              painter = painterResource(id = R.drawable.ic_yaka_settings),
              contentDescription = null,
              tint = palette.accent,
              modifier = Modifier.size(20.dp),
            )
          }
          Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
            fontFamily = FrauncesDisplayFamily,
            color = palette.textPrimary,
          )
        }
        Text(
          text = "Offline personalization — every setting takes effect right away.",
          style = MaterialTheme.typography.bodySmall,
          color = palette.textSecondary,
        )
      }

      // Live Settings Search
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = "Search settings",
            tint = palette.textSecondary,
          )
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(
                imageVector = Icons.Rounded.Clear,
                contentDescription = "Clear search",
                tint = palette.textSecondary,
              )
            }
          }
        },
        placeholder = { Text("Search settings (e.g. vibration, wijesekara, contrast)") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth().testTag("settings_search_input"),
      )

      if (searchQuery.isNotBlank()) {
        Card(
          colors = CardDefaults.cardColors(containerColor = palette.surface),
          shape = RoundedCornerShape(18.dp),
          modifier =
            Modifier.fillMaxWidth().border(1.dp, palette.outlineSubtle, RoundedCornerShape(18.dp)),
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (searchMatches.isEmpty()) {
              Text(
                text = "No matching implemented settings found for \"$searchQuery\".",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                modifier = Modifier.padding(6.dp),
              )
            } else {
              searchMatches.forEach { hit ->
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(12.dp))
                      .background(palette.surfaceElevated)
                      .clickable {
                        searchQuery = ""
                        scrollToSection(hit.section)
                      }
                      .padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = hit.title,
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = FontWeight.SemiBold,
                      color = palette.textPrimary,
                    )
                    Text(
                      text = "${hit.section.label} • ${hit.subtitle}",
                      style = MaterialTheme.typography.bodySmall,
                      color = palette.textSecondary,
                    )
                  }
                  Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = palette.accent,
                  )
                }
              }
            }
          }
        }
      }

      if (resetFeedback != null) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(palette.accentContainer)
              .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
          Text(
            text = resetFeedback ?: "",
            color = palette.onAccentContainer,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
          )
        }
      }

      // 1. Appearance (links directly to Theme Studio — no duplication)
      SettingsSectionCard(
        icon = Icons.Rounded.Contrast,
        title = "Appearance",
        description = "Companion app mode and direct link to Keyboard Theme Studio",
        highlighted = highlightedSection == SettingsSection.APPEARANCE,
        modifier = Modifier.bringIntoViewRequester(requesters.getValue(SettingsSection.APPEARANCE)),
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
            onClick = { actions.onSelectThemeMode(ThemeMode.SYSTEM) },
            modifier = Modifier.weight(1f),
          )
          SegmentedOptionButton(
            label = stringResource(R.string.settings_theme_light),
            selected = settings.themeMode == ThemeMode.LIGHT,
            testTag = "setting_theme_light",
            onClick = { actions.onSelectThemeMode(ThemeMode.LIGHT) },
            modifier = Modifier.weight(1f),
          )
          SegmentedOptionButton(
            label = stringResource(R.string.settings_theme_dark),
            selected = settings.themeMode == ThemeMode.DARK,
            testTag = "setting_theme_dark",
            onClick = { actions.onSelectThemeMode(ThemeMode.DARK) },
            modifier = Modifier.weight(1f),
          )
        }

        OutlinedButton(
          onClick = actions.onOpenThemeStudio,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("settings_open_theme_studio"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Palette,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(8.dp))
          Text("Open Theme Studio (${activeTheme.name})", color = palette.textPrimary, fontSize = 12.sp)
        }

        OutlinedButton(
          onClick = actions.onOpenStylishText,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("settings_open_stylish_text"),
        ) {
          Icon(
            imageVector = Icons.Rounded.TextFields,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(8.dp))
          Text("Open Stylish Text Studio", color = palette.textPrimary, fontSize = 12.sp)
        }
      }

      // 2. Language & Layout
      SettingsSectionCard(
        icon = Icons.Rounded.Language,
        title = "Language & layout",
        description = "Default typing mode and startup layout memory",
        highlighted = highlightedSection == SettingsSection.LANGUAGE,
        modifier = Modifier.bringIntoViewRequester(requesters.getValue(SettingsSection.LANGUAGE)),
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
            onClick = { actions.onSelectDefaultInputMode(KeyboardInputMode.SINHALA_PHONETIC) },
            modifier = Modifier.weight(1f),
          )
          SegmentedOptionButton(
            label = "විජේ",
            selected = settings.defaultInputMode == KeyboardInputMode.SINHALA_WIJESEKARA,
            testTag = "setting_lang_wijesekara",
            onClick = { actions.onSelectDefaultInputMode(KeyboardInputMode.SINHALA_WIJESEKARA) },
            modifier = Modifier.weight(1f),
          )
          SegmentedOptionButton(
            label = "English",
            selected = settings.defaultInputMode == KeyboardInputMode.ENGLISH,
            testTag = "setting_lang_english",
            onClick = { actions.onSelectDefaultInputMode(KeyboardInputMode.ENGLISH) },
            modifier = Modifier.weight(1f),
          )
        }
        SettingToggleRow(
          title = "Remember last used layout",
          subtitle = "Currently reopens: ${settings.effectiveStartupInputMode.displayLabel}",
          checked = settings.rememberLastLayout,
          testTag = "setting_remember_layout_switch",
          onCheckedChange = actions.onToggleRememberLastLayout,
        )
      }

      // 3. Keyboard Size with live preview
      SettingsSectionCard(
        icon = Icons.Rounded.Height,
        title = "Keyboard size",
        description = "Choose a preset plus fine-tune row height with live preview",
        highlighted = highlightedSection == SettingsSection.SIZE,
        modifier = Modifier.bringIntoViewRequester(requesters.getValue(SettingsSection.SIZE)),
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
              onClick = { actions.onSelectHeightPreset(preset) },
              modifier = Modifier.weight(1f),
            )
          }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          val offsetLabel =
            when {
              settings.customHeightOffsetDp > 0 -> "+${settings.customHeightOffsetDp} dp"
              settings.customHeightOffsetDp < 0 -> "${settings.customHeightOffsetDp} dp"
              else -> "0 dp (default)"
            }
          Text(
            text = "Fine height adjustment: $offsetLabel",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            fontWeight = FontWeight.Medium,
          )
          Slider(
            value = settings.customHeightOffsetDp.toFloat(),
            onValueChange = { actions.onChangeCustomHeightOffset(it.roundToInt()) },
            valueRange = -6f..10f,
            steps = 15,
            colors =
              SliderDefaults.colors(
                thumbColor = palette.accent,
                activeTrackColor = palette.accent,
                inactiveTrackColor = palette.surfaceElevated,
              ),
            modifier = Modifier.testTag("setting_custom_height_slider"),
          )
        }
        KeyboardLivePreview(
          theme = previewTheme,
          backgroundBitmap = null,
          layoutMode = previewLayoutMode,
          animateEffects = false,
          compact = false,
        )
      }

      // 4. Behavior & Key Preferences
      SettingsSectionCard(
        icon = Icons.Rounded.Tune,
        title = "Behavior & keys",
        description = "Haptics, sound, key labels, timing, and typing assistance",
        highlighted = highlightedSection == SettingsSection.BEHAVIOR,
        modifier = Modifier.bringIntoViewRequester(requesters.getValue(SettingsSection.BEHAVIOR)),
      ) {
        SettingToggleRow(
          title = stringResource(R.string.settings_vibration),
          subtitle = stringResource(R.string.settings_vibration_desc),
          checked = settings.hapticFeedbackEnabled,
          testTag = "setting_vibration_switch",
          onCheckedChange = actions.onToggleVibration,
        )
        if (settings.hapticFeedbackEnabled) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.surfaceElevated)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            VibrationIntensity.entries.forEach { level ->
              SegmentedOptionButton(
                label = level.label,
                selected = settings.vibrationIntensity == level,
                testTag = "setting_vibration_${level.storageKey}",
                onClick = { actions.onSelectVibrationIntensity(level) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
        SettingToggleRow(
          title = "Keypress sound",
          subtitle = "Plays system key click audio (off by default)",
          checked = settings.keypressSoundEnabled,
          testTag = "setting_sound_switch",
          onCheckedChange = actions.onToggleKeypressSound,
        )
        SettingToggleRow(
          title = "Keypress animation",
          subtitle = "Subtle visual depression on key tap",
          checked = settings.keypressEffectsEnabled,
          testTag = "setting_effects_switch",
          onCheckedChange = actions.onToggleKeypressEffects,
        )
        SettingToggleRow(
          title = "Dedicated number row",
          subtitle = "Always show 1–0 row above QWERTY and Wijesekara",
          checked = settings.showNumberRow,
          testTag = "setting_number_row_switch",
          onCheckedChange = actions.onToggleNumberRow,
        )
        SettingToggleRow(
          title = "Show secondary key labels",
          subtitle = "Display hint digits and shifted Wijesekara symbols",
          checked = settings.showSecondaryLabels,
          testTag = "setting_secondary_labels_switch",
          onCheckedChange = actions.onToggleSecondaryLabels,
        )
        SettingToggleRow(
          title = "Long-press secondary input",
          subtitle = "Long-press keys to insert alternate digits or Sinhala glyphs",
          checked = settings.longPressSecondaryEnabled,
          testTag = "setting_long_press_secondary_switch",
          onCheckedChange = actions.onToggleLongPressSecondary,
        )
        SettingToggleRow(
          title = "Show suggestion bar",
          subtitle = "Live Singlish transliteration and shortcut chips",
          checked = settings.showSuggestionBar,
          testTag = "setting_suggestions_switch",
          onCheckedChange = actions.onToggleSuggestionBar,
        )
        SettingToggleRow(
          title = "Double-space period",
          subtitle = "Tap space twice quickly to insert a period",
          checked = settings.doubleSpacePeriodEnabled,
          testTag = "setting_double_space_switch",
          onCheckedChange = actions.onToggleDoubleSpacePeriod,
        )
        SettingToggleRow(
          title = "Auto-capitalization (English)",
          subtitle = "Capitalize first letter after sentence endings",
          checked = settings.autoCapitalizationEnabled,
          testTag = "setting_autocap_switch",
          onCheckedChange = actions.onToggleAutoCap,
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
                onClick = { actions.onSelectLongPressMs(ms) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // 5. Toolbar & Shortcuts
      SettingsSectionCard(
        icon = Icons.Rounded.ViewCarousel,
        title = "Toolbar & shortcuts",
        description = "Control which quick actions appear above the keyboard",
        highlighted = highlightedSection == SettingsSection.TOOLBAR,
        modifier = Modifier.bringIntoViewRequester(requesters.getValue(SettingsSection.TOOLBAR)),
      ) {
        SettingToggleRow(
          title = "Show keyboard toolbar",
          subtitle = "Display quick-access icons when not typing a word",
          checked = settings.showToolbar,
          testTag = "setting_toolbar_switch",
          onCheckedChange = actions.onToggleToolbar,
        )
        SettingToggleRow(
          title = "Voice typing shortcut",
          subtitle = "Show microphone icon in toolbar and tools drawer",
          checked = settings.showVoiceShortcut,
          testTag = "setting_voice_shortcut_switch",
          onCheckedChange = actions.onToggleVoiceShortcut,
        )
        SettingToggleRow(
          title = "Emoji shortcut",
          subtitle = "Show emoji key in toolbar and bottom keyboard row",
          checked = settings.showEmojiShortcut,
          testTag = "setting_emoji_shortcut_switch",
          onCheckedChange = actions.onToggleEmojiShortcut,
        )
        SettingToggleRow(
          title = "Calculator shortcut",
          subtitle = "Show built-in calculator in toolbar and tools drawer",
          checked = settings.showCalculatorShortcut,
          testTag = "setting_calc_shortcut_switch",
          onCheckedChange = actions.onToggleCalculatorShortcut,
        )
      }

      // 6. Accessibility
      SettingsSectionCard(
        icon = Icons.Rounded.AccessibilityNew,
        title = "Accessibility",
        description = "Improve readability, contrast, and motion comfort",
        highlighted = highlightedSection == SettingsSection.ACCESSIBILITY,
        modifier = Modifier.bringIntoViewRequester(requesters.getValue(SettingsSection.ACCESSIBILITY)),
      ) {
        SettingToggleRow(
          title = "Large key labels",
          subtitle = "Increases letter and symbol label sizes across all layouts",
          checked = settings.largeKeyLabels,
          testTag = "setting_large_labels_switch",
          onCheckedChange = actions.onToggleLargeKeyLabels,
        )
        SettingToggleRow(
          title = "High contrast mode",
          subtitle = "Overrides key faces and borders for maximum legibility",
          checked = settings.highContrastMode,
          testTag = "setting_high_contrast_switch",
          onCheckedChange = actions.onToggleHighContrast,
        )
        SettingToggleRow(
          title = "Reduced animation effects",
          subtitle = "Globally disables RGB and Live Canvas theme motion",
          checked = globalReducedEffects,
          testTag = "setting_reduced_effects_switch",
          onCheckedChange = actions.onToggleGlobalReducedEffects,
        )
        SettingToggleRow(
          title = "Simplified appearance",
          subtitle = "Hides shadows, gradients, photos, and secondary hints",
          checked = settings.simplifiedAppearance,
          testTag = "setting_simplified_appearance_switch",
          onCheckedChange = actions.onToggleSimplifiedAppearance,
        )
      }

      // 7. Privacy & Local Data
      SettingsSectionCard(
        icon = Icons.Rounded.DeleteSweep,
        title = "Privacy & local data",
        description = "Maximum unpinned clipboard items kept locally",
        highlighted = highlightedSection == SettingsSection.DATA,
        modifier = Modifier.bringIntoViewRequester(requesters.getValue(SettingsSection.DATA)),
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
              onClick = { actions.onSelectClipboardRetention(limit) },
              modifier = Modifier.weight(1f),
            )
          }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = { pendingReset = PendingResetAction.CLEAR_CLIPBOARD },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f).testTag("settings_clear_clipboard_btn"),
          ) {
            Text("Clear Clipboard", color = palette.textPrimary, fontSize = 12.sp)
          }
          OutlinedButton(
            onClick = { pendingReset = PendingResetAction.CLEAR_SHORTCUTS },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f).testTag("settings_clear_shortcuts_btn"),
          ) {
            Text("Clear Shortcuts", color = palette.textPrimary, fontSize = 12.sp)
          }
        }
        OutlinedButton(
          onClick = { pendingReset = PendingResetAction.CLEAR_EMOJI },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("settings_clear_emoji_btn"),
        ) {
          Text("Clear Emoji History", color = palette.textPrimary, fontSize = 12.sp)
        }
        OutlinedButton(
          onClick = actions.onOpenTools,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("settings_manage_tools_button"),
        ) {
          Text("Manage Clipboard & Quick Text in Tools", color = palette.accent, fontSize = 12.sp)
        }
      }

      // 8. Reset Center (separate confirmation-guarded resets)
      SettingsSectionCard(
        icon = Icons.Rounded.RestartAlt,
        title = "Reset center",
        description = "Restore individual groups without deleting your custom themes",
        highlighted = highlightedSection == SettingsSection.RESET,
        modifier = Modifier.bringIntoViewRequester(requesters.getValue(SettingsSection.RESET)),
      ) {
        ResetActionRow("Reset typing preferences", "Behavior, haptics, size & toolbar") {
          pendingReset = PendingResetAction.TYPING
        }
        ResetActionRow("Reset language preferences", "Startup layout & remember toggle") {
          pendingReset = PendingResetAction.LANGUAGE
        }
        ResetActionRow("Reset accessibility preferences", "Labels, contrast & animations") {
          pendingReset = PendingResetAction.ACCESSIBILITY
        }
        ResetActionRow("Reset theme to default", "Switches to Yaka Obsidian; custom themes kept") {
          pendingReset = PendingResetAction.THEME
        }
        OutlinedButton(
          onClick = { pendingReset = PendingResetAction.ALL_SETTINGS },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("settings_reset_all_btn"),
        ) {
          Text("Restore All Keyboard Settings", color = palette.accentSecondary, fontSize = 12.sp)
        }
      }

      // Privacy Center Link
      Card(
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.dp, palette.outlineSubtle, RoundedCornerShape(20.dp))
            .testTag("settings_privacy_card")
            .clickable(onClick = actions.onOpenPrivacy),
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
              painter = painterResource(id = R.drawable.ic_yaka_privacy),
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
              Modifier.size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.surfaceElevated)
                .border(0.75.dp, palette.accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
          ) {
            YakaBrandEmblem(size = 30.dp)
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
private fun ResetActionRow(title: String, subtitle: String, onClick: () -> Unit) {
  val palette = YakaThemeTokens.palette
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(palette.surfaceElevated)
        .clickable(onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 12.dp),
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
    Icon(
      imageVector = Icons.Rounded.ChevronRight,
      contentDescription = null,
      tint = palette.textSecondary,
    )
  }
}

@Composable
private fun SettingsSectionCard(
  icon: ImageVector,
  title: String,
  description: String,
  highlighted: Boolean = false,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val palette = YakaThemeTokens.palette
  val borderColor by animateColorAsState(
    targetValue = if (highlighted) palette.accent else palette.outlineSubtle,
    label = "section_border",
  )
  Card(
    colors = CardDefaults.cardColors(containerColor = palette.surface),
    shape = RoundedCornerShape(20.dp),
    modifier =
      modifier
        .fillMaxWidth()
        .border(width = if (highlighted) 1.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(20.dp)),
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
