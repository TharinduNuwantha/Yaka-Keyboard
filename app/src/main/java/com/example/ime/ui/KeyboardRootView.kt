package com.example.ime.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ime.InputFieldMode
import com.example.ime.KeyboardLayout
import com.example.ime.KeyboardUiState
import com.example.ime.ShiftState
import com.example.settings.KeyboardLanguage
import com.example.ui.theme.AkuraAmber
import com.example.ui.theme.AkuraAmberMuted
import com.example.ui.theme.AkuraAmberOnContainer
import com.example.ui.theme.AkuraObsidian
import com.example.ui.theme.AkuraTextPrimary
import com.example.ui.theme.AkuraTextSecondary
import com.example.ui.theme.KeyCapBorder
import com.example.ui.theme.KeyCapFunction
import com.example.ui.theme.KeyCapNormal
import com.example.ui.theme.KeySpacebarBg
import com.example.ui.theme.KeySurfaceBg
import com.example.ui.theme.SinhalaSafeFamily

@Composable
fun KeyboardRootView(
  state: KeyboardUiState,
  onCharacter: (String) -> Unit,
  onPunctuation: (String) -> Unit,
  onShortcut: (String) -> Unit,
  onSpace: () -> Unit,
  onBackspace: () -> Unit,
  onEnter: () -> Unit,
  onShiftTap: () -> Unit,
  onShiftLongPress: () -> Unit,
  onToggleLanguage: () -> Unit,
  onSelectSuggestion: (String) -> Unit,
  onSetLayout: (KeyboardLayout) -> Unit,
  onSelectEmojiCategory: (Int) -> Unit,
  onEmojiSelected: (String) -> Unit,
  onSwitchIme: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth().background(KeySurfaceBg).navigationBarsPadding(),
  ) {
    if (state.fieldMode == InputFieldMode.NUMBER || state.fieldMode == InputFieldMode.PHONE) {
      NumericPadLayout(
        isPhone = state.fieldMode == InputFieldMode.PHONE,
        enterAction = state.enterAction,
        onCharacter = onCharacter,
        onBackspace = onBackspace,
        onEnter = onEnter,
      )
    } else {
      SuggestionStrip(
        state = state,
        onSelectSuggestion = onSelectSuggestion,
        onToggleLanguage = onToggleLanguage,
        onShortcut = onShortcut,
      )

      when (state.layout) {
        KeyboardLayout.LETTERS ->
          LettersLayout(
            state = state,
            onCharacter = onCharacter,
            onPunctuation = onPunctuation,
            onSpace = onSpace,
            onBackspace = onBackspace,
            onEnter = onEnter,
            onShiftTap = onShiftTap,
            onShiftLongPress = onShiftLongPress,
            onOpenSymbols = { onSetLayout(KeyboardLayout.SYMBOLS_1) },
            onOpenEmoji = { onSetLayout(KeyboardLayout.EMOJI) },
            onSwitchIme = onSwitchIme,
          )
        KeyboardLayout.SYMBOLS_1 ->
          SymbolsLayout(
            state = state,
            row1 = KeyboardData.symbols1Row1,
            row2 = KeyboardData.symbols1Row2,
            row3 = KeyboardData.symbols1Row3,
            altToggleLabel = "=\\<",
            onAltToggle = { onSetLayout(KeyboardLayout.SYMBOLS_2) },
            onOpenLetters = { onSetLayout(KeyboardLayout.LETTERS) },
            onCharacter = onCharacter,
            onPunctuation = onPunctuation,
            onSpace = onSpace,
            onBackspace = onBackspace,
            onEnter = onEnter,
            onSwitchIme = onSwitchIme,
          )
        KeyboardLayout.SYMBOLS_2 ->
          SymbolsLayout(
            state = state,
            row1 = KeyboardData.symbols2Row1,
            row2 = KeyboardData.symbols2Row2,
            row3 = KeyboardData.symbols2Row3,
            altToggleLabel = "?123",
            onAltToggle = { onSetLayout(KeyboardLayout.SYMBOLS_1) },
            onOpenLetters = { onSetLayout(KeyboardLayout.LETTERS) },
            onCharacter = onCharacter,
            onPunctuation = onPunctuation,
            onSpace = onSpace,
            onBackspace = onBackspace,
            onEnter = onEnter,
            onSwitchIme = onSwitchIme,
          )
        KeyboardLayout.EMOJI ->
          EmojiPickerLayout(
            state = state,
            onSelectCategory = onSelectEmojiCategory,
            onEmojiSelected = onEmojiSelected,
            onBackToLetters = { onSetLayout(KeyboardLayout.LETTERS) },
            onBackspace = onBackspace,
          )
      }
    }
  }
}

