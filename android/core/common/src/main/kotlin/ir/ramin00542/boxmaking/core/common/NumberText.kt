package ir.ramin00542.boxmaking.core.common

/**
 * تبدیل رقم‌های فارسی/عربی و جداکننده‌ها به عدد لاتین قابل خواندن.
 * همان منطق نسخه وب (`normalizeNumberText`) تا رفتار فرم‌ها یکی بماند.
 */
fun normalizeNumberText(raw: String): String {
    val persian = "۰۱۲۳۴۵۶۷۸۹"
    val arabic = "٠١٢٣٤٥٦٧٨٩"
    val builder = StringBuilder(raw.length)
    for (ch in raw.trim()) {
        when {
            ch in persian -> builder.append(persian.indexOf(ch))
            ch in arabic -> builder.append(arabic.indexOf(ch))
            ch == '٬' || ch == ',' || ch.isWhitespace() -> Unit
            ch == '٫' -> builder.append('.')
            else -> builder.append(ch)
        }
    }
    return builder.toString()
}

/** عدد اعشاری از متن فارسی/انگلیسی؛ خالی یعنی null و نامعتبر یعنی خطا با [NumberFormatException]. */
fun parseOptionalDouble(raw: String): Double? {
    val normalized = normalizeNumberText(raw)
    if (normalized.isEmpty()) return null
    // NaN و Infinity عدد معتبر کارگاه نیستند و ذخیره‌شان داده را گم می‌کند.
    val value = normalized.toDoubleOrNull() ?: throw NumberFormatException(raw)
    if (!value.isFinite()) throw NumberFormatException(raw)
    return value
}

/** رقم‌های لاتین داخل متن جستجو، برای تطبیق شماره و ابعاد در جستجوی ترکیبی. */
fun searchDigits(raw: String): String =
    normalizeNumberText(raw).filter { it.isDigit() }

/** فرار دادن وایلدکاردهای LIKE تا جستجوی % و _ همه‌چیز را برنگرداند. */
fun escapeLikePattern(raw: String): String = buildString(raw.length) {
    for (ch in raw) {
        if (ch == '\\' || ch == '%' || ch == '_') append('\\')
        append(ch)
    }
}

/** عدد صحیح از متن فارسی/انگلیسی؛ خالی یعنی null. */
fun parseOptionalInt(raw: String): Int? {
    val normalized = normalizeNumberText(raw)
    if (normalized.isEmpty()) return null
    return normalized.toIntOrNull() ?: throw NumberFormatException(raw)
}

/** مبلغ صحیح (تومان) از متن فارسی/انگلیسی؛ خالی یعنی null. */
fun parseOptionalLong(raw: String): Long? {
    val normalized = normalizeNumberText(raw)
    if (normalized.isEmpty()) return null
    return normalized.toLongOrNull() ?: throw NumberFormatException(raw)
}

/** نمایش عدد با رقم فارسی و جداکننده هزارگان برای رابط کاربری. */
fun Long.toPersianText(): String {
    // Locale.ROOT تا روی دستگاه با لوکیل فارسی رقم‌ها فارسی نشوند و نگاشت نشکند.
    val grouped = "%,d".format(java.util.Locale.ROOT, this)
    val persian = "۰۱۲۳۴۵۶۷۸۹"
    return grouped.map { ch -> if (ch.isDigit()) persian[ch - '0'] else if (ch == ',') '٬' else ch }
        .joinToString("")
}

/** نمایش اندازه میلی‌متری: بدون صفر اضافی، با رقم فارسی. */
fun Double.toPersianMeasureText(): String {
    val text = if (this % 1.0 == 0.0) toLong().toString() else toString()
    val persian = "۰۱۲۳۴۵۶۷۸۹"
    return text.map { ch -> if (ch.isDigit()) persian[ch - '0'] else if (ch == '.') '٫' else ch }
        .joinToString("")
}

/**
 * ماسک ورود تاریخ شمسی: کاربر فقط رقم می‌زند و جداکننده خودش می‌آید،
 * چون صفحه‌کلید عددی اسلش ندارد. خروجی با رقم فارسی نمایش داده می‌شود.
 */
fun formatJalaliDateInput(raw: String): String {
    val digits = normalizeNumberText(raw).filter { it.isDigit() }.take(8)
    val persian = "۰۱۲۳۴۵۶۷۸۹"
    val builder = StringBuilder()
    digits.forEachIndexed { index, ch ->
        if (index == 4 || index == 6) builder.append('/')
        builder.append(persian[ch - '0'])
    }
    return builder.toString()
}
