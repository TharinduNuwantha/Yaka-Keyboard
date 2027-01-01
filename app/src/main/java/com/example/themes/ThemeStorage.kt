package com.example.themes

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max

/** Dedicated DataStore keeping Theme Studio preferences strictly separate from typing settings. */
internal val Context.yakaThemesDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "yaka_keyboard_themes")

data class ThemePreferencesState(
  val activeThemeId: String = KeyboardThemeConfig.DEFAULT_THEME_ID,
  val customThemes: List<KeyboardThemeConfig> = emptyList(),
  val recentlyAppliedIds: List<String> = listOf(KeyboardThemeConfig.DEFAULT_THEME_ID),
  val globalReducedEffects: Boolean = false,
) {
  val allThemes: List<KeyboardThemeConfig>
    get() = BuiltInThemes.all + customThemes

  val activeTheme: KeyboardThemeConfig
    get() {
      val resolved =
        customThemes.firstOrNull { it.id == activeThemeId }
          ?: BuiltInThemes.findById(activeThemeId)
          ?: BuiltInThemes.yakaObsidian
      return if (globalReducedEffects) resolved.copy(reducedEffects = true) else resolved
    }
}

sealed interface ThemeImportResult {
  data class Success(val theme: KeyboardThemeConfig) : ThemeImportResult

  data class Error(val reason: String) : ThemeImportResult
}

/**
 * Pure Kotlin JSON serializer and validator for custom theme persistence and safe import/export.
 * Never executes imported content; rejects oversized/malformed payloads and strips photo paths
 * on external import so untrusted files cannot reference arbitrary internal storage.
 */
object ThemeJsonCodec {
  const val MAX_IMPORT_BYTES = 32 * 1024

