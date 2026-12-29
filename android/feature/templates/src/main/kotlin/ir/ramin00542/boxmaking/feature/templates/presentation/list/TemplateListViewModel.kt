package ir.ramin00542.boxmaking.feature.templates.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.DeleteTemplateUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.ObserveTemplatesUseCase
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TemplateListUiState(
    val isLoading: Boolean = true,
    val templates: List<CuttingTemplate> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TemplateListViewModel @Inject constructor(
    observeTemplates: ObserveTemplatesUseCase,
    private val deleteTemplate: DeleteTemplateUseCase,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val uiState: StateFlow<TemplateListUiState> = _searchQuery
        .flatMapLatest { query -> observeTemplates(query) }
        .map { templates -> TemplateListUiState(isLoading = false, templates = templates) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TemplateListUiState(),
        )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onDeleteTemplate(template: CuttingTemplate) {
        viewModelScope.launch { deleteTemplate(template) }
    }
}
