package ir.ramin00542.boxmaking.core.common

/**
 * مبلغ ذخیره‌شده (تومان) به «حروف» با رقم فارسی و مقیاس، مثل مبلغ
 * ۵۰٬۵۲۰٬۰۰۰ تومان با واحد تومان: «۵۰ میلیون و ۵۲۰ هزار تومان».
 * رقم هر گروه سه‌رقمی با رقم فارسی می‌آید و مقیاس گروه (هزار، میلیون،
 * میلیارد، تریلیون و بالاتر) کنارش نوشته می‌شود و گروه‌ها با «و» به هم
 * وصل می‌شوند؛ گروه صفر نوشته نمی‌شود و صفر کامل «۰ تومان» یا «۰ ریال»
 * است. با واحد ریال مبلغ ×۱۰ می‌شود و سرریزش مثل بقیه نمایش‌های پول
 * اشباع می‌شود تا منفی یا کوچک دیده نشود. مبلغ منفی با «منفی» می‌آید.
 */
fun amountInWords(amountToman: Long, unit: CurrencyUnit): String {
    val display = amountToman.toDisplayMoneyValue(unit)
    if (display == 0L) return "۰ ${unit.label}"
    // قدر مطلق از روی رقم‌ها تا Long.MIN_VALUE هم سرریز نکند.
    val digits = display.toString().removePrefix("-")
    val groups = mutableListOf<String>()
    var end = digits.length
    var scaleIndex = 0
    while (end > 0) {
        val start = maxOf(0, end - 3)
        val group = digits.substring(start, end).toInt()
        if (group != 0) {
            val scale = AMOUNT_WORD_SCALES.getOrElse(scaleIndex) { "" }
            val part = group.toLong().toPersianText()
            groups += if (scale.isEmpty()) part else "$part $scale"
        }
        end = start
        scaleIndex++
    }
    val words = groups.asReversed().joinToString(" و ")
    val sign = if (display < 0) "منفی " else ""
    return "$sign$words ${unit.label}"
}

/** مقیاس هر گروه سه‌رقمی از یکان به بالا؛ سقف Long گروه کوینتیلیون است. */
private val AMOUNT_WORD_SCALES = listOf(
    "",
    "هزار",
    "میلیون",
    "میلیارد",
    "تریلیون",
    "کوادریلیون",
    "کوینتیلیون",
)
