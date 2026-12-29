package ir.ramin00542.boxmaking.feature.invoices.domain.usecase

import android.database.sqlite.SQLiteConstraintException
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceValidator
import ir.ramin00542.boxmaking.feature.invoices.domain.model.computeTotals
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
 * از ردیف‌ها؛ انتخاب وضعیت کاربر در `statusChoice` می‌آید.
 */
class SaveInvoiceUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(
        invoice: Invoice,
        statusChoice: InvoiceStatus,
    ): SaveInvoiceResult {
        val cleaned = invoice.copy(
            number = invoice.number.trim().uppercase(),
            customerName = invoice.customerName?.trim()?.ifBlank { null },
            notes = invoice.notes?.trim()?.ifBlank { null },
            items = invoice.items.map {
                it.copy(description = it.description.trim())
            },
        )
        val errors = InvoiceValidator.validate(cleaned).toMutableMap()
        if ("number" !in errors) {
            val existing = repository.findByNumber(cleaned.number)
            if (existing != null && existing.id != cleaned.id) {
                errors["number"] = "این شماره قبلاً برای سند دیگری ثبت شده است."
            }
        }
        if (errors.isNotEmpty()) return SaveInvoiceResult.Invalid(errors)

        val totals = computeTotals(cleaned.items, cleaned.discount, cleaned.paidAmount)
        val ready = cleaned.copy(
            subtotal = totals.subtotal,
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

class RecordPaymentUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(invoice: Invoice, amount: Long?): RecordPaymentResult {
        val error = InvoiceValidator.validatePayment(amount, invoice.remaining)
        if (error != null || amount == null) {
            return RecordPaymentResult.Invalid(error ?: "مبلغ پرداخت معتبر نیست.")
        }
        if (invoice.status == InvoiceStatus.DRAFT ||
            invoice.status == InvoiceStatus.CANCELLED
        ) {
            return RecordPaymentResult.Invalid(
                "برای سند پیش‌نویس یا لغوشده پرداخت ثبت نمی‌شود.",
            )
        }
        return if (repository.recordPayment(invoice.id, amount)) {
            RecordPaymentResult.Success
        } else {
            RecordPaymentResult.Invalid("سند پیدا نشد و پرداخت ثبت نشد.")
        }
    }
}

class MarkInvoicePaidUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(id: Long): Boolean = repository.markPaid(id)
}

class SetInvoiceStatusUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(id: Long, choice: InvoiceStatus): Boolean =
        repository.setStatus(id, choice)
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