  fun toJsonObject(theme: KeyboardThemeConfig, includePhotoFileName: Boolean = true): JSONObject =
    JSONObject().apply {
      put("schemaVersion", KeyboardThemeConfig.CURRENT_SCHEMA_VERSION)
      put("id", theme.id)
      put("name", theme.name.take(40))
      put("description", theme.description.take(160))
      put("categories", JSONArray(theme.categories.map { it.name }))
      put("isCustom", theme.isCustom)
      put("isDark", theme.isDark)
      put("backgroundColor", ThemeColorUtils.formatHexColor(theme.backgroundColor, true))
      theme.backgroundGradientEnd?.let {
        put("backgroundGradientEnd", ThemeColorUtils.formatHexColor(it, true))
      }
      put("keyBackgroundColor", ThemeColorUtils.formatHexColor(theme.keyBackgroundColor, true))
      put("keyPressedColor", ThemeColorUtils.formatHexColor(theme.keyPressedColor, true))
      put("keyTextColor", ThemeColorUtils.formatHexColor(theme.keyTextColor, true))
      put("keySecondaryTextColor", ThemeColorUtils.formatHexColor(theme.keySecondaryTextColor, true))
      put("specialKeyColor", ThemeColorUtils.formatHexColor(theme.specialKeyColor, true))
      put("specialKeyPressedColor", ThemeColorUtils.formatHexColor(theme.specialKeyPressedColor, true))
      put("specialKeyTextColor", ThemeColorUtils.formatHexColor(theme.specialKeyTextColor, true))
      put("spacebarColor", ThemeColorUtils.formatHexColor(theme.spacebarColor, true))
      put("spacebarShowAccentBorder", theme.spacebarShowAccentBorder)
      put("accentColor", ThemeColorUtils.formatHexColor(theme.accentColor, true))
      put("accentSecondaryColor", ThemeColorUtils.formatHexColor(theme.accentSecondaryColor, true))
      put("onAccentColor", ThemeColorUtils.formatHexColor(theme.onAccentColor, true))
      put("lipColor", ThemeColorUtils.formatHexColor(theme.lipColor, true))
      put("lipFunctionColor", ThemeColorUtils.formatHexColor(theme.lipFunctionColor, true))
      put("lipAccentColor", ThemeColorUtils.formatHexColor(theme.lipAccentColor, true))
      put("suggestionBgColor", ThemeColorUtils.formatHexColor(theme.suggestionBgColor, true))
      put("suggestionTextColor", ThemeColorUtils.formatHexColor(theme.suggestionTextColor, true))
      put("suggestionSelectedBgColor", ThemeColorUtils.formatHexColor(theme.suggestionSelectedBgColor, true))
      put("suggestionSelectedTextColor", ThemeColorUtils.formatHexColor(theme.suggestionSelectedTextColor, true))
      put("dividerColor", ThemeColorUtils.formatHexColor(theme.dividerColor, true))
      put("toolbarBgColor", ThemeColorUtils.formatHexColor(theme.toolbarBgColor, true))
      put("toolbarIconColor", ThemeColorUtils.formatHexColor(theme.toolbarIconColor, true))
      put("toolbarSelectedIconColor", ThemeColorUtils.formatHexColor(theme.toolbarSelectedIconColor, true))
      put("keyBorderColor", ThemeColorUtils.formatHexColor(theme.keyBorderColor, true))
      put("keyBorderWidthDp", theme.keyBorderWidthDp.toDouble())
      put("keyCornerRadiusDp", theme.keyCornerRadiusDp.toDouble())
      put("keyShadowIntensity", theme.keyShadowIntensity.toDouble())
      put("keyOpacity", theme.keyOpacity.toDouble())
      put("keySpacingDp", theme.keySpacingDp.toDouble())
      put("rowGapDp", theme.rowGapDp.toDouble())
      put("keyHeightOffsetDp", theme.keyHeightOffsetDp)
      if (includePhotoFileName && theme.photoFileName != null) {
        put("photoFileName", theme.photoFileName)
      }
      put("photoBrightness", theme.photoBrightness.toDouble())
      put("photoOverlayOpacity", theme.photoOverlayOpacity.toDouble())
      put("photoOverlayTone", theme.photoOverlayTone.storageKey)
      put("photoBlurRadiusDp", theme.photoBlurRadiusDp.toDouble())
      put("photoCropOffsetX", theme.photoCropOffsetX.toDouble())
      put("photoCropOffsetY", theme.photoCropOffsetY.toDouble())
      put("photoScale", theme.photoScale.toDouble())
      put("rgbMode", theme.rgbMode.storageKey)
      put("rgbSpeed", theme.rgbSpeed.toDouble())
      put("rgbBrightness", theme.rgbBrightness.toDouble())
      put("rgbAnimationEnabled", theme.rgbAnimationEnabled)
      put("liveMode", theme.liveMode.storageKey)
      put("liveSpeed", theme.liveSpeed.toDouble())
      put("liveAnimationEnabled", theme.liveAnimationEnabled)
      put("reducedEffects", theme.reducedEffects)
    }

  fun exportThemeJson(theme: KeyboardThemeConfig): String =
    toJsonObject(theme, includePhotoFileName = false).toString(2)

  fun importThemeJson(rawJson: String): ThemeImportResult {
    if (rawJson.isBlank()) return ThemeImportResult.Error("Theme JSON is empty.")
    if (rawJson.toByteArray(Charsets.UTF_8).size > MAX_IMPORT_BYTES) {
      return ThemeImportResult.Error("Theme file exceeds the 32 KB safety limit.")
    }
    val obj =
      runCatching { JSONObject(rawJson) }.getOrElse {
        return ThemeImportResult.Error("Invalid JSON format.")
      }
    val version = obj.optInt("schemaVersion", -1)
    if (version != KeyboardThemeConfig.CURRENT_SCHEMA_VERSION) {
      return ThemeImportResult.Error("Unsupported theme version ($version).")
    }
    val name = obj.optString("name").trim().take(40)
    if (name.isEmpty()) {
      return ThemeImportResult.Error("Theme is missing a valid name.")
    }
    return try {
      val imported =
        fromJsonObject(obj, preserveId = false, allowPhotoFile = false).copy(
          id = "custom_${UUID.randomUUID().toString().take(8)}",
          name = name,
          isCustom = true,
          isDefault = false,
          photoFileName = null,
        )
      ThemeImportResult.Success(imported)
    } catch (_: Exception) {
      ThemeImportResult.Error("Theme configuration contains invalid values.")
    }
  }

