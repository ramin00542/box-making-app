package ir.ramin00542.boxmaking.feature.finance.domain.model

import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.JalaliCalendar
import ir.ramin00542.boxmaking.core.common.JalaliDate
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import java.math.BigInteger
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * محاسبه‌های حساب کارگاه، خالص و تست‌پذیر.
 *
 * تصمیم‌های محاسبه:
 * - فروش و سود فقط فاکتور صادرشده است (issued/partial/paid)؛ پیش‌فاکتور،
 *   پیش‌نویس و لغوشده نمی‌آیند. تاریخ فروش همان تاریخ صدور سند است.
 * - دریافتی دوره از دفتر پرداخت همان فاکتورها و با تاریخ پرداخت است و
 *   از فروش و سود جدا دیده می‌شود؛ پرداخت اولیه و قدیمیِ بدون ردیف
 *   دفتر هنگام بازشدن دیتابیس و هنگام ذخیره سند با ردیف تعدیل در
 *   تاریخ صدور به دفتر می‌آید تا مانده و حلقه تسویه و دریافتی دوره
 *   و تقویم همه از یک دفتر بخوانند و چیزی دوباره شمرده نشود.
 *   پرداخت بستانکاری (`credit`) دریافتی واقعی و ردیف تقویم نقدی
 *   نیست، ولی در تسویه و مانده همان فاکتور شمرده می‌شود.
 * - سود خالص دوره = فروش دوره − خرج‌های دوره − هزینه خرید
 *   شناخته‌شده فاکتورهای دوره؛ خرج وصل به فاکتور دارای قیمت خرید
 *   در سود دوره دوباره کم نمی‌شود تا هزینه خرید دوبار نیاید.
 * - سود فاکتور بدون قیمت خرید = جمع کل − خرج وصل‌شده. با قیمت
 *   خرید روی همه یا بخشی از ردیف‌ها، سود کلی = جمع کل − هزینه
 *   خرید شناخته‌شده و خرج وصل‌شده دوباره کم نمی‌شود؛ سود واقعی
 *   ردیف‌های دارای قیمت خرید و کامل یا جزئی‌بودنش جدا داده می‌شود.
 * - سود مشتری و قالب همین قاعده را دارد: هزینه خرید شناخته‌شده
 *   جای خرج وصل به فاکتور یا قالب دارای قیمت خرید می‌نشیند و بقیه
 *   خرج‌های وصل‌شده یک بار شمرده می‌شوند.
 * - مانده مشتری = جمع فاکتورهای صادرشده − پرداخت‌های
 *   غیربستانکاری و بستانکاری قابل اعمال = اضافه‌پرداخت فاکتورهای
 *   صادرشده − بستانکاری اعمال‌شده، حداقل صفر.
 * - درصد سود بر حسب یک‌صدم درصد است و وقتی فروش صفر است null می‌شود.
 * - جمع و تفریق مبلغ‌ها اشباع می‌شود تا سرریز، سود را برعکس نشان ندهد.
 */
object FinanceCalculator {
    fun saturatingSum(values: Iterable<Long>): Long {
        var total = BigInteger.ZERO
        for (value in values) total += BigInteger.valueOf(value)
        return total.coerceIn(
            BigInteger.valueOf(Long.MIN_VALUE),
            BigInteger.valueOf(Long.MAX_VALUE),
        ).toLong()
    }

    fun saturatingSubtract(a: Long, b: Long): Long =
        (BigInteger.valueOf(a) - BigInteger.valueOf(b)).coerceIn(
            BigInteger.valueOf(Long.MIN_VALUE),
            BigInteger.valueOf(Long.MAX_VALUE),
        ).toLong()

    /** ضرب اشباع‌شده مبلغ در تعداد. */
    fun saturatingMultiply(amount: Long, quantity: Int): Long =
        (BigInteger.valueOf(amount) * BigInteger.valueOf(quantity.toLong()))
            .coerceIn(
                BigInteger.valueOf(Long.MIN_VALUE),
                BigInteger.valueOf(Long.MAX_VALUE),
            ).toLong()

