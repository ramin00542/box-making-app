package ir.ramin00542.boxmaking.feature.finance.presentation.list

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.JALALI_WEEKDAY_NAMES
import ir.ramin00542.boxmaking.core.common.JalaliCalendar
import ir.ramin00542.boxmaking.core.common.checkMoneyInput
import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.common.toCompactMoneyText
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.AmountChipsRow
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSheetDragHandle
import ir.ramin00542.boxmaking.core.designsystem.component.AmountSlider
import ir.ramin00542.boxmaking.core.designsystem.component.DashedDivider
import ir.ramin00542.boxmaking.core.designsystem.component.DetailRow
import ir.ramin00542.boxmaking.core.designsystem.component.DonutChartCard
import ir.ramin00542.boxmaking.core.designsystem.component.DonutSlice
import ir.ramin00542.boxmaking.core.designsystem.component.EmptyState
import ir.ramin00542.boxmaking.core.designsystem.component.ExpenseCategoryIcon
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.GoalProgressCard
import ir.ramin00542.boxmaking.core.designsystem.component.KpiMetric
import ir.ramin00542.boxmaking.core.designsystem.component.KpiTableCard
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.SectionTitle
import ir.ramin00542.boxmaking.core.designsystem.component.StatusChip
import ir.ramin00542.boxmaking.core.designsystem.component.compactAxisMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.kpiChangeText
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopListScaffold
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.component.workshopGlass
import ir.ramin00542.boxmaking.core.designsystem.component.expenseAmountChips
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.component.jalaliDisplayText
import ir.ramin00542.boxmaking.core.designsystem.component.SettlementRingCard
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpensePaymentType
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriod
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalendarDay
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalendarEntry
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalendarEntryKind
import ir.ramin00542.boxmaking.feature.finance.domain.model.MonthlyFinancePoint
import ir.ramin00542.boxmaking.feature.finance.domain.model.UpcomingPayment
import ir.ramin00542.boxmaking.feature.finance.domain.model.UpcomingPaymentKind
import kotlin.math.abs
import kotlin.math.max

/**
 * نمودار ماهانه دقیق فروش و خرج و سود با رسم برداری خود برنامه:
 * محور مبلغ با خط‌های راهنمای کم‌رنگ و برچسب فشرده خوانا، راهنمای
 * رنگی، خط صفر روشن برای سود منفی و مقیاس یکدست هر دو طرف خط صفر
 * تا بلندی ستون‌ها گمراه نکند. با لمس یا کشیدن افقی روی ماه‌ها، ماه
 * انتخاب‌شده برجسته می‌شود و حباب مقدار دقیق و تغییر درصدی نسبت به
 * ماه قبل و فروش و خرج و سود همان ماه با رقم غلتان زنده عوض می‌شود.
 * حرکت عمودی اسکرول فهرست می‌ماند و فقط حرکت افقی غالب روی خود
 * نمودار مصرف می‌شود تا با کشیدن بین تب‌ها قاطی نشود.
 */
