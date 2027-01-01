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
/**
 * دسته‌های پیشنهادی فرم خرج: اول حداکثر چهار دسته پرتکرار (بر اساس
 * تعداد خرج و در تساوی تازه‌ترین استفاده)، بعد دسته‌های اخیر یکتا
 * تا سقف [limit] و اگر هنوز جا بود اولین دسته‌های موجود. فقط نام
 * موجود در [categoryNames] می‌آید؛ نام خالی، حذف‌شده و تکراری
 * نیست و بدون خرج، اولین دسته‌های موجود برمی‌گردد.
 */
fun FinanceCalculator.frequentExpenseCategories(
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
fun FinanceCalculator.monthWheelOptions(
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
fun FinanceCalculator.monthWheelIndex(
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
fun FinanceCalculator.monthWheelOptionsForSelection(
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
internal fun FinanceCalculator.jalaliDayText(millis: Long, zone: ZoneId): String {
    val date = millisToJalali(millis, zone)
    return "${date.day} ${date.monthName} ${date.year}".toPersianDigits()
}

/**
 * گزارش متنی فارسی دوره برای اشتراک‌گذاری؛ سربرگ بازه دقیق شمسی را
 * دارد و هر برچسب دامنه‌اش را می‌گوید (دوره یا همه دوره‌ها) و هر
 * درصد مبنایش را، تا گزارش بیرون برنامه هم گمراه نکند.
 */
fun FinanceCalculator.reportText(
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
        "فروش فاکتورهای صادرشده در دوره (پس از کسر برگشت): " +
            summary.sales.toMoneyText(unit),
    )
    builder.appendLine(
        "برگشت از فروش در دوره: " +
            summary.returnsToman.toMoneyText(unit),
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
