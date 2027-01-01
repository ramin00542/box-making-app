package ir.ramin00542.boxmaking.feature.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.toCompactMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.AmountWordsCaption
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.home.domain.model.HomeRecentInvoice

/**
 * کارت فشرده فاکتور اخیر به طرح نمونه: شماره و وضعیت با نقطه در یک
 * ردیف، مشتری و تاریخ زیر آن، مبلغ و حروفش با لبه چپ ثابت و باکس
 * مانده فقط وقتی مانده‌ای هست (پیش‌نویس مانده طلب حساب نمی‌شود).
 */
@Composable
internal fun RecentInvoiceCard(
    invoice: HomeRecentInvoice,
    onClick: () -> Unit,
) {
    val unit = LocalCurrencyUnit.current
    val statusColor = when {
        invoice.isDraft -> WorkshopColors.Muted
        invoice.remainingToman > 0 -> WorkshopColors.Warn
        else -> WorkshopColors.Ok
    }
    HomeCard(onClick = onClick, contentPadding = 12.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "فاکتور ${invoice.number.toPersianDigits()}",
                style = MaterialTheme.typography.titleMedium,
                color = WorkshopColors.Kraft,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(WorkshopSpacing.SmallGap))
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(statusColor),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = invoice.statusLabel,
                style = MaterialTheme.typography.bodySmall,
                color = statusColor,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${invoice.customerName} · " +
                formatPersianDate(invoice.issuedAt),
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(WorkshopSpacing.SmallGap))
        Text(
            text = invoice.totalToman.toCompactMoneyText(unit),
            style = MaterialTheme.typography.bodyLarge,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Left,
            modifier = Modifier.fillMaxWidth(),
        )
        AmountWordsCaption(amountToman = invoice.totalToman)
        if (invoice.remainingToman > 0 && !invoice.isDraft) {
            Spacer(modifier = Modifier.height(WorkshopSpacing.SmallGap))
            InnerMoneyBox(
                label = "مانده",
                amountToman = invoice.remainingToman,
                valueColor = WorkshopColors.Warn,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * داک شناور پایین خانه به طرح نمونه: قاب گرد مات روی محتوا و بالای
 * منوی پایین، سه دکمه سریع در یک ردیف و «شروع سفارش» بزرگ زیرشان.
 * نوار سیاه ثابت پشتش نیست؛ فقط خود قاب روی پس‌زمینه می‌نشیند.
 */
@Composable
internal fun HomeDock(
    onNewInvoice: () -> Unit,
    onRecordReceipt: () -> Unit,
    onNewCustomer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(28.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(WorkshopColors.Surface)
            .border(1.dp, WorkshopColors.Line, shape)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            QuickActionButton("فاکتور جدید", Modifier.weight(1f), onNewInvoice)
            QuickActionButton("ثبت دریافتی", Modifier.weight(1f), onRecordReceipt)
            QuickActionButton("مشتری جدید", Modifier.weight(1f), onNewCustomer)
        }
        PrimaryPillButton(
            text = "شروع سفارش",
            onClick = onNewInvoice,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun QuickActionButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.Surface2)
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(50))
            .semantics { role = Role.Button }
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        // متن دکمه بریده نمی‌شود؛ در عرض ۳۶۰ و فونت بزرگ دوخطی
        // می‌شود و دکمه و داک قد می‌کشند.
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
        )
    }
}
