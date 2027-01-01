package com.example.ui.screens

import androidx.compose.runtime.Immutable
import com.example.settings.KeyboardHeightPreset
import com.example.settings.KeyboardInputMode
import com.example.settings.ThemeMode
import com.example.settings.VibrationIntensity

/** Real navigable sections inside the Advanced Settings Center. */
enum class SettingsSection(val label: String) {
  APPEARANCE("Appearance"),
  LANGUAGE("Language & Layout"),
  SIZE("Keyboard Size"),
  BEHAVIOR("Behavior & Keys"),
  TOOLBAR("Toolbar & Shortcuts"),
  ACCESSIBILITY("Accessibility"),
  DATA("Privacy & Local Data"),
  RESET("Reset Center"),
}

@Immutable
data class SettingsSearchItem(
  val title: String,
  val subtitle: String,
  val section: SettingsSection,
  val keywords: List<String>,
)

/** Indexes strictly implemented settings — no placeholder or unimplemented entries. */
object SettingsSearchIndex {
  val items: List<SettingsSearchItem> =
    listOf(
      SettingsSearchItem(
        title = "App theme mode",
        subtitle = "System, Light, or Dark companion UI",
        section = SettingsSection.APPEARANCE,
        keywords = listOf("theme", "dark", "light", "system", "appearance"),
      ),
      SettingsSearchItem(
        title = "Keyboard Theme Studio",
        subtitle = "20 presets, custom colors, photos, RGB & Live effects",
        section = SettingsSection.APPEARANCE,
        keywords = listOf("theme", "color", "photo", "rgb", "live", "background", "studio"),
      ),
      SettingsSearchItem(
        title = "Default typing layout",
        subtitle = "Sinhala Phonetic, Sinhala Wijesekara, or English",
        section = SettingsSection.LANGUAGE,
        keywords = listOf("language", "sinhala", "phonetic", "singlish", "wijesekara", "english", "layout"),
      ),
      SettingsSearchItem(
        title = "Remember last used layout",
        subtitle = "Reopen the last active typing mode automatically",
        section = SettingsSection.LANGUAGE,
        keywords = listOf("remember", "last", "layout", "startup", "language"),
      ),
      SettingsSearchItem(
        title = "Keyboard height preset",
        subtitle = "Compact, Normal, or Tall key rows",
        section = SettingsSection.SIZE,
        keywords = listOf("height", "size", "compact", "normal", "tall", "resize"),
      ),
      SettingsSearchItem(
        title = "Fine height adjustment",
        subtitle = "Custom row height offset (-6 dp to +10 dp)",
        section = SettingsSection.SIZE,
        keywords = listOf("height", "custom", "offset", "slider", "size", "dp"),
      ),
      SettingsSearchItem(
        title = "Keypress vibration & intensity",
        subtitle = "Haptic feedback toggle and Light / Medium / Strong strength",
        section = SettingsSection.BEHAVIOR,
        keywords = listOf("vibration", "haptic", "intensity", "strength", "light", "medium", "strong"),
      ),
      SettingsSearchItem(
        title = "Keypress sound",
        subtitle = "System key click audio (off by default)",
        section = SettingsSection.BEHAVIOR,
        keywords = listOf("sound", "audio", "click", "keypress"),
      ),
      SettingsSearchItem(
        title = "Keypress animation",
        subtitle = "Subtle key press visual depression",
        section = SettingsSection.BEHAVIOR,
        keywords = listOf("animation", "visual", "effect", "press"),
      ),
      SettingsSearchItem(
        title = "Number row",
        subtitle = "Dedicated 1–0 row above QWERTY and Wijesekara",
        section = SettingsSection.BEHAVIOR,
        keywords = listOf("number", "row", "digits", "top"),
      ),
      SettingsSearchItem(
        title = "Secondary key labels",
        subtitle = "Show small corner hint digits and shifted Sinhala glyphs",
        section = SettingsSection.BEHAVIOR,
        keywords = listOf("secondary", "hint", "label", "glyph", "popup"),
      ),
      SettingsSearchItem(
        title = "Long-press secondary input",
        subtitle = "Long-press top-row or Wijesekara keys to insert alternate character",
        section = SettingsSection.BEHAVIOR,
        keywords = listOf("long press", "secondary", "alternate", "digit"),
      ),
      SettingsSearchItem(
        title = "Long-press repeat delay",
        subtitle = "Backspace repeat speed (Fast / Normal / Slow)",
        section = SettingsSection.BEHAVIOR,
        keywords = listOf("long press", "delay", "repeat", "backspace", "speed"),
      ),
      SettingsSearchItem(
        title = "Suggestion bar",
        subtitle = "Live Singlish and Quick Text shortcut chips",
        section = SettingsSection.BEHAVIOR,
        keywords = listOf("suggestion", "bar", "singlish", "prediction", "strip"),
      ),
      SettingsSearchItem(
        title = "Double-space period",
        subtitle = "Tap space twice quickly to insert a period",
        section = SettingsSection.BEHAVIOR,
        keywords = listOf("double", "space", "period", "dot"),
      ),
      SettingsSearchItem(
        title = "Auto-capitalization (English)",
        subtitle = "Capitalize first letter after sentence endings",
        section = SettingsSection.BEHAVIOR,
        keywords = listOf("auto", "cap", "capitalization", "uppercase", "english"),
      ),
      SettingsSearchItem(
        title = "Keyboard toolbar & shortcuts",
        subtitle = "Toolbar visibility, Voice, Emoji, and Calculator buttons",
        section = SettingsSection.TOOLBAR,
        keywords = listOf("toolbar", "voice", "mic", "emoji", "calculator", "shortcut", "stylish"),
      ),
      SettingsSearchItem(
        title = "Large key labels",
        subtitle = "Increase letter and symbol font sizes across all key layouts",
        section = SettingsSection.ACCESSIBILITY,
        keywords = listOf("large", "font", "size", "accessibility", "label", "readable"),
      ),
      SettingsSearchItem(
        title = "High contrast mode",
        subtitle = "Bold black/white key faces, strong borders, and clear accents",
        section = SettingsSection.ACCESSIBILITY,
        keywords = listOf("contrast", "high contrast", "accessibility", "border", "visibility"),
      ),
      SettingsSearchItem(
        title = "Reduced animation effects",
        subtitle = "Pause RGB and Live Canvas animations globally",
        section = SettingsSection.ACCESSIBILITY,
        keywords = listOf("reduced", "animation", "effects", "motion", "battery", "rgb", "live"),
      ),
      SettingsSearchItem(
        title = "Simplified appearance",
        subtitle = "Remove shadows, gradients, key hints, and backgrounds for clarity",
        section = SettingsSection.ACCESSIBILITY,
        keywords = listOf("simplified", "flat", "minimal", "accessibility", "shadow"),
      ),
      SettingsSearchItem(
        title = "Clipboard retention & clear data",
        subtitle = "Item cap plus Clear Clipboard, Shortcuts, and Emoji History",
        section = SettingsSection.DATA,
        keywords = listOf("clipboard", "retention", "history", "clear", "emoji", "privacy", "data"),
      ),
      SettingsSearchItem(
        title = "Reset settings",
        subtitle = "Separate resets for Typing, Language, Accessibility, Theme, or All",
        section = SettingsSection.RESET,
        keywords = listOf("reset", "restore", "default", "factory"),
      ),
    )

