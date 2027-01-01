package ir.ramin00542.boxmaking.feature.invoices.presentation.preview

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.component.CollapsibleChrome
import ir.ramin00542.boxmaking.core.designsystem.component.ScrollChromeContainer
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.customerBalanceAmountToman
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.customerBalanceLabel
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.INVOICE_DOCUMENT_FOOTER
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceShareSheet
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceDocumentTitle
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceMoneyNumberText
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoicePrintNotes
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceStampSignatureFooter
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceTableRows
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceTotalsRows

@Composable
internal fun DocumentItemsTable(invoice: Invoice, currencyUnit: CurrencyUnit) {
    val unit = currencyUnit.label
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DocumentPaper.TableHeader),
        ) {
            TableCell("اقلام", 3.4f, header = true)
            TableCell("فی ($unit)", 1.65f, header = true)
            TableCell("مقدار", 1.4f, header = true)
            TableCell("تخفیف ($unit)", 1.4f, header = true)
            TableCell("قیمت کل ($unit)", 1.55f, header = true)
        }
        invoiceTableRows(invoice).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                TableCell(
                    "${row.number.toPersianText()}. ${row.description}",
                    3.4f,
                    alignStart = true,
                    bold = true,
                )
                TableCell(
                    invoiceMoneyNumberText(row.unitPriceToman, currencyUnit),
                    1.65f,
                )
                TableCell(
                    "${row.quantity.toPersianText()} ${row.unit}",
                    1.4f,
                )
                TableCell(
                    if (row.discountToman > 0) {
                        invoiceMoneyNumberText(
                            row.discountToman,
                            currencyUnit,
                        )
                    } else {
                        "–"
                    },
                    1.4f,
                )
                TableCell(
                    invoiceMoneyNumberText(row.lineTotalToman, currencyUnit),
                    1.55f,
                )
            }
        }
    }
}

@Composable
internal fun androidx.compose.foundation.layout.RowScope.TableCell(
    text: String,
    weight: Float,
    header: Boolean = false,
    alignStart: Boolean = false,
    bold: Boolean = false,
) {
    Box(
        modifier = Modifier
            .weight(weight)
            .border(0.8.dp, DocumentPaper.Line)
            .padding(horizontal = 7.dp, vertical = 8.dp),
        contentAlignment = if (alignStart) {
            Alignment.CenterStart
        } else {
            Alignment.Center
        },
    ) {
        Text(
            text = text,
            color = DocumentPaper.Ink,
            fontSize = 11.5.sp,
            lineHeight = 16.sp,
            fontWeight = if (header || bold) {
                FontWeight.ExtraBold
            } else {
                FontWeight.Normal
            },
            textAlign = if (alignStart) TextAlign.Start else TextAlign.Center,
        )
    }
}

@Composable
internal fun DocumentTotalsTable(invoice: Invoice, currencyUnit: CurrencyUnit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        invoiceTotalsRows(invoice).forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (row.emphasized) {
                            DocumentPaper.TotalBand
                        } else {
                            DocumentPaper.Bg
                        },
                    )
                    .border(0.8.dp, DocumentPaper.Line)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = row.label,
                    color = DocumentPaper.Ink,
                    fontSize = if (row.emphasized) 13.5.sp else 12.5.sp,
                    fontWeight = if (row.emphasized) {
                        FontWeight.ExtraBold
                    } else {
                        FontWeight.Normal
                    },
                )
                Text(
                    text = row.amountToman.toMoneyText(currencyUnit),
                    color = if (row.emphasized) {
                        DocumentPaper.Olive
                    } else {
                        DocumentPaper.Ink
                    },
                    fontSize = if (row.emphasized) 14.sp else 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

/**
 * توضیح ثابت و مهر و امضا زیر برگه پیش‌نمایش، همان ترتیب و عنوان
 * خروجی مشتری: توضیح ثابت تمام‌عرض و مهر و امضا کنار هم (مهر راست و
 * امضا چپ)؛ فقط یکی باشد تمام‌عرض می‌آید. هیچ‌کدام تنظیم نشده باشد
 * چیزی نشان داده نمی‌شود.
 */
@Composable
internal fun DocumentStampSignatureFooter(settings: AppSettings) {
    val entries = invoiceStampSignatureFooter(settings)
    if (entries.isEmpty()) return
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(0.8.dp, DocumentPaper.Line)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        entries.firstOrNull { it.label == "توضیح ثابت" }?.let { entry ->
            DocumentFooterEntry(entry.label, entry.text)
        }
        val stampSignature = entries.filter {
            it.label == "مهر" || it.label == "امضا"
        }
        if (stampSignature.size == 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                stampSignature.forEach { entry ->
                    Column(modifier = Modifier.weight(1f)) {
                        DocumentFooterEntry(entry.label, entry.text)
                    }
                }
            }
        } else {
            stampSignature.forEach { entry ->
                DocumentFooterEntry(entry.label, entry.text)
            }
        }
    }
}