@Composable
private fun LettersLayout(
  state: KeyboardUiState,
  onCharacter: (String) -> Unit,
  onPunctuation: (String) -> Unit,
  onSpace: () -> Unit,
  onBackspace: () -> Unit,
  onEnter: () -> Unit,
  onShiftTap: () -> Unit,
  onShiftLongPress: () -> Unit,
  onOpenSymbols: () -> Unit,
  onOpenEmoji: () -> Unit,
  onSwitchIme: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(7.dp),
  ) {
    // Row 1
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      KeyboardData.letterRow1.forEachIndexed { idx, letter ->
        val display = if (state.isUppercase) letter.uppercase() else letter
        KeyCap(
          label = display,
          subtitle = ((idx + 1) % 10).toString(),
          onClick = { onCharacter(letter) },
          modifier = Modifier.weight(1f),
          height = 48.dp,
          testTag = "key_$letter",
        )
      }
    }

    // Row 2
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      KeyboardData.letterRow2.forEach { letter ->
        val display = if (state.isUppercase) letter.uppercase() else letter
        KeyCap(
          label = display,
          onClick = { onCharacter(letter) },
          modifier = Modifier.weight(1f),
          height = 48.dp,
          testTag = "key_$letter",
        )
      }
    }

    // Row 3: Shift + Z..M + Backspace
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      val shiftBg =
        when (state.shiftState) {
          ShiftState.OFF -> KeyCapFunction
          ShiftState.SHIFTED -> AkuraAmberMuted
          ShiftState.CAPS_LOCK -> AkuraAmber
        }
      val shiftTint =
        when (state.shiftState) {
          ShiftState.OFF -> AkuraTextPrimary
          ShiftState.SHIFTED -> AkuraAmber
          ShiftState.CAPS_LOCK -> AkuraObsidian
        }
      IconKeyCap(
        icon =
          if (state.shiftState == ShiftState.CAPS_LOCK) Icons.Rounded.Upload
          else Icons.Rounded.KeyboardArrowUp,
        contentDescription = stringResource(R.string.cd_shift),
        onClick = onShiftTap,
        onLongClick = onShiftLongPress,
        modifier = Modifier.weight(1.45f),
        backgroundColor = shiftBg,
        iconTint = shiftTint,
        borderColor = if (state.shiftState != ShiftState.OFF) AkuraAmber else KeyCapBorder,
        height = 48.dp,
        iconSize = 23.dp,
        testTag = "key_shift",
      )

      KeyboardData.letterRow3.forEach { letter ->
        val display = if (state.isUppercase) letter.uppercase() else letter
        KeyCap(
          label = display,
          onClick = { onCharacter(letter) },
          modifier = Modifier.weight(1f),
          height = 48.dp,
          testTag = "key_$letter",
        )
      }

      IconKeyCap(
        icon = Icons.AutoMirrored.Rounded.Backspace,
        contentDescription = stringResource(R.string.cd_backspace),
        onClick = onBackspace,
        modifier = Modifier.weight(1.45f),
        height = 48.dp,
        testTag = "key_backspace",
      )
    }

    // Row 4: ?123, Comma, Emoji/Globe, Spacebar, Period, Enter
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      KeyCap(
        label = "?123",
        onClick = onOpenSymbols,
        modifier = Modifier.weight(1.35f),
        backgroundColor = KeyCapFunction,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        height = 48.dp,
        testTag = "key_symbols",
      )

      KeyCap(
        label = if (state.fieldMode == InputFieldMode.EMAIL) "@" else ",",
        onClick = {
          if (state.fieldMode == InputFieldMode.EMAIL) onPunctuation("@") else onPunctuation(",")
        },
        modifier = Modifier.weight(0.95f),
        backgroundColor = KeyCapFunction,
        fontSize = 18.sp,
        height = 48.dp,
      )

      if (state.hasNextInputMethod) {
        IconKeyCap(
          icon = Icons.Rounded.Language,
          contentDescription = stringResource(R.string.cd_next_keyboard),
          onClick = onSwitchIme,
          modifier = Modifier.weight(0.95f),
          height = 48.dp,
          iconSize = 19.dp,
        )
      }

      IconKeyCap(
        icon = Icons.Rounded.SentimentSatisfiedAlt,
        contentDescription = stringResource(R.string.cd_emoji),
        onClick = onOpenEmoji,
        modifier = Modifier.weight(0.95f),
        height = 48.dp,
        iconSize = 20.dp,
        testTag = "key_emoji",
      )

      KeyCap(
        label =
          when {
            state.isTransliterationActive -> "සිංහල"
            state.language == KeyboardLanguage.ENGLISH -> "English"
            else -> "English"
          },
        onClick = onSpace,
        modifier = Modifier.weight(if (state.hasNextInputMethod) 3.1f else 4.05f),
        backgroundColor = KeySpacebarBg,
        textColor = if (state.isTransliterationActive) AkuraAmberOnContainer else AkuraTextSecondary,
        borderColor = if (state.isTransliterationActive) AkuraAmber.copy(alpha = 0.45f) else KeyCapBorder,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        height = 48.dp,
        testTag = "key_space",
        accessibilityLabel = "Space",
      )

      KeyCap(
        label = ".",
        onClick = { onPunctuation(".") },
        modifier = Modifier.weight(0.95f),
        backgroundColor = KeyCapFunction,
        fontSize = 20.sp,
        height = 48.dp,
        testTag = "key_period",
      )

      EnterKeyCap(
        enterAction = state.enterAction,
        onClick = onEnter,
        modifier = Modifier.weight(1.4f),
        height = 48.dp,
      )
    }
  }
}

