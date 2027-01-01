package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.tools.StyledTextPreview
import com.example.tools.StylishTextEngine
import com.example.tools.StylishTextStyle
import com.example.ui.components.YakaOrnamentalDivider
import com.example.ui.theme.FrauncesDisplayFamily
import com.example.ui.theme.SinhalaSafeFamily
import com.example.ui.theme.YakaThemeTokens

@Composable
fun StylishTextScreen(
  onBack: () -> Unit,
  onCopyText: (String) -> Unit,
  onShareText: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)
  val palette = YakaThemeTokens.palette
  var inputText by rememberSaveable { mutableStateOf("Yaka Keyboard") }
  var selectedStyleId by rememberSaveable { mutableStateOf(StylishTextStyle.NORMAL.id) }
  var feedback by rememberSaveable { mutableStateOf<String?>(null) }

  val source = if (inputText.isEmpty()) "Yaka Keyboard" else inputText
  val hasSinhala = remember(source) { StylishTextEngine.containsSinhala(source) }
  val previews = remember(source) { StylishTextEngine.generateAll(source) }
  val selectedPreview =
    remember(previews, selectedStyleId) {
      previews.firstOrNull { it.style.id == selectedStyleId } ?: previews.first()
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
          .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("stylish_back_button")) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.cd_back),
            tint = palette.textPrimary,
          )
        }
        Box(
          modifier =
            Modifier.size(36.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(palette.vermilionContainer)
              .border(1.dp, palette.vermilion.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            painter = painterResource(id = R.drawable.ic_yaka_stylish),
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(19.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Stylish Text Studio",
            style = MaterialTheme.typography.titleLarge,
            fontFamily = FrauncesDisplayFamily,
            color = palette.textPrimary,
          )
          Text(
            text = "Offline Unicode styles • Also inside the keyboard toolbar",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
          )
        }
      }

      YakaOrnamentalDivider()

      // Honest Unicode disclosure
      Card(
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(18.dp),
        modifier =
          Modifier.fillMaxWidth().border(1.dp, palette.outlineSubtle, RoundedCornerShape(18.dp)),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(19.dp).padding(top = 1.dp),
          )
          Text(
            text =
              "These styles use standard Unicode character substitutions (not custom font files), so they work when pasted in most apps. Some older devices may render certain symbols as boxes. Sinhala letters and emojis are always preserved untouched.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            lineHeight = 18.sp,
          )
        }
      }

      // Input Card
      Card(
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth().border(1.dp, palette.outlineSubtle, RoundedCornerShape(20.dp)),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          OutlinedTextField(
            value = inputText,
            onValueChange = {
              inputText = it.take(180)
              feedback = null
            },
            label = { Text("Enter English or mixed text") },
            placeholder = { Text("Type text to style…") },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors,
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = SinhalaSafeFamily, lineHeight = 24.sp),
            modifier = Modifier.fillMaxWidth().testTag("stylish_input_field"),
          )

          // Quick samples
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf("Yaka Keyboard", "Hello 2025", "Sri Lanka 🇱🇰", "ආයුබෝවන්", "Yaka සිංහල").forEach { sample ->
              Box(
                modifier =
                  Modifier.clip(RoundedCornerShape(10.dp))
                    .background(palette.surfaceElevated)
                    .border(0.75.dp, palette.outlineSubtle, RoundedCornerShape(10.dp))
                    .clickable {
                      inputText = sample
                      feedback = null
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
              ) {
                Text(
                  text = sample,
                  color = palette.textPrimary,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                  fontFamily = SinhalaSafeFamily,
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = {
                inputText = ""
                feedback = null
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).testTag("stylish_clear_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Clear,
                contentDescription = null,
                tint = palette.textPrimary,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text("Clear", color = palette.textPrimary, fontSize = 12.sp)
            }
            OutlinedButton(
              onClick = {
                selectedStyleId = StylishTextStyle.NORMAL.id
                feedback = "Reset preview selection to Normal."
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).testTag("stylish_reset_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text("Reset Style", color = palette.accent, fontSize = 12.sp)
            }
          }

          // Active selection quick actions
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = {
                onCopyText(selectedPreview.text)
                feedback = "Copied ${selectedPreview.style.displayName} text."
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).testTag("stylish_copy_selected_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text("Copy Selected", color = palette.textPrimary, fontSize = 12.sp)
            }
            OutlinedButton(
              onClick = { onShareText(selectedPreview.text) },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).testTag("stylish_share_selected_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Share,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text("Share", color = palette.textPrimary, fontSize = 12.sp)
            }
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

      // Sinhala typography note when Sinhala characters are detected
      if (hasSinhala) {
        Card(
          colors = CardDefaults.cardColors(containerColor = palette.accentContainer),
          shape = RoundedCornerShape(18.dp),
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
              .testTag("stylish_sinhala_note"),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Rounded.Translate,
              contentDescription = null,
              tint = palette.accent,
              modifier = Modifier.size(20.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(
                text = "Sinhala characters preserved safely",
                style = MaterialTheme.typography.labelLarge,
                color = palette.onAccentContainer,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text =
                  "Unicode has no decorative script/fraktur blocks for Sinhala, so Sinhala letters, pillam, and conjuncts are never altered. Android system keyboards also rely on system OpenType fonts (HarfBuzz / Noto Sans Sinhala) rather than custom external font styles inside other apps.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textPrimary,
                lineHeight = 18.sp,
                fontFamily = SinhalaSafeFamily,
              )
            }
          }
        }
      }

      // Section label
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 4.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = null,
          tint = palette.accent,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "Live Previews (${previews.size} styles)",
          style = MaterialTheme.typography.titleMedium,
          color = palette.textPrimary,
        )
      }

      // Style preview cards
      previews.forEach { item ->
        StylishPreviewCard(
          preview = item,
          selected = item.style.id == selectedStyleId,
          onSelect = { selectedStyleId = item.style.id },
          onCopy = {
            selectedStyleId = item.style.id
            onCopyText(item.text)
            feedback = "Copied ${item.style.displayName} text."
          },
          onShare = {
            selectedStyleId = item.style.id
            onShareText(item.text)
          },
        )
      }

      Spacer(modifier = Modifier.height(14.dp))
    }
  }
}

