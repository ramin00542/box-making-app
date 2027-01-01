package ir.ramin00542.boxmaking.feature.templates

import androidx.lifecycle.SavedStateHandle
import ir.ramin00542.boxmaking.feature.templates.domain.model.CustomerOption
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.repository.CuttingTemplateRepository
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.DeleteTemplateUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.ObserveTemplatesUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.SetTemplateStarredUseCase
import ir.ramin00542.boxmaking.feature.templates.presentation.list.TemplateListViewModel
import ir.ramin00542.boxmaking.feature.templates.presentation.list.availableBoxTypes
import ir.ramin00542.boxmaking.feature.templates.presentation.list.filterBoxTypeTemplates
import ir.ramin00542.boxmaking.feature.templates.presentation.list.filterStarredTemplates
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TemplateListViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `starred filter keeps only starred templates`() {
        val templates = listOf(
            CuttingTemplate(id = 1, code = "D-1", name = "اول", boxType = "درب‌دار", isStarred = true),
            CuttingTemplate(id = 2, code = "K-2", name = "دوم", boxType = "کشویی"),
        )
        assertEquals(templates, filterStarredTemplates(templates, starredOnly = false))
        assertEquals(
            listOf("D-1"),
            filterStarredTemplates(templates, starredOnly = true).map { it.code },
        )
        assertEquals(
            emptyList<CuttingTemplate>(),
            filterStarredTemplates(emptyList(), starredOnly = true),
        )
    }

    @Test
    fun `box type filter and options keep custom types`() {
        val templates = listOf(
            CuttingTemplate(id = 1, code = "D-1", name = "اول", boxType = "کشویی"),
            CuttingTemplate(id = 2, code = "K-2", name = "دوم", boxType = "درب‌دار"),
            CuttingTemplate(id = 3, code = "C-3", name = "سوم", boxType = "سفارشی"),
            CuttingTemplate(id = 4, code = "D-4", name = "چهارم", boxType = "کشویی"),
        )
        assertEquals(templates, filterBoxTypeTemplates(templates, boxType = null))
        assertEquals(
            listOf("D-1", "D-4"),
            filterBoxTypeTemplates(templates, boxType = "کشویی").map { it.code },
        )
        // ترتیب شناخته‌شده برنامه اول، نوع سفارشی بعد و بدون تکرار.
        assertEquals(
            listOf("درب‌دار", "کشویی", "سفارشی"),
            availableBoxTypes(templates),
        )
        assertEquals(emptyList<String>(), availableBoxTypes(emptyList()))
    }

    @Test
    fun `search query filters the template list`() = runTest(dispatcher) {
        val repository = object : CuttingTemplateRepository {
            private val items = MutableStateFlow(
                listOf(
                    CuttingTemplate(
                        id = 1, code = "D-1", name = "جعبه اول",
                        boxType = "درب‌دار", isStarred = true,
                    ),
                    CuttingTemplate(id = 2, code = "K-2", name = "جعبه دوم", boxType = "کشویی"),
                ),
            )

            override fun observeTemplates(query: String): Flow<List<CuttingTemplate>> =
                items.map { list ->
                    list.filter { query.isBlank() || it.code.contains(query) }
                }

            override suspend fun getTemplate(id: Long): CuttingTemplate? = null
            override fun observeTemplate(id: Long): Flow<CuttingTemplate?> =
                flowOf(null)
            override suspend fun findByCode(code: String): CuttingTemplate? = null
            override suspend fun saveTemplate(template: CuttingTemplate): CuttingTemplate? =
                template

            override suspend fun deleteTemplate(template: CuttingTemplate) = Unit
            override suspend fun setTemplatePhotoPath(id: Long, photoPath: String?) = true
            override suspend fun setTemplateStarred(id: Long, isStarred: Boolean): Boolean {
                if (items.value.none { it.id == id }) return false
                items.value = items.value.map {
                    if (it.id == id) it.copy(isStarred = isStarred) else it
                }
                return true
            }
            override fun observeCustomerOptions(): Flow<List<CustomerOption>> =
                flowOf(emptyList())
        }
        val viewModel = TemplateListViewModel(
            savedStateHandle = SavedStateHandle(),
            observeTemplates = ObserveTemplatesUseCase(repository),
            deleteTemplate = DeleteTemplateUseCase(repository),
            setTemplateStarred = SetTemplateStarredUseCase(repository),
        )

        // StateFlow با WhileSubscribed فقط وقتی مشترک دارد مقدار می‌دهد.
        val collectJob = launch { viewModel.uiState.collect {} }
        advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.templates.size)

        viewModel.onSearchQueryChange("K-2")
        advanceUntilIdle()
        assertEquals(listOf("K-2"), viewModel.uiState.value.templates.map { it.code })

        collectJob.cancel()
    }

    @Test
    fun `starred only filter and star toggle update the list`() = runTest(dispatcher) {
        val repository = object : CuttingTemplateRepository {
            private val items = MutableStateFlow(
                listOf(
                    CuttingTemplate(
                        id = 1, code = "D-1", name = "جعبه اول",
                        boxType = "درب‌دار", isStarred = true,
                    ),
                    CuttingTemplate(id = 2, code = "K-2", name = "جعبه دوم", boxType = "کشویی"),
                ),
            )

            override fun observeTemplates(query: String): Flow<List<CuttingTemplate>> =
                items.map { list ->
                    list.filter { query.isBlank() || it.code.contains(query) }
                }

            override suspend fun getTemplate(id: Long): CuttingTemplate? =
                items.value.firstOrNull { it.id == id }
            override fun observeTemplate(id: Long): Flow<CuttingTemplate?> =
                flowOf(null)
            override suspend fun findByCode(code: String): CuttingTemplate? = null
            override suspend fun saveTemplate(template: CuttingTemplate): CuttingTemplate? =
                template

            override suspend fun deleteTemplate(template: CuttingTemplate) = Unit
            override suspend fun setTemplatePhotoPath(id: Long, photoPath: String?) = true
            override suspend fun setTemplateStarred(id: Long, isStarred: Boolean): Boolean {
                if (items.value.none { it.id == id }) return false
                items.value = items.value.map {
                    if (it.id == id) it.copy(isStarred = isStarred) else it
                }
                return true
            }
            override fun observeCustomerOptions(): Flow<List<CustomerOption>> =
                flowOf(emptyList())
        }
        val viewModel = TemplateListViewModel(
            savedStateHandle = SavedStateHandle(),
            observeTemplates = ObserveTemplatesUseCase(repository),
            deleteTemplate = DeleteTemplateUseCase(repository),
            setTemplateStarred = SetTemplateStarredUseCase(repository),
        )

        val collectJob = launch { viewModel.uiState.collect {} }
        advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.templates.size)

        // فیلتر فقط ستاره‌دارها
        viewModel.onStarredOnlyChange(true)
        advanceUntilIdle()
        assertEquals(listOf("D-1"), viewModel.uiState.value.templates.map { it.code })

        // ستاره‌دار کردن قالب دوم آن را وارد فیلتر می‌کند.
        viewModel.onToggleStarred(
            CuttingTemplate(id = 2, code = "K-2", name = "جعبه دوم", boxType = "کشویی"),
        )
        advanceUntilIdle()
        assertEquals(
            listOf("D-1", "K-2"),
            viewModel.uiState.value.templates.map { it.code },
        )

        // برداشتن ستاره قالب اول آن را از فیلتر بیرون می‌کند.
        viewModel.onToggleStarred(viewModel.uiState.value.templates.first())
        advanceUntilIdle()
        assertEquals(listOf("K-2"), viewModel.uiState.value.templates.map { it.code })

        // خاموش کردن فیلتر همه را برمی‌گرداند.
        viewModel.onStarredOnlyChange(false)
        advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.templates.size)

        // فیلتر نوع جعبه روی همان فهرست اعمال می‌شود و گزینه‌های
        // کشویی از کل قالب‌ها می‌آیند، نه فقط نتیجه فیلتر.
        assertEquals(
            listOf("درب‌دار", "کشویی"),
            viewModel.uiState.value.availableBoxTypes,
        )
        viewModel.onBoxTypeFilterChange("کشویی")
        advanceUntilIdle()
        assertEquals(listOf("K-2"), viewModel.uiState.value.templates.map { it.code })
        assertEquals(
            listOf("درب‌دار", "کشویی"),
            viewModel.uiState.value.availableBoxTypes,
        )
        viewModel.onBoxTypeFilterChange(null)
        advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.templates.size)

        collectJob.cancel()
    }

    @Test
    fun `search and starred filter survive process death`() = runTest(dispatcher) {
        val repository = object : CuttingTemplateRepository {
            override fun observeTemplates(query: String):
                Flow<List<CuttingTemplate>> = flowOf(emptyList())
            override suspend fun getTemplate(id: Long): CuttingTemplate? = null
            override fun observeTemplate(id: Long): Flow<CuttingTemplate?> =
                flowOf(null)
            override suspend fun findByCode(code: String): CuttingTemplate? = null
            override suspend fun saveTemplate(
                template: CuttingTemplate,
            ): CuttingTemplate? = template
            override suspend fun deleteTemplate(template: CuttingTemplate) = Unit
            override suspend fun setTemplatePhotoPath(
                id: Long,
                photoPath: String?,
            ) = true
            override suspend fun setTemplateStarred(
                id: Long,
                isStarred: Boolean,
            ) = true
            override fun observeCustomerOptions(): Flow<List<CustomerOption>> =
                flowOf(emptyList())
        }
        // حالت ذخیره‌شده‌ای که بعد از مرگ پروسه به ViewModel برمی‌گردد.
        val handle = SavedStateHandle(
            mapOf<String, Any>(
                TemplateListViewModel.KEY_SEARCH_QUERY to "D-۱۰۲۴",
                TemplateListViewModel.KEY_STARRED_ONLY to true,
                TemplateListViewModel.KEY_BOX_TYPE_FILTER to "کشویی",
            ),
        )
        val viewModel = TemplateListViewModel(
            savedStateHandle = handle,
            observeTemplates = ObserveTemplatesUseCase(repository),
            deleteTemplate = DeleteTemplateUseCase(repository),
            setTemplateStarred = SetTemplateStarredUseCase(repository),
        )
        assertEquals("D-۱۰۲۴", viewModel.searchQuery.value)
        assertEquals(true, viewModel.starredOnly.value)
        assertEquals("کشویی", viewModel.boxTypeFilter.value)

        viewModel.onSearchQueryChange("جعبه")
        viewModel.onStarredOnlyChange(false)
        viewModel.onBoxTypeFilterChange(null)
        assertEquals(
            "جعبه",
            handle.get<String>(TemplateListViewModel.KEY_SEARCH_QUERY),
        )
        assertEquals(
            false,
            handle.get<Boolean>(TemplateListViewModel.KEY_STARRED_ONLY),
        )
        assertEquals(
            null,
            handle.get<String>(TemplateListViewModel.KEY_BOX_TYPE_FILTER),
        )
    }
}