@Composable
private fun SymbolsLayout(
  state: KeyboardUiState,
  row1: List<String>,
  row2: List<String>,
  row3: List<String>,
  altToggleLabel: String,
  onAltToggle: () -> Unit,
  onOpenLetters: () -> Unit,
  onCharacter: (String) -> Unit,
  onPunctuation: (String) -> Unit,
  onSpace: () -> Unit,
  onBackspace: () -> Unit,
  onEnter: () -> Unit,
  onSwitchIme: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(7.dp),
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      row1.forEach { sym ->
        KeyCap(
          label = sym,
          onClick = { onCharacter(sym) },
          modifier = Modifier.weight(1f),
          height = 48.dp,
          fontSize = 18.sp,
        )
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      row2.forEach { sym ->
        KeyCap(
          label = sym,
          onClick = { onCharacter(sym) },
          modifier = Modifier.weight(1f),
          height = 48.dp,
          fontSize = 18.sp,
        )
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      KeyCap(
        label = altToggleLabel,
        onClick = onAltToggle,
        modifier = Modifier.weight(1.45f),
        backgroundColor = KeyCapFunction,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        height = 48.dp,
      )
      row3.forEach { sym ->
        KeyCap(
          label = sym,
          onClick = { onCharacter(sym) },
          modifier = Modifier.weight(1f),
          height = 48.dp,
          fontSize = 18.sp,
        )
      }
      IconKeyCap(
        icon = Icons.AutoMirrored.Rounded.Backspace,
        contentDescription = stringResource(R.string.cd_backspace),
        onClick = onBackspace,
        modifier = Modifier.weight(1.45f),
        height = 48.dp,
      )
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      KeyCap(
        label = if (state.language == KeyboardLanguage.SINHALA) "සිං" else "ABC",
        onClick = onOpenLetters,
        modifier = Modifier.weight(1.45f),
        backgroundColor = AkuraAmberMuted,
        textColor = AkuraAmberOnContainer,
        borderColor = AkuraAmber.copy(alpha = 0.5f),
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        height = 48.dp,
      )
      KeyCap(
        label = ",",
        onClick = { onPunctuation(",") },
        modifier = Modifier.weight(1f),
        backgroundColor = KeyCapFunction,
        fontSize = 18.sp,
        height = 48.dp,
      )
      if (state.hasNextInputMethod) {
        IconKeyCap(
          icon = Icons.Rounded.Language,
          contentDescription = stringResource(R.string.cd_next_keyboard),
          onClick = onSwitchIme,
          modifier = Modifier.weight(1f),
          height = 48.dp,
          iconSize = 19.dp,
        )
      }
      IconKeyCap(
        icon = Icons.Rounded.SpaceBar,
        contentDescription = "Space",
        onClick = onSpace,
        modifier = Modifier.weight(if (state.hasNextInputMethod) 3.4f else 4.4f),
        backgroundColor = KeySpacebarBg,
        iconTint = AkuraTextSecondary,
        height = 48.dp,
      )
      KeyCap(
        label = ".",
        onClick = { onPunctuation(".") },
        modifier = Modifier.weight(1f),
        backgroundColor = KeyCapFunction,
        fontSize = 20.sp,
        height = 48.dp,
      )
      EnterKeyCap(
        enterAction = state.enterAction,
        onClick = onEnter,
        modifier = Modifier.weight(1.45f),
        height = 48.dp,
      )
    }
  }
}

