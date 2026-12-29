package ir.ramin00542.boxmaking.feature.invoices.presentation

import android.icu.util.Calendar
import android.icu.util.ULocale
import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import ir.ramin00542.boxmaking.core.common.toPersianDigits

/**
 * تاریخ شمسی فرم فاکتور به صورت متن «۱۴۰۵/۰۹/۰۸»؛ رقم فارسی هم پذیرفته
 * می‌شود و ذخیره میلی‌ثانیه epoch است، مثل نسخه وب که نمایش شمسی بود.
 */
fun jalaliText(millis: Long?): String {
    if (millis == null) return ""
    val calendar = persianCalendar()
    calendar.timeInMillis = millis
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH) + 1
    val day = calendar.get(Calendar.DAY_OF_MONTH)
    return "%04d/%02d/%02d".format(java.util.Locale.ROOT, year, month, day)
        .toPersianDigits()
}

/** متن تاریخ شمسی به میلی‌ثانیه؛ نامعتبر یعنی null. */
fun parseJalaliText(raw: String): Long? {
    val normalized = normalizeNumberText(raw).replace('-', '/')
    val parts = normalized.split('/').map { it.trim() }
    if (parts.size != 3) return null
    val year = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull() ?: return null
    val day = parts[2].toIntOrNull() ?: return null
    if (year !in 1300..1500 || month !in 1..12 || day !in 1..31) return null
    val calendar = persianCalendar()
    calendar.isLenient = false
    return try {
        calendar.set(year, month - 1, day, 0, 0, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        calendar.timeInMillis
    } catch (e: IllegalArgumentException) {
        null
    }
}

/** تقویم شمسی اندروید از راه ICU؛ کلاس PersianCalendar در اندروید نیست. */
private fun persianCalendar(): Calendar =
    Calendar.getInstance(ULocale.forLanguageTag("fa-IR-u-ca-persian"))

/** امروز به صورت متن شمسی برای مقدار پیش‌فرض تاریخ صدور. */
fun todayJalaliText(): String = jalaliText(System.currentTimeMillis())
