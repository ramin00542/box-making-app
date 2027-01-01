package ir.ramin00542.boxmaking.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import ir.ramin00542.boxmaking.core.common.INVOICE_NUMBER_COUNTER_KEY
import ir.ramin00542.boxmaking.core.common.initialInvoiceCounter
import ir.ramin00542.boxmaking.core.common.invoiceCounterAfterSave
import ir.ramin00542.boxmaking.core.database.entity.CustomerEntity
import ir.ramin00542.boxmaking.core.database.entity.DocumentCounterEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceExtraChargeEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceItemEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoicePaymentEntity
import kotlinx.coroutines.flow.Flow

/** فاکتور با مشتری وصل‌شده، هزینه‌های اضافی و شمار ردیف‌ها برای کارت فهرست. */
data class InvoiceListRow(
    @Embedded val invoice: InvoiceEntity,
    @Relation(parentColumn = "customerId", entityColumn = "id")
    val customer: CustomerEntity?,
    @Relation(parentColumn = "id", entityColumn = "invoiceId")
    val extraCharges: List<InvoiceExtraChargeEntity>,
    val itemCount: Int,
)

/**
 * فاکتور کامل با ردیف‌ها، هزینه‌های اضافی، پرداخت‌ها و مشتری برای
 * صفحه جزئیات و فرم ویرایش.
 */
data class InvoiceWithItems(
    @Embedded val invoice: InvoiceEntity,
    @Relation(parentColumn = "customerId", entityColumn = "id")
    val customer: CustomerEntity?,
    @Relation(parentColumn = "id", entityColumn = "invoiceId")
    val items: List<InvoiceItemEntity>,
    @Relation(parentColumn = "id", entityColumn = "invoiceId")
    val payments: List<InvoicePaymentEntity>,
    @Relation(parentColumn = "id", entityColumn = "invoiceId")
    val extraCharges: List<InvoiceExtraChargeEntity>,
)

@Dao
interface InvoiceDao {

    /**
     * فهرست فاکتورها با جستجو و فیلتر وضعیت و نوع؛ مثل
     * `buildInvoiceSearchWhere` نسخه وب (شماره، مشتری، موبایل، شرح ردیف).
     * فیلتر خالی یعنی همه و تازه‌ترین سند (createdAt و بعد id) بالا
     * می‌آید، حتی اگر تاریخ صدورِ سند تازه عقب‌تر ثبت شده باشد.
     */
    @Transaction
    @Query(
        """
        SELECT i.*,
            (SELECT COUNT(*) FROM invoice_items it WHERE it.invoiceId = i.id) AS itemCount
        FROM invoices i
        LEFT JOIN customers c ON c.id = i.customerId
        WHERE (:status = '' OR i.status = :status)
            AND (:type = '' OR i.type = :type)
            AND (:query = ''
                OR i.number LIKE '%' || :query || '%' ESCAPE '\'
                OR (:digits != '' AND i.number LIKE '%' || :digits || '%' ESCAPE '\')
                OR IFNULL(i.customerName, '') LIKE '%' || :query || '%' ESCAPE '\'
                OR IFNULL(c.name, '') LIKE '%' || :query || '%' ESCAPE '\'
                OR IFNULL(c.brand, '') LIKE '%' || :query || '%' ESCAPE '\'
                OR (:digits != '' AND IFNULL(c.mobile, '') LIKE '%' || :digits || '%' ESCAPE '\')
                OR EXISTS (
                    SELECT 1 FROM invoice_items it
                    WHERE it.invoiceId = i.id AND it.description LIKE '%' || :query || '%' ESCAPE '\'
                )
            )
        ORDER BY i.createdAt DESC, i.id DESC
        """,
    )
    fun observeAll(
        query: String,
        digits: String,
        status: String,
        type: String,
    ): Flow<List<InvoiceListRow>>

    /** فاکتورهای یک مشتری برای صفحه جزئیات او. */
    @Transaction
    @Query(
        """
        SELECT i.*,
            (SELECT COUNT(*) FROM invoice_items it WHERE it.invoiceId = i.id) AS itemCount
        FROM invoices i
        WHERE i.customerId = :customerId
        ORDER BY i.createdAt DESC, i.id DESC
        """,
    )
    fun observeForCustomer(customerId: Long): Flow<List<InvoiceListRow>>

    @Transaction
    @Query("SELECT * FROM invoices WHERE id = :id")
    fun observeWithItems(id: Long): Flow<InvoiceWithItems?>

    @Transaction
    @Query("SELECT * FROM invoices WHERE id = :id")
    suspend fun getWithItems(id: Long): InvoiceWithItems?

