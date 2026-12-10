package com.kingzcheung.xime.keyboard

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.twotone.Assignment
import androidx.compose.material.icons.twotone.EmojiEmotions
import androidx.compose.material.icons.twotone.KeyboardAlt
import androidx.compose.material.icons.twotone.LastPage
import androidx.compose.material.icons.twotone.Paid
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.twotone.Tune
import androidx.compose.material.icons.outlined.Gesture
import androidx.compose.material.icons.twotone.Mic
import androidx.compose.material.icons.twotone.Settings
import androidx.compose.material.icons.twotone.PictureInPictureAlt
import androidx.compose.material.icons.twotone.Smartphone
import androidx.compose.material.icons.twotone.Padding
import androidx.compose.material.icons.twotone.Explore
import androidx.compose.material.icons.twotone.SwipeRight
import androidx.compose.material.icons.twotone.Translate
import androidx.compose.material.icons.twotone.BugReport
import androidx.compose.material.icons.twotone.Bookmarks
import androidx.compose.material.icons.twotone.AutoAwesome
import androidx.compose.material.icons.twotone.EmojiObjects
import androidx.compose.material.icons.twotone.Send
import androidx.compose.material.icons.twotone.HelpOutline
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.ui.graphics.vector.ImageVector

enum class ToolbarButton(
    val id: String,
    val label: String,
    val icon: ImageVector
) {
    EMOJI("emoji", "表情", Icons.TwoTone.EmojiEmotions),
    CLIPBOARD("clipboard", "剪贴板", Icons.AutoMirrored.TwoTone.Assignment),
    SCHEMA("schema", "键盘选择", Icons.TwoTone.KeyboardAlt),
    SYMBOL("symbol", "符号", Icons.TwoTone.Paid),
    // 保留已保存的旧 ID，悬浮模式统一在键盘调节中设置。
    FLOAT("float", "键盘调节", Icons.TwoTone.Tune),
    HANDWRITING_LOOKUP("handwriting_lookup", "手写找字", Icons.Outlined.Gesture),
    VOICE("voice", "语音输入", Icons.TwoTone.Mic),
    // 以下原为菜单专属；工具栏与菜单共用一组入口，可放在任一处或不使用。
    SETTINGS("settings", "更多设置", Icons.TwoTone.Settings),
    // 豆包式面板新增的内置入口（2026-12-10 精简改版）：翻译原来是插件按钮，
    // 改内置后点开离线翻译插件（com.kingzcheung.xime.plugin.translate，离线模型）；在线的 AI 改写翻译另走剪贴板长按。
    SMART_CLEANUP("smart_cleanup", "智能整理", Icons.TwoTone.AutoAwesome),
    SUPER_PREDICTION("super_prediction", "超级联想", Icons.TwoTone.EmojiObjects),
    TRANSLATE("translate", "翻译", Icons.TwoTone.Translate),
    SPEAK_SEND("speak_send", "说完即发", Icons.TwoTone.Send),
    HELP("help", "帮助与反馈", Icons.TwoTone.HelpOutline),
    // 通用扫码（2026-12-10 精简改版第三轮）：复用配对扫码的相机链路，链接用浏览器打开、其余复制。
    // 豆包式面板两页 4×2 共 16 格已满，不进 DEFAULT_MENU；用户可在“定制工具栏”里加上。
    SCAN("scan", "扫码", Icons.Outlined.QrCodeScanner),
    FLOATING("floating", "悬浮", Icons.TwoTone.PictureInPictureAlt),
    ONE_HANDED("one_handed", "单手模式", Icons.TwoTone.Smartphone),
    // 切换当前方案的输出字形；注音使用独立的简体设置。
    // 键盘上按当前状态显示“繁体”或“简体”（见 [stateLabel]）；图标随状态换「简」或「繁」（TraditionalGlyphIcons.kt、ToolbarButtonIcon）。
    TRADITIONAL("traditional", "简繁", SimplifiedGlyphIcon),
    // 布局手势开关：只在对应布局里出现（见 LayoutGestureMenuItems.kt），其他布局自动隐藏。
    T9_FLICK("t9_flick", "九键拂动", Icons.TwoTone.SwipeRight),
    FLICK_DISC("flick_disc", "拂动圆盘", Icons.TwoTone.Explore),
    // 「问题反馈」：点一下开始录日志，再点结束并打开填问题的页面（feedback/Feedbacks）。
    // 不在默认菜单里；第一次在「问题反馈」页开始记录时放进菜单一次。
    FEEDBACK_LOG("feedback_log", "记录日志", Icons.TwoTone.BugReport),
    // 常用语（11-29 群友：要像讯飞那样工具栏一点就是自己收藏的内容）：打开剪贴板，直接在排在最前的分组上。
    // 不另存一套：常用语就是剪贴板分组里的记录，清空剪贴板时分组的不删。不在默认工具栏，「排列」里可加。
    PHRASES("phrases", "常用语", Icons.TwoTone.Bookmarks),
    ARRANGE("arrange", "定制工具栏", Icons.TwoTone.Padding);

    companion object {
        // 豆包式快览行（默认工具栏）：只放最常用的几个；面板里同样有这些入口（豆包也两处都放）。
        // 仅在用户还没有保存工具栏偏好时使用，保留已有选择及顺序。
        val DEFAULT_VISIBLE = linkedSetOf(TRADITIONAL, CLIPBOARD, SMART_CLEANUP, PHRASES, TRANSLATE, EMOJI)

        /** 豆包式面板默认两页 4×2、共 16 项，按豆包顺序；「定制工具栏」排第 7（第一页末尾）。 */
        val DEFAULT_MENU = listOf(
            VOICE, EMOJI, SCHEMA, SMART_CLEANUP, PHRASES, CLIPBOARD, ARRANGE, HANDWRITING_LOOKUP,
            SUPER_PREDICTION, TRANSLATE, TRADITIONAL, FLOAT, ONE_HANDED, SPEAK_SEND, SETTINGS, HELP,
        )
        /** 布局手势开关：默认排在菜单的“排列”之前（见 QuickActionLayout.defaultMenu），每个布局只显示适用的一两个。 */
        val LAYOUT_GESTURES = listOf(T9_FLICK, FLICK_DISC)
        /** 开关类入口：菜单中显示开/关状态，工具栏中开启时高亮。 */
        val TOGGLES = setOf(FLOATING, ONE_HANDED, TRADITIONAL, SPEAK_SEND) + LAYOUT_GESTURES

        val CUSTOMIZABLE = entries.toList()

        /** 已移除的旧版“固定内容”（quick_phrase）并入剪贴板。 */
        private const val LEGACY_QUICK_PHRASE = "quick_phrase"

        /**
         * 已移除的全选、复制、粘贴、段首、段尾入口（用户 2026-10-31：编辑面板里都有）：
         * 编辑面板已随 2026-12-10 精简改版砍掉，这几个旧 id 直接丢弃。
         */
        private val LEGACY_EDITING = setOf("select_all", "copy", "paste", "home", "end")

        fun normalizeIds(ids: List<String>): List<String> =
            ids.mapNotNull { when (it) { LEGACY_QUICK_PHRASE -> CLIPBOARD.id; in LEGACY_EDITING -> null; else -> it } }.distinct()

        fun fromId(id: String): ToolbarButton? =
            entries.find { it.id == id }
    }
}

data class ToolbarAction(
    val item: ToolbarButtonItem,
    val active: Boolean = false,
    /** 菜单里长按：打开这一项在设置里的对应页；没有对应设置时为 null。 */
    val onLongClick: (() -> Unit)? = null,
    /** 工具栏上长按弹出、滑到一项松手就选它的列表（插件按钮，如「翻译」选目标语言）；null 时没有。 */
    val pressMenu: ToolbarPressMenu? = null,
    val onClick: () -> Unit
)

/** 长按列表：[load] 在长按时才取选项（插件给的），[onChoose] 收到选中的那一项。 */
class ToolbarPressMenu(
    val load: suspend () -> PressMenuOptions?,
    val onChoose: (key: String, option: String) -> Unit,
)

/** 一组选项：[key] 是插件里这一项设置的名字，[selected] 是现在选着的。 */
data class PressMenuOptions(
    val key: String,
    val title: String,
    val options: List<String>,
    val selected: String?,
    /** 选项显示成什么（插件的 optionLabels，如「英文」→「英」）；没有的照原值画。 */
    val labels: Map<String, String> = emptyMap(),
)
