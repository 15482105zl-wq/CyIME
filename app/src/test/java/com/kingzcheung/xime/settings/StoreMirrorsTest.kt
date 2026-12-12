package com.kingzcheung.xime.settings

import com.kingzcheung.xime.model.DownloadMirrors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreMirrorsTest {
    private val sha = "a".repeat(64)
    private val ms = StoreMirrors.MODELSCOPE_STORE
    private val raw = "https://raw.githubusercontent.com/15482105zl-wq/DustOra/main/store/"
    private val cdn = "https://cdn.jsdelivr.net/gh/15482105zl-wq/DustOra@main/store/"

    @Test fun chinaReadsTheModelStoreFromModelScopeFirst() {
        // 模型目录仍走上游：国内魔搭在前，海外魔搭在最后。
        val upstreamRaw = "https://raw.githubusercontent.com/Cyletix/CyIME/main/store/"
        val upstreamCdn = "https://cdn.jsdelivr.net/gh/Cyletix/CyIME@main/store/"
        assertEquals(listOf(ms, upstreamCdn, upstreamRaw),
            StoreMirrors.orderedBases(listOf(upstreamCdn, upstreamRaw, ms), preferDomestic = true))
        assertEquals(listOf(upstreamCdn, upstreamRaw, ms),
            StoreMirrors.orderedBases(listOf(ms, upstreamCdn, upstreamRaw), preferDomestic = false))
    }

    @Test fun ownPluginPackageOnlyUsesOwnRepoRoutes() {
        val url = raw + "plugins/packages/translate-0.6.0.xipk"
        val routes = StoreMirrors.fileCandidates(url, sha, listOf(cdn, raw), preferDomestic = true)
        assertTrue(cdn + "plugins/packages/translate-0.6.0.xipk" in routes)
        assertTrue(url in routes)
        // 插件包不走上游魔搭那份拷贝。
        assertTrue(routes.none { it.startsWith(ms) })
        assertTrue(routes.all { "15482105zl-wq/DustOra" in it })
    }

    @Test fun thirdPartyFileGetsModelScopeCopyAndJsDelivr() {
        val url = "https://raw.githubusercontent.com/rime/rime-wubi/152a0d3/wubi86.dict.yaml"
        val china = StoreMirrors.fileCandidates(url, sha, emptyList(), preferDomestic = true)
        assertEquals(ms + "mirror/raw.githubusercontent.com/rime/rime-wubi/152a0d3/wubi86.dict.yaml", china.first())
        assertTrue("https://cdn.jsdelivr.net/gh/rime/rime-wubi@152a0d3/wubi86.dict.yaml" in china)
        val archive = "https://github.com/cz-archive/rime-wubi98/archive/refs/tags/1.0.0.tar.gz"
        assertEquals(ms + "mirror/github.com/cz-archive/rime-wubi98/archive/refs/tags/1.0.0.tar.gz",
            StoreMirrors.fileCandidates(archive, sha, emptyList(), preferDomestic = true).first())
    }

    /** 换线路必须能校验：没有 sha256 的文件只走原地址。 */
    @Test fun unverifiedFilesNeverSwitchRoute() {
        val url = raw + "rimes/x.zip"
        assertEquals(listOf(url), StoreMirrors.fileCandidates(url, null, listOf(ms), preferDomestic = true))
        assertEquals(listOf(url), StoreMirrors.fileCandidates(url, "", listOf(ms), preferDomestic = true))
    }

    @Test fun modelScopeIsTheDomesticRoute() {
        assertTrue(DownloadMirrors.isDomestic(ms))
        assertEquals(null, StoreMirrors.mirrorPath("https://example.com/a.zip"))
        assertEquals(null, StoreMirrors.mirrorPath("https://github.com/../etc"))
    }
}