@Composable
internal fun MonthlyChart(points: List<MonthlyFinancePoint>) {
    val salesColor = WorkshopColors.Kraft
    val expenseColor = WorkshopColors.Danger
    val profitColor = WorkshopColors.Ok
    val lineColor = WorkshopColors.Line
    val mutedColor = WorkshopColors.Muted
    val highlightColor = WorkshopColors.KraftSoft
    val unit = LocalCurrencyUnit.current
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    // ماه جاری (آخرین نقطه) پیش‌فرض انتخاب است؛ با عوض‌شدن داده
    // انتخاب به ماه جاری برمی‌گردد تا عدد کهنه نماند.
    var selectedIndex by remember(points) {
        mutableStateOf((points.size - 1).coerceAtLeast(0))
    }
    val selectedPoint = points.getOrNull(selectedIndex)
    val previous = points.getOrNull(selectedIndex - 1)
    val maxPositive = points.maxOfOrNull {
        max(max(it.sales, it.expenses), it.profit)
    }?.coerceAtLeast(0L) ?: 0L
    val maxNegative = points.maxOfOrNull {
        max(max(-it.sales, -it.expenses), -it.profit)
    }?.coerceAtLeast(0L) ?: 0L
    val axis = remember(maxPositive, maxNegative) {
        FinanceCalculator.chartAxisScale(maxPositive, maxNegative)
    }
    // با فونت بزرگ گوشی نمودار بلندتر می‌شود تا برچسب محور و ماه‌ها
    // روی هم نیفتند و بریده نشوند.
    val chartHeight = (218f * density.fontScale.coerceIn(1f, 1.35f)).dp
    WorkshopCard {
        SectionTitle(text = "نمودار شش ماه اخیر: فروش، خرج‌ها و سود خالص")
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "روی ماه‌ها بکش یا بزن تا مقدار دقیق همان ماه را " +
                "ببینی؛ برچسب محور به ${unit.label} است.",
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            LegendDot(color = salesColor, text = "فروش")
            LegendDot(color = expenseColor, text = "خرج‌ها")
            LegendDot(color = profitColor, text = "سود خالص")
        }
        selectedPoint?.let { point ->
            Spacer(modifier = Modifier.height(12.dp))
            // حباب مقدار دقیق ماه انتخاب‌شده با تغییر سود نسبت به ماه قبل.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(WorkshopColors.Surface2)
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ماه ${point.label}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = WorkshopColors.KraftDeep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (previous == null) {
                            "ماه قبل در نمودار نیست؛ تغییر درصدی ندارد."
                        } else {
                            "سود نسبت به ماه ${previous.label}: " +
                                kpiChangeText(
                                    FinanceCalculator.changePercent(
                                        point.profit,
                                        previous.profit,
                                    ),
                                )
                        },
                        color = WorkshopColors.Muted,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (point.profit < 0) {
                            "زیان خالص"
                        } else {
                            "سود خالص"
                        },
                        color = WorkshopColors.Muted,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                    )
                    RollingMoneyText(
                        amountToman = point.profit,
                        unit = unit,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (point.profit < 0) {
                            WorkshopColors.Danger
                        } else {
                            WorkshopColors.Ok
                        },
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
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
                                    selectedIndex = indexAt(change.position.x)
                                    // فقط حرکت افقی روی نمودار مصرف می‌شود؛
                                    // اسکرول عمودی و کشیدن تب دست نمی‌خورد.
                                    change.consume()
                                }
                                if (!change.pressed) {
                                    if (!scrubbing && !vertical) {
                                        selectedIndex = indexAt(change.position.x)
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
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 62.dp),
        ) {
            // ردیف راست‌چین از راست چیده می‌شود و گروه‌های نمودار هم
            // ماه قدیمی را سمت راست می‌گذارند؛ برچسب‌ها با همان ترتیب
            // نقاط می‌آیند تا زیر ستون خودشان باشند، نه برعکس. پدینگ
            // سمت چپ همان جای برچسب محور است.
            points.forEachIndexed { index, point ->
                Text(
                    text = point.label,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .semantics { selected = index == selectedIndex }
                        .clickable { selectedIndex = index }
                        .padding(vertical = 12.dp),
                    color = if (index == selectedIndex) {
                        WorkshopColors.KraftDeep
                    } else {
                        WorkshopColors.Muted
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (index == selectedIndex) {
                        FontWeight.ExtraBold
                    } else {
                        FontWeight.Normal
                    },
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        selectedPoint?.let { point ->
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ChartMetricCell(
                    label = "فروش ${point.label}",
                    amountToman = point.sales,
                    color = salesColor,
                    changePercent = previous?.let {
                        FinanceCalculator.changePercent(point.sales, it.sales)
                    },
                    modifier = Modifier.weight(1f),
                )
                ChartMetricCell(
                    label = "خرج‌های ${point.label}",
                    amountToman = point.expenses,
                    color = expenseColor,
                    changePercent = previous?.let {
                        FinanceCalculator.changePercent(
                            point.expenses,
                            it.expenses,
                        )
                    },
                    modifier = Modifier.weight(1f),
                )
                ChartMetricCell(
                    label = if (point.profit < 0) {
                        "زیان خالص ${point.label}"
                    } else {
                        "سود خالص ${point.label}"
                    },
                    amountToman = point.profit,
                    color = if (point.profit < 0) {
                        expenseColor
                    } else {
                        profitColor
                    },
                    changePercent = previous?.let {
                        FinanceCalculator.changePercent(point.profit, it.profit)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
            if (previous != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "تغییر هر عدد نسبت به ماه ${previous.label} است؛ " +
                        "وقتی ماه قبل صفر بوده باشد تغییر درصدی ندارد.",
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
