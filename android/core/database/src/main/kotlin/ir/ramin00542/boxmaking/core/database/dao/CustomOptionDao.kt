package ir.ramin00542.boxmaking.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ir.ramin00542.boxmaking.core.database.entity.CustomOptionEntity
import kotlinx.coroutines.flow.Flow

/**
 * گزینه‌های سفارشی کاربر برای فهرست‌های انتخابی (مثل نوع جعبه).
 * ترتیب نمایش با sortOrder و بعد زمان ساخت و شناسه پایدار است و
 * هیچ گزینه آماده‌ای از پیش در جدول نیست.
 */
@Dao
interface CustomOptionDao {

    @Query(
        "SELECT * FROM custom_options WHERE listKey = :listKey " +
            "ORDER BY sortOrder ASC, createdAt ASC, id ASC",
    )
    fun observeByListKey(listKey: String): Flow<List<CustomOptionEntity>>

    @Query(
        "SELECT * FROM custom_options WHERE listKey = :listKey " +
            "ORDER BY sortOrder ASC, createdAt ASC, id ASC",
    )
    suspend fun getByListKey(listKey: String): List<CustomOptionEntity>

    /** گزینه تکراری همان فهرست بی‌صدا رد می‌شود و -۱ برمی‌گردد. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(entity: CustomOptionEntity): Long

    @Update
    suspend fun update(entity: CustomOptionEntity): Int

    @Delete
    suspend fun delete(entity: CustomOptionEntity)

    @Query("DELETE FROM custom_options WHERE listKey = :listKey AND value = :value")
    suspend fun deleteByValue(listKey: String, value: String): Int
}
