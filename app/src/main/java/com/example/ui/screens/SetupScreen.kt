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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapHoriz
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ime.ImeSetupStatus
import com.example.ui.theme.AkuraAmber
import com.example.ui.theme.AkuraAmberMuted
import com.example.ui.theme.AkuraAmberOnContainer
import com.example.ui.theme.AkuraObsidian
import com.example.ui.theme.AkuraOutlineSubtle
import com.example.ui.theme.AkuraSuccess
import com.example.ui.theme.AkuraSuccessContainer
import com.example.ui.theme.AkuraSurface
import com.example.ui.theme.AkuraSurfaceElevated
import com.example.ui.theme.AkuraTextPrimary
import com.example.ui.theme.AkuraTextSecondary
import com.example.ui.theme.SinhalaSafeFamily

@Composable
fun SetupScreen(
  status: ImeSetupStatus,
  onEnableKeyboard: () -> Unit,
  onSelectDefault: () -> Unit,
  onOpenTest: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  val previewHero =
    if (LocalInspectionMode.current) painterResource(R.drawable.img_welcome_hero) else null
  val previewLogo =
    if (LocalInspectionMode.current) painterResource(R.drawable.img_launcher_akura) else null

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 600.dp)
          .verticalScroll(scrollState)
          .padding(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Hero Banner Card
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .aspectRatio(16f / 9.2f)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, AkuraOutlineSubtle, RoundedCornerShape(24.dp))
      ) {
        AsyncImage(
          model = R.drawable.img_welcome_hero,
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
                      AkuraObsidian.copy(alpha = 0.25f),
                      AkuraObsidian.copy(alpha = 0.72f),
                      AkuraObsidian.copy(alpha = 0.94f),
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
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier =
              Modifier.clip(RoundedCornerShape(20.dp))
                .background(AkuraObsidian.copy(alpha = 0.75f))
                .border(0.5.dp, AkuraAmber.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Shield,
              contentDescription = null,
              tint = AkuraAmber,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = stringResource(R.string.offline_badge),
              style = MaterialTheme.typography.labelSmall,
              color = AkuraAmberOnContainer,
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            AsyncImage(
              model = R.drawable.img_launcher_akura,
              contentDescription = stringResource(R.string.cd_app_logo),
              placeholder = previewLogo,
              error = previewLogo,
              contentScale = ContentScale.Crop,
              modifier =
                Modifier.size(58.dp)
                  .clip(RoundedCornerShape(16.dp))
                  .border(1.dp, AkuraAmber.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = stringResource(R.string.app_name),
                  style = MaterialTheme.typography.headlineMedium,
                  color = AkuraTextPrimary,
                  fontFamily = SinhalaSafeFamily,
                  fontWeight = FontWeight.Bold,
                )
              }
              Text(
                text = "අකුර • ${stringResource(R.string.version_label)}",
                style = MaterialTheme.typography.bodyMedium,
                color = AkuraAmberOnContainer,
                fontFamily = SinhalaSafeFamily,
              )
            }
          }
        }
      }

      Text(
        text = stringResource(R.string.app_tagline),
        style = MaterialTheme.typography.bodyLarge,
        color = AkuraTextSecondary,
      )

      // Setup progress summary
      val animatedProgress by animateFloatAsState(
        targetValue = status.completedSteps / 2f,
        label = "setup_progress",
      )
      val badgeBg by animateColorAsState(
        targetValue = if (status.isReady) AkuraSuccessContainer else AkuraAmberMuted,
        label = "badge_bg",
      )
      val badgeFg by animateColorAsState(
        targetValue = if (status.isReady) AkuraSuccess else AkuraAmberOnContainer,
        label = "badge_fg",
      )

      Card(
        colors = CardDefaults.cardColors(containerColor = AkuraSurface),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth().border(1.dp, AkuraOutlineSubtle, RoundedCornerShape(20.dp)),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${stringResource(R.string.setup_progress_label)} (${status.completedSteps}/2)",
              style = MaterialTheme.typography.titleMedium,
              color = AkuraTextPrimary,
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
            color = if (status.isReady) AkuraSuccess else AkuraAmber,
            trackColor = AkuraSurfaceElevated,
            strokeCap = StrokeCap.Round,
          )
        }
      }

      // Step 1: Enable Keyboard
      SetupStepCard(
        stepNumber = 1,
        icon = Icons.Rounded.Settings,
        title = stringResource(R.string.step_enable_title),
        description = stringResource(R.string.step_enable_desc),
        ctaLabel = stringResource(R.string.step_enable_cta),
        doneLabel = stringResource(R.string.step_enable_done),
        isCompleted = status.isEnabled,
        isPrimaryAction = !status.isEnabled,
        testTag = "enable_keyboard_button",
        onClick = onEnableKeyboard,
      )

      // Step 2: Select Default Keyboard
      SetupStepCard(
        stepNumber = 2,
        icon = Icons.Rounded.SwapHoriz,
        title = stringResource(R.string.step_select_title),
        description = stringResource(R.string.step_select_desc),
        ctaLabel = stringResource(R.string.step_select_cta),
        doneLabel = stringResource(R.string.step_select_done),
        isCompleted = status.isSelectedDefault,
        isPrimaryAction = status.isEnabled && !status.isSelectedDefault,
        testTag = "select_keyboard_button",
        onClick = onSelectDefault,
      )

      // Playground shortcut
      Button(
        onClick = onOpenTest,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = if (status.isReady) AkuraAmber else AkuraSurfaceElevated,
            contentColor = if (status.isReady) AkuraObsidian else AkuraTextPrimary,
          ),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        modifier = Modifier.fillMaxWidth().testTag("open_test_screen_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Keyboard,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = stringResource(R.string.setup_test_cta),
          style = MaterialTheme.typography.labelLarge,
        )
        Spacer(modifier = Modifier.weight(1f))
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
      }

      // Singlish Preview Card
      SinglishShowcaseCard(onTryNow = onOpenTest)

      Spacer(modifier = Modifier.height(12.dp))
    }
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
  testTag: String,
  onClick: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = AkuraSurface),
    shape = RoundedCornerShape(20.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = 1.dp,
          color =
            when {
              isCompleted -> AkuraSuccess.copy(alpha = 0.45f)
              isPrimaryAction -> AkuraAmber.copy(alpha = 0.55f)
              else -> AkuraOutlineSubtle
            },
          shape = RoundedCornerShape(20.dp),
        ),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier =
            Modifier.size(40.dp)
              .clip(CircleShape)
              .background(
                when {
                  isCompleted -> AkuraSuccessContainer
                  isPrimaryAction -> AkuraAmberMuted
                  else -> AkuraSurfaceElevated
                }
              ),
          contentAlignment = Alignment.Center,
        ) {
          if (isCompleted) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = doneLabel,
              tint = AkuraSuccess,
              modifier = Modifier.size(22.dp),
            )
          } else {
            Text(
              text = stepNumber.toString(),
              color = if (isPrimaryAction) AkuraAmber else AkuraTextSecondary,
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
            )
          }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = AkuraTextPrimary,
            fontFamily = SinhalaSafeFamily,
          )
          Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = AkuraTextSecondary,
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
            tint = AkuraSuccess,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = doneLabel, color = AkuraSuccess)
        }
      } else if (isPrimaryAction) {
        Button(
          onClick = onClick,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = AkuraAmber,
              contentColor = AkuraObsidian,
            ),
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(vertical = 13.dp),
          modifier = Modifier.fillMaxWidth().testTag(testTag),
        ) {
          Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = ctaLabel, style = MaterialTheme.typography.labelLarge)
        }
      } else {
        OutlinedButton(
          onClick = onClick,
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(vertical = 13.dp),
          modifier = Modifier.fillMaxWidth().testTag(testTag),
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AkuraTextPrimary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = ctaLabel, color = AkuraTextPrimary)
        }
      }
    }
  }
}

@Composable
private fun SinglishShowcaseCard(onTryNow: () -> Unit) {
  val samples =
    listOf(
      "mama" to "මම",
      "amma" to "අම්මා",
      "kohomada" to "කොහොමද",
      "ayubowan" to "ආයුබෝවන්",
    )
  Card(
    colors = CardDefaults.cardColors(containerColor = AkuraSurface),
    shape = RoundedCornerShape(20.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, AkuraOutlineSubtle, RoundedCornerShape(20.dp))
        .clickable(onClick = onTryNow),
  ) {
    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Text(
        text = "Instant offline Singlish",
        style = MaterialTheme.typography.titleMedium,
        color = AkuraTextPrimary,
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
                    .background(AkuraSurfaceElevated)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(text = roman, color = AkuraTextSecondary, fontSize = 13.sp)
                Text(
                  text = sinhala,
                  color = AkuraAmberOnContainer,
                  fontSize = 15.sp,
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
