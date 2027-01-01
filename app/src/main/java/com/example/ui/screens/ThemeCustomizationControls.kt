package com.example.ui.screens

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.themes.KeyboardThemeConfig
import com.example.themes.LiveBackgroundMode
import com.example.themes.OverlayTone
import com.example.themes.RgbEffectMode
import com.example.themes.ThemeColorUtils
import com.example.ui.theme.YakaThemeTokens
import kotlin.math.roundToInt

private val presetSwatches =
  listOf(
    0xFF000000L, 0xFF121115L, 0xFF1E293BL, 0xFF2B2832L, 0xFF475569L, 0xFFF4F4F5L, 0xFFFFFFFFL,
    0xFFF59E0BL, 0xFFEA580CL, 0xFFF43F5EL, 0xFFEC4899L, 0xFFD946EFL, 0xFF8B5CF6L, 0xFF6366F1L,
    0xFF3B82F6L, 0xFF06B6D4L, 0xFF2DD4BFL, 0xFF10B981L, 0xFF84CC16L, 0xFFFACC15L,
  )

@Composable
fun ColorFieldRow(
  label: String,
  colorArgb: Long,
  onPickColor: (Long) -> Unit,
  contrastAgainst: Long? = null,
  testTag: String? = null,
) {
  val palette = YakaThemeTokens.palette
  var showDialog by remember { mutableStateOf(false) }
  val contrastOk =
    contrastAgainst == null || ThemeColorUtils.hasReadableContrast(colorArgb, contrastAgainst)
  val ratio =
    contrastAgainst?.let { ThemeColorUtils.contrastRatio(colorArgb, it) }

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(12.dp))
        .background(palette.surfaceLow)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .clickable { showDialog = true }
        .padding(horizontal = 12.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(text = label, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = ThemeColorUtils.formatHexColor(colorArgb),
          color = palette.textTertiary,
          fontSize = 12.sp,
        )
        if (!contrastOk && ratio != null) {
          Icon(
            imageVector = Icons.Rounded.Warning,
            contentDescription = "Low contrast warning",
            tint = palette.accent,
            modifier = Modifier.size(13.dp),
          )
          Text(
            text = "Low contrast (${String.format("%.1f", ratio)}:1)",
            color = palette.accent,
            fontSize = 11.sp,
          )
        }
      }
    }
    Box(
      modifier =
        Modifier.size(30.dp)
          .clip(CircleShape)
          .background(Color(colorArgb))
          .border(1.5.dp, palette.outline, CircleShape)
    )
  }

  if (showDialog) {
    ColorPickerDialog(
      title = label,
      initialArgb = colorArgb,
      onDismiss = { showDialog = false },
      onConfirm = { picked ->
        onPickColor(picked)
        showDialog = false
      },
    )
  }
}

