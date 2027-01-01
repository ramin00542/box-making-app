package ir.ramin00542.boxmaking.core.common

/**
 * نمایش مبلغ ذخیره‌شده (تومان) با واحد انتخابی کاربر، مثل «۸۵٬۰۰۰
 * تومان». تبدیل ریال اشباع می‌شود تا مبلغ افراطی با سرریز منفی یا
 * کوچک دیده نشود.
 */
fun Long.toMoneyText(unit: CurrencyUnit): String =
    "${toDisplayMoneyValue(unit).toPersianText()} ${unit.label}"


/**
 * مبلغ کوتاه فهرست و خلاصه خانه به مدل طرح کاربر، مثل «۳٫۴۵۵ میلیارد
 * ریال» یا «۹۳ میلیون ریال»؛ حداکثر سه رقم اعشار و صفر اضافی حذف
 * می‌شود. مبلغ کمتر از یک میلیون کامل می‌آید تا دقتش گم نشود و این
 * نمایش فقط برای فهرست و خلاصه است، نه سند و دفتر پرداخت.
 */
fun Long.toCompactMoneyText(unit: CurrencyUnit): String {
    val display = toDisplayMoneyValue(unit)
    val absValue = kotlin.math.abs(display.toDouble())
    if (absValue < 1_000_000.0) return toMoneyText(unit)
    var scaled = if (absValue >= 1_000_000_000.0) {
        display / 1_000_000_000.0
    } else {
        display / 1_000_000.0
    }
    var suffix = if (absValue >= 1_000_000_000.0) "میلیارد" else "میلیون"
    var formatted = String.format(java.util.Locale.ROOT, "%.3f", scaled)
        .trimEnd('0').trimEnd('.')
    // مرز گرد شدن: ۹۹۹٬۹۹۹٬۵۰۰ «۱۰۰۰ میلیون» نمی‌شود، «۱ میلیارد» است.
    if (suffix == "میلیون" && formatted.removePrefix("-") == "1000") {
        scaled /= 1_000.0
        suffix = "میلیارد"
        formatted = String.format(java.util.Locale.ROOT, "%.3f", scaled)
            .trimEnd('0').trimEnd('.')
    }
    val persianDigits = "۰۱۲۳۴۵۶۷۸۹"
    val persian = formatted.map { ch ->
        when {
            ch in '0'..'9' -> persianDigits[ch - '0']
            ch == '.' -> '٫'
            ch == '-' -> '−'
            else -> ch
        }
    }.joinToString("")
    return "$persian $suffix ${unit.label}"
}

/** متن اولیه فیلد مبلغ از مبلغ ذخیره‌شده (تومان) با واحد انتخابی؛ رقم خام لاتین و اشباع‌شده. */
fun Long.toMoneyInputText(unit: CurrencyUnit): String =
    toDisplayMoneyValue(unit).toString()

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
/**
 * مقدار نمایشی با واحد انتخابی به تومان ذخیره‌شده، فقط وقتی تبدیل
 * دقیق است؛ مبلغ ریالی غیرمضرب ۱۰ تومان صحیح ندارد و null می‌شود تا
 * مبلغ به حروف زیر جمع زنده فرم عدد نادرست نشان ندهد.
 */
fun Long.displayMoneyValueToTomanOrNull(unit: CurrencyUnit): Long? =
    when (unit) {
        CurrencyUnit.TOMAN -> this
        CurrencyUnit.RIAL -> if (this % 10L == 0L) this / 10 else null
    }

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

/**
 * نتیجه خواندن مبلغ تایپ‌شده کاربر؛ [amountToman] فقط وقتی معتبر است
 * پر می‌شود و [error] پیام فارسی روشن همان فیلد است. خالی بودن با
 * [allowEmpty] جدا می‌شود تا فرم هنگام تایپ خطای زودهنگام ندهد ولی
 * هنگام ثبت، مبلغ خالی هم خطا بگیرد.
 */
data class MoneyInputCheck(
    val amountToman: Long?,
    val error: String?,
) {
    val isValid: Boolean get() = error == null && amountToman != null
}

/**
 * بررسی یکدست مبلغ تایپ‌شده برای ثبت پرداخت، هدف و خرج: رقم فارسی و
 * جداکننده قبول است، مبلغ ریالی باید مضرب ۱۰ باشد، صفر و منفی و
 * سرریز و حروف خطای روشن می‌گیرند و اگر [maxToman] داده شود مبلغ
 * بیشتر از سقف (مثل مانده فاکتور) هم همان لحظه خطا می‌دهد و ثبت
 * نمی‌شود؛ مبلغ بی‌صدا به سقف برنمی‌گردد تا عدد تایپ‌شده با اسلایدر
 * و درصد و مانده بعد از پرداخت گمراه‌کننده نشود.
 */
fun checkMoneyInput(
    raw: String,
    unit: CurrencyUnit,
    maxToman: Long? = null,
    allowEmpty: Boolean = false,
    emptyMessage: String = "مبلغ را وارد کن.",
    maxMessage: String? = null,
): MoneyInputCheck {
    val normalized = normalizeNumberText(raw)
    if (normalized.isEmpty()) {
        return if (allowEmpty) {
            MoneyInputCheck(amountToman = null, error = null)
        } else {
            MoneyInputCheck(amountToman = null, error = emptyMessage)
        }
    }
    val digitsOnly = normalized.removePrefix("-")
    if (digitsOnly.isEmpty() || !digitsOnly.all { it.isDigit() }) {
        return MoneyInputCheck(
            amountToman = null,
            error = "مبلغ باید فقط عدد صحیح ${unit.label} باشد.",
        )
    }
    // سرریز: رقم‌های معنادار بیشتر از ظرفیت Long یعنی مبلغ خیلی بزرگ.
    val significant = digitsOnly.trimStart('0')
    val value = normalized.toLongOrNull()
    if (value == null || significant.length > 18) {
        return MoneyInputCheck(
            amountToman = null,
            error = "مبلغ واردشده خیلی بزرگ است؛ مبلغ درست را وارد کن.",
        )
    }
    if (value <= 0L) {
        return MoneyInputCheck(
            amountToman = null,
            error = "مبلغ باید بیشتر از صفر باشد.",
        )
    }
    if (unit == CurrencyUnit.RIAL && value % 10L != 0L) {
        return MoneyInputCheck(
            amountToman = null,
            error = "مبلغ ریالی باید مضرب ۱۰ باشد تا تومان صحیح بماند.",
        )
    }
    val amountToman = if (unit == CurrencyUnit.RIAL) value / 10 else value
    if (maxToman != null && amountToman > maxToman) {
        return MoneyInputCheck(
            amountToman = null,
            error = maxMessage
                ?: "مبلغ از سقف مجاز ${maxToman.toMoneyText(unit)} بیشتر " +
                    "است و ثبت نمی‌شود.",
        )
    }
    return MoneyInputCheck(amountToman = amountToman, error = null)
}
