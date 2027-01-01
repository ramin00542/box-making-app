package ir.ramin00542.boxmaking.feature.invoices.data.repository

import androidx.room.withTransaction
import ir.ramin00542.boxmaking.core.common.INVOICE_NUMBER_COUNTER_KEY
import ir.ramin00542.boxmaking.core.common.initialInvoiceCounter
import ir.ramin00542.boxmaking.core.common.invoiceCounterAfterSave
import ir.ramin00542.boxmaking.core.database.BoxMakingDatabase
import ir.ramin00542.boxmaking.core.database.dao.CustomerDao
import ir.ramin00542.boxmaking.core.database.dao.CuttingTemplateDao
import ir.ramin00542.boxmaking.core.database.dao.InvoiceDao
import ir.ramin00542.boxmaking.core.database.entity.DocumentCounterEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoicePaymentEntity
import ir.ramin00542.boxmaking.feature.invoices.data.mapper.toEntity
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceExtraCharge
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.extraChargesTotal
import ir.ramin00542.boxmaking.feature.invoices.domain.model.paymentLedgerAdjustments

/** ذخیره سند فاکتور با ردیف‌ها، هزینه‌های اضافی، دفتر پرداخت و شمارنده شماره. */
internal class InvoiceSaveWriter(
    private val database: BoxMakingDatabase,
    private val invoiceDao: InvoiceDao,
    private val customerDao: CustomerDao,
    private val templateDao: CuttingTemplateDao,
) {

    private val creditReversalWriter = CreditReversalWriter(invoiceDao)

    suspend fun saveInvoice(
        invoice: Invoice,
        creditReversalConfirmed: Boolean = false,
    ): Invoice? {
        // مشتری یا قالب حذف‌شده نباید ذخیره را با نقض کلید خارجی بخواباند:
        // اتصال ناموجود جدا می‌شود و نام مشتری روی سند snapshot می‌ماند تا
        // بعد از حذف مشتری، سند مالی بی‌نام نشود.
        val customer = invoice.customerId?.let { customerDao.getById(it) }
        val resolvedItems = invoice.items.map { item ->
            val templateId = item.templateId
            if (templateId != null && templateDao.getById(templateId) == null) {
                item.copy(templateId = null, templateCode = null)
            } else {
                item
            }
        }
        val existing = if (invoice.id == 0L) null else invoiceDao.getById(invoice.id)
        val normalizedCharges = normalizedExtraCharges(invoice)
        val now = System.currentTimeMillis()
        val resolved = invoice.copy(
            customerId = customer?.id,
            customerName = if (customer != null) {
                listOfNotNull(
                    customer.name,
                    customer.brand?.takeIf { it.isNotBlank() },
                ).joinToString(" · ")
            } else {
                invoice.customerName
            },
            items = resolvedItems,
            // هزینه‌های اضافی چندگانه مبنای ذخیره‌اند. سند قدیمی یا
            // فرم قدیمی که فقط extraFee دارد به یک ردیف هزینه تبدیل
            // می‌شود تا خواندن بعدی فهرست را پر کند؛ جمع در extraFee
            // سازگاری هم می‌نشیند.
            extraCharges = normalizedCharges,
            extraFee = extraChargesTotal(normalizedCharges),
            extraFeeLabel = when {
                normalizedCharges.isEmpty() ->
                    invoice.extraFeeLabel
                normalizedCharges.size == 1 ->
                    normalizedCharges.first().title
                !invoice.extraFeeLabel.isNullOrBlank() -> invoice.extraFeeLabel
                else -> "هزینه‌های اضافی"
            },
            // آخرین پرداخت را دفتر پرداخت مدیریت می‌کند، نه فرم ویرایش؛
            // ویرایش سند نباید آن را پاک کند و سند تازه هنوز پرداختی ندارد.
            lastPaymentType = existing?.lastPaymentType?.let { PaymentType.fromValue(it) },
            lastPaymentAmount = existing?.lastPaymentAmount,
            lastPaymentAt = existing?.lastPaymentAt,
            lastPaymentCheckNumber = existing?.lastPaymentCheckNumber,
            lastPaymentCheckDueAt = existing?.lastPaymentCheckDueAt,
            // تأیید صدور: پیش‌فاکتور ندارد، فاکتور موجود زمان نخستین صدور
            // را نگه می‌دارد (سند قدیمی بدون تأیید هم همان‌طور می‌ماند) و
            // صدور مستقیم از فرم یا تبدیل پیش‌فاکتور همین حالا ثبت می‌شود.
            issuedConfirmedAt = when {
                invoice.type == InvoiceType.PROFORMA -> null
                existing != null && existing.type == InvoiceType.INVOICE.value ->
                    existing.issuedConfirmedAt
                invoice.status == InvoiceStatus.ISSUED ||
                    invoice.status == InvoiceStatus.PARTIAL ||
                    invoice.status == InvoiceStatus.PAID -> now
                else -> invoice.issuedConfirmedAt
            },
        )
        val toSave = if (resolved.id == 0L) {
            resolved.copy(createdAt = now, updatedAt = now)
        } else {
            resolved.copy(
                createdAt = existing?.createdAt ?: resolved.createdAt,
                updatedAt = now,
            )
        }
        // ذخیره سند و ردیف‌ها و ردیف‌های دفتر پرداخت یک تراکنش است:
        // پرداخت اولیه سند تازه و تغییر «پرداخت‌شده تا حالا» و شکاف
        // قدیمی دفتر همان‌جا ردیف دفتر می‌گیرند تا جمع دفتر همیشه با
        // پرداخت‌شده سند یکی باشد و مرگ پروسه وسط ذخیره، سند و دفتر
        // را از هم جدا نکند. پرداخت قبلی و مانده دست نمی‌خورند.
        var reversalOnSelf = 0L
        val savedId = database.withTransaction {
            // سیاست بستانکاری: تغییر مشتری یا کوچک‌شدن سند منبع،
            // بستانکاری اعمال‌شده بی‌منبع را فقط با تأیید کاربر و با
            // ثبت برگشت در دفتر برمی‌گرداند؛ بدون تأیید هیچ‌چیز
            // ذخیره نمی‌شود.
            val reversalPlan = creditReversalWriter.planForSave(toSave)
            reversalOnSelf = reversalPlan.entries
                .filter { it.invoiceId == toSave.id }
                .sumOf { it.amount }
            // جمع دفتر داخل همان تراکنش خوانده می‌شود تا پرداخت
            // هم‌زمان یا تطبیق بازشدن دیتابیس دوباره شمرده نشود.
            val adjustments = paymentLedgerAdjustments(
                isNew = invoice.id == 0L,
                existingPaidAmount = existing?.paidAmount ?: 0L,
                ledgerSum = if (invoice.id == 0L) {
                    0L
                } else {
                    invoiceDao.paymentSum(invoice.id)
                },
                newPaidAmount = toSave.paidAmount,
                issuedAt = toSave.issuedAt,
                now = now,
                existingCreditAmount = if (invoice.id == 0L) {
                    0L
                } else {
                    invoiceDao.getPayments(invoice.id)
                        .filter { it.type == PaymentType.CREDIT.value }
                        .sumOf { it.amount }
                },
            )
            val id = if (toSave.id == 0L) {
                invoiceDao.insert(toSave.toEntity())
            } else {
                // فاکتور حذف‌شده: صفر یعنی رکوردی نیست و چیزی نوشته نمی‌شود.
                if (invoiceDao.update(toSave.toEntity()) == 0) {
                    return@withTransaction -1L
                }
                invoiceDao.deleteItems(toSave.id)
                invoiceDao.deleteExtraCharges(toSave.id)
                toSave.id
            }
            invoiceDao.insertItems(
                toSave.items.mapIndexed { index, item ->
                    item.toEntity(invoiceId = id, sortOrder = index)
                },
            )
            if (toSave.extraCharges.isNotEmpty()) {
                invoiceDao.insertExtraCharges(
                    toSave.extraCharges.mapIndexed { index, charge ->
                        charge.toEntity(invoiceId = id, sortOrder = index)
                    },
                )
            }
            adjustments.forEach { adjustment ->
                invoiceDao.insertPayment(
                    InvoicePaymentEntity(
                        invoiceId = id,
                        amount = adjustment.amount,
                        type = adjustment.type.value,
                        checkNumber = null,
                        checkDueAt = null,
                        paidAt = adjustment.paidAt,
                        createdAt = adjustment.createdAt,
                    ),
                )
            }
            // برگشت بستانکاری تأییدشده در همان تراکنش ثبت می‌شود تا
            // ذخیره و برگشت از هم جدا نشوند.
            creditReversalWriter.requireConfirmationOrApply(
                plan = reversalPlan,
                confirmed = creditReversalConfirmed,
                now = now,
            )
            // شمارنده شماره سند در همان تراکنش دست‌کم تا شماره
            // ذخیره‌شده جلو می‌رود تا حذف سند شماره‌اش را آزاد نکند.
            val counter = invoiceDao.counterValue(INVOICE_NUMBER_COUNTER_KEY)
                ?: run {
                    val initial = initialInvoiceCounter(invoiceDao.allNumbers())
                    invoiceDao.insertCounterIgnore(
                        DocumentCounterEntity(INVOICE_NUMBER_COUNTER_KEY, initial),
                    )
                    invoiceDao.counterValue(INVOICE_NUMBER_COUNTER_KEY) ?: initial
                }
            invoiceDao.raiseCounter(
                INVOICE_NUMBER_COUNTER_KEY,
                invoiceCounterAfterSave(counter, toSave.number),
            )
            // قالب ردیف‌های فاکتور صادرشده «استفاده‌شده» است؛
            // پیش‌فاکتور و پیش‌نویس و لغوشده آخرین استفاده را جلو نمی‌برند.
            if (
                toSave.type == InvoiceType.INVOICE &&
                toSave.status != InvoiceStatus.DRAFT &&
                toSave.status != InvoiceStatus.CANCELLED
            ) {
                val templateIds = toSave.items.mapNotNull { it.templateId }.distinct()
                if (templateIds.isNotEmpty()) {
                    templateDao.markUsed(templateIds, now)
                }
            }
            id
        }
        if (savedId < 0) return null
        val savedPaid = toSave.paidAmount - reversalOnSelf
        return toSave.copy(
            id = savedId,
            paidAmount = savedPaid,
            status = if (reversalOnSelf > 0L) {
                ir.ramin00542.boxmaking.feature.invoices.domain.model
                    .deriveStatus(InvoiceStatus.ISSUED, toSave.total, savedPaid)
            } else {
                toSave.status
            },
        )
    }

    /**
     * هزینه‌های اضافی آماده ذخیره: فهرست تازه تمیز و بازشماره می‌شود
     * و سند قدیمیِ فقط‌extraFee به یک ردیف با همان عنوان و مبلغ
     * تبدیل می‌شود. هزینه صفر ردیفی نمی‌سازد.
     */
    private fun normalizedExtraCharges(invoice: Invoice): List<InvoiceExtraCharge> {
        if (invoice.extraCharges.isNotEmpty()) {
            return invoice.extraCharges
                .sortedBy { it.sortOrder }
                .mapIndexed { index, charge ->
                    charge.copy(title = charge.title.trim(), sortOrder = index)
                }
        }
        if (invoice.extraFee == 0L) return emptyList()
        return listOf(
            InvoiceExtraCharge(
                title = invoice.extraFeeLabel?.trim()?.ifBlank { null }
                    ?: "هزینه اضافی",
                amount = invoice.extraFee,
                sortOrder = 0,
            ),
        )
    }
}
