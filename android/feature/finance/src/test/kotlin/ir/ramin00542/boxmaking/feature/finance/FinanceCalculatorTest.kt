package ir.ramin00542.boxmaking.feature.finance

import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.JalaliDate
import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpensePaymentType
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpenseValidator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceData
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceInvoice
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceInvoiceItem
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceLinkOption
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePayment
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriod
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriodRange
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceSummary
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FinanceCalculatorTest {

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
    fun summary_countsOnlyIssuedSalesAndLedgerReceived() {
        val data = FinanceData(
            invoices = listOf(
                invoice(id = 1, total = 1_000_000, paid = 400_000),
                invoice(id = 2, total = 500_000, paid = 0, type = "proforma", status = "issued"),
                invoice(id = 3, total = 700_000, paid = 0, status = "cancelled"),
                invoice(id = 4, total = 200_000, paid = 0, status = "draft"),
                invoice(
                    id = 5,
                    total = 900_000,
                    paid = 900_000,
                    status = "paid",
                    issuedAt = jalali(1405, 9, 20),
                ),
            ),
            payments = listOf(
                FinancePayment(1, 400_000, "cash", null, null, jalali(1405, 10, 7)),
                FinancePayment(2, 100_000, "cash", null, null, jalali(1405, 10, 7)),
                FinancePayment(5, 900_000, "cash", null, null, jalali(1405, 9, 21)),
            ),
            expenses = listOf(
                expense(id = 1, amount = 300_000, invoiceId = 1),
                expense(id = 2, amount = 100_000, category = "اجاره"),
                expense(id = 3, amount = 50_000, at = jalali(1405, 9, 10)),
            ),
        )
        val range = FinanceCalculator.monthRange(1405, 10, zone)
        val summary = FinanceCalculator.summary(data, range)

        assertEquals(1_000_000L, summary.sales)
        assertEquals(400_000L, summary.received)
        assertEquals(400_000L, summary.expenses)
        assertEquals(100_000L, summary.generalExpenses)
        assertEquals(600_000L, summary.netProfit)
        assertEquals(6_000L, summary.profitPercentBasisPoints)
        // مانده طلب همه فاکتورهای صادرشده است، نه فقط دوره.
        assertEquals(600_000L, summary.receivable)
    }

    @Test
    fun summary_expenseMoreThanSales_negativeProfitAndPercent() {
        val data = FinanceData(
            invoices = listOf(invoice(total = 100_000, paid = 0)),
            expenses = listOf(expense(amount = 250_000)),
        )
        val summary = FinanceCalculator.summary(
            data,
            FinanceCalculator.monthRange(1405, 10, zone),
        )
        assertEquals(-150_000L, summary.netProfit)
        assertEquals(-15_000L, summary.profitPercentBasisPoints)
        assertEquals(
            "-۱۵۰٫۰٪",
            FinanceCalculator.formatProfitPercent(summary.profitPercentBasisPoints),
        )
    }

    @Test
    fun percent_zeroSalesIsNullAndZeroProfitIsZero() {
        assertNull(FinanceCalculator.profitPercentBasisPoints(-100, 0))
        assertNull(FinanceCalculator.profitPercentBasisPoints(0, 0))
        assertEquals(0L, FinanceCalculator.profitPercentBasisPoints(0, 100_000))
        assertEquals("—", FinanceCalculator.formatProfitPercent(null))
        assertEquals("۰٫۰٪", FinanceCalculator.formatProfitPercent(0))
        assertEquals("۱۲٫۳٪", FinanceCalculator.formatProfitPercent(1234))
    }

    @Test
    fun sums_saturateOnOverflow() {
        assertEquals(
            Long.MAX_VALUE,
            FinanceCalculator.saturatingSum(listOf(Long.MAX_VALUE, 1)),
        )
        assertEquals(
            Long.MIN_VALUE,
            FinanceCalculator.saturatingSubtract(Long.MIN_VALUE, 1),
        )
        val data = FinanceData(
            invoices = listOf(
                invoice(id = 1, total = Long.MAX_VALUE, paid = 0),
                invoice(id = 2, total = Long.MAX_VALUE, paid = 0),
            ),
        )
        val summary = FinanceCalculator.summary(
            data,
            FinanceCalculator.monthRange(1405, 10, zone),
        )
        assertEquals(Long.MAX_VALUE, summary.sales)
        assertEquals(Long.MAX_VALUE, summary.receivable)
    }

    @Test
    fun invoiceProfit_linkedExpenseOnly_generalSeparate() {
        val data = FinanceData(
            invoices = listOf(
                invoice(id = 1),
                invoice(id = 2, type = "proforma", status = "issued"),
            ),
            expenses = listOf(
                expense(id = 1, amount = 300_000, invoiceId = 1),
                expense(id = 2, amount = 100_000, category = "اجاره"),
                expense(id = 3, amount = 50_000, invoiceId = 2),
            ),
        )
        val profit = FinanceCalculator.invoiceProfit(data, 1)!!
        assertEquals(1_000_000L, profit.sales)
        assertEquals(300_000L, profit.expenses)
        assertEquals(700_000L, profit.profit)
        assertEquals(400_000L, profit.received)
        assertEquals(600_000L, profit.remaining)
        assertNull(FinanceCalculator.invoiceProfit(data, 2))
    }

    @Test
    fun customerProfit_countsLinkedExpenseOnce() {
        val data = FinanceData(
            invoices = listOf(invoice(id = 1), invoice(id = 2, total = 500_000, paid = 500_000, status = "paid")),
            expenses = listOf(
                // هم به مشتری و هم به فاکتور او وصل است؛ یک بار شمرده شود.
                expense(id = 1, amount = 200_000, invoiceId = 1, customerId = 7),
                expense(id = 2, amount = 100_000, customerId = 7),
                expense(id = 3, amount = 999_000, category = "اجاره"),
            ),
        )
        val profits = FinanceCalculator.customerProfits(data)
        assertEquals(1, profits.size)
        assertEquals(1_500_000L, profits[0].sales)
        assertEquals(300_000L, profits[0].expenses)
        assertEquals(1_200_000L, profits[0].profit)
        assertEquals(900_000L, profits[0].received)
    }

    @Test
    fun templateProfit_itemSalesMinusDirectExpense() {
        val data = FinanceData(
            invoices = listOf(invoice(id = 1)),
            items = listOf(
                FinanceInvoiceItem(invoiceId = 1, templateId = 9, lineTotal = 600_000),
                FinanceInvoiceItem(invoiceId = 1, templateId = null, lineTotal = 400_000),
            ),
            expenses = listOf(
                expense(id = 1, amount = 150_000, templateId = 9),
                expense(id = 2, amount = 300_000, invoiceId = 1),
            ),
            templateOptions = listOf(FinanceLinkOption(9, "جعبه مادر (D55)")),
        )
        val profits = FinanceCalculator.templateProfits(data)
        assertEquals(1, profits.size)
        assertEquals(600_000L, profits[0].sales)
        assertEquals(150_000L, profits[0].expenses)
        assertEquals(450_000L, profits[0].profit)
    }

    @Test
    fun periods_todayWeekMonthCustom() {
        // ۵ دی ۱۴۰۵؛ ماه و بازه دلخواه و امروز از همان روز حساب می‌شود.
        val now = jalali(1405, 10, 5) + 12 * 60 * 60 * 1000L
        val today = FinanceCalculator.periodRange(FinancePeriod.TODAY, now, zone)
        assertTrue(jalali(1405, 10, 5) in today)
        assertFalse(jalali(1405, 10, 6) in today)

        val month = FinanceCalculator.periodRange(FinancePeriod.MONTH, now, zone)
        assertTrue(jalali(1405, 10, 1) in month)
        assertTrue(jalali(1405, 10, 30) in month)
        assertFalse(jalali(1405, 11, 1) in month)
        assertFalse(jalali(1405, 9, 30) in month)

        val week = FinanceCalculator.periodRange(FinancePeriod.WEEK, now, zone)
        assertTrue(now in week)
        assertEquals(7L * 24 * 60 * 60 * 1000L, week.endMillis - week.startMillis)

        val custom = FinanceCalculator.customRange(
            jalali(1405, 10, 3),
            jalali(1405, 10, 5),
            zone,
        )
        assertTrue(jalali(1405, 10, 3) in custom)
        assertTrue(jalali(1405, 10, 5) + 23 * 60 * 60 * 1000L in custom)
        assertFalse(jalali(1405, 10, 6) in custom)
        // برعکس دادن از و تا هم همان بازه است.
        val reversed = FinanceCalculator.customRange(
            jalali(1405, 10, 5),
            jalali(1405, 10, 3),
            zone,
        )
        assertEquals(custom.startMillis, reversed.startMillis)
        assertEquals(custom.endMillis, reversed.endMillis)
    }

    @Test
    fun monthlyPoints_sixMonthsEndingCurrent() {
        val data = FinanceData(
            invoices = listOf(invoice(total = 1_000_000)),
            expenses = listOf(expense(amount = 400_000)),
        )
        val points = FinanceCalculator.monthlyPoints(
            data,
            jalali(1405, 10, 15),
            months = 6,
            zone = zone,
        )
        assertEquals(6, points.size)
        assertEquals("دی", points.last().label)
        assertEquals(1_000_000L, points.last().sales)
        assertEquals(400_000L, points.last().expenses)
        assertEquals(600_000L, points.last().profit)
        assertEquals(0L, points.first().sales)
    }

    @Test
    fun categoryShares_percentOfPeriodExpenses() {
        val data = FinanceData(
            expenses = listOf(
                expense(id = 1, amount = 300_000, category = "مقوا و ورق"),
                expense(id = 2, amount = 100_000, category = "اجاره"),
                expense(id = 3, amount = 999_000, at = jalali(1405, 9, 1)),
            ),
        )
        val shares = FinanceCalculator.categoryShares(
            data,
            FinanceCalculator.monthRange(1405, 10, zone),
        )
        assertEquals(2, shares.size)
        assertEquals("مقوا و ورق", shares[0].categoryName)
        assertEquals(7_500L, shares[0].percentBasisPoints)
        assertEquals(2_500L, shares[1].percentBasisPoints)
    }

    @Test
    fun upcomingChecks_incomingAndOutgoingSorted() {
        val now = jalali(1405, 10, 10)
        val data = FinanceData(
            invoices = listOf(invoice(id = 1)),
            payments = listOf(
                FinancePayment(
                    1, 200_000, "check", "111", jalali(1405, 10, 20), jalali(1405, 10, 5),
                ),
                FinancePayment(
                    1, 50_000, "check", "112", jalali(1405, 12, 20), jalali(1405, 10, 5),
                ),
            ),
            expenses = listOf(
                expense(id = 1, amount = 80_000).copy(
                    paymentType = ExpensePaymentType.CHECK,
                    checkNumber = "222",
                    checkDueAt = jalali(1405, 10, 12),
                ),
            ),
        )
        val checks = FinanceCalculator.upcomingChecks(data, now, zone = zone)
        assertEquals(2, checks.size)
        assertTrue(checks[0].isOutgoing)
        assertEquals("چک پرداختی خرج «خرج 1»", checks[0].title)
        assertEquals(80_000L, checks[0].amount)
        assertFalse(checks[1].isOutgoing)
        assertEquals(200_000L, checks[1].amount)
    }

    @Test
    fun recurring_dueAndInstanceNoDuplicateMonth() {
        val definition = expense(
            id = 5,
            amount = 2_000_000,
            at = jalali(1405, 9, 1),
            category = "اجاره",
            isRecurring = true,
            recurringDay = 1,
        )
        val now = jalali(1405, 10, 10)
        val data = FinanceData(expenses = listOf(definition))
        val dues = FinanceCalculator.recurringDues(data, now, zone)
        assertEquals(1, dues.size)
        assertFalse(dues[0].createdThisMonth)
        assertTrue(dues[0].overdueThisMonth)
        assertEquals(jalali(1405, 10, 1), dues[0].nextDueAt)

        val instance = FinanceCalculator.recurringInstanceForCurrentMonth(
            data, definition, now, zone,
        )!!
        assertEquals(0L, instance.id)
        assertEquals(5L, instance.recurringSourceId)
        assertEquals("1405-10", instance.recurringMonthKey)
        assertFalse(instance.isRecurring)
        assertEquals(jalali(1405, 10, 1), instance.expenseAt)

        val withInstance = FinanceData(
            expenses = listOf(definition, instance.copy(id = 6)),
        )
        assertNull(
            FinanceCalculator.recurringInstanceForCurrentMonth(
                withInstance, definition, now, zone,
            ),
        )
        val duesAfter = FinanceCalculator.recurringDues(withInstance, now, zone)
        assertTrue(duesAfter[0].createdThisMonth)
        assertEquals(jalali(1405, 11, 1), duesAfter[0].nextDueAt)
    }

    @Test
    fun recurring_dayClampedInShortMonth() {
        val definition = expense(
            id = 5,
            at = jalali(1405, 10, 31),
            isRecurring = true,
            recurringDay = 31,
        )
        val data = FinanceData(expenses = listOf(definition))
        // اسفند ۱۴۰۵ کوتاه‌تر از ۳۱ روز است؛ سررسید آخرین روز ماه می‌شود.
        val dues = FinanceCalculator.recurringDues(
            data,
            jalali(1405, 12, 5),
            zone,
        )
        val dueDate = FinanceCalculator.millisToJalali(dues[0].nextDueAt, zone)
        assertEquals(12, dueDate.month)
        assertTrue(dueDate.day in 29..30)
    }

    @Test
    fun validator_expenseCheckAndRecurring() {
        val valid = expense(amount = 100_000)
        assertTrue(ExpenseValidator.validate(valid).isEmpty())

        val invalid = valid.copy(
            title = " ",
            amount = 0,
            categoryName = "",
            expenseAt = 0,
            paymentType = ExpensePaymentType.CHECK,
            checkNumber = null,
            checkDueAt = null,
            isRecurring = true,
            recurringDay = 32,
        )
        val errors = ExpenseValidator.validate(invalid)
        assertTrue("title" in errors)
        assertTrue("amount" in errors)
        assertTrue("category" in errors)
        assertTrue("expenseAt" in errors)
        assertTrue("checkNumber" in errors)
        assertTrue("checkDueAt" in errors)
        assertTrue("recurringDay" in errors)
        assertEquals(
            "روز سررسید باید عددی بین ۱ تا ۳۱ باشد.",
            errors["recurringDay"],
        )
        assertEquals(
            "مبلغ خرج باید عدد صحیح و بیشتر از صفر باشد.",
            errors["amount"],
        )

        val checkValid = valid.copy(
            paymentType = ExpensePaymentType.CHECK,
            checkNumber = "123",
            checkDueAt = jalali(1405, 11, 1),
            isRecurring = true,
            recurringDay = 15,
        )
        assertTrue(ExpenseValidator.validate(checkValid).isEmpty())
    }

    @Test
    fun reportText_containsSummaryAndCategories() {
        val data = FinanceData(
            invoices = listOf(invoice()),
            expenses = listOf(expense(amount = 300_000, invoiceId = 1)),
        )
        val text = FinanceCalculator.reportText(
            data,
            FinanceCalculator.monthRange(1405, 10, zone),
            CurrencyUnit.TOMAN,
            zone,
        )
        assertTrue(text.contains("گزارش حساب کارگاه"))
        // سربرگ بازه دقیق شمسی را دارد، نه فقط نام ماه.
        assertTrue(text.contains("از ۱ دی ۱۴۰۵ تا ۳۰ دی ۱۴۰۵"))
        assertTrue(text.contains("دریافتی ثبت‌شده در دوره"))
        assertTrue(text.contains("کل خرج‌ها در دوره"))
        assertTrue(text.contains("از کل خرج‌ها، خرج عمومی کارگاه"))
        assertTrue(text.contains("سود خالص دوره"))
        assertTrue(text.contains("درصد سود خالص از فروش"))
        assertTrue(
            text.contains(
                "کل مانده طلب مشتری‌ها (همه فاکتورهای صادرشده)",
            ),
        )
        assertTrue(text.contains("سهم دسته‌های خرج از کل خرج‌های دوره"))
        assertTrue(text.contains("• مقوا و ورق"))
        assertTrue(text.contains("درصد از کل خرج‌ها"))
        assertTrue(
            text.contains("پرسودترین فاکتورها در همه دوره‌ها (سود ناخالص)"),
        )
        assertTrue(text.contains("درصد سود از فروش"))
        assertTrue(
            text.contains(
                "فروش و سود فقط از فاکتورهای صادرشده حساب می‌شود",
            ),
        )
    }

    @Test
    fun reportText_negativeNetIsLoss() {
        val data = FinanceData(
            invoices = listOf(invoice(total = 100_000, paid = 0)),
            expenses = listOf(expense(amount = 250_000)),
        )
        val text = FinanceCalculator.reportText(
            data,
            FinanceCalculator.monthRange(1405, 10, zone),
            CurrencyUnit.TOMAN,
            zone,
        )
        assertTrue(text.contains("زیان خالص دوره"))
        assertFalse(text.contains("سود خالص دوره:"))
    }

    @Test
    fun expense_linkLabelNamesEachLink() {
        val linked = expense(
            invoiceId = 1,
            customerId = 7,
            templateId = 3,
        ).copy(templateName = "قالب جعبه")
        assertEquals(
            "فاکتور: 1001 · مشتری: مشتری الف · قالب برش: قالب جعبه",
            linked.linkLabel,
        )
        assertNull(expense().linkLabel)
    }

    @Test
    fun changePercent_growthDeclineAndFlat() {
        assertEquals(50.0, FinanceCalculator.changePercent(150, 100)!!, 0.001)
        assertEquals(-50.0, FinanceCalculator.changePercent(50, 100)!!, 0.001)
        assertEquals(0.0, FinanceCalculator.changePercent(100, 100)!!, 0.001)
        assertEquals(-100.0, FinanceCalculator.changePercent(0, 100)!!, 0.001)
    }

    @Test
    fun changePercent_zeroBaseIsNullUnlessBothZero() {
        // مبنای صفر درصد ندارد (خط تیره)؛ هر دو صفر صفر درصد است.
        assertNull(FinanceCalculator.changePercent(100, 0))
        assertNull(FinanceCalculator.changePercent(-100, 0))
        assertEquals(0.0, FinanceCalculator.changePercent(0, 0)!!, 0.001)
    }

    @Test
    fun changePercent_negativeBaseKeepsDirection() {
        // از زیان به سود رشد است و زیان بیشتر افت.
        assertEquals(150.0, FinanceCalculator.changePercent(50, -100)!!, 0.001)
        assertEquals(50.0, FinanceCalculator.changePercent(-50, -100)!!, 0.001)
        assertEquals(-100.0, FinanceCalculator.changePercent(-200, -100)!!, 0.001)
        assertEquals(100.0, FinanceCalculator.changePercent(0, -100)!!, 0.001)
    }

    @Test
    fun changePercent_overflowExtremesStayFiniteAndSigned() {
        val up = FinanceCalculator.changePercent(Long.MAX_VALUE, -1)!!
        assertTrue(up > 0.0 && up.isFinite())
        val down = FinanceCalculator.changePercent(Long.MIN_VALUE, 1)!!
        assertTrue(down < 0.0 && down.isFinite())
        // مبنای Long.MIN_VALUE قدر مطلقش سرریز نمی‌کند.
        val fromMin = FinanceCalculator.changePercent(0, Long.MIN_VALUE)!!
        assertEquals(100.0, fromMin, 0.001)
    }

    @Test
    fun previousRange_sameLengthImmediatelyBefore() {
        val range = FinancePeriodRange(
            label = "بازه دلخواه",
            startMillis = jalali(1405, 10, 10),
            endMillis = jalali(1405, 10, 20),
        )
        val previous = FinanceCalculator.previousRange(range)
        assertEquals(range.startMillis, previous.endMillis)
        assertEquals(
            range.endMillis - range.startMillis,
            previous.endMillis - previous.startMillis,
        )
        assertEquals(jalali(1405, 9, 30), previous.startMillis)
        // بازه خالی دوره قبل خالی می‌دهد، نه وارونه.
        val empty = FinanceCalculator.previousRange(
            FinancePeriodRange("خالی", 1_000L, 1_000L),
        )
        assertEquals(1_000L, empty.startMillis)
        assertEquals(1_000L, empty.endMillis)
    }

    @Test
    fun periodComparison_usesPreviousEqualLengthPeriod() {
        // دوره انتخابی دی ۱۴۰۵ و دوره قبل هم‌طول بلافاصله قبل از آن؛
        // فاکتور و خرج آذر در دوره قبل می‌افتند.
        val data = FinanceData(
            invoices = listOf(
                invoice(id = 1, total = 1_000_000, issuedAt = jalali(1405, 10, 5)),
                invoice(id = 2, total = 500_000, issuedAt = jalali(1405, 9, 5)),
            ),
            expenses = listOf(
                expense(id = 1, amount = 300_000, at = jalali(1405, 10, 6)),
                expense(id = 2, amount = 100_000, at = jalali(1405, 9, 6)),
            ),
            payments = listOf(
                FinancePayment(
                    invoiceId = 1,
                    amount = 400_000,
                    type = "cash",
                    checkNumber = null,
                    checkDueAt = null,
                    paidAt = jalali(1405, 10, 7),
                ),
                FinancePayment(
                    invoiceId = 2,
                    amount = 200_000,
                    type = "cash",
                    checkNumber = null,
                    checkDueAt = null,
                    paidAt = jalali(1405, 9, 7),
                ),
            ),
        )
        val comparison = FinanceCalculator.periodComparison(
            data,
            FinanceCalculator.monthRange(1405, 10, zone),
        )
        // فروش ۵۰۰ هزار به ۱ میلیون: ۱۰۰٪ رشد؛ خرج ۱۰۰ به ۳۰۰: ۲۰۰٪.
        assertEquals(100.0, comparison.salesChangePercent!!, 0.001)
        assertEquals(200.0, comparison.expensesChangePercent!!, 0.001)
        // دریافتی ۲۰۰ به ۴۰۰: ۱۰۰٪؛ سود خالص ۴۰۰ به ۷۰۰: ۷۵٪.
        assertEquals(100.0, comparison.receivedChangePercent!!, 0.001)
        assertEquals(75.0, comparison.netProfitChangePercent!!, 0.001)
        assertEquals(500_000L, comparison.previousSummary.sales)
    }

    @Test
    fun periodComparison_zeroPreviousIsNullAndBothZeroIsZero() {
        val data = FinanceData(
            invoices = listOf(invoice(total = 1_000_000)),
            expenses = listOf(expense(amount = 300_000)),
        )
        val comparison = FinanceCalculator.periodComparison(
            data,
            FinanceCalculator.monthRange(1405, 10, zone),
        )
        assertNull(comparison.salesChangePercent)
        assertNull(comparison.expensesChangePercent)
        assertNull(comparison.netProfitChangePercent)
        // دریافتی هر دو دوره صفر است: صفر درصد، نه خط تیره.
        assertEquals(0.0, comparison.receivedChangePercent!!, 0.001)
    }

    @Test
    fun goalProgress_unsetGoalHasNoPercentOrRemaining() {
        val progress = FinanceCalculator.goalProgress(0L, 700_000L)
        assertFalse(progress.isSet)
        assertFalse(progress.isReached)
        assertEquals(0f, progress.fraction, 0.001f)
        assertEquals(0.0, progress.percent, 0.001)
        assertEquals(0L, progress.remainingToman)
        // هدف منفی هم تنظیم‌نشده حساب می‌شود، نه تقسیم بر منفی.
        assertFalse(FinanceCalculator.goalProgress(-5L, 10L).isSet)
    }

    @Test
    fun goalProgress_halfReachedExceededAndLoss() {
        val half = FinanceCalculator.goalProgress(1_000_000L, 500_000L)
        assertTrue(half.isSet)
        assertFalse(half.isReached)
        assertEquals(0.5f, half.fraction, 0.001f)
        assertEquals(50.0, half.percent, 0.001)
        assertEquals(500_000L, half.remainingToman)

        val reached = FinanceCalculator.goalProgress(1_000_000L, 1_000_000L)
        assertTrue(reached.isReached)
        assertEquals(1f, reached.fraction, 0.001f)
        assertEquals(0L, reached.remainingToman)

        // بیشتر از هدف: درصد واقعی بالای ۱۰۰ می‌ماند ولی نوار پر است
        // و مانده منفی نمی‌شود.
        val exceeded = FinanceCalculator.goalProgress(1_000_000L, 1_500_000L)
        assertTrue(exceeded.isReached)
        assertEquals(150.0, exceeded.percent, 0.001)
        assertEquals(1f, exceeded.fraction, 0.001f)
        assertEquals(0L, exceeded.remainingToman)

        // زیان ماه: درصد منفی، نوار خالی و مانده بیشتر از خود هدف.
        val loss = FinanceCalculator.goalProgress(1_000_000L, -200_000L)
        assertFalse(loss.isReached)
        assertEquals(-20.0, loss.percent, 0.001)
        assertEquals(0f, loss.fraction, 0.001f)
        assertEquals(1_200_000L, loss.remainingToman)
    }

    @Test
    fun monthlyGoalProgress_basisIsCurrentJalaliMonthNetProfit() {
        val now = jalali(1405, 10, 15)
        val data = FinanceData(
            invoices = listOf(
                invoice(id = 1, total = 1_000_000, issuedAt = jalali(1405, 10, 5)),
                // فاکتور ماه قبل در مبنای هدف این ماه نمی‌آید.
                invoice(id = 2, total = 9_000_000, issuedAt = jalali(1405, 9, 5)),
            ),
            expenses = listOf(
                expense(id = 1, amount = 300_000, at = jalali(1405, 10, 6)),
            ),
        )
        val progress = FinanceCalculator.monthlyGoalProgress(
            data = data,
            goalToman = 1_000_000L,
            now = now,
            zone = zone,
        )
        assertEquals(700_000L, progress.currentMonthNetProfitToman)
        assertEquals(70.0, progress.percent, 0.001)
        assertEquals(300_000L, progress.remainingToman)
    }

    @Test
    fun formatGoalPercent_persianOneDecimal() {
        assertEquals("۷۰٫۰٪", FinanceCalculator.formatGoalPercent(70.0))
        assertEquals("-۲۰٫۰٪", FinanceCalculator.formatGoalPercent(-20.0))
        assertEquals("۰٫۰٪", FinanceCalculator.formatGoalPercent(-0.01))
        assertEquals("—", FinanceCalculator.formatGoalPercent(Double.NaN))
    }

    @Test
    fun niceAxisCeiling_roundStepsAndZero() {
        assertEquals(0L, FinanceCalculator.niceAxisCeiling(0L))
        assertEquals(0L, FinanceCalculator.niceAxisCeiling(-5L))
        assertEquals(1L, FinanceCalculator.niceAxisCeiling(1L))
        assertEquals(10L, FinanceCalculator.niceAxisCeiling(7L))
        assertEquals(25L, FinanceCalculator.niceAxisCeiling(21L))
        assertEquals(2_500_000L, FinanceCalculator.niceAxisCeiling(2_100_000L))
        assertEquals(5_000_000L, FinanceCalculator.niceAxisCeiling(5_000_000L))
        assertEquals(10_000_000L, FinanceCalculator.niceAxisCeiling(9_900_000L))
        // نزدیک سقف Long سرریز نمی‌کند و اشباع می‌شود.
        assertEquals(
            Long.MAX_VALUE,
            FinanceCalculator.niceAxisCeiling(Long.MAX_VALUE),
        )
    }

    @Test
    fun chartAxisScale_ticksSortedWithZeroAndNegativeSide() {
        val scale = FinanceCalculator.chartAxisScale(
            maxPositiveToman = 8_400_000L,
            maxNegativeToman = 1_200_000L,
        )
        assertEquals(10_000_000L, scale.maxPositiveToman)
        assertEquals(2_000_000L, scale.maxNegativeToman)
        assertEquals(
            listOf(
                10_000_000L, 7_500_000L, 5_000_000L, 2_500_000L, 0L,
                -500_000L, -1_000_000L, -1_500_000L, -2_000_000L,
            ),
            scale.tickValuesToman,
        )
        // داده همه‌صفر فقط خط صفر دارد.
        val empty = FinanceCalculator.chartAxisScale(0L, 0L)
        assertEquals(listOf(0L), empty.tickValuesToman)
        // بدون سود منفی، زیر صفر خطی نیست.
        val positiveOnly = FinanceCalculator.chartAxisScale(400_000L, 0L)
        assertEquals(500_000L, positiveOnly.maxPositiveToman)
        assertTrue(positiveOnly.tickValuesToman.all { it >= 0L })
    }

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
}
