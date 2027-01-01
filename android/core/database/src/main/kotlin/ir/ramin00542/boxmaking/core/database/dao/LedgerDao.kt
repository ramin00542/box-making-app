package ir.ramin00542.boxmaking.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ir.ramin00542.boxmaking.core.database.entity.LedgerEntryEntity
import kotlinx.coroutines.flow.Flow

/**
 * سندهای دستی دفتر حساب شخص‌محور (دریافتی و پرداختی دستی و تسویه).
 * مانده و خط زمانی هر شخص در ماژول finance از این سندها و سندهای
 * خودکار فاکتور و خرید و برگشت ساخته می‌شود؛ اینجا فقط Room است.
 */
@Dao
interface LedgerDao {

    /** همه سندهای دستی، تازه‌ترین اول. */
    @Query("SELECT * FROM ledger_entries ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<LedgerEntryEntity>>

    /** همه سندهای دستی برای محاسبه مانده هنگام تسویه. */
    @Query("SELECT * FROM ledger_entries ORDER BY date DESC, id DESC")
    suspend fun getAll(): List<LedgerEntryEntity>

    @Query("SELECT * FROM ledger_entries WHERE id = :id")
    suspend fun getById(id: Long): LedgerEntryEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: LedgerEntryEntity): Long

    /** ویرایش سند دستی؛ [amount] جهت‌دار و آماده ذخیره است. */
    @Query(
        "UPDATE ledger_entries SET title = :title, amount = :amount, " +
            "date = :date, note = :note WHERE id = :id",
    )
    suspend fun updateFields(
        id: Long,
        title: String,
        amount: Long,
        date: Long,
        note: String,
    ): Int

    @Query("DELETE FROM ledger_entries WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}
