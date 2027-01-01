package ir.ramin00542.boxmaking.feature.invoices.presentation.share

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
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
    internal const val PAGE_WIDTH = 595f
    internal const val PAGE_HEIGHT = 842f
    internal const val MARGIN = 36f
    internal const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN * 2
    private const val IMAGE_WIDTH_PX = 1240
    // سقف بلندی عکس؛ سند بلند با مقیاس کامل عرض رسم می‌شود تا خوانا
    // بماند و فقط سند افراطی برای جا شدن در حافظه کوچک می‌شود.
    private const val IMAGE_MAX_HEIGHT_PX = 24_000

    // پالت چاپی سند؛ همیشه روشن است تا در هر دو تم برنامه خوانا بماند.
    internal object Print {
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
    internal val columnWidths = floatArrayOf(190f, 92f, 78f, 78f, 85f)

    /** لبه راست هر ستون در چیدمان راست‌به‌چپ جدول. */
    internal fun columnRight(index: Int): Float {
        var right = PAGE_WIDTH - MARGIN
        for (i in 0 until index) right -= columnWidths[i]
        return right
    }

    internal enum class GroupKind { NORMAL, TABLE_HEADER, TABLE_ROW }

    /** یک ردیف چیدمان با ارتفاع معلوم؛ رسمش از بالای خودش شروع می‌شود. */
    internal class DocRow(
        val height: Float,
        val draw: (Canvas, Float) -> Unit,
    )

    /** گروه ردیف‌هایی که تا جای ممکن با هم در یک صفحه می‌مانند. */
    internal class DocGroup(
        val rows: List<DocRow>,
        val keepTogether: Boolean = true,
        val kind: GroupKind = GroupKind.NORMAL,
    ) {
        val height: Float get() = rows.sumOf { it.height.toDouble() }.toFloat()
    }

    internal class Fonts(context: Context) {
        val regular: Typeface = WorkshopTypeface.regular(context)
        val medium: Typeface = WorkshopTypeface.medium(context)
        val bold: Typeface = WorkshopTypeface.bold(context)
        val extraBold: Typeface = WorkshopTypeface.extraBold(context)
    }

    internal fun paint(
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

    internal fun fillPaint(color: Int): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }

    internal fun linePaint(width: Float = 0.8f): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Print.line
            strokeWidth = width
            style = Paint.Style.STROKE
        }

    /**
     * قلم متن با اندازه‌ای که در عرض داده‌شده جا شود؛ عدد بسیار بزرگ
     * ستون کناری را نمی‌پوشاند و به‌جای بریده‌شدن کوچک‌تر رسم می‌شود.
     */
    internal fun fitPaint(paint: Paint, text: String, maxWidth: Float): Paint {
        val width = paint.measureText(text)
        if (width <= maxWidth || width <= 0f || maxWidth <= 0f) return paint
        return Paint(paint).apply {
            textSize = paint.textSize * (maxWidth / width)
        }
    }

    /** شکستن متن به خط‌های جاگیر در عرض داده‌شده، با حفظ خط‌های خود متن. */
    internal fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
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

    internal fun spacerRow(height: Float): DocRow = DocRow(height) { _, _ -> }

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
        groups += invoiceDocumentHeaderGroup(invoice, settings, fonts)
        groups += invoiceDocumentCustomerGroup(invoice, customerInfo, fonts)
        groups += invoiceDocumentTableGroups(invoice, currencyUnit, fonts)
        groups += invoiceDocumentSummaryGroups(
            invoice,
            settings,
            currencyUnit,
            customerInfo,
            fonts,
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
