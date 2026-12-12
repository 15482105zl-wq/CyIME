package com.kingzcheung.xime.ui.keyboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex

/**
 * 按住说话的面板（豆包式，2026-12-10 精简改版；设计板第 2 帧；boss 2026-12-11 11:24 定右按钮为“发送或换行”，取代 19:41 的“锁定”）：
 * 顶部是跟随音量的波形，中间是两个大按钮——左“撤回输入”、右“发送”或“换行”（按输入框的回车动作定），下面居中写提示（滑到哪边就写哪边的松手提示）。
 * 面板盖住键区、不接触摸：手指已经按在空格上，手势照旧由空格键自己算（滑到哪边按钮、松手结算）；
 * 右边松手走 onVoiceHoldNewline：结束本次语音，最终结果上屏后，输入框动作是发送、前往、搜索就执行它，否则补一个换行。左撤回不动。
 * 锁状态机保留，但不再从右按钮进入。
 *
 * 两个按钮是滑过去松手触发，不是点按：按住说话时手指本来就在空格上，点按够不着。
 * 滑到按钮上时按钮高亮（强调色填满），松手按它结算；中间直上是取消，按钮优先。
 */
@Composable
internal fun SpaceVoiceHoldPanel(
    state: SpaceVoiceLockState?,
    accent: Color,
    surface: Color,
    textColor: Color,
    isDark: Boolean,
    /** 右边大按钮是不是“发送”（和松手结算同一规则）：输入框动作是发送、前往、搜索时 true，否则写“换行”。 */
    rightIsSend: Boolean = false,
    modifier: Modifier = Modifier,
) {
    if (state == null) return
    // 入场要柔和：整块盖住键区的面板 140ms 淡入看着像“啪”地弹出来，改成 220ms 淡入 + 内容轻微上浮回正；
    // 退出 160ms 淡出，不生硬消失。只动出现/消失动画，面板内容、按钮和手势逻辑不动。
    val shown by animateFloatAsState(if (state.holding) 1f else 0f,
        if (state.holding) tween(220, easing = FastOutSlowInEasing) else tween(160, easing = FastOutSlowInEasing),
        label = "voiceHoldPanelShown")
    if (!state.holding && shown <= 0.01f) return
    val density = LocalDensity.current
    val risePx = with(density) { 12.dp.toPx() }
    Box(modifier.then(Modifier.fillMaxSize().zIndex(30f)
        .background(surface.copy(alpha = 0.88f * shown))
        .graphicsLayer { alpha = shown }
        .testTag("space-voice-hold-panel")),
        contentAlignment = Alignment.TopCenter) {
        Column(Modifier.fillMaxSize()
            .graphicsLayer {
                val settle = 0.97f + 0.03f * shown
                scaleX = settle
                scaleY = settle
                translationY = (1f - shown) * risePx
            },
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(20.dp))
            // 顶部音量波形：30 根竖条，中部高、两端矮，高度跟随实时音量。
            VoiceHoldWaveform(Modifier.testTag("space-voice-hold-waveform"))
            Spacer(Modifier.weight(1f))
            // 两个大按钮：各占一半宽，贴左右边缘，分别向外倾斜 5°。
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(26.dp)) {
                HoldActionButton("撤回输入", armed = state.holdAction == -1, tiltDegrees = -5f,
                    accent = accent, textColor = textColor, isDark = isDark,
                    modifier = Modifier.weight(1f).testTag("space-voice-hold-retract"))
                HoldActionButton(if (rightIsSend) "发送" else "换行", armed = state.holdAction == 1, tiltDegrees = 5f,
                    accent = accent, textColor = textColor, isDark = isDark,
                    modifier = Modifier.weight(1f).testTag("space-voice-hold-lock"))
            }
            Spacer(Modifier.height(22.dp))
            Text(when (state.holdAction) {
                -1 -> "松手撤回"
                1 -> if (rightIsSend) "松手发送" else "松手换行"
                else -> "松手结束"
            }, color = if (isDark) Color(0xFF9AA3AD) else Color(0xFF8B939E),
                fontSize = 15.sp, lineHeight = (15 * 1.2f).sp,
                modifier = Modifier.testTag("space-voice-hold-release-hint"))
            Spacer(Modifier.weight(1f))
        }
    }
}

/** 两个大按钮共用的样子：半透明蓝灰底、深色大字；滑到时强调色填满、白字。 */
@Composable
private fun HoldActionButton(
    label: String,
    armed: Boolean,
    tiltDegrees: Float,
    accent: Color,
    textColor: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val idleBg = if (isDark) Color(0xFF46586A).copy(alpha = 0.6f) else Color(0xFFA8C4DB).copy(alpha = 0.55f)
    val shape = if (tiltDegrees < 0) RoundedCornerShape(topStart = 0.dp, topEnd = 44.dp, bottomEnd = 44.dp, bottomStart = 0.dp)
        else RoundedCornerShape(topStart = 44.dp, topEnd = 0.dp, bottomEnd = 0.dp, bottomStart = 44.dp)
    Box(modifier.then(Modifier.height(86.dp)
        .graphicsLayer { rotationZ = tiltDegrees }
        .background(if (armed) accent else idleBg, shape)),
        contentAlignment = Alignment.Center) {
        Text(label, color = if (armed) Color.White else textColor,
            fontSize = 20.sp, lineHeight = (20 * 1.2f).sp, maxLines = 1)
    }
}

/** 顶部音量波形：30 根竖条，蓝绿到蓝渐变，中部最高、两端渐矮；高度跟随实时音量（没声时停在 30% 高，不用无限动画，免得测试里时钟等不到空闲）。 */
private val VOICE_WAVE_BASE = listOf(7, 10, 13, 10, 15, 18, 13, 20, 16, 22, 18, 24, 20, 26, 22, 20, 25, 19, 23, 17, 21, 15, 19, 13, 16, 11, 14, 9, 11, 8)

@Composable
private fun VoiceHoldWaveform(modifier: Modifier = Modifier) {
    val levelSource = LocalKeyGapLightVoice.current
    Box(modifier.then(Modifier.fillMaxWidth().height(52.dp).drawBehind {
        val barW = 4.dp.toPx()
        val gap = 4.5.dp.toPx()
        val count = VOICE_WAVE_BASE.size
        val totalW = count * barW + (count - 1) * gap
        val startX = (size.width - totalW) / 2f
        val level = (levelSource?.invoke() ?: 0f).coerceIn(0f, 1f)
        VOICE_WAVE_BASE.forEachIndexed { i, base ->
            val barH = (base * 1.45f * (0.3f + 0.7f * level)).dp.toPx().coerceAtLeast(2.dp.toPx())
            val x = startX + i * (barW + gap)
            val y = (size.height - barH) / 2f
            drawRoundRect(
                color = lerp(Color(0xFF22B8D8), Color(0xFF2F7FE0), i / (count - 1).toFloat()),
                topLeft = Offset(x, y), size = Size(barW, barH),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f))
        }
    }))
}
