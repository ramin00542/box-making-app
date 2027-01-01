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
 * چک‌های سررسیدگذشته و نزدیک: چک دریافتی دفتر پرداخت فاکتور
 * صادرشده و چک پرداختی خرج‌ها، تا [withinDays] روز آینده.
 */
fun FinanceCalculator.upcomingChecks(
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

fun FinanceCalculator.outstandingInvoices(data: FinanceData): List<OutstandingInvoice> =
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
fun FinanceCalculator.recurringDues(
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
fun FinanceCalculator.recurringInstanceForCurrentMonth(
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
fun FinanceCalculator.daysRemaining(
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
fun FinanceCalculator.calendarMonth(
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
fun FinanceCalculator.upcomingPayments(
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
