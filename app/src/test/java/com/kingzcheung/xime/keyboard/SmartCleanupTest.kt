package com.kingzcheung.xime.keyboard

import org.junit.Assert.assertEquals
import org.junit.Test

class SmartCleanupTest {
    @Test fun collapsesBlankLinesAndTrailingSpaces() {
        assertEquals("第一行\n\n第二行", cleanupText("第一行   \n\n\n\n第二行  "))
        assertEquals("第一行\n第二行", cleanupText("\n\n第一行\n第二行\n\n"))
    }

    @Test fun collapsesInnerSpacesButKeepsIndentation() {
        assertEquals("  缩进保留\n词  间  一个空格", cleanupText("  缩进保留\n词   间    一个空格"))
    }

    @Test fun leavesCleanTextUntouched() {
        val text = "你好，世界！\n第二行没问题。"
        assertEquals(text, cleanupText(text))
    }

    @Test fun emptyStaysEmpty() {
        assertEquals("", cleanupText(""))
    }
}
