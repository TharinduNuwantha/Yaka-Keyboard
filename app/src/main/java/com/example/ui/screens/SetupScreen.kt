package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ime.ImeSetupStatus
import com.example.settings.KeyboardInputMode
import com.example.settings.KeyboardSettings
import com.example.themes.KeyboardThemeConfig
import com.example.themes.LiveBackgroundMode
import com.example.themes.RgbEffectMode
import com.example.themes.ui.KeyboardLivePreview
import com.example.themes.ui.PreviewLayoutMode
import com.example.ui.theme.SinhalaSafeFamily
import com.example.ui.theme.YakaThemeTokens

@Composable
fun SetupScreen(
  status: ImeSetupStatus,
  settings: KeyboardSettings,
  activeTheme: KeyboardThemeConfig,
  onEnableKeyboard: () -> Unit,
  onSelectDefault: () -> Unit,
  onOpenTest: () -> Unit,
  onOpenThemeStudio: () -> Unit,
  onOpenStylishText: () -> Unit,
  onOpenSettingsSection: (SettingsSection?) -> Unit,
  onOpenPrivacy: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = YakaThemeTokens.palette
  val scrollState = rememberScrollState()
  val previewHero =
    if (LocalInspectionMode.current) painterResource(R.drawable.img_yaka_hero) else null
  val previewLogo =
    if (LocalInspectionMode.current) painterResource(R.drawable.img_launcher_yaka) else null

  val effectiveLayout =
    when (settings.effectiveStartupInputMode) {
      KeyboardInputMode.SINHALA_PHONETIC -> PreviewLayoutMode.PHONETIC
      KeyboardInputMode.SINHALA_WIJESEKARA -> PreviewLayoutMode.WIJESEKARA
      KeyboardInputMode.ENGLISH -> PreviewLayoutMode.ENGLISH
    }

  val dashboardTheme =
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
      t
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 600.dp)
          .verticalScroll(scrollState)
          .padding(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Minimalist Hero Identity Card
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .aspectRatio(16f / 8.8f)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, palette.outlineSubtle, RoundedCornerShape(24.dp))
      ) {
        AsyncImage(
          model = R.drawable.img_yaka_hero,
          contentDescription = stringResource(R.string.cd_hero_banner),
          placeholder = previewHero,
          error = previewHero,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors =
                    listOf(
                      Color(0xFF121114).copy(alpha = 0.25f),
                      Color(0xFF121114).copy(alpha = 0.62f),
                      Color(0xFF121114).copy(alpha = 0.94f),
                    )
                )
              )
        )
        Column(
          modifier = Modifier.fillMaxSize().padding(20.dp),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier =
              Modifier.clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF121114).copy(alpha = 0.8f))
                .border(0.75.dp, Color(0xFFF59E0B).copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Shield,
              contentDescription = null,
              tint = Color(0xFFF59E0B),
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = stringResource(R.string.offline_badge),
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFFFDE68A),
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            AsyncImage(
              model = R.drawable.img_launcher_yaka,
              contentDescription = stringResource(R.string.cd_app_logo),
              placeholder = previewLogo,
              error = previewLogo,
              contentScale = ContentScale.Crop,
              modifier =
                Modifier.size(58.dp)
                  .clip(RoundedCornerShape(16.dp))
                  .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFFF5F3F0),
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "${stringResource(R.string.app_name_sinhala)} • ${stringResource(R.string.app_short_desc)}",
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 22.sp,
                color = Color(0xFFFDE68A),
                fontFamily = SinhalaSafeFamily,
              )
            }
          }
        }
      }

      // Live Active Theme & Layout Personalization Snapshot
      Card(
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth().border(1.dp, palette.outlineSubtle, RoundedCornerShape(20.dp)),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = "Your Yaka setup",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
              )
              Text(
                text = "${activeTheme.name} • ${settings.effectiveStartupInputMode.displayLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                fontFamily = SinhalaSafeFamily,
              )
            }
            Box(
              modifier =
                Modifier.clip(RoundedCornerShape(12.dp))
                  .background(if (status.isReady) palette.successContainer else palette.accentContainer)
                  .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
              Text(
                text = if (status.isReady) "Active" else if (status.isEnabled) "Enabled" else "Setup needed",
                style = MaterialTheme.typography.labelSmall,
                color = if (status.isReady) palette.success else palette.onAccentContainer,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }

          KeyboardLivePreview(
            theme = dashboardTheme,
            backgroundBitmap = null,
            layoutMode = effectiveLayout,
            animateEffects = false,
            compact = false,
          )

          // Real saved settings summary chips
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            StatusPill(
              label = "Size: ${settings.heightPreset.label}",
              modifier = Modifier.weight(1f),
            )
            StatusPill(
              label = if (settings.hapticFeedbackEnabled) "Vibe: ${settings.vibrationIntensity.label}" else "Vibe: Off",
              modifier = Modifier.weight(1f),
            )
            StatusPill(
              label = if (settings.keypressSoundEnabled) "Sound: On" else "Sound: Off",
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            StatusPill(
              label = if (settings.showNumberRow) "Numbers: On" else "Numbers: Off",
              modifier = Modifier.weight(1f),
            )
            StatusPill(
              label = if (settings.rememberLastLayout) "Last layout: On" else "Last layout: Off",
              modifier = Modifier.weight(1f),
            )
            StatusPill(
              label = if (settings.highContrastMode || settings.largeKeyLabels) "A11y: Custom" else "A11y: Standard",
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Personalization Quick Actions (8 genuine destinations)
      Text(
        text = "Personalize & tools",
        style = MaterialTheme.typography.titleMedium,
        color = palette.textPrimary,
        modifier = Modifier.padding(top = 2.dp),
      )

      val quickActions =
        listOf(
          DashboardAction(Icons.Rounded.Palette, "Theme Studio", activeTheme.name, "dash_themes", onOpenThemeStudio),
          DashboardAction(Icons.Rounded.TextFields, "Stylish Text", "16 Unicode styles", "dash_stylish", onOpenStylishText),
          DashboardAction(Icons.Rounded.Settings, "Keyboard Settings", "All controls", "dash_settings") {
            onOpenSettingsSection(null)
          },
          DashboardAction(Icons.Rounded.Language, "Language & Layout", settings.defaultInputMode.shortLabel, "dash_language") {
            onOpenSettingsSection(SettingsSection.LANGUAGE)
          },
          DashboardAction(Icons.Rounded.Tune, "Key Customization", "Rows & feedback", "dash_keys") {
            onOpenSettingsSection(SettingsSection.BEHAVIOR)
          },
          DashboardAction(Icons.Rounded.Height, "Keyboard Height", settings.heightPreset.label, "dash_height") {
            onOpenSettingsSection(SettingsSection.SIZE)
          },
          DashboardAction(Icons.Rounded.AccessibilityNew, "Accessibility", "Contrast & size", "dash_accessibility") {
            onOpenSettingsSection(SettingsSection.ACCESSIBILITY)
          },
          DashboardAction(Icons.Rounded.Shield, "Privacy Center", "Permissions & data", "dash_privacy", onOpenPrivacy),
        )

      quickActions.chunked(2).forEach { pair ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          pair.forEach { item ->
            QuickActionTile(action = item, modifier = Modifier.weight(1f))
          }
        }
      }

      Text(
        text = stringResource(R.string.setup_intro_note),
        style = MaterialTheme.typography.bodyMedium,
        color = palette.textSecondary,
        lineHeight = 21.sp,
        modifier = Modifier.padding(top = 4.dp),
      )

      // Live System Activation Progress Card
      val animatedProgress by animateFloatAsState(
        targetValue = status.completedSteps / 2f,
        label = "setup_progress",
      )
      val badgeBg by animateColorAsState(
        targetValue = if (status.isReady) palette.successContainer else palette.accentContainer,
        label = "badge_bg",
      )
      val badgeFg by animateColorAsState(
        targetValue = if (status.isReady) palette.success else palette.onAccentContainer,
        label = "badge_fg",
      )

      Card(
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth().border(1.dp, palette.outlineSubtle, RoundedCornerShape(20.dp)),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${stringResource(R.string.setup_progress_label)} (${status.completedSteps}/2)",
              style = MaterialTheme.typography.titleMedium,
              color = palette.textPrimary,
            )
            Box(
              modifier =
                Modifier.clip(RoundedCornerShape(14.dp))
                  .background(badgeBg)
                  .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
              Text(
                text =
                  when {
                    status.isReady -> stringResource(R.string.setup_status_active)
                    status.isEnabled -> stringResource(R.string.setup_status_enabled)
                    else -> stringResource(R.string.setup_status_not_enabled)
                  },
                style = MaterialTheme.typography.labelSmall,
                color = badgeFg,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
          LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
            color = if (status.isReady) palette.success else palette.accent,
            trackColor = palette.surfaceElevated,
            strokeCap = StrokeCap.Round,
          )
        }
      }

      // Step 1: Enable Yaka Keyboard
      SetupStepCard(
        stepNumber = 1,
        icon = Icons.Rounded.Settings,
        title = stringResource(R.string.step_enable_title),
        description = stringResource(R.string.step_enable_desc),
        ctaLabel = stringResource(R.string.step_enable_cta),
        doneLabel = stringResource(R.string.step_enable_done),
        isCompleted = status.isEnabled,
        isPrimaryAction = !status.isEnabled,
        trailingArrow = false,
        testTag = "enable_keyboard_button",
        onClick = onEnableKeyboard,
      )

      // Step 2: Select Yaka Keyboard as the default
      SetupStepCard(
        stepNumber = 2,
        icon = Icons.Rounded.SwapHoriz,
        title = stringResource(R.string.step_select_title),
        description = stringResource(R.string.step_select_desc),
        ctaLabel = stringResource(R.string.step_select_cta),
        doneLabel = stringResource(R.string.step_select_done),
        isCompleted = status.isSelectedDefault,
        isPrimaryAction = status.isEnabled && !status.isSelectedDefault,
        trailingArrow = false,
        testTag = "select_keyboard_button",
        onClick = onSelectDefault,
      )

      // Step 3: Test Sinhala and English typing
      SetupStepCard(
        stepNumber = 3,
        icon = Icons.Rounded.Keyboard,
        title = stringResource(R.string.step_test_title),
        description = stringResource(R.string.step_test_desc),
        ctaLabel = stringResource(R.string.setup_test_cta),
        doneLabel = stringResource(R.string.setup_test_cta),
        isCompleted = false,
        isPrimaryAction = status.isReady,
        trailingArrow = true,
        testTag = "open_test_screen_button",
        onClick = onOpenTest,
      )

      // Singlish Preview Showcase
      SinglishShowcaseCard(onTryNow = onOpenTest)

      Text(
        text = "${stringResource(R.string.version_label)} • ${stringResource(R.string.app_category)}",
        style = MaterialTheme.typography.labelSmall,
        color = palette.textTertiary,
        modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp),
      )

      Spacer(modifier = Modifier.height(10.dp))
    }
  }
}

