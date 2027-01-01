package ir.ramin00542.boxmaking.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ir.ramin00542.boxmaking.core.database.entity.InvoiceFolderEntity
import kotlinx.coroutines.flow.Flow

/** پوشه فاکتور با شمار فاکتورهای داخلش برای کارت بالای فهرست. */
data class InvoiceFolderRow(
    @Embedded val folder: InvoiceFolderEntity,
    val invoiceCount: Int,
)

@Dao
interface InvoiceFolderDao {

    /** همه پوشه‌ها به ترتیب ساخت، با شمار فاکتور هر پوشه. */
    @Query(
        """
        SELECT f.*,
            (SELECT COUNT(*) FROM invoices i WHERE i.folderId = f.id)
                AS invoiceCount
        FROM invoice_folders f
        ORDER BY f.createdAt ASC, f.id ASC
        """,
    )
    fun observeAllWithCount(): Flow<List<InvoiceFolderRow>>

    @Query("SELECT * FROM invoice_folders ORDER BY createdAt ASC, id ASC")
    suspend fun getAll(): List<InvoiceFolderEntity>

    @Query("SELECT * FROM invoice_folders WHERE id = :id")
    suspend fun getById(id: Long): InvoiceFolderEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: InvoiceFolderEntity): Long

    @Update
    suspend fun update(entity: InvoiceFolderEntity): Int

    /**
     * حذف پوشه؛ فاکتورهای داخلش حذف نمی‌شوند و کلید خارجی
     * `folderId` آن‌ها را خالی می‌کند (SET NULL).
     */
    @Delete
    suspend fun delete(entity: InvoiceFolderEntity): Int

    /**
     * انتقال فاکتور به پوشه یا بیرون آوردن از پوشه با null.
     * صفر یعنی فاکتوری با این شناسه نیست.
     */
    @Query("UPDATE invoices SET folderId = :folderId WHERE id = :invoiceId")
    suspend fun moveInvoice(invoiceId: Long, folderId: Long?): Int
}