  internal fun fromJsonObject(
    obj: JSONObject,
    preserveId: Boolean = true,
    allowPhotoFile: Boolean = true,
  ): KeyboardThemeConfig {
    val base = BuiltInThemes.yakaObsidian
    fun color(key: String, fallback: Long): Long =
      if (obj.has(key) && !obj.isNull(key)) {
        ThemeColorUtils.parseHexColor(obj.optString(key)) ?: fallback
      } else {
        fallback
      }
    fun optColor(key: String): Long? =
      if (obj.has(key) && !obj.isNull(key)) ThemeColorUtils.parseHexColor(obj.optString(key)) else null
    fun flt(key: String, fallback: Float, min: Float, max: Float): Float =
      obj.optDouble(key, fallback.toDouble()).toFloat().let { if (it.isFinite()) it.coerceIn(min, max) else fallback }

    val categories =
      obj.optJSONArray("categories")?.let { arr ->
        buildList {
          for (i in 0 until arr.length()) {
            ThemeCategory.entries.firstOrNull { it.name == arr.optString(i) }?.let(::add)
          }
        }.ifEmpty { listOf(ThemeCategory.POPULAR) }
      } ?: listOf(ThemeCategory.POPULAR)

    val safePhoto =
      if (allowPhotoFile) {
        obj.optString("photoFileName").trim().takeIf {
          it.isNotEmpty() && !it.contains('/') && !it.contains('\\') && !it.contains("..")
        }
      } else null

    val id =
      if (preserveId) obj.optString("id").trim().ifEmpty { "custom_${UUID.randomUUID().toString().take(8)}" }
      else "custom_${UUID.randomUUID().toString().take(8)}"

    return KeyboardThemeConfig(
      id = id,
      name = obj.optString("name").trim().ifEmpty { "Custom Theme" }.take(40),
      description = obj.optString("description").trim().ifEmpty { "Custom Yaka Keyboard theme." }.take(160),
      categories = categories,
      isCustom = obj.optBoolean("isCustom", true),
      isDefault = false,
      isDark = obj.optBoolean("isDark", true),
      schemaVersion = KeyboardThemeConfig.CURRENT_SCHEMA_VERSION,
      backgroundColor = color("backgroundColor", base.backgroundColor),
      backgroundGradientEnd = optColor("backgroundGradientEnd"),
      keyBackgroundColor = color("keyBackgroundColor", base.keyBackgroundColor),
      keyPressedColor = color("keyPressedColor", base.keyPressedColor),
      keyTextColor = color("keyTextColor", base.keyTextColor),
      keySecondaryTextColor = color("keySecondaryTextColor", base.keySecondaryTextColor),
      specialKeyColor = color("specialKeyColor", base.specialKeyColor),
      specialKeyPressedColor = color("specialKeyPressedColor", base.specialKeyPressedColor),
      specialKeyTextColor = color("specialKeyTextColor", base.specialKeyTextColor),
      spacebarColor = color("spacebarColor", base.spacebarColor),
      spacebarShowAccentBorder = obj.optBoolean("spacebarShowAccentBorder", base.spacebarShowAccentBorder),
      accentColor = color("accentColor", base.accentColor),
      accentSecondaryColor = color("accentSecondaryColor", base.accentSecondaryColor),
      onAccentColor = color("onAccentColor", base.onAccentColor),
      lipColor = color("lipColor", base.lipColor),
      lipFunctionColor = color("lipFunctionColor", base.lipFunctionColor),
      lipAccentColor = color("lipAccentColor", base.lipAccentColor),
      suggestionBgColor = color("suggestionBgColor", base.suggestionBgColor),
      suggestionTextColor = color("suggestionTextColor", base.suggestionTextColor),
      suggestionSelectedBgColor = color("suggestionSelectedBgColor", base.suggestionSelectedBgColor),
      suggestionSelectedTextColor = color("suggestionSelectedTextColor", base.suggestionSelectedTextColor),
      dividerColor = color("dividerColor", base.dividerColor),
      toolbarBgColor = color("toolbarBgColor", base.toolbarBgColor),
      toolbarIconColor = color("toolbarIconColor", base.toolbarIconColor),
      toolbarSelectedIconColor = color("toolbarSelectedIconColor", base.toolbarSelectedIconColor),
      keyBorderColor = color("keyBorderColor", base.keyBorderColor),
      keyBorderWidthDp = flt("keyBorderWidthDp", base.keyBorderWidthDp, 0f, 3f),
      keyCornerRadiusDp = flt("keyCornerRadiusDp", base.keyCornerRadiusDp, 2f, 20f),
      keyShadowIntensity = flt("keyShadowIntensity", base.keyShadowIntensity, 0f, 1f),
      keyOpacity = flt("keyOpacity", base.keyOpacity, 0.35f, 1f),
      keySpacingDp = flt("keySpacingDp", base.keySpacingDp, 2f, 10f),
      rowGapDp = flt("rowGapDp", base.rowGapDp, 4f, 11f),
      keyHeightOffsetDp = obj.optInt("keyHeightOffsetDp", 0).coerceIn(-6, 10),
      photoFileName = safePhoto,
      photoBrightness = flt("photoBrightness", 1f, 0.35f, 1.4f),
      photoOverlayOpacity = flt("photoOverlayOpacity", 0.38f, 0f, 0.85f),
      photoOverlayTone = OverlayTone.fromKey(obj.optString("photoOverlayTone")),
      photoBlurRadiusDp = flt("photoBlurRadiusDp", 0f, 0f, 18f),
      photoCropOffsetX = flt("photoCropOffsetX", 0f, -1f, 1f),
      photoCropOffsetY = flt("photoCropOffsetY", 0f, -1f, 1f),
      photoScale = flt("photoScale", 1f, 1f, 2.5f),
      rgbMode = RgbEffectMode.fromKey(obj.optString("rgbMode")),
      rgbSpeed = flt("rgbSpeed", 0.55f, 0.1f, 1.5f),
      rgbBrightness = flt("rgbBrightness", 0.9f, 0.25f, 1f),
      rgbAnimationEnabled = obj.optBoolean("rgbAnimationEnabled", true),
      liveMode = LiveBackgroundMode.fromKey(obj.optString("liveMode")),
      liveSpeed = flt("liveSpeed", 0.55f, 0.1f, 1.5f),
      liveAnimationEnabled = obj.optBoolean("liveAnimationEnabled", true),
      reducedEffects = obj.optBoolean("reducedEffects", false),
    )
  }

