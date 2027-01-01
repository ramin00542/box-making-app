package ir.ramin00542.boxmaking.feature.invoices.domain.repository

import ir.ramin00542.boxmaking.feature.invoices.domain.model.CreditReversalPlan
import ir.ramin00542.boxmaking.feature.invoices.domain.model.CustomerCreditSummary
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolder
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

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

    /**
     * برنامه برگشت بستانکاری ذخیره این سند، پیش از ذخیره و برای
     * هشدار به کاربر: تغییر مشتری یا کوچک‌شدن سند منبع، بستانکاری
     * اعمال‌شده بی‌منبع را با تأیید کاربر برگشت می‌دهد.
     */
    suspend fun creditReversalPlanForSave(
        invoice: Invoice,
    ): CreditReversalPlan = CreditReversalPlan()

    /** برنامه برگشت بستانکاری حذف این سند، پیش از حذف و برای هشدار. */
    suspend fun creditReversalPlanForDelete(
        invoice: Invoice,
    ): CreditReversalPlan = CreditReversalPlan()

    /**
     * ذخیره با تأیید برگشت بستانکاری؛ بدون تأیید، اگر برگشت لازم
     * باشد `CreditReversalConfirmationRequired` پرتاب می‌شود و چیزی
     * ذخیره نمی‌شود. با تأیید، برگشت در همان تراکنش ذخیره در دفتر
     * پرداخت فاکتورهای اعمال‌شده ثبت می‌شود.
     */
    suspend fun saveInvoice(
        invoice: Invoice,
        creditReversalConfirmed: Boolean,
    ): Invoice? = saveInvoice(invoice)

    /** حذف با تأیید برگشت بستانکاری؛ همان قاعده [saveInvoice]. */
    suspend fun deleteInvoice(
        invoice: Invoice,
        creditReversalConfirmed: Boolean,
    ) {
        deleteInvoice(invoice)
    }

    suspend fun deleteInvoice(invoice: Invoice)

    /**
     * ثبت پرداخت عادی در دفتر پرداخت سند و به‌روزکردن آخرین پرداخت و
     * مانده و وضعیت، همه در یک تراکنش. پرداخت بیشتر از مانده مجاز
     * است؛ سند تسویه می‌شود و اضافه‌اش بستانکاری مشتری است. چک بدون
     * شماره یا سررسید ثبت نمی‌شود و بستانکاری و تعدیل پرداخت عادی
     * نیستند. false یعنی سند پیدا نشد، وضعیتش اجازه پرداخت نمی‌دهد
     * یا جزئیات پرداخت کامل نیست.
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
     * مانده و بستانکاری مشتق‌شده یک مشتری از فاکتورهای صادرشده و
     * دفتر پرداختشان؛ مشتری null خلاصه خالی می‌دهد. مانده منفی یعنی
     * بستانکاری و بستانکاری قابل اعمال حداقل صفر است.
     */
    fun observeCustomerCredit(customerId: Long?): Flow<CustomerCreditSummary> =
        flowOf(CustomerCreditSummary(customerId = customerId))

    suspend fun getCustomerCredit(customerId: Long?): CustomerCreditSummary =
        CustomerCreditSummary(customerId = customerId)

    /**
     * اعمال بستانکاری مشتری روی یک فاکتور، پس از تأیید کاربر در
     * رابط: سقف بستانکاری قابل اعمال و مانده فاکتور داخل همان
     * تراکنش دوباره بررسی می‌شود و یک پرداخت نوع بستانکاری
     * (`credit`) در دفتر می‌نشیند. این پرداخت در تسویه فاکتور
     * شمرده می‌شود ولی دریافتی نقدی نیست. false یعنی سند یا مشتری
     * نیست، سند اجازه پرداخت نمی‌دهد، مبلغ مثبت نیست یا از سقف
     * بستانکاری یا مانده بیشتر است.
     */
    suspend fun applyCustomerCredit(
        invoiceId: Long,
        amount: Long,
        paidAt: Long = System.currentTimeMillis(),
    ): Boolean = false

    /**
     * تسویه کامل فاکتور؛ مانده به‌عنوان یک پرداخت عادی با نوع انتخابی
     * در دفتر ثبت می‌شود. سند تسویه‌شده بدون پرداخت تازه true
     * برمی‌گرداند. تسویه با بستانکاری از [applyCustomerCredit] است.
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

    /** همه پوشه‌های فاکتور با شمار فاکتور هر پوشه، به ترتیب ساخت. */
    fun observeInvoiceFolders(): Flow<List<InvoiceFolder>> =
        flowOf(emptyList())

    /**
     * ساخت پوشه با نام دلخواه؛ null یعنی ساخته شد و متن یعنی خطای
     * روشن فارسی (نام خالی یا تکراری) و چیزی ساخته نشده است.
     */
    suspend fun createInvoiceFolder(name: String): String? =
        "ساخت پوشه در این نسخه انجام نشد."

    /** تغییر نام پوشه؛ قرارداد خطا مثل [createInvoiceFolder] است. */
    suspend fun renameInvoiceFolder(id: Long, name: String): String? =
        "تغییر نام پوشه در این نسخه انجام نشد."

    /**
     * حذف پوشه؛ فاکتورهای داخلش حذف نمی‌شوند و بدون پوشه می‌شوند.
     * false یعنی پوشه پیدا نشد.
     */
    suspend fun deleteInvoiceFolder(id: Long): Boolean = false

    /**
     * انتقال فاکتور به پوشه یا بیرون آوردن از پوشه با [folderId]
     * خالی. false یعنی فاکتور یا پوشه پیدا نشد و انتقالی انجام نشد.
     */
    suspend fun moveInvoiceToFolder(
        invoiceId: Long,
        folderId: Long?,
    ): Boolean = false
}
