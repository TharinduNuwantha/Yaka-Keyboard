package com.example.tools

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class LaunchableApp(
  val packageName: String,
  val label: String,
  val icon: Bitmap? = null,
)

/**
 * Queries launchable applications using the minimal `<queries>` manifest intent (no QUERY_ALL_PACKAGES)
 * and launches selected apps cleanly. Results are cached in memory per session to prevent typing lag.
 */
class AppSearchManager(private val context: Context) {

  private var cachedApps: List<LaunchableApp>? = null

  suspend fun loadLaunchableApps(forceRefresh: Boolean = false): List<LaunchableApp> {
    cachedApps?.let { if (!forceRefresh) return it }
    val loaded =
      withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent =
          Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
        val resolveInfos =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
          } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
          }
        resolveInfos
          .mapNotNull { info ->
            val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
            val label = info.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
            val bitmap = runCatching { drawableToBitmap(info.loadIcon(pm), 96) }.getOrNull()
            LaunchableApp(packageName = pkg, label = label, icon = bitmap)
          }
          .distinctBy { it.packageName }
          .sortedBy { it.label.lowercase() }
      }
    cachedApps = loaded
    return loaded
  }

  fun filterApps(apps: List<LaunchableApp>, query: String, limit: Int = 12): List<LaunchableApp> {
    val clean = query.trim().lowercase()
    if (clean.isEmpty()) return apps.take(limit)
    return apps
      .filter { it.label.lowercase().contains(clean) || it.packageName.lowercase().contains(clean) }
      .take(limit)
  }

  fun launchApp(packageName: String): Boolean =
    runCatching {
      val launchIntent =
        context.packageManager.getLaunchIntentForPackage(packageName)?.apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } ?: return false
      context.startActivity(launchIntent)
      true
    }.getOrDefault(false)

  fun releaseCache() {
    cachedApps = null
  }

  private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, sizePx, sizePx)
    drawable.draw(canvas)
    return bitmap
  }
}
