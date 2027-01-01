package ir.ramin00542.boxmaking.feature.finance.domain.repository

import ir.ramin00542.boxmaking.feature.finance.domain.model.LedgerEntryKind
import ir.ramin00542.boxmaking.feature.finance.domain.model.LedgerPersonType
import ir.ramin00542.boxmaking.feature.finance.domain.model.PersonLedger
import kotlinx.coroutines.flow.Flow

/**
 * قرارداد دفتر حساب شخص‌محور؛ پیاده‌سازی در لایه data با Room است.
 *
 * مانده و خط زمانی هر شخص از سندهای واقعی مشتق می‌شود: فاکتور
 * فروش صادرشده و پرداخت‌های دفترش و برگشت از فروش برای مشتری،
 * فاکتور خرید و پرداختی‌هایش برای تأمین‌کننده، به‌علاوه سندهای
 * دستی و تسویه. تخصیص دریافتی به فاکتور مشخص دست نمی‌خورد و مانده
 * دفتر از همان اسناد درمی‌آید تا با مانده فاکتور قاطی نشود.
 * اشخاص از مشتری‌ها و تأمین‌کننده‌های موجود و نام‌های snapshot
 * سندها ساخته می‌شوند.
 */
interface LedgerRepository {

    /**
     * دفتر همه اشخاص با خط زمانی تازه‌ترین اول؛ اشخاص دارای مانده
     * بزرگ‌تر (قدر مطلق) بالاتر می‌آیند.
     */
    fun observeLedgers(): Flow<List<PersonLedger>>

    /**
     * ثبت سند دستی؛ فقط [LedgerEntryKind.RECEIPT] و
     * [LedgerEntryKind.PAYMENT] مجاز است و [amountToman] مبلغ مثبت
     * سند است و جهتش از نوع سند و نوع شخص درمی‌آید. [personId]
     * خالی یعنی شخص فقط با [personName] شناخته می‌شود. شناسه سند
     * برمی‌گردد و ‎-۱ یعنی نوع سند یا مبلغ یا شخص معتبر نیست.
     */
    suspend fun addManualEntry(
        personType: LedgerPersonType,
        personId: Long?,
        personName: String,
        kind: LedgerEntryKind,
        title: String,
        amountToman: Long,
        date: Long,
        note: String,
    ): Long

    /**
     * ویرایش سند دستی دریافتی یا پرداختی؛ سند تسویه و سند خودکار
     * ویرایش نمی‌شوند. [amountToman] مبلغ مثبت تازه است. false یعنی
     * سند پیدا نشد یا ویرایش‌پذیر نیست یا مبلغ مثبت نیست.
     */
    suspend fun updateManualEntry(
        manualId: Long,
        title: String,
        amountToman: Long,
        date: Long,
        note: String,
    ): Boolean

    /**
     * حذف سند دستی؛ سند تسویه هم حذف می‌شود و مانده شخص به پیش از
     * تسویه برمی‌گردد. false یعنی سند پیدا نشد.
     */
    suspend fun deleteManualEntry(manualId: Long): Boolean

    /**
     * تسویه حساب شخص با یک سند معکوس هم‌مبلغ مانده فعلی، تا مانده
     * صفر شود. مانده صفر یا شخص ناموجود یعنی false و سندی ساخته
     * نمی‌شود.
     */
    suspend fun settle(
        personType: LedgerPersonType,
        personId: Long?,
        personName: String,
        date: Long,
        note: String,
    ): Boolean
}
