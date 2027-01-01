package ir.ramin00542.boxmaking.feature.invoices.presentation.share

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.PAGE_WIDTH
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.MARGIN
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.CONTENT_WIDTH
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.Print
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.DocRow
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.DocGroup
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.Fonts
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.paint
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.fillPaint
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.linePaint
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.fitPaint
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.wrapText
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.spacerRow

/** گروه سربرگ سند: عنوان، مشخصات کارگاه، تاریخ و شماره. */
internal fun invoiceDocumentHeaderGroup(
    invoice: Invoice,
    settings: AppSettings,
    fonts: Fonts,
): DocGroup {
    // ---- سربرگ کرمی و زیتونی: عنوان وسط، کارگاه راست، تاریخ و شماره چپ
    val workshopLines = mutableListOf<Pair<String, Boolean>>()
    if (settings.workshopName.isNotBlank()) {
        workshopLines += settings.workshopName to true
    }
    if (settings.showWorkshopContactOnInvoice) {
        if (settings.workshopAddress.isNotBlank()) {
            workshopLines += "نشانی: ${settings.workshopAddress}" to false
        }
        if (settings.workshopPhone.isNotBlank()) {
            workshopLines +=
                "تلفن: ${settings.workshopPhone.toPersianDigits()}" to false
        }
    }
    val metaLines = mutableListOf(
        "تاریخ: ${invoiceExportDateText(invoice.issuedAt)}",
        "شماره ${invoice.type.label}: " +
            invoice.number.toPersianDigits(),
    )
    invoice.dueAt?.let { dueAt ->
        metaLines += "سررسید: ${invoiceExportDateText(dueAt)}"
    }
    // خط‌های شکسته نشانی بلند هم در ارتفاع سربرگ حساب می‌شوند تا
    // متن از کادر کرمی بیرون نزند.
    val wrappedWorkshopLines = workshopLines.flatMap { (line, bold) ->
        val linePaint = if (bold) {
            paint(fonts.extraBold, 14f, Print.ink)
        } else {
            paint(fonts.regular, 11.5f, Print.muted)
        }
        wrapText(line, linePaint, 215f).map { it to bold }
    }
    val headerLineCount =
        maxOf(wrappedWorkshopLines.size, metaLines.size, 1)
    // لوگوی واقعی کارگاه اگر انتخاب شده باشد در سربرگ می‌آید؛ نبودنش
    // یا خوانده‌نشدنش همان دایره حرف اول نام کارگاه را نگه می‌دارد.
    val logoBitmap = decodeWorkshopLogo(settings.workshopLogoPath)
    val hasLogoPlace = logoBitmap != null ||
        settings.workshopName.isNotBlank()
    // سربرگ ردیف‌ردیف ساخته می‌شود تا نشانی بسیار بلند کارگاه در
    // PDF وسط صفحه بریده نشود و ادامه‌اش صفحه بعد بیاید.
    val headerRows = mutableListOf<DocRow>()
    headerRows += DocRow(40f) { canvas, top ->
        canvas.drawRect(
            RectF(MARGIN, top, PAGE_WIDTH - MARGIN, top + 40f),
            fillPaint(Print.headerBand),
        )
        // نوار زیتونی بالای سربرگ.
        canvas.drawRect(
            RectF(MARGIN, top, PAGE_WIDTH - MARGIN, top + 7f),
            fillPaint(Print.oliveStrip),
        )
        // عنوان سند وسط سربرگ؛ بلند باشد کوچک می‌شود تا روی
        // لوگو و لبه‌ها نیفتد.
        val title = invoiceDocumentTitle(invoice)
        canvas.drawText(
            title,
            PAGE_WIDTH / 2,
            top + 32f,
            fitPaint(
                paint(
                    fonts.extraBold,
                    19f,
                    Print.ink,
                    Paint.Align.CENTER,
                ),
                title,
                CONTENT_WIDTH - 110f,
            ),
        )
        // جای لوگوی کارگاه: عکس لوگو اگر هست، وگرنه دایره زیتونی با
        // حرف اول نام کارگاه.
        if (hasLogoPlace) {
            val centerX = PAGE_WIDTH - MARGIN - 28f
            val centerY = top + 23f
            if (logoBitmap != null) {
                val radius = 15f
                canvas.save()
                canvas.clipPath(
                    Path().apply {
                        addCircle(
                            centerX,
                            centerY,
                            radius,
                            Path.Direction.CW,
                        )
                    },
                )
                canvas.drawBitmap(
                    logoBitmap,
                    null,
                    RectF(
                        centerX - radius,
                        centerY - radius,
                        centerX + radius,
                        centerY + radius,
                    ),
                    Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG),
                )
                canvas.restore()
            } else {
                canvas.drawCircle(
                    centerX,
                    centerY,
                    15f,
                    fillPaint(Print.olive),
                )
                canvas.drawText(
                    settings.workshopName.trim().take(1),
                    centerX,
                    centerY + 6f,
                    paint(
                        fonts.extraBold,
                        15f,
                        Print.onOlive,
                        Paint.Align.CENTER,
                    ),
                )
            }
        }
    }
    for (lineIndex in 0 until headerLineCount) {
        val workshopLine = wrappedWorkshopLines.getOrNull(lineIndex)
        val metaLine = metaLines.getOrNull(lineIndex)
        headerRows += DocRow(18f) { canvas, top ->
            canvas.drawRect(
                RectF(MARGIN, top, PAGE_WIDTH - MARGIN, top + 18f),
                fillPaint(Print.headerBand),
            )
            if (workshopLine != null) {
                val (line, bold) = workshopLine
                val linePaint = if (bold) {
                    paint(fonts.extraBold, 14f, Print.ink)
                } else {
                    paint(fonts.regular, 11.5f, Print.muted)
                }
                canvas.drawText(
                    line,
                    PAGE_WIDTH - MARGIN - 14f,
                    top + 14f,
                    linePaint,
                )
            }
            if (metaLine != null) {
                val metaPaint = paint(
                    fonts.regular,
                    11.5f,
                    Print.ink,
                    Paint.Align.LEFT,
                )
                canvas.drawText(
                    metaLine,
                    MARGIN + 14f,
                    top + 14f,
                    fitPaint(metaPaint, metaLine, 215f),
                )
            }
        }
    }
    headerRows += spacerRow(10f)
    return DocGroup(headerRows)
}

