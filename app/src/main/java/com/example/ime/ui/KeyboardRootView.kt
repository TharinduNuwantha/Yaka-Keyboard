package com.example.ime.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ime.EnterAction
import com.example.ime.InputFieldMode
import com.example.ime.KeyboardLayout
import com.example.ime.KeyboardUiState
import com.example.ime.ShiftState
import com.example.settings.KeyboardLanguage
import com.example.ui.theme.SinhalaSafeFamily
import com.example.ui.theme.YakaThemeTokens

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
  onHideKeyboard: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = YakaThemeTokens.palette

  BoxWithConstraints(
    modifier = modifier.fillMaxWidth().background(palette.keySurfaceBg).navigationBarsPadding(),
    contentAlignment = Alignment.BottomCenter,
  ) {
    val keyHeight: Dp =
      when {
        maxWidth < 340.dp -> 46.dp
        maxWidth >= 600.dp -> 52.dp
        else -> 50.dp
      }
    val rowGap: Dp = if (maxWidth < 340.dp) 6.dp else 8.dp
    val keyGap: Dp = if (maxWidth < 340.dp) 4.dp else 5.dp

    Column(modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp)) {
      if (state.isNumericPad) {
        if (state.isSecureField) {
          SuggestionStrip(
            state = state,
            onSelectSuggestion = onSelectSuggestion,
            onToggleLanguage = onToggleLanguage,
            onShortcut = onShortcut,
            onHideKeyboard = onHideKeyboard,
          )
        } else {
          Box(modifier = Modifier.fillMaxWidth().height(0.75.dp).background(palette.keyDivider))
        }
        NumericPadLayout(
          isPhone = state.fieldMode == InputFieldMode.PHONE,
          isPin = state.fieldMode == InputFieldMode.NUMBER_PASSWORD,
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
          onHideKeyboard = onHideKeyboard,
        )

        when (state.layout) {
          KeyboardLayout.LETTERS ->
            LettersLayout(
              state = state,
              keyHeight = keyHeight,
              rowGap = rowGap,
              keyGap = keyGap,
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
              keyHeight = keyHeight,
              rowGap = rowGap,
              keyGap = keyGap,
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
              keyHeight = keyHeight,
              rowGap = rowGap,
              keyGap = keyGap,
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
}

@Composable
private fun LettersLayout(
  state: KeyboardUiState,
  keyHeight: Dp,
  rowGap: Dp,
  keyGap: Dp,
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
  val palette = YakaThemeTokens.palette

  Column(
    modifier = Modifier.fillMaxWidth().padding(start = 5.dp, end = 5.dp, top = 8.dp, bottom = 10.dp),
    verticalArrangement = Arrangement.spacedBy(rowGap),
  ) {
    // Row 1
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
      KeyboardData.letterRow1.forEachIndexed { idx, letter ->
        val display = if (state.isUppercase) letter.uppercase() else letter
        KeyCap(
          label = display,
          subtitle = ((idx + 1) % 10).toString(),
          onClick = { onCharacter(letter) },
          modifier = Modifier.weight(1f),
          height = keyHeight,
          testTag = "key_$letter",
        )
      }
    }

    // Row 2
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(keyGap),
    ) {
      KeyboardData.letterRow2.forEach { letter ->
        val display = if (state.isUppercase) letter.uppercase() else letter
        KeyCap(
          label = display,
          onClick = { onCharacter(letter) },
          modifier = Modifier.weight(1f),
          height = keyHeight,
          testTag = "key_$letter",
        )
      }
    }

    // Row 3: Shift + Z..M + Repeatable Backspace
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
      val shiftBg =
        when (state.shiftState) {
          ShiftState.OFF -> palette.keyCapFunction
          ShiftState.SHIFTED -> palette.accentContainer
          ShiftState.CAPS_LOCK -> palette.accent
        }
      val shiftTint =
        when (state.shiftState) {
          ShiftState.OFF -> palette.textPrimary
          ShiftState.SHIFTED -> palette.accent
          ShiftState.CAPS_LOCK -> palette.onAccent
        }
      val shiftLip =
        when (state.shiftState) {
          ShiftState.OFF -> palette.keyCapLipFunction
          ShiftState.SHIFTED -> palette.keyCapLipAccent.copy(alpha = 0.55f)
          ShiftState.CAPS_LOCK -> palette.keyCapLipAccent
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
        lipColor = shiftLip,
        iconTint = shiftTint,
        borderColor = if (state.shiftState != ShiftState.OFF) palette.accent else palette.keyCapBorder,
        height = keyHeight,
        iconSize = 23.dp,
        showActiveDot = state.shiftState == ShiftState.CAPS_LOCK,
        activeDotColor = palette.onAccent,
        testTag = "key_shift",
      )

      KeyboardData.letterRow3.forEach { letter ->
        val display = if (state.isUppercase) letter.uppercase() else letter
        KeyCap(
          label = display,
          onClick = { onCharacter(letter) },
          modifier = Modifier.weight(1f),
          height = keyHeight,
          testTag = "key_$letter",
        )
      }

      RepeatableIconKeyCap(
        icon = Icons.AutoMirrored.Rounded.Backspace,
        contentDescription = stringResource(R.string.cd_backspace),
        onTrigger = onBackspace,
        modifier = Modifier.weight(1.45f),
        height = keyHeight,
        testTag = "key_backspace",
      )
    }

    // Row 4: ?123, Comma/@, Globe (if another IME enabled), Emoji, Spacebar, Period, Enter
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(keyGap),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      KeyCap(
        label = "?123",
        onClick = onOpenSymbols,
        modifier = Modifier.weight(1.38f),
        backgroundColor = palette.keyCapFunction,
        lipColor = palette.keyCapLipFunction,
        height = keyHeight,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        testTag = "key_symbols",
      )

      KeyCap(
        label = if (state.fieldMode == InputFieldMode.EMAIL) "@" else ",",
        onClick = {
          if (state.fieldMode == InputFieldMode.EMAIL) onPunctuation("@") else onPunctuation(",")
        },
        modifier = Modifier.weight(0.95f),
        backgroundColor = palette.keyCapFunction,
        lipColor = palette.keyCapLipFunction,
        height = keyHeight,
        fontSize = 18.sp,
      )

      if (state.hasNextInputMethod) {
        IconKeyCap(
          icon = Icons.Rounded.Language,
          contentDescription = stringResource(R.string.cd_next_keyboard),
          onClick = onSwitchIme,
          modifier = Modifier.weight(0.95f),
          height = keyHeight,
          iconSize = 19.dp,
        )
      }

      IconKeyCap(
        icon = Icons.Rounded.SentimentSatisfiedAlt,
        contentDescription = stringResource(R.string.cd_emoji),
        onClick = onOpenEmoji,
        modifier = Modifier.weight(0.95f),
        height = keyHeight,
        iconSize = 20.dp,
        testTag = "key_emoji",
      )

      KeyCap(
        label = if (state.isTransliterationActive) "සිංහල" else "English",
        onClick = onSpace,
        modifier = Modifier.weight(if (state.hasNextInputMethod) 3.1f else 4.05f),
        backgroundColor = palette.keySpacebarBg,
        textColor = if (state.isTransliterationActive) palette.textPrimary else palette.textSecondary,
        borderColor =
          if (state.isTransliterationActive) palette.accent.copy(alpha = 0.45f)
          else palette.keyCapBorder,
        height = keyHeight,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        showHomingBar = true,
        homingBarColor =
          if (state.isTransliterationActive) palette.accent
          else palette.textTertiary.copy(alpha = 0.45f),
        testTag = "key_space",
        accessibilityLabel = "Space",
      )

      KeyCap(
        label = ".",
        onClick = { onPunctuation(".") },
        modifier = Modifier.weight(0.95f),
        backgroundColor = palette.keyCapFunction,
        lipColor = palette.keyCapLipFunction,
        height = keyHeight,
        fontSize = 20.sp,
        testTag = "key_period",
      )

      EnterKeyCap(
        enterAction = state.enterAction,
        onClick = onEnter,
        height = keyHeight,
        modifier = Modifier.weight(1.42f),
      )
    }
  }
}

