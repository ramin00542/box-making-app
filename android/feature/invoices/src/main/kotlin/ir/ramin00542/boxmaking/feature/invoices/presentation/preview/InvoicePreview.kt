package ir.ramin00542.boxmaking.feature.invoices.presentation.preview

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.common.toPersianMeasureText
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.DashedDivider
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.UnitDiscountMode
import ir.ramin00542.boxmaking.feature.invoices.presentation.KpiRow

/**
 * پیش‌نمایش تمیز سند شبیه برگه فاکتور؛ یادداشت داخلی هرگز اینجا نمی‌آید و
 * فقط توضیحات چاپی دیده می‌شود. اشتراک‌گذاری متنی از همین پیش‌نمایش است.
 */
@Composable
fun InvoicePreviewDialog(
    invoice: Invoice,
    settings: AppSettings,
    currencyUnit: CurrencyUnit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WorkshopColors.Bg)
                .padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
            CurvedHeader(
                title = "پیش‌نمایش ${invoice.type.label}",
                subtitle = "همان چیزی که مشتری می‌بیند",
                onBack = onDismiss,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .clip(RoundedCornerShape(32.dp))
                    .background(WorkshopColors.Surface)
                    .border(1.dp, WorkshopColors.Line, RoundedCornerShape(32.dp))
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (settings.workshopName.isNotBlank()) {
                    Text(
                        text = settings.workshopName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = WorkshopColors.KraftDeep,
                    )
                }
                if (settings.showWorkshopContactOnInvoice) {
                    if (settings.workshopPhone.isNotBlank()) {
                        Text(
                            text = "تلفن: ${settings.workshopPhone.toPersianDigits()}",
                            color = WorkshopColors.Muted,
                        )
                    }
                    if (settings.workshopAddress.isNotBlank()) {
                        Text(
                            text = "نشانی: ${settings.workshopAddress}",
                            color = WorkshopColors.Muted,
                        )
                    }
                }
                DashedDivider()
                KpiRow(
                    label = "شماره سند",
                    value = invoice.number.toPersianDigits(),
                )
                KpiRow(label = "مشتری", value = invoice.displayCustomer)
                KpiRow(
                    label = "تاریخ صدور",
                    value = formatPersianDate(invoice.issuedAt),
                )
                invoice.dueAt?.let { dueAt ->
                    KpiRow(
                        label = "تاریخ سررسید",
                        value = formatPersianDate(dueAt),
                    )
                }
                KpiRow(label = "وضعیت سند", value = invoice.status.label)
                KpiRow(
                    label = "وضعیت ارسال",
                    value = invoice.deliveryStatus.label,
                )
                DashedDivider()
                Text(
                    text = "ردیف‌ها",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                invoice.items.forEachIndexed { index, item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(WorkshopColors.Surface2)
                            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(24.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "${(index + 1).toPersianText()}. ${item.description}",
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "${item.quantity.toPersianText()} ${item.unit} × " +
                                item.unitPrice.toMoneyText(currencyUnit),
                            color = WorkshopColors.Muted,
                        )
                        if (item.unitDiscountValue > 0) {
                            Text(
                                text = "تخفیف واحد: " + when (item.unitDiscountMode) {
                                    UnitDiscountMode.AMOUNT ->
                                        item.unitDiscountAmount
                                            .toMoneyText(currencyUnit)
                                    UnitDiscountMode.PERCENT ->
                                        "${(item.unitDiscountValue / 100.0)
                                            .toPersianMeasureText()}٪ (" +
                                            item.unitDiscountAmount
                                                .toMoneyText(currencyUnit) + ")"
                                },
                                color = WorkshopColors.Muted,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(text = "جمع ردیف", color = WorkshopColors.Muted)
                            RollingMoneyText(
                                amountToman = item.lineTotal,
                                unit = currencyUnit,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
                DashedDivider()
                PreviewMoneyRow("جمع ردیف‌ها", invoice.subtotal, currencyUnit)
                if (invoice.surchargeAmount > 0) {
                    PreviewMoneyRow(
                        "درصد اضافه (${invoice.surchargePercent
                            .toPersianMeasureText()}٪)",
                        invoice.surchargeAmount,
                        currencyUnit,
                    )
                }
                if (invoice.discount > 0) {
                    PreviewMoneyRow("تخفیف", invoice.discount, currencyUnit)
                }
                if (invoice.extraFee > 0) {
                    PreviewMoneyRow(
                        invoice.extraFeeLabel?.takeIf { it.isNotBlank() }
                            ?: "هزینه اضافی",
                        invoice.extraFee,
                        currencyUnit,
                    )
                }
                if (invoice.vatEnabled && invoice.vatAmount > 0) {
                    PreviewMoneyRow(
                        "مالیات بر ارزش افزوده (${invoice.vatPercent
                            .toPersianMeasureText()}٪)",
                        invoice.vatAmount,
                        currencyUnit,
                    )
                }
                PreviewMoneyRow("جمع کل", invoice.total, currencyUnit, bold = true)
                if (invoice.paidAmount > 0) {
                    PreviewMoneyRow(
                        "پرداخت‌شده",
                        invoice.paidAmount,
                        currencyUnit,
                    )
                }
                PreviewMoneyRow("مانده", invoice.remaining, currencyUnit, bold = true)
                // سند قدیمی بدون توضیحات چاپی، توضیحات پیش‌فرض تنظیمات
                // را در پیش‌نمایش می‌بیند؛ روی خود سند ذخیره نمی‌شود.
                val previewNotes = invoice.printNotes?.takeIf { it.isNotBlank() }
                    ?: settings.defaultInvoiceNotes.takeIf { it.isNotBlank() }
                if (previewNotes != null) {
                    DashedDivider()
                    Text(
                        text = "توضیحات",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(text = previewNotes, color = WorkshopColors.Muted)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryPillButton(
                    text = "اشتراک‌گذاری",
                    onClick = {
                        val text = invoiceShareText(invoice, settings, currencyUnit)
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_SUBJECT,
                                "${invoice.type.label} ${invoice.number}",
                            )
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(
                            Intent.createChooser(intent, "اشتراک‌گذاری فاکتور"),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                GhostPillButton(
                    text = "بستن",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun PreviewMoneyRow(
    label: String,
    amountToman: Long,
    currencyUnit: CurrencyUnit,
    bold: Boolean = false,
) {
    KpiRow(label = label) {
        RollingMoneyText(
            amountToman = amountToman,
            unit = currencyUnit,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.Bold,
        )
    }
}

/** متن اشتراک‌گذاری سند؛ یادداشت داخلی در آن نیست. */
fun invoiceShareText(
    invoice: Invoice,
    settings: AppSettings,
    currencyUnit: CurrencyUnit,
): String = buildString {
    if (settings.workshopName.isNotBlank()) appendLine(settings.workshopName)
    if (settings.showWorkshopContactOnInvoice) {
        if (settings.workshopPhone.isNotBlank()) {
            appendLine("تلفن: ${settings.workshopPhone.toPersianDigits()}")
        }
        if (settings.workshopAddress.isNotBlank()) {
            appendLine("نشانی: ${settings.workshopAddress}")
        }
    }
    appendLine(
        "${invoice.type.label} شماره ${invoice.number.toPersianDigits()}",
    )
    appendLine("مشتری: ${invoice.displayCustomer}")
    appendLine("تاریخ صدور: ${formatPersianDate(invoice.issuedAt)}")
    appendLine("وضعیت ارسال: ${invoice.deliveryStatus.label}")
    appendLine()
    invoice.items.forEachIndexed { index, item ->
        appendLine(
            "${(index + 1).toPersianText()}. ${item.description} — " +
                "${item.quantity.toPersianText()} ${item.unit} × " +
                "${item.unitPrice.toMoneyText(currencyUnit)} = " +
                item.lineTotal.toMoneyText(currencyUnit),
        )
    }
    appendLine()
    appendLine("جمع ردیف‌ها: ${invoice.subtotal.toMoneyText(currencyUnit)}")
    if (invoice.surchargeAmount > 0) {
        appendLine(
            "درصد اضافه: ${invoice.surchargeAmount.toMoneyText(currencyUnit)}",
        )
    }
    if (invoice.discount > 0) {
        appendLine("تخفیف: ${invoice.discount.toMoneyText(currencyUnit)}")
    }
    if (invoice.extraFee > 0) {
        appendLine(
            "${invoice.extraFeeLabel?.takeIf { it.isNotBlank() } ?: "هزینه اضافی"}: " +
                invoice.extraFee.toMoneyText(currencyUnit),
        )
    }
    if (invoice.vatEnabled && invoice.vatAmount > 0) {
        appendLine(
            "مالیات بر ارزش افزوده: ${invoice.vatAmount.toMoneyText(currencyUnit)}",
        )
    }
    appendLine("جمع کل: ${invoice.total.toMoneyText(currencyUnit)}")
    if (invoice.paidAmount > 0) {
        appendLine("پرداخت‌شده: ${invoice.paidAmount.toMoneyText(currencyUnit)}")
    }
    appendLine("مانده: ${invoice.remaining.toMoneyText(currencyUnit)}")
    val shareNotes = invoice.printNotes?.takeIf { it.isNotBlank() }
        ?: settings.defaultInvoiceNotes.takeIf { it.isNotBlank() }
    if (shareNotes != null) {
        appendLine()
        appendLine("توضیحات: $shareNotes")
    }
}.trim()
