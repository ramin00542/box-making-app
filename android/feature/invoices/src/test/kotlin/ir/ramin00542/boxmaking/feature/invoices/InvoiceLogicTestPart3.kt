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
class FakeInvoiceRepositoryPart3 : InvoiceRepository {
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

class InvoiceLogicTestPart3 {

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
    fun `edit form live totals apply surcharge before discount`() {
        val state = InvoiceEditUiState(
            rows = listOf(
                InvoiceItemRowState(
                    description = "جعبه",
                    quantity = "10",
                    unitPrice = "100000",
                ),
            ),
            surchargePercentText = "۷٫۵",
            discount = "50000",
            paidAmount = "200000",
        )
        assertEquals(1_000_000L, state.subtotal)
        assertEquals(75_000L, state.surchargeAmount)
        assertEquals(50_000L, state.discountAmount)
        assertEquals(1_025_000L, state.total)
        assertEquals(825_000L, state.remaining)
    }

    @Test
    fun `quick filter matches unpaid not sent proforma and cancelled`() {
        fun item(
            id: Long,
            type: InvoiceType = InvoiceType.INVOICE,
            status: InvoiceStatus = InvoiceStatus.ISSUED,
            total: Long = 1_000_000,
            paidAmount: Long = 0,
            deliveryStatus: DeliveryStatus = DeliveryStatus.NOT_SENT,
        ) = InvoiceListItem(
            invoice = Invoice(
                id = id,
                number = id.toString(),
                type = type,
                status = status,
                total = total,
                paidAmount = paidAmount,
                deliveryStatus = deliveryStatus,
            ),
            itemCount = 1,
        )

        val issuedUnpaid = item(1)
        val partialUnpaid = item(
            2,
            status = InvoiceStatus.PARTIAL,
            paidAmount = 400_000,
            deliveryStatus = DeliveryStatus.SENT,
        )
        val paid = item(
            3,
            status = InvoiceStatus.PAID,
            paidAmount = 1_000_000,
            deliveryStatus = DeliveryStatus.SENT,
        )
        val draft = item(4, status = InvoiceStatus.DRAFT)
        val proforma = item(5, type = InvoiceType.PROFORMA)
        val cancelled = item(6, status = InvoiceStatus.CANCELLED)
        val all = listOf(issuedUnpaid, partialUnpaid, paid, draft, proforma, cancelled)

        fun ids(filter: InvoiceQuickFilter) =
            all.filterByQuickFilter(filter).map { it.invoice.id }

        assertEquals(listOf(1L, 2L, 3L, 4L, 5L, 6L), ids(InvoiceQuickFilter.ALL))
        // پرداخت نشده: فقط فاکتور صادرشده/مانده‌دار با مانده؛ پیش‌نویس،
        // پیش‌فاکتور، تسویه‌شده و لغوشده نمی‌آیند.
        assertEquals(listOf(1L, 2L), ids(InvoiceQuickFilter.UNPAID))
        // ارسال نشده: لغوشده نمی‌آید، بقیه ارسال‌نشده‌ها می‌آیند.
        assertEquals(listOf(1L, 4L, 5L), ids(InvoiceQuickFilter.NOT_SENT))
        assertEquals(listOf(5L), ids(InvoiceQuickFilter.PROFORMA))
        assertEquals(listOf(6L), ids(InvoiceQuickFilter.CANCELLED))

        // مانده صفر با وضعیت صادرشده پرداخت‌نشده حساب نمی‌شود.
        assertEquals(
            false,
            item(7, paidAmount = 1_000_000).invoice
                .matchesQuickFilter(InvoiceQuickFilter.UNPAID),
        )
    }

    @Test
    fun `unit discount amount and percent change line total`() {
        val amount = InvoiceItem(
            description = "جعبه",
            quantity = 10,
            unitPrice = 100_000,
            unit = "کارتن",
            unitDiscountMode = UnitDiscountMode.AMOUNT,
            unitDiscountValue = 5_000,
        )
        assertEquals(5_000L, amount.unitDiscountAmount)
        assertEquals(950_000L, amount.lineTotal)

        val percent = amount.copy(
            unitDiscountMode = UnitDiscountMode.PERCENT,
            unitDiscountValue = 1_000, // ۱۰ درصد
        )
        assertEquals(10_000L, percent.unitDiscountAmount)
        assertEquals(900_000L, percent.lineTotal)

        // درصد روی فی نیم به بالا گرد می‌شود: ۷٫۵ درصدِ ۹۹۹ می‌شود ۷۵.
        val odd = InvoiceItem(
            description = "جعبه",
            quantity = 1,
            unitPrice = 999,
            unitDiscountMode = UnitDiscountMode.PERCENT,
            unitDiscountValue = 750,
        )
        assertEquals(75L, odd.unitDiscountAmount)
        assertEquals(924L, odd.lineTotal)
    }

    @Test
    fun `full calculation order with surcharge discount fee and vat`() {
        // مثال عددی: ۱۰ کارتن × ۱۰۰٬۰۰۰ با تخفیف واحد ۱۰٪ می‌شود ۹۰۰٬۰۰۰؛
        // درصد اضافه ۱۰٪ می‌شود ۹۰٬۰۰۰؛ تخفیف کل ۴۰٬۰۰۰ کم و هزینه
        // اضافی ۵۰٬۰۰۰ اضافه می‌شود؛ مبنای مالیات ۱٬۰۰۰٬۰۰۰ و مالیات
        // ۱۰٪ می‌شود ۱۰۰٬۰۰۰؛ جمع کل ۱٬۱۰۰٬۰۰۰ تومان.
        val item = InvoiceItem(
            description = "جعبه",
            quantity = 10,
            unitPrice = 100_000,
            unit = "کارتن",
            unitDiscountMode = UnitDiscountMode.PERCENT,
            unitDiscountValue = 1_000,
        )
        val totals = computeTotals(
            items = listOf(item),
            discount = 40_000,
            paidAmount = 100_000,
            surchargeBasisPoints = 1_000,
            extraFee = 50_000,
            vatEnabled = true,
            vatBasisPoints = 1_000,
        )
        assertEquals(900_000L, totals.subtotal)
        assertEquals(90_000L, totals.surchargeAmount)
        assertEquals(50_000L, totals.extraFee)
        assertEquals(1_000_000L, totals.vatBase)
        assertEquals(100_000L, totals.vatAmount)
        assertEquals(1_100_000L, totals.total)
        assertEquals(1_000_000L, totals.remaining)
        assertEquals(false, totals.overflow)
    }

    @Test
    fun `vat off and extra fee only`() {
        val totals = computeTotals(
            items = items,
            discount = 0,
            paidAmount = 0,
            extraFee = 200_000,
            vatEnabled = false,
            vatBasisPoints = 1_000,
        )
        assertEquals(0L, totals.vatAmount)
        assertEquals(9_700_000L, totals.total)

        // مالیات روشن با درصد صفر هم مبلغی اضافه نمی‌کند.
        val zeroVat = computeTotals(
            items = items,
            discount = 0,
            paidAmount = 0,
            vatEnabled = true,
            vatBasisPoints = 0,
        )
        assertEquals(0L, zeroVat.vatAmount)
        assertEquals(9_500_000L, zeroVat.total)
    }

}
