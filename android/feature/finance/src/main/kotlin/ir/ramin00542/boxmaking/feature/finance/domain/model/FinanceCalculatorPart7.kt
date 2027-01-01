package ir.ramin00542.boxmaking.feature.finance.domain.model

import ir.ramin00542.boxmaking.core.common.JalaliCalendar
import ir.ramin00542.boxmaking.core.common.JalaliDate
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import java.math.BigInteger
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * دوره مقایسه: ماه جاری شمسی با همان روزهای ماه قبل سنجیده
 * می‌شود، مثلاً ۱۰ روز اول این ماه با ۱۰ روز اول ماه قبل، تا
 * ماه ناتمام با ماه کامل مقایسه نشود. ماه کامل گذشته با ماه
 * کامل قبلش، هفته جاری با همان روزهای هفته قبل و امروز با
 * دیروز سنجیده می‌شود؛ بازه دلخواه دوره قبل هم‌طول بلافاصله
 * قبل از خودش را دارد. برچسب بازه مبنا را روشن می‌گوید.
 */
fun FinanceCalculator.previousRange(
    range: FinancePeriodRange,
    now: Long = System.currentTimeMillis(),
    zone: ZoneId = ZoneId.systemDefault(),
): FinancePeriodRange {
    if (range.endMillis <= range.startMillis) {
        return FinancePeriodRange(
            label = "دوره قبل",
            startMillis = range.startMillis,
            endMillis = range.startMillis,
        )
    }
    val startJalali = millisToJalali(range.startMillis, zone)
    if (startJalali.day == 1) {
        val month = monthRange(startJalali.year, startJalali.month, zone)
        if (month.startMillis == range.startMillis &&
            month.endMillis == range.endMillis
        ) {
            val (prevYear, prevMonth) = JalaliCalendar.shiftMonth(
                startJalali.year,
                startJalali.month,
                -1,
            )
            val prev = monthRange(prevYear, prevMonth, zone)
            if (now in range) {
                val elapsedDays = millisToJalali(now, zone).day
                val end = minOf(
                    prev.endMillis,
                    plusDays(prev.startMillis, elapsedDays.toLong(), zone),
                )
                return FinancePeriodRange(
                    label = ("$elapsedDays روز اول " +
                        JalaliDate(prevYear, prevMonth, 1).monthName)
                        .toPersianDigits(),
                    startMillis = prev.startMillis,
                    endMillis = end,
                )
            }
            return prev
        }
    }
    val durationDays = ChronoUnit.DAYS.between(
        Instant.ofEpochMilli(range.startMillis).atZone(zone).toLocalDate(),
        Instant.ofEpochMilli(range.endMillis).atZone(zone).toLocalDate(),
    )
    if (now in range && durationDays == 7L) {
        val elapsedDays = ChronoUnit.DAYS.between(
            Instant.ofEpochMilli(range.startMillis)
                .atZone(zone).toLocalDate(),
            Instant.ofEpochMilli(now).atZone(zone).toLocalDate(),
        ) + 1
        val prevStart = plusDays(range.startMillis, -7, zone)
        return FinancePeriodRange(
            label = if (elapsedDays >= 7L) {
                "هفته قبل"
            } else {
                "$elapsedDays روز اول هفته قبل".toPersianDigits()
            },
            startMillis = prevStart,
            endMillis = plusDays(prevStart, elapsedDays, zone),
        )
    }
    if (now in range && durationDays == 1L) {
        val prevStart = plusDays(range.startMillis, -1, zone)
        return FinancePeriodRange(
            label = "دیروز",
            startMillis = prevStart,
            endMillis = range.startMillis,
        )
    }
    val duration = (BigInteger.valueOf(range.endMillis) -
        BigInteger.valueOf(range.startMillis))
        .coerceAtLeast(BigInteger.ZERO)
    val previousStart = (BigInteger.valueOf(range.startMillis) - duration)
        .coerceIn(
            BigInteger.valueOf(Long.MIN_VALUE),
            BigInteger.valueOf(Long.MAX_VALUE),
        ).toLong()
    return FinancePeriodRange(
        label = "دوره قبل هم‌طول",
        startMillis = previousStart,
        endMillis = range.startMillis,
    )
}

/**
 * درصد تغییر نسبت به دوره قبل. مبنای صفر درصد ندارد و null است،
 * مگر هر دو صفر که صفر درصد است. مخرج قدر مطلق مبناست تا سود
 * منفی هم جهت درست نشان دهد: از زیان ۱۰۰ به سود ۵۰ یعنی ۱۵۰٪ رشد
 * و از زیان ۱۰۰ به زیان ۲۰۰ یعنی ۱۰۰٪ افت. تفاضل با BigInteger
 * حساب می‌شود تا سرریز Long علامت درصد را برعکس نکند.
 */
fun FinanceCalculator.changePercent(current: Long, previous: Long): Double? {
    if (previous == 0L) {
        return if (current == 0L) 0.0 else null
    }
    val diff = BigInteger.valueOf(current) - BigInteger.valueOf(previous)
    val base = BigInteger.valueOf(previous).abs()
    return diff.toDouble() / base.toDouble() * 100.0
}

