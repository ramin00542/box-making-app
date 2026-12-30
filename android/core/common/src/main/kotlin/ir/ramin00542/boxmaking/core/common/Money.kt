package ir.ramin00542.boxmaking.core.common

/** نمایش مبلغ ذخیره‌شده (تومان) با واحد انتخابی کاربر، مثل «۸۵٬۰۰۰ تومان». */
fun Long.toMoneyText(unit: CurrencyUnit): String {
    val display = if (unit == CurrencyUnit.RIAL) this * 10 else this
    return "${display.toPersianText()} ${unit.label}"
}

/** متن اولیه فیلد مبلغ از مبلغ ذخیره‌شده (تومان) با واحد انتخابی؛ رقم خام لاتین. */
fun Long.toMoneyInputText(unit: CurrencyUnit): String =
    if (unit == CurrencyUnit.RIAL) (this * 10).toString() else toString()

/**
 * مبلغ ورودی کاربر با واحد انتخابی به تومان ذخیره‌شده.
 * خالی یعنی null؛ مبلغ ریالی باید مضرب ۱۰ باشد تا تومان صحیح بماند،
 * وگرنه [NumberFormatException] تا فرم خطای روشن نشان دهد.
 */
fun parseMoneyInput(raw: String, unit: CurrencyUnit): Long? {
    val value = parseOptionalLong(raw) ?: return null
    return when (unit) {
        CurrencyUnit.TOMAN -> value
        CurrencyUnit.RIAL -> {
            if (value % 10L != 0L) throw NumberFormatException(raw)
            value / 10
        }
    }
}

/** مبلغ ذخیره‌شده (تومان) به مقدار نمایشی واحد انتخابی؛ سرریز اشباع می‌شود. */
fun Long.toDisplayMoneyValue(unit: CurrencyUnit): Long =
    if (unit == CurrencyUnit.RIAL) {
        try {
            Math.multiplyExact(this, 10L)
        } catch (e: ArithmeticException) {
            if (this < 0) Long.MIN_VALUE else Long.MAX_VALUE
        }
    } else {
        this
    }

/**
 * یک خانه از نمایش مبلغ غلتان: یا رقم فارسی با جایگاهش از سمت راست
 * (یکان جایگاه ۰) یا جداکننده هزارگان و علامت منفی که ثابت می‌مانند.
 * جایگاه ثابت باعث می‌شود هنگام عوض‌شدن مبلغ فقط رقم‌های عوض‌شده
 * بغلتند و جداکننده و واحد پول سر جایشان بمانند.
 */
sealed interface MoneyDigitCell {
    data class Digit(val place: Int, val digit: Char) : MoneyDigitCell
    data class Fixed(val key: String, val text: String) : MoneyDigitCell
}

/** خانه‌های نمایش مبلغ با رقم فارسی و جداکننده هزارگان، از چپ به راست. */
fun moneyDigitCells(displayValue: Long): List<MoneyDigitCell> {
    val negative = displayValue < 0
    // قدر مطلق بدون سرریز برای Long.MIN_VALUE.
    val digits = displayValue.toString().removePrefix("-")
    val cells = mutableListOf<MoneyDigitCell>()
    if (negative) cells += MoneyDigitCell.Fixed(key = "sign", text = "-")
    val persian = "۰۱۲۳۴۵۶۷۸۹"
    digits.forEachIndexed { index, ch ->
        val place = digits.length - 1 - index
        cells += MoneyDigitCell.Digit(place = place, digit = persian[ch - '0'])
        if (place > 0 && place % 3 == 0) {
            cells += MoneyDigitCell.Fixed(key = "sep-$place", text = "٬")
        }
    }
    return cells
}
