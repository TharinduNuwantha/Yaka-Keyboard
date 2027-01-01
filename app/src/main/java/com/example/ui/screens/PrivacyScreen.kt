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
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NoAccounts
import androidx.compose.material.icons.rounded.PhonelinkLock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AkuraAmber
import com.example.ui.theme.AkuraAmberMuted
import com.example.ui.theme.AkuraOutlineSubtle
import com.example.ui.theme.AkuraSuccess
import com.example.ui.theme.AkuraSuccessContainer
import com.example.ui.theme.AkuraSurface
import com.example.ui.theme.AkuraTextPrimary
import com.example.ui.theme.AkuraTextSecondary

@Composable
fun PrivacyScreen(
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val commitments =
    listOf(
      Triple(
        Icons.Rounded.WifiOff,
        "No Internet Permission",
        "Akurā does not request the INTERNET permission in its manifest, so it physically cannot send data over the network.",
      ),
      Triple(
        Icons.Rounded.NoAccounts,
        "No Accounts or Registration",
        "Start typing immediately without creating an account, signing in, or sharing personal details.",
      ),
      Triple(
        Icons.Rounded.CloudOff,
        "No Backend or Cloud Sync",
        "Your preferences stay strictly on-device inside Android DataStore. No remote servers or analytics are included.",
      ),
      Triple(
        Icons.Rounded.PhonelinkLock,
        "Zero Keystroke Logging",
        "Typed text is sent directly to the focused app via Android's InputConnection and never recorded, stored, or analyzed.",
      ),
      Triple(
        Icons.Rounded.Lock,
        "Password Field Protection",
        "Transliteration, composing buffers, and suggestions automatically disable inside password fields.",
      ),
      Triple(
        Icons.Rounded.Shield,
        "Offline Sinhala Engine",
        "Every Singlish dictionary lookup and phonetic rule conversion runs locally on your device.",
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
            tint = AkuraTextPrimary,
          )
        }
        Text(
          text = stringResource(R.string.privacy_title),
          style = MaterialTheme.typography.titleLarge,
          color = AkuraTextPrimary,
        )
      }

      Card(
        colors = CardDefaults.cardColors(containerColor = AkuraSuccessContainer),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.dp, AkuraSuccess.copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = stringResource(R.string.privacy_headline),
            style = MaterialTheme.typography.titleMedium,
            color = AkuraSuccess,
          )
          Text(
            text = stringResource(R.string.privacy_body),
            style = MaterialTheme.typography.bodyMedium,
            color = AkuraTextPrimary,
          )
        }
      }

      commitments.forEach { (icon, title, detail) ->
        PrivacyPointCard(icon = icon, title = title, detail = detail)
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun PrivacyPointCard(icon: ImageVector, title: String, detail: String) {
  Card(
    colors = CardDefaults.cardColors(containerColor = AkuraSurface),
    shape = RoundedCornerShape(18.dp),
    modifier =
      Modifier.fillMaxWidth().border(1.dp, AkuraOutlineSubtle, RoundedCornerShape(18.dp)),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(AkuraAmberMuted),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = AkuraAmber,
          modifier = Modifier.size(20.dp),
        )
      }
      Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = AkuraTextPrimary)
        Text(text = detail, style = MaterialTheme.typography.bodyMedium, color = AkuraTextSecondary)
      }
    }
  }
}
