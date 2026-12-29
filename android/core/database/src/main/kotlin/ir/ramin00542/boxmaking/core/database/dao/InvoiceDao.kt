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
import ir.ramin00542.boxmaking.core.database.entity.CustomerEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceItemEntity
import kotlinx.coroutines.flow.Flow

/** فاکتور با مشتری وصل‌شده و شمار ردیف‌ها برای کارت فهرست. */
data class InvoiceListRow(
    @Embedded val invoice: InvoiceEntity,
    @Relation(parentColumn = "customerId", entityColumn = "id")
    val customer: CustomerEntity?,
    val itemCount: Int,
)

/** فاکتور کامل با ردیف‌ها و مشتری برای صفحه جزئیات و فرم ویرایش. */
data class InvoiceWithItems(
    @Embedded val invoice: InvoiceEntity,
    @Relation(parentColumn = "customerId", entityColumn = "id")
    val customer: CustomerEntity?,
    @Relation(parentColumn = "id", entityColumn = "invoiceId")
    val items: List<InvoiceItemEntity>,
)

@Dao
interface InvoiceDao {

    /**
     * فهرست فاکتورها با جستجو و فیلتر وضعیت و نوع؛ مثل
     * `buildInvoiceSearchWhere` نسخه وب (شماره، مشتری، موبایل، شرح ردیف).
     * فیلتر خالی یعنی همه.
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
        ORDER BY i.issuedAt DESC, i.createdAt DESC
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
        ORDER BY i.issuedAt DESC, i.createdAt DESC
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

    /** همه شماره‌ها برای پیشنهاد شماره بعدی (از ۱۰۰۱). */
    @Query("SELECT number FROM invoices WHERE isSample = 0")
    suspend fun allNumbers(): List<String>

    /** خلاصه مانده کل سندهای صادرشده و مانده‌دار برای چیپ بالای فهرست. */
    @Query(
        """
        SELECT IFNULL(SUM(total - paidAmount), 0) FROM invoices
        WHERE status IN ('issued', 'partial')
        """,
    )
    fun observeOpenRemaining(): Flow<Long>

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

    /** ذخیره فاکتور و ردیف‌هایش در یک تراکنش، مثل نسخه وب. */
    @Transaction
    suspend fun saveWithItems(
        invoice: InvoiceEntity,
        items: List<InvoiceItemEntity>,
    ): Long {
        val id = if (invoice.id == 0L) {
            insert(invoice)
        } else {
            // فاکتور حذف‌شده: صفر یعنی رکوردی نیست و ردیفی هم نوشته نمی‌شود.
            if (update(invoice) == 0) return -1L
            deleteItems(invoice.id)
            invoice.id
        }
        insertItems(items.map { it.copy(id = 0, invoiceId = id) })
        return id
    }
}
