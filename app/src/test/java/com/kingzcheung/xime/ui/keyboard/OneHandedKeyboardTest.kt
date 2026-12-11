package com.kingzcheung.xime.ui.keyboard

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kingzcheung.xime.keyboard.QuickActionLayout
import com.kingzcheung.xime.keyboard.ToolbarButton
import com.kingzcheung.xime.settings.SettingsPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = Application::class)
class OneHandedKeyboardTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before fun clean() {
        SettingsPreferences.getPrefsPublic(app).edit().clear().commit()
    }

    @Test fun narrowPhoneRightDockedShowsLeftSideControls() {
        val state = resolveOneHandedSideState(
            hostWidthDp = 412f,
            cardLeftDp = 82f,
            cardRightDp = 412f,
        )
        assertEquals(OneHandedEmptySideMode.SIDE_CONTROLS, state.mode)
        assertEquals(OneHandedSide.RIGHT, state.dockedSide)
        assertEquals(0f, state.railLeftDp, 0.01f)
        assertEquals(82f, state.railWidthDp, 0.01f)
    }

    @Test fun narrowPhoneLeftDockedShowsRightSideControls() {
        val state = resolveOneHandedSideState(
            hostWidthDp = 412f,
            cardLeftDp = 0f,
            cardRightDp = 330f,
        )
        assertEquals(OneHandedEmptySideMode.SIDE_CONTROLS, state.mode)
        assertEquals(OneHandedSide.LEFT, state.dockedSide)
        assertEquals(330f, state.railLeftDp, 0.01f)
        assertEquals(82f, state.railWidthDp, 0.01f)
    }

    @Test fun centeredOrFullWidthKeyboardHasNoSideControls() {
        val centered = resolveOneHandedSideState(hostWidthDp = 412f, cardLeftDp = 41f, cardRightDp = 371f)
        assertEquals(OneHandedEmptySideMode.NONE, centered.mode)
        assertNull(centered.dockedSide)

        val full = resolveOneHandedSideState(hostWidthDp = 412f, cardLeftDp = 0f, cardRightDp = 412f)
        assertEquals(OneHandedEmptySideMode.NONE, full.mode)
        assertNull(full.dockedSide)
    }

    @Test fun wideTabletDockedKeyboardLeavesEmptySideForHostPassthrough() {
        val state = resolveOneHandedSideState(
            hostWidthDp = 1280f,
            cardLeftDp = 800f,
            cardRightDp = 1280f,
        )
        assertEquals(OneHandedEmptySideMode.HOST_PASSTHROUGH, state.mode)
        assertEquals(OneHandedSide.RIGHT, state.dockedSide)
    }

    @Test fun unfoldedFoldableWithVerticalHingeStaysWithinOneHalfPanel() {
        val fold = KeyboardFold(
            left = 396f,
            top = 0f,
            right = 404f,
            bottom = 400f,
            windowWidth = 800f,
            windowHeight = 400f,
            vertical = true,
            halfOpened = false,
        )
        val target = computeOneHandedTarget(
            availableWidthDp = 800,
            preferredSide = OneHandedSide.RIGHT,
            fold = fold,
        )
        assertNotNull(target)
        assertEquals(OneHandedSide.RIGHT, target!!.dockedSide)
        assertEquals(OneHandedEmptySideMode.HOST_PASSTHROUGH, target.mode)
        assertTrue(target.widthDp <= 396)
    }

    @Test fun ultraNarrowWindowFallsBackToFullWidth() {
        val target = computeOneHandedTarget(availableWidthDp = 280, preferredSide = OneHandedSide.RIGHT)
        assertNull(target)
    }

    @Test fun mirroredOffsetSwitchesSidesSymmetrically() {
        val (leftOff, leftSide) = mirroredOneHandedOffsetX(availableWidthDp = 412, cardWidthDp = 330, currentOffsetX = 41)
        assertEquals(-41, leftOff)
        assertEquals(OneHandedSide.LEFT, leftSide)

        val (rightOff, rightSide) = mirroredOneHandedOffsetX(availableWidthDp = 412, cardWidthDp = 330, currentOffsetX = -41)
        assertEquals(41, rightOff)
        assertEquals(OneHandedSide.RIGHT, rightSide)
    }

    @Test fun manualOneHandedToolbarButtonIsRemovedAndStrippedFromSavedMenus() {
        assertNull(ToolbarButton.fromId("one_handed"))
        val defaultMenu = QuickActionLayout.defaultMenu(emptyList())
        assertEquals(defaultMenu.indexOf(ToolbarButton.FLOAT.id) + 1, defaultMenu.indexOf(ToolbarButton.ONE_HANDED.id))
        assertEquals(SettingsRoutes.KeyboardResize, menuSettingsEntry(ToolbarButtonItem.Builtin(ToolbarButton.ONE_HANDED))?.target)

        // 豆包式迁移：模拟老版本存过的布局（没走新版保存，迁移旗标没置）：第一次读按豆包顺序重排，之后不再动。
        SettingsPreferences.getPrefsPublic(app).edit()
            .putString("toolbar_buttons", "voice")
            .putString("menu_buttons", "settings,floating,sound,arrange")
            .commit()
        val migrated = SettingsPreferences.getMenuButtons(app)
        assertEquals(ToolbarButton.DEFAULT_MENU.map { it.id }, migrated)
        assertEquals(ToolbarButton.DEFAULT_VISIBLE.map { it.id }, SettingsPreferences.getToolbarButtons(app))

        // 迁移后用户再改，第二次读不再重排。
        SettingsPreferences.setQuickActions(app, QuickActionLayout(listOf("voice"), listOf("settings", "sound", "arrange")))
        assertEquals(listOf("settings", "sound", "arrange"), SettingsPreferences.getMenuButtons(app))
    }

    @Test fun fixedMoveSnapsNarrowKeyboardToLeftAndRightEdges() {
        val bounds = ResizeRect(0f, 0f, 412f, 600f)
        val initial = ResizeRect(41f, 200f, 371f, 490f)

        val moveLeft = FixedKeyboardMoveGesture(initial, bounds, 12f)
        val leftSnapped = moveLeft.move(-32f)
        assertEquals(0f, leftSnapped.left, 0.001f)
        assertEquals(330f, leftSnapped.right, 0.001f)

        val moveRight = FixedKeyboardMoveGesture(initial, bounds, 12f)
        val rightSnapped = moveRight.move(32f)
        assertEquals(412f, rightSnapped.right, 0.001f)
        assertEquals(82f, rightSnapped.left, 0.001f)
    }
}
