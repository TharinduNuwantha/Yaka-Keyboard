package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.themes.BuiltInThemes
import com.example.themes.KeyboardThemeConfig
import com.example.themes.LiveBackgroundMode
import com.example.themes.RgbEffectMode
import com.example.themes.ThemeCategory
import com.example.themes.ThemeJsonCodec
import com.example.themes.ThemePreferencesState
import com.example.themes.ui.KeyboardLivePreview
import com.example.themes.ui.PreviewLayoutMode
import com.example.themes.ui.ThemeThumbnailCard
import com.example.ui.components.YakaOrnamentalDivider
import com.example.ui.components.YakaSectionHeader
import com.example.ui.theme.FrauncesDisplayFamily
import com.example.ui.theme.YakaThemeTokens
import kotlin.math.roundToInt

private enum class GalleryTab(val label: String) {
  FEATURED("Featured"),
  HERITAGE("Heritage"),
  ALL("All"),
  CATEGORIES("Categories"),
  RGB("RGB"),
  LIVE("Live"),
  PHOTO("Photo"),
  MY_THEMES("My Themes"),
}

private enum class EditorSection(val label: String) {
  BASICS("Basics"),
  COLORS("Colors"),
  PHOTO("Photo"),
  GEOMETRY("Shape"),
  EFFECTS("RGB & Live"),
}

data class ThemeStudioActions(
  val onApplyTheme: (String) -> Unit,
  val onSaveCustomTheme: (KeyboardThemeConfig, Boolean) -> Unit,
  val onRenameTheme: (String, String) -> Unit,
  val onDuplicateTheme: (KeyboardThemeConfig) -> Unit,
  val onDeleteTheme: (String) -> Unit,
  val onResetDefault: () -> Unit,
  val onToggleGlobalReducedEffects: (Boolean) -> Unit,
  val onImportPhoto: (android.net.Uri, (String?) -> Unit) -> Unit,
  val onLoadPreviewBitmap: (String?) -> Unit,
  val onRemovePhotoFile: (String?) -> Unit,
  val onCopyExportJson: (String) -> Unit,
  val onImportJson: (String, (KeyboardThemeConfig) -> Unit) -> Unit,
  val onClearFeedback: () -> Unit,
)

@Composable
fun ThemeStudioScreen(
  themePrefs: ThemePreferencesState,
  previewBitmap: Bitmap?,
  feedback: String?,
  actions: ThemeStudioActions,
  modifier: Modifier = Modifier,
) {
  var editingTheme by remember { mutableStateOf<KeyboardThemeConfig?>(null) }
  var editingSource by remember { mutableStateOf<KeyboardThemeConfig?>(null) }

  if (editingTheme != null) {
    BackHandler {
      editingTheme = null
      editingSource = null
      actions.onLoadPreviewBitmap(themePrefs.activeTheme.photoFileName)
    }
    ThemeEditorView(
      draft = editingTheme!!,
      originalSource = editingSource ?: BuiltInThemes.yakaObsidian,
      previewBitmap = previewBitmap,
      globalReducedEffects = themePrefs.globalReducedEffects,
      feedback = feedback,
      onDraftChange = { editingTheme = it },
      onToggleGlobalReducedEffects = actions.onToggleGlobalReducedEffects,
      onImportPhoto = { uri ->
        actions.onImportPhoto(uri) { fileName ->
          if (fileName != null) {
            editingTheme = editingTheme?.copy(photoFileName = fileName)
            actions.onLoadPreviewBitmap(fileName)
          }
        }
      },
      onRemovePhoto = {
        val prev = editingTheme?.photoFileName
        editingTheme = editingTheme?.copy(photoFileName = null)
        actions.onLoadPreviewBitmap(null)
        if (prev != null && !themePrefs.customThemes.any { it.photoFileName == prev && it.id != editingTheme?.id }) {
          actions.onRemovePhotoFile(prev)
        }
      },
      onSave = { applyNow ->
        val toSave = editingTheme ?: return@ThemeEditorView
        actions.onSaveCustomTheme(toSave, applyNow)
        editingTheme = null
        editingSource = null
      },
      onBack = {
        editingTheme = null
        editingSource = null
        actions.onLoadPreviewBitmap(themePrefs.activeTheme.photoFileName)
      },
      modifier = modifier,
    )
  } else {
    ThemeGalleryView(
      themePrefs = themePrefs,
      previewBitmap = previewBitmap,
      feedback = feedback,
      actions = actions,
      onStartCustomize = { theme ->
        editingSource = theme
        editingTheme =
          if (theme.isCustom) theme
          else theme.copy(
            id = "",
            name = "${theme.name} Custom".take(40),
            isCustom = true,
            isDefault = false,
          )
        actions.onLoadPreviewBitmap(theme.photoFileName)
      },
      onCreateNew = {
        val starter =
          BuiltInThemes.yakaObsidian.copy(
            id = "",
            name = "My Yaka Theme",
            description = "Custom keyboard theme created in Theme Studio.",
            isCustom = true,
            isDefault = false,
          )
        editingSource = BuiltInThemes.yakaObsidian
        editingTheme = starter
        actions.onLoadPreviewBitmap(null)
      },
      modifier = modifier,
    )
  }
}

