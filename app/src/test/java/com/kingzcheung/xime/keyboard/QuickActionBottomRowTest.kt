package com.kingzcheung.xime.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 键盘下方那排按钮（用户 12-01）：和工具栏、菜单共用一组入口，底部那排与两者互斥（工具栏和菜单可以放同一个入口）。 */
class QuickActionBottomRowTest {
    @Test fun eachEntryLivesInOnePlaceToolbarFirstThenBottomThenMenu() {
        val layout = QuickActionLayout.normalize(listOf("emoji", "edit"), listOf("ocr", "glass", "settings"),
            listOf("edit", "ocr", "clipboard", "clipboard"))
        assertEquals(listOf("emoji", "edit"), layout.toolbar)
        assertEquals(listOf("ocr", "clipboard"), layout.bottom)
        assertEquals(listOf("glass", "settings"), layout.menu)
    }

    @Test fun settingsInTheBottomRowStillCountsAsReachable() {
        val layout = QuickActionLayout.normalize(listOf("emoji"), listOf("glass"), listOf("settings"))
        assertEquals(listOf("glass"), layout.menu)
        assertEquals(listOf("settings"), layout.bottom)
    }

    @Test fun editorHasABottomSectionOnlyWhenTheRowIsOn() {
        val start = QuickActionLayout(listOf("emoji"), listOf("settings"), listOf("ocr"))
        val pool = listOf("emoji", "settings", "ocr", "glass")
        assertEquals(listOf("emoji", "#menu", "settings", "#bottom", "ocr", "#unused", "glass"),
            start.editorOrder(pool, withBottom = true))
        assertEquals(listOf("emoji", "#menu", "settings", "#unused", "ocr", "glass"),
            QuickActionLayout(listOf("emoji"), listOf("settings")).editorOrder(pool))
        // emoji 拖到下方那排最前，glass 拖进菜单
        val edited = listOf("#menu", "settings", "glass", "#bottom", "emoji", "ocr", "#unused")
        val layout = QuickActionLayout.fromEditorOrder(edited)
        assertEquals(emptyList<String>(), layout.toolbar)
        assertEquals(listOf("settings", "glass"), layout.menu)
        assertEquals(listOf("emoji", "ocr"), layout.bottom)
        // 没有底部那一区时照旧（旧的两区列表）
        assertEquals(QuickActionLayout(listOf("emoji"), listOf("settings")),
            QuickActionLayout.fromEditorOrder(listOf("emoji", "#menu", "settings", "#unused", "glass")))
    }

    @Test fun rowThatCannotShowFallsBackIntoTheMenuBeforeArrange() {
        val menu = listOf("settings", "glass", "arrange")
        assertEquals(listOf("settings", "glass", "ocr", "edit", "arrange"),
            QuickActionLayout.menuWithBottom(menu, listOf("blank1", "ocr", "edit", "blank2")))
        assertEquals(menu, QuickActionLayout.menuWithBottom(menu, emptyList()))
        assertEquals(listOf("settings", "ocr"), QuickActionLayout.menuWithBottom(listOf("settings"), listOf("ocr")))
    }

    @Test fun firstTimeSeedSkipsWhatIsAlreadyOnTheToolbar() {
        // 默认工具栏（豆包快览行）已有简繁、剪贴板、智能整理、常用语、翻译、表情；
        // 底部种子只剩符号还没上工具栏（拍照识别、编辑面板已随精简改版砍掉，不再进种子）
        assertEquals(listOf("symbol"),
            QuickActionLayout.seedBottom(ToolbarButton.DEFAULT_VISIBLE.map { it.id }))
        assertEquals(listOf("phrases", "clipboard", "symbol", "emoji"), QuickActionLayout.seedBottom(listOf("voice")))
    }

    @Test fun turningTheRowOffPutsItsButtonsBackIntoTheMenu() {
        val on = QuickActionLayout(listOf("emoji"), listOf("settings", "arrange"), listOf("ocr", "blank1", "phrases"))
        val off = QuickActionLayout.withoutBottom(on)
        assertEquals(listOf("emoji"), off.toolbar)
        assertEquals(listOf("settings", "ocr", "phrases", "arrange"), off.menu)
        assertTrue(off.bottom.isEmpty())
    }

    /** 在九键里排：别的键盘专用的入口在下方那排里也按原位置放回。 */
    @Test fun hiddenBottomEntriesKeepTheirPlace() {
        val saved = QuickActionLayout(listOf("emoji"), listOf("settings"), listOf("ocr", "glide", "edit"))
        val edited = QuickActionLayout(listOf("emoji"), listOf("settings"), listOf("edit", "ocr"))
        assertEquals(listOf("edit", "glide", "ocr"),
            QuickActionLayout.restoreHidden(edited, saved, setOf("glide")).bottom)
        // 菜单里直接编辑（只管工具栏和菜单）保存时底部原样
        assertEquals(saved.bottom, QuickActionLayout.restoreHidden(
            QuickActionLayout(listOf("emoji", "settings"), emptyList(), saved.bottom), saved, emptySet()).bottom)
    }
}
