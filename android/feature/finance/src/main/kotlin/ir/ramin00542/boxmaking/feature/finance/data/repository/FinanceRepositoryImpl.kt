package ir.ramin00542.boxmaking.feature.finance.data.repository

import ir.ramin00542.boxmaking.core.database.dao.FinanceDao
import ir.ramin00542.boxmaking.core.database.dao.WorkshopDao
import ir.ramin00542.boxmaking.core.database.entity.DEFAULT_EXPENSE_CATEGORIES
import ir.ramin00542.boxmaking.core.database.entity.ExpenseCategoryEntity
import ir.ramin00542.boxmaking.core.database.entity.SalesReturnEntity
import ir.ramin00542.boxmaking.feature.finance.data.mapper.toDomain
import ir.ramin00542.boxmaking.feature.finance.data.mapper.toEntity
import ir.ramin00542.boxmaking.feature.finance.data.mapper.toFinanceInvoice
import ir.ramin00542.boxmaking.feature.finance.data.mapper.toFinanceItem
import ir.ramin00542.boxmaking.feature.finance.data.mapper.toFinancePayment
import ir.ramin00542.boxmaking.feature.finance.data.mapper.toLinkOption
import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpenseCategory
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceData
import ir.ramin00542.boxmaking.feature.finance.domain.model.SalesReturn
import ir.ramin00542.boxmaking.feature.finance.domain.repository.FinanceRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import ir.ramin00542.boxmaking.feature.finance.domain.model.recurringInstanceForCurrentMonth

/**
 * پیاده‌سازی داده حساب کارگاه.
 *
 * برگشت از فروش از [WorkshopDao.observeReturns] خوانده می‌شود؛
 * قرارداد با تیم دیتابیس:
 * `WorkshopDao` در `core.database.dao` با متد
 * `observeReturns(): Flow<List<SalesReturnEntity>>` و
 * `SalesReturnEntity` در `core.database.entity` از جدول
 * `sales_returns` با `amount: Long` (تومان) و
 * `returnedAt: Long` (میلی‌ثانیه epoch)؛ بقیه فیلدهای entity
 * هم به همان مدل [SalesReturn] بخش کارگاه نگاشت می‌شود.
 */
