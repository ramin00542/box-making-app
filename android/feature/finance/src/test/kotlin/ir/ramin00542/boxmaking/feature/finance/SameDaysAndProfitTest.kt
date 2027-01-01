package ir.ramin00542.boxmaking.feature.finance

import ir.ramin00542.boxmaking.feature.finance.domain.model.previousRange

import ir.ramin00542.boxmaking.core.common.JalaliDate
import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceData
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceInvoice
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceInvoiceItem
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriod
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriodRange
import ir.ramin00542.boxmaking.feature.finance.domain.model.invoiceProfits
import ir.ramin00542.boxmaking.feature.finance.domain.model.monthlyPoints
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * دو تصمیم کاربر: مقایسه با همان روزهای ماه قبل، و جداشدن مالیات و
 * هزینه اضافی از سود فاکتور.
 */
class SameDaysAndProfitTest {

    private val zone: ZoneId = ZoneId.of("Asia/Tehran")

    private fun jalali(year: Int, month: Int, day: Int): Long =
        FinanceCalculator.jalaliToMillis(JalaliDate(year, month, day), zone)

    private fun invoice(
        id: Long = 1,
        total: Long = 1_100_000,
        vat: Long = 100_000,
        extraFee: Long = 50_000,
        issuedAt: Long = jalali(1405, 10, 5),
    ) = FinanceInvoice(
        id = id,
        number = (1000 + id).toString(),
        type = "invoice",
        status = "partial",
        issuedAt = issuedAt,
        dueAt = null,
        customerId = 7,
        customerName = "مشتری الف",
        total = total,
        paidAmount = 0,
        vatAmount = vat,
        extraFee = extraFee,
    )

    @Test
    fun currentMonthComparesWithSameDaysOfPreviousMonth() {
        // روز دهم دی: مبنا ۱۰ روز اول آذر است، نه کل آذر.
        val now = jalali(1405, 10, 10) + 12 * 3_600_000L
        val range = FinanceCalculator.periodRange(
            FinancePeriod.MONTH,
            now,
            zone,
        )
        val previous = FinanceCalculator.previousRange(range, now, zone)
        assertEquals(jalali(1405, 9, 1), previous.startMillis)
        assertEquals(jalali(1405, 9, 11), previous.endMillis)
        assertTrue(previous.label.contains("۱۰ روز اول"))
        assertTrue(previous.label.contains("آذر"))
    }

    @Test
    fun firstDayOfMonthComparesWithFirstDayOfPreviousMonth() {
        val now = jalali(1405, 10, 1) + 12 * 3_600_000L
        val range = FinanceCalculator.monthRange(1405, 10, zone)
        val previous = FinanceCalculator.previousRange(range, now, zone)
        assertEquals(jalali(1405, 9, 1), previous.startMillis)
        assertEquals(jalali(1405, 9, 2), previous.endMillis)
        assertTrue(previous.label.contains("۱ روز اول"))
    }

    @Test
    fun fullPastMonthComparesWithFullPreviousMonth() {
        val now = jalali(1405, 11, 15)
        val range = FinanceCalculator.monthRange(1405, 10, zone)
        val previous = FinanceCalculator.previousRange(range, now, zone)
        assertEquals(jalali(1405, 9, 1), previous.startMillis)
        assertEquals(jalali(1405, 10, 1), previous.endMillis)
    }

    @Test
    fun comparisonNumbersUseSameDaysOnly() {
        // فروش آذر روز پنجم ۵۰۰ هزار و روز بیستم ۹۰۰ هزار است؛ در
        // روز دهم دی فقط فروش ۱۰ روز اول آذر مبنای مقایسه است.
        val data = FinanceData(
            invoices = listOf(
                invoice(id = 1, total = 1_000_000, vat = 0, extraFee = 0, issuedAt = jalali(1405, 10, 5)),
                invoice(id = 2, total = 500_000, vat = 0, extraFee = 0, issuedAt = jalali(1405, 9, 5)),
                invoice(id = 3, total = 900_000, vat = 0, extraFee = 0, issuedAt = jalali(1405, 9, 20)),
            ),
        )
        val now = jalali(1405, 10, 10) + 12 * 3_600_000L
        val comparison = FinanceCalculator.periodComparison(
            data,
            FinanceCalculator.monthRange(1405, 10, zone),
            now,
            zone,
        )
        assertEquals(500_000L, comparison.previousSummary.sales)
        assertEquals(100.0, comparison.salesChangePercent!!, 0.001)
    }

