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
class FakeInvoiceRepositoryPart5 : InvoiceRepository {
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

class InvoiceLogicTestPart5 {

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
    fun `پرداخت اولیه و تغییر پرداخت‌شده ردیف دفتر می‌گیرد`() {
        // سند تازه با پرداخت اولیه: یک ردیف نقدی در تاریخ صدور.
        val initial = paymentLedgerAdjustments(
            isNew = true,
            existingPaidAmount = 0,
            ledgerSum = 0,
            newPaidAmount = 400_000,
            issuedAt = 1_000,
            now = 9_000,
        )
        assertEquals(1, initial.size)
        assertEquals(400_000L, initial[0].amount)
        assertEquals(PaymentType.CASH, initial[0].type)
        assertEquals(1_000L, initial[0].paidAt)

        // سند قدیمی پرداخت ۱۰۰ دارد ولی دفترش ۶۰ است و کاربر پرداخت
        // را ۱۲۰ می‌کند: شکاف قدیمی ۴۰ در تاریخ صدور و افزایش تازه
        // ۲۰ امروز؛ جمع دفتر دقیقاً ۱۲۰ می‌شود و دوباره شمرده نمی‌شود.
        val edited = paymentLedgerAdjustments(
            isNew = false,
            existingPaidAmount = 100,
            ledgerSum = 60,
            newPaidAmount = 120,
            issuedAt = 1_000,
            now = 9_000,
        )
        assertEquals(listOf(40L, 20L), edited.map { it.amount })
        assertEquals(PaymentType.ADJUSTMENT, edited[0].type)
        assertEquals(1_000L, edited[0].paidAt)
        assertEquals(9_000L, edited[1].paidAt)
        assertEquals(120L, 60L + edited.sumOf { it.amount })

        // کم‌کردن پرداخت‌شده تعدیل منفی امروز می‌سازد.
        val reduced = paymentLedgerAdjustments(
            isNew = false,
            existingPaidAmount = 100,
            ledgerSum = 100,
            newPaidAmount = 70,
            issuedAt = 1_000,
            now = 9_000,
        )
        assertEquals(listOf(-30L), reduced.map { it.amount })
        assertEquals(PaymentType.ADJUSTMENT, reduced[0].type)

        // بدون تغییر و بدون شکاف هیچ ردیفی ساخته نمی‌شود.
        assertTrue(
            paymentLedgerAdjustments(
                isNew = false,
                existingPaidAmount = 100,
                ledgerSum = 100,
                newPaidAmount = 100,
                issuedAt = 1_000,
                now = 9_000,
            ).isEmpty(),
        )
    }

    @Test
    fun `ترکیب ناسازگار نوع وضعیت ارسال و پرداخت بسته است`() {
        // پیش‌فاکتور صادرشده پرداخت نمی‌گیرد.
        assertTrue(
            "paidAmount" in invoiceCombinationErrors(
                type = InvoiceType.PROFORMA,
                statusChoice = InvoiceStatus.ISSUED,
                deliveryStatus = DeliveryStatus.NOT_SENT,
                paidAmount = 100,
                existing = null,
            ),
        )
        // سند پرداخت‌شده به لغوشده یا پیش‌فاکتور برنمی‌گردد.
        val paidInvoice = invoiceWith(paidAmount = 100).copy(
            id = 3,
            status = InvoiceStatus.PARTIAL,
            total = 1_000,
        )
        assertTrue(
            "paidAmount" in invoiceCombinationErrors(
                type = InvoiceType.INVOICE,
                statusChoice = InvoiceStatus.CANCELLED,
                deliveryStatus = DeliveryStatus.NOT_SENT,
                paidAmount = 100,
                existing = paidInvoice,
            ),
        )
        assertTrue(
            "paidAmount" in invoiceCombinationErrors(
                type = InvoiceType.PROFORMA,
                statusChoice = InvoiceStatus.DRAFT,
                deliveryStatus = DeliveryStatus.NOT_SENT,
                paidAmount = 100,
                existing = paidInvoice,
            ),
        )
        // پیش‌نویس ارسال‌شده نمی‌شود.
        assertTrue(
            "deliveryStatus" in invoiceCombinationErrors(
                type = InvoiceType.INVOICE,
                statusChoice = InvoiceStatus.DRAFT,
                deliveryStatus = DeliveryStatus.SENT,
                paidAmount = 0,
                existing = null,
            ),
        )
        // داده قدیمی ناسازگار بدون بدترشدن ویرایش و کم‌کردن پرداخت
        // مجاز است تا کاربر خودش اصلاحش کند.
        val legacyProforma = paidInvoice.copy(
            type = InvoiceType.PROFORMA,
            status = InvoiceStatus.ISSUED,
        )
        assertTrue(
            invoiceCombinationErrors(
                type = InvoiceType.PROFORMA,
                statusChoice = InvoiceStatus.ISSUED,
                deliveryStatus = DeliveryStatus.NOT_SENT,
                paidAmount = 50,
                existing = legacyProforma,
            ).isEmpty(),
        )
        // ولی بیشترکردن پرداخت همان سند قدیمی بسته است.
        assertTrue(
            "paidAmount" in invoiceCombinationErrors(
                type = InvoiceType.PROFORMA,
                statusChoice = InvoiceStatus.ISSUED,
                deliveryStatus = DeliveryStatus.NOT_SENT,
                paidAmount = 150,
                existing = legacyProforma,
            ),
        )
        // فقط فاکتور صادرشده پرداخت تازه می‌گیرد.
        assertTrue(paidInvoice.canAcceptPayment())
        assertFalse(legacyProforma.canAcceptPayment())
    }

