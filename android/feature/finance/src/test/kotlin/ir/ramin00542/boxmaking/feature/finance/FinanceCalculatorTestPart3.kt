package ir.ramin00542.boxmaking.feature.finance

import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.JalaliDate
import ir.ramin00542.boxmaking.feature.finance.domain.model.BLADE_CATEGORY_NAME
import ir.ramin00542.boxmaking.feature.finance.domain.model.BLADE_CATEGORY_OPTIONS
import ir.ramin00542.boxmaking.feature.finance.domain.model.LEGACY_BLADE_CATEGORY_NAME
import ir.ramin00542.boxmaking.feature.finance.domain.model.buildBladeCategoryDetail
import ir.ramin00542.boxmaking.feature.finance.domain.model.normalizeExpenseCategoryName
import ir.ramin00542.boxmaking.feature.finance.domain.model.parseBladeCategoryDetail
import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpensePaymentType
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpenseValidator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalendarEntryKind
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceData
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceInvoice
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceInvoiceItem
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceLinkOption
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePayment
import ir.ramin00542.boxmaking.feature.finance.domain.model.InvoiceProfitBasis
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriod
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriodRange
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceSummary
import ir.ramin00542.boxmaking.feature.finance.domain.model.UpcomingPaymentKind
import ir.ramin00542.boxmaking.feature.finance.presentation.edit.ExpenseEditUiState
import ir.ramin00542.boxmaking.feature.finance.presentation.edit.decodeExpenseDraft
import ir.ramin00542.boxmaking.feature.finance.presentation.edit.encodeExpenseDraft
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ir.ramin00542.boxmaking.feature.finance.domain.model.calendarMonth
import ir.ramin00542.boxmaking.feature.finance.domain.model.daysRemaining
import ir.ramin00542.boxmaking.feature.finance.domain.model.reportInsight
import ir.ramin00542.boxmaking.feature.finance.domain.model.upcomingPayments

class FinanceCalculatorTestPart3 {
    private val zone: ZoneId = ZoneId.of("Asia/Tehran")

    private fun jalali(year: Int, month: Int, day: Int): Long =
        FinanceCalculator.jalaliToMillis(JalaliDate(year, month, day), zone)

    private fun invoice(
        id: Long = 1,
        total: Long = 1_000_000,
        paid: Long = 400_000,
        type: String = "invoice",
        status: String = "partial",
        issuedAt: Long = jalali(1405, 10, 5),
        customerId: Long? = 7,
        customerName: String? = "مشتری الف",
    ) = FinanceInvoice(
        id = id,
        number = (1000 + id).toString(),
        type = type,
        status = status,
        issuedAt = issuedAt,
        dueAt = null,
        customerId = customerId,
        customerName = customerName,
        total = total,
        paidAmount = paid,
    )

    private fun expense(
        id: Long = 1,
        amount: Long = 300_000,
        at: Long = jalali(1405, 10, 6),
        category: String = "مقوا و ورق",
        invoiceId: Long? = null,
        customerId: Long? = null,
        templateId: Long? = null,
        isRecurring: Boolean = false,
        recurringDay: Int? = null,
    ) = Expense(
        id = id,
        title = "خرج $id",
        amount = amount,
        categoryName = category,
        expenseAt = at,
        invoiceId = invoiceId,
        invoiceNumber = invoiceId?.let { (1000 + it).toString() },
        customerId = customerId,
        customerName = customerId?.let { "مشتری الف" },
        templateId = templateId,
        templateName = templateId?.let { "قالب $it" },
        isRecurring = isRecurring,
        recurringDay = recurringDay,
    )