  fun filter(query: String): List<SettingsSearchItem> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return emptyList()
    return items.filter { item ->
      item.title.lowercase().contains(q) ||
        item.subtitle.lowercase().contains(q) ||
        item.section.label.lowercase().contains(q) ||
        item.keywords.any { it.contains(q) }
    }
  }
}

@Immutable
data class SettingsActions(
  val onSelectDefaultInputMode: (KeyboardInputMode) -> Unit,
  val onToggleRememberLastLayout: (Boolean) -> Unit,
  val onSelectThemeMode: (ThemeMode) -> Unit,
  val onSelectHeightPreset: (KeyboardHeightPreset) -> Unit,
  val onChangeCustomHeightOffset: (Int) -> Unit,
  val onToggleVibration: (Boolean) -> Unit,
  val onSelectVibrationIntensity: (VibrationIntensity) -> Unit,
  val onToggleKeypressSound: (Boolean) -> Unit,
  val onToggleKeypressEffects: (Boolean) -> Unit,
  val onToggleDoubleSpacePeriod: (Boolean) -> Unit,
  val onToggleSuggestionBar: (Boolean) -> Unit,
  val onToggleToolbar: (Boolean) -> Unit,
  val onToggleNumberRow: (Boolean) -> Unit,
  val onToggleSecondaryLabels: (Boolean) -> Unit,
  val onToggleLongPressSecondary: (Boolean) -> Unit,
  val onToggleVoiceShortcut: (Boolean) -> Unit,
  val onToggleEmojiShortcut: (Boolean) -> Unit,
  val onToggleCalculatorShortcut: (Boolean) -> Unit,
  val onToggleAutoCap: (Boolean) -> Unit,
  val onSelectLongPressMs: (Int) -> Unit,
  val onToggleLargeKeyLabels: (Boolean) -> Unit,
  val onToggleHighContrast: (Boolean) -> Unit,
  val onToggleGlobalReducedEffects: (Boolean) -> Unit,
  val onToggleSimplifiedAppearance: (Boolean) -> Unit,
  val onSelectClipboardRetention: (Int) -> Unit,
  val onOpenThemeStudio: () -> Unit,
  val onOpenStylishText: () -> Unit,
  val onOpenTools: () -> Unit,
  val onOpenPrivacy: () -> Unit,
  val onClearClipboard: () -> Unit,
  val onClearShortcuts: () -> Unit,
  val onClearEmojiHistory: () -> Unit,
  val onResetTypingPreferences: () -> Unit,
  val onResetLanguagePreferences: () -> Unit,
  val onResetAccessibilityPreferences: () -> Unit,
  val onResetThemeToDefault: () -> Unit,
  val onResetAllSettings: () -> Unit,
)
