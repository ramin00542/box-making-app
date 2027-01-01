package ir.ramin00542.boxmaking.feature.invoices.presentation.share

import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.JalaliCalendar
import ir.ramin00542.boxmaking.core.common.toDisplayMoneyValue
import ir.ramin00542.boxmaking.core.common.toPersianMeasureText
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import java.util.Calendar

/** مدل ارسال سند که کاربر از برگه اشتراک‌گذاری انتخاب می‌کند. */
enum class InvoiceShareFormat(
    val label: String,
    val description: String,
    val badge: String,
    val extension: String?,
    val mimeType: String,
) {
    TEXT(
        label = "متن",
        description = "پیام متنی فارسی، مثل قبل",
        badge = "متن",
        extension = null,
        mimeType = "text/plain",
    ),
    IMAGE(
        label = "عکس (PNG)",
        description = "تصویر سند با وضوح خوب برای پیام‌رسان",
        badge = "PNG",
        extension = "png",
        mimeType = "image/png",
    ),
    PDF(
        label = "PDF",
        description = "سند A4 رسمی برای چاپ و بایگانی",
        badge = "PDF",
        extension = "pdf",
        mimeType = "application/pdf",
    ),
    CSV(
        label = "فایل اکسل (CSV)",
        description = "جدول ردیف‌ها و جمع‌ها برای اکسل",
        badge = "CSV",
        extension = "csv",
        mimeType = "text/csv",
    ),
}

/**
 * متن سند در اشتراک‌گذاری می‌آید یا نه: مدل «متن» همیشه متن است و
 * عکس و PDF و فایل اکسل فقط وقتی کلید «ارسال متن همراه فایل» روشن
 * باشد متن همراهشان می‌رود؛ خاموش یعنی فایل تنها.
 */
fun invoiceShareIncludesText(
    format: InvoiceShareFormat,
    shareTextWithFile: Boolean,
): Boolean = format == InvoiceShareFormat.TEXT || shareTextWithFile

/**
 * عنوان درست سند در خروجی‌ها: نوع سند و اگر پیش‌نویس است همان هم کنارش
 * می‌آید تا گیرنده آن را سند نهایی نداند.
 */
fun invoiceDocumentTitle(invoice: Invoice): String =
    if (invoice.status == InvoiceStatus.DRAFT) {
        "${invoice.type.label} (پیش‌نویس)"
    } else {
        invoice.type.label
    }

/**
 * نام فایل خروجی سند، مثل «پیش‌فاکتور-1001.pdf»؛ شماره سند از نویسه‌های
 * ناامن نام فایل پاک می‌شود تا ساخت فایل روی هیچ گوشی‌ای خطا ندهد.
 */
fun invoiceShareFileName(invoice: Invoice, format: InvoiceShareFormat): String {
    val extension = requireNotNull(format.extension) {
        "مدل متنی فایل ندارد"
    }
    val safeNumber = invoice.number
        .replace(Regex("[\\\\/:*?\"<>|\\s]+"), "-")
        .trim('-', '.')
        .ifBlank { "سند" }
    return "${invoice.type.label}-$safeNumber.$extension"
}

/**
 * تاریخ شمسی خروجی سند، مثل «۹ دی ۱۴۰۵»؛ با همان تبدیل جلالی برنامه
 * حساب می‌شود تا در عکس و PDF و اکسل و تست واحد یکسان باشد.
 */
fun invoiceExportDateText(millis: Long): String {
    val calendar = Calendar.getInstance().apply { timeInMillis = millis }
    val jalali = JalaliCalendar.fromGregorian(
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH) + 1,
        calendar.get(Calendar.DAY_OF_MONTH),
    )
    return "${jalali.day.toPersianText()} ${jalali.monthName} " +
        jalali.year.toPersianText()
}

/**
 * پانویس ثابت سند خروجی با متن خود برنامه؛ نام و تبلیغ هیچ سایت یا
 * برنامه دیگری در سند کاربر نمی‌آید.
 */
const val INVOICE_DOCUMENT_FOOTER: String =
    "این سند با برنامه مدیریت کارگاه جعبه‌سازی ساخته شده است؛ " +
        "مسئولیت درستی اطلاعات و محتوای سند بر عهده صادرکننده است."

/** برچسب مانده کل مشتری با مبنای روشن؛ با مانده همین سند یکی نیست. */
const val CUSTOMER_TOTAL_REMAINING_LABEL: String =
    "مانده کل حساب مشتری (همه فاکتورهای صادرشده)"