    /** درصد سود بر حسب یک‌صدم درصد؛ فروش صفر یا منفی یعنی درصد تعریف‌نشده. */
    fun profitPercentBasisPoints(profit: Long, sales: Long): Long? {
        if (sales <= 0L) return null
        return (BigInteger.valueOf(profit) * BigInteger.valueOf(10_000) /
            BigInteger.valueOf(sales)).coerceIn(
            BigInteger.valueOf(Long.MIN_VALUE),
            BigInteger.valueOf(Long.MAX_VALUE),
        ).toLong()
    }

    /**
     * درصد تسویه طلب‌ها بر حسب یک‌صدم درصد: پرداختی همه فاکتورهای
     * صادرشده تقسیم بر جمع کل همان‌ها. جمع کل صفر یعنی هنوز فاکتور
     * صادرشده‌ای نیست و درصد تعریف‌نشده است (null و نمایش خط تیره)،
     * نه صفر و نه صد درصد گمراه‌کننده. پرداختی بیشتر از جمع کل به
     * صد درصد سقف می‌خورد و منفی صفر حساب می‌شود.
     */
    fun settlementPercentBasisPoints(paidToman: Long, totalToman: Long): Long? {
        if (totalToman <= 0L) return null
        val paid = paidToman.coerceIn(0L, totalToman)
        val basisPoints = (BigInteger.valueOf(paid) *
            BigInteger.valueOf(10_000) /
            BigInteger.valueOf(totalToman)).toLong()
        // تا وقتی مانده هست، نمایش یک‌رقم‌اعشاری نباید ۱۰۰٫۰٪ شود؛
        // سقف ۹۹۹۴ یک‌صدم درصد همان ۹۹٫۹٪ دیده می‌شود و ۱۰۰٫۰٪
        // فقط برای تسویه کامل می‌ماند.
        return if (paid < totalToman) {
            basisPoints.coerceAtMost(9_994L)
        } else {
            basisPoints
        }
    }

    /** نسبت حلقه تسویه بین صفر و یک؛ مبنای صفر حلقه خالی می‌دهد. */
    fun settlementFraction(paidToman: Long, totalToman: Long): Float {
        if (totalToman <= 0L || paidToman <= 0L) return 0f
        return (paidToman.toDouble() / totalToman.toDouble())
            .coerceIn(0.0, 1.0).toFloat()
    }

    /** نمایش درصد سود با یک رقم اعشار فارسی؛ تعریف‌نشده خط تیره است. */
    fun formatProfitPercent(basisPoints: Long?): String {
        if (basisPoints == null) return "—"
        val sign = if (basisPoints < 0) "-" else ""
        val abs = kotlin.math.abs(basisPoints)
        // گرد کردن به دهم درصد: 1234 یک‌صدم درصد یعنی ۱۲٫۳ درصد.
        val tenths = cappedPercentTenths(abs)
        val whole = tenths / 10
        val fraction = tenths % 10
        return "$sign$whole٫$fraction٪".toPersianDigits()
    }

    // ---------- تاریخ شمسی و بازه‌ها ----------

    fun millisToJalali(millis: Long, zone: ZoneId = ZoneId.systemDefault()): JalaliDate {
        val date = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
        return JalaliCalendar.fromGregorian(date.year, date.monthValue, date.dayOfMonth)
    }

    fun jalaliToMillis(date: JalaliDate, zone: ZoneId = ZoneId.systemDefault()): Long {
        val (year, month, day) = JalaliCalendar.toGregorian(date)
        return LocalDate.of(year, month, day).atStartOfDay(zone).toInstant().toEpochMilli()
    }

    fun startOfDayMillis(millis: Long, zone: ZoneId = ZoneId.systemDefault()): Long =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
            .atStartOfDay(zone).toInstant().toEpochMilli()

    internal fun plusDays(millis: Long, days: Long, zone: ZoneId): Long =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDate().plusDays(days)
            .atStartOfDay(zone).toInstant().toEpochMilli()

