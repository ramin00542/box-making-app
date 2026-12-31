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
import ir.ramin00542.boxmaking.core.database.entity.CuttingTemplateEntity
import kotlinx.coroutines.flow.Flow

/** قالب با مشتری وصل‌شده برای کارت فهرست و جزئیات مشتری. */
data class TemplateWithCustomer(
    @Embedded val template: CuttingTemplateEntity,
    @Relation(parentColumn = "customerId", entityColumn = "id")
    val customer: CustomerEntity?,
)

@Dao
interface CuttingTemplateDao {

    /**
     * فهرست قالب‌ها با جستجو روی کد، نام، مشتری (متن آزاد و ثبت‌شده)،
     * نوع، ابعاد، محل نگهداری و برچسب‌ها. کوئری خالی یعنی همه.
     */
    @Transaction
    @Query(
        """
        SELECT t.* FROM cutting_templates t
        LEFT JOIN customers c ON c.id = t.customerId
        WHERE :query = ''
            OR t.code LIKE '%' || :query || '%' ESCAPE '\'
            OR t.name LIKE '%' || :query || '%' ESCAPE '\'
            OR IFNULL(t.customerName, '') LIKE '%' || :query || '%' ESCAPE '\'
            OR IFNULL(c.name, '') LIKE '%' || :query || '%' ESCAPE '\'
            OR IFNULL(c.brand, '') LIKE '%' || :query || '%' ESCAPE '\'
            OR (:digits != '' AND IFNULL(c.mobile, '') LIKE '%' || :digits || '%' ESCAPE '\')
            OR t.boxType LIKE '%' || :query || '%' ESCAPE '\'
            OR IFNULL(t.storageLocation, '') LIKE '%' || :query || '%' ESCAPE '\'
            OR IFNULL(t.tags, '') LIKE '%' || :query || '%' ESCAPE '\'
            OR (:digits != '' AND (
                CAST(CAST(t.lengthMm AS INTEGER) AS TEXT) LIKE '%' || :digits || '%' ESCAPE '\'
                OR CAST(CAST(t.widthMm AS INTEGER) AS TEXT) LIKE '%' || :digits || '%' ESCAPE '\'
                OR CAST(CAST(t.heightMm AS INTEGER) AS TEXT) LIKE '%' || :digits || '%' ESCAPE '\'
            ))
        ORDER BY t.updatedAt DESC, t.createdAt DESC, t.id DESC
        """,
    )
    fun observeAll(query: String, digits: String): Flow<List<TemplateWithCustomer>>

    /** قالب‌های یک مشتری برای صفحه جزئیات او. */
    @Transaction
    @Query(
        """
        SELECT * FROM cutting_templates
        WHERE customerId = :customerId
        ORDER BY status ASC, updatedAt DESC, createdAt DESC, id DESC
        """,
    )
    fun observeForCustomer(customerId: Long): Flow<List<TemplateWithCustomer>>

    /** گزینه‌های انتخاب قالب در ردیف فاکتور؛ تازه‌ترین بالا. */
    @Query(
        "SELECT * FROM cutting_templates " +
            "ORDER BY updatedAt DESC, createdAt DESC, id DESC",
    )
    fun observeOptions(): Flow<List<CuttingTemplateEntity>>

    @Query("SELECT * FROM cutting_templates WHERE id = :id")
    suspend fun getById(id: Long): CuttingTemplateEntity?

    /** یک قالب با مشتری وصل‌شده برای صفحه جزئیات؛ با هر تغییر زنده به‌روز می‌شود. */
    @Transaction
    @Query("SELECT * FROM cutting_templates WHERE id = :id")
    fun observeById(id: Long): Flow<TemplateWithCustomer?>

    @Query("SELECT * FROM cutting_templates WHERE code = :code COLLATE NOCASE LIMIT 1")
    suspend fun getByCode(code: String): CuttingTemplateEntity?

    /**
     * جدا کردن اتصال قالب‌ها از مشتری حذف‌شده؛ قالب می‌ماند.
     * (روی ستون customerId کلید خارجی نیست تا مهاجرت نسخه ۱ داده را دست نزند.)
     */
    @Query("UPDATE cutting_templates SET customerId = NULL WHERE customerId = :customerId")
    suspend fun detachCustomer(customerId: Long)

    /** فقط مسیر عکس قالب را عوض می‌کند؛ null یعنی حذف عکس. */
    @Query(
        "UPDATE cutting_templates SET photoPath = :photoPath, updatedAt = :updatedAt " +
            "WHERE id = :id",
    )
    suspend fun setPhotoPath(id: Long, photoPath: String?, updatedAt: Long): Int

    /** فقط ستاره قالب را عوض می‌کند تا ویرایش هم‌زمان بقیه فیلدها نپرد. */
    @Query(
        "UPDATE cutting_templates SET isStarred = :isStarred, " +
            "updatedAt = :updatedAt WHERE id = :id",
    )
    suspend fun setStarred(id: Long, isStarred: Boolean, updatedAt: Long): Int

    /** آخرین استفاده قالب در فاکتور صادرشده؛ updatedAt دست نمی‌خورد تا ترتیب فهرست نپرد. */
    @Query(
        "UPDATE cutting_templates SET lastUsedAt = :usedAt " +
            "WHERE id IN (:ids)",
    )
    suspend fun markUsed(ids: List<Long>, usedAt: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: CuttingTemplateEntity): Long

    @Update
    suspend fun update(entity: CuttingTemplateEntity): Int

    @Delete
    suspend fun delete(entity: CuttingTemplateEntity)
}