/** برچسب بستانکاری کل مشتری وقتی مانده حسابش منفی است. */
const val CUSTOMER_TOTAL_CREDIT_LABEL: String =
    "بستانکاری کل حساب مشتری (همه فاکتورهای صادرشده)"

/** برچسب درست مانده یا بستانکاری مشتری برای همه خروجی‌ها. */
fun customerBalanceLabel(balanceToman: Long): String =
    if (balanceToman < 0) {
        CUSTOMER_TOTAL_CREDIT_LABEL
    } else {
        CUSTOMER_TOTAL_REMAINING_LABEL
    }

/** مبلغ نمایشی مانده یا بستانکاری؛ همیشه نامنفی و بدون سرریز. */
fun customerBalanceAmountToman(balanceToman: Long): Long =
    if (balanceToman == Long.MIN_VALUE) {
        Long.MAX_VALUE
    } else {
        kotlin.math.abs(balanceToman)
    }

/** عدد مبلغ جدول سند با رقم فارسی و جداکننده هزارگان، بدون نام واحد. */
fun invoiceMoneyNumberText(
    amountToman: Long,
    currencyUnit: CurrencyUnit,
): String = amountToman.toDisplayMoneyValue(currencyUnit).toPersianText()

/** یک ردیف جدول اقلام سند خروجی؛ مبلغ‌ها تومان صحیح‌اند. */
data class InvoiceTableRow(
    val number: Int,
    val description: String,
    val unitPriceToman: Long,
    val quantity: Int,
    val unit: String,
    /** تخفیف کل همین ردیف: تخفیف هر واحد × تعداد. */
    val discountToman: Long,
    val lineTotalToman: Long,
)

/**
 * ردیف‌های جدول اقلام از ردیف‌های سند؛ ستون تخفیف جمع تخفیف همان
 * ردیف است تا با فی و مقدار و قیمت کل بخواند:
 * قیمت کل = مقدار × فی − تخفیف ردیف. سرریز اشباع می‌شود.
 */
fun invoiceTableRows(invoice: Invoice): List<InvoiceTableRow> =
    invoice.items.mapIndexed { index, item ->
        // تخفیف ردیف همان مبلغ گرد‌شده روی جمع ردیف است تا جدول
        // مشتری دقیق بخواند: قیمت کل = مقدار × فی − تخفیف ردیف.
        val discount = item.lineDiscountAmount
        InvoiceTableRow(
            number = index + 1,
            description = item.description,
            unitPriceToman = item.unitPrice,
            quantity = item.quantity,
            unit = item.unit,
            discountToman = discount,
            lineTotalToman = item.lineTotal,
        )
    }

/** یک ردیف جدول جمع‌های سند خروجی؛ مبلغ تومان صحیح است. */
data class InvoiceTotalsRow(
    val label: String,
    val amountToman: Long,
    val emphasized: Boolean = false,
)

/**
 * ردیف‌های جمع سند به همان ترتیب محاسبه: جمع اقلام، درصد اضافه،
 * تخفیف، هزینه اضافی، مالیات، مبلغ کل برجسته، پرداخت‌شده و مانده
 * همین سند. ردیف صفرِ اختیاری‌ها نمی‌آید تا جدول شلوغ نشود.
 */
