package ir.ramin00542.boxmaking.feature.finance.presentation.list

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.compactAxisMoneyText
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.finance.domain.model.ChartAxisScale
import ir.ramin00542.boxmaking.feature.finance.domain.model.MonthlyFinancePoint
import kotlin.math.abs
import kotlin.math.max

/**
 * بوم رسم نمودار ماهانه و لمس/کشیدن افقی روی ماه‌ها؛ از
 * MonthlyChart جدا شده است. رنگ‌ها و واحد پول همان مقادیر
 * قبلی‌اند و انتخاب ماه با [onSelectedIndexChange] برگردانده می‌شود.
 */
@Composable
internal fun MonthlyChartCanvas(
    points: List<MonthlyFinancePoint>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    axis: ChartAxisScale,
    chartHeight: Dp,
) {
    val salesColor = WorkshopColors.Kraft
    val expenseColor = WorkshopColors.Danger
    val profitColor = WorkshopColors.Ok
    val lineColor = WorkshopColors.Line
    val mutedColor = WorkshopColors.Muted
    val highlightColor = WorkshopColors.KraftSoft
    val unit = LocalCurrencyUnit.current
    val textMeasurer = rememberTextMeasurer()
    val selectedPoint = points.getOrNull(selectedIndex)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(chartHeight)
            .semantics {
                contentDescription =
                    "نمودار شش ماه اخیر: فروش، خرج‌ها و سود خالص؛ " +
                        "ستون سبز فروش، ستون قرمز خرج‌ها و ستون " +
                        "سبز یا قرمز سود خالص است و محور مبلغ " +
                        "به ${unit.label} خوانده می‌شود" +
                        (selectedPoint?.let {
                            "؛ ماه انتخاب‌شده ${it.label} با سود " +
                                it.profit.toMoneyText(unit)
                        } ?: "")
            }
            .pointerInput(points.size) {
                if (points.isEmpty()) return@pointerInput
                fun indexAt(x: Float): Int {
                    // سمت چپ نمودار جای برچسب محور است و گروه‌های
                    // ماه در بقیه عرض‌اند؛ ماه قدیمی سمت راست است.
                    val axisGutter = 62.dp.toPx()
                    val plotWidth = (size.width - axisGutter)
                        .coerceAtLeast(1f)
                    val groupWidth = plotWidth / points.size
                    val fromRight = size.width - x
                    return (fromRight / groupWidth).toInt()
                        .coerceIn(0, points.size - 1)
                }
                awaitPointerEventScope {
                    while (true) {
                        val down = awaitPointerEvent(PointerEventPass.Initial)
                            .changes.firstOrNull { it.pressed }
                            ?: continue
                        val start = down.position
                        var scrubbing = false
                        var vertical = false
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull {
                                it.id == down.id
                            } ?: break
                            val dx = change.position.x - start.x
                            val dy = change.position.y - start.y
                            if (!scrubbing && !vertical) {
                                when {
                                    abs(dx) > viewConfiguration.touchSlop &&
                                        abs(dx) > abs(dy) -> scrubbing = true
                                    abs(dy) > viewConfiguration.touchSlop &&
                                        abs(dy) >= abs(dx) -> vertical = true
                                }
                            }
                            if (scrubbing) {
                                onSelectedIndexChange(indexAt(change.position.x))
                                // فقط حرکت افقی روی نمودار مصرف می‌شود؛
                                // اسکرول عمودی و کشیدن تب دست نمی‌خورد.
                                change.consume()
                            }
                            if (!change.pressed) {
                                if (!scrubbing && !vertical) {
                                    onSelectedIndexChange(indexAt(change.position.x))
                                }
                                break
                            }
                        }
                    }
                }
            },
    ) {
        if (points.isEmpty()) return@Canvas
        val axisGutter = 62.dp.toPx()
        val plotLeft = axisGutter
        val plotRight = size.width
        val plotWidth = (plotRight - plotLeft).coerceAtLeast(1f)
        val topY = 10.dp.toPx()
        val bottomY = size.height - 10.dp.toPx()
        val span = (axis.maxPositiveToman + axis.maxNegativeToman)
            .toFloat()
        val zeroY = if (span <= 0f) {
            (topY + bottomY) / 2f
        } else {
            topY + (bottomY - topY) *
                (axis.maxPositiveToman.toFloat() / span)
        }
        // جای عمودی هر مبلغ با مقیاس یکدست هر دو طرف خط صفر.
        fun yFor(valueToman: Long): Float {
            if (span <= 0f) return zeroY
            val perToman = (bottomY - topY) / span
            return zeroY - valueToman.toFloat() * perToman
        }
        val groupWidth = plotWidth / points.size
        // پس‌زمینه گروه ماه انتخاب‌شده تا چشم همان ماه را دنبال کند.
        val selectedStart = plotRight - groupWidth * (selectedIndex + 1)
        drawRoundRect(
            color = highlightColor,
            topLeft = Offset(selectedStart + 2.dp.toPx(), 0f),
            size = Size(groupWidth - 4.dp.toPx(), size.height),
            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
        )
        // خط‌های راهنمای محور و برچسب فشرده هر خط؛ خط صفر روشن‌تر
        // و ضخیم‌تر است تا سود منفی زیر آن روشن دیده شود.
        val labelStyle = TextStyle(
            color = mutedColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
        )
        axis.tickValuesToman.forEach { tick ->
            val y = yFor(tick)
            val isZero = tick == 0L
            drawLine(
                color = lineColor.copy(alpha = if (isZero) 1f else 0.55f),
                start = Offset(plotLeft, y),
                end = Offset(plotRight, y),
                strokeWidth = if (isZero) 2.5f else 1f,
            )
            val label = compactAxisMoneyText(tick, unit)
            val measured = textMeasurer.measure(
                text = AnnotatedString(label),
                style = labelStyle,
                maxLines = 1,
            )
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    x = (plotLeft - 6.dp.toPx() - measured.size.width)
                        .coerceAtLeast(0f),
                    y = (y - measured.size.height / 2f)
                        .coerceIn(0f, size.height - measured.size.height),
                ),
            )
        }
        // خط راهنمای عمودی مرکز ماه انتخاب‌شده.
        val selectedCenter = selectedStart + groupWidth / 2f
        drawLine(
            color = salesColor.copy(alpha = 0.45f),
            start = Offset(selectedCenter, topY),
            end = Offset(selectedCenter, bottomY),
            strokeWidth = 1.5f,
        )
        val barWidth = groupWidth / 5f
        points.forEachIndexed { index, point ->
            // در راست‌چین ماه تازه سمت راست است؛ گروه‌ها از راست چیده می‌شوند.
            val groupStart = plotRight - groupWidth * (index + 1)
            val alpha = if (index == selectedIndex) 1f else 0.42f
            val values = listOf(
                point.sales to salesColor,
                point.expenses to expenseColor,
                point.profit to if (point.profit < 0) {
                    expenseColor
                } else {
                    profitColor
                },
            )
            values.forEachIndexed { barIndex, (value, color) ->
                // مقدار صفر ستون ندارد؛ حداقل ارتفاع ستون واقعی با
                // dp است تا در تراکم‌های مختلف یکی دیده شود.
                if (value == 0L) return@forEachIndexed
                val x = groupStart + barWidth * (barIndex + 1)
                val minHeight = 3.dp.toPx()
                val corner = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                val valueY = yFor(value)
                val barTop = minOf(zeroY, valueY)
                val barHeight = max(minHeight, abs(zeroY - valueY))
                    .coerceAtMost(
                        if (value > 0) zeroY - topY else bottomY - zeroY,
                    )
                drawRoundRect(
                    color = color.copy(alpha = alpha),
                    topLeft = Offset(
                        x,
                        if (value > 0) {
                            zeroY - barHeight
                        } else {
                            barTop
                        },
                    ),
                    size = Size(barWidth * 0.82f, barHeight),
                    cornerRadius = corner,
                )
                // نقطه سر ستون‌های ماه انتخاب‌شده برای خواندن دقیق.
                if (index == selectedIndex) {
                    drawCircle(
                        color = color,
                        radius = 3.5.dp.toPx(),
                        center = Offset(
                            x + barWidth * 0.41f,
                            if (value > 0) {
                                zeroY - barHeight
                            } else {
                                zeroY + barHeight
                            },
                        ),
                    )
                }
            }
        }
    }
}