@Composable
private fun ColorPickerDialog(
  title: String,
  initialArgb: Long,
  onDismiss: () -> Unit,
  onConfirm: (Long) -> Unit,
) {
  var hexText by remember(initialArgb) { mutableStateOf(ThemeColorUtils.formatHexColor(initialArgb)) }
  var selected by remember(initialArgb) { mutableStateOf(initialArgb) }
  val parsed = ThemeColorUtils.parseHexColor(hexText)

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(text = title, fontWeight = FontWeight.SemiBold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(parsed ?: selected))
                .border(1.dp, YakaThemeTokens.palette.outline, RoundedCornerShape(10.dp))
          )
          OutlinedTextField(
            value = hexText,
            onValueChange = { input ->
              hexText = input.take(9)
              ThemeColorUtils.parseHexColor(input)?.let { selected = it }
            },
            label = { Text("Hex (#RRGGBB)") },
            singleLine = true,
            isError = hexText.isNotBlank() && parsed == null,
            modifier = Modifier.weight(1f).testTag("color_hex_input"),
          )
        }
        Text(text = "Presets", fontSize = 12.sp, color = YakaThemeTokens.palette.textSecondary)
        val rows = presetSwatches.chunked(5)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          rows.forEach { row ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              row.forEach { swatch ->
                val active = (selected and 0x00FFFFFFL) == (swatch and 0x00FFFFFFL)
                Box(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .size(38.dp)
                      .clip(CircleShape)
                      .background(Color(swatch))
                      .border(
                        width = if (active) 2.5.dp else 1.dp,
                        color = if (active) YakaThemeTokens.palette.accent else YakaThemeTokens.palette.outline,
                        shape = CircleShape,
                      )
                      .clickable {
                        selected = swatch
                        hexText = ThemeColorUtils.formatHexColor(swatch)
                      },
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(parsed ?: selected) },
        modifier = Modifier.testTag("color_confirm_button"),
      ) {
        Text("Apply")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Composable
fun LabeledSliderRow(
  label: String,
  valueText: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
  steps: Int = 0,
) {
  val palette = YakaThemeTokens.palette
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(text = label, color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
      Text(text = valueText, color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
    Slider(value = value.coerceIn(range.start, range.endInclusive), onValueChange = onValueChange, valueRange = range, steps = steps)
  }
}

@Composable
fun PhotoBackgroundEditor(
  theme: KeyboardThemeConfig,
  hasPhotoBitmap: Boolean,
  onPickPhoto: () -> Unit,
  onRemovePhoto: () -> Unit,
  onUpdate: (KeyboardThemeConfig) -> Unit,
) {
  val palette = YakaThemeTokens.palette
  val hasPhoto = theme.photoFileName != null && hasPhotoBitmap
  val blurSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(
      text = "Uses Android Photo Picker with zero gallery permissions. Photos stay strictly inside this app.",
      color = palette.textSecondary,
      fontSize = 12.sp,
      lineHeight = 17.sp,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      Button(
        onClick = onPickPhoto,
        modifier = Modifier.weight(1f).testTag("pick_photo_button"),
        colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
      ) {
        Icon(imageVector = Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(if (hasPhoto) "Replace Photo" else "Choose Photo")
      }
      if (theme.photoFileName != null) {
        OutlinedButton(
          onClick = onRemovePhoto,
          modifier = Modifier.testTag("remove_photo_button"),
        ) {
          Icon(imageVector = Icons.Rounded.Delete, contentDescription = "Remove photo", modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Remove")
        }
      }
    }

    if (hasPhoto) {
      LabeledSliderRow(
        label = "Zoom / Scale",
        valueText = "${String.format("%.2f", theme.photoScale)}×",
        value = theme.photoScale,
        range = 1f..2.5f,
        onValueChange = { onUpdate(theme.copy(photoScale = it)) },
      )
      LabeledSliderRow(
        label = "Horizontal position",
        valueText = "${(theme.photoCropOffsetX * 100f).roundToInt()}%",
        value = theme.photoCropOffsetX,
        range = -1f..1f,
        onValueChange = { onUpdate(theme.copy(photoCropOffsetX = it)) },
      )
      LabeledSliderRow(
        label = "Vertical position",
        valueText = "${(theme.photoCropOffsetY * 100f).roundToInt()}%",
        value = theme.photoCropOffsetY,
        range = -1f..1f,
        onValueChange = { onUpdate(theme.copy(photoCropOffsetY = it)) },
      )
      LabeledSliderRow(
        label = "Photo brightness",
        valueText = "${(theme.photoBrightness * 100f).roundToInt()}%",
        value = theme.photoBrightness,
        range = 0.35f..1.4f,
        onValueChange = { onUpdate(theme.copy(photoBrightness = it)) },
      )
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OverlayTone.entries.forEach { tone ->
          FilterChip(
            selected = theme.photoOverlayTone == tone,
            onClick = { onUpdate(theme.copy(photoOverlayTone = tone)) },
            label = { Text(tone.label) },
          )
        }
      }
      LabeledSliderRow(
        label = "Overlay opacity",
        valueText = "${(theme.photoOverlayOpacity * 100f).roundToInt()}%",
        value = theme.photoOverlayOpacity,
        range = 0f..0.85f,
        onValueChange = { onUpdate(theme.copy(photoOverlayOpacity = it)) },
      )
      if (blurSupported) {
        LabeledSliderRow(
          label = "Soft blur (Android 12+)",
          valueText = "${theme.photoBlurRadiusDp.roundToInt()} dp",
          value = theme.photoBlurRadiusDp,
          range = 0f..18f,
          onValueChange = { onUpdate(theme.copy(photoBlurRadiusDp = it)) },
        )
      } else {
        Text(
          text = "Live image blur requires Android 12+. Use overlay opacity to keep keys readable.",
          color = palette.textTertiary,
          fontSize = 11.sp,
        )
      }
    }
  }
}

@Composable
fun EffectsEditor(
  theme: KeyboardThemeConfig,
  globalReducedEffects: Boolean,
  onToggleGlobalReducedEffects: (Boolean) -> Unit,
  onUpdate: (KeyboardThemeConfig) -> Unit,
) {
  val palette = YakaThemeTokens.palette
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(palette.surfaceLow)
          .padding(horizontal = 12.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text("Reduced effects (global)", color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Text("Pauses RGB & Live motion everywhere to save battery", color = palette.textTertiary, fontSize = 11.sp)
      }
      Switch(checked = globalReducedEffects, onCheckedChange = onToggleGlobalReducedEffects)
    }

    Text("RGB Key Lighting", color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      RgbEffectMode.entries.forEach { mode ->
        FilterChip(
          selected = theme.rgbMode == mode,
          onClick = { onUpdate(theme.copy(rgbMode = mode)) },
          label = { Text(mode.label) },
        )
      }
    }
    if (theme.rgbMode != RgbEffectMode.NONE) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Animate RGB lighting", color = palette.textPrimary, fontSize = 13.sp)
        Switch(
          checked = theme.rgbAnimationEnabled,
          onCheckedChange = { onUpdate(theme.copy(rgbAnimationEnabled = it)) },
        )
      }
      LabeledSliderRow(
        label = "RGB brightness",
        valueText = "${(theme.rgbBrightness * 100f).roundToInt()}%",
        value = theme.rgbBrightness,
        range = 0.25f..1f,
        onValueChange = { onUpdate(theme.copy(rgbBrightness = it)) },
      )
      if (theme.rgbMode != RgbEffectMode.STATIC_NEON) {
        LabeledSliderRow(
          label = "RGB speed",
          valueText = "${String.format("%.2f", theme.rgbSpeed)}×",
          value = theme.rgbSpeed,
          range = 0.15f..1.5f,
          onValueChange = { onUpdate(theme.copy(rgbSpeed = it)) },
        )
      }
    }

    Spacer(modifier = Modifier.height(4.dp))
    Row(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
      Text("Live Canvas Background", color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
    Text(
      text = "Lightweight procedural graphics. Zero video files, zero network usage, paused whenever the keyboard hides.",
      color = palette.textTertiary,
      fontSize = 11.sp,
    )
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      LiveBackgroundMode.entries.forEach { mode ->
        FilterChip(
          selected = theme.liveMode == mode,
          onClick = { onUpdate(theme.copy(liveMode = mode)) },
          label = { Text(mode.label) },
        )
      }
    }
    if (theme.liveMode != LiveBackgroundMode.NONE) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Animate background", color = palette.textPrimary, fontSize = 13.sp)
        Switch(
          checked = theme.liveAnimationEnabled,
          onCheckedChange = { onUpdate(theme.copy(liveAnimationEnabled = it)) },
        )
      }
      LabeledSliderRow(
        label = "Motion speed",
        valueText = "${String.format("%.2f", theme.liveSpeed)}×",
        value = theme.liveSpeed,
        range = 0.15f..1.5f,
        onValueChange = { onUpdate(theme.copy(liveSpeed = it)) },
      )
    }
  }
}