private data class DashboardAction(
  val icon: ImageVector,
  val title: String,
  val subtitle: String,
  val testTag: String,
  val onClick: () -> Unit,
)

@Composable
private fun QuickActionTile(action: DashboardAction, modifier: Modifier = Modifier) {
  val palette = YakaThemeTokens.palette
  Row(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(palette.surface)
        .border(1.dp, palette.outlineSubtle, RoundedCornerShape(16.dp))
        .testTag(action.testTag)
        .clickable(onClick = action.onClick)
        .padding(horizontal = 12.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(
      modifier =
        Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(palette.accentContainer),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = action.icon,
        contentDescription = null,
        tint = palette.accent,
        modifier = Modifier.size(19.dp),
      )
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = action.title,
        color = palette.textPrimary,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = action.subtitle,
        color = palette.textSecondary,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        fontFamily = SinhalaSafeFamily,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun StatusPill(label: String, modifier: Modifier = Modifier) {
  val palette = YakaThemeTokens.palette
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(10.dp))
        .background(palette.surfaceElevated)
        .padding(horizontal = 8.dp, vertical = 6.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      color = palette.textSecondary,
      fontSize = 11.sp,
      fontWeight = FontWeight.Medium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun SetupStepCard(
  stepNumber: Int,
  icon: ImageVector,
  title: String,
  description: String,
  ctaLabel: String,
  doneLabel: String,
  isCompleted: Boolean,
  isPrimaryAction: Boolean,
  trailingArrow: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  val palette = YakaThemeTokens.palette
  Card(
    colors = CardDefaults.cardColors(containerColor = palette.surface),
    shape = RoundedCornerShape(20.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = 1.dp,
          color =
            when {
              isCompleted -> palette.success.copy(alpha = 0.5f)
              isPrimaryAction -> palette.accent.copy(alpha = 0.65f)
              else -> palette.outlineSubtle
            },
          shape = RoundedCornerShape(20.dp),
        ),
  ) {
    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
      Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
          modifier =
            Modifier.size(40.dp)
              .clip(CircleShape)
              .background(
                when {
                  isCompleted -> palette.successContainer
                  isPrimaryAction -> palette.accentContainer
                  else -> palette.surfaceElevated
                }
              ),
          contentAlignment = Alignment.Center,
        ) {
          if (isCompleted) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = doneLabel,
              tint = palette.success,
              modifier = Modifier.size(22.dp),
            )
          } else {
            Text(
              text = stepNumber.toString(),
              color = if (isPrimaryAction) palette.accent else palette.textSecondary,
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
            )
          }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary,
            fontFamily = SinhalaSafeFamily,
          )
          Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            lineHeight = 20.sp,
          )
        }
      }

      if (isCompleted) {
        OutlinedButton(
          onClick = onClick,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag(testTag),
        ) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = palette.success,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = doneLabel, color = palette.success)
        }
      } else if (isPrimaryAction) {
        Button(
          onClick = onClick,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = palette.accent,
              contentColor = palette.onAccent,
            ),
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(vertical = 13.dp, horizontal = 18.dp),
          modifier = Modifier.fillMaxWidth().testTag(testTag),
        ) {
          Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = ctaLabel, style = MaterialTheme.typography.labelLarge)
          if (trailingArrow) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      } else {
        OutlinedButton(
          onClick = onClick,
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(vertical = 13.dp, horizontal = 18.dp),
          modifier = Modifier.fillMaxWidth().testTag(testTag),
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.textPrimary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = ctaLabel, color = palette.textPrimary)
          if (trailingArrow) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              tint = palette.textPrimary,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SinglishShowcaseCard(onTryNow: () -> Unit) {
  val palette = YakaThemeTokens.palette
  val samples =
    listOf(
      "mama" to "මම",
      "amma" to "අම්මා",
      "kohomada" to "කොහොමද",
      "ayubowan" to "ආයුබෝවන්",
    )
  Card(
    colors = CardDefaults.cardColors(containerColor = palette.surface),
    shape = RoundedCornerShape(20.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, palette.outlineSubtle, RoundedCornerShape(20.dp))
        .clickable(onClick = onTryNow),
  ) {
    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Text(
        text = "Offline Singlish preview",
        style = MaterialTheme.typography.titleMedium,
        color = palette.textPrimary,
      )
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        samples.chunked(2).forEach { pair ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            pair.forEach { (roman, sinhala) ->
              Row(
                modifier =
                  Modifier.weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surfaceElevated)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(text = roman, color = palette.textSecondary, fontSize = 13.sp)
                Text(
                  text = sinhala,
                  color = palette.onAccentContainer,
                  fontSize = 15.sp,
                  lineHeight = 22.sp,
                  fontWeight = FontWeight.SemiBold,
                  fontFamily = SinhalaSafeFamily,
                )
              }
            }
          }
        }
      }
    }
  }
}