@Composable
private fun StylishPreviewCard(
  preview: StyledTextPreview,
  selected: Boolean,
  onSelect: () -> Unit,
  onCopy: () -> Unit,
  onShare: () -> Unit,
) {
  val palette = YakaThemeTokens.palette
  Card(
    colors = CardDefaults.cardColors(containerColor = palette.surface),
    shape = RoundedCornerShape(18.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = if (selected) 1.5.dp else 1.dp,
          color = if (selected) palette.accent else palette.outlineSubtle,
          shape = RoundedCornerShape(18.dp),
        )
        .testTag("stylish_card_${preview.style.id}")
        .clickable(onClick = onSelect),
  ) {
    Column(modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = preview.style.displayName,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) palette.accent else palette.textSecondary,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = preview.text,
            color = palette.textPrimary,
            fontSize = 18.sp,
            lineHeight = 27.sp,
            fontFamily = SinhalaSafeFamily,
          )
          Text(
            text = preview.style.description,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textTertiary,
            lineHeight = 16.sp,
          )
        }
        IconButton(
          onClick = onCopy,
          modifier = Modifier.testTag("stylish_copy_${preview.style.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = "Copy ${preview.style.displayName}",
            tint = palette.accent,
            modifier = Modifier.size(19.dp),
          )
        }
        IconButton(
          onClick = onShare,
          modifier = Modifier.testTag("stylish_share_${preview.style.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Share,
            contentDescription = "Share ${preview.style.displayName}",
            tint = palette.textSecondary,
            modifier = Modifier.size(19.dp),
          )
        }
      }
    }
  }
}
