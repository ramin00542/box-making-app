package ir.ramin00542.boxmaking.feature.invoices.presentation.detail

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.WORKSHOP_RECEIPT_PHOTO_HELPER
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopPhotoField
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.canAcceptPayment
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.invoices.presentation.KpiRow
import ir.ramin00542.boxmaking.feature.finance.domain.model.InvoiceProfit

@Composable
internal fun InvoiceDetailPurchaseProfitSection(invoice: Invoice) {
    // سود خرید ردیف‌ها؛ وقتی همه ردیف‌ها قیمت خرید دارند
    // سود واقعی است و وقتی بعضی ندارند فقط سود شناخته‌شده.
    invoice.purchaseProfitSummary.let { summary ->
        if (summary.hasAnyPurchasePrice) {
            FormSection(title = "سود خرید ردیف‌ها (داخلی)") {
                KpiRow(label = "هزینه خرید شناخته‌شده",
                    amountToman = summary.knownPurchaseCost,
                ) {
                    RollingMoneyText(
                        amountToman = summary.knownPurchaseCost,
                        unit = LocalCurrencyUnit.current,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                summary.knownItemProfit?.let { itemProfit ->
                    KpiRow(
                        label = if (summary.isComplete) {
                            "سود واقعی ردیف‌ها"
                        } else {
                            "سود شناخته‌شده ردیف‌ها"
                        },
                        amountToman = itemProfit,
                    ) {
                        RollingMoneyText(
                            amountToman = itemProfit,
                            unit = LocalCurrencyUnit.current,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (itemProfit < 0) {
                                WorkshopColors.Danger
                            } else {
                                WorkshopColors.Ok
                            },
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
                if (summary.isPartial) {
                    Text(
                        text = "قیمت خرید " +
                            "${(summary.itemCount - summary.pricedItemCount).toPersianText()} " +
                            "ردیف ثبت نشده؛ سود بالا فقط ردیف‌های " +
                            "دارای قیمت خرید است و در خروجی مشتری " +
                            "دیده نمی‌شود.",
                        color = WorkshopColors.Muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
internal fun InvoiceDetailInvoiceProfitSection(
    invoiceProfit: InvoiceProfit?,
) {
    invoiceProfit?.let { profit ->
        FormSection(title = "سود این فاکتور") {
            KpiRow(label = "فروش جعبه (بدون مالیات و هزینه اضافی)",
                amountToman = profit.sales,
            ) {
                RollingMoneyText(
                    amountToman = profit.sales,
                    unit = LocalCurrencyUnit.current,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (profit.vatAmount > 0L) {
                KpiRow(label = "مالیات جدا شده از سود",
                    amountToman = profit.vatAmount,
                ) {
                    RollingMoneyText(
                        amountToman = profit.vatAmount,
                        unit = LocalCurrencyUnit.current,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            if (profit.extraFee > 0L) {
                KpiRow(label = "هزینه اضافی جدا شده از سود",
                    amountToman = profit.extraFee,
                ) {
                    RollingMoneyText(
                        amountToman = profit.extraFee,
                        unit = LocalCurrencyUnit.current,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            KpiRow(label = "جمع فاکتور با مالیات و هزینه اضافی",
                amountToman = profit.total,
            ) {
                RollingMoneyText(
                    amountToman = profit.total,
                    unit = LocalCurrencyUnit.current,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            KpiRow(label = "خرج وصل‌شده به فاکتور",
                amountToman = profit.expenses,
            ) {
                RollingMoneyText(
                    amountToman = profit.expenses,
                    unit = LocalCurrencyUnit.current,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            KpiRow(label = "سود ناخالص",
                amountToman = profit.profit,
            ) {
                RollingMoneyText(
                    amountToman = profit.profit,
                    unit = LocalCurrencyUnit.current,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (profit.profit < 0) {
                        WorkshopColors.Danger
                    } else {
                        WorkshopColors.Ok
                    },
                )
            }
            KpiRow(
                label = "درصد سود از فروش",
                value = FinanceCalculator.formatProfitPercent(
                    profit.profitPercentBasisPoints,
                ),
            )
            KpiRow(label = "دریافتی ثبت‌شده تا امروز",
                amountToman = profit.received,
            ) {
                RollingMoneyText(
                    amountToman = profit.received,
                    unit = LocalCurrencyUnit.current,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = "سود فقط از فروش جعبه و قیمت خرید و خرج " +
                    "وصل‌شده است؛ مالیات و هزینه اضافی در سود نیست " +
                    "ولی در جمع فاکتور و مانده مشتری می‌ماند. خرج " +
                    "عمومی کارگاه هم در سود این فاکتور نیست.",
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
internal fun InvoiceDetailLedgerSection(
    invoice: Invoice,
    isBusy: Boolean,
    creditDone: Boolean,
    paymentDone: Boolean,
    onReceiptPhotoPathChange: (String?) -> Unit,
) {
    if (invoice.paidAmount > 0 && !invoice.canAcceptPayment()) {
        Text(
            text = "این سند پرداخت ثبت‌شده دارد ولی چون " +
                "${invoice.type.label} با وضعیت " +
                "${invoice.status.label} است، پرداختش در گزارش " +
                "مالی شمرده نمی‌شود و پرداخت تازه هم نمی‌گیرد؛ " +
                "برای شمرده‌شدن آن را صادر کن یا پرداخت را از " +
                "فرم ویرایش اصلاح کن. داده‌اش خودکار عوض نشده است.",
            color = WorkshopColors.Warn,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
    }
    PaymentLedgerSection(invoice = invoice)

    FormSection(title = "عکس رسید") {
        WorkshopPhotoField(
            label = "عکس رسید",
            photoPath = invoice.receiptPhotoPath,
            directoryName = "invoice-receipts",
            helper = WORKSHOP_RECEIPT_PHOTO_HELPER,
            enabled = !isBusy,
            // فایل قبلی بعد از ذخیره موفق مسیر تازه پاک می‌شود.
            deleteFileOnRemove = false,
            onPhotoPathChange = onReceiptPhotoPathChange,
        )
    }

    if (creditDone) {
        Text(
            text = "بستانکاری روی این فاکتور اعمال شد.",
            color = WorkshopColors.Ok,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
    }
    if (paymentDone) {
        Text(
            text = "پرداخت ثبت شد.",
            color = WorkshopColors.Ok,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
    }
}
