package com.example.tools

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.settings.yakaSettingsDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

data class EmojiHistoryState(
  val recent: List<String> = emptyList(),
  val favorites: List<String> = emptyList(),
  val counts: Map<String, Int> = emptyMap(),
) {
  val frequent: List<String>
    get() = counts.entries.sortedByDescending { it.value }.map { it.key }.take(24)
}

/** Local DataStore storage for recently used, frequently used, and favorite emojis. */
class EmojiHistoryManager(private val context: Context) {

  private object Keys {
    val RECENT_JSON = stringPreferencesKey("emoji_recent_json")
    val FAVORITES_JSON = stringPreferencesKey("emoji_favorites_json")
    val COUNTS_JSON = stringPreferencesKey("emoji_counts_json")
  }

  val stateFlow: Flow<EmojiHistoryState> =
    context.yakaSettingsDataStore.data.map { prefs ->
      EmojiHistoryState(
        recent = parseStringList(prefs[Keys.RECENT_JSON]),
        favorites = parseStringList(prefs[Keys.FAVORITES_JSON]),
        counts = parseCounts(prefs[Keys.COUNTS_JSON]),
      )
    }

  suspend fun recordUsed(emoji: String) {
    if (emoji.isBlank()) return
    context.yakaSettingsDataStore.edit { prefs ->
      val recent = parseStringList(prefs[Keys.RECENT_JSON]).toMutableList()
      recent.remove(emoji)
      recent.add(0, emoji)
      prefs[Keys.RECENT_JSON] = toJsonArray(recent.take(MAX_RECENT))

      val counts = parseCounts(prefs[Keys.COUNTS_JSON]).toMutableMap()
      counts[emoji] = (counts[emoji] ?: 0) + 1
      val trimmedCounts =
        counts.entries
          .sortedByDescending { it.value }
          .take(MAX_TRACKED)
          .associate { it.key to it.value }
      prefs[Keys.COUNTS_JSON] = toJsonObject(trimmedCounts)
    }
  }

  suspend fun toggleFavorite(emoji: String) {
    if (emoji.isBlank()) return
    context.yakaSettingsDataStore.edit { prefs ->
      val favorites = parseStringList(prefs[Keys.FAVORITES_JSON]).toMutableList()
      if (!favorites.remove(emoji)) {
        favorites.add(0, emoji)
      }
      prefs[Keys.FAVORITES_JSON] = toJsonArray(favorites.take(MAX_FAVORITES))
    }
  }

  suspend fun clearHistory() {
    context.yakaSettingsDataStore.edit { prefs ->
      prefs.remove(Keys.RECENT_JSON)
      prefs.remove(Keys.COUNTS_JSON)
      prefs.remove(Keys.FAVORITES_JSON)
    }
  }

  companion object {
    private const val MAX_RECENT = 24
    private const val MAX_FAVORITES = 32
    private const val MAX_TRACKED = 64

    private fun toJsonArray(items: List<String>): String = JSONArray(items).toString()

    private fun parseStringList(raw: String?): List<String> =
      if (raw.isNullOrBlank()) emptyList()
      else
        runCatching {
          val arr = JSONArray(raw)
          buildList {
            for (i in 0 until arr.length()) {
              arr.optString(i).takeIf { it.isNotEmpty() }?.let(::add)
            }
          }
        }.getOrDefault(emptyList())

    private fun toJsonObject(map: Map<String, Int>): String =
      JSONObject().apply { map.forEach { (k, v) -> put(k, v) } }.toString()

    private fun parseCounts(raw: String?): Map<String, Int> =
      if (raw.isNullOrBlank()) emptyMap()
      else
        runCatching {
          val obj = JSONObject(raw)
          buildMap {
            obj.keys().forEach { key ->
              val count = obj.optInt(key, 0)
              if (count > 0) put(key, count)
            }
          }
        }.getOrDefault(emptyMap())
  }
}
