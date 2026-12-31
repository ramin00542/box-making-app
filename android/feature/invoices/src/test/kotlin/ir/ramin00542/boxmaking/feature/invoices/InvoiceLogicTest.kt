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
private class FakeInvoiceRepository : InvoiceRepository {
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

        // شماره دستی بزرگ شمارنده را جلو می‌اندازد.
        save(invoiceWith().copy(number = "5000"), InvoiceStatus.ISSUED)
        assertEquals("5001", suggest())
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
        val repository = FakeInvoiceRepository()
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
        val repository = FakeInvoiceRepository()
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
        val repository = FakeInvoiceRepository()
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
    fun `save stores surcharge amount from percent`() = runTest {
        val repository = FakeInvoiceRepository()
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
            Long.MIN_VALUE,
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
        val repository = FakeInvoiceRepository()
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
        val repository = FakeInvoiceRepository()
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
        val repository = FakeInvoiceRepository()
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
