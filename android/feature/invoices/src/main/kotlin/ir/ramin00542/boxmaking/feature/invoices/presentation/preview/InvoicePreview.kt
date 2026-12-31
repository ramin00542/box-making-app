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
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceTableRows
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceTotalsRows

// پالت برگه سند؛ همیشه روشن و چاپی است و تم برنامه خرابش نمی‌کند.
private object DocumentPaper {
    val Bg = Color(0xFFFFFFFF)
    val HeaderBand = Color(0xFFF3EEDD)
    val CustomerBar = Color(0xFFF8F4E6)
    val TableHeader = Color(0xFFE9E4CC)
    val TotalBand = Color(0xFFE9E4CC)
    val Olive = Color(0xFF5F6F1F)
    val OliveStrip = Color(0xFF6B7A2A)
    val Ink = Color(0xFF1A1A14)
    val Muted = Color(0xFF5C5C50)
    val Line = Color(0xFFCFC8A8)
}

/**
 * پیش‌نمایش سند به مدل برگه جدولی خروجی: سربرگ کرمی و زیتونی با عنوان
 * وسط و مشخصات کارگاه و تاریخ و شماره، نوار مشتری با نشانی، جدول
 * اقلام ستونی، توضیحات چاپی جدا، جدول جمع‌ها با مبلغ کل برجسته،
 * مانده کل حساب مشتری و پانویس خود برنامه. برگه همیشه روشن است تا
 * در تم تیره هم همان چیزی دیده شود که مشتری می‌گیرد. یادداشت داخلی
 * هرگز اینجا نمی‌آید. دکمه اشتراک‌گذاری برگه انتخاب مدل ارسال
 * (متن، عکس، PDF و فایل اکسل) را باز می‌کند.
 */
