package ir.ramin00542.boxmaking.feature.templates

import ir.ramin00542.boxmaking.core.common.BladeType
import ir.ramin00542.boxmaking.feature.templates.domain.model.CustomerOption
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateValidator
import ir.ramin00542.boxmaking.feature.templates.domain.repository.CuttingTemplateRepository
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.DeleteTemplateResult
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.DeleteTemplateUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.SaveTemplateResult
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.SaveTemplateUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.SetTemplatePhotoPathUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.SetTemplateStarredUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Repository جعلی در حافظه؛ تست دامنه بدون Room و اندروید اجرا می‌شود. */
private class FakeTemplateRepository : CuttingTemplateRepository {
    private val items = MutableStateFlow<List<CuttingTemplate>>(emptyList())
    private var nextId = 1L
    var failure: Exception? = null

    override fun observeTemplates(query: String): Flow<List<CuttingTemplate>> =
        items.map { list ->
            list.filter {
                query.isBlank() || it.code.contains(query) || it.name.contains(query)
            }
        }

    override suspend fun getTemplate(id: Long): CuttingTemplate? =
        items.value.firstOrNull { it.id == id }

    override fun observeTemplate(id: Long): Flow<CuttingTemplate?> =
        items.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun findByCode(code: String): CuttingTemplate? =
        items.value.firstOrNull { it.code == code }

    override suspend fun saveTemplate(template: CuttingTemplate): CuttingTemplate? {
        failure?.let { throw it }
        val saved = if (template.id == 0L) template.copy(id = nextId++) else template
        items.value = items.value.filterNot { it.id == saved.id } + saved
        return saved
    }

    override suspend fun deleteTemplate(template: CuttingTemplate) {
        failure?.let { throw it }
        items.value = items.value.filterNot { it.id == template.id }
    }

    override suspend fun setTemplatePhotoPath(id: Long, photoPath: String?): Boolean {
        val existing = items.value.firstOrNull { it.id == id } ?: return false
        items.value = items.value.map {
            if (it.id == id) existing.copy(photoPath = photoPath) else it
        }
        return true
    }

    override suspend fun setTemplateStarred(id: Long, isStarred: Boolean): Boolean {
        if (items.value.none { it.id == id }) return false
        items.value = items.value.map {
            if (it.id == id) it.copy(isStarred = isStarred) else it
        }
        return true
    }

    override fun observeCustomerOptions(): Flow<List<CustomerOption>> = flowOf(emptyList())
}

class SaveTemplateUseCaseTest {

    private fun validTemplate(code: String = "D-1024") = CuttingTemplate(
        code = code,
        name = "جعبه درب‌دار نمونه",
        boxType = "درب‌دار",
        lengthMm = 200.0,
        widthMm = 150.0,
        heightMm = 80.0,
    )

    @Test
    fun `valid template is saved with an id`() = runTest {
        val useCase = SaveTemplateUseCase(FakeTemplateRepository())
        val result = useCase(validTemplate())
        assertTrue(result is SaveTemplateResult.Success)
        assertEquals(1L, (result as SaveTemplateResult.Success).template.id)
    }

    @Test
    fun `duplicate code is rejected with a field error`() = runTest {
        val repository = FakeTemplateRepository()
        val useCase = SaveTemplateUseCase(repository)
        useCase(validTemplate())

        val result = useCase(validTemplate())
        assertTrue(result is SaveTemplateResult.Invalid)
        assertTrue("code" in (result as SaveTemplateResult.Invalid).fieldErrors)
    }

    @Test
    fun `editing the same template keeps its code`() = runTest {
        val repository = FakeTemplateRepository()
        val useCase = SaveTemplateUseCase(repository)
        val saved = (useCase(validTemplate()) as SaveTemplateResult.Success).template

        val result = useCase(saved.copy(name = "نام تازه"))
        assertTrue(result is SaveTemplateResult.Success)
    }

    @Test
    fun `validator reports persian errors for bad fields`() {
        val errors = TemplateValidator.validate(
            CuttingTemplate(code = "کد فارسی", name = "", boxType = "", lengthMm = 0.0),
        )
        assertEquals(
            setOf("code", "name", "boxType", "lengthMm"),
            errors.keys,
        )
    }

