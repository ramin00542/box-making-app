package ir.ramin00542.boxmaking.feature.home

import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceData
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceInvoice
import ir.ramin00542.boxmaking.feature.home.domain.model.HomeSummaryCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmallFixes0123Test {

    private fun invoice(
        id: Long,
        total: Long,
        paid: Long,
        status: String,
    ) = FinanceInvoice(
        id = id,
        number = (1000 + id).toString(),
        type = "invoice",
        status = status,
        issuedAt = 1_700_000_000_000 + id,
        dueAt = null,
        customerId = null,
        customerName = "مشتری $id",
        total = total,
        paidAmount = paid,
    )

    @Test
    fun draftIsNotShownAsHavingRemainingAndZeroTotalIsSettled() {
        val summary = HomeSummaryCalculator.from(
            FinanceData(
                invoices = listOf(
                    invoice(1, 100_000, 0, status = "draft"),
                    invoice(2, 0, 0, status = "issued"),
                    invoice(3, 50_000, 0, status = "issued"),
                ),
            ),
            now = 1_700_000_100_000,
        )
        val byId = summary.recentInvoices.associateBy { it.id }
        assertEquals("پیش‌نویس", byId.getValue(1).statusLabel)
        assertTrue(byId.getValue(1).isDraft)
        assertEquals("تسویه شده", byId.getValue(2).statusLabel)
        assertEquals("مانده‌دار", byId.getValue(3).statusLabel)
    }
}
