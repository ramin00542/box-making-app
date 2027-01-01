package ir.ramin00542.boxmaking.feature.invoices.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianMeasureText
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.AmountWordsCaption
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.SegmentedProgressBar
import ir.ramin00542.boxmaking.core.designsystem.component.paidFraction
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.paidPercentInt
import ir.ramin00542.boxmaking.feature.invoices.domain.model.UnitDiscountMode
import ir.ramin00542.boxmaking.feature.invoices.presentation.KpiPanel
import ir.ramin00542.boxmaking.feature.invoices.presentation.KpiRow
import ir.ramin00542.boxmaking.feature.invoices.presentation.MinimalSectionLabel

@Composable
internal fun InvoiceDetailItemsSection(invoice: Invoice) {
    MinimalSectionLabel(text = "ردیف‌های سند")
    invoice.items.forEach { item ->
        WorkshopCard {
            Text(
                text = item.description,
                style = MaterialTheme.typography.titleLarge,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(14.dp))
            KpiPanel {
                KpiRow(
                    label = "تعداد",
                    value = "${item.quantity.toPersianText()} ${item.unit}",
                )
                KpiRow(
                    label = "فی",
                    value = item.unitPrice.toMoneyText(
                        LocalCurrencyUnit.current,
                    ),
                    amountToman = item.unitPrice,
                )
                if (item.unitDiscountValue > 0) {
                    KpiRow(
                        label = "تخفیف واحد",
                        value = when (item.unitDiscountMode) {
                            UnitDiscountMode.AMOUNT ->
                                item.unitDiscountAmount.toMoneyText(
                                    LocalCurrencyUnit.current,
                                )
                            UnitDiscountMode.PERCENT ->
                                "${(item.unitDiscountValue / 100.0)
                                    .toPersianMeasureText()}٪"
                        },
                        // تخفیف درصدی مبلغ نیست و حروف نمی‌گیرد.
                        amountToman = if (
                            item.unitDiscountMode ==
                            UnitDiscountMode.AMOUNT
                        ) {
                            item.unitDiscountAmount
                        } else {
                            null
                        },
                    )
                }
                if (item.lineDiscountAmount > 0) {
                    KpiRow(
                        label = "تخفیف ردیف",
                        value = item.lineDiscountAmount.toMoneyText(
                            LocalCurrencyUnit.current,
                        ),
                        amountToman = item.lineDiscountAmount,
                    )
                }
                KpiRow(label = "جمع ردیف",
                    amountToman = item.lineTotal,
                ) {
                    RollingMoneyText(
                        amountToman = item.lineTotal,
                        unit = LocalCurrencyUnit.current,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                // قیمت خرید و سود داخلی فقط در جزئیات کارگاه
                // دیده می‌شود و در خروجی مشتری نیست.
                if (item.purchaseUnitPrice != null) {
                    KpiRow(
                        label = "قیمت خرید واحد (داخلی)",
                        value = item.purchaseUnitPrice.toMoneyText(
                            LocalCurrencyUnit.current,
                        ),
                        amountToman = item.purchaseUnitPrice,
                    )
                    item.unitProfit?.let { unitProfit ->
                        KpiRow(label = "سود هر واحد",
                            amountToman = unitProfit,
                        ) {
                            RollingMoneyText(
                                amountToman = unitProfit,
                                unit = LocalCurrencyUnit.current,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (unitProfit < 0) {
                                    WorkshopColors.Danger
                                } else {
                                    WorkshopColors.Ok
                                },
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                    item.lineProfit?.let { lineProfit ->
                        KpiRow(label = "سود کل ردیف",
                            amountToman = lineProfit,
                        ) {
                            RollingMoneyText(
                                amountToman = lineProfit,
                                unit = LocalCurrencyUnit.current,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (lineProfit < 0) {
                                    WorkshopColors.Danger
                                } else {
                                    WorkshopColors.Ok
                                },
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                } else {
                    KpiRow(
                        label = "قیمت خرید و سود ردیف",
                        value = "ثبت نشده",
                    )
                }
            }
        }
    }
}

@Composable
internal fun InvoiceDetailAmountsSection(invoice: Invoice) {
    FormSection(title = "مبلغ‌ها") {
        KpiRow(label = "جمع ردیف‌ها",
            amountToman = invoice.subtotal,
        ) {
            RollingMoneyText(
                amountToman = invoice.subtotal,
                unit = LocalCurrencyUnit.current,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        if (invoice.surchargeBasisPoints > 0 || invoice.surchargeAmount > 0) {
            KpiRow(
                label = "درصد اضافه " +
                    "(${invoice.surchargePercent.toPersianMeasureText()}٪)",
                amountToman = invoice.surchargeAmount,
            ) {
                RollingMoneyText(
                    amountToman = invoice.surchargeAmount,
                    unit = LocalCurrencyUnit.current,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        if (invoice.discount > 0) {
            KpiRow(label = "تخفیف",
                amountToman = invoice.discount,
            ) {
                RollingMoneyText(
                    amountToman = invoice.discount,
                    unit = LocalCurrencyUnit.current,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        if (invoice.extraCharges.isNotEmpty()) {
            invoice.extraCharges
                .sortedBy { it.sortOrder }
                .forEach { charge ->
                    if (charge.amount > 0) {
                        KpiRow(
                            label = charge.title
                                .ifBlank { "هزینه اضافی" },
                            amountToman = charge.amount,
                        ) {
                            RollingMoneyText(
                                amountToman = charge.amount,
                                unit = LocalCurrencyUnit.current,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            if (invoice.extraCharges.size > 1) {
                KpiRow(label = "جمع هزینه‌های اضافی",
                    amountToman = invoice.effectiveExtraFee,
                ) {
                    RollingMoneyText(
                        amountToman = invoice.effectiveExtraFee,
                        unit = LocalCurrencyUnit.current,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        } else if (invoice.extraFee > 0) {
            KpiRow(
                label = invoice.extraFeeLabel
                    ?.takeIf { it.isNotBlank() } ?: "هزینه اضافی",
                amountToman = invoice.extraFee,
            ) {
                RollingMoneyText(
                    amountToman = invoice.extraFee,
                    unit = LocalCurrencyUnit.current,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        if (invoice.vatEnabled && invoice.vatAmount > 0) {
            KpiRow(
                label = "مالیات بر ارزش افزوده (" +
                    "${invoice.vatPercent.toPersianMeasureText()}٪)",
                amountToman = invoice.vatAmount,
            ) {
                RollingMoneyText(
                    amountToman = invoice.vatAmount,
                    unit = LocalCurrencyUnit.current,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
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
        KpiRow(label = "پرداخت‌شده",
            amountToman = invoice.paidAmount,
        ) {
            RollingMoneyText(
                amountToman = invoice.paidAmount,
                unit = LocalCurrencyUnit.current,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    if (invoice.remaining > 0) {
                        WorkshopColors.Warn.copy(alpha = 0.16f)
                    } else {
                        WorkshopColors.Ok.copy(alpha = 0.16f)
                    },
                )
                .border(1.dp, WorkshopColors.Line, RoundedCornerShape(24.dp))
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = "مانده فاکتور", fontWeight = FontWeight.ExtraBold)
            RollingMoneyText(
                amountToman = invoice.remaining,
                unit = LocalCurrencyUnit.current,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (invoice.remaining > 0) {
                    WorkshopColors.Warn
                } else {
                    WorkshopColors.Ok
                },
            )
        }
        AmountWordsCaption(amountToman = invoice.remaining)
        if (invoice.total > 0 &&
            invoice.status != InvoiceStatus.CANCELLED &&
            invoice.status != InvoiceStatus.DRAFT
        ) {
            val paidPercent = paidPercentInt(
                invoice.paidAmount,
                invoice.total,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "پیشرفت پرداخت فاکتور",
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${paidPercent.toPersianText()}٪ پرداخت‌شده",
                    color = if (invoice.remaining > 0) {
                        WorkshopColors.Warn
                    } else {
                        WorkshopColors.Ok
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            SegmentedProgressBar(
                fraction = paidFraction(
                    invoice.paidAmount,
                    invoice.total,
                ),
                filledColor = if (invoice.remaining > 0) {
                    WorkshopColors.Kraft
                } else {
                    WorkshopColors.Ok
                },
                contentDescription = "پیشرفت پرداخت فاکتور: " +
                    "${paidPercent.toPersianText()} درصد پرداخت‌شده",
            )
        }
    }
}