  internal fun listToJson(themes: List<KeyboardThemeConfig>): String =
    JSONArray().apply { themes.forEach { put(toJsonObject(it, includePhotoFileName = true)) } }.toString()

  internal fun listFromJson(json: String): List<KeyboardThemeConfig> =
    runCatching {
      val arr = JSONArray(json)
      buildList {
        for (i in 0 until arr.length()) {
          val item = arr.optJSONObject(i) ?: continue
          add(fromJsonObject(item, preserveId = true, allowPhotoFile = true))
        }
      }
    }.getOrDefault(emptyList())
}

/** Local DataStore repository managing active theme, custom themes, recents, and reduced-effects flag. */
class ThemeRepository(private val context: Context) {

  private object Keys {
    val ACTIVE_THEME_ID = stringPreferencesKey("active_theme_id")
    val CUSTOM_THEMES_JSON = stringPreferencesKey("custom_themes_json")
    val RECENT_IDS_JSON = stringPreferencesKey("recent_theme_ids_json")
    val GLOBAL_REDUCED_EFFECTS = booleanPreferencesKey("global_reduced_effects")
  }

  val themeStateFlow: Flow<ThemePreferencesState> =
    context.yakaThemesDataStore.data.map { prefs ->
      val activeId = prefs[Keys.ACTIVE_THEME_ID] ?: KeyboardThemeConfig.DEFAULT_THEME_ID
      val custom = prefs[Keys.CUSTOM_THEMES_JSON]?.let { ThemeJsonCodec.listFromJson(it) } ?: emptyList()
      val recent =
        prefs[Keys.RECENT_IDS_JSON]?.let { parseStringArray(it) }
          ?: listOf(KeyboardThemeConfig.DEFAULT_THEME_ID)
      val reduced = prefs[Keys.GLOBAL_REDUCED_EFFECTS] ?: false
      ThemePreferencesState(
        activeThemeId = activeId,
        customThemes = custom,
        recentlyAppliedIds = recent,
        globalReducedEffects = reduced,
      )
    }

