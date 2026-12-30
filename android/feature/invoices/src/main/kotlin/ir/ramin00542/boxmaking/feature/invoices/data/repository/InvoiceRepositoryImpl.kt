package ir.ramin00542.boxmaking.feature.invoices.data.repository

import androidx.room.withTransaction
import ir.ramin00542.boxmaking.core.common.escapeLikePattern
import ir.ramin00542.boxmaking.core.common.nextInvoiceNumberFromCounter
import ir.ramin00542.boxmaking.core.common.searchDigits
import ir.ramin00542.boxmaking.core.common.toPersianMeasureText
import ir.ramin00542.boxmaking.core.database.BoxMakingDatabase
import ir.ramin00542.boxmaking.core.database.dao.CustomerDao
import ir.ramin00542.boxmaking.core.database.dao.CuttingTemplateDao
import ir.ramin00542.boxmaking.core.database.dao.InvoiceDao
import ir.ramin00542.boxmaking.core.database.entity.InvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoicePaymentEntity
import ir.ramin00542.boxmaking.feature.invoices.data.mapper.toDomain
import ir.ramin00542.boxmaking.feature.invoices.data.mapper.toEntity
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
import ir.ramin00542.boxmaking.feature.invoices.domain.model.deriveStatus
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
        invoiceDao.getByNumber(number)?.toDomain()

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
        val id = invoiceDao.saveWithItems(
            invoice = toSave.toEntity(),
            items = toSave.items.mapIndexed { index, item ->
                item.toEntity(invoiceId = toSave.id, sortOrder = index)
            },
        )
        return if (id < 0) null else toSave.copy(id = id)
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
        if (amount <= 0) return false
        if (InvoiceValidator.validatePaymentDetails(type, checkNumber, checkDueAt) != null) {
            return false
        }
        // خواندن مانده، ثبت در دفتر پرداخت و به‌روزکردن سند یک تراکنش است
        // تا مرگ پروسه یا پرداخت هم‌زمان دفتر و مانده را از هم جدا نکند.
        return database.withTransaction {
            val entity = invoiceDao.getById(id) ?: return@withTransaction false
            if (!entity.canAcceptPayment()) return@withTransaction false
            if (amount > entity.total - entity.paidAmount) return@withTransaction false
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
        if (InvoiceValidator.validatePaymentDetails(type, checkNumber, checkDueAt) != null) {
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

    /** سند پیش‌نویس یا لغوشده با پرداخت زنده نمی‌شود. */
    private fun InvoiceEntity.canAcceptPayment(): Boolean =
        status != InvoiceStatus.DRAFT.value &&
            status != InvoiceStatus.CANCELLED.value

    override suspend fun setStatus(id: Long, choice: InvoiceStatus): Boolean =
        database.withTransaction {
            val entity = invoiceDao.getById(id) ?: return@withTransaction false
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
            invoiceDao.observeCustomerOpenRemaining(customerId),
        ) { customer, totalRemaining ->
            if (customer == null) {
                InvoiceCustomerExportInfo()
            } else {
                InvoiceCustomerExportInfo(
                    address = customer.address?.takeIf { it.isNotBlank() },
                    totalRemainingToman = totalRemaining,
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
