package ir.ramin00542.boxmaking.feature.invoices.presentation.share

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopTypeface
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import java.io.ByteArrayOutputStream
import kotlin.math.ceil
import kotlin.math.min

/**
 * رندر سند فاکتور و پیش‌فاکتور روی Canvas برای عکس PNG و PDF.
 *
 * هر دو خروجی یک مدل جدولی روشن و چاپی‌اند و به تم روشن یا تیره برنامه
 * وابسته نیستند: سربرگ کرمی و زیتونی ملایم با عنوان سند وسط و مشخصات
 * کارگاه و تاریخ و شماره، نوار مشتری با نشانی، جدول اقلام ستونی
 * (اقلام، فی، مقدار، تخفیف، قیمت کل)، توضیحات چاپی جدا، جدول جمع‌ها
 * با مبلغ کل برجسته، مانده کل حساب مشتری و پانویس خود برنامه.
 * PDF سند A4 است؛ اگر ردیف‌ها زیاد باشند چندصفحه‌ای می‌شود، سربرگ
 * جدول در صفحه ادامه تکرار می‌شود و شرح یا توضیح بلندتر از صفحه
 * قطعه‌قطعه در صفحه‌های بعد ادامه پیدا می‌کند و بریده نمی‌شود.
 * عکس همان چیدمان با وضوح کامل عرض در یک تصویر بلند و خواناست و
 * عدد بسیار بزرگ در ستون خودش جا می‌شود. یادداشت داخلی نمی‌آید.
 */
object InvoiceDocumentRenderer {

    // اندازه A4 به پوینت؛ چیدمان در همین واحد حساب می‌شود و عکس با
    // مقیاس بزرگ‌تر روی همان چیدمان رسم می‌شود.
    private const val PAGE_WIDTH = 595f
    private const val PAGE_HEIGHT = 842f
    private const val MARGIN = 36f
    private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN * 2
    private const val IMAGE_WIDTH_PX = 1240
    // سقف بلندی عکس؛ سند بلند با مقیاس کامل عرض رسم می‌شود تا خوانا
    // بماند و فقط سند افراطی برای جا شدن در حافظه کوچک می‌شود.
    private const val IMAGE_MAX_HEIGHT_PX = 24_000

    // پالت چاپی سند؛ همیشه روشن است تا در هر دو تم برنامه خوانا بماند.
    private object Print {
        val bg = 0xFFFFFFFF.toInt()
        val headerBand = 0xFFF3EEDD.toInt()
        val customerBar = 0xFFF8F4E6.toInt()
        val tableHeader = 0xFFE9E4CC.toInt()
        val totalBand = 0xFFE9E4CC.toInt()
        val olive = 0xFF5F6F1F.toInt()
        val oliveStrip = 0xFF6B7A2A.toInt()
        val ink = 0xFF1A1A14.toInt()
        val muted = 0xFF5C5C50.toInt()
        val line = 0xFFCFC8A8.toInt()
        val onOlive = 0xFFFFFFFF.toInt()
    }

    // عرض ستون‌های جدول از راست به چپ: اقلام، فی، مقدار، تخفیف، قیمت کل.
    private val columnWidths = floatArrayOf(190f, 92f, 78f, 78f, 85f)

    /** لبه راست هر ستون در چیدمان راست‌به‌چپ جدول. */
    private fun columnRight(index: Int): Float {
        var right = PAGE_WIDTH - MARGIN
        for (i in 0 until index) right -= columnWidths[i]
        return right
    }

    private enum class GroupKind { NORMAL, TABLE_HEADER, TABLE_ROW }

    /** یک ردیف چیدمان با ارتفاع معلوم؛ رسمش از بالای خودش شروع می‌شود. */
    private class DocRow(
        val height: Float,
        val draw: (Canvas, Float) -> Unit,
    )

    /** گروه ردیف‌هایی که تا جای ممکن با هم در یک صفحه می‌مانند. */
    private class DocGroup(
        val rows: List<DocRow>,
        val keepTogether: Boolean = true,
        val kind: GroupKind = GroupKind.NORMAL,
    ) {
        val height: Float get() = rows.sumOf { it.height.toDouble() }.toFloat()
    }

    private class Fonts(context: Context) {
        val regular: Typeface = WorkshopTypeface.regular(context)
        val medium: Typeface = WorkshopTypeface.medium(context)
        val bold: Typeface = WorkshopTypeface.bold(context)
        val extraBold: Typeface = WorkshopTypeface.extraBold(context)
    }