    @Test
    fun todayComparesWithYesterdayAndCustomWithEqualLengthBefore() {
        val now = jalali(1405, 10, 10) + 12 * 3_600_000L
        val today = FinanceCalculator.periodRange(
            FinancePeriod.TODAY,
            now,
            zone,
        )
        val yesterday = FinanceCalculator.previousRange(today, now, zone)
        assertEquals("دیروز", yesterday.label)
        assertEquals(today.startMillis, yesterday.endMillis)

        val custom = FinancePeriodRange(
            label = "بازه دلخواه",
            startMillis = jalali(1405, 10, 10),
            endMillis = jalali(1405, 10, 20),
        )
        val previous = FinanceCalculator.previousRange(custom, now, zone)
        assertEquals("دوره قبل هم‌طول", previous.label)
        assertEquals(custom.startMillis, previous.endMillis)
        assertEquals(
            custom.endMillis - custom.startMillis,
            previous.endMillis - previous.startMillis,
        )
    }

    @Test
    fun monthlyChartCurrentMonthComparesSameDays() {
        val data = FinanceData(
            invoices = listOf(
                invoice(id = 1, total = 1_000_000, vat = 0, extraFee = 0, issuedAt = jalali(1405, 10, 5)),
                invoice(id = 2, total = 500_000, vat = 0, extraFee = 0, issuedAt = jalali(1405, 9, 5)),
                invoice(id = 3, total = 900_000, vat = 0, extraFee = 0, issuedAt = jalali(1405, 9, 20)),
            ),
        )
        val now = jalali(1405, 10, 10) + 12 * 3_600_000L
        val point = FinanceCalculator.monthlyPoints(data, now, zone = zone).last()
        assertEquals(500_000L, point.comparisonSales)
        assertTrue(point.comparisonLabel.contains("۱۰ روز اول"))
    }

    @Test
    fun vatAndExtraFeeAreExcludedFromInvoiceProfit() {
        // مثال عددی سند: جمع کل ۱٬۱۰۰٬۰۰۰، مالیات ۱۰۰٬۰۰۰ و هزینه
        // اضافی ۵۰٬۰۰۰؛ فروش جعبه ۹۵۰٬۰۰۰ است. خرج وصل‌شده
        // ۲۰۰٬۰۰۰، پس سود ۷۵۰٬۰۰۰ می‌شود، نه ۹۰۰٬۰۰۰.
        val data = FinanceData(
            invoices = listOf(invoice()),
            expenses = listOf(
                Expense(
                    id = 1,
                    title = "مقوا",
                    amount = 200_000,
                    categoryName = "مقوا و ورق",
                    expenseAt = jalali(1405, 10, 6),
                    invoiceId = 1,
                ),
            ),
        )
        val profit = FinanceCalculator.invoiceProfits(data).single()
        assertEquals(950_000L, profit.sales)
        assertEquals(750_000L, profit.profit)
        assertEquals(1_100_000L, profit.total)
        assertEquals(100_000L, profit.vatAmount)
        assertEquals(50_000L, profit.extraFee)
    }

    @Test
    fun vatAndExtraFeeExcludedWithPurchasePriceToo() {
        // با قیمت خرید هم سود فقط از فروش جعبه است: فروش جعبه
        // ۹۵۰٬۰۰۰ منهای هزینه خرید ۶۰۰٬۰۰۰ می‌شود ۳۵۰٬۰۰۰.
        val data = FinanceData(
            invoices = listOf(invoice()),
            items = listOf(
                FinanceInvoiceItem(
                    invoiceId = 1,
                    templateId = null,
                    lineTotal = 900_000,
                    quantity = 10,
                    netUnitPrice = 90_000,
                    purchaseUnitPrice = 60_000,
                ),
            ),
        )
        val profit = FinanceCalculator.invoiceProfits(data).single()
        assertEquals(350_000L, profit.profit)
    }

    @Test
    fun periodSalesAndProfitExcludeVatAndExtraFee() {
        val data = FinanceData(
            invoices = listOf(invoice()),
            expenses = listOf(
                Expense(
                    id = 1,
                    title = "اجاره",
                    amount = 100_000,
                    categoryName = "اجاره",
                    expenseAt = jalali(1405, 10, 6),
                ),
            ),
        )
        val summary = FinanceCalculator.summary(
            data,
            FinanceCalculator.monthRange(1405, 10, zone),
        )
        assertEquals(950_000L, summary.sales)
        assertEquals(850_000L, summary.netProfit)
        assertEquals(100_000L, summary.vatAmount)
        assertEquals(50_000L, summary.extraFees)
    }
}
