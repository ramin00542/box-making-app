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
import ir.ramin00542.boxmaking.core.common.toPersianMeasureText
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopTypeface
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.UnitDiscountMode
import java.io.ByteArrayOutputStream
import kotlin.math.ceil
import kotlin.math.min

/**
 * رندر سند فاکتور و پیش‌فاکتور روی Canvas برای عکس PNG و PDF.
 *
 * هر دو خروجی از یک چیدمان مشترک ساخته می‌شوند تا عدد و متنشان یکی باشد:
 * عکس با پالت جاری برنامه (مشکی و سبز لیمویی یا روشن خوانا) و وضوح بالا
 * یک تصویر بلند است و PDF سند A4 روشن برای چاپ است که اگر ردیف‌ها زیاد
 * باشند چندصفحه‌ای می‌شود و هیچ ردیفی وسط صفحه بریده نمی‌شود. یادداشت
 * داخلی در هیچ‌کدام نمی‌آید.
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

    private data class Palette(
        val bg: Int,
        val surface: Int,
        val surface2: Int,
        val ink: Int,
        val muted: Int,
        val line: Int,
        val accent: Int,
        val onAccent: Int,
        val accentText: Int,
    )

    private val darkPalette = Palette(
        bg = 0xFF000000.toInt(),
        surface = 0xFF141414.toInt(),
        surface2 = 0xFF1E1E1E.toInt(),
        ink = 0xFFF5F5F0.toInt(),
        muted = 0xFFA8A8A0.toInt(),
        line = 0xFF2E2E2E.toInt(),
        accent = 0xFFC8F542.toInt(),
        onAccent = 0xFF0A0F02.toInt(),
        accentText = 0xFFD9FF6A.toInt(),
    )

    private val lightPalette = Palette(
        bg = 0xFFFFFFFF.toInt(),
        surface = 0xFFFFFFFF.toInt(),
        surface2 = 0xFFF3F4F6.toInt(),
        ink = 0xFF111111.toInt(),
        muted = 0xFF5B6472.toInt(),
        line = 0xFFD9DEE6.toInt(),
        accent = 0xFF4D7C0F.toInt(),
        onAccent = 0xFFFFFFFF.toInt(),
        accentText = 0xFF3F6212.toInt(),
    )

    /** یک ردیف چیدمان با ارتفاع معلوم؛ رسمش از بالای خودش شروع می‌شود. */
    private class DocRow(
        val height: Float,
        val draw: (Canvas, Float) -> Unit,
    )

    /** گروه ردیف‌هایی که تا جای ممکن با هم در یک صفحه می‌مانند. */
    private class DocGroup(
        val rows: List<DocRow>,
        val keepTogether: Boolean = true,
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

    /** ردیف متن راست‌چین چندخطی. */
    private fun textRow(
        text: String,
        paint: Paint,
        lineHeight: Float,
        topPadding: Float = 0f,
        bottomPadding: Float = 0f,
        inset: Float = 0f,
    ): DocRow {
        val lines = wrapText(text, paint, CONTENT_WIDTH - inset * 2)
        val height = topPadding + lines.size * lineHeight + bottomPadding
        return DocRow(height) { canvas, top ->
            var baseline = top + topPadding + paint.textSize
            lines.forEach { line ->
                if (line.isNotEmpty()) {
                    canvas.drawText(line, PAGE_WIDTH - MARGIN - inset, baseline, paint)
                }
                baseline += lineHeight
            }
        }
    }

    /** ردیف برچسب راست و مقدار چپ، مثل ردیف‌های شاخص پیش‌نمایش. */
    private fun labelValueRow(
        label: String,
        value: String,
        labelPaint: Paint,
        valuePaint: Paint,
        height: Float = 24f,
        inset: Float = 0f,
        background: Int? = null,
        backgroundRadius: Float = 0f,
    ): DocRow = DocRow(height) { canvas, top ->
        if (background != null) {
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = background }
            canvas.drawRoundRect(
                RectF(MARGIN, top, PAGE_WIDTH - MARGIN, top + height),
                backgroundRadius,
                backgroundRadius,
                fill,
            )
        }
        val baseline = top + height / 2 + labelPaint.textSize * 0.36f
        canvas.drawText(label, PAGE_WIDTH - MARGIN - inset, baseline, labelPaint)
        val leftPaint = Paint(valuePaint).apply { textAlign = Paint.Align.LEFT }
        canvas.drawText(value, MARGIN + inset, baseline, leftPaint)
    }

    private fun dividerRow(palette: Palette): DocRow = DocRow(16f) { canvas, top ->
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.line
            strokeWidth = 1f
        }
        canvas.drawLine(
            MARGIN,
            top + 8f,
            PAGE_WIDTH - MARGIN,
            top + 8f,
            linePaint,
        )
    }

    private fun spacerRow(height: Float): DocRow = DocRow(height) { _, _ -> }

    /**
     * چیدمان کامل سند به صورت گروه‌های ردیف؛ سربرگ کارگاه و نوار عنوان و
     * مشخصات و ردیف‌ها و جمع‌ها و توضیحات چاپی. یادداشت داخلی نیست.
     */
    private fun buildGroups(
        invoice: Invoice,
        settings: AppSettings,
        currencyUnit: CurrencyUnit,
        palette: Palette,
        fonts: Fonts,
    ): List<DocGroup> {
        val titlePaint = paint(fonts.extraBold, 20f, palette.accentText)
        val mutedPaint = paint(fonts.regular, 12.5f, palette.muted)
        val bodyPaint = paint(fonts.regular, 13.5f, palette.ink)
        val boldPaint = paint(fonts.bold, 13.5f, palette.ink)
        val sectionPaint = paint(fonts.extraBold, 15f, palette.ink)
        val groups = mutableListOf<DocGroup>()

        // سربرگ کارگاه
        val headerRows = mutableListOf<DocRow>()
        if (settings.workshopName.isNotBlank()) {
            headerRows += textRow(
                settings.workshopName,
                titlePaint,
                lineHeight = 28f,
                bottomPadding = 2f,
            )
        }
        if (settings.showWorkshopContactOnInvoice) {
            if (settings.workshopPhone.isNotBlank()) {
                headerRows += textRow(
                    "تلفن: ${settings.workshopPhone.toPersianDigits()}",
                    mutedPaint,
                    lineHeight = 18f,
                )
            }
            if (settings.workshopAddress.isNotBlank()) {
                headerRows += textRow(
                    "نشانی: ${settings.workshopAddress}",
                    mutedPaint,
                    lineHeight = 18f,
                )
            }
        }
        if (headerRows.isNotEmpty()) groups += DocGroup(headerRows)

        // نوار عنوان سند: نوع و شماره روی سبز، وضعیت زیر آن
        val bandTitlePaint = paint(fonts.extraBold, 19f, palette.onAccent)
        val bandSubPaint = paint(fonts.medium, 12.5f, palette.onAccent)
        groups += DocGroup(
            listOf(
                DocRow(64f) { canvas, top ->
                    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = palette.accent
                    }
                    canvas.drawRoundRect(
                        RectF(MARGIN, top, PAGE_WIDTH - MARGIN, top + 64f),
                        20f,
                        20f,
                        fill,
                    )
                    canvas.drawText(
                        "${invoiceDocumentTitle(invoice)} شماره " +
                            invoice.number.toPersianDigits(),
                        PAGE_WIDTH - MARGIN - 20f,
                        top + 30f,
                        bandTitlePaint,
                    )
                    canvas.drawText(
                        "وضعیت سند: ${invoice.status.label} · " +
                            "وضعیت ارسال: ${invoice.deliveryStatus.label}",
                        PAGE_WIDTH - MARGIN - 20f,
                        top + 52f,
                        bandSubPaint,
                    )
                },
                spacerRow(14f),
            ),
        )

        // مشخصات سند
        val metaRows = mutableListOf<DocRow>()
        metaRows += labelValueRow("مشتری", invoice.displayCustomer, mutedPaint, boldPaint)
        metaRows += labelValueRow(
            "تاریخ صدور",
            invoiceExportDateText(invoice.issuedAt),
            mutedPaint,
            boldPaint,
        )
        invoice.dueAt?.let { dueAt ->
            metaRows += labelValueRow(
                "تاریخ سررسید",
                invoiceExportDateText(dueAt),
                mutedPaint,
                boldPaint,
            )
        }
        metaRows += dividerRow(palette)
        groups += DocGroup(metaRows)

        // ردیف‌ها؛ هر ردیف کارت خودش است و وسط صفحه بریده نمی‌شود.
        groups += DocGroup(
            listOf(
                textRow("ردیف‌ها", sectionPaint, lineHeight = 24f, bottomPadding = 6f),
            ),
            keepTogether = false,
        )
        invoice.items.forEachIndexed { index, item ->
            val rows = mutableListOf<DocRow>()
            val cardInset = 16f
            val descPaint = paint(fonts.extraBold, 14.5f, palette.ink)
            val detailPaint = paint(fonts.regular, 12.5f, palette.muted)
            val descLines = wrapText(
                "${(index + 1).toPersianText()}. ${item.description}",
                descPaint,
                CONTENT_WIDTH - cardInset * 2,
            )
            val detailLines = mutableListOf<String>()
            detailLines += "${item.quantity.toPersianText()} ${item.unit} × " +
                item.unitPrice.toMoneyText(currencyUnit)
            if (item.unitDiscountValue > 0) {
                detailLines += "تخفیف واحد: " + when (item.unitDiscountMode) {
                    UnitDiscountMode.AMOUNT ->
                        item.unitDiscountAmount.toMoneyText(currencyUnit)
                    UnitDiscountMode.PERCENT ->
                        "${(item.unitDiscountValue / 100.0).toPersianMeasureText()}٪ (" +
                            item.unitDiscountAmount.toMoneyText(currencyUnit) + ")"
                }
            }
            val cardHeight = 14f + descLines.size * 22f +
                detailLines.size * 19f + 26f + 12f
            rows += DocRow(cardHeight) { canvas, top ->
                val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palette.surface2
                }
                canvas.drawRoundRect(
                    RectF(MARGIN, top, PAGE_WIDTH - MARGIN, top + cardHeight),
                    20f,
                    20f,
                    fill,
                )
                var baseline = top + 14f + descPaint.textSize
                descLines.forEach { line ->
                    canvas.drawText(
                        line,
                        PAGE_WIDTH - MARGIN - cardInset,
                        baseline,
                        descPaint,
                    )
                    baseline += 22f
                }
                detailLines.forEach { line ->
                    canvas.drawText(
                        line,
                        PAGE_WIDTH - MARGIN - cardInset,
                        baseline,
                        detailPaint,
                    )
                    baseline += 19f
                }
                val totalLabelPaint = paint(fonts.regular, 12.5f, palette.muted)
                val totalValuePaint = paint(
                    fonts.extraBold,
                    14.5f,
                    palette.accentText,
                    Paint.Align.LEFT,
                )
                canvas.drawText(
                    "جمع ردیف",
                    PAGE_WIDTH - MARGIN - cardInset,
                    baseline + 4f,
                    totalLabelPaint,
                )
                canvas.drawText(
                    item.lineTotal.toMoneyText(currencyUnit),
                    MARGIN + cardInset,
                    baseline + 4f,
                    totalValuePaint,
                )
            }
            rows += spacerRow(10f)
            groups += DocGroup(rows)
        }

        // جمع‌ها
        val moneyRows = mutableListOf<DocRow>()
        moneyRows += dividerRow(palette)
        fun moneyRow(label: String, amount: Long, bold: Boolean = false) {
            moneyRows += labelValueRow(
                label = label,
                value = amount.toMoneyText(currencyUnit),
                labelPaint = if (bold) {
                    paint(fonts.extraBold, 14.5f, palette.ink)
                } else {
                    mutedPaint
                },
                valuePaint = if (bold) {
                    paint(fonts.extraBold, 15f, palette.accentText)
                } else {
                    boldPaint
                },
                height = if (bold) 32f else 25f,
                inset = if (bold) 16f else 0f,
                background = if (bold) palette.surface2 else null,
                backgroundRadius = 16f,
            )
        }
        moneyRow("جمع ردیف‌ها", invoice.subtotal)
        if (invoice.surchargeAmount > 0) {
            moneyRow(
                "درصد اضافه (${invoice.surchargePercent.toPersianMeasureText()}٪)",
                invoice.surchargeAmount,
            )
        }
        if (invoice.discount > 0) moneyRow("تخفیف", invoice.discount)
        if (invoice.extraFee > 0) {
            moneyRow(
                invoice.extraFeeLabel?.takeIf { it.isNotBlank() } ?: "هزینه اضافی",
                invoice.extraFee,
            )
        }
        if (invoice.vatEnabled && invoice.vatAmount > 0) {
            moneyRow(
                "مالیات بر ارزش افزوده (${invoice.vatPercent.toPersianMeasureText()}٪)",
                invoice.vatAmount,
            )
        }
        moneyRow("جمع کل", invoice.total, bold = true)
        if (invoice.paidAmount > 0) moneyRow("پرداخت‌شده", invoice.paidAmount)
        moneyRow("مانده", invoice.remaining, bold = true)
        groups += DocGroup(moneyRows)

        // توضیحات چاپی؛ یادداشت داخلی هرگز اینجا نمی‌آید.
        invoicePrintNotes(invoice, settings)?.let { notes ->
            groups += DocGroup(
                listOf(
                    dividerRow(palette),
                    textRow(
                        "توضیحات",
                        sectionPaint,
                        lineHeight = 24f,
                        bottomPadding = 4f,
                    ),
                    textRow(notes, bodyPaint, lineHeight = 21f),
                ),
                keepTogether = false,
            )
        }
        return groups
    }

    /** عکس PNG سند با پالت جاری برنامه و وضوح بالا. */
    fun renderPng(
        context: Context,
        invoice: Invoice,
        settings: AppSettings,
        currencyUnit: CurrencyUnit,
        darkTheme: Boolean,
    ): ByteArray {
        val palette = if (darkTheme) darkPalette else lightPalette
        val groups = buildGroups(invoice, settings, currencyUnit, palette, Fonts(context))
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
            canvas.drawColor(palette.bg)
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
     * PDF A4 سند با پالت روشن خوانا برای چاپ؛ ردیف‌ها اگر زیاد باشند
     * چندصفحه‌ای می‌شوند و هر کارت ردیف یکجا در یک صفحه می‌ماند.
     */
    fun renderPdf(
        context: Context,
        invoice: Invoice,
        settings: AppSettings,
        currencyUnit: CurrencyUnit,
    ): ByteArray {
        val palette = lightPalette
        val fonts = Fonts(context)
        val groups = buildGroups(invoice, settings, currencyUnit, palette, fonts)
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
                canvas!!.drawColor(palette.bg)
                top = contentTop
                if (pageNumber > 1) {
                    val miniPaint = paint(fonts.bold, 12f, palette.muted)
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
                    palette.muted,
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

            startPage()
            groups.forEach { group ->
                val fitsWhole = top + group.height <= contentBottom
                if (!fitsWhole && group.keepTogether &&
                    group.height <= contentBottom - contentTop &&
                    top > contentTop
                ) {
                    finishPage()
                    startPage()
                }
                group.rows.forEach { row ->
                    if (top + row.height > contentBottom && top > contentTop) {
                        finishPage()
                        startPage()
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
