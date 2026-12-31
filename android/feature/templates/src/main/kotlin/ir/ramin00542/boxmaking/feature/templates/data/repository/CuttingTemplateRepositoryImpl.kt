package ir.ramin00542.boxmaking.feature.templates.data.repository

import ir.ramin00542.boxmaking.core.database.dao.CustomerDao
import ir.ramin00542.boxmaking.core.database.dao.CuttingTemplateDao
import ir.ramin00542.boxmaking.feature.templates.data.mapper.toDomain
import ir.ramin00542.boxmaking.feature.templates.data.mapper.toEntity
import ir.ramin00542.boxmaking.feature.templates.domain.model.CustomerOption
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.model.templateMatchesSearch
import ir.ramin00542.boxmaking.feature.templates.domain.repository.CuttingTemplateRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * پیاده‌سازی محلی Repository با Room؛ برنامه آفلاین کار می‌کند و داده روی گوشی است.
 * اگر بعداً API واقعی آمد، ماژول شبکه تازه همین‌جا کنار DAO قرار می‌گیرد.
 */
class CuttingTemplateRepositoryImpl @Inject constructor(
    private val dao: CuttingTemplateDao,
    private val customerDao: CustomerDao,
) : CuttingTemplateRepository {

    override fun observeTemplates(query: String): Flow<List<CuttingTemplate>> =
        // جستجو در حافظه و با نرمال‌سازی فارسی انجام می‌شود: LIKE
        // دیتابیس «ي/ك» و رقم فارسی کد و بعد اعشاری را نمی‌شناسد.
        // مقیاس داده کارگاه محلی است و فهرست کامل از قبل برای شمارش
        // «داده هست یا نه» هم خوانده می‌شود.
        dao.observeAll("", "").map { rows ->
            rows.map { row -> row.toDomain() to row.customer?.mobile }
                .filter { (template, mobile) ->
                    templateMatchesSearch(template, query, mobile)
                }
                .map { (template, _) -> template }
        }

    override suspend fun getTemplate(id: Long): CuttingTemplate? =
        dao.getById(id)?.toDomain()

    override fun observeTemplate(id: Long): Flow<CuttingTemplate?> =
        dao.observeById(id).map { row -> row?.toDomain() }

    override suspend fun findByCode(code: String): CuttingTemplate? =
        dao.getByCode(code)?.toDomain()

    override suspend fun saveTemplate(template: CuttingTemplate): CuttingTemplate? {
        // مشتری انتخاب‌شده اگر حذف شده باشد اتصالش جدا می‌شود و نامش روی
        // قالب می‌ماند؛ مشتری موجود نام و برندش را روی قالب snapshot می‌کند
        // تا بعد از حذف مشتری هم قالب بی‌نام نشود.
        val customer = template.customerId?.let { customerDao.getById(it) }
        val resolved = if (template.customerId == null) {
            template
        } else if (customer == null) {
            template.copy(customerId = null)
        } else {
            template.copy(
                customerName = listOfNotNull(
                    customer.name,
                    customer.brand?.takeIf { it.isNotBlank() },
                ).joinToString(" · "),
            )
        }
        val now = System.currentTimeMillis()
        return if (resolved.id == 0L) {
            val toInsert = resolved.copy(createdAt = now, updatedAt = now)
            val id = dao.insert(toInsert.toEntity())
            toInsert.copy(id = id)
        } else {
            val toUpdate = resolved.copy(updatedAt = now)
            if (dao.update(toUpdate.toEntity()) == 0) null else toUpdate
        }
    }

    override suspend fun deleteTemplate(template: CuttingTemplate) {
        dao.delete(template.toEntity())
    }

    override suspend fun setTemplatePhotoPath(id: Long, photoPath: String?): Boolean =
        dao.setPhotoPath(
            id = id,
            photoPath = photoPath?.trim()?.ifBlank { null },
            updatedAt = System.currentTimeMillis(),
        ) > 0

    override suspend fun setTemplateStarred(id: Long, isStarred: Boolean): Boolean =
        dao.setStarred(
            id = id,
            isStarred = isStarred,
            updatedAt = System.currentTimeMillis(),
        ) > 0

    override fun observeCustomerOptions(): Flow<List<CustomerOption>> =
        customerDao.observeOptions().map { customers ->
            customers.map { CustomerOption(id = it.id, name = it.name, brand = it.brand) }
        }
}
