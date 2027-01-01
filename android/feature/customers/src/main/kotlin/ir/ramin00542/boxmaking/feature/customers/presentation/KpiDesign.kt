package ir.ramin00542.boxmaking.feature.customers.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.component.AmountWordsCaption
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors

/**
 * زبان چیدمان نمونه مشکی/سبز لیمویی برای صفحه‌های این ماژول:
 * کارت داخلی ذغالی خیلی گرد، ردیف شاخص/مقدار مثل KPI نمونه و
 * وضعیت با نقطه و برچسب. فقط از توکن‌های موجود designsystem
 * می‌خواند و مؤلفه تازه‌ای از آن فرض نمی‌کند.
 */

/** کارت داخلی گرد روی کارت اصلی؛ جای شاخص‌های کارت و جزئیات. */
@Composable
internal fun KpiPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(WorkshopColors.Surface2)
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

/** ردیف شاخص/مقدار: برچسب کوچک خاکستری و مقدار درشت روبه‌رویش. */
@Composable
internal fun KpiRow(
    label: String,
    value: String,
    valueColor: Color = WorkshopColors.Ink,
    amountToman: Long? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // برچسب وزن پر می‌گیرد؛ وزن بدون پرکردن فضای خالی متغیر در
        // سمت چپ می‌گذاشت و مقدار هر ردیف یک جای متفاوت می‌نشست.
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Right,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(2f)) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = valueColor,
                fontWeight = FontWeight.ExtraBold,
                // لبه چپ ثابت برای همه مقدارها، فارسی و لاتین.
                textAlign = TextAlign.Left,
                modifier = Modifier.fillMaxWidth(),
            )
            AmountWordsCaption(amountToman)
        }
    }
}

/** ردیف شاخص/مقدار با مقدار کامپوزبل، برای مبلغ غلتان. */
@Composable
internal fun KpiRow(
    label: String,
    amountToman: Long? = null,
    value: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // برچسب وزن پر می‌گیرد؛ وزن بدون پرکردن فضای خالی متغیر در
        // سمت چپ می‌گذاشت و مقدار هر ردیف یک جای متفاوت می‌نشست.
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Right,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(
            modifier = Modifier.weight(2f),
            // در راست‌چین End همان لبه چپ فیزیکی است؛ مقدار و
            // حروف زیرش به همان لبه ثابت می‌چسبند.
            horizontalAlignment = Alignment.End,
        ) {
            value()
            AmountWordsCaption(amountToman)
        }
    }
}

/**
 * شبکه شاخص‌های دو ستونه مثل آمار نمونه: برچسب کوچک بالای مقدار
 * درشت هر خانه؛ خانه فرد آخر با جای خالی هم‌تراز می‌ماند.
 */
@Composable
internal fun KpiGrid(items: List<Pair<String, String>>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                pair.forEach { (label, value) ->
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall,
                            color = WorkshopColors.Muted,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = value,
                            style = MaterialTheme.typography.bodyMedium,
                            color = WorkshopColors.Ink,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Left,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/** وضعیت با نقطه رنگی و برچسب، بدون قاب چیپ شلوغ. */
@Composable
internal fun StatusDotLabel(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = color,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** عنوان بخش کوچک و مینیمال بالای کارت‌ها. */
@Composable
internal fun MinimalSectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = WorkshopColors.Muted,
        fontWeight = FontWeight.ExtraBold,
        modifier = modifier.padding(horizontal = 6.dp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}