  suspend fun applyTheme(themeId: String) {
    context.yakaThemesDataStore.edit { prefs ->
      prefs[Keys.ACTIVE_THEME_ID] = themeId
      val currentRecent = prefs[Keys.RECENT_IDS_JSON]?.let { parseStringArray(it) } ?: emptyList()
      val updated = (listOf(themeId) + currentRecent.filterNot { it == themeId }).take(8)
      prefs[Keys.RECENT_IDS_JSON] = JSONArray(updated).toString()
    }
  }

  suspend fun saveCustomTheme(theme: KeyboardThemeConfig, applyImmediately: Boolean = false): KeyboardThemeConfig {
    val safeId =
      if (theme.isCustom && theme.id.startsWith("custom_")) theme.id
      else "custom_${UUID.randomUUID().toString().take(8)}"
    val normalized = theme.copy(id = safeId, isCustom = true, isDefault = false)
    context.yakaThemesDataStore.edit { prefs ->
      val current =
        prefs[Keys.CUSTOM_THEMES_JSON]?.let { ThemeJsonCodec.listFromJson(it) }?.toMutableList()
          ?: mutableListOf()
      val idx = current.indexOfFirst { it.id == safeId }
      if (idx >= 0) current[idx] = normalized else current.add(0, normalized)
      prefs[Keys.CUSTOM_THEMES_JSON] = ThemeJsonCodec.listToJson(current)
      if (applyImmediately) {
        prefs[Keys.ACTIVE_THEME_ID] = safeId
        val recents = prefs[Keys.RECENT_IDS_JSON]?.let { parseStringArray(it) } ?: emptyList()
        prefs[Keys.RECENT_IDS_JSON] =
          JSONArray((listOf(safeId) + recents.filterNot { it == safeId }).take(8)).toString()
      }
    }
    return normalized
  }

  suspend fun renameCustomTheme(themeId: String, newName: String) {
    val clean = newName.trim().take(40)
    if (clean.isEmpty()) return
    context.yakaThemesDataStore.edit { prefs ->
      val current =
        prefs[Keys.CUSTOM_THEMES_JSON]?.let { ThemeJsonCodec.listFromJson(it) }?.toMutableList()
          ?: return@edit
      val idx = current.indexOfFirst { it.id == themeId }
      if (idx >= 0) {
        current[idx] = current[idx].copy(name = clean)
        prefs[Keys.CUSTOM_THEMES_JSON] = ThemeJsonCodec.listToJson(current)
      }
    }
  }

  suspend fun duplicateTheme(source: KeyboardThemeConfig): KeyboardThemeConfig {
    val copy =
      source.copy(
        id = "custom_${UUID.randomUUID().toString().take(8)}",
        name = "${source.name} Copy".take(40),
        isCustom = true,
        isDefault = false,
      )
    return saveCustomTheme(copy, applyImmediately = false)
  }

  suspend fun deleteCustomTheme(themeId: String, backgroundManager: KeyboardBackgroundManager) {
    var orphanPhoto: String? = null
    context.yakaThemesDataStore.edit { prefs ->
      val current =
        prefs[Keys.CUSTOM_THEMES_JSON]?.let { ThemeJsonCodec.listFromJson(it) }?.toMutableList()
          ?: return@edit
      val removed = current.firstOrNull { it.id == themeId }
      orphanPhoto = removed?.photoFileName
      current.removeAll { it.id == themeId }
      prefs[Keys.CUSTOM_THEMES_JSON] = ThemeJsonCodec.listToJson(current)
      if (prefs[Keys.ACTIVE_THEME_ID] == themeId) {
        prefs[Keys.ACTIVE_THEME_ID] = KeyboardThemeConfig.DEFAULT_THEME_ID
      }
      val recents = prefs[Keys.RECENT_IDS_JSON]?.let { parseStringArray(it) } ?: emptyList()
      prefs[Keys.RECENT_IDS_JSON] = JSONArray(recents.filterNot { it == themeId }).toString()
      val stillReferenced = current.any { it.photoFileName == orphanPhoto }
      if (stillReferenced) orphanPhoto = null
    }
    orphanPhoto?.let { backgroundManager.deletePhoto(it) }
  }