    @Test
    fun `درصد پرداخت یک واحد کم و صد دروغین نمی‌شود`() {
        assertEquals(29, paidPercentInt(29, 100))
        assertEquals(99, paidPercentInt(9_999, 10_000))
        assertEquals(100, paidPercentInt(100, 100))
        assertEquals(0, paidPercentInt(0, 100))
        assertEquals(50, paidPercentInt(1, 2))
    }

    @Test
    fun `جمع زنده ریالی همان جمع ذخیره‌شده تومانی است`() {
        // فی ۱٬۰۱۰ ریال با تخفیف واحد ۵۰٪: ذخیره تومانی فی ۱۰۱ و
        // تخفیف ۵۱ و جمع ۵۰ تومان است؛ جمع زنده باید ۵۰۰ ریال باشد،
        // نه ۵۰۵ ریالِ گردکردن روی مبلغ ریالی.
        val state = InvoiceEditUiState(
            currencyUnit = CurrencyUnit.RIAL,
            rows = listOf(
                InvoiceItemRowState(
                    description = "جعبه",
                    quantity = "1",
                    unitPrice = "1010",
                    unitDiscountMode = UnitDiscountMode.PERCENT,
                    unitDiscountText = "50",
                ),
            ),
        )
        assertEquals(500L, state.total)
        assertEquals(500L, state.remaining)
    }

    @Test
    fun `پیش‌نویس فرم فاکتور سالم برمی‌گردد`() {
        val state = InvoiceEditUiState(
            invoiceId = 7,
            number = "1001",
            type = InvoiceType.PROFORMA,
            statusChoice = InvoiceStatus.DRAFT,
            customerId = 3,
            customerName = "مشتری: الف\nخط دوم",
            issuedAtMillis = 123_456,
            dueAtMillis = 234_567,
            rows = listOf(
                InvoiceItemRowState(
                    templateId = 9,
                    description = "جعبه: درب‌دار",
                    quantity = "10",
                    unitPrice = "8500",
                    unit = "کارتن",
                    unitDiscountMode = UnitDiscountMode.PERCENT,
                    unitDiscountText = "7.5",
                ),
            ),
            discount = "1000",
            surchargePercentText = "7.5",
            deliveryStatus = DeliveryStatus.SENT,
            paidAmount = "500",
            notes = "یادداشت",
            printNotes = "چاپی",
            extraFee = "200",
            vatEnabled = true,
            vatPercentText = "10",
        )
        val restored = decodeInvoiceDraft(
            encodeInvoiceDraft(state),
            InvoiceEditUiState(invoiceId = 7),
        )!!
        assertEquals(state.number, restored.number)
        assertEquals(state.type, restored.type)
        assertEquals(state.statusChoice, restored.statusChoice)
        assertEquals(state.customerId, restored.customerId)
        assertEquals(state.customerName, restored.customerName)
        assertEquals(state.issuedAtMillis, restored.issuedAtMillis)
        assertEquals(state.dueAtMillis, restored.dueAtMillis)
        assertEquals(state.rows[0].description, restored.rows[0].description)
        assertEquals(state.rows[0].templateId, restored.rows[0].templateId)
        assertEquals(state.paidAmount, restored.paidAmount)
        assertEquals(state.deliveryStatus, restored.deliveryStatus)
        assertEquals(state.vatEnabled, restored.vatEnabled)
        assertNull(decodeInvoiceDraft("خراب", InvoiceEditUiState()))
    }

}