    private fun paint(
        typeface: Typeface,
        size: Float,
        color: Int,
        align: Paint.Align = Paint.Align.RIGHT,
    ): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = typeface
        textSize = size
        this.color = color
        textAlign = align
    }

    private fun fillPaint(color: Int): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }

    private fun linePaint(width: Float = 0.8f): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Print.line
            strokeWidth = width
            style = Paint.Style.STROKE
        }

    /**
     * قلم متن با اندازه‌ای که در عرض داده‌شده جا شود؛ عدد بسیار بزرگ
     * ستون کناری را نمی‌پوشاند و به‌جای بریده‌شدن کوچک‌تر رسم می‌شود.
     */
    private fun fitPaint(paint: Paint, text: String, maxWidth: Float): Paint {
        val width = paint.measureText(text)
        if (width <= maxWidth || width <= 0f || maxWidth <= 0f) return paint
        return Paint(paint).apply {
            textSize = paint.textSize * (maxWidth / width)
        }
    }

    /** شکستن متن به خط‌های جاگیر در عرض داده‌شده، با حفظ خط‌های خود متن. */
    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val lines = mutableListOf<String>()
        text.split("\n").forEach { paragraph ->
            if (paragraph.isBlank()) {
                lines += ""
                return@forEach
            }
            var current = ""
            paragraph.split(" ").filter { it.isNotEmpty() }.forEach { word ->
                val candidate = if (current.isEmpty()) word else "$current $word"
                when {
                    paint.measureText(candidate) <= maxWidth -> current = candidate
                    current.isEmpty() -> {
                        // واژه بلندتر از عرض خط، نویسه‌به‌نویسه شکسته می‌شود.
                        var rest = word
                        while (rest.isNotEmpty()) {
                            val count = paint.breakText(rest, true, maxWidth, null)
                                .coerceAtLeast(1)
                            val chunk = rest.substring(0, count)
                            rest = rest.substring(count)
                            if (rest.isEmpty()) {
                                current = chunk
                            } else {
                                lines += chunk
                            }
                        }
                    }
                    else -> {
                        lines += current
                        current = word
                    }
                }
            }
            if (current.isNotEmpty()) lines += current
        }
        return lines.ifEmpty { listOf("") }
    }

    private fun spacerRow(height: Float): DocRow = DocRow(height) { _, _ -> }

    /**
     * چیدمان کامل سند به صورت گروه‌های ردیف. یادداشت داخلی هرگز در
     * این چیدمان نیست؛ فقط توضیحات چاپی می‌آید.
     */
    private fun buildGroups(
        invoice: Invoice,
        settings: AppSettings,
        currencyUnit: CurrencyUnit,
        customerInfo: InvoiceCustomerExportInfo,
        fonts: Fonts,
    ): List<DocGroup> {
        val groups = mutableListOf<DocGroup>()
        val unit = currencyUnit.label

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
        val hasLogoPlace = settings.workshopName.isNotBlank()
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
            // جای لوگوی کارگاه: دایره زیتونی با حرف اول نام کارگاه.
            if (hasLogoPlace) {
                val centerX = PAGE_WIDTH - MARGIN - 28f
                val centerY = top + 23f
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
        groups += DocGroup(headerRows)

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
        groups += DocGroup(customerRows)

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

    /** عکس PNG سند با همان مدل جدولی روشن و وضوح بالا. */
    fun renderPng(
        context: Context,
        invoice: Invoice,
        settings: AppSettings,
        currencyUnit: CurrencyUnit,
        customerInfo: InvoiceCustomerExportInfo = InvoiceCustomerExportInfo(),
    ): ByteArray {
        val groups = buildGroups(
            invoice,
            settings,
            currencyUnit,
            customerInfo,
            Fonts(context),
        )
        val contentHeight = groups.sumOf { it.height.toDouble() }.toFloat()
        val totalHeight = MARGIN * 2 + contentHeight
        val scale = min(
            IMAGE_WIDTH_PX / PAGE_WIDTH,
            IMAGE_MAX_HEIGHT_PX / totalHeight,
        )
        val bitmap = Bitmap.createBitmap(
            ceil(PAGE_WIDTH * scale).toInt(),
            ceil(totalHeight * scale).toInt(),
            Bitmap.Config.RGB_565,
        )
        try {
            val canvas = Canvas(bitmap)
            canvas.scale(scale, scale)
            canvas.drawColor(Print.bg)
            var top = MARGIN
            groups.forEach { group ->
                group.rows.forEach { row ->
                    row.draw(canvas, top)
                    top += row.height
                }
            }
            val output = ByteArrayOutputStream()
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                "ساخت عکس سند انجام نشد"
            }
            return output.toByteArray()
        } finally {
            bitmap.recycle()
        }
    }

    /**
     * PDF A4 سند با همان مدل جدولی روشن؛ ردیف‌ها اگر زیاد باشند
     * چندصفحه‌ای می‌شوند، سربرگ جدول در صفحه ادامه تکرار می‌شود و
     * هیچ ردیفی وسط صفحه بریده نمی‌شود.
     */
    fun renderPdf(
        context: Context,
        invoice: Invoice,
        settings: AppSettings,
        currencyUnit: CurrencyUnit,
        customerInfo: InvoiceCustomerExportInfo = InvoiceCustomerExportInfo(),
    ): ByteArray {
        val fonts = Fonts(context)
        val groups = buildGroups(
            invoice,
            settings,
            currencyUnit,
            customerInfo,
            fonts,
        )
        val tableHeader = groups.firstOrNull {
            it.kind == GroupKind.TABLE_HEADER
        }
        val document = PdfDocument()
        try {
            val contentTop = MARGIN
            val contentBottom = PAGE_HEIGHT - MARGIN - 18f
            var pageNumber = 0
            var page: PdfDocument.Page? = null
            var canvas: Canvas? = null
            var top = contentTop

            fun startPage() {
                pageNumber += 1
                val info = PdfDocument.PageInfo.Builder(
                    PAGE_WIDTH.toInt(),
                    PAGE_HEIGHT.toInt(),
                    pageNumber,
                ).create()
                page = document.startPage(info)
                canvas = page!!.canvas
                canvas!!.drawColor(Print.bg)
                top = contentTop
                if (pageNumber > 1) {
                    val miniPaint = paint(fonts.bold, 11.5f, Print.muted)
                    canvas!!.drawText(
                        "${invoiceDocumentTitle(invoice)} شماره " +
                            invoice.number.toPersianDigits() +
                            " · ${invoice.displayCustomer}",
                        PAGE_WIDTH - MARGIN,
                        top + 12f,
                        miniPaint,
                    )
                    top += 26f
                }
            }

            fun finishPage() {
                val footerPaint = paint(
                    fonts.regular,
                    11f,
                    Print.muted,
                    Paint.Align.CENTER,
                )
                canvas!!.drawText(
                    "صفحه ${pageNumber.toPersianText()}",
                    PAGE_WIDTH / 2,
                    PAGE_HEIGHT - MARGIN + 6f,
                    footerPaint,
                )
                document.finishPage(page!!)
                page = null
                canvas = null
            }

            /** سربرگ جدول بالای صفحه ادامه، پیش از ردیف بعدی جدول. */
            fun drawRepeatedTableHeader() {
                val header = tableHeader ?: return
                header.rows.forEach { row ->
                    row.draw(canvas!!, top)
                    top += row.height
                }
            }

            startPage()
            groups.forEachIndexed { index, group ->
                // سربرگ جدول بدون دست‌کم یک ردیف در انتهای صفحه نمی‌ماند.
                val nextHeight = groups.getOrNull(index + 1)
                    ?.takeIf { it.kind == GroupKind.TABLE_ROW }
                    ?.height ?: 0f
                val needed = group.height +
                    if (group.kind == GroupKind.TABLE_HEADER) nextHeight else 0f
                if (top + needed > contentBottom && top > contentTop &&
                    (group.keepTogether ||
                        group.kind == GroupKind.TABLE_HEADER)
                ) {
                    finishPage()
                    startPage()
                    if (group.kind == GroupKind.TABLE_ROW) {
                        drawRepeatedTableHeader()
                    }
                }
                group.rows.forEach { row ->
                    if (top + row.height > contentBottom && top > contentTop) {
                        finishPage()
                        startPage()
                        if (group.kind == GroupKind.TABLE_ROW) {
                            drawRepeatedTableHeader()
                        }
                    }
                    row.draw(canvas!!, top)
                    top += row.height
                }
            }
            finishPage()

            val output = ByteArrayOutputStream()
            document.writeTo(output)
            return output.toByteArray()
        } finally {
            document.close()
        }
    }
}