    @Query("SELECT * FROM invoices WHERE id = :id")
    suspend fun getById(id: Long): InvoiceEntity?

    @Query("SELECT * FROM invoices WHERE number = :number COLLATE NOCASE LIMIT 1")
    suspend fun getByNumber(number: String): InvoiceEntity?

    /** سند کامل با ردیف و هزینه اضافی و دفتر پرداخت، از روی شماره. */
    @Transaction
    @Query("SELECT * FROM invoices WHERE number = :number COLLATE NOCASE LIMIT 1")
    suspend fun getByNumberWithItems(number: String): InvoiceWithItems?

    /** همه سندهای یک مشتری برای حساب مانده و بستانکاری مشتق‌شده. */
    @Query(
        "SELECT * FROM invoices WHERE customerId = :customerId " +
            "ORDER BY createdAt DESC, id DESC",
    )
    suspend fun getForCustomer(customerId: Long): List<InvoiceEntity>

    @Query(
        "SELECT * FROM invoices WHERE customerId = :customerId " +
            "ORDER BY createdAt DESC, id DESC",
    )
    fun observeForCustomerEntities(customerId: Long): Flow<List<InvoiceEntity>>

    /** همه شماره‌های موجود برای ساخت شمارنده گمشده؛ نمونه‌ها هم شمرده می‌شوند. */
    @Query("SELECT number FROM invoices")
    suspend fun allNumbers(): List<String>

    /**
     * خلاصه مانده کل فاکتورهای صادرشده و مانده‌دار برای چیپ بالای فهرست.
     * پیش‌فاکتور بدهی نیست و در مانده حساب نمی‌شود.
     */
    @Query(
        """
        SELECT IFNULL(SUM(total - paidAmount), 0) FROM invoices
        WHERE type = 'invoice' AND status IN ('issued', 'partial')
        """,
    )
    fun observeOpenRemaining(): Flow<Long>

    /**
     * مانده کل حساب یک مشتری برای خروجی سند: فقط فاکتور صادرشده و
     * مانده‌دار خودش؛ پیش‌فاکتور و پیش‌نویس و لغوشده حساب نمی‌شوند.
     */
    @Query(
        """
        SELECT IFNULL(SUM(total - paidAmount), 0) FROM invoices
        WHERE customerId = :customerId
            AND type = 'invoice' AND status IN ('issued', 'partial')
        """,
    )
    fun observeCustomerOpenRemaining(customerId: Long): Flow<Long>

    /** دفتر پرداخت یک سند، از قدیمی‌ترین پرداخت. */
    @Query(
        "SELECT * FROM invoice_payments WHERE invoiceId = :invoiceId " +
            "ORDER BY paidAt ASC, id ASC",
    )
    fun observePayments(invoiceId: Long): Flow<List<InvoicePaymentEntity>>

    @Query(
        "SELECT * FROM invoice_payments WHERE invoiceId = :invoiceId " +
            "ORDER BY paidAt ASC, id ASC",
    )
    suspend fun getPayments(invoiceId: Long): List<InvoicePaymentEntity>

    /** دفتر پرداخت همه سندهای یک مشتری برای مانده و بستانکاری او. */
    @Query(
        "SELECT p.* FROM invoice_payments p " +
            "INNER JOIN invoices i ON i.id = p.invoiceId " +
            "WHERE i.customerId = :customerId " +
            "ORDER BY p.paidAt ASC, p.id ASC",
    )
    fun observePaymentsForCustomer(
        customerId: Long,
    ): Flow<List<InvoicePaymentEntity>>

    @Query(
        "SELECT p.* FROM invoice_payments p " +
            "INNER JOIN invoices i ON i.id = p.invoiceId " +
            "WHERE i.customerId = :customerId " +
            "ORDER BY p.paidAt ASC, p.id ASC",
    )
    suspend fun getPaymentsForCustomer(
        customerId: Long,
    ): List<InvoicePaymentEntity>

    /** دفتر پرداخت همه سندها برای مانده و بستانکاری فهرست مشتری‌ها. */
    @Query("SELECT * FROM invoice_payments ORDER BY paidAt ASC, id ASC")
    fun observeAllPayments(): Flow<List<InvoicePaymentEntity>>

    /** همه سندها بدون فیلتر برای دفتر حساب شخص‌محور. */
    @Query("SELECT * FROM invoices ORDER BY createdAt DESC, id DESC")
    fun observeAllInvoices(): Flow<List<InvoiceEntity>>

