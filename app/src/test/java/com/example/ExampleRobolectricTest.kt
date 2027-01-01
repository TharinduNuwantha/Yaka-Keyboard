package com.example

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.example.ime.KeyboardInputMethodService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // Keep pinned to 36; Robolectric 4.16.1 does not support API 37
class ExampleRobolectricTest {

  @Test
  fun brandingStringsMatchYakaKeyboard() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("Yaka Keyboard", context.getString(R.string.app_name))
    assertEquals("යකා Keyboard", context.getString(R.string.app_name_sinhala))
    assertEquals("Sinhala & English Keyboard", context.getString(R.string.app_short_desc))
    assertEquals("Productivity", context.getString(R.string.app_category))
  }

  @Test
  fun imeServiceIsProperlyRegisteredWithBindPermission() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val component = ComponentName(context.packageName, KeyboardInputMethodService::class.java.name)
    val serviceInfo =
      context.packageManager.getServiceInfo(component, PackageManager.GET_META_DATA)
    assertNotNull(serviceInfo)
    assertEquals(Manifest.permission.BIND_INPUT_METHOD, serviceInfo.permission)
    assertEquals(true, serviceInfo.exported)
    assertNotNull(serviceInfo.metaData?.getInt("android.view.im"))
  }

  @Test
  fun manifestDoesNotRequestInternetPermission() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val pkgInfo =
      context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
    val permissions = pkgInfo.requestedPermissions?.toList().orEmpty()
    assertFalse("Keyboard must remain 100% offline", permissions.contains(Manifest.permission.INTERNET))
  }

  @Test
  fun releaseIdentityAndBackupSettingsAreHardened() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val pkgInfo = context.packageManager.getPackageInfo(context.packageName, 0)
    assertEquals("1.0.0", pkgInfo.versionName)
    assertEquals(1L, pkgInfo.longVersionCode)
    val allowBackup = (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_ALLOW_BACKUP) != 0
    assertFalse("Automatic cloud backup must be disabled for privacy", allowBackup)
  }

  @Test
  fun emojiPickerContainsNoDuplicateEntriesWithinCategories() {
    com.example.ime.ui.KeyboardData.emojiCategories.forEach { category ->
      assertEquals(
        "Duplicate emoji found in ${category.label}",
        category.emojis.size,
        category.emojis.toSet().size,
      )
    }
  }
}
