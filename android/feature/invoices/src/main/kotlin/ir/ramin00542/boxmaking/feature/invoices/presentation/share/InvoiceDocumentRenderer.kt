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
 * جدول در صفحه ادامه تکرار می‌شود و هیچ ردیفی نصف نمی‌شود. عکس همان
 * چیدمان با وضوح بالا در یک تصویر بلند است. یادداشت داخلی نمی‌آید.
 */
object InvoiceDocumentRenderer {

    // اندازه A4 به پوینت؛ چیدمان در همین واحد حساب می‌شود و عکس با
    // مقیاس بزرگ‌تر روی همان چیدمان رسم می‌شود.
    private const val PAGE_WIDTH = 595f
    private const val PAGE_HEIGHT = 842f
    private const val MARGIN = 36f
    private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN * 2
    private const val IMAGE_WIDTH_PX = 1240
    private const val IMAGE_MAX_HEIGHT_PX = 10_000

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
            maxOf(wrappedWorkshopLines.size, metaLines.size, 2)
        val headerHeight = 40f + headerLineCount * 18f
        val hasLogoPlace = settings.workshopName.isNotBlank()
        groups += DocGroup(
            listOf(
                DocRow(headerHeight) { canvas, top ->
                    canvas.drawRect(
                        RectF(
                            MARGIN,
                            top,
                            PAGE_WIDTH - MARGIN,
                            top + headerHeight,
                        ),
                        fillPaint(Print.headerBand),
                    )
                    // نوار زیتونی بالای سربرگ.
                    canvas.drawRect(
                        RectF(MARGIN, top, PAGE_WIDTH - MARGIN, top + 7f),
                        fillPaint(Print.oliveStrip),
                    )
                    // عنوان سند وسط سربرگ.
                    canvas.drawText(
                        invoiceDocumentTitle(invoice),
                        PAGE_WIDTH / 2,
                        top + 32f,
                        paint(
                            fonts.extraBold,
                            19f,
                            Print.ink,
                            Paint.Align.CENTER,
                        ),
                    )
                    // جای لوگوی کارگاه: دایره زیتونی با حرف اول نام کارگاه.
                    var workshopAnchor = PAGE_WIDTH - MARGIN - 14f
                    if (hasLogoPlace) {
                        val centerX = PAGE_WIDTH - MARGIN - 30f
                        val centerY = top + headerHeight / 2 + 4f
                        canvas.drawCircle(
                            centerX,
                            centerY,
                            21f,
                            fillPaint(Print.olive),
                        )
                        canvas.drawText(
                            settings.workshopName.trim().take(1),
                            centerX,
                            centerY + 7f,
                            paint(
                                fonts.extraBold,
                                18f,
                                Print.onOlive,
                                Paint.Align.CENTER,
                            ),
                        )
                        workshopAnchor = centerX - 30f
                    }
                    var baseline = top + 56f
                    wrappedWorkshopLines.forEach { (line, bold) ->
                        val linePaint = if (bold) {
                            paint(fonts.extraBold, 14f, Print.ink)
                        } else {
                            paint(fonts.regular, 11.5f, Print.muted)
                        }
                        canvas.drawText(
                            line,
                            workshopAnchor,
                            baseline,
                            linePaint,
                        )
                        baseline += 18f
                    }
                    var metaBaseline = top + 56f
                    val metaPaint = paint(fonts.regular, 11.5f, Print.ink)
                    metaLines.forEach { line ->
                        canvas.drawText(
                            line,
                            MARGIN + 14f,
                            metaBaseline,
                            Paint(metaPaint).apply {
                                textAlign = Paint.Align.LEFT
                            },
                        )
                        metaBaseline += 18f
                    }
                },
                spacerRow(10f),
            ),
        )

