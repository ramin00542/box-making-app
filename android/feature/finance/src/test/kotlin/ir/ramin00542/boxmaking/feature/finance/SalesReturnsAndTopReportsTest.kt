package ir.ramin00542.boxmaking.feature.finance

import ir.ramin00542.boxmaking.core.common.JalaliDate
import ir.ramin00542.boxmaking.feature.finance.domain.model.CustomerProfit
import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceData
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceInvoice
import ir.ramin00542.boxmaking.feature.finance.domain.model.SalesReturn
import ir.ramin00542.boxmaking.feature.finance.domain.model.TemplateProfit
import ir.ramin00542.boxmaking.feature.finance.presentation.list.topCustomersBySales
import ir.ramin00542.boxmaking.feature.finance.presentation.list.topTemplatesBySales
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * اثر برگشت از فروش روی خلاصه دوره و مرتب‌سازی کارت‌های
 * «مشتری برتر» و «قالب پرفروش» بر اساس فروش، نه سود.
 */
class SalesReturnsAndTopReportsTest {

    private val zone: ZoneId = ZoneId.of("Asia/Tehran")

    private fun jalali(year: Int, month: Int, day: Int): Long =
        FinanceCalculator.jalaliToMillis(JalaliDate(year, month, day), zone)

    private fun invoice(
        id: Long = 1,
        total: Long = 1_000_000,
        issuedAt: Long = jalali(1405, 10, 5),
    ) = FinanceInvoice(
        id = id,
        number = (1000 + id).toString(),
        type = "invoice",
        status = "issued",
        issuedAt = issuedAt,
        dueAt = null,
        customerId = 7,
        customerName = "مشتری الف",
        total = total,
        paidAmount = 0,
    )

    private fun expense(amount: Long, expenseAt: Long) = Expense(
        id = 1,
        title = "خرج کارگاه",
        amount = amount,
        categoryName = "عمومی",
        expenseAt = expenseAt,
    )

    @Test
    fun returnsInPeriodReduceSalesAndNetProfit() {
        // فروش دی ۱٬۰۰۰٬۰۰۰، خرج دی ۲۰۰٬۰۰۰ و برگشت دی
        // ۳۰۰٬۰۰۰ است: فروش خالص ۷۰۰٬۰۰۰ و سود خالص ۵۰۰٬۰۰۰.
        val data = FinanceData(
            invoices = listOf(invoice()),
            expenses = listOf(expense(200_000, jalali(1405, 10, 6))),
            returns = listOf(
                SalesReturn(amountToman = 300_000, returnedAt = jalali(1405, 10, 20)),
            ),
        )
        val summary = FinanceCalculator.summary(
            data,
            FinanceCalculator.monthRange(1405, 10, zone),
        )
        assertEquals(300_000L, summary.returnsToman)
        assertEquals(700_000L, summary.sales)
        assertEquals(500_000L, summary.netProfit)
    }

    @Test
    fun returnsOutsidePeriodDoNotTouchPeriodSummary() {
        // برگشت آذر و بهمن در خلاصه دی نمی‌آید؛ برگشت با تاریخ
        // برگشت خودش شمرده می‌شود، نه تاریخ صدور فاکتور.
        val data = FinanceData(
            invoices = listOf(invoice()),
            returns = listOf(
                SalesReturn(amountToman = 100_000, returnedAt = jalali(1405, 9, 20)),
                SalesReturn(amountToman = 200_000, returnedAt = jalali(1405, 11, 2)),
            ),
        )
        val summary = FinanceCalculator.summary(
            data,
            FinanceCalculator.monthRange(1405, 10, zone),
        )
        assertEquals(0L, summary.returnsToman)
        assertEquals(1_000_000L, summary.sales)
        assertEquals(1_000_000L, summary.netProfit)
    }

    @Test
    fun returnWithoutSalesInPeriodMakesSalesAndProfitNegative() {
        // فروش در آذر بوده و برگشت در دی آمده است؛ دی فروش
        // ندارد ولی برگشتش سود همان دوره را منفی می‌کند.
        val data = FinanceData(
            invoices = listOf(invoice(issuedAt = jalali(1405, 9, 5))),
            returns = listOf(
                SalesReturn(amountToman = 400_000, returnedAt = jalali(1405, 10, 3)),
            ),
        )
        val summary = FinanceCalculator.summary(
            data,
            FinanceCalculator.monthRange(1405, 10, zone),
        )
        assertEquals(400_000L, summary.returnsToman)
        assertEquals(-400_000L, summary.sales)
        assertEquals(-400_000L, summary.netProfit)
    }

    @Test
    fun multipleReturnsSumAndNegativeAmountIsIgnored() {
        val data = FinanceData(
            invoices = listOf(invoice()),
            returns = listOf(
                SalesReturn(amountToman = 100_000, returnedAt = jalali(1405, 10, 3)),
                SalesReturn(amountToman = 150_000, returnedAt = jalali(1405, 10, 4)),
                // مبلغ منفی خراب نباید فروش را بالا ببرد.
                SalesReturn(amountToman = -50_000, returnedAt = jalali(1405, 10, 5)),
            ),
        )
        val summary = FinanceCalculator.summary(
            data,
            FinanceCalculator.monthRange(1405, 10, zone),
        )
        assertEquals(250_000L, summary.returnsToman)
        assertEquals(750_000L, summary.sales)
        assertEquals(750_000L, summary.netProfit)
    }

    @Test
    fun topCustomersAreRankedBySalesNotProfitAndLimitedToFive() {
        fun customer(
            label: String,
            sales: Long,
            profit: Long,
            invoiceCount: Int = 1,
        ) = CustomerProfit(
            key = label,
            label = label,
            sales = sales,
            expenses = 0,
            profit = profit,
            profitPercentBasisPoints = null,
            received = 0,
            invoiceCount = invoiceCount,
        )
        val profits = listOf(
            customer("سود بالا فروش کم", sales = 100, profit = 999),
            customer("الف", sales = 600, profit = 10),
            customer("ب", sales = 500, profit = 10),
            customer("ج", sales = 400, profit = 10),
            customer("د", sales = 300, profit = 10),
            customer("ه", sales = 200, profit = 10),
            customer("بدون فروش", sales = 0, profit = 500),
        )
        val top = topCustomersBySales(profits)
        assertEquals(
            listOf("الف", "ب", "ج", "د", "ه"),
            top.map { it.label },
        )
    }

    @Test
    fun topTemplatesAreRankedByLineSalesNotProfit() {
        fun template(
            id: Long,
            label: String,
            sales: Long,
            profit: Long,
        ) = TemplateProfit(
            templateId = id,
            label = label,
            sales = sales,
            expenses = 0,
            profit = profit,
            profitPercentBasisPoints = null,
            itemCount = 1,
        )
        val profits = listOf(
            template(1, "سود بالا فروش کم", sales = 100, profit = 999),
            template(2, "پرفروش", sales = 900, profit = 10),
            template(3, "فقط خرج", sales = 0, profit = -500),
        )
        val top = topTemplatesBySales(profits)
        assertEquals(listOf("پرفروش", "سود بالا فروش کم"), top.map { it.label })
    }
}
