package com.kingzcheung.xime.ui.keyboard

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 数字符号合并页（2026-12-10 精简改版第三轮，豆包式「数字符号键合并」）：
 * 数字和常用符号同一页，不用来回翻。开着开关时 123 和 !@# 都进这一页；关着分开两页。
 * 排法：前三排每排 3 个数字 + 4 个常用符号；底排是返回、0、点、符号、空格、删除、回车。
 * 符号和常用符号页同一套全角/半角（中文模式出全角、英文模式出半角）。
 */
private val mergedRow1 = listOf(
    SymbolKey("，", ","), SymbolKey("。", "."), SymbolKey("？", "?"), SymbolKey("！", "!"))
private val mergedRow2 = listOf(
    SymbolKey("、", ","), SymbolKey("：", ":"), SymbolKey("；", ";"), SymbolKey("“", "\""))
private val mergedRow3 = listOf(
    SymbolKey("”", "\""), SymbolKey("（", "("), SymbolKey("）", ")"), SymbolKey("＊", "*"))

@Composable
fun MergedNumberSymbolLayout(
    onKeyPress: (String) -> Unit,
    isAsciiMode: Boolean,
    keyBackgroundColor: Color,
    keyTextColor: Color,
    specialKeyBackgroundColor: Color,
    keyboardBackgroundColor: Color = Color.Transparent,
    shadowEnabled: Boolean = true,
    shadowElevation: Dp = 1.dp,
    shadowShapeRadius: Dp = 8.dp,
    keyCornerRadius: Dp = 8.dp,
    keySpacingX: Dp? = null,
    keySpacingY: Dp? = null,
    modifier: Modifier = Modifier,
    onKeyPressDown: ((String) -> Unit)? = null,
    specialKeyTextColor: Color = Color.White,
    /** 回车键动作名（换行、发送、搜索等），与主键盘同一来源，决定回车键图标。 */
    enterKeyText: String = "确定",
) {
    CompositionLocalProvider(
        LocalKeyCornerRadius provides keyCornerRadius,
        LocalKeyVisualPadding provides PaddingValues(
            horizontal = keySpacingX ?: 2.dp,
            vertical = keySpacingY ?: 2.dp,
        ),
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(bottom = KeyboardGridBottomMargin),
        ) {
            val digitRows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"))
            val symbolRows = listOf(mergedRow1, mergedRow2, mergedRow3)
            digitRows.forEachIndexed { index, digits ->
                Row(Modifier.fillMaxWidth().weight(1f)) {
                    digits.forEach { digit ->
                        KeyButton(
                            text = digit, isTypingKey = true, onClick = { onKeyPress(digit) },
                            backgroundColor = keyBackgroundColor, textColor = keyTextColor,
                            modifier = Modifier.weight(1f).testTag("merged-digit:$digit"),
                            onPress = { onKeyPressDown?.invoke(digit) },
                            shadowEnabled = shadowEnabled, shadowElevation = shadowElevation,
                            shadowShapeRadius = shadowShapeRadius, fontSize = KeyboardKeyMetrics.LabelSize,
                        )
                    }
                    symbolRows[index].forEach { sym ->
                        val ch = if (isAsciiMode) sym.ascii else sym.full
                        KeyButton(
                            text = ch, onClick = { onKeyPress(ch) },
                            backgroundColor = keyBackgroundColor, textColor = keyTextColor,
                            modifier = Modifier.weight(1f),
                            onPress = { onKeyPressDown?.invoke(ch) },
                            shadowEnabled = shadowEnabled, shadowElevation = shadowElevation,
                            shadowShapeRadius = shadowShapeRadius, fontSize = KeyboardKeyMetrics.LabelSize,
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth().weight(1f)) {
                KeyButton(
                    text = LocalTextModeLabel.current, onClick = { onKeyPress("abc") },
                    backgroundColor = specialKeyBackgroundColor, textColor = specialKeyTextColor,
                    modifier = Modifier.weight(1.2f),
                    onPress = { onKeyPressDown?.invoke("abc") },
                    shadowEnabled = shadowEnabled, shadowElevation = shadowElevation,
                    shadowShapeRadius = shadowShapeRadius, fontSize = 14.sp,
                )
                KeyButton(
                    text = "0", isTypingKey = true, onClick = { onKeyPress("0") },
                    backgroundColor = keyBackgroundColor, textColor = keyTextColor,
                    modifier = Modifier.weight(1f).testTag("merged-zero"),
                    onPress = { onKeyPressDown?.invoke("0") },
                    shadowEnabled = shadowEnabled, shadowElevation = shadowElevation,
                    shadowShapeRadius = shadowShapeRadius, fontSize = KeyboardKeyMetrics.LabelSize,
                )
                KeyButton(
                    text = ".", onClick = { onKeyPress(".") },
                    backgroundColor = keyBackgroundColor, textColor = keyTextColor,
                    modifier = Modifier.weight(1f),
                    onPress = { onKeyPressDown?.invoke(".") },
                    shadowEnabled = shadowEnabled, shadowElevation = shadowElevation,
                    shadowShapeRadius = shadowShapeRadius, fontSize = KeyboardKeyMetrics.LabelSize,
                )
                KeyButton(
                    text = "符号", onClick = { onKeyPress("symbol") },
                    backgroundColor = specialKeyBackgroundColor, textColor = specialKeyTextColor,
                    modifier = Modifier.weight(1.2f),
                    onPress = { onKeyPressDown?.invoke("symbol") },
                    shadowEnabled = shadowEnabled, shadowElevation = shadowElevation,
                    shadowShapeRadius = shadowShapeRadius, fontSize = 14.sp,
                )
                SpaceKeyButton(
                    schemaName = "空格", onClick = { onKeyPress("space") },
                    backgroundColor = keyBackgroundColor, textColor = keyTextColor,
                    modifier = Modifier.weight(2.5f),
                    onPress = { onKeyPressDown?.invoke("space") },
                    shadowEnabled = shadowEnabled, shadowElevation = shadowElevation,
                    shadowShapeRadius = shadowShapeRadius, fontSize = 14.sp,
                )
                SwipeableIconKeyButton(
                    icon = rememberVectorPainter(Icons.AutoMirrored.Filled.Backspace),
                    onClick = { onKeyPress("delete") },
                    backgroundColor = specialKeyBackgroundColor, iconColor = specialKeyTextColor,
                    modifier = Modifier.weight(1.2f),
                    swipeText = "清空", onSwipe = { onKeyPress("clear_composition") },
                    onLongClick = { onKeyPress("delete") }, onPress = { onKeyPressDown?.invoke("delete") },
                    followSymbolSwipeDirection = true,
                    upFeedback = KeyFlickFeedback.DELETE,
                    swipeUpLabel = "上滑清空", downFeedback = KeyFlickFeedback.UNDO, swipeDownLabel = "下滑撤回",
                    onSwipeUp = { onKeyPress("clear_all") }, onSwipeDown = { onKeyPress("undo_clear") },
                    distanceDelete = true,
                    shadowEnabled = shadowEnabled, shadowElevation = shadowElevation,
                    shadowShapeRadius = shadowShapeRadius,
                )
                ActionKeyButton(
                    text = enterKeyText, onClick = { onKeyPress("enter") },
                    backgroundColor = specialKeyBackgroundColor, textColor = specialKeyTextColor,
                    modifier = Modifier.weight(1.2f),
                    onPress = { onKeyPressDown?.invoke("enter") },
                    shadowEnabled = shadowEnabled, shadowElevation = shadowElevation,
                    shadowShapeRadius = shadowShapeRadius, fontSize = 14.sp,
                )
            }
        }
    }
}
