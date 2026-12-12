package com.kingzcheung.xime.ui.theme

import android.content.pm.PackageManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherIconsTest {
    private val enabled = PackageManager.COMPONENT_ENABLED_STATE_ENABLED
    private val disabled = PackageManager.COMPONENT_ENABLED_STATE_DISABLED
    private val default = PackageManager.COMPONENT_ENABLED_STATE_DEFAULT

    @Test fun freshInstallNeedsNoMigration() {
        // 没被改过：默认入口清单里启用、旧别名清单里禁用，状态都是 DEFAULT。
        val current = (listOf(LauncherIcons.DEFAULT_ENTRY) + LauncherIcons.LEGACY_ENTRIES)
            .associateWith { default }
        assertTrue(LauncherIcons.migrationChanges(current).isEmpty())
    }

    @Test fun switchedIconMigratesBackToDefaultEntry() {
        val legacy = LauncherIcons.LEGACY_ENTRIES.first()
        val current = mapOf(LauncherIcons.DEFAULT_ENTRY to disabled, legacy to enabled)
        assertEquals(
            mapOf(LauncherIcons.DEFAULT_ENTRY to enabled, legacy to disabled),
            LauncherIcons.migrationChanges(current),
        )
    }

    @Test fun alreadyMigratedNeedsNoMigration() {
        val current = (listOf(LauncherIcons.DEFAULT_ENTRY to enabled) +
            LauncherIcons.LEGACY_ENTRIES.map { it to disabled }).toMap()
        assertTrue(LauncherIcons.migrationChanges(current).isEmpty())
    }

    @Test fun legacyEntriesCoverEveryOldAlias() {
        // 样式别名 9 个 + 主题色别名 11 个，一个都不能漏，漏了那个入口还开着。
        assertEquals(20, LauncherIcons.LEGACY_ENTRIES.size)
        assertEquals(20, LauncherIcons.LEGACY_ENTRIES.toSet().size)
        assertTrue(LauncherIcons.DEFAULT_ENTRY !in LauncherIcons.LEGACY_ENTRIES)
    }
}
