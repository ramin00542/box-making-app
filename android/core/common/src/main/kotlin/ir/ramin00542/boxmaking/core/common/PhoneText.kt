package ir.ramin00542.boxmaking.core.common

/**
 * نرمال‌سازی شماره تماس؛ همان منطق نسخه وب: رقم فارسی/عربی و فاصله و خط تیره
 * پاک می‌شود و ‎+98‎ یا ‎0098‎ به صفر آغازین محلی برمی‌گردد.
 */
fun normalizePhone(raw: String): String {
    val persian = "۰۱۲۳۴۵۶۷۸۹"
    val arabic = "٠١٢٣٤٥٦٧٨٩"
    val builder = StringBuilder(raw.length)
    for (ch in raw) {
        when {
            ch in persian -> builder.append(persian.indexOf(ch))
            ch in arabic -> builder.append(arabic.indexOf(ch))
            ch.isWhitespace() || ch == '-' || ch == '(' || ch == ')' -> Unit
            else -> builder.append(ch)
        }
    }
    var result = builder.toString()
    result = when {
        // فرم رایج +98 (0)912... هم به شماره محلی برمی‌گردد.
        result.startsWith("+980") -> "0" + result.drop(4)
        result.startsWith("+98") -> "0" + result.drop(3)
        result.startsWith("00980") -> "0" + result.drop(5)
        result.startsWith("0098") -> "0" + result.drop(4)
        // 98912... بدون + و صفر آغازین، اگر بقیه‌اش شماره کامل باشد.
        result.startsWith("98") && result.length == 12 -> "0" + result.drop(2)
        else -> result
    }
    return result
}

/** نمایش رقم‌های لاتین متن با رقم فارسی برای رابط کاربری. */
fun String.toPersianDigits(): String {
    val persian = "۰۱۲۳۴۵۶۷۸۹"
    return map { ch -> if (ch.isDigit()) persian[ch - '0'] else ch }.joinToString("")
}

/** نمایش عدد صحیح با رقم فارسی و جداکننده هزارگان. */
fun Int.toPersianText(): String = toLong().toPersianText()
