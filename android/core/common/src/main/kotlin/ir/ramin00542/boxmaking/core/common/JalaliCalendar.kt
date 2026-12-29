package ir.ramin00542.boxmaking.core.common

/** تاریخ شمسی ساده برای تقویم انتخابی؛ ماه از ۱ تا ۱۲. */
data class JalaliDate(val year: Int, val month: Int, val day: Int) {
    val monthName: String get() = JALALI_MONTH_NAMES[month - 1]
}

val JALALI_MONTH_NAMES: List<String> = listOf(
    "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
    "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
)

/** نام روزهای هفته از شنبه، ترتیب تقویم فارسی. */
val JALALI_WEEKDAY_NAMES: List<String> = listOf(
    "ش", "ی", "د", "س", "چ", "پ", "ج",
)

/**
 * محاسبه تقویم شمسی (الگوریتم حسابی جلالی با دوره‌های کبیسه شناخته‌شده)
 * تا انتخاب‌گر تقویم به نوشتن دستی و ماسک وابسته نباشد.
 */
object JalaliCalendar {

    // نقاط شکست دوره‌های ۳۳ ساله کبیسه در الگوریتم جلالی.
    private val breaks = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210,
        1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178,
    )

    private fun div(a: Int, b: Int): Int = a / b
    private fun mod(a: Int, b: Int): Int = a - (a / b) * b

    /** اطلاعات سال شمسی: کبیسه‌بودن و سال میلادی آغاز آن و روز مارس آغاز. */
    private data class JalCal(val leap: Int, val gregorianYear: Int, val marchDay: Int)

    private fun jalCal(jalaliYear: Int): JalCal {
        val breaksCount = breaks.size
        val gregorianYear = jalaliYear + 621
        var leapJ = -14
        var previousBreak = breaks[0]
        var jump = 0
        for (i in 1 until breaksCount) {
            val breakYear = breaks[i]
            jump = breakYear - previousBreak
            if (jalaliYear < breakYear) break
            leapJ += div(jump, 33) * 8 + div(mod(jump, 33), 4)
            previousBreak = breakYear
        }
        var yearsSinceBreak = jalaliYear - previousBreak
        leapJ += div(yearsSinceBreak, 33) * 8 + div(mod(yearsSinceBreak, 33) + 3, 4)
        if (mod(jump, 33) == 4 && jump - yearsSinceBreak == 4) leapJ += 1

        val leapG = div(gregorianYear, 4) -
            div((div(gregorianYear, 100) + 1) * 3, 4) - 150
        val marchDay = 20 + leapJ - leapG

        if (jump - yearsSinceBreak < 6) {
            yearsSinceBreak = yearsSinceBreak - jump + div(jump + 4, 33) * 33
        }
        var leap = mod(mod(yearsSinceBreak + 1, 33) - 1, 4)
        if (leap == -1) leap = 4
        return JalCal(leap = leap, gregorianYear = gregorianYear, marchDay = marchDay)
    }

    /** سال شمسی کبیسه است یا نه. */
    fun isLeapYear(jalaliYear: Int): Boolean = jalCal(jalaliYear).leap == 0

    /** تعداد روزهای ماه شمسی؛ اسفند در سال کبیسه ۳۰ روز است. */
    fun daysInMonth(year: Int, month: Int): Int = when {
        month in 1..6 -> 31
        month in 7..11 -> 30
        month == 12 -> if (isLeapYear(year)) 30 else 29
        else -> throw IllegalArgumentException("ماه شمسی نامعتبر: $month")
    }

    fun isValid(date: JalaliDate): Boolean =
        date.month in 1..12 && date.day in 1..daysInMonth(date.year, date.month)

    /** شماره روز ژولیانی از تاریخ میلادی. */
    private fun gregorianToJdn(year: Int, month: Int, day: Int): Int {
        var d = div((year + div(month - 8, 6) + 100100) * 1461, 4) +
            div(153 * mod(month + 9, 12) + 2, 5) + day - 34840408
        d = d - div(div(year + 100100 + div(month - 8, 6), 100) * 3, 4) + 752
        return d
    }

    /** تاریخ میلادی (سال، ماه، روز) از شماره روز ژولیانی. */
    private fun jdnToGregorian(jdn: Int): Triple<Int, Int, Int> {
        var j = 4 * jdn + 139361631
        j += div(div(4 * jdn + 183187720, 146097) * 3, 4) * 4 - 3908
        val i = div(mod(j, 1461), 4) * 5 + 308
        val day = div(mod(i, 153), 5) + 1
        val month = mod(div(i, 153), 12) + 1
        val year = div(j, 1461) - 100100 + div(8 - month, 6)
        return Triple(year, month, day)
    }

    private fun jalaliToJdn(date: JalaliDate): Int {
        val cal = jalCal(date.year)
        return gregorianToJdn(cal.gregorianYear, 3, cal.marchDay) +
            (date.month - 1) * 31 - div(date.month, 7) * (date.month - 7) +
            date.day - 1
    }

    /** تبدیل تاریخ میلادی به شمسی. */
    fun fromGregorian(year: Int, month: Int, day: Int): JalaliDate {
        val jdn = gregorianToJdn(year, month, day)
        var jalaliYear = year - 621
        val cal = jalCal(jalaliYear)
        val firstFarvardin = gregorianToJdn(cal.gregorianYear, 3, cal.marchDay)
        var dayOfYear = jdn - firstFarvardin
        if (dayOfYear >= 0) {
            return if (dayOfYear <= 185) {
                JalaliDate(jalaliYear, 1 + div(dayOfYear, 31), mod(dayOfYear, 31) + 1)
            } else {
                dayOfYear -= 186
                JalaliDate(jalaliYear, 7 + div(dayOfYear, 30), mod(dayOfYear, 30) + 1)
            }
        }
        jalaliYear -= 1
        dayOfYear += 179
        if (cal.leap == 1) dayOfYear += 1
        return JalaliDate(jalaliYear, 7 + div(dayOfYear, 30), mod(dayOfYear, 30) + 1)
    }

    /** تبدیل تاریخ شمسی به میلادی (سال، ماه، روز). */
    fun toGregorian(date: JalaliDate): Triple<Int, Int, Int> =
        jdnToGregorian(jalaliToJdn(date))

    /**
     * روز هفته اولین روز ماه شمسی با شنبه=۰ تا جمعه=۶، برای چیدمان شبکه
     * تقویم. مبدأ: ۱ فروردین ۱۴۰۳ چهارشنبه بود (برابر ۲۰ مارس ۲۰۲۴).
     */
    fun firstWeekdayOfMonth(year: Int, month: Int): Int {
        val jdn = jalaliToJdn(JalaliDate(year, month, 1))
        // شماره روز ژولیانی ۲۴۶۰۳۹۰ برابر ۲۰ مارس ۲۰۲۴ و چهارشنبه است؛
        // چهارشنبه در ترتیب شنبه‌مبدأ شاخص ۴ دارد.
        return mod(jdn - 2460390 + 4, 7).let { if (it < 0) it + 7 else it }
    }

    /** ماه قبل یا بعد با جابه‌جایی سال. */
    fun shiftMonth(year: Int, month: Int, delta: Int): Pair<Int, Int> {
        val total = (year * 12 + (month - 1)) + delta
        return div(total, 12) to mod(total, 12) + 1
    }
}
