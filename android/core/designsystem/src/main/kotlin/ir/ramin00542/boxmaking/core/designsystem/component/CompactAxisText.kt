package ir.ramin00542.boxmaking.core.designsystem.component

import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import java.util.Locale
import kotlin.math.abs

/**
 * مبلغ فشرده برچسب محور نمودار با واحد جاری، مثل «۱۲٫۵ میلیون» یا
 * «۸۵۰ هزار»؛ واحد پول جدا در راهنمای نمودار می‌آید تا برچسب‌ها
 * کوتاه و خوانا بمانند. مبلغ ذخیره تومان است و در حالت ریال مقدار
 * نمایشی ده برابر می‌شود. گرد کردن حداکثر یک رقم اعشار است و برای
 * برچسب محور است، نه مبلغ دقیق سند. مرز گرد شدن مقیاس را بالا
 * می‌برد: ۹۹۹٬۹۵۰ «۱۰۰۰ هزار» نمی‌شود، «۱ میلیون» است.
 */
fun compactAxisMoneyText(amountToman: Long, unit: CurrencyUnit): String {
    val display = if (unit == CurrencyUnit.RIAL) {
        amountToman.toDouble() * 10.0
    } else {
        amountToman.toDouble()
    }
    if (display == 0.0) return "۰"
    val sign = if (display < 0) "−" else ""
    val scales = listOf(
        1_000_000_000.0 to " میلیارد",
        1_000_000.0 to " میلیون",
        1_000.0 to " هزار",
        1.0 to "",
    )
    val absValue = abs(display)
    var scaleIndex = scales.indexOfFirst { absValue >= it.first }
    if (scaleIndex < 0) scaleIndex = scales.lastIndex
    var formatted = formatAxisScaled(absValue / scales[scaleIndex].first)
    // گرد شدن به ۱۰۰۰ یعنی مقیاس بعدی، مگر بزرگ‌ترین مقیاس باشد.
    while (formatted == "1000" && scaleIndex > 0) {
        scaleIndex--
        formatted = formatAxisScaled(absValue / scales[scaleIndex].first)
    }
    return "$sign${formatted.toPersianAxisDigits()}${scales[scaleIndex].second}"
}

private fun formatAxisScaled(scaled: Double): String =
    String.format(Locale.ROOT, "%.1f", scaled).removeSuffix(".0")

/**
 * درصد فارسی با حداکثر یک رقم اعشار؛ صفر اضافی اعشار حذف می‌شود.
 * ۹۹٫۹۶ درصد «۱۰۰٪» دیده نمی‌شود و سقف نمایش زیر صد ۹۹٫۹ است؛
 * درصد بالای صد واقعی همان‌طور می‌ماند.
 */
fun persianPercentText(valuePercent: Double): String {
    if (!valuePercent.isFinite()) return "—"
    val magnitude = abs(valuePercent)
    val rounded = kotlin.math.round(magnitude * 10.0) / 10.0
    val capped = if (magnitude < 100.0 && rounded >= 100.0) 99.9 else rounded
    val formatted = String.format(Locale.ROOT, "%.1f", capped)
        .removeSuffix(".0")
    return "${formatted.toPersianAxisDigits()}٪"
}

private fun String.toPersianAxisDigits(): String {
    val persianDigits = "۰۱۲۳۴۵۶۷۸۹"
    return map { ch ->
        when {
            ch in '0'..'9' -> persianDigits[ch - '0']
            ch == '.' -> '٫'
            else -> ch
        }
    }.joinToString("")
}
