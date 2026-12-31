package ir.ramin00542.boxmaking.feature.home

import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceData
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceInvoice
import ir.ramin00542.boxmaking.feature.home.domain.model.HomeSummaryCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeSummaryCalculatorTest {

    private fun invoice(
        id: Long,
        total: Long,
        paid: Long,
        issuedAt: Long,
        type: String = "invoice",
        status: String = "issued",
    ) = FinanceInvoice(
        id = id,
        number = (1000 + id).toString(),
        type = type,
        status = status,
        issuedAt = issuedAt,
        dueAt = null,
        customerId = null,
        customerName = "مشتری $id",
        total = total,
        paidAmount = paid,
    )

    @Test
    fun emptyDataHasNoFakeNumbers() {
        val summary = HomeSummaryCalculator.from(FinanceData(), now = 1_700_000_000_000)
        assertFalse(summary.hasAnyData)
        assertEquals(0L, summary.receivableToman)
        assertEquals("—", summary.settlementPercentLabel)
        assertTrue(summary.recentInvoices.isEmpty())
    }

    @Test
    fun recentInvoicesExcludeProformaAndCancelledAndSortNewestFirst() {
        val now = 1_700_000_000_000
        val data = FinanceData(
            invoices = listOf(
                invoice(1, 100_000, 100_000, now - 3_000, status = "paid"),
                invoice(2, 200_000, 50_000, now - 1_000, status = "partial"),
                invoice(3, 300_000, 0, now, type = "proforma", status = "draft"),
                invoice(4, 400_000, 0, now, status = "cancelled"),
            ),
            expenses = listOf(
                Expense(
                    id = 1,
                    title = "مقوا",
                    amount = 20_000,
                    categoryName = "مقوا و ورق",
                    expenseAt = now,
                ),
            ),
        )
        val summary = HomeSummaryCalculator.from(data, now = now)
        assertTrue(summary.hasAnyData)
        assertEquals(listOf(2L, 1L), summary.recentInvoices.map { it.id })
        assertEquals(150_000L, summary.receivableToman)
        assertEquals("پرداخت جزئی", summary.recentInvoices.first().statusLabel)
        assertEquals("تسویه شده", summary.recentInvoices.last().statusLabel)
    }
}