@Composable
private fun SymbolsLayout(
  state: KeyboardUiState,
  keyHeight: Dp,
  rowGap: Dp,
  keyGap: Dp,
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
  val palette = YakaThemeTokens.palette

  Column(
    modifier = Modifier.fillMaxWidth().padding(start = 5.dp, end = 5.dp, top = 8.dp, bottom = 10.dp),
    verticalArrangement = Arrangement.spacedBy(rowGap),
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
      row1.forEach { sym ->
        KeyCap(
          label = sym,
          onClick = { onCharacter(sym) },
          modifier = Modifier.weight(1f),
          height = keyHeight,
          fontSize = 18.sp,
        )
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
      row2.forEach { sym ->
        KeyCap(
          label = sym,
          onClick = { onCharacter(sym) },
          modifier = Modifier.weight(1f),
          height = keyHeight,
          fontSize = 18.sp,
        )
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
      KeyCap(
        label = altToggleLabel,
        onClick = onAltToggle,
        modifier = Modifier.weight(1.45f),
        backgroundColor = palette.keyCapFunction,
        lipColor = palette.keyCapLipFunction,
        height = keyHeight,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
      )
      row3.forEach { sym ->
        KeyCap(
          label = sym,
          onClick = { onCharacter(sym) },
          modifier = Modifier.weight(1f),
          height = keyHeight,
          fontSize = 18.sp,
        )
      }
      RepeatableIconKeyCap(
        icon = Icons.AutoMirrored.Rounded.Backspace,
        contentDescription = stringResource(R.string.cd_backspace),
        onTrigger = onBackspace,
        height = keyHeight,
        modifier = Modifier.weight(1.45f),
      )
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keyGap)) {
      KeyCap(
        label = if (state.language == KeyboardLanguage.SINHALA) "සිං" else "ABC",
        onClick = onOpenLetters,
        modifier = Modifier.weight(1.45f),
        backgroundColor = palette.accentContainer,
        lipColor = palette.keyCapLipAccent.copy(alpha = 0.55f),
        textColor = palette.onAccentContainer,
        borderColor = palette.accent.copy(alpha = 0.6f),
        height = keyHeight,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
      )
      KeyCap(
        label = ",",
        onClick = { onPunctuation(",") },
        modifier = Modifier.weight(1f),
        backgroundColor = palette.keyCapFunction,
        lipColor = palette.keyCapLipFunction,
        height = keyHeight,
        fontSize = 18.sp,
      )
      if (state.hasNextInputMethod) {
        IconKeyCap(
          icon = Icons.Rounded.Language,
          contentDescription = stringResource(R.string.cd_next_keyboard),
          onClick = onSwitchIme,
          modifier = Modifier.weight(1f),
          height = keyHeight,
          iconSize = 19.dp,
        )
      }
      IconKeyCap(
        icon = Icons.Rounded.SpaceBar,
        contentDescription = "Space",
        onClick = onSpace,
        modifier = Modifier.weight(if (state.hasNextInputMethod) 3.4f else 4.4f),
        backgroundColor = palette.keySpacebarBg,
        lipColor = palette.keyCapLip,
        iconTint = palette.textSecondary,
        height = keyHeight,
      )
      KeyCap(
        label = ".",
        onClick = { onPunctuation(".") },
        modifier = Modifier.weight(1f),
        backgroundColor = palette.keyCapFunction,
        lipColor = palette.keyCapLipFunction,
        height = keyHeight,
        fontSize = 20.sp,
      )
      EnterKeyCap(
        enterAction = state.enterAction,
        onClick = onEnter,
        height = keyHeight,
        modifier = Modifier.weight(1.45f),
      )
    }
  }
}