fun invoiceTotalsRows(invoice: Invoice): List<InvoiceTotalsRow> {
    val rows = mutableListOf<InvoiceTotalsRow>()
    rows += InvoiceTotalsRow("جمع اقلام", invoice.subtotal)
    if (invoice.surchargeAmount > 0) {
        rows += InvoiceTotalsRow(
            "درصد اضافه (${invoice.surchargePercent.toPersianMeasureText()}٪)",
            invoice.surchargeAmount,
        )
    }
    if (invoice.discount > 0) {
        rows += InvoiceTotalsRow("تخفیف", invoice.discount)
    }
    // هر هزینه اضافی ردیف خودش را در خروجی مشتری دارد؛ سند قدیمی
    // تک‌هزینه‌ای همان یک ردیف قبلی را می‌بیند. قیمت خرید و سود
    // داخلی هرگز در این جدول نمی‌آید.
    if (invoice.extraCharges.isNotEmpty()) {
        invoice.extraCharges.sortedBy { it.sortOrder }.forEach { charge ->
            if (charge.amount > 0) {
                rows += InvoiceTotalsRow(
                    charge.title.ifBlank { "هزینه اضافی" },
                    charge.amount,
                )
            }
        }
    } else if (invoice.extraFee > 0) {
        rows += InvoiceTotalsRow(
            invoice.extraFeeLabel?.takeIf { it.isNotBlank() }
                ?: "هزینه اضافی",
            invoice.extraFee,
        )
    }
    if (invoice.vatEnabled && invoice.vatAmount > 0) {
        rows += InvoiceTotalsRow(
            "مالیات بر ارزش افزوده " +
                "(${invoice.vatPercent.toPersianMeasureText()}٪)",
            invoice.vatAmount,
        )
    }
    rows += InvoiceTotalsRow("مبلغ کل", invoice.total, emphasized = true)
    if (invoice.paidAmount > 0) {
        rows += InvoiceTotalsRow("پرداخت‌شده", invoice.paidAmount)
    }
    rows += InvoiceTotalsRow(
        "مانده همین سند",
        invoice.remaining,
        emphasized = true,
    )
    if (invoice.overpaidAmount > 0) {
        rows += InvoiceTotalsRow(
            "بستانکاری مشتری از اضافه‌پرداخت این سند",
            invoice.overpaidAmount,
        )
    }
    return rows
}

/** یک بخش ثابت زیر سند خروجی: عنوان و متن تنظیم‌شده کارگاه. */
data class InvoiceFooterEntry(val label: String, val text: String)

/**
 * بخش‌های ثابت زیر سند خروجی از تنظیمات، به ترتیب توضیح ثابت، مهر و
 * امضا؛ متن خالی یا فقط فاصله بخشش را نمی‌آورد تا سند بدون تنظیم
 * همان سند قبلی بماند. متن اشتراک، عکس، PDF، پیش‌نمایش و فایل اکسل
 * همه از همین فهرست می‌خوانند تا ترتیب و عنوان‌ها یکی باشد.
 */
fun invoiceStampSignatureFooter(
    settings: AppSettings,
): List<InvoiceFooterEntry> = listOf(
    InvoiceFooterEntry("توضیح ثابت", settings.invoiceFooterText),
    InvoiceFooterEntry("مهر", settings.stampText),
    InvoiceFooterEntry("امضا", settings.signatureText),
).mapNotNull { entry ->
    entry.text.trim().takeIf { it.isNotEmpty() }
        ?.let { entry.copy(text = it) }
}

/** توضیحات چاپی مؤثر سند؛ یادداشت داخلی هرگز در خروجی نمی‌آید. */
fun invoicePrintNotes(invoice: Invoice, settings: AppSettings): String? =
    invoice.printNotes?.takeIf { it.isNotBlank() }
        ?: settings.defaultInvoiceNotes.takeIf { it.isNotBlank() }

/**
 * فایل اکسل سند به صورت CSV با BOM یونیکد تا فارسی در اکسل درست باز شود.
 * مبلغ‌ها عدد خام با واحد انتخابی کاربرند تا در اکسل قابل جمع‌زدن باشند؛
 * یادداشت داخلی در آن نیست و فقط توضیحات چاپی می‌آید.
 */