    /** بازه امروز، هفته (از شنبه) یا ماه شمسی جاری. */
    fun periodRange(
        period: FinancePeriod,
        now: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): FinancePeriodRange {
        val todayStart = startOfDayMillis(now, zone)
        return when (period) {
            FinancePeriod.TODAY -> FinancePeriodRange(
                label = "امروز",
                startMillis = todayStart,
                endMillis = plusDays(todayStart, 1, zone),
            )
            FinancePeriod.WEEK -> {
                val date = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
                // شنبه آغاز هفته فارسی است؛ DayOfWeek شنبه=۶.
                val daysSinceSaturday = (date.dayOfWeek.value - 6 + 7) % 7
                val start = plusDays(todayStart, -daysSinceSaturday.toLong(), zone)
                FinancePeriodRange(
                    label = "این هفته",
                    startMillis = start,
                    endMillis = plusDays(start, 7, zone),
                )
            }
            FinancePeriod.MONTH, FinancePeriod.CUSTOM -> {
                val jalali = millisToJalali(now, zone)
                monthRange(jalali.year, jalali.month, zone)
            }
        }
    }

    /** بازه یک ماه شمسی کامل. */
    fun monthRange(
        year: Int,
        month: Int,
        zone: ZoneId = ZoneId.systemDefault(),
    ): FinancePeriodRange {
        val start = jalaliToMillis(JalaliDate(year, month, 1), zone)
        val (nextYear, nextMonth) = JalaliCalendar.shiftMonth(year, month, 1)
        val end = jalaliToMillis(JalaliDate(nextYear, nextMonth, 1), zone)
        return FinancePeriodRange(
            label = "${JalaliDate(year, month, 1).monthName} $year".toPersianDigits(),
            startMillis = start,
            endMillis = end,
        )
    }

    /** بازه دلخواه از روز آغاز تا پایان روز پایان، هر دو شامل. */
    fun customRange(
        fromMillis: Long,
        toMillis: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): FinancePeriodRange {
        val start = startOfDayMillis(minOf(fromMillis, toMillis), zone)
        val endDay = startOfDayMillis(maxOf(fromMillis, toMillis), zone)
        return FinancePeriodRange(
            label = "بازه دلخواه",
            startMillis = start,
            endMillis = plusDays(endDay, 1, zone),
        )
    }

    fun monthKey(date: JalaliDate): String =
        "${date.year}-${date.month.toString().padStart(2, '0')}"

    // ---------- خلاصه و سودها ----------

    fun summary(data: FinanceData, range: FinancePeriodRange): FinanceSummary {
        val issued = data.invoices.filter { it.isIssuedSale }
        val issuedIds = issued.mapTo(HashSet()) { it.id }
        val periodIssued = issued.filter { it.issuedAt in range }
        val periodIssuedIds = periodIssued.mapTo(HashSet()) { it.id }
        val sales = saturatingSum(periodIssued.map { it.total })
        // دریافتی واقعی دوره؛ اعمال بستانکاری پول تازه نیست.
        val received = saturatingSum(
            data.payments
                .filter {
                    it.invoiceId in issuedIds && it.paidAt in range &&
                        it.countsAsReceived
                }
                .map { it.amount },
        )
        val periodExpenses = data.expenses.filter { it.expenseAt in range }
        val expenses = saturatingSum(periodExpenses.map { it.amount })
        val general = saturatingSum(
            periodExpenses.filter { it.isGeneral }.map { it.amount },
        )
        // هزینه خرید ردیف‌های فاکتورهای دوره در سود خالص می‌نشیند و
        // خرج وصل به فاکتور دارای قیمت خرید دوباره کم نمی‌شود؛ خرج
        // دوره برای نمایش همان جمع همه خرج‌هاست.
        val pricedInvoiceIds = data.items
            .filter { it.invoiceId in issuedIds && it.hasPurchaseUnitPrice }
            .mapTo(HashSet()) { it.invoiceId }
        val purchaseCost = saturatingSum(
            data.items
                .filter { it.invoiceId in periodIssuedIds }
                .mapNotNull { it.purchaseLineCost },
        )
        val purchaseLinkedExpenses = saturatingSum(
            periodExpenses
                .filter { it.invoiceId in pricedInvoiceIds }
                .map { it.amount },
        )
        val net = saturatingSubtract(
            saturatingSubtract(sales, expenses),
            saturatingSubtract(purchaseCost, purchaseLinkedExpenses),
        )
        val receivable = saturatingSum(issued.map { it.remaining })
        val issuedTotal = saturatingSum(issued.map { it.total.coerceAtLeast(0L) })
        val issuedPaid = saturatingSum(
            issued.map {
                it.paidAmount.coerceIn(0L, it.total.coerceAtLeast(0L))
            },
        )
        return FinanceSummary(
            sales = sales,
            received = received,
            expenses = expenses,
            generalExpenses = general,
            netProfit = net,
            receivable = receivable,
            issuedTotal = issuedTotal,
            issuedPaid = issuedPaid,
            profitPercentBasisPoints = profitPercentBasisPoints(net, sales),
            purchaseCost = purchaseCost,
            purchaseLinkedExpenses = purchaseLinkedExpenses,
        )
    }

