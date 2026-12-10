package com.kingzcheung.xime.ui.keyboard

import com.kingzcheung.xime.keyboard.ToolbarButton
import com.kingzcheung.xime.keyboard.ToolbarButtonItem
import org.junit.Assert.assertEquals
import org.junit.Test

/** 简繁开关按当前状态显示文字，其它按钮不受影响（全角/半角开关已随精简改版砍掉，改测简繁）。 */
class WidthToggleLabelTest {
    @Test fun widthToggleShowsTheCurrentState() {
        val traditional = ToolbarButtonItem.Builtin(ToolbarButton.TRADITIONAL)
        assertEquals("繁体输入", traditional.stateLabel(active = true))
        assertEquals("简体输入", traditional.stateLabel(active = false))
        val emoji = ToolbarButtonItem.Builtin(ToolbarButton.EMOJI)
        assertEquals(emoji.label, emoji.stateLabel(active = true))
        assertEquals(emoji.label, emoji.stateLabel(active = false))
    }
}
