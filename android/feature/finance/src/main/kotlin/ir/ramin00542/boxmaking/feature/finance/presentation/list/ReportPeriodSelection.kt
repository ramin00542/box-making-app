package ir.ramin00542.boxmaking.feature.finance.presentation.list

import ir.ramin00542.boxmaking.core.common.JalaliCalendar
import ir.ramin00542.boxmaking.core.common.JalaliDate
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriod

/**
 * منطق خالص انتخاب دوره گزارش: برچسب دکمه دوره و نشان انتخاب برگه
 * از همین‌جا می‌آید تا دکمه و برگه هیچ‌وقت دو حرف نزنند. محاسبه
 * خود گزارش و بازه‌ها در [FinanceCalculator] دست نمی‌خورد.
 */

/** برچسب یک ماه شمسی کامل، مثل «دی ۱۴۰۵». */
fun reportMonthLabel(year: Int, month: Int): String {
    val (safeYear, safeMonth) = JalaliCalendar.shiftMonth(year, month, 0)
    return "${JalaliDate(safeYear, safeMonth, 1).monthName} $safeYear"
        .toPersianDigits()
}

/** یک روز شمسی، مثل «۵ دی ۱۴۰۵». */
fun reportDayLabel(date: JalaliDate): String =
    "${date.day} ${date.monthName} ${date.year}".toPersianDigits()

/**
 * برچسب بازه دلخواه با هر دو سرش؛ ترتیب وارونه از/تا هم مرتب
 * خوانده می‌شود، همان‌طور که [FinanceCalculator.customRange] حسابش
 * می‌کند. سال و ماه تکراری تکرار نمی‌شود تا روی دکمه جا شود:
 * «۱ تا ۱۰ دی ۱۴۰۵»، «۱ دی تا ۱۰ بهمن ۱۴۰۵» و با سال متفاوت هر دو سال.
 */
fun reportCustomRangeLabel(fromMillis: Long, toMillis: Long): String {
    val from = FinanceCalculator.millisToJalali(minOf(fromMillis, toMillis))
    val to = FinanceCalculator.millisToJalali(maxOf(fromMillis, toMillis))
    return when {
        from == to -> reportDayLabel(from)
        from.year == to.year && from.month == to.month ->
            "${from.day} تا ${to.day} ${from.monthName} ${from.year}"
                .toPersianDigits()
        from.year == to.year ->
            "${from.day} ${from.monthName} تا ${to.day} ${to.monthName} " +
                "${from.year}".toPersianDigits()
        else -> "${reportDayLabel(from)} تا ${reportDayLabel(to)}"
    }
}

/**
 * برچسب دکمه دوره، هم‌خوان با انتخاب واقعی:
 * ماه مشخص نام همان ماه را دارد (حتی اگر ماه جاری باشد، با «این ماه»
 * قاطی نمی‌شود)، امروز و این هفته و این ماه نام خودشان را دارند و
 * بازه دلخواه هر دو تاریخش را نشان می‌دهد. بازه دلخواه ناتمام
 * (وضعیت قدیمی ذخیره‌شده) فقط «بازه دلخواه» است.
 */
fun reportPeriodButtonLabel(
    period: FinancePeriod,
    reportYear: Int?,
    reportMonth: Int?,
    customFrom: Long?,
    customTo: Long?,
): String = when {
    reportYear != null && reportMonth != null ->
        reportMonthLabel(reportYear, reportMonth)
    period == FinancePeriod.CUSTOM && customFrom != null && customTo != null ->
        reportCustomRangeLabel(customFrom, customTo)
    else -> period.label
}

/**
 * گزینه سریع برگه کی انتخاب‌شده است: فقط وقتی ماه مشخصی انتخاب
 * نشده و دوره همان گزینه باشد. ماه مشخص، حتی ماه جاری، هیچ گزینه
 * سریعی را انتخاب‌شده نشان نمی‌دهد تا انتخاب واقعی معلوم بماند.
 */
fun isReportQuickPeriodSelected(
    candidate: FinancePeriod,
    period: FinancePeriod,
    reportYear: Int?,
): Boolean = reportYear == null && candidate == period

/** از/تای بازه دلخواه مرتب‌شده؛ از همیشه زودتر یا برابر تاست. */
fun normalizedReportCustomRange(
    fromMillis: Long,
    toMillis: Long,
): Pair<Long, Long> = minOf(fromMillis, toMillis) to maxOf(fromMillis, toMillis)
