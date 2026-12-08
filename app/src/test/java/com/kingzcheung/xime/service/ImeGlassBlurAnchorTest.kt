package com.kingzcheung.xime.service

import androidx.compose.ui.unit.IntOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class ImeGlassBlurAnchorTest {
    @Test fun `blur follows the keyboard when the IME window grows at the top without a new report`() {
        // Status bar hidden: the window gains 96 px at the top, the keyboard stays put on screen,
        // so it moves 96 px down inside the window. The stale bounds must move with it.
        assertEquals(IntOffset(0, 96), blurAnchorShift(IntOffset(0, 1200), IntOffset(0, 1296)))
        // Window shrinks again: blur moves back up.
        assertEquals(IntOffset(0, -96), blurAnchorShift(IntOffset(0, 1296), IntOffset(0, 1200)))
    }

    @Test fun `unchanged anchor or unknown origin keeps bounds as reported`() {
        assertEquals(IntOffset.Zero, blurAnchorShift(IntOffset(0, 1200), IntOffset(0, 1200)))
        assertEquals(IntOffset.Zero, blurAnchorShift(null, IntOffset(0, 1200)))
        assertEquals(IntOffset.Zero, blurAnchorShift(IntOffset(0, 1200), null))
    }

    @Test fun `popup screen coordinates subtract IME root screen origin and track status bar hide or show`() {
        val screenBounds = androidx.compose.ui.unit.IntRect(16, 1200, 180, 1278)
        // IME window starts below a 96 px status bar on screen: window-local y is 1200 - 96 = 1104.
        val rect = com.kingzcheung.xime.ui.keyboard.popupScreenToWindowRect(screenBounds, 0, 96)
        assertEquals(16, rect.left)
        assertEquals(1104, rect.top)
        assertEquals(180, rect.right)
        assertEquals(1182, rect.bottom)

        val measuredAt = com.kingzcheung.xime.ui.keyboard.popupScreenAnchorOrigin(0, 96)
        // Status bar hides -> rootView moves to screen y = 0 while popup stays at screen y = 1200 -> window y becomes 1200 (+96).
        val shiftWhenStatusHides = blurAnchorShift(measuredAt, com.kingzcheung.xime.ui.keyboard.popupScreenAnchorOrigin(0, 0))
        assertEquals(IntOffset(0, 96), shiftWhenStatusHides)
        assertEquals(1200, rect.top + shiftWhenStatusHides.y)
    }
}
