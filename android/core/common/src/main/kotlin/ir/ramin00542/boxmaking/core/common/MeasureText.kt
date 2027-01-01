package ir.ramin00542.boxmaking.core.common

/**
 * خواندن اندازه میلی‌متری از متن فرم قالب. برخلاف مبلغ که کاما در آن
 * جداکننده هزارگان است، در اندازه کاما و ویرگول عربی و «٫» و نقطه
 * همه جداکننده اعشارند: «12,5» یعنی ۱۲٫۵، نه ۱۲۵. بیشتر از یک
 * جداکننده اعشار (مثل «1,2.3» یا «1,2,3») خطاست تا اندازه بی‌صدا
 * اشتباه ذخیره نشود. جداکننده هزارگان «٬» و نویسه‌های جهت و
 * نیم‌فاصله پاک می‌شوند. خالی یعنی null و نامعتبر یعنی
 * [NumberFormatException].
 */
fun parseOptionalMeasureDouble(raw: String): Double? {
    val persian = "۰۱۲۳۴۵۶۷۸۹"
    val arabic = "٠١٢٣٤٥٦٧٨٩"
    val builder = StringBuilder(raw.length)
    var separators = 0
    for (ch in raw.trim()) {
        when {
            ch in persian -> builder.append(persian.indexOf(ch))
            ch in arabic -> builder.append(arabic.indexOf(ch))
            ch == '.' || ch == ',' || ch == '،' || ch == '٫' -> {
                separators++
                builder.append('.')
            }
            ch == '٬' || ch.isWhitespace() || ch in INVISIBLE_MEASURE_CHARS ->
                Unit
            else -> builder.append(ch)
        }
    }
    val normalized = builder.toString()
    if (normalized.isEmpty()) return null
    if (separators > 1) throw NumberFormatException(raw)
    return parseOptionalDouble(normalized)
}

private val INVISIBLE_MEASURE_CHARS: Set<Char> = setOf(
    '\u200C', '\u200D', '\u200E', '\u200F', '\uFEFF', '\u00AD',
    '\u202A', '\u202B', '\u202C', '\u202D', '\u202E',
    '\u2066', '\u2067', '\u2068', '\u2069',
)
