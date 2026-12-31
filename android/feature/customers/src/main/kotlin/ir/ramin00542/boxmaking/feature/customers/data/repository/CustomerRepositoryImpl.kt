package ir.ramin00542.boxmaking.feature.customers.data.repository

import androidx.room.withTransaction
import ir.ramin00542.boxmaking.core.database.BoxMakingDatabase
import ir.ramin00542.boxmaking.core.database.dao.CustomerDao
import ir.ramin00542.boxmaking.core.database.dao.CuttingTemplateDao
import ir.ramin00542.boxmaking.core.database.dao.InvoiceDao
import ir.ramin00542.boxmaking.feature.customers.data.mapper.toDomain
import ir.ramin00542.boxmaking.feature.customers.data.mapper.toEntity
import ir.ramin00542.boxmaking.feature.customers.data.mapper.toSummary
import ir.ramin00542.boxmaking.feature.customers.domain.model.Customer
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerInvoices
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerListItem
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerTemplateSummary
import ir.ramin00542.boxmaking.feature.customers.domain.model.customerMatchesSearch
import ir.ramin00542.boxmaking.feature.customers.domain.model.customerOpenRemaining
import ir.ramin00542.boxmaking.feature.customers.domain.repository.CustomerRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** پیاده‌سازی محلی Repository مشتری با Room؛ آفلاین و روی گوشی. */
class CustomerRepositoryImpl @Inject constructor(
    private val database: BoxMakingDatabase,
    private val customerDao: CustomerDao,
    private val templateDao: CuttingTemplateDao,
    private val invoiceDao: InvoiceDao,
) : CustomerRepository {

    override fun observeCustomers(query: String): Flow<List<CustomerListItem>> {
        // جستجو در حافظه و با نرمال‌سازی فارسی انجام می‌شود تا «ي/ك»
        // و رقم فارسی شماره هم مشتری را پیدا کنند؛ مقیاس داده محلی است.
        // مانده حساب کارت از همان خلاصه سندها و قاعده جزئیات مشتری
        // حساب می‌شود تا عدد کارت و صفحه مشتری همیشه یکی باشد.
        return combine(
            customerDao.observeAll("", ""),
            invoiceDao.observeAll("", "", "", ""),
        ) { allRows, invoiceRows ->
            val rows = allRows.filter {
                customerMatchesSearch(it.customer.toDomain(), query)
            }
            val summariesByCustomer = invoiceRows
                .filter { it.invoice.customerId != null }
                .groupBy { it.invoice.customerId }
                .mapValues { (_, customerRows) ->
                    customerRows.map { it.toSummary() }
                }
            rows.map {
                CustomerListItem(
                    customer = it.customer.toDomain(),
                    templateCount = it.templateCount,
                    openRemaining = customerOpenRemaining(
                        summariesByCustomer[it.customer.id].orEmpty(),
                    ),
                )
            }
        }
    }

    override fun observeCustomer(id: Long): Flow<Customer?> =
        customerDao.observeById(id).map { it?.toDomain() }

    override suspend fun getCustomer(id: Long): Customer? =
        customerDao.getById(id)?.toDomain()

    override suspend fun getAllCustomers(): List<Customer> =
        customerDao.observeOptions().first().map { it.toDomain() }

    override fun observeTemplates(customerId: Long): Flow<List<CustomerTemplateSummary>> =
        templateDao.observeForCustomer(customerId)
            .map { rows -> rows.map { it.toSummary() } }

    override fun observeInvoices(customerId: Long): Flow<CustomerInvoices> =
        invoiceDao.observeForCustomer(customerId).map { rows ->
            val invoices = rows.map { it.toSummary() }
            CustomerInvoices(
                invoices = invoices,
                // پیش‌فاکتور بدهی مشتری نیست و در مانده حساب نمی‌شود.
                totalRemaining = customerOpenRemaining(invoices),
            )
        }

    override suspend fun saveCustomer(customer: Customer): Customer? {
        val now = System.currentTimeMillis()
        return if (customer.id == 0L) {
            val toInsert = customer.copy(createdAt = now, updatedAt = now)
            val id = customerDao.insert(toInsert.toEntity())
            toInsert.copy(id = id)
        } else {
            val toUpdate = customer.copy(updatedAt = now)
            if (customerDao.update(toUpdate.toEntity()) == 0) null else toUpdate
        }
    }

    override suspend fun deleteCustomer(customer: Customer) {
        // قالب‌ها می‌مانند و اتصالشان جدا می‌شود؛ فاکتورها با کلید خارجی
        // SET NULL خودکار جدا می‌شوند و سندها سالم می‌مانند.
        // جدا کردن قالب‌ها و حذف مشتری یک تراکنش است تا مرگ پروسه بین
        // آن‌ها اتصال‌ها را بی‌برگشت از بین نبرد.
        database.withTransaction {
            templateDao.detachCustomer(customer.id)
            customerDao.delete(customer.toEntity())
        }
    }
}
