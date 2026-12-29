package ir.ramin00542.boxmaking.feature.invoices.data.repository

import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import ir.ramin00542.boxmaking.core.common.toPersianMeasureText
import ir.ramin00542.boxmaking.core.database.dao.CustomerDao
import ir.ramin00542.boxmaking.core.database.dao.CuttingTemplateDao
import ir.ramin00542.boxmaking.core.database.dao.InvoiceDao
import ir.ramin00542.boxmaking.feature.invoices.data.mapper.toDomain
import ir.ramin00542.boxmaking.feature.invoices.data.mapper.toEntity
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.deriveStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.nextInvoiceNumber
import ir.ramin00542.boxmaking.feature.invoices.domain.repository.InvoiceRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** پیاده‌سازی محلی Repository فاکتور با Room؛ آفلاین و روی گوشی. */
class InvoiceRepositoryImpl @Inject constructor(
    private val invoiceDao: InvoiceDao,
    private val customerDao: CustomerDao,
    private val templateDao: CuttingTemplateDao,
) : InvoiceRepository {

    override fun observeInvoices(
        query: String,
        status: InvoiceStatus?,
        type: InvoiceType?,
    ): Flow<List<InvoiceListItem>> {
        val digits = normalizeNumberText(query)
            .takeIf { it.any { ch -> ch.isDigit() } }
            .orEmpty()
        return invoiceDao.observeAll(
            query = query,
            digits = digits,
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
        nextInvoiceNumber(invoiceDao.allNumbers())

    override suspend fun saveInvoice(invoice: Invoice): Invoice {
        val now = System.currentTimeMillis()
        val toSave = if (invoice.id == 0L) {
            invoice.copy(createdAt = now, updatedAt = now)
        } else {
            invoice.copy(updatedAt = now)
        }
        val id = invoiceDao.saveWithItems(
            invoice = toSave.toEntity(),
            items = toSave.items.mapIndexed { index, item ->
                item.toEntity(invoiceId = toSave.id, sortOrder = index)
            },
        )
        return toSave.copy(id = id)
    }

    override suspend fun deleteInvoice(invoice: Invoice) {
        invoiceDao.delete(invoice.toEntity())
    }

    override suspend fun recordPayment(id: Long, amount: Long) {
        val entity = invoiceDao.getById(id) ?: return
        val paidAmount = minOf(entity.total, entity.paidAmount + amount)
        invoiceDao.update(
            entity.copy(
                paidAmount = paidAmount,
                status = deriveStatus(
                    InvoiceStatus.ISSUED,
                    entity.total,
                    paidAmount,
                ).value,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun markPaid(id: Long) {
        val entity = invoiceDao.getById(id) ?: return
        invoiceDao.update(
            entity.copy(
                paidAmount = entity.total,
                status = deriveStatus(
                    InvoiceStatus.ISSUED,
                    entity.total,
                    entity.total,
                ).value,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun setStatus(id: Long, choice: InvoiceStatus) {
        val entity = invoiceDao.getById(id) ?: return
        invoiceDao.update(
            entity.copy(
                status = deriveStatus(choice, entity.total, entity.paidAmount).value,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    override fun observeCustomerOptions(): Flow<List<InvoiceCustomerOption>> =
        customerDao.observeOptions().map { customers ->
            customers.map {
                InvoiceCustomerOption(id = it.id, name = it.name, brand = it.brand)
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
                )
            }
        }
}
