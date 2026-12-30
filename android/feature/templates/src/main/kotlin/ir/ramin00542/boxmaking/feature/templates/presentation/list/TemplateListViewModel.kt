package ir.ramin00542.boxmaking.feature.templates.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.DeleteTemplateUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.ObserveTemplatesUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.SetTemplateStarredUseCase
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TemplateListUiState(
    val isLoading: Boolean = true,
    val templates: List<CuttingTemplate> = emptyList(),
    /** کل داده بدون جستجو و فیلتر ستاره؛ مبنای دکمه + شناور است. */
    val hasAnyData: Boolean = false,
)

/** فیلتر «فقط ستاره‌دارها» روی نتیجه جستجو؛ جدا از ViewModel تا تست‌پذیر باشد. */
internal fun filterStarredTemplates(
    templates: List<CuttingTemplate>,
    starredOnly: Boolean,
): List<CuttingTemplate> =
    if (starredOnly) templates.filter { it.isStarred } else templates

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TemplateListViewModel @Inject constructor(
    observeTemplates: ObserveTemplatesUseCase,
    private val deleteTemplate: DeleteTemplateUseCase,
    private val setTemplateStarred: SetTemplateStarredUseCase,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _starredOnly = MutableStateFlow(false)
    val starredOnly: StateFlow<Boolean> = _starredOnly.asStateFlow()

    val uiState: StateFlow<TemplateListUiState> = combine(
        _searchQuery.flatMapLatest { query -> observeTemplates(query) },
        _starredOnly,
        observeTemplates(""),
    ) { templates, starredOnly, all ->
        TemplateListUiState(
            isLoading = false,
            templates = filterStarredTemplates(templates, starredOnly),
            hasAnyData = all.isNotEmpty(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TemplateListUiState(),
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onStarredOnlyChange(starredOnly: Boolean) {
        _starredOnly.value = starredOnly
    }

    /** ستاره کارت را برعکس می‌کند؛ فهرست زنده خودش به‌روز می‌شود. */
    fun onToggleStarred(template: CuttingTemplate) {
        viewModelScope.launch {
            setTemplateStarred(template.id, !template.isStarred)
        }
    }

    fun onDeleteTemplate(template: CuttingTemplate) {
        viewModelScope.launch { deleteTemplate(template) }
    }
}
