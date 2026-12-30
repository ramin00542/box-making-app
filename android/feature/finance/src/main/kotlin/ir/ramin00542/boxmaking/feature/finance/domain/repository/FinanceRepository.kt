package ir.ramin00542.boxmaking.feature.finance.domain.repository

import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceData
import kotlinx.coroutines.flow.Flow

/** قرارداد داده حساب کارگاه؛ پیاده‌سازی در لایه data با Room است. */
interface FinanceRepository {

    /** عکس لحظه‌ای همه داده گزارش و فهرست خرج‌ها. */
    fun observeData(): Flow<FinanceData>

    fun observeExpense(id: Long): Flow<Expense?>

    suspend fun getExpense(id: Long): Expense?

    /** ذخیره خرج تازه یا ویرایش؛ شناسه رکورد برمی‌گردد و -۱ یعنی پیدا نشد. */
    suspend fun saveExpense(expense: Expense): Long

    suspend fun deleteExpense(expense: Expense)

    /** دسته تازه کاربر؛ اگر از قبل باشد همان ماندگار می‌ماند. */
    suspend fun addCategory(name: String)

    /**
     * ساخت نمونه ماه جاری خرج تکرارشونده؛ true یعنی ساخته شد و false
     * یعنی این ماه قبلاً ساخته شده بود.
     */
    suspend fun createRecurringInstance(definitionId: Long, now: Long): Boolean
}
