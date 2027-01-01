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
class FakeInvoiceRepositoryPart6 : InvoiceRepository {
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

class InvoiceLogicTestPart6 {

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
    fun `purchase price profit uses net unit price and saturates`() {
        val item = InvoiceItem(
            description = "جعبه",
            quantity = 10,
            unitPrice = 100_000,
            unitDiscountMode = UnitDiscountMode.PERCENT,
            unitDiscountValue = 1_000,
            purchaseUnitPrice = 70_000,
        )
        // فی پس از تخفیف ۹۰٬۰۰۰ و سود واحد ۲۰٬۰۰۰ است.
        assertEquals(90_000L, item.netUnitPrice)
        assertEquals(20_000L, item.unitProfit)
        assertEquals(200_000L, item.lineProfit)
        assertEquals(700_000L, item.purchaseLineCost)

        val unpriced = item.copy(purchaseUnitPrice = null)
        assertNull(unpriced.unitProfit)
        assertNull(unpriced.lineProfit)
        assertNull(unpriced.purchaseLineCost)

        // خرید گران‌تر از فروش سود منفی واقعی می‌دهد و خرید صفر سود
        // کامل قیمت فروش است؛ هیچ‌کدام با «ثبت نشده» یکی نیست.
        assertEquals(-10_000L, item.copy(purchaseUnitPrice = 100_000).unitProfit)
        assertEquals(90_000L, item.copy(purchaseUnitPrice = 0).unitProfit)

        val huge = InvoiceItem(
            description = "جعبه",
            quantity = Int.MAX_VALUE,
            unitPrice = Long.MAX_VALUE,
            purchaseUnitPrice = 0,
        )
        assertEquals(Long.MAX_VALUE, huge.lineProfit)
        assertEquals(
            -Long.MAX_VALUE,
            huge.copy(
                unitPrice = 0,
                purchaseUnitPrice = Long.MAX_VALUE,
            ).lineProfit,
        )
        assertTrue(
            "item-0" in InvoiceValidator.validate(
                invoiceWith(
                    invoiceItems = listOf(item.copy(purchaseUnitPrice = -1)),
                ),
            ),
        )
    }

    @Test
    fun `invoice purchase profit summary distinguishes partial and complete`() {
        val priced = InvoiceItem(
            description = "جعبه",
            quantity = 2,
            unitPrice = 100,
            purchaseUnitPrice = 60,
        )
        val unpriced = InvoiceItem(description = "چاپ", quantity = 1, unitPrice = 50)
        val partial = invoiceWith(invoiceItems = listOf(priced, unpriced))
            .purchaseProfitSummary
        assertEquals(120L, partial.knownPurchaseCost)
        assertEquals(80L, partial.knownItemProfit)
        assertEquals(1, partial.pricedItemCount)
        assertEquals(2, partial.itemCount)
        assertTrue(partial.isPartial)
        assertFalse(partial.isComplete)

        val complete = invoiceWith(invoiceItems = listOf(priced))
            .purchaseProfitSummary
        assertTrue(complete.isComplete)
        assertEquals(80L, complete.knownItemProfit)

        val none = invoiceWith(invoiceItems = listOf(unpriced))
            .purchaseProfitSummary
        assertFalse(none.hasAnyPurchasePrice)
        assertNull(none.knownItemProfit)
    }

    @Test
    fun `multiple extra charges override legacy fee in totals`() {
        val charges = listOf(
            InvoiceExtraCharge(title = "بسته‌بندی", amount = 30_000, sortOrder = 0),
            InvoiceExtraCharge(title = "ارسال", amount = 20_000, sortOrder = 1),
        )
        assertEquals(50_000L, extraChargesTotal(charges, legacyExtraFee = 999))
        assertEquals(999L, extraChargesTotal(emptyList(), legacyExtraFee = 999))

        val totals = computeTotals(
            items = listOf(InvoiceItem(description = "جعبه", quantity = 1, unitPrice = 100_000)),
            discount = 0,
            paidAmount = 0,
            extraFee = 999,
            vatEnabled = true,
            vatBasisPoints = 1_000,
            extraCharges = charges,
        )
        assertEquals(50_000L, totals.extraFee)
        assertEquals(150_000L, totals.vatBase)
        assertEquals(15_000L, totals.vatAmount)
        assertEquals(165_000L, totals.total)

        val invoice = invoiceWith().copy(
            extraFee = 999,
            extraCharges = charges,
        )
        assertEquals(50_000L, invoice.effectiveExtraFee)
        assertFalse("extraFee" in InvoiceValidator.validate(invoice))
        assertTrue(
            "extraCharge-0" in InvoiceValidator.validate(
                invoice.copy(
                    extraCharges = listOf(
                        InvoiceExtraCharge(title = " ", amount = 1),
                    ),
                ),
            ),
        )
        assertTrue(
            "extraCharge-1" in InvoiceValidator.validate(
                invoice.copy(
                    extraCharges = listOf(
                        charges[0],
                        InvoiceExtraCharge(title = "ارسال", amount = -1),
                    ),
                ),
            ),
        )
    }

    @Test
    fun `save stores multiple extra charges and their sum`() = runTest {
        val repository = FakeInvoiceRepositoryPart6()
        val result = SaveInvoiceUseCase(repository)(
            Invoice(
                number = "1001",
                issuedAt = 1,
                items = listOf(
                    InvoiceItem(description = "جعبه", quantity = 1, unitPrice = 100_000),
                ),
                extraFee = 999,
                extraCharges = listOf(
                    InvoiceExtraCharge(title = " ارسال ", amount = 20_000, sortOrder = 5),
                    InvoiceExtraCharge(title = "بسته‌بندی", amount = 30_000, sortOrder = 2),
                ),
            ),
            InvoiceStatus.ISSUED,
        )
        assertTrue(result is SaveInvoiceResult.Success)
        assertEquals(150_000L, repository.saved?.total)
        assertEquals(50_000L, repository.saved?.extraFee)
        assertEquals(
            listOf("بسته‌بندی", "ارسال"),
            repository.saved?.extraCharges?.map { it.title },
        )
        assertEquals(
            listOf(0, 1),
            repository.saved?.extraCharges?.map { it.sortOrder },
        )
    }

}
