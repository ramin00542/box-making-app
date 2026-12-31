package ir.ramin00542.boxmaking.feature.invoices.domain.repository

import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType
import kotlinx.coroutines.flow.Flow

/** قرارداد دسترسی به فاکتورها (Repository Pattern). */
interface InvoiceRepository {

    fun observeInvoices(
        query: String,
        status: InvoiceStatus?,
        type: InvoiceType?,
    ): Flow<List<InvoiceListItem>>

    /** مانده کل فاکتورهای صادرشده و مانده‌دار؛ پیش‌فاکتور حساب نمی‌شود. */
    fun observeOpenRemaining(): Flow<Long>

    fun observeInvoice(id: Long): Flow<Invoice?>

    suspend fun getInvoice(id: Long): Invoice?

    suspend fun findByNumber(number: String): Invoice?

    /**
     * شماره پیشنهادی بعدی از شمارنده ماندگار سند؛ از ۱۰۰۱ شروع می‌شود و
     * شماره سند حذف‌شده دوباره پیشنهاد نمی‌شود.
     */
    suspend fun suggestNextNumber(): String

    /**
     * ذخیره سند و ردیف‌ها و ردیف‌های دفتر پرداخت در یک تراکنش؛
     * پرداخت اولیه و تغییر پرداخت‌شده و شکاف قدیمی دفتر ردیف دفتر
     * می‌گیرند. null یعنی رکورد هنگام ویرایش حذف شده بود.
     */
    suspend fun saveInvoice(invoice: Invoice): Invoice?

    suspend fun deleteInvoice(invoice: Invoice)

    /**
     * ثبت پرداخت در دفتر پرداخت سند و به‌روزکردن آخرین پرداخت و مانده و
     * وضعیت، همه در یک تراکنش. چک بدون شماره یا سررسید ثبت نمی‌شود.
     * false یعنی سند پیدا نشد، وضعیتش اجازه پرداخت نمی‌دهد، مبلغ از مانده
     * بیشتر است یا جزئیات چک کامل نیست.
     */
    suspend fun recordPayment(
        id: Long,
        amount: Long,
        type: PaymentType,
        checkNumber: String?,
        checkDueAt: Long?,
        paidAt: Long,
    ): Boolean

    /**
     * تسویه کامل فاکتور؛ مانده به‌عنوان یک پرداخت با نوع انتخابی در دفتر
     * ثبت می‌شود. سند تسویه‌شده بدون پرداخت تازه true برمی‌گرداند.
     */
    suspend fun markPaid(
        id: Long,
        type: PaymentType,
        checkNumber: String?,
        checkDueAt: Long?,
        paidAt: Long,
    ): Boolean

    /**
     * تغییر وضعیت دستی: صدور، لغو یا برگرداندن از لغو. لغو یا
     * پیش‌نویس‌کردن سند پرداخت‌شده false است تا پرداختش از گزارش
     * مالی حذف نشود.
     */
    suspend fun setStatus(id: Long, choice: InvoiceStatus): Boolean

    /**
     * صدور سند: پیش‌فاکتور به فاکتور تبدیل می‌شود، وضعیت از مبلغ‌ها درمی‌آید
     * و تاریخ صدور و تأیید صدور ثبت می‌شود؛ شماره و مانده دست نمی‌خورند.
     * false یعنی سند نیست، لغوشده است یا قبلاً صادر شده است.
     */
    suspend fun issueInvoice(id: Long, issuedAt: Long): Boolean

    /**
     * برگرداندن فاکتور صادرشده به پیش‌فاکتور پیش‌نویس؛ تأیید صدور پاک
     * می‌شود و شماره و مبلغ‌ها می‌مانند. سند پرداخت‌شده برنمی‌گردد
     * (false) تا پرداختش از گزارش مالی حذف نشود.
     */
    suspend fun revertToProforma(id: Long): Boolean

    /**
     * وضعیت ارسال سند را عوض می‌کند؛ false یعنی سند پیدا نشد یا
     * پیش‌نویس و لغوشده را تازه ارسال‌شده می‌کند.
     */
    suspend fun setDeliveryStatus(id: Long, deliveryStatus: DeliveryStatus): Boolean

    /** مسیر عکس رسید را عوض می‌کند؛ null یعنی حذف عکس. */
    suspend fun setReceiptPhotoPath(id: Long, photoPath: String?): Boolean

    /**
     * نشانی و مانده کل حساب مشتری وصل‌شده برای خروجی سند؛ مشتری
     * ثبت‌نشده یا حذف‌شده اطلاعات خالی می‌دهد و خروجی بدون آن بخش
     * ساخته می‌شود.
     */
    fun observeCustomerExportInfo(
        customerId: Long?,
    ): Flow<InvoiceCustomerExportInfo>

    fun observeCustomerOptions(): Flow<List<InvoiceCustomerOption>>

    fun observeTemplateOptions(): Flow<List<InvoiceTemplateOption>>

    /** مشتری تازه با نام تنها می‌سازد؛ نام خالی null برمی‌گرداند. */
    suspend fun addQuickCustomer(name: String): InvoiceCustomerOption?
}
