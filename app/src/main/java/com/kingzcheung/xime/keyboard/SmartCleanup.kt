package com.kingzcheung.xime.keyboard

/**
 * 智能整理（豆包式面板入口）只做最保守的本地文本整理，不动语义、不改标点、不联网：
 * 1. 每行行尾空格去掉（行首缩进保留）；
 * 2. 行内连续两个以上半角空格压成一个（行首的不动）；
 * 3. 连续空行压成一个空行，首尾空行去掉。
 *
 * 豆包的智能整理在真机上到底还做什么，待 boss 实机核实后再调整（见精简改版方案）；
 * 这里先只做上面三件不会改错字面意思的事。
 */
fun cleanupText(text: String): String {
    if (text.isEmpty()) return text
    val lines = text.split('\n')
    val deduped = mutableListOf<String>()
    var blankRun = 0
    for (raw in lines) {
        // 行尾空格去掉；行内连续空格压成一个（只压跟在非空格后面的，行首缩进不动）。
        val line = raw.trimEnd().replace(Regex("(?<=\\S) {2,}"), " ")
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
