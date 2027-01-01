package com.example.tools

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.settings.yakaSettingsDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class ClipboardItem(
  val id: String = UUID.randomUUID().toString(),
  val text: String,
  val timestampMs: Long = System.currentTimeMillis(),
  val isPinned: Boolean = false,
)

/**
 * Transparent, user-controlled local clipboard manager.
 * Does NOT run a background clipboard listener; text is saved only when the user explicitly taps
 * "Save copied" inside the keyboard or Tools screen, respecting Android clipboard restrictions
 * and skipping sensitive clipboard extras.
 */
class ClipboardHistoryManager(private val context: Context) {

  private object Keys {
    val ITEMS_JSON = stringPreferencesKey("smart_clipboard_items_json")
  }

  val itemsFlow: Flow<List<ClipboardItem>> =
    context.yakaSettingsDataStore.data.map { prefs ->
      val raw = prefs[Keys.ITEMS_JSON] ?: return@map emptyList()
      sortItems(parseJson(raw))
    }

  /**
   * Explicitly reads the current system clipboard text (only on user action).
   * Skips items flagged as sensitive (e.g., passwords copied by password managers on API 33+).
   */
  fun readSystemClipboardText(): String? {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    val clip = cm.primaryClip ?: return null
    if (clip.itemCount == 0) return null
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val isSensitive = clip.description.extras?.getBoolean("android.content.extra.IS_SENSITIVE", false) == true
      if (isSensitive) return null
    }
    return clip.getItemAt(0).coerceToText(context)?.toString()?.trim()?.takeIf { it.isNotEmpty() }
  }

  fun copyToSystemClipboard(text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText("Yaka Keyboard", text))
  }

  suspend fun saveCurrentClipboard(retentionLimit: Int = 25): Boolean {
    val text = readSystemClipboardText() ?: return false
    saveText(text, retentionLimit)
    return true
  }

  suspend fun saveText(text: String, retentionLimit: Int = 25) {
    val clean = text.trim()
    if (clean.isEmpty()) return
    val capped = clean.take(MAX_CLIP_LENGTH)

    context.yakaSettingsDataStore.edit { prefs ->
      val current = prefs[Keys.ITEMS_JSON]?.let { parseJson(it) }?.toMutableList() ?: mutableListOf()
      val existing = current.firstOrNull { it.text == capped }
      if (existing != null) {
        current.remove(existing)
        current.add(0, existing.copy(timestampMs = System.currentTimeMillis()))
      } else {
        current.add(0, ClipboardItem(text = capped))
      }
      val pruned = enforceRetention(sortItems(current), retentionLimit)
      prefs[Keys.ITEMS_JSON] = toJson(pruned)
    }
  }

  suspend fun togglePin(id: String) {
    context.yakaSettingsDataStore.edit { prefs ->
      val current = prefs[Keys.ITEMS_JSON]?.let { parseJson(it) }?.toMutableList() ?: return@edit
      val idx = current.indexOfFirst { it.id == id }
      if (idx >= 0) {
        current[idx] = current[idx].copy(isPinned = !current[idx].isPinned)
        prefs[Keys.ITEMS_JSON] = toJson(sortItems(current))
      }
    }
  }

  suspend fun delete(id: String) {
    context.yakaSettingsDataStore.edit { prefs ->
      val current = prefs[Keys.ITEMS_JSON]?.let { parseJson(it) }?.toMutableList() ?: return@edit
      current.removeAll { it.id == id }
      prefs[Keys.ITEMS_JSON] = toJson(current)
    }
  }

  suspend fun clearUnpinned() {
    context.yakaSettingsDataStore.edit { prefs ->
      val current = prefs[Keys.ITEMS_JSON]?.let { parseJson(it) } ?: emptyList()
      prefs[Keys.ITEMS_JSON] = toJson(current.filter { it.isPinned })
    }
  }

  suspend fun clearAll() {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.ITEMS_JSON] = "[]"
    }
  }

  companion object {
    const val MAX_CLIP_LENGTH = 2000

    fun sortItems(items: List<ClipboardItem>): List<ClipboardItem> =
      items.sortedWith(compareByDescending<ClipboardItem> { it.isPinned }.thenByDescending { it.timestampMs })

    fun enforceRetention(items: List<ClipboardItem>, limit: Int): List<ClipboardItem> {
      val safeLimit = limit.coerceAtLeast(1)
      val pinned = items.filter { it.isPinned }
      val unpinned = items.filterNot { it.isPinned }.take(safeLimit)
      return sortItems(pinned + unpinned)
    }

    internal fun toJson(items: List<ClipboardItem>): String {
      val array = JSONArray()
      items.forEach { item ->
        array.put(
          JSONObject().apply {
            put("id", item.id)
            put("text", item.text)
            put("ts", item.timestampMs)
            put("pin", item.isPinned)
          }
        )
      }
      return array.toString()
    }

    internal fun parseJson(json: String): List<ClipboardItem> =
      runCatching {
        val array = JSONArray(json)
        buildList {
          for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val text = obj.optString("text").trim()
            if (text.isNotEmpty()) {
              add(
                ClipboardItem(
                  id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                  text = text,
                  timestampMs = obj.optLong("ts", 0L),
                  isPinned = obj.optBoolean("pin", false),
                )
              )
            }
          }
        }
      }.getOrDefault(emptyList())
  }
}