@Composable
private fun NumericPadLayout(
  isPhone: Boolean,
  enterAction: com.example.ime.EnterAction,
  onCharacter: (String) -> Unit,
  onBackspace: () -> Unit,
  onEnter: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      listOf("1", "2", "3").forEach { d ->
        KeyCap(label = d, onClick = { onCharacter(d) }, modifier = Modifier.weight(1f), height = 52.dp, fontSize = 22.sp)
      }
      KeyCap(
        label = if (isPhone) "+" else "-",
        onClick = { onCharacter(if (isPhone) "+" else "-") },
        modifier = Modifier.weight(0.8f),
        backgroundColor = KeyCapFunction,
        height = 52.dp,
      )
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      listOf("4", "5", "6").forEach { d ->
        KeyCap(label = d, onClick = { onCharacter(d) }, modifier = Modifier.weight(1f), height = 52.dp, fontSize = 22.sp)
      }
      KeyCap(
        label = if (isPhone) "*" else ",",
        onClick = { onCharacter(if (isPhone) "*" else ",") },
        modifier = Modifier.weight(0.8f),
        backgroundColor = KeyCapFunction,
        height = 52.dp,
      )
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      listOf("7", "8", "9").forEach { d ->
        KeyCap(label = d, onClick = { onCharacter(d) }, modifier = Modifier.weight(1f), height = 52.dp, fontSize = 22.sp)
      }
      IconKeyCap(
        icon = Icons.AutoMirrored.Rounded.Backspace,
        contentDescription = stringResource(R.string.cd_backspace),
        onClick = onBackspace,
        modifier = Modifier.weight(0.8f),
        height = 52.dp,
      )
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      KeyCap(
        label = if (isPhone) "#" else ".",
        onClick = { onCharacter(if (isPhone) "#" else ".") },
        modifier = Modifier.weight(1f),
        backgroundColor = KeyCapFunction,
        height = 52.dp,
      )
      KeyCap(label = "0", onClick = { onCharacter("0") }, modifier = Modifier.weight(1f), height = 52.dp, fontSize = 22.sp)
      KeyCap(
        label = "␣",
        onClick = { onCharacter(" ") },
        modifier = Modifier.weight(1f),
        backgroundColor = KeyCapFunction,
        height = 52.dp,
      )
      EnterKeyCap(enterAction = enterAction, onClick = onEnter, modifier = Modifier.weight(0.8f), height = 52.dp)
    }
  }
}

@Composable
private fun EmojiPickerLayout(
  state: KeyboardUiState,
  onSelectCategory: (Int) -> Unit,
  onEmojiSelected: (String) -> Unit,
  onBackToLetters: () -> Unit,
  onBackspace: () -> Unit,
) {
  val category = KeyboardData.emojiCategories.getOrElse(state.emojiCategoryIndex) {
    KeyboardData.emojiCategories.first()
  }

  Column(modifier = Modifier.fillMaxWidth().height(220.dp).padding(horizontal = 6.dp, vertical = 4.dp)) {
    // Category tabs
    Row(
      modifier = Modifier.fillMaxWidth().height(42.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      KeyboardData.emojiCategories.forEachIndexed { index, cat ->
        val selected = index == state.emojiCategoryIndex
        Box(
          modifier =
            Modifier.weight(1f)
              .height(38.dp)
              .padding(horizontal = 2.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(if (selected) AkuraAmberMuted else Color.Transparent)
              .clickable { onSelectCategory(index) },
          contentAlignment = Alignment.Center,
        ) {
          Text(text = cat.icon, fontSize = 18.sp)
        }
      }
    }

    LazyVerticalGrid(
      columns = GridCells.Fixed(8),
      modifier = Modifier.fillMaxWidth().weight(1f),
      contentPadding = PaddingValues(vertical = 4.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      items(category.emojis) { emoji ->
        Box(
          modifier =
            Modifier.height(42.dp)
              .clip(RoundedCornerShape(8.dp))
              .clickable { onEmojiSelected(emoji) },
          contentAlignment = Alignment.Center,
        ) {
          Text(text = emoji, fontSize = 23.sp)
        }
      }
    }

    Spacer(modifier = Modifier.height(4.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(AkuraAmberMuted)
            .clickable(onClick = onBackToLetters)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = if (state.language == KeyboardLanguage.SINHALA) "සිං" else "ABC",
          color = AkuraAmberOnContainer,
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = SinhalaSafeFamily,
        )
      }

      Text(text = category.label, color = AkuraTextSecondary, fontSize = 12.sp)

      Box(
        modifier =
          Modifier.size(width = 64.dp, height = 44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(KeyCapFunction)
            .clickable(onClick = onBackspace),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.Backspace,
          contentDescription = stringResource(R.string.cd_backspace),
          tint = AkuraTextPrimary,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}