    @Test
    fun reportInsight_rulesFollowSummaryNumbers() {
        val empty = FinanceCalculator.reportInsight(FinanceSummary())
        assertNull(empty.positive)
        assertTrue(empty.text.contains("ثبت نشده"))

        val loss = FinanceCalculator.reportInsight(
            FinanceSummary(sales = 100L, expenses = 160L, netProfit = -60L),
        )
        assertEquals(false, loss.positive)
        assertTrue(loss.text.contains("زیان خالص"))

        val covers = FinanceCalculator.reportInsight(
            FinanceSummary(sales = 500L, expenses = 200L, netProfit = 300L),
        )
        assertEquals(true, covers.positive)
        assertTrue(covers.text.contains("پوشش می‌دهد"))

        val receivable = FinanceCalculator.reportInsight(
            FinanceSummary(
                sales = 300L,
                expenses = 200L,
                netProfit = 100L,
                receivable = 900L,
            ),
        )
        assertEquals(true, receivable.positive)
        assertTrue(receivable.text.contains("مانده طلب"))

        val coverage = FinanceCalculator.reportInsight(
            FinanceSummary(sales = 300L, expenses = 200L, netProfit = 100L),
        )
        assertEquals(true, coverage.positive)
        assertTrue(coverage.text.contains("۵۰٫۰٪"))

        val flat = FinanceCalculator.reportInsight(
            FinanceSummary(sales = 200L, expenses = 200L, netProfit = 0L),
        )
        assertNull(flat.positive)
        assertTrue(flat.text.contains("صفر"))
    }

    @Test
    fun calendarMonth_entriesTotalsAndNonIssuedExcluded() {
        val data = FinanceData(
            invoices = listOf(
                invoice(id = 1),
                invoice(id = 2, type = "proforma", status = "issued"),
                invoice(id = 3, status = "cancelled"),
            ),
            payments = listOf(
                // دریافتی نقدی فاکتور صادرشده در روز هفتم.
                FinancePayment(
                    1, 400_000, "cash", null, null, jalali(1405, 10, 7),
                ),
                // چک دریافتی: پرداخت روز پنجم و سررسید روز بیستم.
                FinancePayment(
                    1, 200_000, "check", "111",
                    jalali(1405, 10, 20), jalali(1405, 10, 5),
                ),
                // پرداخت پیش‌فاکتور و لغوشده در تقویم نمی‌آید.
                FinancePayment(
                    2, 100_000, "cash", null, null, jalali(1405, 10, 7),
                ),
                FinancePayment(
                    2, 100_000, "check", "112",
                    jalali(1405, 10, 20), jalali(1405, 10, 7),
                ),
                FinancePayment(
                    3, 100_000, "cash", null, null, jalali(1405, 10, 8),
                ),
            ),
            expenses = listOf(
                expense(id = 1, amount = 300_000, at = jalali(1405, 10, 6)),
                // خرج چکی روز دهم با سررسید روز دوازدهم.
                expense(id = 2, amount = 80_000, at = jalali(1405, 10, 10))
                    .copy(
                        paymentType = ExpensePaymentType.CHECK,
                        checkNumber = "222",
                        checkDueAt = jalali(1405, 10, 12),
                    ),
                // خرج ماه قبل در تقویم دی نیست.
                expense(id = 3, amount = 999_000, at = jalali(1405, 9, 15)),
            ),
        )
        val days = FinanceCalculator.calendarMonth(data, 1405, 10, zone)

        // دی ۳۰ روز دارد و همه روزها برمی‌گردند، حتی خالی‌ها.
        assertEquals(30, days.size)
        assertEquals(JalaliDate(1405, 10, 1), days.first().date)
        assertEquals(jalali(1405, 10, 1), days.first().startMillis)
        assertFalse(days.first().hasActivity)
        assertTrue(days.first().entries.isEmpty())

        val day5 = days[4]
        assertEquals(200_000L, day5.receivedTotalToman)
        assertEquals(1, day5.entries.size)
        assertEquals(FinanceCalendarEntryKind.RECEIVED, day5.entries[0].kind)
        assertEquals(1L, day5.entries[0].invoiceId)
        assertTrue(day5.entries[0].title.contains("دریافتی فاکتور ۱۰۰۱"))

        val day6 = days[5]
        assertTrue(day6.hasActivity)
        assertEquals(300_000L, day6.expenseTotalToman)
        assertEquals(FinanceCalendarEntryKind.EXPENSE, day6.entries[0].kind)
        assertEquals(1L, day6.entries[0].expenseId)

        // روز هفتم فقط دریافتی فاکتور صادرشده است.
        assertEquals(400_000L, days[6].receivedTotalToman)
        assertEquals(1, days[6].entries.size)
        // روز هشتم پرداخت فاکتور لغوشده ندارد.
        assertFalse(days[7].hasActivity)

        assertEquals(80_000L, days[9].expenseTotalToman)
        val day12 = days[11]
        assertEquals(80_000L, day12.checkOutgoingTotalToman)
        assertEquals(0L, day12.expenseTotalToman)
        assertEquals(
            FinanceCalendarEntryKind.CHECK_OUTGOING,
            day12.entries[0].kind,
        )
        assertEquals("222", day12.entries[0].checkNumber)
        assertEquals(2L, day12.entries[0].expenseId)
        assertTrue(day12.entries[0].title.contains("شماره ۲۲۲"))

        val day20 = days[19]
        assertEquals(200_000L, day20.checkIncomingTotalToman)
        assertEquals(1, day20.entries.size)
        assertEquals(
            FinanceCalendarEntryKind.CHECK_INCOMING,
            day20.entries[0].kind,
        )
        assertEquals("111", day20.entries[0].checkNumber)
        assertTrue(day20.entries[0].title.contains("چک دریافتی فاکتور ۱۰۰۱"))
        assertTrue(day20.entries[0].title.contains("شماره ۱۱۱"))

        assertEquals(380_000L, days.sumOf { it.expenseTotalToman })
        assertEquals(600_000L, days.sumOf { it.receivedTotalToman })
    }