@Composable
fun ThemeImportExportDialog(
  exportJson: String,
  onCopyExport: (String) -> Unit,
  onImportJson: (String) -> Unit,
  feedback: String?,
  onDismiss: () -> Unit,
) {
  var importInput by remember { mutableStateOf("") }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Import / Export Theme JSON", fontWeight = FontWeight.SemiBold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Share or back up custom themes as validated JSON (max 32 KB). External imports ignore photo paths for safety.",
          fontSize = 12.sp,
          color = YakaThemeTokens.palette.textSecondary,
        )
        OutlinedButton(
          onClick = { onCopyExport(exportJson) },
          modifier = Modifier.fillMaxWidth().testTag("export_theme_copy_button"),
        ) {
          Text("Copy current theme JSON")
        }
        OutlinedTextField(
          value = importInput,
          onValueChange = { importInput = it },
          label = { Text("Paste theme JSON to import") },
          minLines = 3,
          maxLines = 5,
          modifier = Modifier.fillMaxWidth().testTag("import_theme_json_input"),
        )
        if (!feedback.isNullOrBlank()) {
          Text(
            text = feedback,
            fontSize = 12.sp,
            color = YakaThemeTokens.palette.accent,
            fontWeight = FontWeight.Medium,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onImportJson(importInput) },
        enabled = importInput.isNotBlank(),
        modifier = Modifier.testTag("import_theme_confirm_button"),
      ) {
        Text("Import")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Close") }
    },
  )
}
