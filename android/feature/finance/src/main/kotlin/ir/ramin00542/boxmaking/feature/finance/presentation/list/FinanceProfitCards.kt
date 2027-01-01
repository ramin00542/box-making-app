package ir.ramin00542.boxmaking.feature.finance.presentation.list

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.DetailRow
import ir.ramin00542.boxmaking.core.designsystem.component.AmountWordsCaption
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.StatusChip
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.jalaliDisplayText
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.finance.domain.model.CustomerProfit
import ir.ramin00542.boxmaking.feature.finance.domain.model.InvoiceProfit
import ir.ramin00542.boxmaking.feature.finance.domain.model.OutstandingInvoice
import ir.ramin00542.boxmaking.feature.finance.domain.model.TemplateProfit

@Composable
internal fun OutstandingInvoiceCard(
    invoice: OutstandingInvoice,
    unit: CurrencyUnit,
    onClick: () -> Unit,
) {
    WorkshopCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "فاکتور " +
                        invoice.number.toPersianDigits() +
                        " · ${invoice.customerName}",
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = invoice.dueAt?.let {
                        "سررسید فاکتور ${jalaliDisplayText(it)}"
                    } ?: "سررسید فاکتور ثبت نشده است",
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "مانده فاکتور",
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodySmall,
                )
                RollingMoneyText(
                    amountToman = invoice.remaining,
                    unit = unit,
                    color = WorkshopColors.Danger,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
        AmountWordsCaption(amountToman = invoice.remaining)
        Spacer(modifier = Modifier.height(8.dp))
        StatusChip(
            text = "مانده‌دار",
            containerColor = WorkshopColors.DangerSoft,
            contentColor = WorkshopColors.Danger,
        )
    }
}

@Composable
internal fun InvoiceProfitCard(
    profit: InvoiceProfit,
    unit: CurrencyUnit,
    onClick: () -> Unit,
) {
    WorkshopCard(onClick = onClick) {
        ProfitHeader(
            title = "فاکتور ${profit.number.toPersianDigits()}",
            subtitle = profit.customerName,
            profit = profit.profit,
            percentBasisPoints =
                profit.profitPercentBasisPoints,
        )
        DetailRow(label = "فروش فاکتور", showDivider = false,
            amountToman = profit.sales,
        ) {
            RollingMoneyText(
                amountToman = profit.sales,
                unit = unit,
            )
        }
        DetailRow(label = "خرج وصل‌شده به فاکتور",
            amountToman = profit.expenses,
        ) {
            RollingMoneyText(
                amountToman = profit.expenses,
                unit = unit,
            )
        }
        DetailRow(label = "دریافتی ثبت‌شده تا امروز",
            amountToman = profit.received,
        ) {
            RollingMoneyText(
                amountToman = profit.received,
                unit = unit,
            )
        }
        if (profit.remaining > 0) {
            DetailRow(label = "مانده فاکتور",
                amountToman = profit.remaining,
            ) {
                RollingMoneyText(
                    amountToman = profit.remaining,
                    unit = unit,
                    color = WorkshopColors.Danger,
                )
            }
        }
    }
}

@Composable
internal fun CustomerProfitCard(
    profit: CustomerProfit,
    unit: CurrencyUnit,
) {
    FinanceSectionCard {
        ProfitHeader(
            title = profit.label,
            subtitle = "${profit.invoiceCount} فاکتور صادرشده"
                .toPersianDigits(),
            profit = profit.profit,
            percentBasisPoints =
                profit.profitPercentBasisPoints,
        )
        DetailRow(label = "فروش فاکتورهای صادرشده", showDivider = false,
            amountToman = profit.sales,
        ) {
            RollingMoneyText(
                amountToman = profit.sales,
                unit = unit,
            )
        }
        DetailRow(
            label = "خرج وصل‌شده به مشتری یا فاکتورهایش",
            amountToman = profit.expenses,
        ) {
            RollingMoneyText(
                amountToman = profit.expenses,
                unit = unit,
            )
        }
        DetailRow(label = "دریافتی ثبت‌شده تا امروز",
            amountToman = profit.received,
        ) {
            RollingMoneyText(
                amountToman = profit.received,
                unit = unit,
            )
        }
    }
}

@Composable
internal fun TemplateProfitCard(
    profit: TemplateProfit,
    unit: CurrencyUnit,
) {
    FinanceSectionCard {
        ProfitHeader(
            title = profit.label,
            subtitle = "فروش ردیف‌های قالب برش",
            profit = profit.profit,
            percentBasisPoints =
                profit.profitPercentBasisPoints,
        )
        DetailRow(label = "فروش ردیف‌های قالب برش", showDivider = false,
            amountToman = profit.sales,
        ) {
            RollingMoneyText(
                amountToman = profit.sales,
                unit = unit,
            )
        }
        DetailRow(label = "خرج مستقیم قالب برش",
            amountToman = profit.expenses,
        ) {
            RollingMoneyText(
                amountToman = profit.expenses,
                unit = unit,
            )
        }
    }
}
