package ir.ramin00542.boxmaking.feature.invoices

import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.INVOICE_NUMBER_COUNTER_BASE
import ir.ramin00542.boxmaking.core.common.invoiceCounterAfterSave
import ir.ramin00542.boxmaking.core.common.nextInvoiceNumberFromCounter
import ir.ramin00542.boxmaking.feature.invoices.domain.model.CustomerCreditSummary
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceExtraCharge
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoicePayment
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStageState
import ir.ramin00542.boxmaking.feature.invoices.domain.model.invoiceStages
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceValidator
import ir.ramin00542.boxmaking.feature.invoices.domain.model.MAX_SURCHARGE_BASIS_POINTS
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.UnitDiscountMode
import ir.ramin00542.boxmaking.feature.invoices.domain.model.canAcceptPayment
import ir.ramin00542.boxmaking.feature.invoices.domain.model.customerCreditSummary
import ir.ramin00542.boxmaking.feature.invoices.domain.model.extraChargesTotal
import ir.ramin00542.boxmaking.feature.invoices.domain.model.computeTotals
import ir.ramin00542.boxmaking.feature.invoices.domain.model.invoiceCombinationErrors
import ir.ramin00542.boxmaking.feature.invoices.domain.model.paidPercentInt
import ir.ramin00542.boxmaking.feature.invoices.domain.model.paymentLedgerAdjustments
import ir.ramin00542.boxmaking.feature.invoices.domain.model.deriveStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.nextInvoiceNumber
import ir.ramin00542.boxmaking.feature.invoices.domain.model.parseSurchargePercentText
import ir.ramin00542.boxmaking.feature.invoices.domain.repository.InvoiceRepository
import ir.ramin00542.boxmaking.feature.invoices.presentation.edit.InvoiceEditUiState
import ir.ramin00542.boxmaking.feature.invoices.presentation.edit.InvoiceItemRowState
import ir.ramin00542.boxmaking.feature.invoices.presentation.list.InvoiceQuickFilter
import ir.ramin00542.boxmaking.feature.invoices.presentation.list.filterByQuickFilter
import ir.ramin00542.boxmaking.feature.invoices.presentation.list.matchesQuickFilter
import ir.ramin00542.boxmaking.feature.invoices.presentation.edit.surchargeBasisPointsToText
import ir.ramin00542.boxmaking.feature.invoices.presentation.edit.decodeInvoiceDraft
import ir.ramin00542.boxmaking.feature.invoices.presentation.edit.encodeInvoiceDraft
import ir.ramin00542.boxmaking.feature.invoices.presentation.edit.moveInvoiceRow
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ApplyCustomerCreditUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.DeleteInvoiceUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.IssueInvoiceUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.MarkInvoicePaidUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.RecordPaymentResult
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.RecordPaymentUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.RevertInvoiceToProformaUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SaveInvoiceResult
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SaveInvoiceUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SetDeliveryStatusUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SuggestNextInvoiceNumberUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Repository جعلی با همان قرارداد شمارنده ماندگار: شماره بعدی از شمارنده
 * می‌آید، ذخیره سند شمارنده را جلو می‌برد و حذف سند آن را آزاد نمی‌کند.
 */
class FakeInvoiceRepositoryPart2 : InvoiceRepository {
    var saved: Invoice? = null

    var counter: Long = INVOICE_NUMBER_COUNTER_BASE

    val documents = mutableMapOf<Long, Invoice>()

    private var nextId = 9L

    var lastPaymentCall: List<Any?>? = null

    var lastMarkPaidCall: List<Any?>? = null

    var issuedId: Long? = null

    var revertedId: Long? = null

    var deliveryCall: Pair<Long, DeliveryStatus>? = null

    var creditSummary = CustomerCreditSummary(customerId = 7)

    var lastApplyCreditCall: List<Any?>? = null

    var applyCreditResult = true

