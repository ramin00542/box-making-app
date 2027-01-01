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
import ir.ramin00542.boxmaking.feature.finance.domain.model.customerProfits
import ir.ramin00542.boxmaking.feature.finance.domain.model.invoiceProfit
import ir.ramin00542.boxmaking.feature.finance.domain.model.templateProfits

class FinanceCalculatorTestPart5 {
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
    fun summary_creditIsNotReceivedAndPurchaseCostNotDoubleCounted() {
        val data = FinanceData(
            invoices = listOf(
                invoice(id = 1, total = 1_000_000, paid = 1_100_000, status = "paid"),
                invoice(id = 2, total = 500_000, paid = 150_000, status = "partial"),
            ),
            items = listOf(
                FinanceInvoiceItem(
                    invoiceId = 1,
                    templateId = null,
                    lineTotal = 1_000_000,
                    quantity = 10,
                    netUnitPrice = 100_000,
                    purchaseUnitPrice = 70_000,
                ),
            ),
            payments = listOf(
                FinancePayment(1, 1_100_000, "cash", null, null, jalali(1405, 10, 7)),
                FinancePayment(2, 100_000, "credit", null, null, jalali(1405, 10, 7)),
                FinancePayment(2, 50_000, "cash", null, null, jalali(1405, 10, 7)),
            ),
            expenses = listOf(
                // همان هزینه خرید فاکتور ۱ که قبلاً خرج وصل‌شده بود.
                expense(id = 1, amount = 700_000, invoiceId = 1),
                expense(id = 2, amount = 100_000, category = "اجاره"),
            ),
        )
        val summary = FinanceCalculator.summary(
            data,
            FinanceCalculator.monthRange(1405, 10, zone),
        )
        assertEquals(1_500_000L, summary.sales)
        // بستانکاری ۱۰۰ هزارتومانی دریافتی واقعی نیست.
        assertEquals(1_150_000L, summary.received)
        assertEquals(800_000L, summary.expenses)
        assertEquals(700_000L, summary.purchaseCost)
        assertEquals(700_000L, summary.purchaseLinkedExpenses)
        // سود: فروش ۱٫۵ میلیون − اجاره ۱۰۰ هزار − خرید ۷۰۰ هزار؛
        // خرج وصل‌شده خرید دوباره کم نمی‌شود.
        assertEquals(700_000L, summary.netProfit)
        assertEquals(350_000L, summary.receivable)
        // تسویه بستانکاری را می‌شمارد و اضافه‌پرداخت سقف جمع کل دارد.
        assertEquals(1_150_000L, summary.issuedPaid)

        val credit = FinanceCalculator.customerCredit(data, 7)
        assertEquals(100_000L, credit.overpaidAmount)
        assertEquals(100_000L, credit.creditAppliedAmount)
        assertEquals(0L, credit.availableCredit)
        // مانده: جمع صادرشده ۱٫۵ میلیون − پرداخت غیربستانکاری ۱٫۱۵ میلیون.
        assertEquals(350_000L, credit.balance)
    }

    @Test
    fun invoiceProfit_completePurchasePricesExcludeLinkedExpense() {
        val data = FinanceData(
            invoices = listOf(
                invoice(id = 1, total = 1_000_000, paid = 1_100_000, status = "paid"),
            ),
            items = listOf(
                FinanceInvoiceItem(
                    invoiceId = 1,
                    templateId = 9,
                    lineTotal = 1_000_000,
                    quantity = 10,
                    netUnitPrice = 100_000,
                    purchaseUnitPrice = 70_000,
                ),
            ),
            payments = listOf(
                FinancePayment(1, 1_100_000, "cash", null, null, jalali(1405, 10, 7)),
            ),
            expenses = listOf(expense(id = 1, amount = 700_000, invoiceId = 1)),
        )
        val profit = FinanceCalculator.invoiceProfit(data, 1)!!
        assertEquals(700_000L, profit.expenses)
        assertEquals(700_000L, profit.purchaseCost)
        assertEquals(300_000L, profit.purchaseItemProfit)
        assertEquals(300_000L, profit.profit)
        assertEquals(InvoiceProfitBasis.PURCHASE_PRICES, profit.profitBasis)
        assertTrue(profit.hasCompletePurchasePrices)
        assertEquals(1_100_000L, profit.received)
        assertEquals(0L, profit.remaining)
    }

