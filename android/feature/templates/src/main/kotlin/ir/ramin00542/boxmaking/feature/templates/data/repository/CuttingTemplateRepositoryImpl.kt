package ir.ramin00542.boxmaking.feature.templates.data.repository

import ir.ramin00542.boxmaking.core.database.dao.CuttingTemplateDao
import ir.ramin00542.boxmaking.feature.templates.data.mapper.toDomain
import ir.ramin00542.boxmaking.feature.templates.data.mapper.toEntity
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.repository.CuttingTemplateRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * پیاده‌سازی محلی Repository با Room؛ برنامه آفلاین کار می‌کند و داده روی گوشی است.
 * اگر بعداً API آمد، منبع راه‌دور (`core:network`) همین‌جا کنار DAO قرار می‌گیرد.
 */
class CuttingTemplateRepositoryImpl @Inject constructor(
    private val dao: CuttingTemplateDao,
) : CuttingTemplateRepository {

    override fun observeTemplates(query: String): Flow<List<CuttingTemplate>> =
        dao.observeAll(query).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getTemplate(id: Long): CuttingTemplate? =
        dao.getById(id)?.toDomain()

    override suspend fun findByCode(code: String): CuttingTemplate? =
        dao.getByCode(code)?.toDomain()

    override suspend fun saveTemplate(template: CuttingTemplate): CuttingTemplate {
        val now = System.currentTimeMillis()
        return if (template.id == 0L) {
            val toInsert = template.copy(createdAt = now, updatedAt = now)
            val id = dao.insert(toInsert.toEntity())
            toInsert.copy(id = id)
        } else {
            val toUpdate = template.copy(updatedAt = now)
            dao.update(toUpdate.toEntity())
            toUpdate
        }
    }

    override suspend fun deleteTemplate(template: CuttingTemplate) {
        dao.delete(template.toEntity())
    }
}
