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

/** بازه گزارش: از [startMillis] شامل تا [endMillis] ناشامل. */
data class FinancePeriodRange(
    val label: String,
    val startMillis: Long,
    val endMillis: Long,
) {
    operator fun contains(millis: Long): Boolean =
        millis in startMillis until endMillis
}

/** انتخاب بازه گزارش حساب کارگاه. */
enum class FinancePeriod(val label: String) {
    TODAY("امروز"),
    WEEK("این هفته"),
    MONTH("این ماه"),
    CUSTOM("بازه دلخواه"),
}

/** خلاصه دوره: فروش، دریافتی، خرج، سود خالص و مانده طلب. */
data class FinanceSummary(
    val sales: Long = 0,
    val received: Long = 0,
    val expenses: Long = 0,
    val generalExpenses: Long = 0,
    val netProfit: Long = 0,
    val receivable: Long = 0,
    /** جمع کل همه فاکتورهای صادرشده؛ مبنای حلقه درصد تسویه طلب‌ها. */
    val issuedTotal: Long = 0,
    /** پرداختی همه فاکتورهای صادرشده، سقف هر فاکتور جمع کل خودش. */
    val issuedPaid: Long = 0,
    val profitPercentBasisPoints: Long? = null,
    /**
     * هزینه خرید شناخته‌شده ردیف‌های فاکتورهای صادرشده دوره؛ در سود
     * خالص دوره به‌جای خرج وصل‌شده همان فاکتورها می‌نشیند تا هزینه
     * خرید دوبار شمرده نشود.
     */
    val purchaseCost: Long = 0,
    /** خرج‌های دوره وصل به فاکتور دارای قیمت خرید که در سود دوره دوباره نیامده‌اند. */
    val purchaseLinkedExpenses: Long = 0,
)

/**
 * مقایسه دوره انتخابی با دوره قبل هم‌طول که بلافاصله قبل از آن است.
 * درصد تغییر null یعنی مبنای دوره قبل صفر بوده و درصد معنا ندارد
 * (نمایشش خط تیره است)؛ هر دو صفر یعنی صفر درصد.
 */
data class FinancePeriodComparison(
    val previousRange: FinancePeriodRange,
    val previousSummary: FinanceSummary,
    val netProfitChangePercent: Double?,
    val salesChangePercent: Double?,
    val expensesChangePercent: Double?,
    val receivedChangePercent: Double?,
)

/**
 * پیشرفت هدف ماهانه؛ مبنا سود خالص ماه جاری شمسی است و هدف به تومان
 * ذخیره می‌شود. [goalToman] صفر یعنی هدف تنظیم نشده است.
 */
data class MonthlyGoalProgress(
    val goalToman: Long,
    val currentMonthNetProfitToman: Long,
    /** نسبت پیشرفت برای نوار، همیشه بین صفر و یک. */
    val fraction: Float,
    /** درصد واقعی پیشرفت؛ می‌تواند از ۱۰۰ بیشتر یا هنگام زیان منفی باشد. */
    val percent: Double,
    /** مبلغ مانده تا هدف، به تومان و هیچ‌وقت منفی نیست. */
    val remainingToman: Long,
) {
    val isSet: Boolean get() = goalToman > 0L
    val isReached: Boolean get() = isSet && remainingToman == 0L
}

/** مبنای هزینه‌ای که سود فاکتور با آن حساب شده است. */
enum class InvoiceProfitBasis {
    /** هیچ ردیفی قیمت خرید ندارد؛ سود = جمع کل − خرج وصل‌شده. */
    LINKED_EXPENSES,

    /** همه ردیف‌ها قیمت خرید دارند؛ سود = جمع کل − هزینه خرید. */
    PURCHASE_PRICES,

    /**
     * بخشی از ردیف‌ها قیمت خرید دارند؛ سود شناخته‌شده ردیف‌ها جدا
     * داده می‌شود و سود کلی با هزینه خرید شناخته‌شده حساب شده و
     * کامل نیست.
     */
    PARTIAL_PURCHASE_PRICES,
}

/**
 * سود یک فاکتور صادرشده. [expenses] خرج‌های وصل به همان فاکتور و
 * [purchaseCost] هزینه خرید شناخته‌شده ردیف‌هاست. وقتی ردیفی قیمت
 * خرید دارد خرج وصل‌شده در [profit] دوباره کم نمی‌شود، چون همان
 * هزینه خرید است که حالا روی ردیف ثبت شده؛ [purchaseItemProfit]
 * سود واقعی ردیف‌های دارای قیمت خرید است و [profitBasis] کامل یا
 * جزئی‌بودن آن را روشن می‌کند. [received] دریافتی واقعی
 * غیربستانکاری است و [remaining] بستانکاری اعمال‌شده را هم در
 * تسویه شمرده است.
 */
data class InvoiceProfit(
    val invoiceId: Long,
    val number: String,
    val customerName: String,
    val sales: Long,
    val expenses: Long,
    val profit: Long,
    val profitPercentBasisPoints: Long?,
    val received: Long,
    val remaining: Long,
    val issuedAt: Long,
    val purchaseCost: Long = 0,
    val purchaseItemProfit: Long? = null,
    val purchasePricedItemCount: Int = 0,
    val itemCount: Int = 0,
    val profitBasis: InvoiceProfitBasis = InvoiceProfitBasis.LINKED_EXPENSES,
) {
    val hasAnyPurchasePrice: Boolean get() = purchasePricedItemCount > 0
    val hasCompletePurchasePrices: Boolean
        get() = itemCount > 0 && purchasePricedItemCount == itemCount
}

/** سود مشتری از فاکتورهای صادرشده و خرج‌های وصل به او یا فاکتورهایش. */
data class CustomerProfit(
    val key: String,
    val label: String,
    val sales: Long,
    val expenses: Long,
    val profit: Long,
    val profitPercentBasisPoints: Long?,
    val received: Long,
    val invoiceCount: Int,
    /** هزینه خرید شناخته‌شده ردیف‌های فاکتورهای این مشتری. */
    val purchaseCost: Long = 0,
    /** سود واقعی ردیف‌های دارای قیمت خرید؛ هیچ ردیفی ندارد یعنی null. */
    val purchaseItemProfit: Long? = null,
    val purchasePricedItemCount: Int = 0,
    val itemCount: Int = 0,
) {
    val hasAnyPurchasePrice: Boolean get() = purchasePricedItemCount > 0
    val hasCompletePurchasePrices: Boolean
        get() = itemCount > 0 && purchasePricedItemCount == itemCount
}