    @Test
    fun `code is stored uppercase and case variant is duplicate`() = runTest {
        val useCase = SaveTemplateUseCase(FakeTemplateRepository())
        val saved = (useCase(validTemplate(code = "d-1024"))
            as SaveTemplateResult.Success).template
        assertEquals("D-1024", saved.code)
        val result = useCase(validTemplate(code = "D-1024"))
        assertTrue(result is SaveTemplateResult.Invalid)
    }

    @Test
    fun `custom box type and blade type are saved`() = runTest {
        val useCase = SaveTemplateUseCase(FakeTemplateRepository())
        val result = useCase(
            validTemplate().copy(boxType = "جعبه بالشتی", bladeType = BladeType.PT_2),
        )
        assertTrue(result is SaveTemplateResult.Success)
        val saved = (result as SaveTemplateResult.Success).template
        assertEquals("جعبه بالشتی", saved.boxType)
        assertEquals(BladeType.PT_2, saved.bladeType)
        assertEquals(0.71, saved.bladeType?.thicknessMm ?: 0.0, 0.001)
    }

    @Test
    fun `per sheet zero and nan dimension are rejected`() {
        val errors = TemplateValidator.validate(
            validTemplate().copy(perSheet = 0, lengthMm = Double.NaN),
        )
        assertEquals(setOf("perSheet", "lengthMm"), errors.keys)
    }

    @Test
    fun `photo path is saved trimmed and can be set separately`() = runTest {
        val repository = FakeTemplateRepository()
        val saved = (SaveTemplateUseCase(repository)(
            validTemplate().copy(photoPath = "  /photos/d-1024.jpg  "),
        ) as SaveTemplateResult.Success).template
        assertEquals("/photos/d-1024.jpg", saved.photoPath)

        assertTrue(SetTemplatePhotoPathUseCase(repository)(saved.id, null))
        assertEquals(null, repository.getTemplate(saved.id)?.photoPath)
    }

    @Test
    fun `starred flag can be set and cleared separately`() = runTest {
        val repository = FakeTemplateRepository()
        val saved = (SaveTemplateUseCase(repository)(validTemplate())
            as SaveTemplateResult.Success).template
        assertEquals(false, saved.isStarred)

        assertTrue(SetTemplateStarredUseCase(repository)(saved.id, true))
        assertEquals(true, repository.getTemplate(saved.id)?.isStarred)

        assertTrue(SetTemplateStarredUseCase(repository)(saved.id, false))
        assertEquals(false, repository.getTemplate(saved.id)?.isStarred)

        // قالب ناموجود false برمی‌گرداند، نه خطا.
        assertEquals(false, SetTemplateStarredUseCase(repository)(999L, true))
    }

    @Test
    fun `editing a starred template keeps its star`() = runTest {
        val repository = FakeTemplateRepository()
        val saved = (SaveTemplateUseCase(repository)(
            validTemplate().copy(isStarred = true),
        ) as SaveTemplateResult.Success).template

        val edited = (SaveTemplateUseCase(repository)(
            saved.copy(name = "نام تازه"),
        ) as SaveTemplateResult.Success).template
        assertEquals(true, edited.isStarred)
    }

    @Test
    fun `database failure on save is a result not a crash`() = runTest {
        val repository = FakeTemplateRepository().apply {
            failure = IllegalStateException("disk full")
        }
        val result = SaveTemplateUseCase(repository)(validTemplate())
        assertTrue(result is SaveTemplateResult.Failure)
    }

    @Test
    fun `database failure on delete keeps template and reports failure`() =
        runTest {
            val repository = FakeTemplateRepository()
            val saved = SaveTemplateUseCase(repository)(validTemplate())
            val template = (saved as SaveTemplateResult.Success).template
            repository.failure = IllegalStateException("disk full")

            val result = DeleteTemplateUseCase(repository)(template)
            assertTrue(result is DeleteTemplateResult.Failure)
            // قالب سر جایش است؛ عکسش هم نباید پاک شده باشد.
            assertEquals(template, repository.getTemplate(template.id))
        }
}
