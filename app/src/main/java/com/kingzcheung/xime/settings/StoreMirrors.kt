package com.kingzcheung.xime.settings

import android.content.Context
import com.kingzcheung.xime.model.DownloadMirrors

/**
 * 扩展商店（方案、插件）的下载线路：索引和插件包都读 DustOra 自己仓库的 `store/`，
 * jsDelivr 与 GitHub raw 互为备用，失败换下一条。插件是 Lua、能读输入，索引与
 * 包的 sha256 必须同源在本仓库，不再读上游 main（索引被换、哈希跟着换的风险）。
 *
 * - 第三方文件（GitHub 上的方案包）：上游同步脚本校验 sha256 后转存到魔搭
 *   `store/mirror/<主机>/<路径>`，这里只把魔搭当传输线路用，内容照常按本仓库
 *   索引里的 sha256 校验，不一致就换下一条，不会装进别人改过的文件。
 *   只有带 sha256 的文件才换线路。
 */
internal object StoreMirrors {
    const val MODELSCOPE_STORE = DownloadMirrors.CYIME_MODELSCOPE + "store/"
    private const val MODELSCOPE_MIRROR = MODELSCOPE_STORE + "mirror/"

    /** 本仓库 store/ 在各条线路上的前缀（与 DUSTORA_STORE_BASE_URLS 对应）。 */
    private val ownStorePrefixes = listOf(
        "https://raw.githubusercontent.com/15482105zl-wq/DustOra/main/store/",
        "https://cdn.jsdelivr.net/gh/15482105zl-wq/DustOra@main/store/",
        "https://fastly.jsdelivr.net/gh/15482105zl-wq/DustOra@main/store/",
    )

    /** 商店目录的基址按地区排序：国内线路在前，海外在后（模型目录的魔搭线路同理）。 */
    fun orderedBases(bases: List<String>, preferDomestic: Boolean): List<String> {
        val all = bases.filter { it.isNotBlank() }.map { it.trimEnd('/') + "/" }.distinct()
        val (domestic, global) = all.partition { DownloadMirrors.isDomestic(it) }
        return if (preferDomestic) domestic + global else global + domestic
    }

    fun orderedBases(context: Context, bases: List<String>): List<String> =
        orderedBases(bases, DownloadMirrors.prefersDomestic(context))

    /**
     * 一个商店文件的全部下载地址（已按地区排序）。没有 sha256 时只用原地址：换线路必须能校验内容。
     */
    fun fileCandidates(url: String, sha256: String?, storeBases: List<String>, preferDomestic: Boolean): List<String> {
        if (url.isBlank()) return emptyList()
        if (sha256.isNullOrBlank() || !sha256.trim().matches(Regex("[a-fA-F0-9]{64}"))) return listOf(url)
        val extra = mutableListOf<String>()
        val own = ownStorePrefixes.firstOrNull { url.startsWith(it) }
        if (own != null) {
            val relative = url.removePrefix(own)
            storeBases.forEach { extra += it.trimEnd('/') + "/" + relative }
        } else {
            mirrorPath(url)?.let { extra += MODELSCOPE_MIRROR + it }
            jsdelivrOf(url)?.let { extra += it }
        }
        return DownloadMirrors.candidates(url, extra, preferDomestic)
    }

    fun fileCandidates(context: Context, url: String, sha256: String?): List<String> =
        fileCandidates(url, sha256, KeysConfigHelper.loadXimeIndexConfig(context).baseUrls,
            DownloadMirrors.prefersDomestic(context))

    /** 第三方文件在魔搭里的转存路径：主机名 + 原路径（同步脚本用同一条规则）。 */
    internal fun mirrorPath(url: String): String? {
        val rest = url.substringAfter("https://", "").takeIf { it.isNotBlank() } ?: return null
        val host = rest.substringBefore('/')
        if (host !in setOf("raw.githubusercontent.com", "github.com")) return null
        val path = rest.substringAfter('/', "").substringBefore('?').substringBefore('#')
        return path.takeIf { it.isNotBlank() && ".." !in it }?.let { "$host/$it" }
    }

    /** raw.githubusercontent.com/<用户>/<仓库>/<提交>/<路径> → jsDelivr 的同一文件。 */
    internal fun jsdelivrOf(url: String): String? {
        val prefix = "https://raw.githubusercontent.com/"
        if (!url.startsWith(prefix)) return null
        val parts = url.removePrefix(prefix).split('/', limit = 4)
        if (parts.size < 4 || parts.any { it.isBlank() }) return null
        return "https://cdn.jsdelivr.net/gh/${parts[0]}/${parts[1]}@${parts[2]}/${parts[3]}"
    }
}