  suspend fun setGlobalReducedEffects(enabled: Boolean) {
    context.yakaThemesDataStore.edit { prefs ->
      prefs[Keys.GLOBAL_REDUCED_EFFECTS] = enabled
    }
  }

  suspend fun resetToDefault() {
    applyTheme(KeyboardThemeConfig.DEFAULT_THEME_ID)
  }

  private fun parseStringArray(raw: String): List<String> =
    runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val v = arr.optString(i)
          if (v.isNotEmpty()) add(v)
        }
      }
    }.getOrDefault(emptyList())
}

/**
 * Manages user-selected keyboard background images inside app-controlled storage
 * (`filesDir/theme_backgrounds/`), downsampling and respecting EXIF orientation to keep
 * IME memory footprint small and safe. Requires zero storage permissions (Photo Picker URI).
 */
class KeyboardBackgroundManager(private val context: Context) {

  private val dir: File by lazy {
    File(context.filesDir, FOLDER_NAME).apply { if (!exists()) mkdirs() }
  }

  private var cachedFileName: String? = null
  private var cachedBitmap: Bitmap? = null

  suspend fun importPhoto(uri: Uri): String? =
    withContext(Dispatchers.IO) {
      runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream, null, bounds)
        } ?: return@withContext null

        val maxDim = max(bounds.outWidth, bounds.outHeight)
        if (maxDim <= 0) return@withContext null
        var sampleSize = 1
        while (maxDim / sampleSize > MAX_IMAGE_DIM_PX * 2) sampleSize *= 2

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded =
          context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
          } ?: return@withContext null

        val rotation =
          runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
              val exif = ExifInterface(stream)
              when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
              }
            } ?: 0f
          }.getOrDefault(0f)

        val oriented =
          if (rotation != 0f) {
            val matrix = Matrix().apply { postRotate(rotation) }
            val rot = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
            if (rot !== decoded) decoded.recycle()
            rot
          } else decoded

        val finalBitmap =
          scaleDownIfNeeded(oriented, MAX_IMAGE_DIM_PX)
        if (finalBitmap !== oriented) oriented.recycle()

        val fileName = "bg_${UUID.randomUUID().toString().take(12)}.jpg"
        val outFile = File(dir, fileName)
        FileOutputStream(outFile).use { fos ->
          finalBitmap.compress(Bitmap.CompressFormat.JPEG, 85, fos)
        }
        finalBitmap.recycle()
        fileName
      }.getOrNull()
    }

  suspend fun loadBitmap(fileName: String?): Bitmap? {
    if (fileName.isNullOrBlank() || !isSafeFileName(fileName)) {
      cachedFileName = null
      cachedBitmap = null
      return null
    }
    if (cachedFileName == fileName && cachedBitmap != null && cachedBitmap?.isRecycled == false) {
      return cachedBitmap
    }
    val loaded =
      withContext(Dispatchers.IO) {
        val file = File(dir, fileName)
        if (!file.exists()) return@withContext null
        runCatching {
          BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.RGB_565 })
        }.getOrNull()
      }
    cachedFileName = fileName
    cachedBitmap = loaded
    return loaded
  }

  fun deletePhoto(fileName: String?) {
    if (fileName.isNullOrBlank() || !isSafeFileName(fileName)) return
    runCatching {
      val file = File(dir, fileName)
      if (file.exists()) file.delete()
      if (cachedFileName == fileName) {
        cachedFileName = null
        cachedBitmap = null
      }
    }
  }

  fun releaseCache() {
    cachedFileName = null
    cachedBitmap = null
  }

  private fun isSafeFileName(name: String): Boolean =
    !name.contains('/') && !name.contains('\\') && !name.contains("..") && name.endsWith(".jpg")

  private fun scaleDownIfNeeded(bitmap: Bitmap, maxDimPx: Int): Bitmap {
    val maxSide = max(bitmap.width, bitmap.height)
    if (maxSide <= maxDimPx) return bitmap
    val ratio = maxDimPx.toFloat() / maxSide.toFloat()
    val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
    val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, w, h, true)
  }

  companion object {
    const val FOLDER_NAME = "theme_backgrounds"
    private const val MAX_IMAGE_DIM_PX = 1080
  }
}
