package ir.ramin00542.boxmaking.feature.finance.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.AmountWordsCaption
import ir.ramin00542.boxmaking.core.designsystem.component.DashedDivider
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.SectionTitle
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.finance.domain.model.CustomerProfit
import ir.ramin00542.boxmaking.feature.finance.domain.model.TemplateProfit

/** شمار ردیف‌های هر کارت گزارش برتر. */
internal const val TOP_REPORT_LIMIT = 5

/**
 * پنج مشتری اول بر اساس فروش فاکتورهای صادرشده، نه سود؛ فهرست
 * سود مشتری‌ها بر اساس سود مرتب است، پس اینجا دوباره با فروش
 * مرتب می‌شود. فروش صفر یا منفی در گزارش برتر نمی‌آید و در
 * تساوی فروش، فاکتور بیشتر و بعد نام، ترتیب را ثابت نگه می‌دارد.
 */
internal fun topCustomersBySales(
    customerProfits: List<CustomerProfit>,
    limit: Int = TOP_REPORT_LIMIT,
): List<CustomerProfit> = customerProfits
    .filter { it.sales > 0L }
    .sortedWith(
        compareByDescending<CustomerProfit> { it.sales }
            .thenByDescending { it.invoiceCount }
            .thenBy { it.label },
    )
    .take(limit.coerceAtLeast(0))

/**
 * پنج قالب اول بر اساس فروش ردیف‌های قالب در فاکتورهای
 * صادرشده، نه سود قالب؛ قالبی که فقط خرج دارد و فروشی ندارد
 * در گزارش برتر نمی‌آید.
 */
internal fun topTemplatesBySales(
    templateProfits: List<TemplateProfit>,
    limit: Int = TOP_REPORT_LIMIT,
): List<TemplateProfit> = templateProfits
    .filter { it.sales > 0L }
    .sortedWith(
        compareByDescending<TemplateProfit> { it.sales }
            .thenByDescending { it.itemCount }
            .thenBy { it.label },
    )
    .take(limit.coerceAtLeast(0))

/** یک ردیف کارت گزارش برتر: رتبه، نام، جزئیات و مبلغ فروش. */
private data class TopReportRow(
    val name: String,
    val detail: String,
    val salesToman: Long,
)

/**
 * کارت «مشتری برتر»: پنج مشتری اول بر اساس فروش فاکتورهای
 * صادرشده همه دوره‌ها، با مبلغ فروش، شمار فاکتور و مبلغ به
 * حروف زیر مبلغ اصلی هر ردیف.
 */
@Composable
internal fun TopCustomersCard(
    customerProfits: List<CustomerProfit>,
    unit: CurrencyUnit,
) {
    TopReportCard(
        title = "مشتری برتر",
        subtitle = "پنج مشتری اول بر اساس فروش فاکتورهای " +
            "صادرشده (همه دوره‌ها)",
        emptyText = "هنوز فروش صادرشده‌ای ثبت نشده است تا " +
            "مشتری برتر دیده شود.",
        rows = topCustomersBySales(customerProfits).map { profit ->
            TopReportRow(
                name = profit.label,
                detail = "${profit.invoiceCount} فاکتور صادرشده"
                    .toPersianDigits(),
                salesToman = profit.sales,
            )
        },
        unit = unit,
    )
}

/**
 * کارت «قالب پرفروش»: پنج قالب اول بر اساس فروش ردیف‌های قالب
 * در فاکتورهای صادرشده همه دوره‌ها، با مبلغ فروش و مبلغ به
 * حروف زیر مبلغ اصلی هر ردیف.
 */
@Composable
internal fun TopTemplatesCard(
    templateProfits: List<TemplateProfit>,
    unit: CurrencyUnit,
) {
    TopReportCard(
        title = "قالب پرفروش",
        subtitle = "پنج قالب اول بر اساس فروش ردیف‌های قالب " +
            "در فاکتورهای صادرشده (همه دوره‌ها)",
        emptyText = "هنوز فروش ردیف قالبی در فاکتور صادرشده‌ای " +
            "ثبت نشده است تا قالب پرفروش دیده شود.",
        rows = topTemplatesBySales(templateProfits).map { profit ->
            TopReportRow(
                name = profit.label,
                detail = if (profit.itemCount > 0) {
                    "${profit.itemCount} ردیف فاکتور صادرشده"
                        .toPersianDigits()
                } else {
                    "فروش ردیف‌های قالب"
                },
                salesToman = profit.sales,
            )
        },
        unit = unit,
    )
}

@Composable
private fun TopReportCard(
    title: String,
    subtitle: String,
    emptyText: String,
    rows: List<TopReportRow>,
    unit: CurrencyUnit,
) {
    WorkshopCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // نقطه تأکید کنار عنوان کارت، طبق DESIGN.md.
            Box(
                modifier = Modifier
                    .size(WorkshopSpacing.SmallGap)
                    .clip(CircleShape)
                    .background(WorkshopColors.Kraft),
            )
            Spacer(modifier = Modifier.width(WorkshopSpacing.SmallGap))
            SectionTitle(text = title)
        }
        Spacer(modifier = Modifier.height(WorkshopSpacing.SmallGap))
        Text(
            text = subtitle,
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.bodySmall,
        )
        if (rows.isEmpty()) {
            Spacer(modifier = Modifier.height(WorkshopSpacing.ContentGap))
            Text(
                text = emptyText,
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            rows.forEachIndexed { index, row ->
                if (index > 0) DashedDivider()
                TopReportRowContent(
                    rank = index + 1,
                    row = row,
                    unit = unit,
                )
            }
        }
    }
}

@Composable
private fun TopReportRowContent(
    rank: Int,
    row: TopReportRow,
    unit: CurrencyUnit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = WorkshopSpacing.ContentGap),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // رتبه اول به رنگ تأکید و بقیه روی باکس داخلی؛ رتبه علاوه
        // بر رنگ با عدد فارسی هم خوانده می‌شود.
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    if (rank == 1) {
                        WorkshopColors.Kraft
                    } else {
                        WorkshopColors.Surface2
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = rank.toString().toPersianDigits(),
                color = if (rank == 1) {
                    WorkshopColors.OnKraft
                } else {
                    WorkshopColors.Muted
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.width(WorkshopSpacing.ContentGap))
        // نام و جزئیات وزن پر می‌گیرند و نام بلند دوخطی می‌شود و
        // بریده نمی‌شود؛ لبه چپ مبلغ در همه ردیف‌ها ثابت می‌ماند.
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = row.name,
                color = WorkshopColors.Ink,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Right,
            )
            Text(
                text = row.detail,
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Right,
            )
        }
        Spacer(modifier = Modifier.width(WorkshopSpacing.CardGap))
        Column(
            modifier = Modifier.weight(1.2f),
            horizontalAlignment = Alignment.End,
        ) {
            RollingMoneyText(
                amountToman = row.salesToman,
                unit = unit,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
            )
            // مبلغ به حروف زیر مبلغ اصلی، هم‌لبه با مقدار بالای
            // خودش و با همان تنظیم روشن/خاموش و واحد تنظیمات.
            AmountWordsCaption(amountToman = row.salesToman)
        }
    }
}
