package com.kingzcheung.xime.keyboard

/**
 * 智能整理（豆包式面板入口，boss 2026-12-10 19:44 定）：目标是“把一段话用 AI 优化”——
 * 点一下先判断：有必要优化就优化，没必要就提示“表达很清晰，无需整理”，原文不动
 * （判断见 [hasSubstantiveChange]，调用方 [XimeInputMethodService.runSmartCleanup]）。
 *
 * 现实约束：本地没有能改写段落的生成模型（联想是 n-gram，翻译是翻译模型，都改写不了段落），
 * 所以现在先按规则版做（下述 1-4 条），不联网、不瞎编、不改原意：
 * 1. 去语气词：嗯、啊、额、呃、哦这类口头禅。成串的（嗯嗯、啊啊、呃呃、嗯啊）整串去掉；
 *    单个的只去独立成词的（句首、句尾、逗号等标点两边），夹在词里的不动，
 *    避免把“金额”“名额”这类真词改坏；句末的语气助词（如“好啊”的啊）也留着，宁可少改、不改错。
 * 2. 去重复：同一个词隔着逗号/空格又说一遍的，留一遍；同一个较长的词（3-4 字）紧挨着又说一遍，
 *    留一遍；“这个这个”“那个那个”这类指示词重复也去掉。2 字的紧挨重复不动，
 *    看看/天天/人人是真词，动了就改错意思了。
 * 3. 标点空格规范：行尾空格、行内多余空格、标点前的空格、中文标点后跟中文时的空格、
 *    重复逗号/句号压成一个、去掉后残留的行首标点。
 * 4. 连续空行压成一个，首尾空行去掉。
 *
 * 真要 AI 改写，要么走云端模型（跟本地路线冲突），要么另外塞一个小模型（包会变大），等 boss 定。
 * 在那之前不要自己偷偷接云端。
 */
fun cleanupText(text: String): String {
    if (text.isEmpty()) return text
    var out = text
    // 去语气词、去重复：循环两遍，处理去掉后新拼出来的重复（如三遍“我觉得”）。
    repeat(2) {
        // 成串的语气词整串去掉（嗯嗯、啊啊、呃呃、嗯啊……），位置不限。
        out = out.replace(Regex("[嗯啊额呃哦]{2,}"), "")
        // 单个语气词只去独立成词的：句首的（后面跟标点/空白/结尾），以及标点两边的。
        out = out.replace(Regex("^[嗯啊额呃哦](?=[，。！？、；：\\s]|$)"), "")
        out = out.replace(Regex("(?<=[，。！？、；：\\s])[嗯啊额呃哦](?=[，。！？、；：\\s]|$)"), "")
        // 同一个词隔着逗号/空格又说一遍，留一遍（如“我觉得，我觉得很好”）。
        out = out.replace(Regex("([\\u4e00-\\u9fa5]{1,4})[，,、\\s]+\\1"), "$1")
        // 指示词重复（这个这个、那个那个、这样这样），留一遍。
        out = out.replace(Regex("([这那][\\u4e00-\\u9fa5])\\1"), "$1")
        // 同一个较长的词（3-4 字）紧挨着又说一遍，留一遍（如“我觉得我觉得很好”）。
        out = out.replace(Regex("([\\u4e00-\\u9fa5]{3,4})\\1"), "$1")
    }
    // 逐行：标点空格规范 + 空行压缩（行尾空格、行内多余空格的原有逻辑保留）。
    val lines = out.split('\n')
    val deduped = mutableListOf<String>()
    var blankRun = 0
    for (raw in lines) {
        // 行尾空格去掉；行内连续空格压成一个（只压跟在非空格后面的，行首缩进不动）。
        var line = raw.trimEnd().replace(Regex("(?<=\\S) {2,}"), " ")
        // 标点前的空格去掉；中文标点后跟中文时的空格去掉；重复逗号/句号压成一个；行首残留的标点去掉。
        line = line.replace(Regex("\\s+([，。！？、；：])"), "$1")
            .replace(Regex("([，。！？、；：])\\s+(?=[\\u4e00-\\u9fa5])"), "$1")
            .replace(Regex("，{2,}"), "，")
            .replace(Regex("。{2,}"), "。")
            .replace(Regex("^[，。！？、；：]+"), "")
        if (line.isBlank()) {
            blankRun++
            if (blankRun > 1) continue
        } else {
            blankRun = 0
        }
        deduped.add(line)
    }
    return deduped.joinToString("\n").trim('\n')
}

/**
 * 这次整理有没有实质改动：只动了空白字符的算没改动。
 * 调用方据此决定是替换原文，还是提示“表达很清晰，无需整理”。
 */
fun hasSubstantiveChange(before: String, after: String): Boolean =
    before.filterNot { it.isWhitespace() } != after.filterNot { it.isWhitespace() }