    /**
     * مانده و بستانکاری همه مشتری‌های دارای فاکتور صادرشده، مشتق‌شده
     * از همان سندها و دفتر پرداخت. حذف یا ویرایش فاکتور و پرداخت
     * عدد را از نو می‌سازد.
     */
    fun customerCredits(data: FinanceData): List<FinanceCustomerCredit> {
        val issued = data.invoices.filter { it.isIssuedSale && it.customerId != null }
        return issued.groupBy { it.customerId!! }.map { (customerId, invoices) ->
            val invoiceIds = invoices.mapTo(HashSet()) { it.id }
            val payments = data.payments.filter { it.invoiceId in invoiceIds }
            val issuedTotal = saturatingSum(invoices.map { it.total })
            val nonCreditPaid = saturatingSum(
                payments.filter { it.countsAsReceived }.map { it.amount },
            )
            val creditApplied = saturatingSum(
                payments.filter { it.isCredit }.map { it.amount },
            )
            val overpaid = saturatingSum(invoices.map { it.overpaidAmount })
            FinanceCustomerCredit(
                customerId = customerId,
                issuedTotal = issuedTotal,
                nonCreditPaidAmount = nonCreditPaid,
                creditAppliedAmount = creditApplied,
                overpaidAmount = overpaid,
                availableCredit = maxOf(
                    0L,
                    saturatingSubtract(overpaid, creditApplied),
                ),
                balance = saturatingSubtract(issuedTotal, nonCreditPaid),
            )
        }.sortedBy { it.customerId }
    }

    /** مانده و بستانکاری یک مشتری؛ سند صادرشده ندارد یعنی خلاصه خالی. */
    fun customerCredit(data: FinanceData, customerId: Long): FinanceCustomerCredit =
        customerCredits(data).firstOrNull { it.customerId == customerId }
            ?: FinanceCustomerCredit(customerId = customerId)

    // ---------- مقایسه با دوره قبل و هدف ماهانه ----------

