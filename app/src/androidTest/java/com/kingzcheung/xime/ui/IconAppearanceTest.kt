package com.kingzcheung.xime.ui

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import androidx.test.platform.app.InstrumentationRegistry
import com.kingzcheung.xime.R
import com.kingzcheung.xime.settings.SettingsPreferences
import com.kingzcheung.xime.ui.theme.LauncherIcons
import com.kingzcheung.xime.ui.theme.VisualStyle
import com.kingzcheung.xime.ui.theme.VisualStyles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 桌面图标固定一个入口：旧版切换过图标的升级用户，启动迁移后只留默认入口。 */
class IconAppearanceTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    private fun launcherEntries() = context.packageManager.queryIntentActivities(
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(context.packageName), 0)

    @Test fun migrationLeavesExactlyTheDefaultEntry() {
        val pm = context.packageManager
        val legacy = ComponentName(context.packageName, LauncherIcons.LEGACY_ENTRIES.first())
        try {
            // 模拟旧版切换过图标：旧别名开着、默认入口关着。
            pm.setComponentEnabledSetting(legacy, PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP)
            pm.setComponentEnabledSetting(ComponentName(context.packageName, LauncherIcons.DEFAULT_ENTRY),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
            LauncherIcons.ensureDefaultEntry(context)
            val entries = launcherEntries()
            assertEquals(1, entries.size)
            assertEquals(LauncherIcons.DEFAULT_ENTRY, entries.single().activityInfo.name)
            assertEquals(R.mipmap.cyime_launcher_facet, entries.single().activityInfo.icon)
            assertNotNull(entries.single().loadIcon(pm))
            assertTrue(pm.getActivityInfo(
                ComponentName(context.packageName, "com.kingzcheung.xime.MainActivity"), 0).enabled)
        } finally {
            LauncherIcons.ensureDefaultEntry(context)
        }
    }

    @Test fun visualStyleChangeDoesNotTouchLauncherEntry() {
        val prefs = SettingsPreferences.getPrefsPublic(context)
        val saved = prefs.getString(SettingsPreferences.KEY_VISUAL_STYLE, null)
        try {
            SettingsPreferences.setVisualStyle(context, VisualStyle.NEON)
            assertEquals(VisualStyle.NEON, VisualStyles.current)
            val entries = launcherEntries()
            assertEquals(1, entries.size)
            assertEquals(LauncherIcons.DEFAULT_ENTRY, entries.single().activityInfo.name)
        } finally {
            if (saved == null) prefs.edit().remove(SettingsPreferences.KEY_VISUAL_STYLE).commit()
            else prefs.edit().putString(SettingsPreferences.KEY_VISUAL_STYLE, saved).commit()
            VisualStyles.current = VisualStyle.fromId(saved)
        }
    }
}