/** گروه نوار مشتری سند: نام، نشانی و وضعیت سند. */
internal fun invoiceDocumentCustomerGroup(
    invoice: Invoice,
    customerInfo: InvoiceCustomerExportInfo,
    fonts: Fonts,
): DocGroup {
    // ---- نوار مشتری با نام و نشانی؛ نام و نشانی بلند شکسته و
    // ردیف‌ردیف رسم می‌شوند تا در PDF بریده نشوند و روی هم نیفتند.
    val customerNamePaint = paint(fonts.extraBold, 13.5f, Print.ink)
    val customerNameLines = wrapText(
        invoice.displayCustomer,
        customerNamePaint,
        CONTENT_WIDTH - 90f,
    )
    val customerAddress = customerInfo.address
        ?.takeIf { it.isNotBlank() }
    val addressPaint = paint(fonts.regular, 11.5f, Print.muted)
    val addressLines = customerAddress?.let {
        wrapText("نشانی: $it", addressPaint, CONTENT_WIDTH - 28f)
    }.orEmpty()
    val customerRows = mutableListOf<DocRow>()
    val customerFirstHeight = 16f + customerNameLines.size * 18f
    customerRows += DocRow(customerFirstHeight) { canvas, top ->
        canvas.drawRect(
            RectF(
                MARGIN,
                top,
                PAGE_WIDTH - MARGIN,
                top + customerFirstHeight,
            ),
            fillPaint(Print.customerBar),
        )
        canvas.drawRect(
            RectF(
                MARGIN,
                top,
                PAGE_WIDTH - MARGIN,
                top + customerFirstHeight,
            ),
            linePaint(),
        )
        canvas.drawText(
            "مشتری",
            PAGE_WIDTH - MARGIN - 14f,
            top + 23f,
            paint(fonts.extraBold, 12.5f, Print.olive),
        )
        var baseline = top + 23f
        customerNameLines.forEach { line ->
            canvas.drawText(
                line,
                PAGE_WIDTH - MARGIN - 62f,
                baseline,
                customerNamePaint,
            )
            baseline += 18f
        }
    }
    addressLines.chunked(30).forEach { chunk ->
        val chunkHeight = chunk.size * 17f + 8f
        customerRows += DocRow(chunkHeight) { canvas, top ->
            canvas.drawRect(
                RectF(
                    MARGIN,
                    top,
                    PAGE_WIDTH - MARGIN,
                    top + chunkHeight,
                ),
                fillPaint(Print.customerBar),
            )
            canvas.drawRect(
                RectF(
                    MARGIN,
                    top,
                    PAGE_WIDTH - MARGIN,
                    top + chunkHeight,
                ),
                linePaint(),
            )
            var baseline = top + 17f
            chunk.forEach { line ->
                canvas.drawText(
                    line,
                    PAGE_WIDTH - MARGIN - 14f,
                    baseline,
                    addressPaint,
                )
                baseline += 17f
            }
        }
    }
    customerRows += DocRow(22f) { canvas, top ->
        val statusText = "وضعیت سند: ${invoice.status.label} · " +
            "وضعیت ارسال: ${invoice.deliveryStatus.label}"
        canvas.drawText(
            statusText,
            PAGE_WIDTH - MARGIN,
            top + 16f,
            fitPaint(
                paint(fonts.regular, 11f, Print.muted),
                statusText,
                CONTENT_WIDTH,
            ),
        )
    }
    customerRows += spacerRow(4f)
    return DocGroup(customerRows)
}

/**
 * خواندن عکس لوگوی کارگاه از حافظه داخلی برنامه با نمونه‌برداری
 * کاهشی تا عکس بزرگ گوشی حافظه رندر سند را پر نکند؛ مسیر خالی یا
 * فایل ناموجود و خراب null است و سربرگ به حرف اول نام برمی‌گردد.
 */
private fun decodeWorkshopLogo(path: String?): Bitmap? {
    if (path.isNullOrBlank()) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sampleSize = 1
    while (bounds.outWidth / (sampleSize * 2) >= 256 ||
        bounds.outHeight / (sampleSize * 2) >= 256
    ) {
        sampleSize *= 2
    }
    return BitmapFactory.decodeFile(
        path,
        BitmapFactory.Options().apply { inSampleSize = sampleSize },
    )
}