/**
 * سود قالب؛ فروشش جمع ردیف‌های فاکتور وصل به قالب است و خرجش فقط
 * خرج مستقیم وصل به قالب، تا خرج یک فاکتور بین چند قالب دوبار شمرده نشود.
 */
data class TemplateProfit(
    val templateId: Long,
    val label: String,
    val sales: Long,
    val expenses: Long,
    val profit: Long,
    val profitPercentBasisPoints: Long?,
    /** هزینه خرید شناخته‌شده ردیف‌های وصل به این قالب. */
    val purchaseCost: Long = 0,
    /** سود واقعی ردیف‌های دارای قیمت خرید؛ هیچ ردیفی ندارد یعنی null. */
    val purchaseItemProfit: Long? = null,
    val purchasePricedItemCount: Int = 0,
    val itemCount: Int = 0,
) {
    val hasAnyPurchasePrice: Boolean get() = purchasePricedItemCount > 0
    val hasCompletePurchasePrices: Boolean
        get() = itemCount > 0 && purchasePricedItemCount == itemCount
}

/**
 * مانده و بستانکاری مشتق‌شده یک مشتری در گزارش حساب کارگاه؛ مانده
 * منفی یعنی بستانکاری و بستانکاری قابل اعمال حداقل صفر است.
 */
data class FinanceCustomerCredit(
    val customerId: Long,
    val issuedTotal: Long = 0,
    val nonCreditPaidAmount: Long = 0,
    val creditAppliedAmount: Long = 0,
    val overpaidAmount: Long = 0,
    val availableCredit: Long = 0,
    val balance: Long = 0,
)

/** سهم یک دسته از خرج دوره. */
data class CategoryShare(
    val categoryName: String,
    val amount: Long,
    val percentBasisPoints: Long?,
)

/** یک ماه نمودار فروش و خرج و سود. */
data class MonthlyFinancePoint(
    val label: String,
    val sales: Long,
    val expenses: Long,
    val profit: Long,
)

/**
 * مقیاس محور مبلغ نمودار ماهانه. سقف هر طرف خط صفر به عدد گرد بعدی
 * رسیده است و [tickValuesToman] از بالا به پایین مرتب است و صفر را
 * همیشه دارد؛ مقیاس هر دو طرف یکی است تا بلندی ستون‌ها گمراه نکند.
 */
data class ChartAxisScale(
    val maxPositiveToman: Long,
    val maxNegativeToman: Long,
    val tickValuesToman: List<Long>,
)

/**
 * جمله پاسخ روشن کارت KPI؛ فقط از عددهای همان خلاصه ساخته می‌شود و
 * [positive] جهت معنایی جمله است (null یعنی خنثی).
 */
data class ReportInsight(
    val text: String,
    val positive: Boolean?,
)

/** چک پیش‌رو؛ دریافتی از مشتری یا پرداختی خرج کارگاه. */
data class UpcomingCheck(
    val title: String,
    val amount: Long,
    val dueAt: Long,
    val isOutgoing: Boolean,
    val checkNumber: String?,
)

/** فاکتور صادرشده مانده‌دار. */
data class OutstandingInvoice(
    val invoiceId: Long,
    val number: String,
    val customerName: String,
    val remaining: Long,
    val dueAt: Long?,
)

/** خرج تکرارشونده و سررسید بعدی و وضعیت ثبت این ماهش. */
data class RecurringExpenseDue(
    val definition: Expense,
    val nextDueAt: Long,
    val createdThisMonth: Boolean,
    val overdueThisMonth: Boolean,
)

/** نوع ردیف تقویم مالی یک روز. */
enum class FinanceCalendarEntryKind {
    EXPENSE,
    RECEIVED,
    CHECK_INCOMING,
    CHECK_OUTGOING,
}

/**
 * یک ردیف تقویم مالی؛ مبلغ تومان و زمان همان رویداد است: خرج با تاریخ
 * خرج، دریافتی با تاریخ پرداخت دفتر و چک‌ها با سررسیدشان می‌آیند.
 */
data class FinanceCalendarEntry(
    val kind: FinanceCalendarEntryKind,
    val title: String,
    val amountToman: Long,
    val atMillis: Long,
    val expenseId: Long? = null,
    val invoiceId: Long? = null,
    val checkNumber: String? = null,
)

/** یک روز ماه شمسی در تقویم مالی با جمع هر نوع و ردیف‌های همان روز. */
data class FinanceCalendarDay(
    val date: JalaliDate,
    val startMillis: Long,
    val expenseTotalToman: Long,
    val receivedTotalToman: Long,
    val checkIncomingTotalToman: Long,
    val checkOutgoingTotalToman: Long,
    val entries: List<FinanceCalendarEntry>,
) {
    val hasActivity: Boolean
        get() = entries.isNotEmpty() || expenseTotalToman != 0L ||
            receivedTotalToman != 0L || checkIncomingTotalToman != 0L ||
            checkOutgoingTotalToman != 0L
}

/** نوع پرداخت پیش‌رو؛ چک دریافتی، چک پرداختی یا خرج تکرارشونده. */
enum class UpcomingPaymentKind {
    CHECK_INCOMING,
    CHECK_OUTGOING,
    RECURRING_EXPENSE,
}

/**
 * یک پرداخت یا دریافت پیش‌رو؛ [daysRemaining] روز تقویمی تا سررسید است
 * (امروز صفر و دیروز منفی) و برای خرج تکرارشونده،
 * [recurringCreatedThisMonth] می‌گوید نمونه این ماهش ثبت شده و سررسید
 * نشان‌داده‌شده مال ماه بعد است.
 */
data class UpcomingPayment(
    val kind: UpcomingPaymentKind,
    val title: String,
    val amountToman: Long,
    val dueAtMillis: Long,
    val daysRemaining: Int,
    val isOutgoing: Boolean,
    val checkNumber: String? = null,
    val recurringDefinitionId: Long? = null,
    val recurringCreatedThisMonth: Boolean = false,
) {
    val isOverdue: Boolean get() = daysRemaining < 0
}

