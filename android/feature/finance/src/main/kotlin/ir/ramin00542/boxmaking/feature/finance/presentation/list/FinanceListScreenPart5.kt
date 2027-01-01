package ir.ramin00542.boxmaking.feature.finance.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.component.SectionTitle
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.MonthlyFinancePoint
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
    val unit = LocalCurrencyUnit.current
    val density = LocalDensity.current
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
            MonthlyChartSelectedSummary(
                point = point,
                previous = previous,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        MonthlyChartCanvas(
            points = points,
            selectedIndex = selectedIndex,
            onSelectedIndexChange = { selectedIndex = it },
            axis = axis,
            chartHeight = chartHeight,
        )
        Spacer(modifier = Modifier.height(8.dp))
        MonthlyChartMonthLabels(
            points = points,
            selectedIndex = selectedIndex,
            onSelectedIndexChange = { selectedIndex = it },
        )
        selectedPoint?.let { point ->
            MonthlyChartSelectedMetrics(
                point = point,
                previous = previous,
            )
        }
    }
}