    @Test
    fun invoiceProfit_partialPurchasePricesAreExplicit() {
        val data = FinanceData(
            invoices = listOf(invoice(id = 1, total = 1_000, paid = 0, status = "issued")),
            items = listOf(
                FinanceInvoiceItem(
                    invoiceId = 1,
                    templateId = null,
                    lineTotal = 200,
                    quantity = 2,
                    netUnitPrice = 100,
                    purchaseUnitPrice = 60,
                ),
                FinanceInvoiceItem(
                    invoiceId = 1,
                    templateId = null,
                    lineTotal = 800,
                    quantity = 1,
                    netUnitPrice = 800,
                ),
            ),
            expenses = listOf(expense(id = 1, amount = 500, invoiceId = 1)),
        )
        val profit = FinanceCalculator.invoiceProfit(data, 1)!!
        assertEquals(120L, profit.purchaseCost)
        // سود واقعی ردیف دارای قیمت خرید جدا و روشن است.
        assertEquals(80L, profit.purchaseItemProfit)
        assertEquals(1, profit.purchasePricedItemCount)
        assertEquals(2, profit.itemCount)
        assertEquals(
            InvoiceProfitBasis.PARTIAL_PURCHASE_PRICES,
            profit.profitBasis,
        )
        assertFalse(profit.hasCompletePurchasePrices)
        // خرج وصل‌شده در سود کلی دوباره کم نشده است.
        assertEquals(880L, profit.profit)
    }

    @Test
    fun customerAndTemplateProfit_purchaseCostReplacesLinkedExpense() {
        val data = FinanceData(
            invoices = listOf(
                invoice(id = 1, total = 1_000_000, paid = 0, status = "issued"),
                invoice(id = 2, total = 500_000, paid = 0, status = "issued"),
            ),
            items = listOf(
                FinanceInvoiceItem(
                    invoiceId = 1,
                    templateId = 9,
                    lineTotal = 1_000_000,
                    quantity = 10,
                    netUnitPrice = 100_000,
                    purchaseUnitPrice = 70_000,
                ),
                FinanceInvoiceItem(
                    invoiceId = 2,
                    templateId = 9,
                    lineTotal = 500_000,
                    quantity = 5,
                    netUnitPrice = 100_000,
                ),
            ),
            expenses = listOf(
                expense(id = 1, amount = 700_000, invoiceId = 1, templateId = 9),
                expense(id = 2, amount = 100_000, invoiceId = 2),
                expense(id = 3, amount = 50_000, customerId = 7),
            ),
        )
        val customer = FinanceCalculator.customerProfits(data).single()
        assertEquals(850_000L, customer.expenses)
        assertEquals(700_000L, customer.purchaseCost)
        assertEquals(300_000L, customer.purchaseItemProfit)
        // فروش ۱٫۵ میلیون − خرج فاکتور بدون خرید ۱۰۰ هزار − خرج
        // مشتری ۵۰ هزار − هزینه خرید ۷۰۰ هزار.
        assertEquals(650_000L, customer.profit)

        val template = FinanceCalculator.templateProfits(data).single()
        assertEquals(1_500_000L, template.sales)
        assertEquals(700_000L, template.expenses)
        assertEquals(700_000L, template.purchaseCost)
        assertEquals(800_000L, template.profit)
        assertFalse(template.hasCompletePurchasePrices)
    }

    @Test
    fun calendarMonth_creditApplicationIsNotCashReceived() {
        val data = FinanceData(
            invoices = listOf(invoice(id = 1, total = 500_000, paid = 150_000)),
            payments = listOf(
                FinancePayment(1, 100_000, "credit", null, null, jalali(1405, 10, 7)),
                FinancePayment(1, 50_000, "cash", null, null, jalali(1405, 10, 7)),
            ),
        )
        val days = FinanceCalculator.calendarMonth(data, 1405, 10, zone)
        assertEquals(50_000L, days[6].receivedTotalToman)
        assertEquals(1, days[6].entries.size)
        assertEquals(50_000L, days.sumOf { it.receivedTotalToman })
    }

}
