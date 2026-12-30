package ir.ramin00542.boxmaking.feature.invoices

import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceValidator
import ir.ramin00542.boxmaking.feature.invoices.domain.model.computeTotals
import ir.ramin00542.boxmaking.feature.invoices.domain.model.deriveStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.nextInvoiceNumber
import ir.ramin00542.boxmaking.feature.invoices.domain.repository.InvoiceRepository
import ir.ramin00542.boxmaking.feature.invoices.presentation.edit.InvoiceItemRowState
import ir.ramin00542.boxmaking.feature.invoices.presentation.edit.moveInvoiceRow
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SaveInvoiceResult
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SaveInvoiceUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeInvoiceRepository : InvoiceRepository {
    var saved: Invoice? = null
    override fun observeInvoices(
        query: String,
        status: InvoiceStatus?,
        type: InvoiceType?,
    ): Flow<List<InvoiceListItem>> = flowOf(emptyList())
    override fun observeOpenRemaining(): Flow<Long> = flowOf(0)
    override fun observeInvoice(id: Long): Flow<Invoice?> = flowOf(null)
    override suspend fun getInvoice(id: Long): Invoice? = null
    override suspend fun findByNumber(number: String): Invoice? = null
    override suspend fun suggestNextNumber(): String = "1001"
    override suspend fun saveInvoice(invoice: Invoice): Invoice? {
        saved = invoice.copy(id = 9)
        return saved!!
    }
    override suspend fun deleteInvoice(invoice: Invoice) = Unit
    override suspend fun recordPayment(id: Long, amount: Long) = true
    override suspend fun markPaid(id: Long) = true
    override suspend fun setStatus(id: Long, choice: InvoiceStatus) = true
    override fun observeCustomerOptions(): Flow<List<InvoiceCustomerOption>> =
        flowOf(emptyList())
    override fun observeTemplateOptions(): Flow<List<InvoiceTemplateOption>> =
        flowOf(emptyList())
}

class InvoiceLogicTest {

    private val items = listOf(
        InvoiceItem(description = "جعبه درب‌دار", quantity = 1000, unitPrice = 8500),
        InvoiceItem(description = "چاپ", quantity = 2, unitPrice = 500_000),
    )

    @Test
    fun `totals come from items minus discount and payment`() {
        val totals = computeTotals(items, discount = 500_000, paidAmount = 3_000_000)
        assertEquals(9_500_000L, totals.subtotal)
        assertEquals(9_000_000L, totals.total)
        assertEquals(6_000_000L, totals.remaining)
    }

    @Test
    fun `status derives from payment like the web version`() {
        assertEquals(
            InvoiceStatus.PAID,
            deriveStatus(InvoiceStatus.ISSUED, total = 100, paidAmount = 100),
        )
        assertEquals(
            InvoiceStatus.PARTIAL,
            deriveStatus(InvoiceStatus.ISSUED, total = 100, paidAmount = 40),
        )
        assertEquals(
            InvoiceStatus.ISSUED,
            deriveStatus(InvoiceStatus.ISSUED, total = 100, paidAmount = 0),
        )
        assertEquals(
            InvoiceStatus.DRAFT,
            deriveStatus(InvoiceStatus.DRAFT, total = 100, paidAmount = 100),
        )
        assertEquals(
            InvoiceStatus.CANCELLED,
            deriveStatus(InvoiceStatus.CANCELLED, total = 100, paidAmount = 0),
        )
    }

    @Test
    fun `next number starts at 1001 and follows the largest numeric suffix`() {
        assertEquals("1001", nextInvoiceNumber(emptyList()))
        assertEquals("1002", nextInvoiceNumber(listOf("1001")))
        assertEquals("2051", nextInvoiceNumber(listOf("INV-2050", "1003", "پیش")))
    }

    @Test
    fun `validator rejects overpayment and empty items`() {
        val errors = InvoiceValidator.validate(
            Invoice(
                number = "1001",
                issuedAt = 1,
                discount = 0,
                paidAmount = 200,
                items = listOf(
                    InvoiceItem(description = "جعبه", quantity = 1, unitPrice = 100),
                ),
            ),
        )
        assertTrue("paidAmount" in errors)

        val emptyErrors = InvoiceValidator.validate(
            Invoice(number = "1001", issuedAt = 1, items = emptyList()),
        )
        assertTrue("items" in emptyErrors)
    }

    @Test
    fun `payment validation respects remaining`() {
        assertTrue(InvoiceValidator.validatePayment(0, 100) != null)
        assertTrue(InvoiceValidator.validatePayment(101, 100) != null)
        assertEquals(null, InvoiceValidator.validatePayment(100, 100))
    }

    @Test
    fun `save computes totals and partial status`() = runTest {
        val repository = FakeInvoiceRepository()
        val result = SaveInvoiceUseCase(repository)(
            Invoice(
                number = "1001",
                issuedAt = 1,
                discount = 500_000,
                paidAmount = 3_000_000,
                items = items,
            ),
            InvoiceStatus.ISSUED,
        )
        assertTrue(result is SaveInvoiceResult.Success)
        assertEquals(9_500_000L, repository.saved?.subtotal)
        assertEquals(9_000_000L, repository.saved?.total)
        assertEquals(InvoiceStatus.PARTIAL, repository.saved?.status)
    }

    @Test
    fun `zero total issued invoice is settled`() {
        assertEquals(
            InvoiceStatus.PAID,
            deriveStatus(InvoiceStatus.ISSUED, total = 0, paidAmount = 0),
        )
        assertEquals(
            InvoiceStatus.DRAFT,
            deriveStatus(InvoiceStatus.DRAFT, total = 0, paidAmount = 0),
        )
    }

    @Test
    fun `moving invoice row keeps every row and order`() {
        val rows = listOf(
            InvoiceItemRowState(rowId = 1, description = "الف"),
            InvoiceItemRowState(rowId = 2, description = "ب"),
            InvoiceItemRowState(rowId = 3, description = "ج"),
        )
        assertEquals(
            listOf(2L, 3L, 1L),
            moveInvoiceRow(rows, fromIndex = 0, toIndex = 2).map { it.rowId },
        )
        assertEquals(
            listOf(3L, 1L, 2L),
            moveInvoiceRow(rows, fromIndex = 2, toIndex = 0).map { it.rowId },
        )
        // شاخص نامعتبر و جابه‌جایی به همان جا فهرست را دست نمی‌زند.
        assertEquals(rows, moveInvoiceRow(rows, fromIndex = 0, toIndex = 0))
        assertEquals(rows, moveInvoiceRow(rows, fromIndex = -1, toIndex = 1))
        assertEquals(rows, moveInvoiceRow(rows, fromIndex = 0, toIndex = 9))
    }
}