/** یک گزینه چرخ انتخاب ماه شمسی، مثل «مهر ۱۴۰۵». */
data class JalaliMonthOption(
    val year: Int,
    val month: Int,
    val label: String,
)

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

    private fun plusDays(millis: Long, days: Long, zone: ZoneId): Long =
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

    /**
     * جمله پاسخ روشن خلاصه دوره. قاعده‌ها به ترتیب و فقط با عددهای
     * خود خلاصه‌اند تا ادعای گمراه‌کننده ساخته نشود:
     * زیان خالص، پوشش کل خرج با سود، بیشتر بودن مانده طلب از خرج،
     * نسبت سود به کل خرج، و حالت بدون فروش و خرج.
     */
    fun reportInsight(summary: FinanceSummary): ReportInsight = when {
        summary.sales == 0L && summary.expenses == 0L -> ReportInsight(
            text = "در این دوره فروش و خرجی ثبت نشده است؛ " +
                "با ثبت فاکتور و خرج، گزارش همین‌جا کامل می‌شود.",
            positive = null,
        )
        summary.netProfit < 0L -> ReportInsight(
            text = "این دوره زیان خالص دارد؛ کل خرج‌ها از فروش دوره " +
                "بیشتر شده‌اند و سود خالص منفی است.",
            positive = false,
        )
        summary.expenses > 0L && summary.netProfit >= summary.expenses ->
            ReportInsight(
                text = "سود خالص دوره، کل خرج‌های همین دوره را " +
                    "پوشش می‌دهد و از آن بیشتر است.",
                positive = true,
            )
        summary.expenses > 0L && summary.receivable > summary.expenses ->
            ReportInsight(
                text = "کل مانده طلب مشتری‌ها از کل خرج‌های این دوره " +
                    "بیشتر است؛ وصول آن‌ها خرج دوره را جبران می‌کند.",
                positive = true,
            )
        summary.expenses > 0L && summary.netProfit > 0L -> {
            val coverage = summary.netProfit.toDouble() /
                summary.expenses.toDouble() * 100.0
            ReportInsight(
                text = "سود خالص دوره معادل " +
                    "${formatGoalPercent(coverage)} کل خرج‌های " +
                    "همین دوره است.",
                positive = true,
            )
        }
        summary.netProfit == 0L && summary.sales > 0L -> ReportInsight(
            text = "فروش و کل خرج‌های این دوره برابرند و سود خالص " +
                "دوره صفر است.",
            positive = null,
        )
        else -> ReportInsight(
            text = "سود خالص دوره از فروش منهای کل خرج‌های دوره " +
                "حساب شده است.",
            positive = null,
        )
    }

    /**
     * پیشرفت هدف از روی سود خالص تحقق‌یافته؛ تقسیم بر صفر ندارد چون
     * هدف صفر یا منفی یعنی تنظیم‌نشده و درصد و نوارش صفر است.
     */
    fun goalProgress(goalToman: Long, achievedToman: Long): MonthlyGoalProgress {
        val goal = goalToman.coerceAtLeast(0L)
        if (goal == 0L) {
            return MonthlyGoalProgress(
                goalToman = 0L,
                currentMonthNetProfitToman = achievedToman,
                fraction = 0f,
                percent = 0.0,
                remainingToman = 0L,
            )
        }
        val ratio = achievedToman.toDouble() / goal.toDouble()
        return MonthlyGoalProgress(
            goalToman = goal,
            currentMonthNetProfitToman = achievedToman,
            fraction = ratio.coerceIn(0.0, 1.0).toFloat(),
            percent = ratio * 100.0,
            remainingToman =
                saturatingSubtract(goal, achievedToman).coerceAtLeast(0L),
        )
    }

    /** پیشرفت هدف ماهانه با مبنای سود خالص ماه جاری شمسی. */
    fun monthlyGoalProgress(
        data: FinanceData,
        goalToman: Long,
        now: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): MonthlyGoalProgress {
        val currentMonth = periodRange(FinancePeriod.MONTH, now, zone)
        val netProfit = summary(data, currentMonth).netProfit
        return goalProgress(goalToman, netProfit)
    }

    /** نمایش درصد پیشرفت هدف با یک رقم اعشار فارسی، مثل «۶۵٫۰٪». */
    fun formatGoalPercent(percent: Double): String {
        if (!percent.isFinite()) return "—"
        // منفیِ صفر بعد از گرد کردن «-۰٫۰٪» دیده نمی‌شود.
        val capped = cappedPercentForDisplay(percent)
        val safe = if (capped == 0.0) 0.0 else capped
        return "%.1f٪".format(java.util.Locale.ROOT, safe)
            .replace('.', '٫')
            .toPersianDigits()
    }

    /**
     * دریافتی واقعی یک فاکتور از دفتر پرداخت، بدون بستانکاری. اگر
     * برای سند هیچ ردیف دفتری در داده نیست (داده قدیمیِ پیش از
     * تطبیق دفتر) پرداخت‌شده روی خود سند مبناست تا دریافتی گم نشود.
     */
    private fun receivedForInvoice(
        data: FinanceData,
        invoice: FinanceInvoice,
    ): Long {
        val payments = data.payments.filter { it.invoiceId == invoice.id }
        if (payments.isEmpty()) return invoice.paidAmount
        return saturatingSum(
            payments.filter { it.countsAsReceived }.map { it.amount },
        )
    }

    fun invoiceProfits(data: FinanceData): List<InvoiceProfit> {
        val expensesByInvoice = data.expenses
            .filter { it.invoiceId != null }
            .groupBy { it.invoiceId!! }
        val itemsByInvoice = data.items.groupBy { it.invoiceId }
        return data.invoices.filter { it.isIssuedSale }.map { invoice ->
            val expenses = saturatingSum(
                expensesByInvoice[invoice.id].orEmpty().map { it.amount },
            )
            val items = itemsByInvoice[invoice.id].orEmpty()
            val pricedItems = items.filter { it.hasPurchaseUnitPrice }
            val purchaseCost = saturatingSum(
                pricedItems.mapNotNull { it.purchaseLineCost },
            )
            val purchaseItemProfit = if (pricedItems.isEmpty()) {
                null
            } else {
                saturatingSum(pricedItems.mapNotNull { it.lineProfit })
            }
            val basis = when {
                pricedItems.isEmpty() -> InvoiceProfitBasis.LINKED_EXPENSES
                pricedItems.size == items.size ->
                    InvoiceProfitBasis.PURCHASE_PRICES
                else -> InvoiceProfitBasis.PARTIAL_PURCHASE_PRICES
            }
            // با قیمت خرید، هزینه خرید روی ردیف‌ها ثبت شده و خرج
            // وصل‌شده همان هزینه است؛ دوباره کم نمی‌شود. بدون قیمت
            // خرید، قاعده قبلی جمع کل منهای خرج وصل‌شده می‌ماند.
            val profit = if (pricedItems.isEmpty()) {
                saturatingSubtract(invoice.total, expenses)
            } else {
                saturatingSubtract(invoice.total, purchaseCost)
            }
            InvoiceProfit(
                invoiceId = invoice.id,
                number = invoice.number,
                customerName = invoice.customerName?.takeIf { it.isNotBlank() }
                    ?: "بدون مشتری",
                sales = invoice.total,
                expenses = expenses,
                profit = profit,
                profitPercentBasisPoints =
                    profitPercentBasisPoints(profit, invoice.total),
                received = receivedForInvoice(data, invoice),
                remaining = invoice.remaining,
                issuedAt = invoice.issuedAt,
                purchaseCost = purchaseCost,
                purchaseItemProfit = purchaseItemProfit,
                purchasePricedItemCount = pricedItems.size,
                itemCount = items.size,
                profitBasis = basis,
            )
        }.sortedWith(
            compareByDescending<InvoiceProfit> { it.profit }
                .thenByDescending { it.issuedAt },
        )
    }

    /** سود یک فاکتور برای جزئیات خودش؛ پیش‌فاکتور و لغوشده null است. */
    fun invoiceProfit(data: FinanceData, invoiceId: Long): InvoiceProfit? =
        invoiceProfits(data).firstOrNull { it.invoiceId == invoiceId }

    fun customerProfits(data: FinanceData): List<CustomerProfit> {
        val issued = data.invoices.filter { it.isIssuedSale }
        val invoiceCustomer = issued.associate { it.id to it.customerId }
        val groups = issued.groupBy { invoice ->
            invoice.customerId?.let { "id:$it" }
                ?: "name:${invoice.customerName?.trim().orEmpty()}"
        }
        val itemsByInvoice = data.items.groupBy { it.invoiceId }
        return groups.map { (key, invoices) ->
            val customerId = invoices.first().customerId
            val invoiceIds = invoices.mapTo(HashSet()) { it.id }
            // خرج وصل به مشتری یا فاکتورهایش فقط یک بار شمرده می‌شود.
            val linkedExpenses = data.expenses.filter { expense ->
                (customerId != null && expense.customerId == customerId) ||
                    expense.invoiceId in invoiceIds ||
                    (customerId == null &&
                        expense.invoiceId != null &&
                        invoiceCustomer[expense.invoiceId] == null &&
                        expense.invoiceId in invoiceIds)
            }
            val expenses = saturatingSum(linkedExpenses.map { it.amount })
            val items = invoices.flatMap { itemsByInvoice[it.id].orEmpty() }
            val pricedItems = items.filter { it.hasPurchaseUnitPrice }
            val pricedInvoiceIds = pricedItems.mapTo(HashSet()) { it.invoiceId }
            val purchaseCost = saturatingSum(
                pricedItems.mapNotNull { it.purchaseLineCost },
            )
            val purchaseItemProfit = if (pricedItems.isEmpty()) {
                null
            } else {
                saturatingSum(pricedItems.mapNotNull { it.lineProfit })
            }
            // خرج وصل به فاکتور دارای قیمت خرید در سود مشتری دوباره
            // کم نمی‌شود؛ خرج مشتری و خرج فاکتور بدون قیمت خرید
            // همان یک بار می‌آید و هزینه خرید شناخته‌شده جایش را
            // برای فاکتورهای قیمت‌دار می‌گیرد.
            val expensesInProfit = saturatingSum(
                linkedExpenses
                    .filter { it.invoiceId !in pricedInvoiceIds }
                    .map { it.amount },
            )
            val sales = saturatingSum(invoices.map { it.total })
            val profit = saturatingSubtract(
                saturatingSubtract(sales, expensesInProfit),
                purchaseCost,
            )
            CustomerProfit(
                key = key,
                label = invoices.first().customerName?.takeIf { it.isNotBlank() }
                    ?: "بدون مشتری",
                sales = sales,
                expenses = expenses,
                profit = profit,
                profitPercentBasisPoints = profitPercentBasisPoints(profit, sales),
                received = saturatingSum(
                    invoices.map { receivedForInvoice(data, it) },
                ),
                invoiceCount = invoices.size,
                purchaseCost = purchaseCost,
                purchaseItemProfit = purchaseItemProfit,
                purchasePricedItemCount = pricedItems.size,
                itemCount = items.size,
            )
        }.sortedByDescending { it.profit }
    }

    fun templateProfits(data: FinanceData): List<TemplateProfit> {
        val issuedIds = data.invoices.filter { it.isIssuedSale }
            .mapTo(HashSet()) { it.id }
        val itemsByTemplate = data.items
            .filter { it.templateId != null && it.invoiceId in issuedIds }
            .groupBy { it.templateId!! }
        val expensesByTemplate = data.expenses
            .filter { it.templateId != null }
            .groupBy { it.templateId!! }
        val templateIds = itemsByTemplate.keys + expensesByTemplate.keys
        val labels = data.templateOptions.associate { it.id to it.label }
        return templateIds.map { templateId ->
            val items = itemsByTemplate[templateId].orEmpty()
            val sales = saturatingSum(items.map { it.lineTotal })
            val expenses = saturatingSum(
                expensesByTemplate[templateId].orEmpty().map { it.amount },
            )
            val pricedItems = items.filter { it.hasPurchaseUnitPrice }
            val purchaseCost = saturatingSum(
                pricedItems.mapNotNull { it.purchaseLineCost },
            )
            val purchaseItemProfit = if (pricedItems.isEmpty()) {
                null
            } else {
                saturatingSum(pricedItems.mapNotNull { it.lineProfit })
            }
            // با قیمت خرید روی ردیف‌های قالب، خرج مستقیم قالب همان
            // هزینه خرید است و در سود قالب دوباره کم نمی‌شود.
            val profit = if (pricedItems.isEmpty()) {
                saturatingSubtract(sales, expenses)
            } else {
                saturatingSubtract(sales, purchaseCost)
            }
            TemplateProfit(
                templateId = templateId,
                label = labels[templateId]
                    ?: expensesByTemplate[templateId]?.firstOrNull()?.templateName
                    ?: "قالب برش حذف‌شده",
                sales = sales,
                expenses = expenses,
                profit = profit,
                profitPercentBasisPoints = profitPercentBasisPoints(profit, sales),
                purchaseCost = purchaseCost,
                purchaseItemProfit = purchaseItemProfit,
                purchasePricedItemCount = pricedItems.size,
                itemCount = items.size,
            )
        }.sortedByDescending { it.profit }
    }

    fun categoryShares(
        data: FinanceData,
        range: FinancePeriodRange,
    ): List<CategoryShare> {
        val periodExpenses = data.expenses.filter { it.expenseAt in range }
        val total = saturatingSum(periodExpenses.map { it.amount })
        return periodExpenses.groupBy { it.categoryName }
            .map { (name, expenses) ->
                val amount = saturatingSum(expenses.map { it.amount })
                CategoryShare(
                    categoryName = name,
                    amount = amount,
                    percentBasisPoints = profitPercentBasisPoints(amount, total),
                )
            }
            .sortedByDescending { it.amount }
    }

    /** نمودار چند ماه شمسی اخیر تا ماه جاری، از قدیمی به تازه. */
    fun monthlyPoints(
        data: FinanceData,
        now: Long,
        months: Int = 6,
        zone: ZoneId = ZoneId.systemDefault(),
    ): List<MonthlyFinancePoint> {
        val current = millisToJalali(now, zone)
        return (months - 1 downTo 0).mapIndexed { index, back ->
            val (year, month) = JalaliCalendar.shiftMonth(
                current.year,
                current.month,
                -back,
            )
            val range = monthRange(year, month, zone)
            val summary = summary(data, range)
            MonthlyFinancePoint(
                // سال روی ماه اول نمودار و هر فروردین می‌آید تا وقتی
                // نمودار از مرز سال رد می‌شود، ماه‌ها بی‌سال نمانند.
                label = if (index == 0 || month == 1) {
                    "${JalaliDate(year, month, 1).monthName} $year"
                        .toPersianDigits()
                } else {
                    JalaliDate(year, month, 1).monthName
                },
                sales = summary.sales,
                expenses = summary.expenses,
                profit = summary.netProfit,
            )
        }
    }

    // ---------- پیش‌روها ----------

    /**
     * چک‌های سررسیدگذشته و نزدیک: چک دریافتی دفتر پرداخت فاکتور
     * صادرشده و چک پرداختی خرج‌ها، تا [withinDays] روز آینده.
     */
    fun upcomingChecks(
        data: FinanceData,
        now: Long,
        withinDays: Int = 30,
        zone: ZoneId = ZoneId.systemDefault(),
    ): List<UpcomingCheck> {
        val todayStart = startOfDayMillis(now, zone)
        val horizon = plusDays(todayStart, withinDays.toLong() + 1, zone)
        val issuedById = data.invoices.filter { it.isIssuedSale }
            .associateBy { it.id }
        val incoming = data.payments
            .filter {
                it.type == "check" && it.checkDueAt != null &&
                    it.invoiceId in issuedById && it.checkDueAt < horizon
            }
            .map { payment ->
                val invoice = issuedById.getValue(payment.invoiceId)
                UpcomingCheck(
                    title = "چک دریافتی فاکتور ${invoice.number.toPersianDigits()}",
                    amount = payment.amount,
                    dueAt = payment.checkDueAt!!,
                    isOutgoing = false,
                    checkNumber = payment.checkNumber,
                )
            }
        val outgoing = data.expenses
            .filter {
                it.paymentType == ExpensePaymentType.CHECK &&
                    it.checkDueAt != null && it.checkDueAt < horizon
            }
            .map { expense ->
                UpcomingCheck(
                    title = "چک پرداختی خرج «${expense.title}»",
                    amount = expense.amount,
                    dueAt = expense.checkDueAt!!,
                    isOutgoing = true,
                    checkNumber = expense.checkNumber,
                )
            }
        return (incoming + outgoing).sortedBy { it.dueAt }
    }

    fun outstandingInvoices(data: FinanceData): List<OutstandingInvoice> =
        data.invoices
            .filter { it.isIssuedSale && it.remaining > 0 }
            .map { invoice ->
                OutstandingInvoice(
                    invoiceId = invoice.id,
                    number = invoice.number,
                    customerName = invoice.customerName?.takeIf { it.isNotBlank() }
                        ?: "بدون مشتری",
                    remaining = invoice.remaining,
                    dueAt = invoice.dueAt,
                )
            }
            .sortedWith(
                compareBy<OutstandingInvoice> { it.dueAt ?: Long.MAX_VALUE }
                    .thenByDescending { it.remaining },
            )

    // ---------- خرج تکرارشونده ----------

    /**
     * وضعیت خرج‌های تکرارشونده: اگر خرج این ماه ساخته نشده باشد سررسید
     * همین ماه است (حتی اگر گذشته باشد) وگرنه سررسید ماه بعد.
     */
    fun recurringDues(
        data: FinanceData,
        now: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): List<RecurringExpenseDue> {
        val today = millisToJalali(now, zone)
        val todayStart = startOfDayMillis(now, zone)
        val currentKey = monthKey(today)
        return data.expenses.filter { it.isRecurring && it.recurringSourceId == null }.map { definition ->
            val day = (definition.recurringDay ?: today.day).coerceIn(1, 31)
            val createdThisMonth =
                monthKey(millisToJalali(definition.expenseAt, zone)) == currentKey ||
                    data.expenses.any {
                        it.recurringSourceId == definition.id &&
                            it.recurringMonthKey == currentKey
                    }
            val dueThisMonth = jalaliToMillis(
                JalaliDate(
                    today.year,
                    today.month,
                    minOf(day, JalaliCalendar.daysInMonth(today.year, today.month)),
                ),
                zone,
            )
            val nextDueAt = if (createdThisMonth) {
                val (year, month) = JalaliCalendar.shiftMonth(today.year, today.month, 1)
                jalaliToMillis(
                    JalaliDate(
                        year,
                        month,
                        minOf(day, JalaliCalendar.daysInMonth(year, month)),
                    ),
                    zone,
                )
            } else {
                dueThisMonth
            }
            RecurringExpenseDue(
                definition = definition,
                nextDueAt = nextDueAt,
                createdThisMonth = createdThisMonth,
                overdueThisMonth = !createdThisMonth && dueThisMonth < todayStart,
            )
        }.sortedBy { it.nextDueAt }
    }

    /**
     * نمونه خرج این ماه از روی تعریف تکرارشونده؛ اگر این ماه قبلاً ساخته
     * شده باشد null است و ایندکس یکتای دیتابیس هم جلوی تکراری را می‌گیرد.
     * عکس رسید و شماره چک کپی نمی‌شود؛ چک تازه شماره خودش را می‌خواهد و
     * بعد از ساخت در فرم ویرایش ثبت می‌شود.
     */
    fun recurringInstanceForCurrentMonth(
        data: FinanceData,
        definition: Expense,
        now: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): Expense? {
        if (!definition.isRecurring) return null
        val due = recurringDues(data, now, zone)
            .firstOrNull { it.definition.id == definition.id } ?: return null
        if (due.createdThisMonth) return null
        val today = millisToJalali(now, zone)
        return definition.copy(
            id = 0,
            expenseAt = due.nextDueAt,
            checkNumber = null,
            checkDueAt = if (definition.paymentType == ExpensePaymentType.CHECK) {
                due.nextDueAt
            } else {
                null
            },
            receiptPhotoPath = null,
            isRecurring = false,
            recurringDay = null,
            recurringSourceId = definition.id,
            recurringMonthKey = monthKey(today),
            createdAt = now,
            updatedAt = now,
        )
    }

    // ---------- تقویم مالی، پرداخت پیش‌رو و چرخ ماه ----------

    /**
     * روز تقویمی مانده تا سررسید نسبت به امروزِ [now] در همان منطقه
     * زمانی؛ سررسید امروز صفر، فردا یک و دیروز منفی یک است و ساعت
     * سررسید و لحظه اکنون در آن اثر ندارد.
     */
    fun daysRemaining(
        dueAtMillis: Long,
        now: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): Int {
        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        val dueDay = Instant.ofEpochMilli(dueAtMillis).atZone(zone).toLocalDate()
        return ChronoUnit.DAYS.between(today, dueDay)
            .coerceIn(Int.MIN_VALUE.toLong(), Int.MAX_VALUE.toLong())
            .toInt()
    }

    /**
     * تقویم مالی یک ماه شمسی کامل، روزبه‌روز از یکم تا آخرین روز ماه
     * (اسفند سال کبیسه ۳۰ روزه است). خرج با تاریخ خرج و دریافتی دفتر
     * پرداخت فقط فاکتور صادرشده با تاریخ پرداخت می‌آید؛ سررسید چک
     * دریافتی همان پرداخت‌ها و چک پرداختی خرج‌ها ردیف جدا دارد، پس یک
     * خرج چکی هم روز خرج و هم روز سررسیدش دیده می‌شود و جمع هر نوع
     * جدا و اشباع است. پیش‌فاکتور، پیش‌نویس و لغوشده هیچ ردیفی ندارند.
     */
    fun calendarMonth(
        data: FinanceData,
        year: Int,
        month: Int,
        zone: ZoneId = ZoneId.systemDefault(),
    ): List<FinanceCalendarDay> {
        val daysInMonth = JalaliCalendar.daysInMonth(year, month)
        val range = monthRange(year, month, zone)
        val issuedById = data.invoices.filter { it.isIssuedSale }
            .associateBy { it.id }
        val entries = mutableListOf<FinanceCalendarEntry>()
        for (expense in data.expenses) {
            val title = expense.title.trim().ifBlank { "بدون عنوان" }
            if (expense.expenseAt in range) {
                entries += FinanceCalendarEntry(
                    kind = FinanceCalendarEntryKind.EXPENSE,
                    title = "خرج «$title»",
                    amountToman = expense.amount,
                    atMillis = expense.expenseAt,
                    expenseId = expense.id.takeIf { it > 0L },
                )
            }
            val checkDueAt = expense.checkDueAt
            if (expense.paymentType == ExpensePaymentType.CHECK &&
                checkDueAt != null && checkDueAt in range
            ) {
                val checkNumber = expense.checkNumber
                    ?.trim()?.takeIf { it.isNotEmpty() }
                entries += FinanceCalendarEntry(
                    kind = FinanceCalendarEntryKind.CHECK_OUTGOING,
                    title = "چک پرداختی خرج «$title»" +
                        (checkNumber?.let {
                            " شماره ${it.toPersianDigits()}"
                        } ?: ""),
                    amountToman = expense.amount,
                    atMillis = checkDueAt,
                    expenseId = expense.id.takeIf { it > 0L },
                    checkNumber = checkNumber,
                )
            }
        }
        for (payment in data.payments) {
            val invoice = issuedById[payment.invoiceId] ?: continue
            val checkNumber = payment.checkNumber
                ?.trim()?.takeIf { it.isNotEmpty() }
            // اعمال بستانکاری ردیف دریافتی تقویم نقدی نیست.
            if (payment.countsAsReceived && payment.paidAt in range) {
                val customer = invoice.customerName
                    ?.trim()?.takeIf { it.isNotEmpty() }
                entries += FinanceCalendarEntry(
                    kind = FinanceCalendarEntryKind.RECEIVED,
                    title = "دریافتی فاکتور " +
                        invoice.number.toPersianDigits() +
                        (customer?.let { " — $it" } ?: ""),
                    amountToman = payment.amount,
                    atMillis = payment.paidAt,
                    invoiceId = invoice.id,
                    checkNumber = if (payment.type == "check") {
                        checkNumber
                    } else {
                        null
                    },
                )
            }
            val checkDueAt = payment.checkDueAt
            if (payment.type == "check" && checkDueAt != null &&
                checkDueAt in range
            ) {
                entries += FinanceCalendarEntry(
                    kind = FinanceCalendarEntryKind.CHECK_INCOMING,
                    title = "چک دریافتی فاکتور " +
                        invoice.number.toPersianDigits() +
                        (checkNumber?.let {
                            " شماره ${it.toPersianDigits()}"
                        } ?: ""),
                    amountToman = payment.amount,
                    atMillis = checkDueAt,
                    invoiceId = invoice.id,
                    checkNumber = checkNumber,
                )
            }
        }
        val entriesByDay = entries.groupBy {
            millisToJalali(it.atMillis, zone).day
        }
        return (1..daysInMonth).map { day ->
            val date = JalaliDate(year, month, day)
            val dayEntries = entriesByDay[day].orEmpty().sortedWith(
                compareBy<FinanceCalendarEntry> { it.atMillis }
                    .thenBy { it.kind.ordinal }
                    .thenBy { it.title },
            )
            fun totalOf(kind: FinanceCalendarEntryKind): Long =
                saturatingSum(
                    dayEntries.filter { it.kind == kind }
                        .map { it.amountToman },
                )
            FinanceCalendarDay(
                date = date,
                startMillis = jalaliToMillis(date, zone),
                expenseTotalToman = totalOf(FinanceCalendarEntryKind.EXPENSE),
                receivedTotalToman = totalOf(FinanceCalendarEntryKind.RECEIVED),
                checkIncomingTotalToman =
                    totalOf(FinanceCalendarEntryKind.CHECK_INCOMING),
                checkOutgoingTotalToman =
                    totalOf(FinanceCalendarEntryKind.CHECK_OUTGOING),
                entries = dayEntries,
            )
        }
    }

    /**
     * چک‌ها و خرج‌های تکرارشونده پیش‌رو در یک فهرست مرتب بر اساس
     * سررسید. عقب‌افتاده‌ها همیشه می‌آیند و بقیه فقط تا [withinDays]
     * روز آینده، تا کارت شلوغ نشود؛ خرج تکرارشونده ثبت‌شده این ماه
     * هم اگر سررسید ماه بعدش در همین افق باشد با پرچم
     * [UpcomingPayment.recurringCreatedThisMonth] می‌آید.
     */
    fun upcomingPayments(
        data: FinanceData,
        now: Long,
        withinDays: Int = 30,
        zone: ZoneId = ZoneId.systemDefault(),
    ): List<UpcomingPayment> {
        val horizonDays = withinDays.coerceAtLeast(0)
        val checks = upcomingChecks(data, now, horizonDays, zone)
            .map { check ->
                UpcomingPayment(
                    kind = if (check.isOutgoing) {
                        UpcomingPaymentKind.CHECK_OUTGOING
                    } else {
                        UpcomingPaymentKind.CHECK_INCOMING
                    },
                    title = check.title,
                    amountToman = check.amount,
                    dueAtMillis = check.dueAt,
                    daysRemaining = daysRemaining(check.dueAt, now, zone),
                    isOutgoing = check.isOutgoing,
                    checkNumber = check.checkNumber
                        ?.trim()?.takeIf { it.isNotEmpty() },
                )
            }
        val recurring = recurringDues(data, now, zone)
            .map { due ->
                UpcomingPayment(
                    kind = UpcomingPaymentKind.RECURRING_EXPENSE,
                    title = "خرج تکرارشونده «" +
                        due.definition.title.trim()
                            .ifBlank { "بدون عنوان" } + "»",
                    amountToman = due.definition.amount,
                    dueAtMillis = due.nextDueAt,
                    daysRemaining = daysRemaining(due.nextDueAt, now, zone),
                    isOutgoing = true,
                    recurringDefinitionId =
                        due.definition.id.takeIf { it > 0L },
                    recurringCreatedThisMonth = due.createdThisMonth,
                )
            }
            .filter { it.daysRemaining <= horizonDays }
        return (checks + recurring).sortedWith(
            compareBy<UpcomingPayment> { it.dueAtMillis }
                .thenBy { it.kind.ordinal }
                .thenBy { it.title },
        )
    }

    /**
     * دسته‌های پیشنهادی فرم خرج: اول حداکثر چهار دسته پرتکرار (بر اساس
     * تعداد خرج و در تساوی تازه‌ترین استفاده)، بعد دسته‌های اخیر یکتا
     * تا سقف [limit] و اگر هنوز جا بود اولین دسته‌های موجود. فقط نام
     * موجود در [categoryNames] می‌آید؛ نام خالی، حذف‌شده و تکراری
     * نیست و بدون خرج، اولین دسته‌های موجود برمی‌گردد.
     */
    fun frequentExpenseCategories(
        expenses: List<Expense>,
        categoryNames: List<String>,
        limit: Int = 6,
    ): List<String> {
        val safeLimit = limit.coerceAtLeast(0)
        if (safeLimit == 0) return emptyList()
        val validNames = categoryNames
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
        val validSet = validNames.toHashSet()
        val usable = expenses.filter { it.categoryName.trim() in validSet }
        val selected = mutableListOf<String>()
        usable
            .groupBy { it.categoryName.trim() }
            .map { (name, categoryExpenses) ->
                Triple(
                    name,
                    categoryExpenses.size,
                    categoryExpenses.maxOf { it.expenseAt },
                )
            }
            .sortedWith(
                compareByDescending<Triple<String, Int, Long>> { it.second }
                    .thenByDescending { it.third }
                    .thenBy { validNames.indexOf(it.first) },
            )
            .take(minOf(4, safeLimit))
            .forEach { selected += it.first }
        val recent = usable.sortedWith(
            compareByDescending<Expense> { it.expenseAt }
                .thenByDescending { it.id },
        )
        for (expense in recent) {
            if (selected.size >= safeLimit) break
            val name = expense.categoryName.trim()
            if (name !in selected) selected += name
        }
        for (name in validNames) {
            if (selected.size >= safeLimit) break
            if (name !in selected) selected += name
        }
        return selected
    }

    /**
     * گزینه‌های چرخ انتخاب ماه: [radius] ماه قبل و بعد از ماه مرکزی،
     * مرتب از قدیمی به تازه و با برچسب فارسی مثل «مهر ۱۴۰۵»؛ عبور از
     * مرز سال خودکار است.
     */
    fun monthWheelOptions(
        centerYear: Int,
        centerMonth: Int,
        radius: Int = 24,
    ): List<JalaliMonthOption> {
        val safeRadius = radius.coerceAtLeast(0)
        return (-safeRadius..safeRadius).map { offset ->
            val (year, month) =
                JalaliCalendar.shiftMonth(centerYear, centerMonth, offset)
            JalaliMonthOption(
                year = year,
                month = month,
                label = "${JalaliDate(year, month, 1).monthName} $year"
                    .toPersianDigits(),
            )
        }
    }

    /** جای یک ماه در گزینه‌های چرخ؛ نبودنش منفی یک است. */
    fun monthWheelIndex(
        options: List<JalaliMonthOption>,
        year: Int,
        month: Int,
    ): Int {
        val (normalizedYear, normalizedMonth) =
            JalaliCalendar.shiftMonth(year, month, 0)
        return options.indexOfFirst {
            it.year == normalizedYear && it.month == normalizedMonth
        }
    }

    /**
     * گزینه‌های چرخ ماه برای ماه انتخاب‌شده: معمولاً دور ماه جاری،
     * ولی اگر کاربر با دکمه‌های ماه قبل و بعد از بازه [radius] ماهه
     * دور ماه جاری بیرون رفته باشد، چرخ دور همان ماه انتخاب‌شده
     * ساخته می‌شود تا ماه انتخابی همیشه در گزینه‌ها باشد و برچسب و
     * جای انتخاب اشتباه نشود.
     */
    fun monthWheelOptionsForSelection(
        todayYear: Int,
        todayMonth: Int,
        selectedYear: Int,
        selectedMonth: Int,
        radius: Int = 36,
    ): List<JalaliMonthOption> {
        val safeRadius = radius.coerceAtLeast(0)
        val (normalizedYear, normalizedMonth) =
            JalaliCalendar.shiftMonth(selectedYear, selectedMonth, 0)
        val distance = (normalizedYear - todayYear) * 12 +
            (normalizedMonth - todayMonth)
        return if (distance in -safeRadius..safeRadius) {
            monthWheelOptions(todayYear, todayMonth, safeRadius)
        } else {
            monthWheelOptions(normalizedYear, normalizedMonth, safeRadius)
        }
    }

    // ---------- گزارش متنی ----------

    /** متن تاریخ شمسی یک روز، مثل «۱ دی ۱۴۰۵». */
    private fun jalaliDayText(millis: Long, zone: ZoneId): String {
        val date = millisToJalali(millis, zone)
        return "${date.day} ${date.monthName} ${date.year}".toPersianDigits()
    }

    /**
     * گزارش متنی فارسی دوره برای اشتراک‌گذاری؛ سربرگ بازه دقیق شمسی را
     * دارد و هر برچسب دامنه‌اش را می‌گوید (دوره یا همه دوره‌ها) و هر
     * درصد مبنایش را، تا گزارش بیرون برنامه هم گمراه نکند.
     */
    fun reportText(
        data: FinanceData,
        range: FinancePeriodRange,
        unit: CurrencyUnit,
        zone: ZoneId = ZoneId.systemDefault(),
    ): String {
        val summary = summary(data, range)
        val shares = categoryShares(data, range)
        val builder = StringBuilder()
        builder.appendLine("گزارش حساب کارگاه — ${range.label}")
        builder.appendLine(
            "از ${jalaliDayText(range.startMillis, zone)} تا " +
                jalaliDayText(plusDays(range.endMillis, -1, zone), zone),
        )
        builder.appendLine(
            "فروش فاکتورهای صادرشده در دوره: " +
                summary.sales.toMoneyText(unit),
        )
        builder.appendLine(
            "دریافتی ثبت‌شده در دوره: ${summary.received.toMoneyText(unit)}",
        )
        builder.appendLine("کل خرج‌ها در دوره: ${summary.expenses.toMoneyText(unit)}")
        builder.appendLine(
            "از کل خرج‌ها، خرج عمومی کارگاه: " +
                summary.generalExpenses.toMoneyText(unit),
        )
        val netLabel = if (summary.netProfit < 0) {
            "زیان خالص دوره"
        } else {
            "سود خالص دوره"
        }
        val netAmount = if (summary.netProfit < 0) {
            saturatingSubtract(0L, summary.netProfit)
        } else {
            summary.netProfit
        }
        builder.appendLine(
            "$netLabel: ${netAmount.toMoneyText(unit)}" +
                " (درصد سود خالص از فروش: " +
                "${formatProfitPercent(summary.profitPercentBasisPoints)})",
        )
        builder.appendLine(
            "کل مانده طلب مشتری‌ها (همه فاکتورهای صادرشده): " +
                summary.receivable.toMoneyText(unit),
        )
        if (shares.isNotEmpty()) {
            builder.appendLine()
            builder.appendLine("سهم دسته‌های خرج از کل خرج‌های دوره:")
            shares.forEach { share ->
                builder.appendLine(
                    "• ${share.categoryName}: " +
                        "${share.amount.toMoneyText(unit)}" +
                        " (درصد از کل خرج‌ها: " +
                        "${formatProfitPercent(share.percentBasisPoints)})",
                )
            }
        }
        val topInvoices = invoiceProfits(data).take(5)
        if (topInvoices.isNotEmpty()) {
            builder.appendLine()
            builder.appendLine(
                "پرسودترین فاکتورها در همه دوره‌ها (سود ناخالص):",
            )
            topInvoices.forEach { profit ->
                builder.appendLine(
                    "• فاکتور ${profit.number.toPersianDigits()} " +
                        "(${profit.customerName}): سود ناخالص " +
                        "${profit.profit.toMoneyText(unit)}" +
                        " (درصد سود از فروش: " +
                        "${formatProfitPercent(profit.profitPercentBasisPoints)})",
                )
            }
        }
        builder.appendLine()
        builder.appendLine(
            "فروش و سود فقط از فاکتورهای صادرشده حساب می‌شود؛ " +
                "پیش‌فاکتور، پیش‌نویس و فاکتور لغوشده در آن نیست. " +
                "دریافتی دوره از دفتر پرداخت است و در سود حساب نمی‌شود.",
        )
        return builder.toString().trim()
    }
}