    /**
     * دوره قبل هم‌طول: دقیقاً به طول دوره انتخابی و بلافاصله قبل از
     * آغازش تمام می‌شود، پس نه هم‌پوشانی دارد نه فاصله. بازه خالی یا
     * وارونه دوره قبل خالی می‌دهد و محاسبه‌ها با سرریز اشباع می‌شوند.
     */
    fun previousRange(range: FinancePeriodRange): FinancePeriodRange {
        val duration = (BigInteger.valueOf(range.endMillis) -
            BigInteger.valueOf(range.startMillis))
            .coerceAtLeast(BigInteger.ZERO)
        val previousStart = (BigInteger.valueOf(range.startMillis) - duration)
            .coerceIn(
                BigInteger.valueOf(Long.MIN_VALUE),
                BigInteger.valueOf(Long.MAX_VALUE),
            ).toLong()
        return FinancePeriodRange(
            label = "دوره قبل",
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
    fun changePercent(current: Long, previous: Long): Double? {
        if (previous == 0L) {
            return if (current == 0L) 0.0 else null
        }
        val diff = BigInteger.valueOf(current) - BigInteger.valueOf(previous)
        val base = BigInteger.valueOf(previous).abs()
        return diff.toDouble() / base.toDouble() * 100.0
    }

    /** مقایسه چهار عدد اصلی دوره با دوره قبل هم‌طول. */
    fun periodComparison(
        data: FinanceData,
        range: FinancePeriodRange,
    ): FinancePeriodComparison {
        val current = summary(data, range)
        val previousRange = previousRange(range)
        val previous = summary(data, previousRange)
        return FinancePeriodComparison(
            previousRange = previousRange,
            previousSummary = previous,
            netProfitChangePercent =
                changePercent(current.netProfit, previous.netProfit),
            salesChangePercent = changePercent(current.sales, previous.sales),
            expensesChangePercent =
                changePercent(current.expenses, previous.expenses),
            receivedChangePercent =
                changePercent(current.received, previous.received),
        )
    }

    // ---------- نمایش دقیق گزارش: مقیاس محور و جمله پاسخ ----------

    /**
     * سقف گرد محور برای یک مقدار مثبت: کوچک‌ترین عدد از خانواده
     * ۱، ۲، ۲٫۵، ۵ و ۱۰ برابر توان ده که از مقدار کمتر نباشد؛ صفر یا
     * منفی سقف صفر می‌دهد. با BigInteger حساب می‌شود تا نزدیک سقف
     * Long سرریز نکند و نتیجه اشباع می‌شود.
     */
    fun niceAxisCeiling(valueToman: Long): Long {
        if (valueToman <= 0L) return 0L
        val value = BigInteger.valueOf(valueToman)
        var power = BigInteger.ONE
        while (power * BigInteger.TEN <= value) {
            power *= BigInteger.TEN
        }
        // گام‌های گرد در همان توان ده؛ ۲٫۵ با ضرب در ۵ و تقسیم بر ۲.
        val steps = listOf(
            power,
            power * BigInteger.TWO,
            power * BigInteger.valueOf(5) / BigInteger.TWO,
            power * BigInteger.valueOf(5),
            power * BigInteger.TEN,
        )
        val ceiling = steps.firstOrNull { it >= value } ?: steps.last()
        return ceiling.coerceAtMost(BigInteger.valueOf(Long.MAX_VALUE)).toLong()
    }

    /**
     * مقیاس محور نمودار ماهانه از بیشینه مثبت و منفی داده‌ها. هر طرف
     * حداکثر [divisions] خط راهنما دارد و گام هر دو طرف از سقف گرد
     * خودش می‌آید، ولی بلندی پیکسلی هر تومان در دو طرف یکی است چون
     * نمایش با همین دو سقف نسبت می‌بندد. داده همه‌صفر فقط خط صفر دارد.
     */
    fun chartAxisScale(
        maxPositiveToman: Long,
        maxNegativeToman: Long,
        divisions: Int = 4,
    ): ChartAxisScale {
        val safeDivisions = divisions.coerceIn(1, 8)
        val positiveCeiling = niceAxisCeiling(maxPositiveToman)
        val negativeCeiling = niceAxisCeiling(maxNegativeToman)
        val ticks = sortedSetOf<Long>(compareByDescending { it })
        ticks += 0L
        if (positiveCeiling > 0L) {
            for (step in 1..safeDivisions) {
                ticks += positiveCeiling * step / safeDivisions
            }
        }
        if (negativeCeiling > 0L) {
            for (step in 1..safeDivisions) {
                ticks += -(negativeCeiling * step / safeDivisions)
            }
        }
        return ChartAxisScale(
            maxPositiveToman = positiveCeiling,
            maxNegativeToman = negativeCeiling,
            tickValuesToman = ticks.toList(),
        )
    }

}
