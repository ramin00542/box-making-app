package ir.ramin00542.boxmaking.feature.templates.domain.usecase

import ir.ramin00542.boxmaking.feature.templates.domain.model.CustomerOption
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateValidator
import ir.ramin00542.boxmaking.feature.templates.domain.repository.CuttingTemplateRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** مشاهده فهرست قالب‌ها با جستجو. */
class ObserveTemplatesUseCase @Inject constructor(
    private val repository: CuttingTemplateRepository,
) {
    operator fun invoke(query: String): Flow<List<CuttingTemplate>> =
        repository.observeTemplates(query.trim())
}

/** خواندن یک قالب برای فرم ویرایش. */
class GetTemplateUseCase @Inject constructor(
    private val repository: CuttingTemplateRepository,
) {
    suspend operator fun invoke(id: Long): CuttingTemplate? = repository.getTemplate(id)
}

/** نتیجه ذخیره قالب: یا موفق است یا خطای فیلدها را برمی‌گرداند. */
sealed interface SaveTemplateResult {
    data class Success(val template: CuttingTemplate) : SaveTemplateResult
    data class Invalid(val fieldErrors: Map<String, String>) : SaveTemplateResult
}

/**
 * ذخیره قالب با اعتبارسنجی و یکتایی کد. کد قالب در کارگاه شناسه اصلی است،
 * پس تکراری‌بودنش خطای فیلد کد می‌شود، نه خطای خام دیتابیس.
 */
class SaveTemplateUseCase @Inject constructor(
    private val repository: CuttingTemplateRepository,
) {
    suspend operator fun invoke(template: CuttingTemplate): SaveTemplateResult {
        val cleaned = template.copy(
            code = template.code.trim(),
            name = template.name.trim(),
            customerName = template.customerName?.trim()?.ifBlank { null },
            material = template.material?.trim()?.ifBlank { null },
            printCoating = template.printCoating?.trim()?.ifBlank { null },
            storageLocation = template.storageLocation?.trim()?.ifBlank { null },
            maker = template.maker?.trim()?.ifBlank { null },
            notes = template.notes?.trim()?.ifBlank { null },
            tags = template.tags?.trim()?.ifBlank { null },
        )
        val errors = TemplateValidator.validate(cleaned).toMutableMap()
        if ("code" !in errors) {
            val existing = repository.findByCode(cleaned.code)
            if (existing != null && existing.id != cleaned.id) {
                errors["code"] = "این کد قبلاً برای قالب دیگری ثبت شده است."
            }
        }
        if (errors.isNotEmpty()) return SaveTemplateResult.Invalid(errors)
        return SaveTemplateResult.Success(repository.saveTemplate(cleaned))
    }
}

/** حذف قالب. تأیید حذف در لایه presentation گرفته می‌شود. */
class DeleteTemplateUseCase @Inject constructor(
    private val repository: CuttingTemplateRepository,
) {
    suspend operator fun invoke(template: CuttingTemplate) = repository.deleteTemplate(template)
}

/** مشاهده مشتری‌های ثبت‌شده برای انتخاب در فرم قالب. */
class ObserveCustomerOptionsUseCase @Inject constructor(
    private val repository: CuttingTemplateRepository,
) {
    operator fun invoke(): Flow<List<CustomerOption>> =
        repository.observeCustomerOptions()
}
