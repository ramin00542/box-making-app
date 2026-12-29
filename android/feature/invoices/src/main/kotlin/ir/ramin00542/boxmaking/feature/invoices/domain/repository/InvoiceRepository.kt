package ir.ramin00542.boxmaking.feature.invoices.domain.repository

import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import kotlinx.coroutines.flow.Flow

/** قرارداد دسترسی به فاکتورها (Repository Pattern). */
interface InvoiceRepository {

    fun observeInvoices(
        query: String,
        status: InvoiceStatus?,
        type: InvoiceType?,
    ): Flow<List<InvoiceListItem>>

    /** مانده کل سندهای صادرشده و مانده‌دار. */
    fun observeOpenRemaining(): Flow<Long>

    fun observeInvoice(id: Long): Flow<Invoice?>

    suspend fun getInvoice(id: Long): Invoice?

    suspend fun findByNumber(number: String): Invoice?

    /** شماره پیشنهادی بعدی از ۱۰۰۱. */
    suspend fun suggestNextNumber(): String

    /** null یعنی رکورد هنگام ویرایش حذف شده بود و چیزی ذخیره نشد. */
    suspend fun saveInvoice(invoice: Invoice): Invoice?

    suspend fun deleteInvoice(invoice: Invoice)

    /** ثبت پرداخت؛ مانده و وضعیت دوباره از مبلغ‌ها حساب می‌شود. */
    /** false یعنی سند پیدا نشد یا وضعیتش اجازه پرداخت نمی‌دهد. */
    suspend fun recordPayment(id: Long, amount: Long): Boolean

    /** تسویه کامل فاکتور. */
    suspend fun markPaid(id: Long): Boolean

    /** تغییر وضعیت دستی: صدور، لغو یا برگرداندن از لغو. */
    suspend fun setStatus(id: Long, choice: InvoiceStatus): Boolean

    fun observeCustomerOptions(): Flow<List<InvoiceCustomerOption>>

    fun observeTemplateOptions(): Flow<List<InvoiceTemplateOption>>
}
