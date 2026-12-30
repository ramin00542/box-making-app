package ir.ramin00542.boxmaking.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * ستون قابل مرتب‌کردن با کشیدن، الهام از dnd kit و پیاده‌سازی بومی:
 * ردیف کشیده‌شده با انگشت حرکت می‌کند و وقتی از وسط ردیف همسایه رد
 * شد جایشان عوض می‌شود؛ همسایه با منحنی Carbon نرم جا باز می‌کند و
 * بقیه ردیف‌ها تکان نمی‌خورند. ترتیب تازه همان لحظه با [onMove]
 * به صاحب داده خبر داده می‌شود تا ذخیره و جمع‌ها همیشه درست بمانند.
 *
 * [content] برای هر ردیف یک Modifier دسته می‌گیرد؛ همان را روی دسته
 * کشیدن بگذار تا فقط از دسته کشیده شود و اسکرول فرم خراب نشود.
 * کشیدن با نگه‌داشتن طولانی دسته شروع می‌شود تا اسکرول عمودی فرم
 * ژست را از دسته نگیرد.
 */
@Composable
fun <T> DragReorderColumn(
    items: List<T>,
    itemKey: (T) -> Long,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit,
    modifier: Modifier = Modifier,
    spacing: Dp = 14.dp,
    content: @Composable (item: T, index: Int, dragHandle: Modifier) -> Unit,
) {
    val density = LocalDensity.current
    val spacingPx = with(density) { spacing.roundToPx() }
    val heights = remember { mutableStateMapOf<Long, Int>() }
    val shiftAnims = remember { mutableStateMapOf<Long, Animatable<Float, *>>() }
    var draggingKey by remember { mutableStateOf<Long?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()
    // آخرین فهرست و 콜‌بک بدون راه‌اندازی دوباره ژست کشیدن.
    val currentItems by rememberUpdatedState(items)
    val currentOnMove by rememberUpdatedState(onMove)

    fun shiftAnim(key: Long): Animatable<Float, *> =
        shiftAnims.getOrPut(key) { Animatable(0f) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        items.forEachIndexed { index, item ->
            val rowKey = itemKey(item)
            key(rowKey) {
                val isDragging = draggingKey == rowKey
                val shift = (shiftAnims[rowKey]?.value ?: 0f).toInt()
                val dragHandle = Modifier
                    .semantics { contentDescription = "کشیدن برای جابه‌جایی ردیف" }
                    .pointerInput(rowKey) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = {
                                draggingKey = rowKey
                                dragOffset = 0f
                            },
                            onDragEnd = {
                                draggingKey = null
                                dragOffset = 0f
                            },
                            onDragCancel = {
                                draggingKey = null
                                dragOffset = 0f
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragOffset += dragAmount.y
                                // تا وقتی مرکز ردیف از وسط همسایه رد شده،
                                // جابه‌جایی ادامه دارد؛ هر بار فقط یک خانه.
                                // هر رویداد کشیدن فقط یک جابه‌جایی؛ حلقه با
                                // فهرست کهنه جابه‌جایی را برمی‌گرداند.
                                var moved = true
                                while (moved) {
                                    moved = false
                                    val list = currentItems
                                    val currentIndex =
                                        list.indexOfFirst { itemKey(it) == rowKey }
                                    if (currentIndex < 0) break
                                    val ownHeight = heights[rowKey] ?: break
                                    if (dragOffset > 0 && currentIndex < list.lastIndex) {
                                        val neighbor = list[currentIndex + 1]
                                        val neighborKey = itemKey(neighbor)
                                        val neighborHeight =
                                            heights[neighborKey] ?: break
                                        if (dragOffset > minOf((neighborHeight + spacingPx) / 2f, with(density) { 96.dp.toPx() })) {
                                            currentOnMove(currentIndex, currentIndex + 1)
                                            dragOffset -= neighborHeight + spacingPx
                                            // همسایه از جای قبلی‌اش نرم به
                                            // جای تازه می‌لغزد و جا باز می‌کند.
                                            val anim = shiftAnim(neighborKey)
                                            scope.launch {
                                                anim.snapTo((ownHeight + spacingPx).toFloat())
                                                anim.animateTo(
                                                    0f,
                                                    WorkshopMotion.reorderSpec(),
                                                )
                                            }
                                            moved = false
                                        }
                                    } else if (dragOffset < 0 && currentIndex > 0) {
                                        val neighbor = list[currentIndex - 1]
                                        val neighborKey = itemKey(neighbor)
                                        val neighborHeight =
                                            heights[neighborKey] ?: break
                                        if (dragOffset < -minOf((neighborHeight + spacingPx) / 2f, with(density) { 96.dp.toPx() })) {
                                            currentOnMove(currentIndex, currentIndex - 1)
                                            dragOffset += neighborHeight + spacingPx
                                            val anim = shiftAnim(neighborKey)
                                            scope.launch {
                                                anim.snapTo(-(ownHeight + spacingPx).toFloat())
                                                anim.animateTo(
                                                    0f,
                                                    WorkshopMotion.reorderSpec(),
                                                )
                                            }
                                            moved = false
                                        }
                                    }
                                }
                            },
                        )
                    }
                Box(
                    modifier = Modifier
                        .onSizeChanged { heights[rowKey] = it.height }
                        .offset {
                            IntOffset(
                                x = 0,
                                y = if (isDragging) dragOffset.roundToInt() else shift,
                            )
                        }
                        .zIndex(if (isDragging) 1f else 0f)
                        .graphicsLayer {
                            if (isDragging) {
                                scaleX = 1.015f
                                scaleY = 1.015f
                                shadowElevation = 10f
                            }
                        },
                ) {
                    content(item, index, dragHandle)
                }
            }
        }
    }
}

/** دسته کشیدن ردیف: شش نقطه برداری، بدون ایموجی و بدون دارایی بیرونی. */
@Composable
fun DragHandleDots(modifier: Modifier = Modifier) {
    val color = WorkshopColors.Muted
    Canvas(modifier = modifier.size(width = 18.dp, height = 26.dp)) {
        val radius = 2.6.dp.toPx()
        val columnGap = 8.dp.toPx()
        val rowGap = 8.dp.toPx()
        for (column in 0..1) {
            for (row in 0..2) {
                drawCircle(
                    color = color,
                    radius = radius,
                    center = Offset(
                        x = radius + column * columnGap,
                        y = radius + row * rowGap,
                    ),
                )
            }
        }
    }
}
