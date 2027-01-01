package com.example

import android.text.InputType
import android.view.inputmethod.EditorInfo
import com.example.ime.KeyboardController
import com.example.ime.TextInputTarget
import com.example.settings.KeyboardInputMode
import com.example.themes.BuiltInThemes
import com.example.themes.KeyboardThemeConfig
import com.example.themes.LiveBackgroundMode
import com.example.themes.RGBEffectManager
import com.example.themes.RgbEffectMode
import com.example.themes.ThemeColorUtils
import com.example.themes.ThemeImportResult
import com.example.themes.ThemeJsonCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MilestoneCThemesTest {

  private class NoOpTarget : TextInputTarget {
    val committed = StringBuilder()
    var composing: String = ""

    override fun commitText(text: CharSequence, newCursorPosition: Int) {
      composing = ""
      committed.append(text)
    }

    override fun setComposingText(text: CharSequence, newCursorPosition: Int) {
      composing = text.toString()
    }

    override fun finishComposingText() {
      committed.append(composing)
      composing = ""
    }

    override fun getSelectedText(): CharSequence? = null

    override fun getTextBeforeCursor(n: Int): CharSequence? =
      committed.substring((committed.length - n).coerceAtLeast(0))

    override fun deleteSurroundingText(beforeLength: Int, afterLength: Int) {
      val start = (committed.length - beforeLength).coerceAtLeast(0)
      committed.delete(start, committed.length)
    }

    override fun sendDeleteKeyEvent() = Unit

    override fun performEditorAction(imeAction: Int): Boolean = true

    override fun sendEnterKeyEvent() {
      committed.append("\n")
    }
  }

  @Test
  fun builtInThemesHaveTwentyEightUniquePresetsAndReadableContrast() {
    val all = BuiltInThemes.all
    assertEquals(28, all.size)
    assertEquals(all.size, all.map { it.id }.toSet().size)
    assertEquals(all.size, all.map { it.name }.toSet().size)
    assertNotNull(BuiltInThemes.findById(KeyboardThemeConfig.DEFAULT_THEME_ID))
    assertEquals(1, all.count { it.isDefault })

    val expectedHeritageIds =
      listOf(
        "yaka_heritage",
        "raksha_vermilion",
        "ambalangoda_wood",
        "hela_ivory",
        "laksha_gold",
        "forest_ritual",
        "royal_crimson",
        "kolam_charcoal",
      )
    expectedHeritageIds.forEach { id ->
      val theme = BuiltInThemes.findById(id)
      assertNotNull("Expected heritage theme $id", theme)
      assertTrue(
        "Theme $id must carry HERITAGE category",
        com.example.themes.ThemeCategory.HERITAGE in theme!!.categories,
      )
    }

    all.forEach { theme ->
      assertTrue("Theme ${theme.id} must have at least one category", theme.categories.isNotEmpty())
      assertTrue(
        "Theme ${theme.id} key text must be readable against key fill",
        ThemeColorUtils.hasReadableContrast(theme.keyTextColor, theme.keyBackgroundColor),
      )
      assertTrue(
        "Theme ${theme.id} onAccent must be readable against accent",
        ThemeColorUtils.hasReadableContrast(theme.onAccentColor, theme.accentColor),
      )
    }
  }

  @Test
  fun colorUtilsParsesFormatsAndComputesWcagContrastAccurately() {
    assertEquals(0xFFF59E0BL, ThemeColorUtils.parseHexColor("#F59E0B"))
    assertEquals(0xFFF59E0BL, ThemeColorUtils.parseHexColor("f59e0b"))
    assertEquals(0x80F59E0BL, ThemeColorUtils.parseHexColor("#80F59E0B"))
    assertNull(ThemeColorUtils.parseHexColor("#GGGGGG"))
    assertNull(ThemeColorUtils.parseHexColor("#1234"))
    assertEquals("#F59E0B", ThemeColorUtils.formatHexColor(0xFFF59E0BL))
    assertEquals("#80F59E0B", ThemeColorUtils.formatHexColor(0x80F59E0BL, includeAlpha = true))

    val maxContrast = ThemeColorUtils.contrastRatio(0xFFFFFFFFL, 0xFF000000L)
    assertTrue("White on black contrast should be ~21:1, was $maxContrast", maxContrast > 20.5)
    assertFalse(ThemeColorUtils.hasReadableContrast(0xFF222222L, 0xFF111111L))
  }

  @Test
  fun jsonCodecRoundTripsAndEnforcesValidationAndSecurityStripping() {
    val source =
      BuiltInThemes.neonCyber.copy(
        name = "Colombo Night",
        photoFileName = "bg_secret_12345.jpg",
        keyCornerRadiusDp = 14f,
        rgbMode = RgbEffectMode.COLOR_WAVE,
        liveMode = LiveBackgroundMode.FALLING_STARS,
      )
    val exported = ThemeJsonCodec.exportThemeJson(source)
    assertFalse("Exported JSON must not leak internal photoFileName", exported.contains("bg_secret_12345.jpg"))

    val importedResult = ThemeJsonCodec.importThemeJson(exported)
    assertTrue(importedResult is ThemeImportResult.Success)
    val imported = (importedResult as ThemeImportResult.Success).theme
    assertEquals("Colombo Night", imported.name)
    assertTrue(imported.isCustom)
    assertFalse(imported.isDefault)
    assertNull("External import must strip photoFileName", imported.photoFileName)
    assertEquals(14f, imported.keyCornerRadiusDp, 0.01f)
    assertEquals(RgbEffectMode.COLOR_WAVE, imported.rgbMode)
    assertEquals(LiveBackgroundMode.FALLING_STARS, imported.liveMode)

    // Inject malicious photoFileName into raw JSON — must still be stripped!
    val withEvilPath = exported.replace("\"name\": \"Colombo Night\"", "\"name\": \"Evil\", \"photoFileName\": \"../../shared_prefs/secret.xml\"")
    val evilImported = ThemeJsonCodec.importThemeJson(withEvilPath) as ThemeImportResult.Success
    assertNull(evilImported.theme.photoFileName)

    // Bad schema version
    val badVersion = exported.replace("\"schemaVersion\": 1", "\"schemaVersion\": 99")
    assertTrue(ThemeJsonCodec.importThemeJson(badVersion) is ThemeImportResult.Error)

    // Malformed JSON
    assertTrue(ThemeJsonCodec.importThemeJson("{not valid json") is ThemeImportResult.Error)

    // Empty JSON
    assertTrue(ThemeJsonCodec.importThemeJson("   ") is ThemeImportResult.Error)

    // Oversized JSON (> 32 KB)
    val huge = "{\"schemaVersion\":1,\"name\":\"Big\",\"description\":\"" + "x".repeat(33 * 1024) + "\"}"
    assertTrue(ThemeJsonCodec.importThemeJson(huge) is ThemeImportResult.Error)
  }

  @Test
  fun rgbEffectManagerRespectsVisibilitySystemMotionAndReducedEffects() {
    val rainbow = BuiltInThemes.yakaRgbPro
    assertTrue(RGBEffectManager.shouldAnimateRgb(rainbow, isVisible = true, systemAnimEnabled = true))
    assertFalse(RGBEffectManager.shouldAnimateRgb(rainbow, isVisible = false, systemAnimEnabled = true))
    assertFalse(RGBEffectManager.shouldAnimateRgb(rainbow, isVisible = true, systemAnimEnabled = false))
    assertFalse(
      RGBEffectManager.shouldAnimateRgb(
        rainbow.copy(reducedEffects = true),
        isVisible = true,
        systemAnimEnabled = true,
      )
    )
    assertFalse(
      RGBEffectManager.shouldAnimateRgb(
        rainbow.copy(rgbAnimationEnabled = false),
        isVisible = true,
        systemAnimEnabled = true,
      )
    )
    assertFalse(
      RGBEffectManager.shouldAnimateRgb(
        BuiltInThemes.staticNeon,
        isVisible = true,
        systemAnimEnabled = true,
      )
    )

    val c1 = RGBEffectManager.computeBorderColor(rainbow, phase = 0f, positionFraction = 0f)
    val c2 = RGBEffectManager.computeBorderColor(rainbow, phase = 0.35f, positionFraction = 0.5f)
    assertTrue("Rainbow phase should produce distinct colors", c1 != c2)
  }

  @Test
  fun updatingThemeOrVisibilityNeverResetsActiveLanguageOrTypedText() {
    val target = NoOpTarget()
    val controller = KeyboardController(target = target, onSwitchIme = {}, onHideKeyboard = {})
    val info = EditorInfo().apply { inputType = InputType.TYPE_CLASS_TEXT }
    controller.onStartInput(info, restarting = false)
    controller.onSelectInputMode(KeyboardInputMode.SINHALA_PHONETIC)
    controller.onCharacterKey("m")
    controller.onCharacterKey("a")
    controller.onCharacterKey("m")
    controller.onCharacterKey("a")

    val beforeText = target.composing
    val beforeMode = controller.state.value.inputMode

    controller.updateTheme(BuiltInThemes.sakuraPink, backgroundBitmap = null)
    controller.setKeyboardVisible(false)
    controller.setKeyboardVisible(true)

    assertEquals(BuiltInThemes.sakuraPink.id, controller.state.value.activeTheme.id)
    assertEquals(beforeMode, controller.state.value.inputMode)
    assertEquals(beforeText, target.composing)
    assertTrue(controller.state.value.isKeyboardVisible)
  }
}