    /** همه سندها برای محاسبه مانده دفتر هنگام تسویه. */
    @Query("SELECT * FROM invoices ORDER BY createdAt DESC, id DESC")
    suspend fun getAllInvoices(): List<InvoiceEntity>

    /** دفتر پرداخت همه سندها برای محاسبه مانده دفتر هنگام تسویه. */
    @Query("SELECT * FROM invoice_payments ORDER BY paidAt ASC, id ASC")
    suspend fun getAllPayments(): List<InvoicePaymentEntity>

    @Insert
    suspend fun insertPayment(entity: InvoicePaymentEntity): Long

    /** جمع دفتر پرداخت یک سند؛ مبنای تطبیق با پرداخت‌شده روی خود سند. */
    @Query(
        "SELECT IFNULL(SUM(amount), 0) FROM invoice_payments " +
            "WHERE invoiceId = :invoiceId",
    )
    suspend fun paymentSum(invoiceId: Long): Long

    @Query("SELECT `value` FROM document_counters WHERE `key` = :key")
    suspend fun counterValue(key: String): Long?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCounterIgnore(entity: DocumentCounterEntity): Long

    /** شمارنده فقط جلو می‌رود و هرگز عقب نمی‌رود. */
    @Query("UPDATE document_counters SET `value` = MAX(`value`, :value) WHERE `key` = :key")
    suspend fun raiseCounter(key: String, value: Long)

    /**
     * شمارنده شماره سند را برمی‌گرداند و اگر ردیفش نیست (دیتابیس ساخته‌شده
     * بدون callback نصب تازه) از بزرگ‌ترین شماره موجود می‌سازدش تا شماره
     * استفاده‌شده دوباره پیشنهاد نشود.
     */
    @Transaction
    suspend fun ensureInvoiceCounter(): Long {
        counterValue(INVOICE_NUMBER_COUNTER_KEY)?.let { return it }
        val initial = initialInvoiceCounter(allNumbers())
        insertCounterIgnore(DocumentCounterEntity(INVOICE_NUMBER_COUNTER_KEY, initial))
        return counterValue(INVOICE_NUMBER_COUNTER_KEY) ?: initial
    }

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: InvoiceEntity): Long

    @Update
    suspend fun update(entity: InvoiceEntity): Int

    @Delete
    suspend fun delete(entity: InvoiceEntity)

    @Insert
    suspend fun insertItems(items: List<InvoiceItemEntity>)

    @Query("DELETE FROM invoice_items WHERE invoiceId = :invoiceId")
    suspend fun deleteItems(invoiceId: Long)

    @Query(
        "SELECT * FROM invoice_extra_charges WHERE invoiceId = :invoiceId " +
            "ORDER BY sortOrder ASC, id ASC",
    )
    suspend fun getExtraCharges(invoiceId: Long): List<InvoiceExtraChargeEntity>

    @Insert
    suspend fun insertExtraCharges(charges: List<InvoiceExtraChargeEntity>)

    @Query("DELETE FROM invoice_extra_charges WHERE invoiceId = :invoiceId")
    suspend fun deleteExtraCharges(invoiceId: Long)

    /**
     * ذخیره فاکتور و ردیف‌ها و هزینه‌های اضافی‌اش در یک تراکنش، مثل
     * نسخه وب. شمارنده شماره سند هم در همان تراکنش دست‌کم تا شماره
     * ذخیره‌شده جلو می‌رود تا حذف سند شماره‌اش را آزاد نکند.
     */
    @Transaction
    suspend fun saveWithItems(
        invoice: InvoiceEntity,
        items: List<InvoiceItemEntity>,
        extraCharges: List<InvoiceExtraChargeEntity>,
    ): Long {
        val id = if (invoice.id == 0L) {
            insert(invoice)
        } else {
            // فاکتور حذف‌شده: صفر یعنی رکوردی نیست و ردیفی هم نوشته نمی‌شود.
            if (update(invoice) == 0) return -1L
            deleteItems(invoice.id)
            deleteExtraCharges(invoice.id)
            invoice.id
        }
        insertItems(items.map { it.copy(id = 0, invoiceId = id) })
        if (extraCharges.isNotEmpty()) {
            insertExtraCharges(
                extraCharges.mapIndexed { index, charge ->
                    charge.copy(id = 0, invoiceId = id, sortOrder = index)
                },
            )
        }
        val counter = ensureInvoiceCounter()
        raiseCounter(
            INVOICE_NUMBER_COUNTER_KEY,
            invoiceCounterAfterSave(counter, invoice.number),
        )
        return id
    }
}
