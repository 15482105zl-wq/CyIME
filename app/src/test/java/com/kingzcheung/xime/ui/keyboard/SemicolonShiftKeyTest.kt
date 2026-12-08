package com.kingzcheung.xime.ui.keyboard

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SemicolonShiftKeyTest {
    @Test
    fun shiftBecomesIngOnlyWhileAFinalIsAwaited() {
        // 空闲、打完一个音节时 Shift 照旧；打了声母（或零声母的 o）等韵母时是 ing。
        assertFalse(awaitsDoublePinyinFinal(""))
        assertTrue(awaitsDoublePinyinFinal("b"))
        assertTrue(awaitsDoublePinyinFinal("o"))
        assertFalse(awaitsDoublePinyinFinal("b;"))
        assertTrue(awaitsDoublePinyinFinal("b;g"))
        assertFalse(awaitsDoublePinyinFinal("b;gr"))
        // 手动分隔符不算键。
        assertTrue(awaitsDoublePinyinFinal("b;'g"))
        assertFalse(awaitsDoublePinyinFinal("b;'gr"))
    }

    /**
     * 12-08 统一辅助码入口：各布局（含 26 键、14 键、九键和无 Shift 自建布局）统一在候选栏右侧显示「辅」芯片，
     * 不再占用 Shift 键或九键「符」键。
     */
    @Test
    fun auxChipShowsOnCandidateBarAcrossSupportedLayoutsWhileComposing() {
        assertFalse(auxCodeChipShown(auxEnabled = true, layoutSupports = true, isAsciiMode = false,
            isComposing = false, inputText = "", auxCodeOpen = false))
        assertTrue(auxCodeChipShown(auxEnabled = true, layoutSupports = true, isAsciiMode = false,
            isComposing = true, inputText = "hc", auxCodeOpen = false))
        assertTrue(auxCodeChipShown(auxEnabled = true, layoutSupports = true, isAsciiMode = false,
            isComposing = true, inputText = "74", auxCodeOpen = false))
        assertTrue(auxCodeChipShown(auxEnabled = true, layoutSupports = true, isAsciiMode = false,
            isComposing = false, inputText = "", auxCodeOpen = true))
        assertFalse(auxCodeChipShown(auxEnabled = false, layoutSupports = true, isAsciiMode = false,
            isComposing = true, inputText = "hc", auxCodeOpen = false))
        assertFalse(auxCodeChipShown(auxEnabled = true, layoutSupports = true, isAsciiMode = true,
            isComposing = true, inputText = "hc", auxCodeOpen = false))
    }
}
