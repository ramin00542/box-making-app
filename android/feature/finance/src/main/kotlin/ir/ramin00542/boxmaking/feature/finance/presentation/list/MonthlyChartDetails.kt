package ir.ramin00542.boxmaking.feature.finance.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.AmountWordsCaption
import ir.ramin00542.boxmaking.core.designsystem.component.kpiChangeText
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.changePercent
import ir.ramin00542.boxmaking.feature.finance.domain.model.MonthlyFinancePoint

/** حباب مقدار دقیق ماه انتخاب‌شده؛ از MonthlyChart جدا شده است. */
@Composable
internal fun MonthlyChartSelectedSummary(
    point: MonthlyFinancePoint,
    previous: MonthlyFinancePoint?,
) {
    val unit = LocalCurrencyUnit.current
    Spacer(modifier = Modifier.height(12.dp))
    // حباب مقدار دقیق ماه انتخاب‌شده با تغییر سود نسبت به ماه قبل.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(WorkshopColors.Surface2)
            .padding(horizontal = 12.dp, vertical = 10.dp),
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
                    "سود نسبت به ${point.comparisonLabel}: " +
                        kpiChangeText(
                            FinanceCalculator.changePercent(
                                point.profit,
                                point.comparisonProfit,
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
    // حروف سود ماه انتخاب‌شده زیر حباب، هم‌لبه چپ مبلغ.
    AmountWordsCaption(amountToman = point.profit)
}

/** برچسب ماه‌های زیر نمودار؛ از MonthlyChart جدا شده است. */
@Composable
internal fun MonthlyChartMonthLabels(
    points: List<MonthlyFinancePoint>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
) {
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
                    .clickable { onSelectedIndexChange(index) }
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
}

/** خانه‌های فروش، خرج و سود ماه انتخاب‌شده؛ از MonthlyChart جدا شده است. */
@Composable
internal fun MonthlyChartSelectedMetrics(
    point: MonthlyFinancePoint,
    previous: MonthlyFinancePoint?,
) {
    val salesColor = WorkshopColors.Kraft
    val expenseColor = WorkshopColors.Danger
    val profitColor = WorkshopColors.Ok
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
                FinanceCalculator.changePercent(
                    point.sales,
                    point.comparisonSales,
                )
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
                    point.comparisonExpenses,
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
                FinanceCalculator.changePercent(
                    point.profit,
                    point.comparisonProfit,
                )
            },
            modifier = Modifier.weight(1f),
        )
    }
    if (previous != null) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "تغییر هر عدد نسبت به ${point.comparisonLabel} " +
                "است؛ وقتی مبنای مقایسه صفر بوده باشد تغییر درصدی " +
                "ندارد و مالیات و هزینه اضافی در فروش و سود نیست.",
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
