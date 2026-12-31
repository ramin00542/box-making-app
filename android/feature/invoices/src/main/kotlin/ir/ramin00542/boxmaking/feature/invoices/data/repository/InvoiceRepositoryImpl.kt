package ir.ramin00542.boxmaking.feature.invoices.data.repository

import androidx.room.withTransaction
import ir.ramin00542.boxmaking.core.common.INVOICE_NUMBER_COUNTER_KEY
import ir.ramin00542.boxmaking.core.common.escapeLikePattern
import ir.ramin00542.boxmaking.core.common.initialInvoiceCounter
import ir.ramin00542.boxmaking.core.common.invoiceCounterAfterSave
import ir.ramin00542.boxmaking.core.common.nextInvoiceNumberFromCounter
import ir.ramin00542.boxmaking.core.common.searchDigits
import ir.ramin00542.boxmaking.core.common.toPersianMeasureText
import ir.ramin00542.boxmaking.core.database.BoxMakingDatabase
import ir.ramin00542.boxmaking.core.database.dao.CustomerDao
import ir.ramin00542.boxmaking.core.database.dao.CuttingTemplateDao
import ir.ramin00542.boxmaking.core.database.dao.InvoiceDao
import ir.ramin00542.boxmaking.core.database.entity.DocumentCounterEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoicePaymentEntity
import ir.ramin00542.boxmaking.feature.invoices.data.mapper.toDomain
import ir.ramin00542.boxmaking.feature.invoices.data.mapper.toEntity
import ir.ramin00542.boxmaking.feature.invoices.domain.model.CustomerCreditSummary
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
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
import ir.ramin00542.boxmaking.feature.invoices.domain.model.customerCreditSummary
import ir.ramin00542.boxmaking.feature.invoices.domain.model.deriveStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.extraChargesTotal
import ir.ramin00542.boxmaking.feature.invoices.domain.model.paymentLedgerAdjustments
import ir.ramin00542.boxmaking.feature.invoices.domain.repository.InvoiceRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** پیاده‌سازی محلی Repository فاکتور با Room؛ آفلاین و روی گوشی. */
class InvoiceRepositoryImpl @Inject constructor(
    private val database: BoxMakingDatabase,
    private val invoiceDao: InvoiceDao,
    private val customerDao: CustomerDao,
    private val templateDao: CuttingTemplateDao,
) : InvoiceRepository {

    override fun observeInvoices(
        query: String,
        status: InvoiceStatus?,
        type: InvoiceType?,
    ): Flow<List<InvoiceListItem>> {
        val digits = searchDigits(query)
        return invoiceDao.observeAll(
            query = escapeLikePattern(query),
            digits = escapeLikePattern(digits),
            status = status?.value.orEmpty(),
            type = type?.value.orEmpty(),
        ).map { rows -> rows.map { it.toDomain() } }
    }

    override fun observeOpenRemaining(): Flow<Long> =
        invoiceDao.observeOpenRemaining()

    override fun observeInvoice(id: Long): Flow<Invoice?> =
        invoiceDao.observeWithItems(id).map { it?.toDomain() }

    override suspend fun getInvoice(id: Long): Invoice? =
        invoiceDao.getWithItems(id)?.toDomain()

    override suspend fun findByNumber(number: String): Invoice? =
        invoiceDao.getByNumberWithItems(number)?.toDomain()

    override suspend fun suggestNextNumber(): String =
        nextInvoiceNumberFromCounter(invoiceDao.ensureInvoiceCounter())

    override suspend fun saveInvoice(invoice: Invoice): Invoice? {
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
        val savedId = database.withTransaction {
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
        return if (savedId < 0) null else toSave.copy(id = savedId)
    }

    override suspend fun deleteInvoice(invoice: Invoice) {
        // شمارنده شماره سند دست نمی‌خورد تا شماره حذف‌شده دوباره استفاده نشود.
        invoiceDao.delete(invoice.toEntity())
    }

    override suspend fun recordPayment(
        id: Long,
        amount: Long,
        type: PaymentType,
        checkNumber: String?,
        checkDueAt: Long?,
        paidAt: Long,
    ): Boolean {
        if (amount <= 0 || type == PaymentType.ADJUSTMENT ||
            type == PaymentType.CREDIT
        ) {
            return false
        }
        if (InvoiceValidator.validatePaymentDetails(type, checkNumber, checkDueAt) != null) {
            return false
        }
        // خواندن مانده، ثبت در دفتر پرداخت و به‌روزکردن سند یک تراکنش است
        // تا مرگ پروسه یا پرداخت هم‌زمان دفتر و مانده را از هم جدا نکند.
        return database.withTransaction {
            val entity = invoiceDao.getById(id) ?: return@withTransaction false
            if (!entity.canAcceptPayment()) return@withTransaction false
            // پرداخت بیشتر از مانده مجاز است و اضافه‌اش بستانکاری
            // مشتری می‌شود؛ فقط سرریز پرداخت‌شده بسته است.
            if (entity.paidAmount > 0 && amount > Long.MAX_VALUE - entity.paidAmount) {
                return@withTransaction false
            }
            applyPayment(entity, amount, type, checkNumber, checkDueAt, paidAt)
        }
    }

    override suspend fun markPaid(
        id: Long,
        type: PaymentType,
        checkNumber: String?,
        checkDueAt: Long?,
        paidAt: Long,
    ): Boolean {
        if (type == PaymentType.ADJUSTMENT || type == PaymentType.CREDIT ||
            InvoiceValidator.validatePaymentDetails(type, checkNumber, checkDueAt) != null
        ) {
            return false
        }
        return database.withTransaction {
            val entity = invoiceDao.getById(id) ?: return@withTransaction false
            if (!entity.canAcceptPayment()) return@withTransaction false
            val remaining = entity.total - entity.paidAmount
            // سند تسویه‌شده پرداخت تازه‌ای در دفتر نمی‌خواهد.
            if (remaining <= 0) return@withTransaction true
            applyPayment(entity, remaining, type, checkNumber, checkDueAt, paidAt)
        }
    }

    override fun observeCustomerCredit(
        customerId: Long?,
    ): Flow<CustomerCreditSummary> {
        if (customerId == null) {
            return flowOf(CustomerCreditSummary())
        }
        return combine(
            invoiceDao.observeForCustomerEntities(customerId),
            invoiceDao.observePaymentsForCustomer(customerId),
        ) { invoices, payments ->
            customerCreditSummary(
                customerId = customerId,
                invoices = invoices.map { it.toDomain() },
                payments = payments.map { it.toDomain() },
            )
        }
    }

    override suspend fun getCustomerCredit(
        customerId: Long?,
    ): CustomerCreditSummary {
        if (customerId == null) return CustomerCreditSummary()
        return customerCreditSummary(
            customerId = customerId,
            invoices = invoiceDao.getForCustomer(customerId).map { it.toDomain() },
            payments = invoiceDao.getPaymentsForCustomer(customerId)
                .map { it.toDomain() },
        )
    }

    override suspend fun applyCustomerCredit(
        invoiceId: Long,
        amount: Long,
        paidAt: Long,
    ): Boolean {
        if (amount <= 0) return false
        // خواندن مانده و بستانکاری قابل اعمال و ثبت پرداخت بستانکاری
        // یک تراکنش است تا اعمال هم‌زمان روی دو فاکتور یا ویرایش سند
        // منبع، بستانکاری را از سقفش بیشتر نکند.
        return database.withTransaction {
            val entity = invoiceDao.getById(invoiceId)
                ?: return@withTransaction false
            val customerId = entity.customerId ?: return@withTransaction false
            if (!entity.canAcceptPayment()) return@withTransaction false
            val remaining = entity.total - entity.paidAmount
            if (remaining <= 0 || amount > remaining) {
                return@withTransaction false
            }
            val credit = customerCreditSummary(
                customerId = customerId,
                invoices = invoiceDao.getForCustomer(customerId)
                    .map { it.toDomain() },
                payments = invoiceDao.getPaymentsForCustomer(customerId)
                    .map { it.toDomain() },
            )
            if (amount > credit.availableCredit) {
                return@withTransaction false
            }
            applyPayment(
                entity = entity,
                amount = amount,
                type = PaymentType.CREDIT,
                checkNumber = null,
                checkDueAt = null,
                paidAt = paidAt,
            )
        }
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

    /** ثبت پرداخت در دفتر و به‌روزکردن سند؛ باید داخل تراکنش صدا زده شود. */
    private suspend fun applyPayment(
        entity: InvoiceEntity,
        amount: Long,
        type: PaymentType,
        checkNumber: String?,
        checkDueAt: Long?,
        paidAt: Long,
    ): Boolean {
        val now = System.currentTimeMillis()
        val isCheck = type == PaymentType.CHECK
        invoiceDao.insertPayment(
            InvoicePaymentEntity(
                invoiceId = entity.id,
                amount = amount,
                type = type.value,
                checkNumber = checkNumber?.trim()?.ifBlank { null }.takeIf { isCheck },
                checkDueAt = checkDueAt.takeIf { isCheck },
                paidAt = paidAt,
                createdAt = now,
            ),
        )
        val paidAmount = entity.paidAmount + amount
        return invoiceDao.update(
            entity.copy(
                paidAmount = paidAmount,
                status = deriveStatus(
                    InvoiceStatus.ISSUED,
                    entity.total,
                    paidAmount,
                ).value,
                lastPaymentType = type.value,
                lastPaymentAmount = amount,
                lastPaymentAt = paidAt,
                lastPaymentCheckNumber =
                    checkNumber?.trim()?.ifBlank { null }.takeIf { isCheck },
                lastPaymentCheckDueAt = checkDueAt.takeIf { isCheck },
                updatedAt = now,
            ),
        ) > 0
    }

    /**
     * فقط فاکتور صادرشده پرداخت تازه می‌گیرد؛ پیش‌فاکتور صادرشده و
     * پیش‌نویس و لغوشده پرداخت نمی‌گیرند تا پرداختی ساخته نشود که
     * در گزارش مالی شمرده نمی‌شود.
     */
    private fun InvoiceEntity.canAcceptPayment(): Boolean =
        type == InvoiceType.INVOICE.value &&
            (status == InvoiceStatus.ISSUED.value ||
                status == InvoiceStatus.PARTIAL.value ||
                status == InvoiceStatus.PAID.value)

    /** سند پرداخت یا ردیف دفتر دارد و نباید از گزارش مالی بیرون برود؟ */
    private suspend fun InvoiceEntity.hasPayments(): Boolean =
        paidAmount != 0L || invoiceDao.paymentSum(id) != 0L

    override suspend fun setStatus(id: Long, choice: InvoiceStatus): Boolean =
        database.withTransaction {
            val entity = invoiceDao.getById(id) ?: return@withTransaction false
            // لغو یا پیش‌نویس‌کردن سند پرداخت‌شده پرداختش را از
            // گزارش مالی حذف می‌کند؛ بسته است. سند قدیمیِ از قبل
            // لغوشده یا پیش‌نویس با پرداخت دست نمی‌خورد.
            if ((choice == InvoiceStatus.DRAFT ||
                    choice == InvoiceStatus.CANCELLED) &&
                entity.status != choice.value && entity.hasPayments()
            ) {
                return@withTransaction false
            }
            val now = System.currentTimeMillis()
            invoiceDao.update(
                entity.copy(
                    status = deriveStatus(choice, entity.total, entity.paidAmount).value,
                    issuedConfirmedAt = when {
                        // برگشت به پیش‌نویس یعنی صدور لغو شده است.
                        choice == InvoiceStatus.DRAFT -> null
                        choice == InvoiceStatus.ISSUED &&
                            entity.type == InvoiceType.INVOICE.value &&
                            entity.issuedConfirmedAt == null -> now
                        else -> entity.issuedConfirmedAt
                    },
                    updatedAt = now,
                ),
            ) > 0
        }

    override suspend fun issueInvoice(id: Long, issuedAt: Long): Boolean =
        database.withTransaction {
            val entity = invoiceDao.getById(id) ?: return@withTransaction false
            if (entity.status == InvoiceStatus.CANCELLED.value) {
                return@withTransaction false
            }
            // فاکتور صادرشده دوباره صادر نمی‌شود؛ پیش‌فاکتور و پیش‌نویس
            // فاکتور با همین روش صادر می‌شوند. فاکتور قدیمیِ بدون تأیید
            // صدور هم صادرشده حساب می‌شود و تاریخش دست نمی‌خورد.
            if (entity.type == InvoiceType.INVOICE.value &&
                (entity.issuedConfirmedAt != null ||
                    entity.status != InvoiceStatus.DRAFT.value)
            ) {
                return@withTransaction false
            }
            invoiceDao.update(
                entity.copy(
                    type = InvoiceType.INVOICE.value,
                    status = deriveStatus(
                        InvoiceStatus.ISSUED,
                        entity.total,
                        entity.paidAmount,
                    ).value,
                    issuedAt = issuedAt,
                    issuedConfirmedAt = issuedAt,
                    updatedAt = System.currentTimeMillis(),
                ),
            ) > 0
        }

    override suspend fun revertToProforma(id: Long): Boolean =
        database.withTransaction {
            val entity = invoiceDao.getById(id) ?: return@withTransaction false
            if (entity.type != InvoiceType.INVOICE.value) return@withTransaction false
            // برگشت سند پرداخت‌شده به پیش‌فاکتور پرداختش را از گزارش
            // مالی حذف می‌کند؛ بسته است.
            if (entity.hasPayments()) return@withTransaction false
            invoiceDao.update(
                entity.copy(
                    type = InvoiceType.PROFORMA.value,
                    status = InvoiceStatus.DRAFT.value,
                    issuedConfirmedAt = null,
                    updatedAt = System.currentTimeMillis(),
                ),
            ) > 0
        }

    override suspend fun setDeliveryStatus(
        id: Long,
        deliveryStatus: DeliveryStatus,
    ): Boolean = database.withTransaction {
        val entity = invoiceDao.getById(id) ?: return@withTransaction false
        // سند پیش‌نویس یا لغوشده تازه ارسال‌شده نمی‌شود؛ ارسال‌شده
        // قدیمی همان‌طور می‌ماند و «ارسال نشده» همیشه مجاز است.
        if (deliveryStatus == DeliveryStatus.SENT &&
            entity.deliveryStatus != DeliveryStatus.SENT.value &&
            (entity.status == InvoiceStatus.DRAFT.value ||
                entity.status == InvoiceStatus.CANCELLED.value)
        ) {
            return@withTransaction false
        }
        invoiceDao.update(
            entity.copy(
                deliveryStatus = deliveryStatus.value,
                updatedAt = System.currentTimeMillis(),
            ),
        ) > 0
    }

    override suspend fun setReceiptPhotoPath(id: Long, photoPath: String?): Boolean =
        database.withTransaction {
            val entity = invoiceDao.getById(id) ?: return@withTransaction false
            invoiceDao.update(
                entity.copy(
                    receiptPhotoPath = photoPath?.trim()?.ifBlank { null },
                    updatedAt = System.currentTimeMillis(),
                ),
            ) > 0
        }

    override fun observeCustomerExportInfo(
        customerId: Long?,
    ): Flow<InvoiceCustomerExportInfo> {
        if (customerId == null) return flowOf(InvoiceCustomerExportInfo())
        return combine(
            customerDao.observeById(customerId),
            observeCustomerCredit(customerId),
        ) { customer, credit ->
            if (customer == null) {
                InvoiceCustomerExportInfo()
            } else {
                InvoiceCustomerExportInfo(
                    address = customer.address?.takeIf { it.isNotBlank() },
                    // مانده کل حساب؛ منفی یعنی بستانکاری مشتری.
                    totalRemainingToman = credit.balance,
                    balanceToman = credit.balance,
                    availableCreditToman = credit.availableCredit,
                )
            }
        }
    }

    override fun observeCustomerOptions(): Flow<List<InvoiceCustomerOption>> =
        customerDao.observeOptions().map { customers ->
            customers.map {
                InvoiceCustomerOption(
                    id = it.id,
                    name = it.name,
                    brand = it.brand,
                    mobile = it.mobile,
                    address = it.address,
                )
            }
        }

    override fun observeTemplateOptions(): Flow<List<InvoiceTemplateOption>> =
        templateDao.observeOptions().map { templates ->
            templates.map { template ->
                val dims = listOfNotNull(
                    template.lengthMm,
                    template.widthMm,
                    template.heightMm,
                )
                InvoiceTemplateOption(
                    id = template.id,
                    code = template.code,
                    name = template.name,
                    dimensionsText = if (dims.isEmpty()) {
                        null
                    } else {
                        dims.joinToString("×") { it.toPersianMeasureText() }
                    },
                    isStarred = template.isStarred,
                )
            }
        }

    override suspend fun addQuickCustomer(name: String): InvoiceCustomerOption? {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return null
        val now = System.currentTimeMillis()
        val id = customerDao.insert(
            ir.ramin00542.boxmaking.core.database.entity.CustomerEntity(
                name = cleaned,
                createdAt = now,
                updatedAt = now,
            ),
        )
        return InvoiceCustomerOption(id = id, name = cleaned, brand = null)
    }
}
