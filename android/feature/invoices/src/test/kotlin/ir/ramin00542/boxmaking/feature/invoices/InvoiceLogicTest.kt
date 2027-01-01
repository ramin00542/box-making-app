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
class FakeInvoiceRepository : InvoiceRepository {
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

class InvoiceLogicTest {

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
    fun `totals come from items minus discount and payment`() {
        val totals = computeTotals(items, discount = 500_000, paidAmount = 3_000_000)
        assertEquals(9_500_000L, totals.subtotal)
        assertEquals(0L, totals.surchargeAmount)
        assertEquals(9_000_000L, totals.total)
        assertEquals(6_000_000L, totals.remaining)
    }

    @Test
    fun `surcharge percent applies on subtotal before discount`() {
        // ۷٫۵ درصد روی ۹٬۵۰۰٬۰۰۰ می‌شود ۷۱۲٬۵۰۰ و بعد تخفیف کم می‌شود.
        val totals = computeTotals(
            items,
            discount = 500_000,
            paidAmount = 0,
            surchargeBasisPoints = 750,
        )
        assertEquals(9_500_000L, totals.subtotal)
        assertEquals(712_500L, totals.surchargeAmount)
        assertEquals(9_712_500L, totals.total)
        assertEquals(9_712_500L, totals.remaining)
    }

    @Test
    fun `surcharge amount rounds to whole toman half up`() {
        val odd = listOf(InvoiceItem(description = "جعبه", quantity = 1, unitPrice = 999))
        // ۷٫۵ درصدِ ۹۹۹ می‌شود ۷۴٫۹۲۵ و به ۷۵ گرد می‌شود.
        assertEquals(
            75L,
            computeTotals(odd, 0, 0, surchargeBasisPoints = 750).surchargeAmount,
        )
        val hundred = listOf(InvoiceItem(description = "جعبه", quantity = 1, unitPrice = 100))
        // نیم درصدِ ۱۰۰ می‌شود ۰٫۵ و نیم به بالا گرد می‌شود.
        assertEquals(
            1L,
            computeTotals(hundred, 0, 0, surchargeBasisPoints = 50).surchargeAmount,
        )
        // صفر درصد هیچ مبلغی اضافه نمی‌کند.
        assertEquals(0L, computeTotals(items, 0, 0, surchargeBasisPoints = 0).surchargeAmount)
    }

    @Test
    fun `negative and huge surcharge percent are validation errors`() {
        val negative = InvoiceValidator.validate(invoiceWith(surchargeBasisPoints = -750))
        assertTrue("surcharge" in negative)
        // محاسبه با درصد منفی سرریز یا مبلغ منفی نمی‌سازد.
        assertEquals(
            0L,
            computeTotals(items, 0, 0, surchargeBasisPoints = -750).surchargeAmount,
        )

        val huge = InvoiceValidator.validate(
            invoiceWith(surchargeBasisPoints = MAX_SURCHARGE_BASIS_POINTS + 1),
        )
        assertTrue("surcharge" in huge)
        val atLimit = InvoiceValidator.validate(
            invoiceWith(surchargeBasisPoints = MAX_SURCHARGE_BASIS_POINTS),
        )
        assertTrue("surcharge" !in atLimit)
    }

    @Test
    fun `surcharge computation never overflows`() {
        val big = listOf(
            InvoiceItem(
                description = "جعبه",
                quantity = Int.MAX_VALUE,
                unitPrice = Long.MAX_VALUE / 2,
            ),
        )
        val totals = computeTotals(big, 0, 0, surchargeBasisPoints = Int.MAX_VALUE)
        assertTrue(totals.overflow)
        assertEquals(Long.MAX_VALUE, totals.subtotal)
        assertEquals(Long.MAX_VALUE, totals.total)
        assertTrue(totals.surchargeAmount >= 0)
        assertTrue(totals.remaining >= 0)

        val errors = InvoiceValidator.validate(
            invoiceWith(surchargeBasisPoints = 750, invoiceItems = big),
        )
        assertTrue("form" in errors)
    }

    @Test
    fun `discount may cover subtotal plus surcharge but not more`() {
        // جمع ردیف‌ها ۹٬۵۰۰٬۰۰۰ و درصد اضافه ۷۱۲٬۵۰۰ است؛ تخفیف تا
        // ۱۰٬۲۱۲٬۵۰۰ مجاز است و بیشتر از آن خطاست.
        val covered = InvoiceValidator.validate(
            invoiceWith(surchargeBasisPoints = 750, discount = 10_212_500),
        )
        assertTrue("discount" !in covered)
        val tooMuch = InvoiceValidator.validate(
            invoiceWith(surchargeBasisPoints = 750, discount = 10_212_501),
        )
        assertTrue("discount" in tooMuch)
        // بدون درصد اضافه همان قاعده قبلی برقرار است.
        val plainTooMuch = InvoiceValidator.validate(
            invoiceWith(discount = 9_500_001),
        )
        assertTrue("discount" in plainTooMuch)
    }

    @Test
    fun `surcharge percent text parses persian and latin decimals`() {
        assertEquals(750, parseSurchargePercentText("۷٫۵"))
        assertEquals(750, parseSurchargePercentText("7.5"))
        assertEquals(1000, parseSurchargePercentText("10"))
        assertEquals(0, parseSurchargePercentText("0"))
        assertEquals(-500, parseSurchargePercentText("-5"))
        assertNull(parseSurchargePercentText(""))
        assertNull(parseSurchargePercentText("درصد"))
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
    fun `deleted document number is not reused`() = runTest {
        val repository = FakeInvoiceRepository()
        val suggest = SuggestNextInvoiceNumberUseCase(repository)
        val save = SaveInvoiceUseCase(repository)

        assertEquals("1001", suggest())
        val saved = save(
            invoiceWith().copy(number = suggest()),
            InvoiceStatus.ISSUED,
        )
        assertTrue(saved is SaveInvoiceResult.Success)
        assertEquals("1002", suggest())

        // حذف سند شماره ۱۰۰۱ را آزاد نمی‌کند.
        DeleteInvoiceUseCase(repository)((saved as SaveInvoiceResult.Success).invoice)
        assertEquals("1002", suggest())

        // شماره دستی بزرگ شمارنده را جلو نمی‌برد؛ شماره خودکار از
        // آخرین شماره خودکار ادامه پیدا می‌کند.
        save(invoiceWith().copy(number = "5000"), InvoiceStatus.ISSUED)
        assertEquals("1002", suggest())
    }

    @Test
    fun `validator allows overpayment and rejects empty items`() {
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
        // اضافه‌پرداخت خطا نیست؛ سند تسویه و اضافه‌اش بستانکاری است.
        assertFalse("paidAmount" in errors)

        val emptyErrors = InvoiceValidator.validate(
            Invoice(number = "1001", issuedAt = 1, items = emptyList()),
        )
        assertTrue("items" in emptyErrors)
    }

    @Test
    fun `payment validation allows exact and over payment`() {
        assertTrue(InvoiceValidator.validatePayment(0, 100) != null)
        assertTrue(InvoiceValidator.validatePayment(-1, 100) != null)
        assertEquals(null, InvoiceValidator.validatePayment(100, 100))
        // بیشتر از مانده هم مجاز است و اضافه‌اش بستانکاری می‌شود.
        assertEquals(null, InvoiceValidator.validatePayment(101, 100))
        assertEquals(null, InvoiceValidator.validatePayment(50, 0))
    }

}
