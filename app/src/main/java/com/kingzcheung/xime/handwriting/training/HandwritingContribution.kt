package com.kingzcheung.xime.handwriting.training

import android.content.Context
import org.json.JSONObject
import java.util.UUID

/**
 * 「贡献手写样本」：公开版里按题目写字（每人随机，见 [prompts]），写好的样本分享成文件给作者，用来训练手写模型。
 * 上传已移除，只剩分享。
 *
 * - 只收这一页写的字；输入法手写板平时写的内容不经过这里，也不会被保存或上传。
 * - 样本存在 app 私有目录 `files/handwriting_contribute/`，和训练模式的样本分开。
 * - 每条样本带一个本机随机生成的 `writer`（不含任何账号或设备标识），用来把同一个人写的字归在一起。
 * - 分享前要先同意一次「样本用于训练 CyIME 手写模型」（CC0 许可）。
 */
object HandwritingContribution {
    /** 样本目录和进度存储名，传给 [TrainingSampleStore]。 */
    const val STORE_NAME = "handwriting_contribute"

    const val LICENSE = "CC0-1.0"
    const val LICENSE_URL = "https://creativecommons.org/publicdomain/zero/1.0/deed.zh-hans"
    const val CONSENT_TEXT = "分享的是贡献页选定的手写样本，包括题目、笔迹与时间、画布、识别结果（如有）、随机书写人编号、机型和应用版本。日常输入不会随样本发送。"
    const val LICENSE_TEXT = "我有权贡献这些样本，同意按 CC0 1.0 将其贡献至公共领域。样本可公开，任何人可复制、修改、再发布或商用。已经授予的许可无法撤回。"

    internal fun licensedSample(line: String): String =
        JSONObject(line).put("license", LICENSE).toString()

    private const val ASSET = "handwriting/contribute_prompts.tsv"
    private const val PREFS = "handwriting_contribute"

    /**
     * 这个人的题：常用字、生僻字、两字词按 [writerId] 打乱穿插，每个人不一样，几千道写不完（见 [ContributePromptDeck]）。
     * contribute_prompts.tsv 里缺数据的常用字排在前面几轮；题库读不到时只出这 150 道固定题。
     */
    fun prompts(context: Context): List<TrainingPrompt> {
        val fixed = asset(context, ASSET) { parse(it) }
        return runCatching {
            val pools = asset(context, ContributePromptDeck.POOL_ASSET) { ContributePromptDeck.pools(fixed, it) }
            ContributePromptDeck.handwriting(pools, ContributePromptDeck.seedOf(writerId(context)))
        }.getOrElse { fixed }
    }

    private fun <T> asset(context: Context, name: String, read: (Sequence<String>) -> T): T =
        context.assets.open(name).bufferedReader(Charsets.UTF_8).useLines(read)

    internal fun parse(lines: Sequence<String>): List<TrainingPrompt> = lines.mapNotNull { line ->
        if (line.isBlank() || line.startsWith("#")) return@mapNotNull null
        val cols = line.split('\t')
        if (cols.size < 2 || cols[1].isBlank()) return@mapNotNull null
        val kind = cols[0].trim()
        val text = cols[1].trim()
        TrainingPrompt(
            id = "contribute:$kind:$text",
            type = TrainingPromptType.Chinese,
            label = text,
            source = "contribute",
            hint = cols.getOrNull(2)?.trim()?.ifEmpty { null },
            kind = kind,
        )
    }.toList()

    /** 本机随机生成、只用于给样本分组的书写人编号。 */
    fun writerId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.getString("writer", null)?.let { return it }
        val id = UUID.randomUUID().toString().replace("-", "").take(16)
        prefs.edit().putString("writer", id).apply()
        return id
    }

    fun consented(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("accepted_license", null) == LICENSE

    fun setConsented(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("accepted_license", LICENSE).apply()
    }



    /**
     * 自用包里「手写训练」一页两用：记住上次停在贡献题还是训练题库，下次进来接着写。
     * 没切换过时进训练题库，顶栏就是题库分类（中文汉字、英语、日语…）；11-08 改成默认进贡献题后，
     * 一进来只见「贡献手写样本」、看不到分类（用户 11-09：「没有分类选择了」），改回。
     */
    fun lastOpened(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("last_opened", false)

    fun setLastOpened(context: Context, contribute: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("last_opened", contribute).apply()
    }

    /** 贡献页选的「写什么」（随机、常用字、少用字、词语、自己输入），下次进来照旧。 */
    fun choice(context: Context): ContributePromptDeck.Choice {
        val name = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("choice", null)
        return ContributePromptDeck.Choice.entries.firstOrNull { it.name == name } ?: ContributePromptDeck.Choice.Random
    }

    fun setChoice(context: Context, choice: ContributePromptDeck.Choice) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("choice", choice.name).apply()
    }

    /** 「自己输入」填的字词，原样存着。 */
    fun ownText(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("own_text", null).orEmpty()

    fun setOwnText(context: Context, text: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("own_text", text).apply()
    }

    /** 「一段话」填的那段话，原样存着。 */
    fun paragraphText(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("paragraph_text", null).orEmpty()

    fun setParagraphText(context: Context, text: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("paragraph_text", text).apply()
    }

    /** 「随机」以外各类写到第几题（随机的位置沿用原来存的那份，升级后接着写）。 */
    fun position(context: Context, choice: ContributePromptDeck.Choice): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("pos_${choice.name}", 0)

    fun setPosition(context: Context, choice: ContributePromptDeck.Choice, index: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("pos_${choice.name}", index).apply()
    }

}
