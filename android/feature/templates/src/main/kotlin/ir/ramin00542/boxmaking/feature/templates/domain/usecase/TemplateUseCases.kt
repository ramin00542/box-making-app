package ir.ramin00542.boxmaking.feature.templates.domain.usecase

import android.database.sqlite.SQLiteConstraintException
import ir.ramin00542.boxmaking.feature.templates.domain.model.CustomerOption
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateValidator
import ir.ramin00542.boxmaking.feature.templates.domain.repository.CuttingTemplateRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

/** مشاهده فهرست قالب‌ها با جستجو. */
class ObserveTemplatesUseCase @Inject constructor(
    private val repository: CuttingTemplateRepository,
) {
    operator fun invoke(query: String): Flow<List<CuttingTemplate>> =
        repository.observeTemplates(query.trim())
}

/** مشاهده زنده یک قالب برای صفحه جزئیات نمایش. */
class ObserveTemplateUseCase @Inject constructor(
    private val repository: CuttingTemplateRepository,
) {
    operator fun invoke(id: Long): Flow<CuttingTemplate?> =
        repository.observeTemplate(id)
}

/** خواندن یک قالب برای فرم ویرایش. */
class GetTemplateUseCase @Inject constructor(
    private val repository: CuttingTemplateRepository,
) {
    suspend operator fun invoke(id: Long): CuttingTemplate? = repository.getTemplate(id)
}

/** نتیجه ذخیره قالب: موفق، خطای فیلد، یا خطای دیتابیس با پیام کاربر. */
sealed interface SaveTemplateResult {
    data class Success(val template: CuttingTemplate) : SaveTemplateResult
    data class Invalid(val fieldErrors: Map<String, String>) : SaveTemplateResult
    data class Failure(val message: String) : SaveTemplateResult
}

/** نتیجه حذف قالب؛ عکس فقط بعد از Success پاک می‌شود. */
sealed interface DeleteTemplateResult {
    data object Success : DeleteTemplateResult
    data class Failure(val message: String) : DeleteTemplateResult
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
            // کد شناسه کارگاه است؛ حروف لاتینش همیشه بزرگ ذخیره می‌شود تا
            // D-1024 و d-1024 دو قالب جدا نشوند.
            code = template.code.trim().uppercase(),
            name = template.name.trim(),
            customerName = template.customerName?.trim()?.ifBlank { null },
            material = template.material?.trim()?.ifBlank { null },
            printCoating = template.printCoating?.trim()?.ifBlank { null },
            printType = template.printType?.trim()?.ifBlank { null },
            storageLocation = template.storageLocation?.trim()?.ifBlank { null },
            maker = template.maker?.trim()?.ifBlank { null },
            notes = template.notes?.trim()?.ifBlank { null },
            tags = template.tags?.trim()?.ifBlank { null },
            photoPath = template.photoPath?.trim()?.ifBlank { null },
        )
        val errors = TemplateValidator.validate(cleaned).toMutableMap()
        if ("code" !in errors) {
            val existing = try {
                repository.findByCode(cleaned.code)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                return SaveTemplateResult.Failure(
                    "خواندن قالب‌ها انجام نشد؛ دوباره تلاش کن.",
                )
            }
            if (existing != null && existing.id != cleaned.id) {
                errors["code"] = "این کد قبلاً برای قالب دیگری ثبت شده است."
            }
        }
        if (errors.isNotEmpty()) return SaveTemplateResult.Invalid(errors)
        val saved = try {
            repository.saveTemplate(cleaned)
        } catch (e: SQLiteConstraintException) {
            // نقض یکتایی بین بررسی و ذخیره نباید اپ را بخواباند.
            return SaveTemplateResult.Invalid(
                mapOf("code" to "این کد قبلاً برای قالب دیگری ثبت شده است."),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // پر بودن حافظه یا خطای دیتابیس کرش نمی‌دهد؛ فرم و پیش‌نویس
            // سر جایشان می‌مانند تا کاربر دوباره تلاش کند.
            return SaveTemplateResult.Failure(
                "ذخیره قالب انجام نشد؛ حافظه گوشی را بررسی کن و دوباره تلاش کن.",
            )
        }
        return if (saved == null) {
            SaveTemplateResult.Invalid(
                mapOf("form" to "این قالب حذف شده و ذخیره انجام نشد."),
            )
        } else {
            SaveTemplateResult.Success(saved)
        }
    }
}

/** حذف قالب. تأیید حذف در لایه presentation گرفته می‌شود. */
class DeleteTemplateUseCase @Inject constructor(
    private val repository: CuttingTemplateRepository,
) {
    suspend operator fun invoke(
        template: CuttingTemplate,
    ): DeleteTemplateResult = try {
        repository.deleteTemplate(template)
        DeleteTemplateResult.Success
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        DeleteTemplateResult.Failure(
            "حذف قالب انجام نشد؛ قالب و عکسش سر جایشان ماندند.",
        )
    }
}

/** مشاهده مشتری‌های ثبت‌شده برای انتخاب در فرم قالب. */
class ObserveCustomerOptionsUseCase @Inject constructor(
    private val repository: CuttingTemplateRepository,
) {
    operator fun invoke(): Flow<List<CustomerOption>> =
        repository.observeCustomerOptions()
}

/** ثبت یا حذف مسیر عکس قالب؛ انتخاب فایل در لایه رابط است. */
class SetTemplatePhotoPathUseCase @Inject constructor(
    private val repository: CuttingTemplateRepository,
) {
    suspend operator fun invoke(id: Long, photoPath: String?): Boolean = try {
        repository.setTemplatePhotoPath(id, photoPath)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        false
    }
}

/**
 * روشن یا خاموش کردن ستاره قالب. مقدار مقصد صریح داده می‌شود (نه برعکس‌کردن
 * در دیتابیس) تا زدن دوباره دکمه پیش از به‌روزشدن فهرست، ستاره را برنگرداند.
 */
class SetTemplateStarredUseCase @Inject constructor(
    private val repository: CuttingTemplateRepository,
) {
    suspend operator fun invoke(id: Long, isStarred: Boolean): Boolean = try {
        repository.setTemplateStarred(id, isStarred)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        false
    }
}
