package com.kingzcheung.xime.ui.settings

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.kingzcheung.xime.settings.InputLanguage
import com.kingzcheung.xime.settings.LanguagePreferences
import com.kingzcheung.xime.settings.SettingsPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 日语整套随 2026-12-10 精简改版砍掉：语言列表里没有日语，已存的日语也不再算启用，
 * 日语专用的设置项（长音键、假名方向提示、日文汉字）从搜索里消失。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class JapaneseSettingsVisibilityTest {
    private val ctx get() = ApplicationProvider.getApplicationContext<Context>()

    @Test fun japaneseIsNeverOnEvenWhenStored() {
        assertFalse(LanguagePreferences.japaneseOn(ctx))
        SettingsPreferences.getPrefsPublic(ctx).edit()
            .putStringSet(LanguagePreferences.KEY, setOf("zh", InputLanguage.JAPANESE.id)).commit()
        assertFalse(LanguagePreferences.japaneseOn(ctx))
        assertFalse(InputLanguage.JAPANESE in LanguagePreferences.enabled(ctx))
    }

    @Test fun nineKeyPageSummaryHasNoKanaHints() {
        assertEquals("中英混输、拂动选字母、双字母键", LayoutInputCategory.Nine.description)
    }

    @Test fun searchHasNoJapaneseOnlyItems() {
        val titles = SettingsSearchIndex.map { it.title }.toSet()
        assertFalse(titles.contains("长音键"))
        assertFalse(titles.contains("假名方向提示"))
        assertFalse(titles.contains("拂动与假名提示"))
        assertFalse(titles.contains("日文汉字"))
        // 拂动圆盘九键、14 键也用：照常列出。
        assertTrue(searchSettings("拂动 圆盘").any { it.title == "拂动时显示方向圆盘" })
    }
}