/** اعتبارسنجی خرج؛ خطا کنار همان فیلد برمی‌گردد. */
object ExpenseValidator {

    fun validate(expense: Expense): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (expense.title.isBlank()) {
            errors["title"] = "عنوان خرج را وارد کن."
        }
        if (expense.amount <= 0L) {
            errors["amount"] = "مبلغ خرج باید عدد صحیح و بیشتر از صفر باشد."
        }
        if (expense.categoryName.isBlank()) {
            errors["category"] = "دسته خرج را انتخاب کن."
        }
        if (normalizeExpenseCategoryName(expense.categoryName) ==
            BLADE_CATEGORY_NAME && expense.categoryDetail.isNullOrBlank()
        ) {
            errors["categoryDetail"] =
                "در دسته تیغ و قالب و زینک دست‌کم یکی از تیغ، قالب " +
                    "یا زینک را تیک بزن."
        }
        if (expense.expenseAt <= 0L) {
            errors["expenseAt"] = "تاریخ خرج را از تقویم شمسی انتخاب کن."
        }
        if (expense.paymentType == ExpensePaymentType.CHECK) {
            // نمونه ساخته‌شده از خرج تکرارشونده چکی شماره چک تازه‌اش
            // را هنوز ندارد؛ ویرایشش نباید تا ثبت شماره چک قفل شود.
            // شماره را هر وقت چک صادر شد در همان فرم وارد می‌کند و
            // تعریف تکرارشونده و خرج عادی همچنان شماره می‌خواهند.
            val isRecurringInstance = expense.recurringSourceId != null &&
                !expense.isRecurring
            if (expense.checkNumber.isNullOrBlank() && !isRecurringInstance) {
                errors["checkNumber"] = "شماره چک را وارد کن."
            }
            if (expense.checkDueAt == null) {
                errors["checkDueAt"] = "سررسید چک را از تقویم شمسی انتخاب کن."
            }
        }
        if (expense.isRecurring && expense.recurringSourceId != null) {
            errors["recurringDay"] = "این خرج نمونه تکرارشونده است و خودش تعریف تکرارشونده نمی‌شود."
        } else if (expense.isRecurring) {
            if (expense.recurringDay == null || expense.recurringDay !in 1..31) {
                errors["recurringDay"] = "روز سررسید باید عددی بین ۱ تا ۳۱ باشد."
            }
        }
        return errors
    }
}