        // ---- نوار مشتری با نام و نشانی
        val customerNamePaint = paint(fonts.extraBold, 13.5f, Print.ink)
        val customerAddress = customerInfo.address
            ?.takeIf { it.isNotBlank() }
        val addressPaint = paint(fonts.regular, 11.5f, Print.muted)
        val addressLines = customerAddress?.let {
            wrapText("نشانی: $it", addressPaint, CONTENT_WIDTH - 28f)
        }.orEmpty()
        val customerBarHeight = 34f + addressLines.size * 17f
        groups += DocGroup(
            listOf(
                DocRow(customerBarHeight) { canvas, top ->
                    canvas.drawRect(
                        RectF(
                            MARGIN,
                            top,
                            PAGE_WIDTH - MARGIN,
                            top + customerBarHeight,
                        ),
                        fillPaint(Print.customerBar),
                    )
                    canvas.drawRect(
                        RectF(
                            MARGIN,
                            top,
                            PAGE_WIDTH - MARGIN,
                            top + customerBarHeight,
                        ),
                        linePaint(),
                    )
                    canvas.drawText(
                        "مشتری",
                        PAGE_WIDTH - MARGIN - 14f,
                        top + 23f,
                        paint(fonts.extraBold, 12.5f, Print.olive),
                    )
                    canvas.drawText(
                        invoice.displayCustomer,
                        PAGE_WIDTH - MARGIN - 62f,
                        top + 23f,
                        customerNamePaint,
                    )
                    var baseline = top + 42f
                    addressLines.forEach { line ->
                        canvas.drawText(
                            line,
                            PAGE_WIDTH - MARGIN - 14f,
                            baseline,
                            addressPaint,
                        )
                        baseline += 17f
                    }
                },
                DocRow(22f) { canvas, top ->
                    canvas.drawText(
                        "وضعیت سند: ${invoice.status.label} · " +
                            "وضعیت ارسال: ${invoice.deliveryStatus.label}",
                        PAGE_WIDTH - MARGIN,
                        top + 16f,
                        paint(fonts.regular, 11f, Print.muted),
                    )
                },
                spacerRow(4f),
            ),
        )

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
                            labelPaint,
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
            val rowHeight = maxOf(34f, descLines.size * 18f + 14f)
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
                        descLines.forEach { line ->
                            canvas.drawText(
                                line,
                                columnRight(0) - 9f,
                                baseline,
                                descPaint,
                            )
                            baseline += 18f
                        }
                        val centerBaseline = top + rowHeight / 2 + 4.5f
                        fun centerText(column: Int, text: String) {
                            val right = columnRight(column)
                            val left = right - columnWidths[column]
                            canvas.drawText(
                                text,
                                (right + left) / 2,
                                centerBaseline,
                                numberPaint,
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
                            "${row.quantity.toPersianText()} ${row.unit}",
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
                    },
                ),
                kind = GroupKind.TABLE_ROW,
            )
        }

        // ---- توضیحات چاپی جدا زیر جدول؛ یادداشت داخلی نمی‌آید.
        invoicePrintNotes(invoice, settings)?.let { notes ->
            val notesPaint = paint(fonts.regular, 12f, Print.ink)
            val notesLines = wrapText(notes, notesPaint, CONTENT_WIDTH - 28f)
            val notesHeight = 34f + notesLines.size * 18f + 8f
            groups += DocGroup(
                listOf(
                    spacerRow(10f),
                    DocRow(notesHeight) { canvas, top ->
                        canvas.drawRect(
                            RectF(
                                MARGIN,
                                top,
                                PAGE_WIDTH - MARGIN,
                                top + notesHeight,
                            ),
                            linePaint(),
                        )
                        canvas.drawText(
                            "توضیحات",
                            PAGE_WIDTH - MARGIN - 14f,
                            top + 24f,
                            paint(fonts.extraBold, 12.5f, Print.olive),
                        )
                        var baseline = top + 46f
                        notesLines.forEach { line ->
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
                    },
                ),
                keepTogether = false,
            )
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
                canvas.drawText(
                    row.label,
                    PAGE_WIDTH - MARGIN - 14f,
                    baseline,
                    if (row.emphasized) {
                        paint(fonts.extraBold, 13.5f, Print.ink)
                    } else {
                        paint(fonts.regular, 12.5f, Print.ink)
                    },
                )
                canvas.drawText(
                    row.amountToman.toMoneyText(currencyUnit),
                    MARGIN + 14f,
                    baseline,
                    if (row.emphasized) {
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
                    },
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
                        canvas.drawText(
                            CUSTOMER_TOTAL_REMAINING_LABEL,
                            PAGE_WIDTH - MARGIN,
                            top + 22f,
                            paint(fonts.extraBold, 12.5f, Print.ink),
                        )
                        canvas.drawText(
                            totalRemaining.toMoneyText(currencyUnit),
                            MARGIN,
                            top + 22f,
                            paint(
                                fonts.extraBold,
                                13.5f,
                                Print.olive,
                                Paint.Align.LEFT,
                            ),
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
            Bitmap.Config.ARGB_8888,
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