class FinanceRepositoryImpl @Inject constructor(
    private val dao: FinanceDao,
    private val workshopDao: WorkshopDao,
) : FinanceRepository {

    override fun observeData(): Flow<FinanceData> = combine(
        dao.observeExpenses(),
        dao.observeCategories(),
        dao.observeInvoices(),
        dao.observeInvoiceItems(),
        dao.observeInvoicePayments(),
        dao.observeCustomers(),
        dao.observeTemplates(),
        workshopDao.observeReturns(),
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val expenses = values[0] as List<ir.ramin00542.boxmaking.core.database.entity.ExpenseEntity>
        @Suppress("UNCHECKED_CAST")
        val categories =
            values[1] as List<ExpenseCategoryEntity>
        @Suppress("UNCHECKED_CAST")
        val invoices =
            values[2] as List<ir.ramin00542.boxmaking.core.database.entity.InvoiceEntity>
        @Suppress("UNCHECKED_CAST")
        val items =
            values[3] as List<ir.ramin00542.boxmaking.core.database.entity.InvoiceItemEntity>
        @Suppress("UNCHECKED_CAST")
        val payments =
            values[4] as List<ir.ramin00542.boxmaking.core.database.entity.InvoicePaymentEntity>
        @Suppress("UNCHECKED_CAST")
        val customers =
            values[5] as List<ir.ramin00542.boxmaking.core.database.entity.CustomerEntity>
        @Suppress("UNCHECKED_CAST")
        val templates =
            values[6] as List<ir.ramin00542.boxmaking.core.database.entity.CuttingTemplateEntity>
        @Suppress("UNCHECKED_CAST")
        val returns = values[7] as List<SalesReturnEntity>

        val customerLabels = customers.associate { customer ->
            customer.id to if (customer.brand.isNullOrBlank()) {
                customer.name
            } else {
                "${customer.name} · ${customer.brand}"
            }
        }
        FinanceData(
            expenses = expenses.map { it.toDomain() },
            categories = mergeDefaultCategories(categories.map { it.toDomain() }),
            invoices = invoices.map { invoice ->
                invoice.toFinanceInvoice(
                    invoice.customerId?.let { customerLabels[it] },
                )
            },
            items = items.map { it.toFinanceItem() },
            payments = payments.map { it.toFinancePayment() },
            returns = returns.map { entity ->
                SalesReturn(
                    id = entity.id,
                    invoiceId = entity.invoiceId,
                    invoiceNumber = entity.invoiceNumber,
                    customerName = entity.customerName,
                    amountToman = entity.amount,
                    returnedAt = entity.returnedAt,
                    reason = entity.reason,
                    materialId = entity.materialId,
                    restockQuantity = entity.restockQuantity,
                )
            },
            customerOptions = customers.map { it.toLinkOption() },
            templateOptions = templates.map { it.toLinkOption() },
            invoiceOptions = invoices.map { invoice ->
                invoice.toLinkOption(invoice.customerId?.let { customerLabels[it] })
            },
        )
    }

    /**
     * دسته‌های آماده همیشه در فهرست‌اند، حتی اگر دیتابیس قدیمی یا نصب
     * تازه به هر دلیل ردیفشان را نداشته باشد؛ دسته کاربر بعد از آن‌ها می‌آید.
     */
    private fun mergeDefaultCategories(
        stored: List<ExpenseCategory>,
    ): List<ExpenseCategory> {
        val storedNames = stored.mapTo(HashSet()) { it.name }
        val defaults = DEFAULT_EXPENSE_CATEGORIES
            .filter { it !in storedNames }
            .map { ExpenseCategory(name = it, isCustom = false) }
        val orderedStored = stored.sortedWith(
            compareBy<ExpenseCategory> { it.isCustom }
                .thenBy {
                    DEFAULT_EXPENSE_CATEGORIES.indexOf(it.name)
                        .takeIf { index -> index >= 0 } ?: Int.MAX_VALUE
                }
                .thenBy { it.name },
        )
        // نام قدیمی دسته تیغ و قالب‌سازی به نام تازه برگشته و اگر هر دو
        // ردیف در دیتابیس قدیمی بوده، فقط یکی در فهرست می‌ماند.
        return (orderedStored + defaults).distinctBy { it.name }
    }

    override fun observeExpense(id: Long): Flow<Expense?> =
        dao.observeExpense(id).map { it?.toDomain() }

    override suspend fun getExpense(id: Long): Expense? =
        dao.getExpense(id)?.toDomain()

    override suspend fun saveExpense(expense: Expense): Long {
        val now = System.currentTimeMillis()
        val toSave = expense.copy(
            createdAt = if (expense.createdAt == 0L) now else expense.createdAt,
            updatedAt = now,
        )
        return if (toSave.id == 0L) {
            dao.insertExpense(toSave.toEntity())
        } else {
            if (dao.updateExpense(toSave.toEntity()) == 0) -1L else toSave.id
        }
    }

    override suspend fun deleteExpense(expense: Expense) {
        dao.deleteExpense(expense.toEntity())
    }

    override suspend fun addCategory(name: String) {
        val clean = name.trim()
        if (clean.isBlank()) return
        dao.insertCategoryIgnore(
            ExpenseCategoryEntity(
                name = clean,
                isCustom = clean !in DEFAULT_EXPENSE_CATEGORIES,
                sortOrder = DEFAULT_EXPENSE_CATEGORIES.size,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun createRecurringInstance(
        definitionId: Long,
        now: Long,
    ): Boolean {
        val data = observeData().first()
        val definition = data.expenses.firstOrNull { it.id == definitionId }
            ?: return false
        val instance = FinanceCalculator.recurringInstanceForCurrentMonth(
            data = data,
            definition = definition,
            now = now,
        ) ?: return false
        return dao.insertExpenseIgnore(instance.toEntity()) != -1L
    }
}
