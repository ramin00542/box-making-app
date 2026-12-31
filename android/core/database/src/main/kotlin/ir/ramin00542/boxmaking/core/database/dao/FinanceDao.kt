package ir.ramin00542.boxmaking.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ir.ramin00542.boxmaking.core.database.entity.CustomerEntity
import ir.ramin00542.boxmaking.core.database.entity.CuttingTemplateEntity
import ir.ramin00542.boxmaking.core.database.entity.ExpenseCategoryEntity
import ir.ramin00542.boxmaking.core.database.entity.ExpenseEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceItemEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoicePaymentEntity
import kotlinx.coroutines.flow.Flow

/**
 * داده بخش حساب کارگاه: خرج‌ها و دسته‌ها و منابع گزارش سود (فاکتور،
 * ردیف، دفتر پرداخت، مشتری و قالب). محاسبه سود در ماژول finance است و
 * اینجا فقط خواندن و نوشتن Room انجام می‌شود.
 */
@Dao
interface FinanceDao {

    @Query(
        "SELECT * FROM expenses " +
            "ORDER BY expenseAt DESC, createdAt DESC, id DESC",
    )
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE id = :id")
    fun observeExpense(id: Long): Flow<ExpenseEntity?>

    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getExpense(id: Long): ExpenseEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertExpense(entity: ExpenseEntity): Long

    /** ساخت نمونه ماهانه خرج تکرارشونده؛ تکراری همان ماه بی‌صدا رد می‌شود. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertExpenseIgnore(entity: ExpenseEntity): Long

    @Update
    suspend fun updateExpense(entity: ExpenseEntity): Int

    @Delete
    suspend fun deleteExpense(entity: ExpenseEntity)

    @Query(
        "SELECT * FROM expense_categories ORDER BY isCustom ASC, sortOrder ASC, name ASC",
    )
    fun observeCategories(): Flow<List<ExpenseCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategoryIgnore(entity: ExpenseCategoryEntity): Long

    @Query("SELECT * FROM invoices ORDER BY createdAt DESC, id DESC")
    fun observeInvoices(): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoice_items ORDER BY invoiceId ASC, sortOrder ASC, id ASC")
    fun observeInvoiceItems(): Flow<List<InvoiceItemEntity>>

    @Query("SELECT * FROM invoice_payments ORDER BY paidAt ASC, id ASC")
    fun observeInvoicePayments(): Flow<List<InvoicePaymentEntity>>

    @Query(
        "SELECT * FROM customers " +
            "ORDER BY isSample ASC, createdAt DESC, id DESC",
    )
    fun observeCustomers(): Flow<List<CustomerEntity>>

    @Query(
        "SELECT * FROM cutting_templates " +
            "ORDER BY updatedAt DESC, createdAt DESC, id DESC",
    )
    fun observeTemplates(): Flow<List<CuttingTemplateEntity>>
}
