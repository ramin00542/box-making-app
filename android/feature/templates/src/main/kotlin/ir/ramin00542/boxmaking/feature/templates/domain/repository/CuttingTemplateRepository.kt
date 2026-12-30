package ir.ramin00542.boxmaking.feature.templates.domain.repository

import ir.ramin00542.boxmaking.feature.templates.domain.model.CustomerOption
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import kotlinx.coroutines.flow.Flow

/**
 * قرارداد دسترسی به قالب‌ها (Repository Pattern). لایه presentation و UseCaseها
 * فقط همین قرارداد را می‌شناسند؛ Room امروز و API احتمالی فردا پشت آن پنهان‌اند.
 */
interface CuttingTemplateRepository {

    /** فهرست زنده قالب‌ها؛ با هر تغییر در دیتابیس دوباره منتشر می‌شود. */
    fun observeTemplates(query: String): Flow<List<CuttingTemplate>>

    suspend fun getTemplate(id: Long): CuttingTemplate?

    /** مشاهده زنده یک قالب برای صفحه جزئیات؛ null یعنی قالب نیست یا حذف شده. */
    fun observeTemplate(id: Long): Flow<CuttingTemplate?>

    suspend fun findByCode(code: String): CuttingTemplate?

    /** ذخیره قالب تازه یا ویرایش‌شده و برگرداندن نسخه ذخیره‌شده با شناسه. */
    /** null یعنی رکورد هنگام ویرایش حذف شده بود و چیزی ذخیره نشد. */
    suspend fun saveTemplate(template: CuttingTemplate): CuttingTemplate?

    suspend fun deleteTemplate(template: CuttingTemplate)

    /** مسیر عکس قالب را عوض می‌کند؛ null یعنی حذف عکس. false یعنی قالب نیست. */
    suspend fun setTemplatePhotoPath(id: Long, photoPath: String?): Boolean

    /** ستاره قالب را روشن یا خاموش می‌کند. false یعنی قالب نیست. */
    suspend fun setTemplateStarred(id: Long, isStarred: Boolean): Boolean

    /** مشتری‌های ثبت‌شده برای انتخاب در فرم قالب. */
    fun observeCustomerOptions(): Flow<List<CustomerOption>>
}
