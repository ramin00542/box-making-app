package ir.ramin00542.boxmaking.feature.invoices.domain.usecase

import android.database.sqlite.SQLiteConstraintException
import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import ir.ramin00542.boxmaking.feature.invoices.domain.model.CustomerCreditSummary
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.HandoverStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceExtraCharge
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
import ir.ramin00542.boxmaking.feature.invoices.domain.model.isUnchangedLegacyDueDate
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

    /** ذخیره برگشت بستانکاری می‌خواهد و تأیید کاربر لازم است. */
    data class NeedsCreditConfirmation(
        val plan: ir.ramin00542.boxmaking.feature.invoices.domain.model
            .CreditReversalPlan,
    ) : SaveInvoiceResult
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
        creditReversalConfirmed: Boolean = false,
    ): SaveInvoiceResult {
        val cleaned = invoice.copy(
            // رقم شماره لاتین ذخیره می‌شود تا شمارنده شماره سند درست کار کند.
            number = normalizeNumberText(invoice.number.trim()).uppercase(),
            customerName = invoice.customerName?.trim()?.ifBlank { null },
            notes = invoice.notes?.trim()?.ifBlank { null },
            printNotes = invoice.printNotes?.trim()?.ifBlank { null },
            extraFeeLabel = invoice.extraFeeLabel?.trim()?.ifBlank { null },
            // هزینه‌های اضافی چندگانه تمیز و به ترتیب نمایش بازشماره
            // می‌شوند؛ جمعشان در extraFee سازگاری هم می‌نشیند.
            extraCharges = invoice.extraCharges
                .sortedBy { it.sortOrder }
                .mapIndexed { index, charge ->
                    charge.copy(title = charge.title.trim(), sortOrder = index)
                },
            receiptPhotoPath = invoice.receiptPhotoPath?.trim()?.ifBlank { null },
            items = invoice.items.map {
                it.copy(
                    description = it.description.trim(),
                    unit = it.unit.trim().ifBlank { "عدد" },
                )
            },
        )
        // ترکیب ناسازگار نوع و وضعیت و ارسال و پرداخت در مرز ذخیره
        // بسته می‌شود؛ سند موجود برای تشخیص ترکیب قدیمی خوانده می‌شود تا ویرایش
        // سند ناسازگار قدیمی بدون بدترکردنش قفل نشود؛ وضعیت تحویل هم
        // از همان سند موجود می‌ماند، چون فرم ویرایش انتخاب‌گر تحویل
        // ندارد و ذخیره فرم نباید تحویل ثبت‌شده در جزئیات را پاک کند.
        val existing = if (cleaned.id == 0L) {
            null
        } else {
            repository.getInvoice(cleaned.id)
        }
        val cleanedWithHandover = if (existing == null) {
            cleaned
        } else {
            cleaned.copy(handoverStatus = existing.handoverStatus)
        }
        val errors = InvoiceValidator.validate(cleanedWithHandover).toMutableMap()
        // سررسید گذشته سند صادرشده با تاریخ‌های دست‌نخورده ویرایش را قفل نمی‌کند.
        if (isUnchangedLegacyDueDate(cleanedWithHandover.dueAt, cleanedWithHandover.issuedAt, existing)) errors.remove("dueAt")
        invoiceCombinationErrors(
            type = cleanedWithHandover.type,
            statusChoice = statusChoice,
            deliveryStatus = cleanedWithHandover.deliveryStatus,
            paidAmount = cleanedWithHandover.paidAmount,
            existing = existing,
        ).forEach { (field, message) ->
            if (field !in errors) errors[field] = message
        }
        if ("number" !in errors) {
            val sameNumber = repository.findByNumber(cleanedWithHandover.number)
            if (sameNumber != null && sameNumber.id != cleanedWithHandover.id) {
                errors["number"] = "این شماره قبلاً برای سند دیگری ثبت شده است."
            }
        }
        if (errors.isNotEmpty()) return SaveInvoiceResult.Invalid(errors)

        val totals = computeTotals(
            cleanedWithHandover.items,
            cleanedWithHandover.discount,
            cleanedWithHandover.paidAmount,
            cleanedWithHandover.surchargeBasisPoints,
            cleanedWithHandover.extraFee,
            cleanedWithHandover.vatEnabled,
            cleanedWithHandover.vatBasisPoints,
            cleanedWithHandover.extraCharges,
        )
        val ready = cleanedWithHandover.copy(
            extraFee = totals.extraFee,
            extraFeeLabel = when {
                cleanedWithHandover.extraCharges.isEmpty() -> cleanedWithHandover.extraFeeLabel
                cleanedWithHandover.extraCharges.size == 1 ->
                    cleanedWithHandover.extraCharges.first().title
                !cleanedWithHandover.extraFeeLabel.isNullOrBlank() -> cleanedWithHandover.extraFeeLabel
                else -> "هزینه‌های اضافی"
            },
            subtotal = totals.subtotal,
            surchargeAmount = totals.surchargeAmount,
            vatAmount = totals.vatAmount,
            total = totals.total,
            status = deriveStatus(statusChoice, totals.total, cleanedWithHandover.paidAmount),
        )
        // سیاست بستانکاری: پیش از ذخیره برنامه برگشت خوانده می‌شود
        // تا هشدار با مبلغ روشن به کاربر برسد و فقط با تأیید او
        // ذخیره و برگشت با هم انجام شوند.
        if (!creditReversalConfirmed) {
            val plan = repository.creditReversalPlanForSave(ready)
            if (plan.needsConfirmation) {
                return SaveInvoiceResult.NeedsCreditConfirmation(plan)
            }
        }
        val saved = try {
            repository.saveInvoice(ready, creditReversalConfirmed)
        } catch (e: ir.ramin00542.boxmaking.feature.invoices.domain.model
            .CreditReversalConfirmationRequired) {
            return SaveInvoiceResult.NeedsCreditConfirmation(e.plan)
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
    /** برنامه برگشت بستانکاری حذف، برای هشدار پیش از حذف. */
    suspend fun creditReversalPlan(invoice: Invoice) =
        repository.creditReversalPlanForDelete(invoice)

    suspend operator fun invoke(
        invoice: Invoice,
        creditReversalConfirmed: Boolean = false,
    ) = repository.deleteInvoice(invoice, creditReversalConfirmed)
}

/** نتیجه ثبت پرداخت: یا موفق است یا پیام خطای فارسی دارد. */
sealed interface RecordPaymentResult {
    data object Success : RecordPaymentResult
    data class Invalid(val message: String) : RecordPaymentResult
}

/**
 * ثبت پرداخت عادی با نوع آن؛ برای چک شماره و سررسید لازم است.
 * پرداخت بیشتر از مانده مجاز است و اضافه‌اش بستانکاری مشتری
 * می‌شود. بستانکاری از این راه ثبت نمی‌شود؛ اعمالش
 * [ApplyCustomerCreditUseCase] است.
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
            RecordPaymentResult.Invalid(
                "سند پیدا نشد یا وضعیتش اجازه پرداخت نمی‌دهد و پرداخت ثبت نشد.",
            )
        }
    }
}

/** تسویه کامل سند با پرداخت عادی؛ مانده در دفتر پرداخت ثبت می‌شود. */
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

/** مانده و بستانکاری مشتق‌شده مشتری برای نمایش و تأیید اعمال آن. */
class ObserveCustomerCreditUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    operator fun invoke(customerId: Long?): Flow<CustomerCreditSummary> =
        repository.observeCustomerCredit(customerId)
}

class GetCustomerCreditUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(customerId: Long?): CustomerCreditSummary =
        repository.getCustomerCredit(customerId)
}

/**
 * اعمال بستانکاری مشتری روی فاکتور، پس از تأیید کاربر در رابط.
 * سقف بستانکاری قابل اعمال و مانده فاکتور پیش از ثبت بررسی و در
 * Repository داخل تراکنش دوباره بررسی می‌شود تا اعمال هم‌زمان یا
 * ویرایش سند، بستانکاری را منفی نکند.
 */
class ApplyCustomerCreditUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(
        invoice: Invoice,
        amount: Long?,
        paidAt: Long = System.currentTimeMillis(),
    ): RecordPaymentResult {
        if (!invoice.canAcceptPayment()) {
            return RecordPaymentResult.Invalid(
                "فقط روی فاکتور صادرشده بستانکاری اعمال می‌شود؛ " +
                    "پیش‌فاکتور را اول صادر کن.",
            )
        }
        if (invoice.customerId == null) {
            return RecordPaymentResult.Invalid(
                "این فاکتور مشتری ثبت‌شده ندارد و بستانکاری رویش اعمال نمی‌شود.",
            )
        }
        val credit = repository.getCustomerCredit(invoice.customerId)
        val error = InvoiceValidator.validateCreditApplication(
            amount = amount,
            availableCredit = credit.availableCredit,
            remaining = invoice.remaining,
        )
        if (error != null || amount == null) {
            return RecordPaymentResult.Invalid(
                error ?: "مبلغ بستانکاری معتبر نیست.",
            )
        }
        return if (repository.applyCustomerCredit(invoice.id, amount, paidAt)) {
            RecordPaymentResult.Success
        } else {
            RecordPaymentResult.Invalid(
                "بستانکاری اعمال نشد؛ مانده فاکتور یا بستانکاری مشتری " +
                    "تغییر کرده است، دوباره بررسی کن.",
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

/**
 * تغییر وضعیت تحویل سند از جزئیات فاکتور؛ معادل
 * [SetDeliveryStatusUseCase] برای تحویل. سند تازه از Repository
 * خوانده و فقط وضعیت تحویلش عوض و با همان مسیر ذخیره سند نوشته
 * می‌شود تا ردیف‌ها و دفتر پرداخت و مبلغ‌ها دست نخورند. false یعنی
 * سند پیدا نشد یا هنگام ذخیره حذف شده بود.
 */
class SetHandoverStatusUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(
        id: Long,
        handoverStatus: HandoverStatus,
    ): Boolean {
        val invoice = repository.getInvoice(id) ?: return false
        if (invoice.handoverStatus == handoverStatus) return true
        return repository.saveInvoice(
            invoice.copy(handoverStatus = handoverStatus),
        ) != null
    }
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