/** یک بخش ثابت زیر سند پیش‌نمایش: عنوان زیتونی و متن زیرش. */
@Composable
private fun DocumentFooterEntry(label: String, text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            color = DocumentPaper.Olive,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.5.sp,
        )
        Text(
            text = text,
            color = DocumentPaper.Ink,
            fontSize = 12.sp,
            lineHeight = 19.sp,
        )
    }
}

/** متن اشتراک‌گذاری سند؛ یادداشت داخلی در آن نیست. */
fun invoiceShareText(
    invoice: Invoice,
    settings: AppSettings,
    currencyUnit: CurrencyUnit,
    customerInfo: InvoiceCustomerExportInfo = InvoiceCustomerExportInfo(),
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
        "${invoiceDocumentTitle(invoice)} شماره " +
            invoice.number.toPersianDigits(),
    )
    appendLine("مشتری: ${invoice.displayCustomer}")
    customerInfo.address?.takeIf { it.isNotBlank() }?.let { address ->
        appendLine("نشانی مشتری: $address")
    }
    appendLine("تاریخ صدور: ${formatPersianDate(invoice.issuedAt)}")
    invoice.dueAt?.let { dueAt ->
        appendLine("تاریخ سررسید: ${formatPersianDate(dueAt)}")
    }
    appendLine("وضعیت ارسال: ${invoice.deliveryStatus.label}")
    appendLine()
    invoiceTableRows(invoice).forEach { row ->
        appendLine(
            "${row.number.toPersianText()}. ${row.description} — " +
                "${row.quantity.toPersianText()} ${row.unit} × " +
                "${row.unitPriceToman.toMoneyText(currencyUnit)}" +
                if (row.discountToman > 0) {
                    " − تخفیف ${row.discountToman.toMoneyText(currencyUnit)}"
                } else {
                    ""
                } +
                " = ${row.lineTotalToman.toMoneyText(currencyUnit)}",
        )
    }
    appendLine()
    invoiceTotalsRows(invoice).forEach { row ->
        appendLine("${row.label}: ${row.amountToman.toMoneyText(currencyUnit)}")
    }
    customerInfo.totalRemainingToman?.let { totalRemaining ->
        appendLine(
            "${customerBalanceLabel(totalRemaining)}: " +
                customerBalanceAmountToman(totalRemaining)
                    .toMoneyText(currencyUnit),
        )
    }
    invoicePrintNotes(invoice, settings)?.let { notes ->
        appendLine()
        appendLine("توضیحات: $notes")
    }
    // توضیح ثابت و مهر و امضا زیر سند و پیش از پانویس برنامه می‌آید.
    invoiceStampSignatureFooter(settings).forEach { entry ->
        appendLine()
        appendLine("${entry.label}: ${entry.text}")
    }
    appendLine()
    appendLine(INVOICE_DOCUMENT_FOOTER)
}.trim()
