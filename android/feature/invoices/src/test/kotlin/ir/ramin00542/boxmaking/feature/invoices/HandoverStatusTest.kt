package ir.ramin00542.boxmaking.feature.invoices

import ir.ramin00542.boxmaking.feature.invoices.data.mapper.toDomain
import ir.ramin00542.boxmaking.feature.invoices.data.mapper.toEntity
import ir.ramin00542.boxmaking.feature.invoices.domain.model.HandoverStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType
import ir.ramin00542.boxmaking.feature.invoices.domain.repository.InvoiceRepository
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SetHandoverStatusUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * وضعیت تحویل سند: مقدار و برچسب فارسی هر سه گزینه، پیش‌فرض
 * ارسال‌نشده، رفت‌وبرگشت mapper با ستون `handoverStatus` و ذخیره از
 * جزئیات با [SetHandoverStatusUseCase] بدون دست‌خوردن بقیه سند.
 */
class HandoverStatusTest {

    @Test
    fun `مقدار و برچسب هر سه وضعیت تحویل درست است`() {
        assertEquals("not_sent", HandoverStatus.NOT_SENT.value)
        assertEquals("ارسال نشده", HandoverStatus.NOT_SENT.label)
        assertEquals("sent", HandoverStatus.SENT.value)
        assertEquals("ارسال شده", HandoverStatus.SENT.label)
        assertEquals("in_person", HandoverStatus.IN_PERSON.value)
        assertEquals("حضوری", HandoverStatus.IN_PERSON.label)
        assertEquals(
            listOf(
                HandoverStatus.NOT_SENT,
                HandoverStatus.SENT,
                HandoverStatus.IN_PERSON,
            ),
            HandoverStatus.entries,
        )
    }

    @Test
    fun `مقدار ناشناخته یا خالی تحویل ارسال نشده می شود`() {
        assertEquals(
            HandoverStatus.IN_PERSON,
            HandoverStatus.fromValue("in_person"),
        )
        assertEquals(HandoverStatus.NOT_SENT, HandoverStatus.fromValue(null))
        assertEquals(HandoverStatus.NOT_SENT, HandoverStatus.fromValue(""))
        assertEquals(
            HandoverStatus.NOT_SENT,
            HandoverStatus.fromValue("unknown"),
        )
        // سند تازه هنوز تحویل نشده است.
        assertEquals(
            HandoverStatus.NOT_SENT,
            Invoice(number = "1001").handoverStatus,
        )
    }

    @Test
    fun `mapper وضعیت تحویل را می خواند و می نویسد`() {
        val invoice = Invoice(
            id = 7,
            number = "1007",
            handoverStatus = HandoverStatus.IN_PERSON,
        )
        val entity = invoice.toEntity()
        assertEquals("in_person", entity.handoverStatus)
        assertEquals(
            HandoverStatus.IN_PERSON,
            entity.toDomain().handoverStatus,
        )
        assertEquals(
            HandoverStatus.SENT,
            entity.copy(handoverStatus = "sent").toDomain().handoverStatus,
        )
    }

    @Test
    fun `set handover status saves only that field`() = runTest {
        val repository = FakeInvoiceRepository(
            Invoice(
                id = 3,
                number = "1003",
                total = 500_000,
                handoverStatus = HandoverStatus.NOT_SENT,
            ),
        )
        val setHandoverStatus = SetHandoverStatusUseCase(repository)

        assertTrue(setHandoverStatus(3, HandoverStatus.IN_PERSON))
        assertEquals(
            HandoverStatus.IN_PERSON,
            repository.saved?.handoverStatus,
        )
        // بقیه سند دست نخورده ذخیره می‌شود.
        assertEquals("1003", repository.saved?.number)
        assertEquals(500_000L, repository.saved?.total)

        // همان وضعیت جاری دوباره ذخیره نمی‌شود و سند ناموجود false است.
        repository.saved = null
        assertTrue(setHandoverStatus(3, HandoverStatus.IN_PERSON))
        assertEquals(null, repository.saved)
        assertFalse(setHandoverStatus(99, HandoverStatus.SENT))
    }

    /** Repository ساختگی فقط برای خواندن و ذخیره سند همین تست. */
    private class FakeInvoiceRepository(
        private var stored: Invoice?,
    ) : InvoiceRepository {
        var saved: Invoice? = null

        override fun observeInvoices(
            query: String,
            status: InvoiceStatus?,
            type: InvoiceType?,
        ): Flow<List<InvoiceListItem>> = flowOf(emptyList())

        override fun observeOpenRemaining(): Flow<Long> = flowOf(0L)

        override fun observeInvoice(id: Long): Flow<Invoice?> =
            flowOf(stored?.takeIf { it.id == id })

        override suspend fun getInvoice(id: Long): Invoice? =
            stored?.takeIf { it.id == id }

        override suspend fun findByNumber(number: String): Invoice? =
            stored?.takeIf { it.number == number }

        override suspend fun suggestNextNumber(): String = "1001"

        override suspend fun saveInvoice(invoice: Invoice): Invoice? {
            if (stored?.id != invoice.id) return null
            saved = invoice
            stored = invoice
            return invoice
        }

        override suspend fun deleteInvoice(invoice: Invoice) = Unit

        override suspend fun recordPayment(
            id: Long,
            amount: Long,
            type: PaymentType,
            checkNumber: String?,
            checkDueAt: Long?,
            paidAt: Long,
        ): Boolean = false

        override suspend fun markPaid(
            id: Long,
            type: PaymentType,
            checkNumber: String?,
            checkDueAt: Long?,
            paidAt: Long,
        ): Boolean = false

        override suspend fun setStatus(
            id: Long,
            choice: InvoiceStatus,
        ): Boolean = false

        override suspend fun issueInvoice(
            id: Long,
            issuedAt: Long,
        ): Boolean = false

        override suspend fun revertToProforma(id: Long): Boolean = false

        override suspend fun setDeliveryStatus(
            id: Long,
            deliveryStatus: DeliveryStatus,
        ): Boolean = false

        override suspend fun setReceiptPhotoPath(
            id: Long,
            photoPath: String?,
        ): Boolean = false

        override fun observeCustomerExportInfo(
            customerId: Long?,
        ): Flow<InvoiceCustomerExportInfo> =
            flowOf(InvoiceCustomerExportInfo())

        override fun observeCustomerOptions():
            Flow<List<InvoiceCustomerOption>> = flowOf(emptyList())

        override fun observeTemplateOptions():
            Flow<List<InvoiceTemplateOption>> = flowOf(emptyList())

        override suspend fun addQuickCustomer(
            name: String,
        ): InvoiceCustomerOption? = null
    }
}
