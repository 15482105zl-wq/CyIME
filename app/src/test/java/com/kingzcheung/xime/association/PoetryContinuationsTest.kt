package com.kingzcheung.xime.association

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** 联想诗词（2026-12-10 精简改版第三轮）：打完名句上句，联想里出下句；不是名句时不打扰。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class PoetryContinuationsTest {
    private val app get() = ApplicationProvider.getApplicationContext<Application>()

    @Test fun knownLineGivesNextLine() {
        val scores = mutableMapOf<String, Float>()
        PoetryContinuations.merge(scores, "床前明月光")
        assertEquals("疑是地上霜", scores.keys.singleOrNull())
        val seven = mutableMapOf<String, Float>()
        PoetryContinuations.merge(seven, "两个黄鹂鸣翠柳")
        assertEquals("一行白鹭上青天", seven.keys.singleOrNull())
    }

    @Test fun nonPoemContextAddsNothing() {
        val scores = mutableMapOf<String, Float>()
        PoetryContinuations.merge(scores, "今天天气不错")
        assertTrue(scores.isEmpty())
        PoetryContinuations.merge(scores, "床前明月")
        assertTrue(scores.isEmpty())
    }

    @Test fun poemLeadsTheAssociation() {
        File(app.filesDir, "user_ngram_cache.json").delete()
        val engine = NgramFusionEngine(app, UserNgramCache(app).apply { saveDelayMs = 600_000L })
        assertTrue(runBlocking { engine.initialize() })
        val row = engine.fuseCandidates("床前明月光").map { it.text }
        assertEquals("疑是地上霜", row.firstOrNull())
        val other = engine.fuseCandidates("今天天气不错").map { it.text }
        assertTrue("疑是地上霜" !in other)
    }
}
