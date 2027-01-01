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
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceValidator
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.customerCreditSummary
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

    /** ذخیره سند به نویسنده هم‌مسئولیت سپرده می‌شود. */
    private val saveWriter = InvoiceSaveWriter(
        database = database,
        invoiceDao = invoiceDao,
        customerDao = customerDao,
        templateDao = templateDao,
    )

    private val folderWriter = InvoiceFolderWriter(database, database.invoiceFolderDao())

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

    override suspend fun saveInvoice(invoice: Invoice): Invoice? =
        saveWriter.saveInvoice(invoice)

    override suspend fun creditReversalPlanForSave(
        invoice: Invoice,
    ): ir.ramin00542.boxmaking.feature.invoices.domain.model
        .CreditReversalPlan =
        CreditReversalWriter(invoiceDao).planForSave(invoice)

    override suspend fun creditReversalPlanForDelete(
        invoice: Invoice,
    ): ir.ramin00542.boxmaking.feature.invoices.domain.model
        .CreditReversalPlan =
        CreditReversalWriter(invoiceDao).planForDelete(invoice)

    override suspend fun saveInvoice(
        invoice: Invoice,
        creditReversalConfirmed: Boolean,
    ): Invoice? = saveWriter.saveInvoice(invoice, creditReversalConfirmed)

    override suspend fun deleteInvoice(
        invoice: Invoice,
        creditReversalConfirmed: Boolean,
    ) {
        // حذف سند منبع و برگشت بستانکاری اعمال‌شده یک تراکنش است؛
        // بدون تأیید کاربر هیچ‌کدام انجام نمی‌شود.
        database.withTransaction {
            val writer = CreditReversalWriter(invoiceDao)
            writer.requireConfirmationOrApply(
                plan = writer.planForDelete(invoice),
                confirmed = creditReversalConfirmed,
                now = System.currentTimeMillis(),
                skipInvoiceId = invoice.id,
            )
            // شمارنده شماره سند دست نمی‌خورد تا شماره حذف‌شده دوباره
            // استفاده نشود.
            invoiceDao.delete(invoice.toEntity())
        }
    }

    override suspend fun deleteInvoice(invoice: Invoice) {
        deleteInvoice(invoice, creditReversalConfirmed = false)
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

    override fun observeInvoiceFolders(): Flow<List<InvoiceFolder>> =
        folderWriter.observeFolders()
    override suspend fun createInvoiceFolder(name: String): String? =
        folderWriter.createFolder(name)
    override suspend fun renameInvoiceFolder(id: Long, name: String): String? =
        folderWriter.renameFolder(id, name)
    override suspend fun deleteInvoiceFolder(id: Long): Boolean =
        folderWriter.deleteFolder(id)
    override suspend fun moveInvoiceToFolder(invoiceId: Long, folderId: Long?): Boolean =
        folderWriter.moveInvoice(invoiceId, folderId)
}
