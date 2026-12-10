package com.kingzcheung.xime.ui.menubar

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

/** Stable item identity and viewport coordinates keep a dragged card under the finger.
 * The list moves intervening items, rather than exchanging two card contents. */
@Stable
internal class DragOrderState(
    val list: LazyListState,
    initial: List<String>,
    val save: (List<String>) -> Unit,
    /** 每一行的唯一 key：默认就是 id 本身；order 里有重复 id 时调用方传区分函数（见 ToolbarCustomizeView）。 */
    var keyForIndex: (List<String>, Int) -> String = { order, index -> order[index] },
) {
    var order by mutableStateOf(initial)
    var dragging by mutableStateOf<String?>(null)
        private set
    private var original = initial
    private var hasMoved = false
    private var top by mutableFloatStateOf(0f)
    private var grabOffset = 0f
    /** 被拖的行在 order 里的下标：拖动中它保持拖起时的 key（跨区也不变），松手后复位。 */
    private var draggingIndex by mutableStateOf(-1)
    val translation: Float get() = top - (list.layoutInfo.visibleItemsInfo.firstOrNull { it.key == dragging }?.offset?.toFloat() ?: top)

    /** 当前 order 里每一行的 key（拖动中的行保持拖起时的 key，见 keyAt）。 */
    private val keys: List<String> get() = order.indices.map { keyAt(it) }
    fun keyAt(index: Int): String {
        val id = order.getOrNull(index) ?: return ""
        if (dragging != null && index == draggingIndex) return dragging
        return keyForIndex(order, index)
    }

    fun start(key: String, localY: Float? = null) {
        val item = list.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key } ?: return
        val at = keys.indexOf(key).takeIf { it >= 0 } ?: return
        original = order; hasMoved = false; dragging = key; draggingIndex = at
        top = item.offset.toFloat(); grabOffset = localY ?: item.size / 2f
    }
    fun drag(delta: Float) { hasMoved = hasMoved || delta != 0f; top += delta; moveAcrossCards() }
    private fun moveAcrossCards() {
        val key = dragging ?: return
        val pointer = top + grabOffset
        val from = draggingIndex.takeIf { it >= 0 } ?: return
        val item = list.layoutInfo.visibleItemsInfo.firstOrNull {
            it.key != key && it.key in keys && pointer >= it.offset && pointer <= it.offset + it.size
        } ?: return
        val to = keys.indexOf(item.key).takeIf { it >= 0 } ?: return
        if (to > from && pointer >= item.offset + item.size / 2f ||
                    to < from && pointer <= item.offset + item.size / 2f) {
            order = order.toMutableList().apply { add(to, removeAt(from)) }
            draggingIndex = to
        }
    }
    fun edgeSpeed(edge: Float): Float {
        if (dragging == null || !hasMoved) return 0f
        val info = list.layoutInfo
        val pointer = top + grabOffset
        return when {
            pointer < info.viewportStartOffset + edge && canScrollToward(first = true) ->
                -((info.viewportStartOffset + edge - pointer) / edge).coerceIn(0f, 1f)
            pointer > info.viewportEndOffset - edge && canScrollToward(first = false) ->
                ((pointer - info.viewportEndOffset + edge) / edge).coerceIn(0f, 1f)
            else -> 0f
        }
    }
    /** Edge scrolling stops once the end of the sortable cards is on screen. Scrolling on into the
     * rows after them (e.g. the disabled schemes) pushed the held card's slot off screen; the list then
     * disposed it, the gesture was cancelled and the card jumped back (user 11-02). */
    private fun canScrollToward(first: Boolean): Boolean {
        val key = (if (first) keys.firstOrNull() else keys.lastOrNull()) ?: return false
        val info = list.layoutInfo
        val item = info.visibleItemsInfo.firstOrNull { it.key == key } ?: return true
        return if (first) item.offset < info.viewportStartOffset
            else item.offset + item.size > info.viewportEndOffset
    }
    suspend fun scroll(pixels: Float) { list.scrollBy(pixels); moveAcrossCards() }
    fun finish() { if (dragging == null) return; dragging = null; draggingIndex = -1; if (order != original) save(order) }
    fun cancel() { if (dragging == null) return; dragging = null; draggingIndex = -1; order = original }
}

@Composable
internal fun rememberDragOrder(
    ids: List<String>,
    onSave: (List<String>) -> Unit,
    keyForIndex: (List<String>, Int) -> String = { order, index -> order[index] },
): DragOrderState {
    val list = rememberLazyListState()
    val save by rememberUpdatedState(onSave)
    val state = remember(list) { DragOrderState(list, ids) { save(it) } }
    state.keyForIndex = keyForIndex
    LaunchedEffect(ids) {
        if (state.dragging != null && ids.toSet() != state.order.toSet()) state.cancel()
        if (state.dragging == null) state.order = ids
    }
    val edge = with(LocalDensity.current) { 48.dp.toPx() }
    val speed = with(LocalDensity.current) { 600.dp.toPx() }
    LaunchedEffect(state.dragging, edge) {
        if (state.dragging == null) return@LaunchedEffect
        var previous = withFrameNanos { it }
        while (state.dragging != null) {
            val now = withFrameNanos { it }
            val seconds = ((now - previous) / 1e9f).coerceAtMost(.05f)
            previous = now
            val direction = state.edgeSpeed(edge)
            if (direction != 0f) state.scroll(direction * speed * seconds)
        }
    }
    return state
}

@Composable
internal fun LazyItemScope.dragOrderItem(state: DragOrderState, key: String, enabled: Boolean = true): Modifier {
    val active = state.dragging == key
    val offset by animateFloatAsState(if (active) state.translation else 0f,
        animationSpec = if (active) snap() else spring(), label = "cardDrop")
    // 拖着的卡片在绘制时现算位移：换位那一帧卡片已排到新位置，组合时算的位移还是旧位置的，
    // 会差一张卡片高，看着一闪一抽（#130）。松手后照旧用 offset 弹回。
    return Modifier.animateItem(placementSpec = if (active) null else spring())
        .zIndex(if (active) 1f else 0f)
        .graphicsLayer {
            translationY = if (state.dragging == key) state.translation else offset
            shadowElevation = if (active) 8.dp.toPx() else 0f
        }
        .then(if (enabled) Modifier.reorderOnLongPress(
            onStart = { state.start(key, it.y) }, onDrag = state::drag,
            onEnd = { if (state.dragging == key) state.finish() },
            onCancel = { if (state.dragging == key) state.cancel() }) else Modifier)
}