    @Test
    fun calendarMonth_esfandLengthAndSaturatingTotals() {
        // اسفند ۱۴۰۵ کبیسه نیست و ۲۹ روز دارد؛ اسفند ۱۴۰۳ کبیسه و
        // ۳۰ روزه است.
        val esfand1405 = FinanceCalculator.calendarMonth(
            FinanceData(), 1405, 12, zone,
        )
        assertEquals(29, esfand1405.size)
        assertEquals(JalaliDate(1405, 12, 29), esfand1405.last().date)
        val esfand1403 = FinanceCalculator.calendarMonth(
            FinanceData(), 1403, 12, zone,
        )
        assertEquals(30, esfand1403.size)
        assertEquals(JalaliDate(1403, 12, 30), esfand1403.last().date)

        val data = FinanceData(
            expenses = listOf(
                expense(
                    id = 1,
                    amount = Long.MAX_VALUE,
                    at = jalali(1405, 12, 29),
                ),
                expense(id = 2, amount = 1, at = jalali(1405, 12, 29)),
            ),
        )
        val days = FinanceCalculator.calendarMonth(data, 1405, 12, zone)
        // جمع روز آخر اسفند اشباع می‌شود و سرریز نمی‌کند.
        assertEquals(Long.MAX_VALUE, days.last().expenseTotalToman)
        assertEquals(2, days.last().entries.size)
    }

    @Test
    fun daysRemaining_calendarDaysIgnoreClockTime() {
        val now = jalali(1405, 10, 10) + 23 * 60 * 60 * 1000L
        assertEquals(
            0,
            FinanceCalculator.daysRemaining(jalali(1405, 10, 10), now, zone),
        )
        assertEquals(
            -1,
            FinanceCalculator.daysRemaining(jalali(1405, 10, 9), now, zone),
        )
        // سررسید بامداد فردا با اینکه یک ساعت مانده، یک روز تقویمی است.
        assertEquals(
            1,
            FinanceCalculator.daysRemaining(jalali(1405, 10, 11), now, zone),
        )
        assertEquals(
            30,
            FinanceCalculator.daysRemaining(jalali(1405, 11, 10), now, zone),
        )
    }