fun invoiceCsvText(
    invoice: Invoice,
    settings: AppSettings,
    currencyUnit: CurrencyUnit,
    customerInfo: InvoiceCustomerExportInfo = InvoiceCustomerExportInfo(),
): String {
    val unit = currencyUnit.label
    fun money(amountToman: Long): String =
        amountToman.toDisplayMoneyValue(currencyUnit).toString()

    val rows = mutableListOf<List<String>>()
    if (settings.workshopName.isNotBlank()) {
        rows += listOf("کارگاه", settings.workshopName)
    }
    if (settings.showWorkshopContactOnInvoice) {
        if (settings.workshopPhone.isNotBlank()) {
            rows += listOf("تلفن کارگاه", settings.workshopPhone)
        }
        if (settings.workshopAddress.isNotBlank()) {
            rows += listOf("نشانی کارگاه", settings.workshopAddress)
        }
    }
    rows += listOf("سند", invoiceDocumentTitle(invoice))
    rows += listOf("شماره سند", invoice.number)
    rows += listOf("مشتری", invoice.displayCustomer)
    customerInfo.address?.takeIf { it.isNotBlank() }?.let { address ->
        rows += listOf("نشانی مشتری", address)
    }
    rows += listOf("تاریخ صدور", invoiceExportDateText(invoice.issuedAt))
    invoice.dueAt?.let { dueAt ->
        rows += listOf("تاریخ سررسید", invoiceExportDateText(dueAt))
    }
    rows += listOf("وضعیت سند", invoice.status.label)
    rows += listOf("وضعیت ارسال", invoice.deliveryStatus.label)
    rows.add(emptyList())
    rows += listOf(
        "ردیف",
        "شرح",
        "تعداد",
        "واحد",
        "قیمت واحد ($unit)",
        "تخفیف ردیف ($unit)",
        "جمع ردیف ($unit)",
    )
    invoice.items.forEachIndexed { index, item ->
        rows += listOf(
            (index + 1).toString(),
            item.description,
            item.quantity.toString(),
            item.unit,
            money(item.unitPrice),
            money(item.lineDiscountAmount),
            money(item.lineTotal),
        )
    }
    rows.add(emptyList())
    rows += listOf("عنوان", "مبلغ ($unit)")
    rows += listOf("جمع ردیف‌ها", money(invoice.subtotal))
    if (invoice.surchargeAmount > 0) {
        rows += listOf(
            "درصد اضافه (${invoice.surchargePercent.toPersianMeasureText()}٪)",
            money(invoice.surchargeAmount),
        )
    }
    if (invoice.discount > 0) {
        rows += listOf("تخفیف", money(invoice.discount))
    }
    if (invoice.extraCharges.isNotEmpty()) {
        invoice.extraCharges.sortedBy { it.sortOrder }.forEach { charge ->
            if (charge.amount > 0) {
                rows += listOf(
                    charge.title.ifBlank { "هزینه اضافی" },
                    money(charge.amount),
                )
            }
        }
    } else if (invoice.extraFee > 0) {
        rows += listOf(
            invoice.extraFeeLabel?.takeIf { it.isNotBlank() } ?: "هزینه اضافی",
            money(invoice.extraFee),
        )
    }
    if (invoice.vatEnabled && invoice.vatAmount > 0) {
        rows += listOf(
            "مالیات بر ارزش افزوده (${invoice.vatPercent.toPersianMeasureText()}٪)",
            money(invoice.vatAmount),
        )
    }
    rows += listOf("جمع کل", money(invoice.total))
    if (invoice.paidAmount > 0) {
        rows += listOf("پرداخت‌شده", money(invoice.paidAmount))
    }
    rows += listOf("مانده همین سند", money(invoice.remaining))
    if (invoice.overpaidAmount > 0) {
        rows += listOf(
            "بستانکاری مشتری از اضافه‌پرداخت این سند",
            money(invoice.overpaidAmount),
        )
    }
    customerInfo.totalRemainingToman?.let { totalRemaining ->
        rows += listOf(
            customerBalanceLabel(totalRemaining),
            money(customerBalanceAmountToman(totalRemaining)),
        )
    }
    invoicePrintNotes(invoice, settings)?.let { notes ->
        rows.add(emptyList())
        rows += listOf("توضیحات", notes)
    }
    // توضیح ثابت و مهر و امضا زیر سند اکسل هم می‌آید، مثل متن و عکس.
    invoiceStampSignatureFooter(settings).forEach { entry ->
        rows.add(emptyList())
        rows += listOf(entry.label, entry.text)
    }

    return buildString {
        append('\uFEFF')
        rows.forEach { row ->
            append(row.joinToString(",") { csvCell(it) })
            append("\r\n")
        }
    }
}

/**
 * یک خانه CSV؛ ویرگول و گیومه و خط تازه داخل گیومه می‌روند و متنی
 * که اکسل می‌تواند فرمول بخواند (آغاز با = یا + یا @ یا - غیرعددی،
 * حتی بعد از فاصله و تب) با آپاستروف خنثی می‌شود تا شرح یا نام
 * مشتریِ فرمول‌مانند در اکسل اجرا نشود. عدد خالص دست نمی‌خورد تا
 * مبلغ‌ها قابل جمع‌زدن بمانند.
 */
private fun csvCell(value: String): String {
    val trimmed = value.trimStart(' ', '\t', '\r', '\n')
    val formulaLike = trimmed.isNotEmpty() && when (trimmed.first()) {
        '=', '+', '@' -> true
        '-' -> trimmed.toDoubleOrNull() == null
        else -> false
    }
    val safe = if (formulaLike) "'$value" else value
    return if (safe.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
        "\"" + safe.replace("\"", "\"\"") + "\""
    } else {
        safe
    }
}
