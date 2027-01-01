package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ime.ImeSetupStatus
import com.example.ui.theme.AkuraAmber
import com.example.ui.theme.AkuraAmberMuted
import com.example.ui.theme.AkuraAmberOnContainer
import com.example.ui.theme.AkuraOutline
import com.example.ui.theme.AkuraSurface
import com.example.ui.theme.AkuraSurfaceElevated
import com.example.ui.theme.AkuraTextPrimary
import com.example.ui.theme.AkuraTextSecondary
import com.example.ui.theme.AkuraTextTertiary
import com.example.ui.theme.SinhalaSafeFamily

@Composable
fun TestScreen(
  status: ImeSetupStatus,
  onPickKeyboard: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var normalText by rememberSaveable { mutableStateOf("") }
  var passwordText by rememberSaveable { mutableStateOf("") }
  var passwordVisible by rememberSaveable { mutableStateOf(false) }
  var emailText by rememberSaveable { mutableStateOf("") }
  var urlText by rememberSaveable { mutableStateOf("") }
  var phoneText by rememberSaveable { mutableStateOf("") }

  val singlishExamples =
    listOf(
      "mama" to "මම",
      "amma" to "අම්මා",
      "kohomada" to "කොහොමද",
      "ayubowan" to "ආයුබෝවන්",
      "mage" to "මගේ",
      "suba dawasak" to "සුබ දවසක්",
    )

  val fieldColors =
    OutlinedTextFieldDefaults.colors(
      focusedBorderColor = AkuraAmber,
      unfocusedBorderColor = AkuraOutline,
      focusedContainerColor = AkuraSurface,
      unfocusedContainerColor = AkuraSurface,
      cursorColor = AkuraAmber,
      focusedTextColor = AkuraTextPrimary,
      unfocusedTextColor = AkuraTextPrimary,
      focusedLabelColor = AkuraAmber,
      unfocusedLabelColor = AkuraTextSecondary,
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
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.test_title),
          style = MaterialTheme.typography.headlineMedium,
          color = AkuraTextPrimary,
        )
        TextButton(
          onClick = {
            normalText = ""
            passwordText = ""
            emailText = ""
            urlText = ""
            phoneText = ""
          },
          modifier = Modifier.testTag("test_clear_all_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = null,
            tint = AkuraAmber,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(4.dp))
          Text(text = stringResource(R.string.test_clear), color = AkuraAmber)
        }
      }

      Text(
        text = stringResource(R.string.test_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = AkuraTextSecondary,
      )

      if (!status.isSelectedDefault) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(AkuraAmberMuted)
              .border(1.dp, AkuraAmber.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
              .testTag("test_switch_banner")
              .clickable(onClick = onPickKeyboard)
              .padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.SwapHoriz,
            contentDescription = null,
            tint = AkuraAmber,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = stringResource(R.string.test_banner_not_active),
            style = MaterialTheme.typography.bodyMedium,
            color = AkuraAmberOnContainer,
            fontWeight = FontWeight.Medium,
          )
        }
      }

      // Singlish example helper strip
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.test_examples_title),
          style = MaterialTheme.typography.labelMedium,
          color = AkuraTextSecondary,
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          singlishExamples.forEach { (roman, sinhala) ->
            Column(
              modifier =
                Modifier.clip(RoundedCornerShape(12.dp))
                  .background(AkuraSurfaceElevated)
                  .border(0.5.dp, AkuraOutline, RoundedCornerShape(12.dp))
                  .padding(horizontal = 12.dp, vertical = 8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(text = roman, color = AkuraTextSecondary, fontSize = 11.sp)
              Text(
                text = sinhala,
                color = AkuraAmberOnContainer,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = SinhalaSafeFamily,
              )
            }
          }
        }
      }

      // Normal text field (multi-line, Sinhala & English)
      OutlinedTextField(
        value = normalText,
        onValueChange = { normalText = it },
        label = { Text(stringResource(R.string.test_field_text_label)) },
        placeholder = { Text(stringResource(R.string.test_field_text_hint), color = AkuraTextTertiary) },
        textStyle = TextStyle(fontFamily = SinhalaSafeFamily, fontSize = 17.sp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Default),
        minLines = 3,
        maxLines = 5,
        shape = RoundedCornerShape(16.dp),
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth().testTag("test_text_input"),
      )

      // Password field (disables transliteration)
      OutlinedTextField(
        value = passwordText,
        onValueChange = { passwordText = it },
        label = { Text(stringResource(R.string.test_field_password_label)) },
        placeholder = {
          Text(stringResource(R.string.test_field_password_hint), color = AkuraTextTertiary)
        },
        singleLine = true,
        visualTransformation =
          if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
          IconButton(onClick = { passwordVisible = !passwordVisible }) {
            Icon(
              imageVector =
                if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
              contentDescription = if (passwordVisible) "Hide password" else "Show password",
              tint = AkuraTextSecondary,
            )
          }
        },
        keyboardOptions =
          KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
        shape = RoundedCornerShape(16.dp),
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth().testTag("test_password_input"),
      )

      // Email field
      OutlinedTextField(
        value = emailText,
        onValueChange = { emailText = it },
        label = { Text(stringResource(R.string.test_field_email_label)) },
        placeholder = {
          Text(stringResource(R.string.test_field_email_hint), color = AkuraTextTertiary)
        },
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        shape = RoundedCornerShape(16.dp),
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth().testTag("test_email_input"),
      )

      // URL field
      OutlinedTextField(
        value = urlText,
        onValueChange = { urlText = it },
        label = { Text(stringResource(R.string.test_field_url_label)) },
        placeholder = {
          Text(stringResource(R.string.test_field_url_hint), color = AkuraTextTertiary)
        },
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
        shape = RoundedCornerShape(16.dp),
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth().testTag("test_url_input"),
      )

      // Phone / Number field
      OutlinedTextField(
        value = phoneText,
        onValueChange = { phoneText = it },
        label = { Text(stringResource(R.string.test_field_number_label)) },
        placeholder = {
          Text(stringResource(R.string.test_field_number_hint), color = AkuraTextTertiary)
        },
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
        shape = RoundedCornerShape(16.dp),
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth().testTag("test_phone_input"),
      )

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}
