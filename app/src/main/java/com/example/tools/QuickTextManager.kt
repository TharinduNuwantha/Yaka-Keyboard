package com.example.tools

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.settings.yakaSettingsDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class TextShortcut(
  val id: String = UUID.randomUUID().toString(),
  val trigger: String,
  val expansion: String,
)

/**
 * Local DataStore-backed Quick Text Shortcuts manager supporting both Sinhala and English.
 * Comes seeded with 4 helpful Sri Lankan starter shortcuts on first install until cleared or edited.
 */
class QuickTextManager(private val context: Context) {

  private object Keys {
    val SHORTCUTS_JSON = stringPreferencesKey("quick_text_shortcuts_json")
  }

  val shortcutsFlow: Flow<List<TextShortcut>> =
    context.yakaSettingsDataStore.data.map { prefs ->
      val raw = prefs[Keys.SHORTCUTS_JSON]
      if (raw == null) defaultShortcuts() else parseJson(raw)
    }

  suspend fun addOrUpdate(shortcut: TextShortcut) {
    val cleanTrigger = shortcut.trigger.trim().lowercase()
    val cleanExpansion = shortcut.expansion.trim()
    if (cleanTrigger.isEmpty() || cleanExpansion.isEmpty()) return

    context.yakaSettingsDataStore.edit { prefs ->
      val current =
        prefs[Keys.SHORTCUTS_JSON]?.let { parseJson(it) }?.toMutableList()
          ?: defaultShortcuts().toMutableList()
      val existingIndex =
        current.indexOfFirst {
          it.id == shortcut.id || it.trigger.equals(cleanTrigger, ignoreCase = true)
        }
      val normalized = TextShortcut(id = shortcut.id, trigger = cleanTrigger, expansion = cleanExpansion)
      if (existingIndex >= 0) {
        current[existingIndex] = normalized
      } else {
        current.add(0, normalized)
      }
      prefs[Keys.SHORTCUTS_JSON] = toJson(current)
    }
  }

  suspend fun delete(id: String) {
    context.yakaSettingsDataStore.edit { prefs ->
      val current =
        prefs[Keys.SHORTCUTS_JSON]?.let { parseJson(it) }?.toMutableList()
          ?: defaultShortcuts().toMutableList()
      current.removeAll { it.id == id }
      prefs[Keys.SHORTCUTS_JSON] = toJson(current)
    }
  }

  suspend fun clearAll() {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs[Keys.SHORTCUTS_JSON] = "[]"
    }
  }

  companion object {
    fun defaultShortcuts(): List<TextShortcut> =
      listOf(
        TextShortcut(id = "default_mk", trigger = "mk", expansion = "මොකද කරන්නේ?"),
        TextShortcut(id = "default_koh", trigger = "koh", expansion = "කොහොමද?"),
        TextShortcut(id = "default_gm", trigger = "gm", expansion = "Good morning!"),
        TextShortcut(id = "default_thx", trigger = "thx", expansion = "Thank you very much."),
      )

    fun findMatches(shortcuts: List<TextShortcut>, query: String, limit: Int = 2): List<TextShortcut> {
      val clean = query.trim().lowercase()
      if (clean.isEmpty()) return emptyList()
      val exact = shortcuts.filter { it.trigger.equals(clean, ignoreCase = true) }
      if (exact.isNotEmpty()) return exact.take(limit)
      return emptyList()
    }

    internal fun toJson(items: List<TextShortcut>): String {
      val array = JSONArray()
      items.forEach { item ->
        array.put(
          JSONObject().apply {
            put("id", item.id)
            put("trigger", item.trigger)
            put("expansion", item.expansion)
          }
        )
      }
      return array.toString()
    }

    internal fun parseJson(json: String): List<TextShortcut> =
      runCatching {
        val array = JSONArray(json)
        buildList {
          for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val trigger = obj.optString("trigger").trim()
            val expansion = obj.optString("expansion").trim()
            if (trigger.isNotEmpty() && expansion.isNotEmpty()) {
              add(
                TextShortcut(
                  id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                  trigger = trigger,
                  expansion = expansion,
                )
              )
            }
          }
        }
      }.getOrDefault(emptyList())
  }
}
