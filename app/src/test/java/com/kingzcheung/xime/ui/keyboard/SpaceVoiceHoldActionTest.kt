package com.kingzcheung.xime.ui.keyboard

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * 按住说话滑到左右药丸的判定（2026-12-13 面板重做）：按手指相对空格中心的角度和距离，
 * 左右各约 35° 外算滑到那一边，和面板上圆弧、药丸的位置一致；中间直上留给上滑取消。
 * 坐标约 2.5 倍密度：最短距离 90px（36dp）、最低高度 60px（24dp），空格中心 (500, 1000)。
 */
class SpaceVoiceHoldActionTest {
    private val center = Offset(500f, 1000f)
    private fun action(finger: Offset) = spaceVoiceHoldAction(center, finger, minDistance = 90f, minUp = 60f)

    @Test fun `sliding up and to the right arms send-newline, up and to the left arms retract`() {
        assertEquals(1, action(Offset(700f, 832f)))
        assertEquals(-1, action(Offset(300f, 832f)))
        // 冲过头（滑出键盘顶边、侧边）照旧算那一边。
        assertEquals(1, action(Offset(1100f, 500f)))
        assertEquals(-1, action(Offset(-100f, 500f)))
    }

    @Test fun `straight up and inside the 35 degree cone arm nothing`() {
        assertEquals(0, action(Offset(500f, 700f)))
        // 偏离竖直方向正好约 35°（dx/up = 140/200）：还在锥内，不算。
        assertEquals(0, action(Offset(640f, 800f)))
        assertEquals(0, action(Offset(360f, 800f)))
        // 刚过 35°：算滑到那一边。
        assertEquals(1, action(Offset(641f, 800f)))
        assertEquals(-1, action(Offset(359f, 800f)))
    }

    @Test fun `too close to the center arms nothing, however diagonal`() {
        assertEquals(0, action(center))
        // 45° 方向但离中心只有约 71px：手指刚按上空格的抖动不触发。
        assertEquals(0, action(Offset(550f, 950f)))
        assertEquals(0, action(Offset(450f, 950f)))
    }

    @Test fun `sliding sideways along the bottom row arms nothing`() {
        // 横滑很远但还没高过空格多少：不误触发送/撤回。
        assertEquals(0, action(Offset(800f, 970f)))
        assertEquals(0, action(Offset(200f, 970f)))
        // 高度刚够、角度也够：算。
        assertEquals(1, action(Offset(568f, 940f)))
        assertEquals(0, action(Offset(700f, 941f)))
    }

    @Test fun `below the center arms nothing`() {
        assertEquals(0, action(Offset(800f, 1100f)))
        assertEquals(0, action(Offset(200f, 1100f)))
        assertEquals(0, action(Offset(500f, 1100f)))
    }
}
