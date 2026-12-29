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