    @Test
    fun upcomingPayments_checksAndRecurringMergedSorted() {
        val now = jalali(1405, 10, 10) + 12 * 60 * 60 * 1000L
        val data = FinanceData(
            invoices = listOf(invoice(id = 1)),
            payments = listOf(
                FinancePayment(
                    1, 200_000, "check", "111",
                    jalali(1405, 10, 12), jalali(1405, 10, 5),
                ),
                // چک دریافتی عقب‌افتاده دیروز.
                FinancePayment(
                    1, 50_000, "check", "110",
                    jalali(1405, 10, 9), jalali(1405, 10, 5),
                ),
                // سررسید دورتر از افق ۳۰ روز نمی‌آید.
                FinancePayment(
                    1, 70_000, "check", "113",
                    jalali(1405, 12, 20), jalali(1405, 10, 5),
                ),
            ),
            expenses = listOf(
                // چک پرداختی سررسید امروز.
                expense(id = 1, amount = 80_000, at = jalali(1405, 10, 6))
                    .copy(
                        paymentType = ExpensePaymentType.CHECK,
                        checkNumber = "222",
                        checkDueAt = jalali(1405, 10, 10),
                    ),
                // تکرارشونده عقب‌افتاده: روز یکم و این ماه ثبت نشده.
                expense(
                    id = 8, amount = 100_000, at = jalali(1405, 9, 1),
                    category = "برق و آب",
                    isRecurring = true, recurringDay = 1,
                ).copy(title = "قبض برق"),
                // تکرارشونده روز پانزدهم، هنوز ثبت نشده.
                expense(
                    id = 5, amount = 2_000_000, at = jalali(1405, 9, 15),
                    category = "اجاره",
                    isRecurring = true, recurringDay = 15,
                ).copy(title = "اجاره مغازه"),
                // این ماه ثبت شده و سررسید بعدی بهمن پنجم در افق است.
                expense(
                    id = 6, amount = 300_000, at = jalali(1405, 10, 5),
                    category = "حمل‌ونقل",
                    isRecurring = true, recurringDay = 5,
                ).copy(title = "حمل ماهانه"),
                // این ماه ثبت شده ولی سررسید بعدی بعد از افق است.
                expense(
                    id = 7, amount = 400_000, at = jalali(1405, 10, 28),
                    category = "تعمیرات",
                    isRecurring = true, recurringDay = 28,
                ).copy(title = "سرویس ماهانه"),
            ),
        )
        val upcoming = FinanceCalculator.upcomingPayments(data, now, zone = zone)

        assertEquals(6, upcoming.size)
        assertEquals(
            listOf(
                UpcomingPaymentKind.RECURRING_EXPENSE,
                UpcomingPaymentKind.CHECK_INCOMING,
                UpcomingPaymentKind.CHECK_OUTGOING,
                UpcomingPaymentKind.CHECK_INCOMING,
                UpcomingPaymentKind.RECURRING_EXPENSE,
                UpcomingPaymentKind.RECURRING_EXPENSE,
            ),
            upcoming.map { it.kind },
        )
        assertEquals(
            listOf(-9, -1, 0, 2, 5, 25),
            upcoming.map { it.daysRemaining },
        )
        assertTrue(upcoming[0].isOverdue)
        assertTrue(upcoming[1].isOverdue)
        assertFalse(upcoming[2].isOverdue)
        assertEquals(8L, upcoming[0].recurringDefinitionId)
        assertFalse(upcoming[0].recurringCreatedThisMonth)
        assertTrue(upcoming[0].isOutgoing)
        assertEquals("110", upcoming[1].checkNumber)
        assertFalse(upcoming[1].isOutgoing)
        assertEquals("222", upcoming[2].checkNumber)
        assertTrue(upcoming[3].title.contains("چک دریافتی"))
        assertEquals(5L, upcoming[4].recurringDefinitionId)
        assertFalse(upcoming[4].recurringCreatedThisMonth)
        assertTrue(upcoming[4].title.contains("اجاره مغازه"))
        // سررسید بعدی تکرارشونده ثبت‌شده با پرچمش می‌آید.
        assertEquals(6L, upcoming[5].recurringDefinitionId)
        assertTrue(upcoming[5].recurringCreatedThisMonth)
        assertEquals(jalali(1405, 11, 5), upcoming[5].dueAtMillis)
        // تکرارشونده بیرون افق و چک دور در فهرست نیستند.
        assertTrue(upcoming.none { it.recurringDefinitionId == 7L })
        assertTrue(upcoming.none { it.checkNumber == "113" })

        // افق پنج‌روزه: عقب‌افتاده‌ها و تا روز پنجم می‌آیند.
        val withinFive = FinanceCalculator.upcomingPayments(
            data, now, withinDays = 5, zone = zone,
        )
        assertEquals(
            listOf(-9, -1, 0, 2, 5),
            withinFive.map { it.daysRemaining },
        )
        // افق صفر فقط عقب‌افتاده و امروز را دارد.
        val withinZero = FinanceCalculator.upcomingPayments(
            data, now, withinDays = 0, zone = zone,
        )
        assertEquals(
            listOf(-9, -1, 0),
            withinZero.map { it.daysRemaining },
        )
    }

}
