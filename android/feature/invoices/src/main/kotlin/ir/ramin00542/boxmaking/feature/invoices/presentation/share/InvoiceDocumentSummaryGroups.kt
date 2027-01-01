package ir.ramin00542.boxmaking.feature.invoices.presentation.share

import android.graphics.Paint
import android.graphics.RectF
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.toMoneyText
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

/** گروه‌های پایانی سند: توضیحات چاپی، جمع‌ها، مانده حساب و پانویس. */
internal fun invoiceDocumentSummaryGroups(
    invoice: Invoice,
    settings: AppSettings,
    currencyUnit: CurrencyUnit,
    customerInfo: InvoiceCustomerExportInfo,
    fonts: Fonts,
): List<DocGroup> {
    val groups = mutableListOf<DocGroup>()

    // ---- توضیحات چاپی جدا زیر جدول؛ یادداشت داخلی نمی‌آید.
    // توضیح بلند قطعه‌قطعه رسم می‌شود تا در PDF بریده نشود.
    invoicePrintNotes(invoice, settings)?.let { notes ->
        val notesPaint = paint(fonts.regular, 12f, Print.ink)
        val notesLines = wrapText(notes, notesPaint, CONTENT_WIDTH - 28f)
        val notesRows = mutableListOf<DocRow>()
        notesRows += spacerRow(10f)
        notesLines.chunked(30).forEachIndexed { chunkIndex, chunk ->
            val chunkHeight = if (chunkIndex == 0) {
                34f + chunk.size * 18f + 8f
            } else {
                chunk.size * 18f + 16f
            }
            notesRows += DocRow(chunkHeight) { canvas, top ->
                canvas.drawRect(
                    RectF(
                        MARGIN,
                        top,
                        PAGE_WIDTH - MARGIN,
                        top + chunkHeight,
                    ),
                    linePaint(),
                )
                var baseline = top + 24f
                if (chunkIndex == 0) {
                    canvas.drawText(
                        "توضیحات",
                        PAGE_WIDTH - MARGIN - 14f,
                        baseline,
                        paint(fonts.extraBold, 12.5f, Print.olive),
                    )
                    baseline += 22f
                }
                chunk.forEach { line ->
                    if (line.isNotEmpty()) {
                        canvas.drawText(
                            line,
                            PAGE_WIDTH - MARGIN - 14f,
                            baseline,
                            notesPaint,
                        )
                    }
                    baseline += 18f
                }
            }
        }
        groups += DocGroup(notesRows, keepTogether = false)
    }

    // ---- جدول جمع‌ها با مبلغ کل برجسته
    val totalsRows = invoiceTotalsRows(invoice)
    val totalsGroupRows = mutableListOf<DocRow>()
    totalsGroupRows += spacerRow(12f)
    totalsRows.forEach { row ->
        val rowHeight = if (row.emphasized) 34f else 28f
        totalsGroupRows += DocRow(rowHeight) { canvas, top ->
            if (row.emphasized) {
                canvas.drawRect(
                    RectF(
                        MARGIN,
                        top,
                        PAGE_WIDTH - MARGIN,
                        top + rowHeight,
                    ),
                    fillPaint(Print.totalBand),
                )
            }
            canvas.drawRect(
                RectF(
                    MARGIN,
                    top,
                    PAGE_WIDTH - MARGIN,
                    top + rowHeight,
                ),
                linePaint(),
            )
            val baseline = top + rowHeight / 2 + 4.5f
            // برچسب و مبلغ بزرگ روی هم نمی‌افتند؛ هر کدام در
            // سهم خودش از عرض ردیف جا می‌شود.
            val labelPaint = if (row.emphasized) {
                paint(fonts.extraBold, 13.5f, Print.ink)
            } else {
                paint(fonts.regular, 12.5f, Print.ink)
            }
            val amountText = row.amountToman.toMoneyText(currencyUnit)
            val amountPaint = if (row.emphasized) {
                paint(
                    fonts.extraBold,
                    14f,
                    Print.olive,
                    Paint.Align.LEFT,
                )
            } else {
                paint(
                    fonts.bold,
                    12.5f,
                    Print.ink,
                    Paint.Align.LEFT,
                )
            }
            val available = CONTENT_WIDTH - 40f
            val labelWidth = labelPaint.measureText(row.label)
            val amountWidth = amountPaint.measureText(amountText)
            val fittedAmount = if (labelWidth + amountWidth > available) {
                fitPaint(
                    amountPaint,
                    amountText,
                    (available - labelWidth).coerceAtLeast(60f),
                )
            } else {
                amountPaint
            }
            val fittedLabel = fitPaint(
                labelPaint,
                row.label,
                (available - fittedAmount.measureText(amountText))
                    .coerceAtLeast(60f),
            )
            canvas.drawText(
                row.label,
                PAGE_WIDTH - MARGIN - 14f,
                baseline,
                fittedLabel,
            )
            canvas.drawText(
                amountText,
                MARGIN + 14f,
                baseline,
                fittedAmount,
            )
        }
    }
    groups += DocGroup(totalsGroupRows, keepTogether = false)

    // ---- مانده کل حساب مشتری با مبنای روشن
    customerInfo.totalRemainingToman?.let { totalRemaining ->
        groups += DocGroup(
            listOf(
                spacerRow(12f),
                DocRow(30f) { canvas, top ->
                    canvas.drawLine(
                        MARGIN,
                        top,
                        PAGE_WIDTH - MARGIN,
                        top,
                        linePaint(1.1f),
                    )
                    val remainingLabelPaint =
                        paint(fonts.extraBold, 12.5f, Print.ink)
                    val remainingText =
                        customerBalanceAmountToman(totalRemaining).toMoneyText(currencyUnit)
                    val remainingPaint = paint(
                        fonts.extraBold,
                        13.5f,
                        Print.olive,
                        Paint.Align.LEFT,
                    )
                    val remainingAvailable = CONTENT_WIDTH - 12f
                    val fittedRemaining = fitPaint(
                        remainingPaint,
                        remainingText,
                        (remainingAvailable -
                            remainingLabelPaint.measureText(
                                customerBalanceLabel(totalRemaining),
                            )).coerceAtLeast(60f),
                    )
                    canvas.drawText(
                        customerBalanceLabel(totalRemaining),
                        PAGE_WIDTH - MARGIN,
                        top + 22f,
                        fitPaint(
                            remainingLabelPaint,
                            customerBalanceLabel(totalRemaining),
                            (remainingAvailable -
                                fittedRemaining.measureText(
                                    remainingText,
                                )).coerceAtLeast(60f),
                        ),
                    )
                    canvas.drawText(
                        remainingText,
                        MARGIN,
                        top + 22f,
                        fittedRemaining,
                    )
                },
            ),
        )
    }

    // ---- توضیح ثابت و مهر و امضا زیر سند، پیش از پانویس برنامه؛
    // متن بلند قطعه‌قطعه رسم می‌شود تا در PDF بریده نشود.
    val footerEntries = invoiceStampSignatureFooter(settings)
    if (footerEntries.isNotEmpty()) {
        val footerTextPaint = paint(fonts.regular, 12f, Print.ink)
        val footerLabelPaint = paint(fonts.extraBold, 12.5f, Print.olive)
        groups += DocGroup(
            listOf(
                spacerRow(14f),
                DocRow(10f) { canvas, top ->
                    canvas.drawLine(
                        MARGIN,
                        top,
                        PAGE_WIDTH - MARGIN,
                        top,
                        linePaint(1.1f),
                    )
                },
            ),
        )
        // توضیح ثابت تمام‌عرض زیر سند.
        footerEntries.firstOrNull { it.label == "توضیح ثابت" }
            ?.let { entry ->
                val lines = wrapText(
                    entry.text,
                    footerTextPaint,
                    CONTENT_WIDTH,
                )
                val rows = mutableListOf<DocRow>()
                lines.chunked(30).forEachIndexed { chunkIndex, chunk ->
                    val chunkHeight = chunk.size * 18f +
                        if (chunkIndex == 0) 22f else 0f
                    rows += DocRow(chunkHeight) { canvas, top ->
                        var baseline = top + 14f
                        if (chunkIndex == 0) {
                            canvas.drawText(
                                entry.label,
                                PAGE_WIDTH - MARGIN,
                                baseline,
                                footerLabelPaint,
                            )
                            baseline += 22f
                        }
                        chunk.forEach { line ->
                            if (line.isNotEmpty()) {
                                canvas.drawText(
                                    line,
                                    PAGE_WIDTH - MARGIN,
                                    baseline,
                                    footerTextPaint,
                                )
                            }
                            baseline += 18f
                        }
                    }
                }
                groups += DocGroup(rows, keepTogether = false)
            }
        // مهر و امضا کنار هم: مهر راست و امضا چپ، هر کدام در ستون
        // خودش؛ فقط یکی باشد تمام‌عرض می‌آید تا جای خالی نماند.
        val stampSignature = footerEntries.filter {
            it.label == "مهر" || it.label == "امضا"
        }
        if (stampSignature.size == 2) {
            val columnWidth = (CONTENT_WIDTH - 24f) / 2
            val columns = stampSignature.map { entry ->
                entry to wrapText(entry.text, footerTextPaint, columnWidth)
            }
            val lineCount = columns.maxOf { it.second.size }
            val rows = mutableListOf<DocRow>()
            rows += spacerRow(10f)
            (0 until lineCount).chunked(30)
                .forEachIndexed { chunkIndex, indices ->
                    val chunkHeight = indices.size * 18f +
                        if (chunkIndex == 0) 22f else 0f
                    rows += DocRow(chunkHeight) { canvas, top ->
                        var baseline = top + 14f
                        if (chunkIndex == 0) {
                            columns.forEachIndexed { columnIndex, (entry, _) ->
                                val rightEdge = if (columnIndex == 0) {
                                    PAGE_WIDTH - MARGIN
                                } else {
                                    MARGIN + columnWidth
                                }
                                canvas.drawText(
                                    entry.label,
                                    rightEdge,
                                    baseline,
                                    footerLabelPaint,
                                )
                            }
                            baseline += 22f
                        }
                        indices.forEach { lineIndex ->
                            columns.forEachIndexed { columnIndex, (_, lines) ->
                                val line = lines.getOrNull(lineIndex)
                                if (!line.isNullOrEmpty()) {
                                    val rightEdge = if (columnIndex == 0) {
                                        PAGE_WIDTH - MARGIN
                                    } else {
                                        MARGIN + columnWidth
                                    }
                                    canvas.drawText(
                                        line,
                                        rightEdge,
                                        baseline,
                                        footerTextPaint,
                                    )
                                }
                            }
                            baseline += 18f
                        }
                    }
                }
            groups += DocGroup(rows, keepTogether = false)
        } else {
            stampSignature.forEach { entry ->
                val lines = wrapText(
                    entry.text,
                    footerTextPaint,
                    CONTENT_WIDTH,
                )
                val rows = mutableListOf<DocRow>()
                rows += spacerRow(10f)
                lines.chunked(30).forEachIndexed { chunkIndex, chunk ->
                    val chunkHeight = chunk.size * 18f +
                        if (chunkIndex == 0) 22f else 0f
                    rows += DocRow(chunkHeight) { canvas, top ->
                        var baseline = top + 14f
                        if (chunkIndex == 0) {
                            canvas.drawText(
                                entry.label,
                                PAGE_WIDTH - MARGIN,
                                baseline,
                                footerLabelPaint,
                            )
                            baseline += 22f
                        }
                        chunk.forEach { line ->
                            if (line.isNotEmpty()) {
                                canvas.drawText(
                                    line,
                                    PAGE_WIDTH - MARGIN,
                                    baseline,
                                    footerTextPaint,
                                )
                            }
                            baseline += 18f
                        }
                    }
                }
                groups += DocGroup(rows, keepTogether = false)
            }
        }
    }

    // ---- پانویس خود برنامه
    val footerPaint = paint(
        fonts.regular,
        10.5f,
        Print.muted,
        Paint.Align.CENTER,
    )
    val footerLines = wrapText(
        INVOICE_DOCUMENT_FOOTER,
        footerPaint,
        CONTENT_WIDTH - 20f,
    )
    groups += DocGroup(
        listOf(
            spacerRow(14f),
            DocRow(footerLines.size * 16f) { canvas, top ->
                var baseline = top + 12f
                footerLines.forEach { line ->
                    canvas.drawText(
                        line,
                        PAGE_WIDTH / 2,
                        baseline,
                        footerPaint,
                    )
                    baseline += 16f
                }
            },
        ),
    )
    return groups
}
