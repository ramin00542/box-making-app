package ir.ramin00542.boxmaking.core.common

/**
 * شماره‌گذاری سندها (فاکتور و پیش‌فاکتور) با شمارنده ماندگار.
 *
 * شماره بعدی از شمارنده جدول `document_counters` می‌آید، نه از بزرگ‌ترین
 * شماره موجود؛ پس حذف یک سند شماره‌اش را آزاد نمی‌کند و شماره حذف‌شده
 * دوباره استفاده نمی‌شود. مقدار شمارنده «آخرین شماره استفاده‌شده» است و
 * شماره بعدی یکی بیشتر از آن پیشنهاد می‌شود. شماره‌گذاری از ۱۰۰۱ شروع
 * می‌شود، پس مقدار پایه شمارنده ۱۰۰۰ است.
 */

/** کلید شمارنده شماره فاکتور در جدول `document_counters`. */
const val INVOICE_NUMBER_COUNTER_KEY: String = "invoice_number"

/** مقدار پایه شمارنده؛ شماره پیشنهادی نخست ۱۰۰۱ است. */
const val INVOICE_NUMBER_COUNTER_BASE: Long = 1000L

private val trailingDigits = Regex("""(\d+)\s*$""")

/**
 * بخش عددی انتهای شماره سند، مثل ۲۰۵۰ در «INV-2050»؛ رقم فارسی و عربی هم
 * شناخته می‌شود. شماره بدون بخش عددی انتهایی null برمی‌گرداند.
 */
fun trailingDocumentNumber(number: String): Long? {
    val normalized = normalizeNumberText(number)
    val match = trailingDigits.find(normalized) ?: return null
    return match.groupValues[1].toLongOrNull()
}

/**
 * مقدار آغازین شمارنده از شماره‌های موجود: بزرگ‌ترین بخش عددی موجود یا
 * مقدار پایه، هرکدام بزرگ‌تر بود. در مهاجرت دیتابیس و ساخت شمارنده گمشده
 * استفاده می‌شود تا شماره‌ای که قبلاً استفاده شده دوباره پیشنهاد نشود.
 */
fun initialInvoiceCounter(existingNumbers: Collection<String>): Long {
    var counter = INVOICE_NUMBER_COUNTER_BASE
    for (number in existingNumbers) {
        val value = trailingDocumentNumber(number) ?: continue
        if (value > counter) counter = value
    }
    return counter
}

/** شماره پیشنهادی بعدی از روی شمارنده؛ دست‌کم ۱۰۰۱. */
fun nextInvoiceNumberFromCounter(counter: Long): String {
    val base = maxOf(counter, INVOICE_NUMBER_COUNTER_BASE)
    val next = if (base == Long.MAX_VALUE) base else base + 1
    return next.toString()
}

/**
 * مقدار تازه شمارنده بعد از ذخیره یک سند. تصمیم کاربر: شماره تایپی
 * بزرگ شمارنده را جلو نبرد؛ شمارنده فقط وقتی یک قدم جلو می‌رود که
 * شماره ذخیره‌شده همان شماره خودکار بعدی باشد، تا شماره خودکار از
 * آخرین شماره خودکار ادامه پیدا کند و شماره دستی بزرگ رویش اثر
 * نگذارد. شمارنده هرگز عقب نمی‌رود و حذف سند دستش نمی‌زند، پس
 * شماره سند حذف‌شده همچنان دوباره استفاده نمی‌شود.
 */
fun invoiceCounterAfterSave(currentCounter: Long, savedNumber: String): Long {
    val base = maxOf(currentCounter, INVOICE_NUMBER_COUNTER_BASE)
    val saved = trailingDocumentNumber(savedNumber) ?: return base
    return if (saved == base + 1) saved else base
}