@Composable
private fun NumericPadLayout(
  isPhone: Boolean,
  isPin: Boolean,
  enterAction: EnterAction,
  onCharacter: (String) -> Unit,
  onBackspace: () -> Unit,
  onEnter: () -> Unit,
) {
  val palette = YakaThemeTokens.palette

  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      listOf("1", "2", "3").forEach { d ->
        KeyCap(label = d, onClick = { onCharacter(d) }, modifier = Modifier.weight(1f), height = 52.dp, fontSize = 22.sp)
      }
      if (isPin) {
        Spacer(modifier = Modifier.weight(0.8f))
      } else {
        KeyCap(
          label = if (isPhone) "+" else "-",
          onClick = { onCharacter(if (isPhone) "+" else "-") },
          modifier = Modifier.weight(0.8f),
          backgroundColor = palette.keyCapFunction,
          lipColor = palette.keyCapLipFunction,
          height = 52.dp,
        )
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      listOf("4", "5", "6").forEach { d ->
        KeyCap(label = d, onClick = { onCharacter(d) }, modifier = Modifier.weight(1f), height = 52.dp, fontSize = 22.sp)
      }
      if (isPin) {
        Spacer(modifier = Modifier.weight(0.8f))
      } else {
        KeyCap(
          label = if (isPhone) "*" else ",",
          onClick = { onCharacter(if (isPhone) "*" else ",") },
          modifier = Modifier.weight(0.8f),
          backgroundColor = palette.keyCapFunction,
          lipColor = palette.keyCapLipFunction,
          height = 52.dp,
        )
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      listOf("7", "8", "9").forEach { d ->
        KeyCap(label = d, onClick = { onCharacter(d) }, modifier = Modifier.weight(1f), height = 52.dp, fontSize = 22.sp)
      }
      RepeatableIconKeyCap(
        icon = Icons.AutoMirrored.Rounded.Backspace,
        contentDescription = stringResource(R.string.cd_backspace),
        onTrigger = onBackspace,
        modifier = Modifier.weight(0.8f),
        height = 52.dp,
      )
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      if (isPin) {
        Spacer(modifier = Modifier.weight(1f))
      } else {
        KeyCap(
          label = if (isPhone) "#" else ".",
          onClick = { onCharacter(if (isPhone) "#" else ".") },
          modifier = Modifier.weight(1f),
          backgroundColor = palette.keyCapFunction,
          lipColor = palette.keyCapLipFunction,
          height = 52.dp,
        )
      }
      KeyCap(label = "0", onClick = { onCharacter("0") }, modifier = Modifier.weight(1f), height = 52.dp, fontSize = 22.sp)
      if (isPin) {
        Spacer(modifier = Modifier.weight(1f))
      } else {
        KeyCap(
          label = "␣",
          onClick = { onCharacter(" ") },
          modifier = Modifier.weight(1f),
          backgroundColor = palette.keyCapFunction,
          lipColor = palette.keyCapLipFunction,
          height = 52.dp,
        )
      }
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
  val palette = YakaThemeTokens.palette
  val category = KeyboardData.emojiCategories.getOrElse(state.emojiCategoryIndex) {
    KeyboardData.emojiCategories.first()
  }

  Column(modifier = Modifier.fillMaxWidth().height(234.dp).padding(horizontal = 6.dp, vertical = 6.dp)) {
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
              .background(if (selected) palette.accentContainer else Color.Transparent)
              .border(
                width = if (selected) 0.75.dp else 0.dp,
                color = if (selected) palette.accent.copy(alpha = 0.6f) else Color.Transparent,
                shape = RoundedCornerShape(10.dp),
              )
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
      KeyCap(
        label = if (state.language == KeyboardLanguage.SINHALA) "සිං" else "ABC",
        onClick = onBackToLetters,
        backgroundColor = palette.accentContainer,
        lipColor = palette.keyCapLipAccent.copy(alpha = 0.55f),
        textColor = palette.onAccentContainer,
        borderColor = palette.accent.copy(alpha = 0.6f),
        height = 44.dp,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.size(width = 68.dp, height = 44.dp),
      )

      Text(text = category.label, color = palette.textSecondary, fontSize = 12.sp)

      RepeatableIconKeyCap(
        icon = Icons.AutoMirrored.Rounded.Backspace,
        contentDescription = stringResource(R.string.cd_backspace),
        onTrigger = onBackspace,
        height = 44.dp,
        modifier = Modifier.size(width = 64.dp, height = 44.dp),
      )
    }
  }
}
