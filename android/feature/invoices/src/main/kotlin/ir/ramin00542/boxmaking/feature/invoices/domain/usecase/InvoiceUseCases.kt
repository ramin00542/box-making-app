package ir.ramin00542.boxmaking.feature.invoices.domain.usecase

import android.database.sqlite.SQLiteConstraintException
import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceValidator
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.canAcceptPayment
import ir.ramin00542.boxmaking.feature.invoices.domain.model.computeTotals
import ir.ramin00542.boxmaking.feature.invoices.domain.model.invoiceCombinationErrors
import ir.ramin00542.boxmaking.feature.invoices.domain.model.deriveStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.repository.InvoiceRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveInvoicesUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    operator fun invoke(
        query: String,
        status: InvoiceStatus?,
        type: InvoiceType?,
    ): Flow<List<InvoiceListItem>> =
        repository.observeInvoices(query.trim(), status, type)
}

class ObserveOpenRemainingUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    operator fun invoke(): Flow<Long> = repository.observeOpenRemaining()
}

class ObserveInvoiceUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    operator fun invoke(id: Long): Flow<Invoice?> = repository.observeInvoice(id)
}

class ObserveInvoiceCustomerExportInfoUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    operator fun invoke(
        customerId: Long?,
    ): Flow<InvoiceCustomerExportInfo> =
        repository.observeCustomerExportInfo(customerId)
}

class GetInvoiceUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(id: Long): Invoice? = repository.getInvoice(id)
}

class SuggestNextInvoiceNumberUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(): String = repository.suggestNextNumber()
}

/** نتیجه ذخیره فاکتور: یا موفق است یا خطای فیلدها را برمی‌گرداند. */
sealed interface SaveInvoiceResult {
    data class Success(val invoice: Invoice) : SaveInvoiceResult
    data class Invalid(val fieldErrors: Map<String, String>) : SaveInvoiceResult
}

/**
 * ذخیره فاکتور با اعتبارسنجی، یکتایی شماره و حساب‌کردن جمع‌ها و وضعیت
 * از ردیف‌ها؛ انتخاب وضعیت کاربر در `statusChoice` می‌آید. ترتیب جمع‌ها:
 * جمع ردیف‌ها، درصد اضافه، تخفیف کل، هزینه اضافی، مالیات روی مبنای
 * پس از تخفیف و هزینه اضافی، بعد جمع کل.
 */
class SaveInvoiceUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(
        invoice: Invoice,
        statusChoice: InvoiceStatus,
    ): SaveInvoiceResult {
        val cleaned = invoice.copy(
            // رقم شماره لاتین ذخیره می‌شود تا شمارنده شماره سند درست کار کند.
            number = normalizeNumberText(invoice.number.trim()).uppercase(),
            customerName = invoice.customerName?.trim()?.ifBlank { null },
            notes = invoice.notes?.trim()?.ifBlank { null },
            printNotes = invoice.printNotes?.trim()?.ifBlank { null },
            extraFeeLabel = invoice.extraFeeLabel?.trim()?.ifBlank { null },
            receiptPhotoPath = invoice.receiptPhotoPath?.trim()?.ifBlank { null },
            items = invoice.items.map {
                it.copy(
                    description = it.description.trim(),
                    unit = it.unit.trim().ifBlank { "عدد" },
                )
            },
        )
        val errors = InvoiceValidator.validate(cleaned).toMutableMap()
        // ترکیب ناسازگار نوع و وضعیت و ارسال و پرداخت در مرز ذخیره
        // بسته می‌شود؛ سند موجود برای تشخیص ترکیب قدیمی خوانده می‌شود
        // تا ویرایش سند ناسازگار قدیمی بدون بدترکردنش قفل نشود.
        val existing = if (cleaned.id == 0L) {
            null
        } else {
            repository.getInvoice(cleaned.id)
        }
        invoiceCombinationErrors(
            type = cleaned.type,
            statusChoice = statusChoice,
            deliveryStatus = cleaned.deliveryStatus,
            paidAmount = cleaned.paidAmount,
            existing = existing,
        ).forEach { (field, message) ->
            if (field !in errors) errors[field] = message
        }
        if ("number" !in errors) {
            val sameNumber = repository.findByNumber(cleaned.number)
            if (sameNumber != null && sameNumber.id != cleaned.id) {
                errors["number"] = "این شماره قبلاً برای سند دیگری ثبت شده است."
            }
        }
        if (errors.isNotEmpty()) return SaveInvoiceResult.Invalid(errors)

        val totals = computeTotals(
            cleaned.items,
            cleaned.discount,
            cleaned.paidAmount,
            cleaned.surchargeBasisPoints,
            cleaned.extraFee,
            cleaned.vatEnabled,
            cleaned.vatBasisPoints,
        )
        val ready = cleaned.copy(
            subtotal = totals.subtotal,
            surchargeAmount = totals.surchargeAmount,
            vatAmount = totals.vatAmount,
            total = totals.total,
            status = deriveStatus(statusChoice, totals.total, cleaned.paidAmount),
        )
        val saved = try {
            repository.saveInvoice(ready)
        } catch (e: SQLiteConstraintException) {
            return SaveInvoiceResult.Invalid(
                mapOf("number" to "این شماره قبلاً برای سند دیگری ثبت شده است."),
            )
        }
        return if (saved == null) {
            SaveInvoiceResult.Invalid(
                mapOf("form" to "این سند حذف شده و ذخیره انجام نشد."),
            )
        } else {
            SaveInvoiceResult.Success(saved)
        }
    }
}

class DeleteInvoiceUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(invoice: Invoice) = repository.deleteInvoice(invoice)
}

/** نتیجه ثبت پرداخت: یا موفق است یا پیام خطای فارسی دارد. */
sealed interface RecordPaymentResult {
    data object Success : RecordPaymentResult
    data class Invalid(val message: String) : RecordPaymentResult
}

/**
 * ثبت پرداخت با نوع آن؛ برای چک شماره و سررسید لازم است. پرداخت در دفتر
 * پرداخت سند ثبت و آخرین پرداخت روی سند به‌روز می‌شود.
 */
class RecordPaymentUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(
        invoice: Invoice,
        amount: Long?,
        type: PaymentType = PaymentType.CASH,
        checkNumber: String? = null,
        checkDueAt: Long? = null,
        paidAt: Long = System.currentTimeMillis(),
    ): RecordPaymentResult {
        val error = InvoiceValidator.validatePayment(
            amount,
            invoice.remaining,
            type,
            checkNumber,
            checkDueAt,
        )
        if (error != null || amount == null) {
            return RecordPaymentResult.Invalid(error ?: "مبلغ پرداخت معتبر نیست.")
        }
        if (!invoice.canAcceptPayment()) {
            return RecordPaymentResult.Invalid(
                "فقط برای فاکتور صادرشده پرداخت ثبت می‌شود؛ " +
                    "پیش‌فاکتور را اول صادر کن و برای پیش‌نویس یا " +
                    "سند لغوشده پرداخت ثبت نمی‌شود.",
            )
        }
        return if (
            repository.recordPayment(
                invoice.id,
                amount,
                type,
                checkNumber?.trim()?.ifBlank { null },
                checkDueAt,
                paidAt,
            )
        ) {
            RecordPaymentResult.Success
        } else {
            RecordPaymentResult.Invalid("سند پیدا نشد و پرداخت ثبت نشد.")
        }
    }
}

/** تسویه کامل سند؛ مانده با نوع انتخابی در دفتر پرداخت ثبت می‌شود. */
class MarkInvoicePaidUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(
        id: Long,
        type: PaymentType = PaymentType.CASH,
        checkNumber: String? = null,
        checkDueAt: Long? = null,
        paidAt: Long = System.currentTimeMillis(),
    ): RecordPaymentResult {
        val error = InvoiceValidator.validatePaymentDetails(type, checkNumber, checkDueAt)
        if (error != null) return RecordPaymentResult.Invalid(error)
        return if (
            repository.markPaid(
                id,
                type,
                checkNumber?.trim()?.ifBlank { null },
                checkDueAt,
                paidAt,
            )
        ) {
            RecordPaymentResult.Success
        } else {
            RecordPaymentResult.Invalid(
                "سند پیدا نشد یا پیش‌فاکتور، پیش‌نویس یا لغوشده " +
                    "است و تسویه نمی‌شود؛ اول آن را صادر کن.",
            )
        }
    }
}

class SetInvoiceStatusUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(id: Long, choice: InvoiceStatus): Boolean =
        repository.setStatus(id, choice)
}

/** صدور پیش‌فاکتور و تبدیلش به فاکتور با همان شماره و مانده. */
class IssueInvoiceUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(
        id: Long,
        issuedAt: Long = System.currentTimeMillis(),
    ): Boolean = repository.issueInvoice(id, issuedAt)
}

/** برگرداندن فاکتور صادرشده به پیش‌فاکتور پیش‌نویس. */
class RevertInvoiceToProformaUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(id: Long): Boolean =
        repository.revertToProforma(id)
}

/** تغییر وضعیت ارسال سند. */
class SetDeliveryStatusUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(id: Long, deliveryStatus: DeliveryStatus): Boolean =
        repository.setDeliveryStatus(id, deliveryStatus)
}

/** ثبت یا حذف مسیر عکس رسید سند؛ انتخاب فایل در لایه رابط است. */
class SetReceiptPhotoPathUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(id: Long, photoPath: String?): Boolean =
        repository.setReceiptPhotoPath(id, photoPath)
}

class ObserveInvoiceCustomerOptionsUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    operator fun invoke(): Flow<List<InvoiceCustomerOption>> =
        repository.observeCustomerOptions()
}

class ObserveInvoiceTemplateOptionsUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    operator fun invoke(): Flow<List<InvoiceTemplateOption>> =
        repository.observeTemplateOptions()
}

/** افزودن سریع مشتری تازه از داخل فرم فاکتور، فقط با نام. */
class AddQuickCustomerUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(name: String): InvoiceCustomerOption? =
        repository.addQuickCustomer(name.trim())
}
