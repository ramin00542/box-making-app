package ir.ramin00542.boxmaking.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ir.ramin00542.boxmaking.core.database.entity.CuttingTemplateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CuttingTemplateDao {

    /**
     * فهرست قالب‌ها با جستجو روی کد، نام، مشتری، نوع، محل نگهداری و برچسب‌ها.
     * کوئری خالی یعنی همه. تازه‌ترین ویرایش اول می‌آید.
     */
    @Query(
        """
        SELECT * FROM cutting_templates
        WHERE :query = ''
            OR code LIKE '%' || :query || '%'
            OR name LIKE '%' || :query || '%'
            OR IFNULL(customerName, '') LIKE '%' || :query || '%'
            OR boxType LIKE '%' || :query || '%'
            OR IFNULL(storageLocation, '') LIKE '%' || :query || '%'
            OR IFNULL(tags, '') LIKE '%' || :query || '%'
        ORDER BY updatedAt DESC, code ASC
        """,
    )
    fun observeAll(query: String): Flow<List<CuttingTemplateEntity>>

    @Query("SELECT * FROM cutting_templates WHERE id = :id")
    suspend fun getById(id: Long): CuttingTemplateEntity?

    @Query("SELECT * FROM cutting_templates WHERE code = :code LIMIT 1")
    suspend fun getByCode(code: String): CuttingTemplateEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: CuttingTemplateEntity): Long

    @Update
    suspend fun update(entity: CuttingTemplateEntity)

    @Delete
    suspend fun delete(entity: CuttingTemplateEntity)
}
