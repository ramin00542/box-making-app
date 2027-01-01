package ir.ramin00542.boxmaking.feature.customers.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerInvoiceSummary
import ir.ramin00542.boxmaking.feature.customers.presentation.KpiRow
import ir.ramin00542.boxmaking.feature.customers.presentation.StatusDotLabel

/** کارت فاکتور مشتری در جزئیات مشتری؛ از صفحه اصلی جدا شد تا فایل سنگین نشود. */
@Composable
internal fun CustomerInvoiceCard(
    invoice: CustomerInvoiceSummary,
    onClick: () -> Unit,
) {
    WorkshopCard(onClick = onClick) {
        Text(
            text = (if (invoice.typeValue == "proforma") {
                "پیش‌فاکتور"
            } else {
                "فاکتور"
            }) + " ${invoice.number.toPersianDigits()}",
            style = MaterialTheme.typography.titleLarge,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(8.dp))
        val (label, color) = when (invoice.statusValue) {
            "issued" -> "صادرشده" to WorkshopColors.Warn
            "partial" -> "مانده دارد" to WorkshopColors.Warn
            "paid" -> "پرداخت‌شده" to WorkshopColors.Ok
            "cancelled" -> "لغوشده" to WorkshopColors.Danger
            else -> "پیش‌نویس" to WorkshopColors.Muted
        }
        StatusDotLabel(text = label, color = color)
        Spacer(modifier = Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiRow(
                label = "تاریخ صدور",
                value = formatPersianDate(invoice.issuedAt),
            )
            KpiRow(
                label = "ردیف‌ها",
                value = "${invoice.itemCount.toPersianText()} ردیف",
            )
            KpiRow(label = "جمع کل",
                amountToman = invoice.total,
            ) {
                RollingMoneyText(
                    amountToman = invoice.total,
                    unit = LocalCurrencyUnit.current,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            KpiRow(label = "مانده",
                amountToman = invoice.remaining,
            ) {
                if (invoice.statusValue == "paid") {
                    Text(
                        text = "تسویه‌شده",
                        style = MaterialTheme.typography.titleMedium,
                        color = WorkshopColors.Ok,
                        fontWeight = FontWeight.ExtraBold,
                    )
                } else {
                    RollingMoneyText(
                        amountToman = invoice.remaining,
                        unit = LocalCurrencyUnit.current,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (invoice.remaining > 0) {
                            WorkshopColors.Warn
                        } else {
                            WorkshopColors.Ok
                        },
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}
