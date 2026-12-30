package ir.ramin00542.boxmaking.feature.templates

import ir.ramin00542.boxmaking.feature.templates.domain.model.CustomerOption
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.repository.CuttingTemplateRepository
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.DeleteTemplateUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.ObserveTemplatesUseCase
import ir.ramin00542.boxmaking.feature.templates.presentation.list.TemplateListViewModel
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
    fun `search query filters the template list`() = runTest(dispatcher) {
        val repository = object : CuttingTemplateRepository {
            private val items = MutableStateFlow(
                listOf(
                    CuttingTemplate(id = 1, code = "D-1", name = "جعبه اول", boxType = "درب‌دار"),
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
            override fun observeCustomerOptions(): Flow<List<CustomerOption>> =
                flowOf(emptyList())
        }
        val viewModel = TemplateListViewModel(
            observeTemplates = ObserveTemplatesUseCase(repository),
            deleteTemplate = DeleteTemplateUseCase(repository),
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
}
