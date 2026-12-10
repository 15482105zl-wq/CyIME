package com.kingzcheung.xime.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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

    @Test fun removesFillers() {
        assertEquals("我今天去买了个东西", cleanupText("嗯，我今天去买了个东西"))
        assertEquals("这个，明天再说", cleanupText("这个，嗯，明天再说"))
        assertEquals("好的", cleanupText("嗯嗯，好的"))
        assertEquals("我今天，去买了个东西", cleanupText("我今天，呃，去买了个东西"))
        assertEquals("好痛", cleanupText("啊啊啊好痛"))
    }

    @Test fun keepsRealWordsWithFillerChars() {
        // 金额、名额里的额是真词，看看/天天是真词，不能动。
        assertEquals("金额是100", cleanupText("金额是100"))
        assertEquals("有一个名额", cleanupText("有一个名额"))
        assertEquals("看看风景", cleanupText("看看风景"))
        assertEquals("天天向上", cleanupText("天天向上"))
        assertEquals("好啊", cleanupText("好啊"))
    }

    @Test fun removesRepeats() {
        assertEquals("我觉得很好", cleanupText("我觉得，我觉得很好"))
        assertEquals("这个东西挺好的", cleanupText("这个这个东西挺好的"))
        assertEquals("我觉得很好", cleanupText("我觉得我觉得很好"))
    }

    @Test fun hasSubstantiveChangeIgnoresWhitespaceOnly() {
        assertFalse(hasSubstantiveChange("我觉得 ", "我觉得"))
        assertTrue(hasSubstantiveChange("嗯，我觉得", "我觉得"))
        assertFalse(hasSubstantiveChange("你好，世界！", "你好，世界！"))
    }
}