@Composable
fun InvoicePreviewDialog(
    invoice: Invoice,
    settings: AppSettings,
    currencyUnit: CurrencyUnit,
    onDismiss: () -> Unit,
    onShareTextWithFileChange: (Boolean) -> Unit = {},
    customerInfo: InvoiceCustomerExportInfo = InvoiceCustomerExportInfo(),
    /**
     * دلیل بسته‌بودن اشتراک، مثل ذخیره‌نشده‌بودن فرم؛ null یعنی سند
     * ذخیره‌شده است و اشتراک با داده تازه انجام می‌شود.
     */
    shareBlockedReason: String? = null,
    /** ذخیره سند پیش از اشتراک، با تأیید روشن کاربر. */
    onSaveBeforeShare: (() -> Unit)? = null,
) {
    var showShareSheet by rememberSaveable { mutableStateOf(false) }
    var showSaveConfirm by rememberSaveable { mutableStateOf(false) }
    if (showSaveConfirm && shareBlockedReason != null) {
        ConfirmDialog(
            title = "اول سند ذخیره شود؟",
            message = shareBlockedReason +
                " با ذخیره، سند ثبت می‌شود و اشتراک را از جزئیات " +
                "همان سند با داده تازه انجام می‌دهی.",
            confirmText = "ذخیره کن",
            onConfirm = {
                showSaveConfirm = false
                onSaveBeforeShare?.invoke()
            },
            onDismiss = { showSaveConfirm = false },
        )
    }
    if (showShareSheet && shareBlockedReason == null) {
        InvoiceShareSheet(
            invoice = invoice,
            settings = settings,
            currencyUnit = currencyUnit,
            onDismiss = { showShareSheet = false },
            onShareTextWithFileChange = onShareTextWithFileChange,
            customerInfo = customerInfo,
        )
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        ScrollChromeContainer(
            modifier = Modifier.background(WorkshopColors.Bg),
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
            CollapsibleChrome {
            CurvedHeader(
                pill = true,
                title = "پیش‌نمایش ${invoice.type.label}",
                subtitle = "همان چیزی که مشتری می‌بیند",
                onBack = onDismiss,
            )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Box(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(18.dp))
                    .background(DocumentPaper.Bg)
                    .border(
                        1.dp,
                        DocumentPaper.Line,
                        androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DocumentHeader(invoice, settings)
                DocumentCustomerBar(invoice, customerInfo)
                Text(
                    text = "وضعیت سند: ${invoice.status.label} · " +
                        "وضعیت ارسال: ${invoice.deliveryStatus.label}",
                    color = DocumentPaper.Muted,
                    fontSize = 11.sp,
                )
                DocumentItemsTable(invoice, currencyUnit)
                // سند قدیمی بدون توضیحات چاپی، توضیحات پیش‌فرض تنظیمات
                // را در پیش‌نمایش می‌بیند؛ روی خود سند ذخیره نمی‌شود.
                invoicePrintNotes(invoice, settings)?.let { notes ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.8.dp, DocumentPaper.Line)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "توضیحات",
                            color = DocumentPaper.Olive,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                        )
                        Text(
                            text = notes,
                            color = DocumentPaper.Ink,
                            fontSize = 12.sp,
                            lineHeight = 19.sp,
                        )
                    }
                }
                DocumentTotalsTable(invoice, currencyUnit)
                customerInfo.totalRemainingToman?.let { totalRemaining ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = customerBalanceLabel(totalRemaining),
                            color = DocumentPaper.Ink,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = customerBalanceAmountToman(totalRemaining)
                                .toMoneyText(currencyUnit),
                            color = DocumentPaper.Olive,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                        )
                    }
                }
                Text(
                    text = INVOICE_DOCUMENT_FOOTER,
                    color = DocumentPaper.Muted,
                    fontSize = 10.5.sp,
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                // پدینگ پایین برگه تا پانویس زیر دکمه‌های شناور نرود.
                Spacer(modifier = Modifier.height(150.dp))
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (shareBlockedReason != null) {
                    Text(
                        text = shareBlockedReason,
                        color = WorkshopColors.Warn,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                    )
                }
                PrimaryPillButton(
                    text = if (shareBlockedReason == null) {
                        "اشتراک‌گذاری"
                    } else {
                        "اول ذخیره کن"
                    },
                    onClick = {
                        if (shareBlockedReason == null) {
                            showShareSheet = true
                        } else {
                            showSaveConfirm = true
                        }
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
    }
}

@Composable
private fun DocumentHeader(invoice: Invoice, settings: AppSettings) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DocumentPaper.HeaderBand),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .background(DocumentPaper.OliveStrip),
        )
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = invoiceDocumentTitle(invoice),
                color = DocumentPaper.Ink,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1.2f),
                ) {
                    if (settings.workshopName.isNotBlank()) {
                        // جای لوگوی کارگاه: دایره زیتونی با حرف اول نام.
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(DocumentPaper.Olive),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = settings.workshopName.trim().take(1),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (settings.workshopName.isNotBlank()) {
                            Text(
                                text = settings.workshopName,
                                color = DocumentPaper.Ink,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                            )
                        }
                        if (settings.showWorkshopContactOnInvoice) {
                            if (settings.workshopAddress.isNotBlank()) {
                                Text(
                                    text = "نشانی: ${settings.workshopAddress}",
                                    color = DocumentPaper.Muted,
                                    fontSize = 11.5.sp,
                                )
                            }
                            if (settings.workshopPhone.isNotBlank()) {
                                Text(
                                    text = "تلفن: " +
                                        settings.workshopPhone.toPersianDigits(),
                                    color = DocumentPaper.Muted,
                                    fontSize = 11.5.sp,
                                )
                            }
                        }
                    }
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    horizontalAlignment = Alignment.Start,
                ) {
                    Text(
                        text = "تاریخ: ${formatPersianDate(invoice.issuedAt)}",
                        color = DocumentPaper.Ink,
                        fontSize = 11.5.sp,
                    )
                    Text(
                        text = "شماره ${invoice.type.label}: " +
                            invoice.number.toPersianDigits(),
                        color = DocumentPaper.Ink,
                        fontSize = 11.5.sp,
                    )
                    invoice.dueAt?.let { dueAt ->
                        Text(
                            text = "سررسید: ${formatPersianDate(dueAt)}",
                            color = DocumentPaper.Ink,
                            fontSize = 11.5.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentCustomerBar(
    invoice: Invoice,
    customerInfo: InvoiceCustomerExportInfo,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DocumentPaper.CustomerBar)
            .border(0.8.dp, DocumentPaper.Line)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "مشتری",
                color = DocumentPaper.Olive,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.5.sp,
            )
            Text(
                text = invoice.displayCustomer,
                color = DocumentPaper.Ink,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.5.sp,
            )
        }
        customerInfo.address?.takeIf { it.isNotBlank() }?.let { address ->
            Text(
                text = "نشانی: $address",
                color = DocumentPaper.Muted,
                fontSize = 11.5.sp,
            )
        }
    }
}

@Composable
private fun DocumentItemsTable(invoice: Invoice, currencyUnit: CurrencyUnit) {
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
private fun androidx.compose.foundation.layout.RowScope.TableCell(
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
private fun DocumentTotalsTable(invoice: Invoice, currencyUnit: CurrencyUnit) {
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
    appendLine()
    appendLine(INVOICE_DOCUMENT_FOOTER)
}.trim()
