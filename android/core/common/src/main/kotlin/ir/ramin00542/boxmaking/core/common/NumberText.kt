package ir.ramin00542.boxmaking.core.common

/**
 * تبدیل رقم‌های فارسی/عربی و جداکننده‌ها به عدد لاتین قابل خواندن.
 * همان منطق نسخه وب (`normalizeNumberText`) تا رفتار فرم‌ها یکی بماند.
 */
private val INVISIBLE_NUMBER_CHARS: Set<Char> = setOf(
    '\u200C', '\u200D', '\u200E', '\u200F', '\uFEFF', '\u00AD',
    '\u202A', '\u202B', '\u202C', '\u202D', '\u202E',
    '\u2066', '\u2067', '\u2068', '\u2069',
)

fun normalizeNumberText(raw: String): String {
    val persian = "۰۱۲۳۴۵۶۷۸۹"
    val arabic = "٠١٢٣٤٥٦٧٨٩"
    val builder = StringBuilder(raw.length)
    for (ch in raw.trim()) {
        when {
            ch in persian -> builder.append(persian.indexOf(ch))
            ch in arabic -> builder.append(arabic.indexOf(ch))
            // جداکننده هزارگان و ویرگول عربی و نویسه‌های جهت/نیم‌فاصله
            // پاک می‌شوند؛ حروف می‌مانند تا شماره سند و کد رنگ خراب نشود.
            ch == '٬' || ch == ',' || ch == '،' || ch.isWhitespace() ||
                ch in INVISIBLE_NUMBER_CHARS -> Unit
            ch == '٫' -> builder.append('.')
            else -> builder.append(ch)
        }
    }
    return builder.toString()
}

/** عدد اعشاری از متن فارسی/انگلیسی؛ خالی یعنی null و نامعتبر یعنی خطا با [NumberFormatException]. */
private val PLAIN_DECIMAL_REGEX = Regex("^[+-]?(\\d+(\\.\\d*)?|\\.\\d+)$")

fun parseOptionalDouble(raw: String): Double? {
    val normalized = normalizeNumberText(raw)
    if (normalized.isEmpty()) return null
    // فقط قالب دهدهی ساده پذیرفته است؛ NaN و Infinity و قالب‌هایی
    // مثل 12f و 1e3 و 0x1p3 که toDouble قبول می‌کند عدد کارگاه نیستند.
    if (!PLAIN_DECIMAL_REGEX.matches(normalized)) {
        throw NumberFormatException(raw)
    }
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
    return grouped.map { ch -> if (ch in '0'..'9') persian[ch - '0'] else if (ch == ',') '٬' else ch }
        .joinToString("")
}

/**
 * نمایش اندازه میلی‌متری: بدون صفر اضافی و بدون نمایش علمی یا نویز
 * اعشاری (0.1+0.2 یعنی «۰٫۳»)، با رقم فارسی. گرد کردن به ۱۵ رقم
 * معنادار دقت ورودی را تا جای ممکن نگه می‌دارد و عدد بزرگ هم با
 * BigDecimal به صورت ساده و کامل می‌آید، نه سرریز Long.
 */
fun Double.toPersianMeasureText(): String {
    if (!isFinite()) return "—"
    val decimal = java.math.BigDecimal.valueOf(this)
        .round(java.math.MathContext(15, java.math.RoundingMode.HALF_UP))
        .stripTrailingZeros()
    val text = if (decimal.signum() == 0) "0" else decimal.toPlainString()
    val persian = "۰۱۲۳۴۵۶۷۸۹"
    return text.map { ch ->
        if (ch in '0'..'9') persian[ch - '0'] else if (ch == '.') '٫' else if (ch == '-') '−' else ch
    }.joinToString("")
}
