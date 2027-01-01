package ir.ramin00542.boxmaking.feature.invoices.presentation.share

import android.graphics.Paint
import android.graphics.RectF
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.PAGE_WIDTH
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.MARGIN
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.Print
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.columnWidths
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.columnRight
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.GroupKind
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.DocRow
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.DocGroup
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.Fonts
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.paint
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.fillPaint
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.linePaint
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.fitPaint
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceDocumentRenderer.wrapText

/** گروه‌های جدول اقلام سند: سربرگ ستون‌ها و ردیف هر قلم. */
internal fun invoiceDocumentTableGroups(
    invoice: Invoice,
    currencyUnit: CurrencyUnit,
    fonts: Fonts,
): List<DocGroup> {
    val groups = mutableListOf<DocGroup>()
    val unit = currencyUnit.label

    // ---- جدول اقلام ستونی
    val headerLabels = listOf(
        "اقلام",
        "فی ($unit)",
        "مقدار",
        "تخفیف ($unit)",
        "قیمت کل ($unit)",
    )
    val tableHeaderHeight = 30f
    groups += DocGroup(
        listOf(
            DocRow(tableHeaderHeight) { canvas, top ->
                canvas.drawRect(
                    RectF(
                        MARGIN,
                        top,
                        PAGE_WIDTH - MARGIN,
                        top + tableHeaderHeight,
                    ),
                    fillPaint(Print.tableHeader),
                )
                canvas.drawRect(
                    RectF(
                        MARGIN,
                        top,
                        PAGE_WIDTH - MARGIN,
                        top + tableHeaderHeight,
                    ),
                    linePaint(),
                )
                val labelPaint = paint(
                    fonts.extraBold,
                    12f,
                    Print.ink,
                    Paint.Align.CENTER,
                )
                headerLabels.forEachIndexed { index, label ->
                    val right = columnRight(index)
                    val left = right - columnWidths[index]
                    if (index > 0) {
                        canvas.drawLine(
                            right,
                            top,
                            right,
                            top + tableHeaderHeight,
                            linePaint(),
                        )
                    }
                    canvas.drawText(
                        label,
                        (right + left) / 2,
                        top + 20f,
                        fitPaint(
                            labelPaint,
                            label,
                            columnWidths[index] - 8f,
                        ),
                    )
                }
            },
        ),
        kind = GroupKind.TABLE_HEADER,
    )

    val descPaint = paint(fonts.bold, 12.5f, Print.ink)
    val numberPaint = paint(
        fonts.regular,
        12.5f,
        Print.ink,
        Paint.Align.CENTER,
    )
    invoiceTableRows(invoice).forEach { row ->
        val descLines = wrapText(
            "${row.number.toPersianText()}. ${row.description}",
            descPaint,
            columnWidths[0] - 18f,
        )
        // شرح بلندتر از یک صفحه قطعه‌قطعه می‌شود؛ عددها در قطعه
        // اول می‌آیند و ادامه شرح در صفحه‌های بعد بریده نمی‌شود.
        descLines.chunked(30).forEachIndexed { chunkIndex, chunk ->
            val rowHeight = maxOf(34f, chunk.size * 18f + 14f)
            groups += DocGroup(
                listOf(
                    DocRow(rowHeight) { canvas, top ->
                        canvas.drawRect(
                            RectF(
                                MARGIN,
                                top,
                                PAGE_WIDTH - MARGIN,
                                top + rowHeight,
                            ),
                            linePaint(),
                        )
                        for (index in 1 until columnWidths.size) {
                            val x = columnRight(index)
                            canvas.drawLine(
                                x,
                                top,
                                x,
                                top + rowHeight,
                                linePaint(),
                            )
                        }
                        var baseline = top + 22f
                        chunk.forEach { line ->
                            canvas.drawText(
                                line,
                                columnRight(0) - 9f,
                                baseline,
                                descPaint,
                            )
                            baseline += 18f
                        }
                        if (chunkIndex == 0) {
                            val centerBaseline =
                                top + rowHeight / 2 + 4.5f
                            fun centerText(column: Int, text: String) {
                                val right = columnRight(column)
                                val left = right - columnWidths[column]
                                canvas.drawText(
                                    text,
                                    (right + left) / 2,
                                    centerBaseline,
                                    // عدد بزرگ در ستون خودش جا
                                    // می‌شود و روی ستون کناری نمی‌افتد.
                                    fitPaint(
                                        numberPaint,
                                        text,
                                        columnWidths[column] - 8f,
                                    ),
                                )
                            }
                            centerText(
                                1,
                                invoiceMoneyNumberText(
                                    row.unitPriceToman,
                                    currencyUnit,
                                ),
                            )
                            centerText(
                                2,
                                "${row.quantity.toPersianText()} " +
                                    row.unit,
                            )
                            centerText(
                                3,
                                if (row.discountToman > 0) {
                                    invoiceMoneyNumberText(
                                        row.discountToman,
                                        currencyUnit,
                                    )
                                } else {
                                    "–"
                                },
                            )
                            centerText(
                                4,
                                invoiceMoneyNumberText(
                                    row.lineTotalToman,
                                    currencyUnit,
                                ),
                            )
                        }
                    },
                ),
                kind = GroupKind.TABLE_ROW,
            )
        }
    }
    return groups
}