@Composable
private fun ThemeGalleryView(
  themePrefs: ThemePreferencesState,
  previewBitmap: Bitmap?,
  feedback: String?,
  actions: ThemeStudioActions,
  onStartCustomize: (KeyboardThemeConfig) -> Unit,
  onCreateNew: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = YakaThemeTokens.palette
  var galleryTab by remember { mutableStateOf(GalleryTab.FEATURED) }
  var selectedCategory by remember { mutableStateOf(ThemeCategory.DARK) }
  var selectedThemeId by remember(themePrefs.activeThemeId) { mutableStateOf(themePrefs.activeThemeId) }
  var layoutMode by remember { mutableStateOf(PreviewLayoutMode.PHONETIC) }
  var showImportExport by remember { mutableStateOf(false) }
  var showRenameDialog by remember { mutableStateOf(false) }
  var showDeleteDialog by remember { mutableStateOf(false) }

  val allThemes = themePrefs.allThemes
  val selectedTheme =
    remember(selectedThemeId, allThemes) {
      allThemes.firstOrNull { it.id == selectedThemeId } ?: themePrefs.activeTheme
    }
  val effectivePreviewTheme =
    if (themePrefs.globalReducedEffects) selectedTheme.copy(reducedEffects = true) else selectedTheme

  LaunchedEffect(selectedTheme.photoFileName) {
    actions.onLoadPreviewBitmap(selectedTheme.photoFileName)
  }

  val filteredThemes =
    remember(galleryTab, selectedCategory, allThemes) {
      when (galleryTab) {
        GalleryTab.FEATURED -> allThemes.filter { ThemeCategory.FEATURED in it.categories || it.isDefault }
        GalleryTab.HERITAGE -> allThemes.filter { ThemeCategory.HERITAGE in it.categories }
        GalleryTab.ALL -> allThemes
        GalleryTab.CATEGORIES -> allThemes.filter { selectedCategory in it.categories }
        GalleryTab.RGB -> allThemes.filter { it.rgbMode != RgbEffectMode.NONE }
        GalleryTab.LIVE -> allThemes.filter { it.liveMode != LiveBackgroundMode.NONE }
        GalleryTab.PHOTO -> allThemes.filter { it.photoFileName != null || it.isCustom }
        GalleryTab.MY_THEMES -> allThemes.filter { it.isCustom }
      }
    }

  val isSelectedActive = selectedTheme.id == themePrefs.activeThemeId

  BoxWithConstraints(modifier = modifier.fillMaxSize().background(palette.background)) {
    val gridColumns = if (maxWidth >= 600.dp) 3 else 2

    Column(
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.size(40.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(palette.vermilionContainer)
                  .border(1.dp, palette.vermilion.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                painter = painterResource(id = R.drawable.ic_yaka_themes),
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(21.dp),
              )
            }
            Column {
              Text(
                text = "Theme Studio",
                color = palette.textPrimary,
                fontFamily = FrauncesDisplayFamily,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "${BuiltInThemes.all.size} presets • Heritage, RGB & Live canvas",
                color = palette.textSecondary,
                fontSize = 12.sp,
              )
            }
          }
          IconButton(
            onClick = { showImportExport = true },
            modifier = Modifier.testTag("theme_import_export_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ImportExport,
              contentDescription = "Import or export theme JSON",
              tint = palette.accent,
            )
          }
          IconButton(
            onClick = actions.onResetDefault,
            modifier = Modifier.testTag("theme_reset_default_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.RestartAlt,
              contentDescription = "Reset to default theme",
              tint = palette.textSecondary,
            )
          }
        }

        if (!feedback.isNullOrBlank()) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.accentContainer)
                .border(1.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
          ) {
            Text(text = feedback, color = palette.onAccentContainer, fontSize = 12.sp, fontWeight = FontWeight.Medium)
          }
        }

        // Live preview card
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(20.dp))
              .background(palette.surfaceLow)
              .border(1.dp, palette.outlineSubtle, RoundedCornerShape(20.dp))
              .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = selectedTheme.name,
                color = palette.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = selectedTheme.description,
                color = palette.textSecondary,
                fontSize = 12.sp,
                maxLines = 2,
              )
            }
            if (isSelectedActive) {
              Row(
                modifier =
                  Modifier.clip(RoundedCornerShape(20.dp))
                    .background(palette.successContainer)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Check,
                  contentDescription = null,
                  tint = palette.success,
                  modifier = Modifier.size(14.dp),
                )
                Text(text = "Active", color = palette.success, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
              }
            }
          }

          KeyboardLivePreview(
            theme = effectivePreviewTheme,
            backgroundBitmap = previewBitmap,
            layoutMode = layoutMode,
            animateEffects = true,
          )

          // Preview layout switcher (EN / සිං / විජේ / ?123)
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            PreviewLayoutMode.entries.forEach { mode ->
              FilterChip(
                selected = layoutMode == mode,
                onClick = { layoutMode = mode },
                label = { Text(mode.label, fontSize = 12.sp) },
                modifier = Modifier.testTag("preview_mode_${mode.name.lowercase()}"),
              )
            }
          }

          // Primary actions
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = { actions.onApplyTheme(selectedTheme.id) },
              enabled = !isSelectedActive,
              colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
              modifier = Modifier.weight(1f).testTag("apply_theme_button"),
            ) {
              Text(if (isSelectedActive) "Applied" else "Apply Theme")
            }
            OutlinedButton(
              onClick = { onStartCustomize(selectedTheme) },
              modifier = Modifier.weight(1f).testTag("customize_theme_button"),
            ) {
              Icon(imageVector = Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Customize")
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(onClick = { actions.onDuplicateTheme(selectedTheme) }) {
              Icon(imageVector = Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(5.dp))
              Text("Duplicate", fontSize = 12.sp)
            }
            if (selectedTheme.isCustom) {
              OutlinedButton(onClick = { showRenameDialog = true }) {
                Icon(imageVector = Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Rename", fontSize = 12.sp)
              }
              OutlinedButton(onClick = { showDeleteDialog = true }) {
                Icon(imageVector = Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Delete", fontSize = 12.sp)
              }
            }
            OutlinedButton(
              onClick = onCreateNew,
              modifier = Modifier.testTag("create_custom_theme_button"),
            ) {
              Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("New Theme", fontSize = 12.sp)
            }
          }
        }

        YakaOrnamentalDivider()

        YakaSectionHeader(
          title = "Browse collection",
          trailingText = "${filteredThemes.size} themes",
        )

        // Gallery sub-tabs
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          GalleryTab.entries.forEach { tab ->
            FilterChip(
              selected = galleryTab == tab,
              onClick = { galleryTab = tab },
              label = { Text(tab.label, fontSize = 12.sp) },
              modifier = Modifier.testTag("gallery_tab_${tab.name.lowercase()}"),
            )
          }
        }

        if (galleryTab == GalleryTab.CATEGORIES) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            ThemeCategory.entries.forEach { cat ->
              FilterChip(
                selected = selectedCategory == cat,
                onClick = { selectedCategory = cat },
                label = { Text(cat.label, fontSize = 11.sp) },
              )
            }
          }
        }

        // Theme Grid
        if (filteredThemes.isEmpty()) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.surfaceLow)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = if (galleryTab == GalleryTab.PHOTO) "No photo themes yet." else "No themes in this section yet.",
              color = palette.textPrimary,
              fontSize = 14.sp,
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              text = "Create a custom theme to pick a photo from your device, tweak key shapes, or design your own RGB palette.",
              color = palette.textSecondary,
              fontSize = 12.sp,
            )
            Button(
              onClick = onCreateNew,
              colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
            ) {
              Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Create Theme")
            }
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            filteredThemes.chunked(gridColumns).forEach { rowItems ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                rowItems.forEach { item ->
                  ThemeThumbnailCard(
                    theme = item,
                    isActive = item.id == themePrefs.activeThemeId,
                    isSelected = item.id == selectedTheme.id,
                    onClick = { selectedThemeId = item.id },
                    modifier = Modifier.weight(1f),
                  )
                }
                repeat(gridColumns - rowItems.size) {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }

  if (showImportExport) {
    ThemeImportExportDialog(
      exportJson = remember(selectedTheme) { ThemeJsonCodec.exportThemeJson(selectedTheme) },
      onCopyExport = { json -> actions.onCopyExportJson(json) },
      onImportJson = { raw ->
        actions.onImportJson(raw) { imported ->
          selectedThemeId = imported.id
          showImportExport = false
        }
      },
      feedback = feedback,
      onDismiss = {
        showImportExport = false
        actions.onClearFeedback()
      },
    )
  }

  if (showRenameDialog && selectedTheme.isCustom) {
    var nameInput by remember(selectedTheme.id) { mutableStateOf(selectedTheme.name) }
    AlertDialog(
      onDismissRequest = { showRenameDialog = false },
      title = { Text("Rename Theme") },
      text = {
        OutlinedTextField(
          value = nameInput,
          onValueChange = { nameInput = it.take(40) },
          label = { Text("Theme name") },
          singleLine = true,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            actions.onRenameTheme(selectedTheme.id, nameInput)
            showRenameDialog = false
          },
          enabled = nameInput.trim().isNotEmpty(),
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
      },
    )
  }

  if (showDeleteDialog && selectedTheme.isCustom) {
    AlertDialog(
      onDismissRequest = { showDeleteDialog = false },
      title = { Text("Delete \"${selectedTheme.name}\"?") },
      text = { Text("This custom theme will be permanently removed. If active, Yaka Keyboard will reset to Yaka Obsidian.") },
      confirmButton = {
        Button(
          onClick = {
            actions.onDeleteTheme(selectedTheme.id)
            selectedThemeId = KeyboardThemeConfig.DEFAULT_THEME_ID
            showDeleteDialog = false
          },
        ) {
          Text("Delete")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun ThemeEditorView(
  draft: KeyboardThemeConfig,
  originalSource: KeyboardThemeConfig,
  previewBitmap: Bitmap?,
  globalReducedEffects: Boolean,
  feedback: String?,
  onDraftChange: (KeyboardThemeConfig) -> Unit,
  onToggleGlobalReducedEffects: (Boolean) -> Unit,
  onImportPhoto: (android.net.Uri) -> Unit,
  onRemovePhoto: () -> Unit,
  onSave: (applyImmediately: Boolean) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = YakaThemeTokens.palette
  var section by remember { mutableStateOf(EditorSection.COLORS) }
  var layoutMode by remember { mutableStateOf(PreviewLayoutMode.PHONETIC) }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) onImportPhoto(uri)
    }

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .background(palette.background)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Top bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back_button")) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Back to gallery",
              tint = palette.textPrimary,
            )
          }
          Text(
            text = "Customize Theme",
            color = palette.textPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
          )
        }
        TextButton(onClick = { onDraftChange(originalSource.copy(id = draft.id, name = draft.name, isCustom = true)) }) {
          Text("Reset All")
        }
      }

      if (!feedback.isNullOrBlank()) {
        Text(text = feedback, color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
      }

      // Sticky-style preview card at top of editor
      KeyboardLivePreview(
        theme = if (globalReducedEffects) draft.copy(reducedEffects = true) else draft,
        backgroundBitmap = previewBitmap,
        layoutMode = layoutMode,
        animateEffects = true,
      )
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        PreviewLayoutMode.entries.forEach { mode ->
          FilterChip(selected = layoutMode == mode, onClick = { layoutMode = mode }, label = { Text(mode.label, fontSize = 12.sp) })
        }
      }

      // Section switcher
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        EditorSection.entries.forEach { sec ->
          FilterChip(
            selected = section == sec,
            onClick = { section = sec },
            label = { Text(sec.label, fontSize = 12.sp) },
            modifier = Modifier.testTag("editor_section_${sec.name.lowercase()}"),
          )
        }
      }

      Column(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surface)
            .border(1.dp, palette.outlineSubtle, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        when (section) {
          EditorSection.BASICS -> {
            OutlinedTextField(
              value = draft.name,
              onValueChange = { onDraftChange(draft.copy(name = it.take(40))) },
              label = { Text("Theme name") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("editor_name_input"),
            )
            OutlinedTextField(
              value = draft.description,
              onValueChange = { onDraftChange(draft.copy(description = it.take(140))) },
              label = { Text("Description") },
              maxLines = 2,
              modifier = Modifier.fillMaxWidth(),
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Dark theme palette", color = palette.textPrimary, fontSize = 14.sp)
              Switch(checked = draft.isDark, onCheckedChange = { onDraftChange(draft.copy(isDark = it)) })
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Spacebar accent border", color = palette.textPrimary, fontSize = 14.sp)
              Switch(
                checked = draft.spacebarShowAccentBorder,
                onCheckedChange = { onDraftChange(draft.copy(spacebarShowAccentBorder = it)) },
              )
            }
          }
          EditorSection.COLORS -> {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Palette Colors", color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
              TextButton(
                onClick = {
                  onDraftChange(
                    draft.copy(
                      backgroundColor = originalSource.backgroundColor,
                      backgroundGradientEnd = originalSource.backgroundGradientEnd,
                      keyBackgroundColor = originalSource.keyBackgroundColor,
                      keyPressedColor = originalSource.keyPressedColor,
                      keyTextColor = originalSource.keyTextColor,
                      specialKeyColor = originalSource.specialKeyColor,
                      spacebarColor = originalSource.spacebarColor,
                      accentColor = originalSource.accentColor,
                      onAccentColor = originalSource.onAccentColor,
                      keyBorderColor = originalSource.keyBorderColor,
                      suggestionBgColor = originalSource.suggestionBgColor,
                      toolbarBgColor = originalSource.toolbarBgColor,
                    )
                  )
                }
              ) {
                Text("Reset Colors", fontSize = 12.sp)
              }
            }
            ColorFieldRow("Keyboard background", draft.backgroundColor, { onDraftChange(draft.copy(backgroundColor = it)) })
            ColorFieldRow(
              "Gradient end color",
              draft.backgroundGradientEnd ?: draft.backgroundColor,
              { onDraftChange(draft.copy(backgroundGradientEnd = it)) },
            )
            if (draft.backgroundGradientEnd != null) {
              TextButton(onClick = { onDraftChange(draft.copy(backgroundGradientEnd = null)) }) {
                Text("Use solid background instead", fontSize = 12.sp)
              }
            }
            HorizontalDivider(color = palette.outlineSubtle)
            ColorFieldRow("Keycap fill", draft.keyBackgroundColor, { onDraftChange(draft.copy(keyBackgroundColor = it)) })
            ColorFieldRow("Keycap pressed", draft.keyPressedColor, { onDraftChange(draft.copy(keyPressedColor = it)) })
            ColorFieldRow(
              "Key text color",
              draft.keyTextColor,
              { onDraftChange(draft.copy(keyTextColor = it)) },
              contrastAgainst = draft.keyBackgroundColor,
            )
            ColorFieldRow("Special / function keys", draft.specialKeyColor, { onDraftChange(draft.copy(specialKeyColor = it)) })
            ColorFieldRow("Spacebar color", draft.spacebarColor, { onDraftChange(draft.copy(spacebarColor = it)) })
            ColorFieldRow("Key border color", draft.keyBorderColor, { onDraftChange(draft.copy(keyBorderColor = it)) })
            HorizontalDivider(color = palette.outlineSubtle)
            ColorFieldRow("Accent / Enter key", draft.accentColor, { onDraftChange(draft.copy(accentColor = it)) })
            ColorFieldRow(
              "Enter / Accent icon color",
              draft.onAccentColor,
              { onDraftChange(draft.copy(onAccentColor = it)) },
              contrastAgainst = draft.accentColor,
            )
            ColorFieldRow("Suggestion bar fill", draft.suggestionBgColor, { onDraftChange(draft.copy(suggestionBgColor = it)) })
            ColorFieldRow("Toolbar background", draft.toolbarBgColor, { onDraftChange(draft.copy(toolbarBgColor = it)) })
          }
          EditorSection.PHOTO -> {
            PhotoBackgroundEditor(
              theme = draft,
              hasPhotoBitmap = previewBitmap != null,
              onPickPhoto = {
                photoPickerLauncher.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
              },
              onRemovePhoto = onRemovePhoto,
              onUpdate = onDraftChange,
            )
          }
          EditorSection.GEOMETRY -> {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Keycap Shape & Spacing", color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
              TextButton(
                onClick = {
                  onDraftChange(
                    draft.copy(
                      keyBorderWidthDp = originalSource.keyBorderWidthDp,
                      keyCornerRadiusDp = originalSource.keyCornerRadiusDp,
                      keyShadowIntensity = originalSource.keyShadowIntensity,
                      keyOpacity = originalSource.keyOpacity,
                      keySpacingDp = originalSource.keySpacingDp,
                      rowGapDp = originalSource.rowGapDp,
                      keyHeightOffsetDp = originalSource.keyHeightOffsetDp,
                    )
                  )
                }
              ) {
                Text("Reset Shape", fontSize = 12.sp)
              }
            }
            LabeledSliderRow(
              "Corner radius",
              "${draft.keyCornerRadiusDp.roundToInt()} dp",
              draft.keyCornerRadiusDp,
              2f..20f,
              { onDraftChange(draft.copy(keyCornerRadiusDp = it)) },
            )
            LabeledSliderRow(
              "Border thickness",
              "${String.format("%.2f", draft.keyBorderWidthDp)} dp",
              draft.keyBorderWidthDp,
              0f..3f,
              { onDraftChange(draft.copy(keyBorderWidthDp = it)) },
            )
            LabeledSliderRow(
              "Shadow / lip depth",
              "${(draft.keyShadowIntensity * 100f).roundToInt()}%",
              draft.keyShadowIntensity,
              0f..1f,
              { onDraftChange(draft.copy(keyShadowIntensity = it)) },
            )
            LabeledSliderRow(
              "Key opacity",
              "${(draft.keyOpacity * 100f).roundToInt()}%",
              draft.keyOpacity,
              0.35f..1f,
              { onDraftChange(draft.copy(keyOpacity = it)) },
            )
            LabeledSliderRow(
              "Key spacing",
              "${String.format("%.1f", draft.keySpacingDp)} dp",
              draft.keySpacingDp,
              2f..10f,
              { onDraftChange(draft.copy(keySpacingDp = it)) },
            )
            LabeledSliderRow(
              "Row gap",
              "${String.format("%.1f", draft.rowGapDp)} dp",
              draft.rowGapDp,
              4f..11f,
              { onDraftChange(draft.copy(rowGapDp = it)) },
            )
            LabeledSliderRow(
              "Key height adjustment",
              "${if (draft.keyHeightOffsetDp >= 0) "+" else ""}${draft.keyHeightOffsetDp} dp",
              draft.keyHeightOffsetDp.toFloat(),
              -6f..10f,
              { onDraftChange(draft.copy(keyHeightOffsetDp = it.roundToInt())) },
            )
          }
          EditorSection.EFFECTS -> {
            EffectsEditor(
              theme = draft,
              globalReducedEffects = globalReducedEffects,
              onToggleGlobalReducedEffects = onToggleGlobalReducedEffects,
              onUpdate = onDraftChange,
            )
          }
        }
      }

      // Save actions
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = { onSave(false) },
          modifier = Modifier.weight(1f).testTag("editor_save_button"),
        ) {
          Text("Save Theme")
        }
        Button(
          onClick = { onSave(true) },
          colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
          modifier = Modifier.weight(1f).testTag("editor_save_apply_button"),
        ) {
          Text("Save & Apply")
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}
