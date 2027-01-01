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
class FakeInvoiceRepositoryPart7 : InvoiceRepository {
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

class InvoiceLogicTestPart7 {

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
    fun `customer credit from overpayment application and deletion`() {
        val overpaid = creditInvoice(id = 1, total = 100_000, paid = 150_000)
        val open = creditInvoice(
            id = 2,
            total = 80_000,
            paid = 0,
            status = InvoiceStatus.ISSUED,
        )
        val cash = InvoicePayment(
            id = 1,
            invoiceId = 1,
            amount = 150_000,
            type = PaymentType.CASH,
            paidAt = 2,
        )
        // پرداخت دقیق بستانکاری نمی‌سازد و اضافه‌پرداخت می‌سازد.
        val exact = customerCreditSummary(
            7,
            listOf(creditInvoice(id = 1, total = 100_000, paid = 100_000)),
            listOf(cash.copy(amount = 100_000)),
        )
        assertEquals(0L, exact.availableCredit)
        assertEquals(0L, exact.balance)

        val beforeApply = customerCreditSummary(
            7,
            listOf(overpaid, open),
            listOf(cash),
        )
        assertEquals(50_000L, beforeApply.overpaidAmount)
        assertEquals(50_000L, beforeApply.availableCredit)
        // مانده: جمع صادرشده ۱۸۰ منهای پرداخت غیربستانکاری ۱۵۰.
        assertEquals(30_000L, beforeApply.balance)

        val creditPayment = InvoicePayment(
            id = 2,
            invoiceId = 2,
            amount = 50_000,
            type = PaymentType.CREDIT,
            paidAt = 3,
        )
        val appliedOpen = open.copy(
            paidAmount = 50_000,
            status = InvoiceStatus.PARTIAL,
        )
        val afterApply = customerCreditSummary(
            7,
            listOf(overpaid, appliedOpen),
            listOf(cash, creditPayment),
        )
        assertEquals(0L, afterApply.availableCredit)
        assertEquals(50_000L, afterApply.creditAppliedAmount)
        // بستانکاری در مانده مشتری پول تازه نیست؛ مانده همان ۳۰ است
        // و مانده خود فاکتور دوم ۳۰ شده است.
        assertEquals(30_000L, afterApply.balance)
        assertEquals(30_000L, appliedOpen.remaining)

        // حذف پرداخت بستانکاری، بستانکاری قابل اعمال را برمی‌گرداند.
        val afterCreditDelete = customerCreditSummary(
            7,
            listOf(overpaid, open),
            listOf(cash),
        )
        assertEquals(50_000L, afterCreditDelete.availableCredit)

        // حذف فاکتور اضافه‌پرداخت‌شده بستانکاری را از بین می‌برد و
        // اعمال‌شده قبلی عدد منفی نمی‌سازد.
        val afterSourceDelete = customerCreditSummary(
            7,
            listOf(appliedOpen),
            listOf(creditPayment),
        )
        assertEquals(0L, afterSourceDelete.availableCredit)
        assertEquals(80_000L, afterSourceDelete.balance)

        // ویرایش مبلغ پرداخت نقدی مانده و بستانکاری را از نو می‌سازد.
        val edited = customerCreditSummary(
            7,
            listOf(overpaid.copy(paidAmount = 120_000), open),
            listOf(cash.copy(amount = 120_000)),
        )
        assertEquals(20_000L, edited.availableCredit)
        assertEquals(60_000L, edited.balance)

        // پیش‌فاکتور و سند مشتری دیگر در حساب این مشتری نمی‌آیند.
        val excluded = customerCreditSummary(
            7,
            listOf(
                overpaid.copy(type = InvoiceType.PROFORMA),
                overpaid.copy(id = 3, customerId = 8),
            ),
            listOf(cash),
        )
        assertEquals(0L, excluded.availableCredit)
        assertEquals(0L, excluded.balance)
    }

    @Test
    fun `record overpayment and reject credit as ordinary payment`() = runTest {
        val repository = FakeInvoiceRepositoryPart7()
        val invoice = creditInvoice(
            id = 5,
            total = 100_000,
            paid = 90_000,
            status = InvoiceStatus.PARTIAL,
        )
        val over = RecordPaymentUseCase(repository)(
            invoice,
            amount = 30_000,
            type = PaymentType.CASH,
            paidAt = 5_000,
        )
        assertTrue(over is RecordPaymentResult.Success)
        assertEquals(
            listOf(5L, 30_000L, PaymentType.CASH, null, null, 5_000L),
            repository.lastPaymentCall,
        )
        val credit = RecordPaymentUseCase(repository)(
            invoice,
            amount = 10_000,
            type = PaymentType.CREDIT,
            paidAt = 5_000,
        )
        assertTrue(credit is RecordPaymentResult.Invalid)
    }

    @Test
    fun `apply customer credit validates available and remaining`() = runTest {
        val repository = FakeInvoiceRepositoryPart7()
        repository.creditSummary = CustomerCreditSummary(
            customerId = 7,
            availableCredit = 40_000,
            balance = 10_000,
        )
        val invoice = creditInvoice(
            id = 5,
            total = 100_000,
            paid = 70_000,
            status = InvoiceStatus.PARTIAL,
        )
        val tooMuchCredit = ApplyCustomerCreditUseCase(repository)(
            invoice,
            amount = 40_001,
            paidAt = 6_000,
        )
        assertTrue(tooMuchCredit is RecordPaymentResult.Invalid)
        assertNull(repository.lastApplyCreditCall)

        val ok = ApplyCustomerCreditUseCase(repository)(
            invoice,
            amount = 30_000,
            paidAt = 6_000,
        )
        assertTrue(ok is RecordPaymentResult.Success)
        assertEquals(listOf(5L, 30_000L, 6_000L), repository.lastApplyCreditCall)

        // سقف مانده جدا از سقف بستانکاری بررسی می‌شود.
        repository.creditSummary = repository.creditSummary.copy(
            availableCredit = 90_000,
        )
        val tooMuchRemaining = ApplyCustomerCreditUseCase(repository)(
            invoice,
            amount = 30_001,
            paidAt = 6_000,
        )
        assertTrue(tooMuchRemaining is RecordPaymentResult.Invalid)
    }

    @Test
    fun `reducing paid amount reverses applied credit first`() {
        val rows = paymentLedgerAdjustments(
            isNew = false,
            existingPaidAmount = 50_000,
            ledgerSum = 50_000,
            newPaidAmount = 20_000,
            issuedAt = 1_000,
            now = 9_000,
            existingCreditAmount = 50_000,
        )
        assertEquals(1, rows.size)
        assertEquals(PaymentType.CREDIT, rows[0].type)
        assertEquals(-30_000L, rows[0].amount)

        val beyondCredit = paymentLedgerAdjustments(
            isNew = false,
            existingPaidAmount = 80_000,
            ledgerSum = 80_000,
            newPaidAmount = 10_000,
            issuedAt = 1_000,
            now = 9_000,
            existingCreditAmount = 50_000,
        )
        assertEquals(
            listOf(PaymentType.CREDIT, PaymentType.ADJUSTMENT),
            beyondCredit.map { it.type },
        )
        assertEquals(listOf(-50_000L, -20_000L), beyondCredit.map { it.amount })
    }

}
