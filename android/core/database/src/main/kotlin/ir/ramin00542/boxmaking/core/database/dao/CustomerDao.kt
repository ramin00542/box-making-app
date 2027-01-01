package ir.ramin00542.boxmaking.core.database.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ir.ramin00542.boxmaking.core.database.entity.CustomerEntity
import kotlinx.coroutines.flow.Flow

/** شمار قالب‌های هر مشتری برای کارت فهرست. */
data class CustomerWithTemplateCount(
    @Embedded val customer: CustomerEntity,
    val templateCount: Int,
)

@Dao
interface CustomerDao {

    /**
     * فهرست مشتری‌ها با جستجو روی نام، برند، نشانی و شماره‌ها؛
     * مثل `buildCustomerSearchWhere` نسخه وب. تازه‌ترین مشتری بالا
     * می‌آید (createdAt و بعد id) و نمونه‌ها آخر می‌مانند.
     */
    @Query(
        """
        SELECT c.*, (SELECT COUNT(*) FROM cutting_templates t WHERE t.customerId = c.id)
            AS templateCount
        FROM customers c
        WHERE :query = ''
            OR c.name LIKE '%' || :query || '%' ESCAPE '\'
            OR IFNULL(c.brand, '') LIKE '%' || :query || '%' ESCAPE '\'
            OR IFNULL(c.address, '') LIKE '%' || :query || '%' ESCAPE '\'
            OR (:digits != '' AND (
                IFNULL(c.mobile, '') LIKE '%' || :digits || '%' ESCAPE '\'
                OR IFNULL(c.phone, '') LIKE '%' || :digits || '%' ESCAPE '\'
            ))
        ORDER BY c.isSample ASC, c.createdAt DESC, c.id DESC
        """,
    )
    fun observeAll(query: String, digits: String): Flow<List<CustomerWithTemplateCount>>

    /** گزینه‌های انتخاب مشتری در فرم قالب و فاکتور؛ تازه‌ترین بالا. */
    @Query(
        "SELECT * FROM customers " +
            "ORDER BY isSample ASC, createdAt DESC, id DESC",
    )
    fun observeOptions(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE id = :id")
    fun observeById(id: Long): Flow<CustomerEntity?>

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getById(id: Long): CustomerEntity?

    /** همه مشتری‌ها برای ساخت دفتر حساب و محاسبه مانده هنگام تسویه. */
    @Query(
        "SELECT * FROM customers " +
            "ORDER BY isSample ASC, createdAt DESC, id DESC",
    )
    suspend fun getAll(): List<CustomerEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: CustomerEntity): Long

    @Update
    suspend fun update(entity: CustomerEntity): Int

    @Delete
    suspend fun delete(entity: CustomerEntity)
}