    override fun observeInvoices(
        query: String,
        status: InvoiceStatus?,
        type: InvoiceType?,
    ): Flow<List<InvoiceListItem>> = flowOf(emptyList())
    override fun observeOpenRemaining(): Flow<Long> = flowOf(0)
    override fun observeInvoice(id: Long): Flow<Invoice?> = flowOf(documents[id])
    override suspend fun getInvoice(id: Long): Invoice? = documents[id]
    override suspend fun findByNumber(number: String): Invoice? =
        documents.values.firstOrNull { it.number == number }
    override suspend fun suggestNextNumber(): String =
        nextInvoiceNumberFromCounter(counter)
    override suspend fun saveInvoice(invoice: Invoice): Invoice? {
        val toSave = if (invoice.id == 0L) invoice.copy(id = nextId++) else invoice
        documents[toSave.id] = toSave
        counter = invoiceCounterAfterSave(counter, toSave.number)
        saved = toSave
        return toSave
    }
    override suspend fun deleteInvoice(invoice: Invoice) {
        documents.remove(invoice.id)
    }
    override suspend fun recordPayment(
        id: Long,
        amount: Long,
        type: PaymentType,
        checkNumber: String?,
        checkDueAt: Long?,
        paidAt: Long,
    ): Boolean {
        lastPaymentCall = listOf(id, amount, type, checkNumber, checkDueAt, paidAt)
        return true
    }
    override suspend fun markPaid(
        id: Long,
        type: PaymentType,
        checkNumber: String?,
        checkDueAt: Long?,
        paidAt: Long,
    ): Boolean {
        lastMarkPaidCall = listOf(id, type, checkNumber, checkDueAt, paidAt)
        return true
    }
    override suspend fun setStatus(id: Long, choice: InvoiceStatus) = true
    override suspend fun issueInvoice(id: Long, issuedAt: Long): Boolean {
        issuedId = id
        return true
    }
    override suspend fun revertToProforma(id: Long): Boolean {
        revertedId = id
        return true
    }
    override suspend fun setDeliveryStatus(
        id: Long,
        deliveryStatus: DeliveryStatus,
    ): Boolean {
        deliveryCall = id to deliveryStatus
        return true
    }
    override suspend fun setReceiptPhotoPath(id: Long, photoPath: String?) = true
    override fun observeCustomerCredit(
        customerId: Long?,
    ): Flow<CustomerCreditSummary> = flowOf(creditSummary)
    override suspend fun getCustomerCredit(
        customerId: Long?,
    ): CustomerCreditSummary = creditSummary
    override suspend fun applyCustomerCredit(
        invoiceId: Long,
        amount: Long,
        paidAt: Long,
    ): Boolean {
        lastApplyCreditCall = listOf(invoiceId, amount, paidAt)
        return applyCreditResult
    }
    override fun observeCustomerExportInfo(
        customerId: Long?,
    ): Flow<InvoiceCustomerExportInfo> =
        flowOf(InvoiceCustomerExportInfo())

    override fun observeCustomerOptions(): Flow<List<InvoiceCustomerOption>> =
        flowOf(emptyList())
    override fun observeTemplateOptions(): Flow<List<InvoiceTemplateOption>> =
        flowOf(emptyList())
    override suspend fun addQuickCustomer(name: String): InvoiceCustomerOption? =
        if (name.isBlank()) {
            null
        } else {
            InvoiceCustomerOption(id = 42, name = name, brand = null)
        }
}

class InvoiceLogicTestPart2 {

    private val items = listOf(
        InvoiceItem(description = "جعبه درب‌دار", quantity = 1000, unitPrice = 8500),
        InvoiceItem(description = "چاپ", quantity = 2, unitPrice = 500_000),
    )

    private fun invoiceWith(
        surchargeBasisPoints: Int = 0,
        discount: Long = 0,
        paidAmount: Long = 0,
        invoiceItems: List<InvoiceItem> = items,
    ) = Invoice(
        number = "1001",
        issuedAt = 1,
        discount = discount,
        paidAmount = paidAmount,
        surchargeBasisPoints = surchargeBasisPoints,
        items = invoiceItems,
    )

    private fun creditInvoice(
        id: Long,
        total: Long,
        paid: Long,
        customerId: Long? = 7,
        status: InvoiceStatus = InvoiceStatus.PAID,
        type: InvoiceType = InvoiceType.INVOICE,
    ) = Invoice(
        id = id,
        number = (1000 + id).toString(),
        type = type,
        status = status,
        issuedAt = 1,
        customerId = customerId,
        total = total,
        paidAmount = paid,
    )

    @Test
    fun `check payment needs number and due date`() {
        assertTrue(
            InvoiceValidator.validatePayment(
                100, 100, PaymentType.CHECK, checkNumber = null, checkDueAt = 9,
            ) != null,
        )
        assertTrue(
            InvoiceValidator.validatePayment(
                100, 100, PaymentType.CHECK, checkNumber = "  ", checkDueAt = 9,
            ) != null,
        )
        assertTrue(
            InvoiceValidator.validatePayment(
                100, 100, PaymentType.CHECK, checkNumber = "12345", checkDueAt = null,
            ) != null,
        )
        assertEquals(
            null,
            InvoiceValidator.validatePayment(
                100, 100, PaymentType.CHECK, checkNumber = "12345", checkDueAt = 9,
            ),
        )
        // نقدی و کارت‌به‌کارت شماره و سررسید چک نمی‌خواهند.
        assertEquals(
            null,
            InvoiceValidator.validatePayment(
                100, 100, PaymentType.CASH, checkNumber = null, checkDueAt = null,
            ),
        )
        assertEquals(
            null,
            InvoiceValidator.validatePayment(
                100, 100, PaymentType.TRANSFER, checkNumber = null, checkDueAt = null,
            ),
        )
    }

