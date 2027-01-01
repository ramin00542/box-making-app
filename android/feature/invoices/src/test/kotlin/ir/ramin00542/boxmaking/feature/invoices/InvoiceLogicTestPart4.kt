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
class FakeInvoiceRepositoryPart4 : InvoiceRepository {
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

class InvoiceLogicTestPart4 {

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
    fun `unit discount and vat validation errors`() {
        val tooMuchAmount = invoiceWith(
            invoiceItems = listOf(
                InvoiceItem(
                    description = "جعبه",
                    quantity = 1,
                    unitPrice = 1_000,
                    unitDiscountMode = UnitDiscountMode.AMOUNT,
                    unitDiscountValue = 1_001,
                ),
            ),
        )
        assertTrue("item-0" in InvoiceValidator.validate(tooMuchAmount))

        val tooMuchPercent = invoiceWith(
            invoiceItems = listOf(
                InvoiceItem(
                    description = "جعبه",
                    quantity = 1,
                    unitPrice = 1_000,
                    unitDiscountMode = UnitDiscountMode.PERCENT,
                    unitDiscountValue = 10_001,
                ),
            ),
        )
        assertTrue("item-0" in InvoiceValidator.validate(tooMuchPercent))

        val negative = invoiceWith(
            invoiceItems = listOf(
                InvoiceItem(
                    description = "جعبه",
                    quantity = 1,
                    unitPrice = 1_000,
                    unitDiscountValue = -1,
                ),
            ),
        )
        assertTrue("item-0" in InvoiceValidator.validate(negative))

        val badVat = invoiceWith().copy(
            vatEnabled = true,
            vatBasisPoints = 10_001,
        )
        assertTrue("vat" in InvoiceValidator.validate(badVat))

        val negativeFee = invoiceWith().copy(extraFee = -1)
        assertTrue("extraFee" in InvoiceValidator.validate(negativeFee))
    }

    @Test
    fun `huge amounts overflow safely with vat and fee`() {
        val huge = listOf(
            InvoiceItem(
                description = "جعبه",
                quantity = Int.MAX_VALUE,
                unitPrice = Long.MAX_VALUE / 2,
            ),
        )
        val totals = computeTotals(
            items = huge,
            discount = 0,
            paidAmount = 0,
            extraFee = Long.MAX_VALUE / 2,
            vatEnabled = true,
            vatBasisPoints = 1_000,
        )
        assertTrue(totals.overflow)
        assertEquals(Long.MAX_VALUE, totals.total)
        assertTrue(
            "form" in InvoiceValidator.validate(
                invoiceWith(invoiceItems = huge).copy(
                    extraFee = Long.MAX_VALUE / 2,
                    vatEnabled = true,
                ),
            ),
        )
    }

    @Test
    fun `مراحل سند از وضعیت و ارسال و پرداخت درمی‌آید`() {
        fun states(invoice: Invoice) =
            invoiceStages(invoice).map { it.state }
        val base = Invoice(number = "1001", total = 1_000L)
        // پیش‌نویس: ثبت مرحله فعلی است.
        assertEquals(
            listOf(
                InvoiceStageState.CURRENT,
                InvoiceStageState.TODO,
                InvoiceStageState.TODO,
                InvoiceStageState.TODO,
            ),
            states(base.copy(status = InvoiceStatus.DRAFT)),
        )
        // صادرشده ارسال‌نشده بدون پرداخت: ارسال مرحله فعلی است.
        assertEquals(
            listOf(
                InvoiceStageState.DONE,
                InvoiceStageState.CURRENT,
                InvoiceStageState.TODO,
                InvoiceStageState.TODO,
            ),
            states(base.copy(status = InvoiceStatus.ISSUED)),
        )
        // ارسال‌شده با پرداخت جزئی: تسویه مرحله فعلی است.
        assertEquals(
            listOf(
                InvoiceStageState.DONE,
                InvoiceStageState.DONE,
                InvoiceStageState.DONE,
                InvoiceStageState.CURRENT,
            ),
            states(
                base.copy(
                    status = InvoiceStatus.PARTIAL,
                    deliveryStatus = DeliveryStatus.SENT,
                    paidAmount = 400L,
                ),
            ),
        )
        // پرداخت کامل بدون ارسال: تسویه تیک دارد و ارسال فعلی است.
        assertEquals(
            listOf(
                InvoiceStageState.DONE,
                InvoiceStageState.CURRENT,
                InvoiceStageState.DONE,
                InvoiceStageState.DONE,
            ),
            states(
                base.copy(
                    status = InvoiceStatus.PAID,
                    paidAmount = 1_000L,
                ),
            ),
        )
        // همه انجام‌شده هیچ مرحله فعلی ندارد.
        assertTrue(
            states(
                base.copy(
                    status = InvoiceStatus.PAID,
                    deliveryStatus = DeliveryStatus.SENT,
                    paidAmount = 1_000L,
                ),
            ).all { it == InvoiceStageState.DONE },
        )
        // لغوشده مرحله فعلی ندارد و پیش‌فاکتور تسویه نمی‌شود.
        assertEquals(
            listOf(
                InvoiceStageState.DONE,
                InvoiceStageState.TODO,
                InvoiceStageState.TODO,
                InvoiceStageState.TODO,
            ),
            states(base.copy(status = InvoiceStatus.CANCELLED)),
        )
        assertEquals(
            InvoiceStageState.TODO,
            invoiceStages(
                base.copy(
                    type = InvoiceType.PROFORMA,
                    status = InvoiceStatus.ISSUED,
                    total = 0L,
                ),
            ).last().state,
        )
        // فاکتور صادرشده جمع صفر تسویه‌شده است.
        assertEquals(
            InvoiceStageState.DONE,
            invoiceStages(
                base.copy(status = InvoiceStatus.ISSUED, total = 0L),
            ).last().state,
        )
        assertEquals(
            listOf("ثبت", "ارسال", "پرداخت جزئی", "تسویه"),
            invoiceStages(base).map { it.label },
        )
    }

}