    @Test
    fun `record payment passes type and check details to repository`() = runTest {
        val repository = FakeInvoiceRepositoryPart2()
        val invoice = invoiceWith().copy(
            id = 5,
            status = InvoiceStatus.ISSUED,
            total = 1_000_000,
            paidAmount = 400_000,
        )
        val missingCheck = RecordPaymentUseCase(repository)(
            invoice,
            amount = 100_000,
            type = PaymentType.CHECK,
            checkNumber = null,
            checkDueAt = 9_000,
            paidAt = 5_000,
        )
        assertTrue(missingCheck is RecordPaymentResult.Invalid)
        assertNull(repository.lastPaymentCall)

        val ok = RecordPaymentUseCase(repository)(
            invoice,
            amount = 100_000,
            type = PaymentType.CHECK,
            checkNumber = " 12345 ",
            checkDueAt = 9_000,
            paidAt = 5_000,
        )
        assertTrue(ok is RecordPaymentResult.Success)
        assertEquals(
            listOf(5L, 100_000L, PaymentType.CHECK, "12345", 9_000L, 5_000L),
            repository.lastPaymentCall,
        )
    }

    @Test
    fun `mark paid validates check details and passes type`() = runTest {
        val repository = FakeInvoiceRepositoryPart2()
        val invalid = MarkInvoicePaidUseCase(repository)(
            id = 5,
            type = PaymentType.CHECK,
            checkNumber = "12345",
            checkDueAt = null,
            paidAt = 5_000,
        )
        assertTrue(invalid is RecordPaymentResult.Invalid)
        assertNull(repository.lastMarkPaidCall)

        val ok = MarkInvoicePaidUseCase(repository)(
            id = 5,
            type = PaymentType.TRANSFER,
            paidAt = 5_000,
        )
        assertTrue(ok is RecordPaymentResult.Success)
        assertEquals(
            listOf(5L, PaymentType.TRANSFER, null, null, 5_000L),
            repository.lastMarkPaidCall,
        )
    }

    @Test
    fun `issue revert and delivery status delegate to repository`() = runTest {
        val repository = FakeInvoiceRepositoryPart2()
        assertTrue(IssueInvoiceUseCase(repository)(5, issuedAt = 7_000))
        assertEquals(5L, repository.issuedId)
        assertTrue(RevertInvoiceToProformaUseCase(repository)(5))
        assertEquals(5L, repository.revertedId)
        assertTrue(SetDeliveryStatusUseCase(repository)(5, DeliveryStatus.SENT))
        assertEquals(5L to DeliveryStatus.SENT, repository.deliveryCall)
    }

    @Test
    fun `payment and delivery enums round trip values`() {
        assertEquals(PaymentType.CASH, PaymentType.fromValue("cash"))
        assertEquals(PaymentType.TRANSFER, PaymentType.fromValue("transfer"))
        assertEquals(PaymentType.CHECK, PaymentType.fromValue("check"))
        assertEquals(PaymentType.CREDIT, PaymentType.fromValue("credit"))
        assertEquals("بستانکاری", PaymentType.CREDIT.label)
        assertFalse(PaymentType.CREDIT in PaymentType.selectable)
        assertFalse(PaymentType.CREDIT.countsAsReceived)
        assertNull(PaymentType.fromValue(null))
        assertNull(PaymentType.fromValue("unknown"))
        assertEquals(DeliveryStatus.NOT_SENT, DeliveryStatus.fromValue("not_sent"))
        assertEquals(DeliveryStatus.SENT, DeliveryStatus.fromValue("sent"))
        assertEquals(DeliveryStatus.NOT_SENT, DeliveryStatus.fromValue(null))
        assertEquals(DeliveryStatus.NOT_SENT, DeliveryStatus.fromValue("unknown"))
    }

    @Test
    fun `save computes totals and partial status`() = runTest {
        val repository = FakeInvoiceRepositoryPart2()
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
    fun `save stores surcharge amount from percent`() = runTest {
        val repository = FakeInvoiceRepositoryPart2()
        val result = SaveInvoiceUseCase(repository)(
            invoiceWith(
                surchargeBasisPoints = 750,
                discount = 500_000,
                paidAmount = 3_000_000,
            ),
            InvoiceStatus.ISSUED,
        )
        assertTrue(result is SaveInvoiceResult.Success)
        assertEquals(712_500L, repository.saved?.surchargeAmount)
        assertEquals(9_712_500L, repository.saved?.total)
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

    @Test
    fun `surcharge basis points format as persian decimal text and parse back`() {
        assertEquals("", surchargeBasisPointsToText(0))
        assertEquals("۷٫۵", surchargeBasisPointsToText(750))
        assertEquals("۱۰", surchargeBasisPointsToText(1_000))
        assertEquals("۰٫۲۵", surchargeBasisPointsToText(25))
        assertEquals(750, parseSurchargePercentText(surchargeBasisPointsToText(750)))
    }

}
