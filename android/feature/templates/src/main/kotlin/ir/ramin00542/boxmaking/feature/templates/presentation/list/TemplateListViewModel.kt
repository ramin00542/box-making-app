package ir.ramin00542.boxmaking.feature.templates.presentation.list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.feature.templates.domain.model.BOX_TYPES
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.DeleteTemplateResult
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.DeleteTemplateUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.ObserveTemplatesUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.SetTemplateStarredUseCase
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TemplateListUiState(
    val isLoading: Boolean = true,
    val templates: List<CuttingTemplate> = emptyList(),
    /** کل داده بدون جستجو و فیلتر ستاره؛ مبنای دکمه + شناور است. */
    val hasAnyData: Boolean = false,
    /** نوع‌های جعبه موجود در کل قالب‌ها؛ گزینه‌های کشویی فیلتر نوع. */
    val availableBoxTypes: List<String> = emptyList(),
    /** خطای حذف یا ستاره برای نمایش به کاربر؛ null یعنی خطایی نیست. */
    val actionError: String? = null,
)

/** فیلتر «فقط ستاره‌دارها» روی نتیجه جستجو؛ جدا از ViewModel تا تست‌پذیر باشد. */
internal fun filterStarredTemplates(
    templates: List<CuttingTemplate>,
    starredOnly: Boolean,
): List<CuttingTemplate> =
    if (starredOnly) templates.filter { it.isStarred } else templates

/** فیلتر نوع جعبه روی نتیجه جستجو و ستاره؛ null یعنی همه نوع‌ها. */
internal fun filterBoxTypeTemplates(
    templates: List<CuttingTemplate>,
    boxType: String?,
): List<CuttingTemplate> =
    if (boxType.isNullOrBlank()) {
        templates
    } else {
        templates.filter { it.boxType.trim() == boxType.trim() }
    }

/**
 * گزینه‌های کشویی نوع جعبه از کل قالب‌ها (نه فقط نتیجه فیلترها) تا
 * انتخاب یک نوع، بقیه گزینه‌ها را از کشویی حذف نکند. ترتیب نوع‌های
 * شناخته‌شده همان فهرست برنامه است و نوع‌های سفارشی کاربر بعد از
 * آن‌ها به ترتیب الفبا می‌آیند؛ هیچ نوعی دوبار نمی‌آید.
 */
internal fun availableBoxTypes(
    templates: List<CuttingTemplate>,
): List<String> {
    val present = templates.map { it.boxType.trim() }
        .filter { it.isNotEmpty() }
        .toSet()
    return BOX_TYPES.filter { it in present } +
        (present - BOX_TYPES.toSet()).sorted()
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TemplateListViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    observeTemplates: ObserveTemplatesUseCase,
    private val deleteTemplate: DeleteTemplateUseCase,
    private val setTemplateStarred: SetTemplateStarredUseCase,
) : ViewModel() {

    // جستجو و فیلتر در SavedStateHandle می‌مانند تا مرگ پروسه در
    // پس‌زمینه آن‌ها را بی‌صدا پاک نکند.
    val searchQuery: StateFlow<String> =
        savedStateHandle.getStateFlow(KEY_SEARCH_QUERY, "")

    val starredOnly: StateFlow<Boolean> =
        savedStateHandle.getStateFlow(KEY_STARRED_ONLY, false)

    /** نوع جعبه انتخاب‌شده در کشویی فیلتر؛ null یعنی همه نوع‌ها. */
    val boxTypeFilter: StateFlow<String?> =
        savedStateHandle.getStateFlow(KEY_BOX_TYPE_FILTER, null)

    private val actionError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TemplateListUiState> = combine(
        searchQuery.flatMapLatest { query -> observeTemplates(query) },
        starredOnly,
        boxTypeFilter,
        observeTemplates(""),
        actionError,
    ) { templates, starredOnly, boxType, all, error ->
        TemplateListUiState(
            isLoading = false,
            templates = filterBoxTypeTemplates(
                filterStarredTemplates(templates, starredOnly),
                boxType,
            ),
            hasAnyData = all.isNotEmpty(),
            availableBoxTypes = availableBoxTypes(all),
            actionError = error,
        )
    }.catch {
        // خطای خواندن دیتابیس کرش نمی‌دهد و پیامش به کاربر می‌رسد.
        emit(
            TemplateListUiState(
                isLoading = false,
                actionError = "خواندن قالب‌ها انجام نشد؛ برنامه را دوباره باز کن.",
            ),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TemplateListUiState(),
    )

    fun onSearchQueryChange(query: String) {
        savedStateHandle[KEY_SEARCH_QUERY] = query
    }

    fun onStarredOnlyChange(starredOnly: Boolean) {
        savedStateHandle[KEY_STARRED_ONLY] = starredOnly
    }

    fun onBoxTypeFilterChange(boxType: String?) {
        savedStateHandle[KEY_BOX_TYPE_FILTER] =
            boxType?.trim()?.ifBlank { null }
    }

    fun clearActionError() {
        actionError.value = null
    }

    /** ستاره کارت را برعکس می‌کند؛ فهرست زنده خودش به‌روز می‌شود. */
    fun onToggleStarred(template: CuttingTemplate) {
        viewModelScope.launch {
            try {
                if (!setTemplateStarred(template.id, !template.isStarred)) {
                    actionError.value = "تغییر ستاره قالب انجام نشد."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                actionError.value = "تغییر ستاره قالب انجام نشد."
            }
        }
    }

    /**
     * حذف قالب از فهرست. [onDeleted] فقط بعد از موفقیت حذف دیتابیس
     * صدا زده می‌شود تا عکس قالب پیش از قطعی‌شدن حذف پاک نشود و شکست
     * حذف، قالبِ بدون عکس به جا نگذارد.
     */
    fun onDeleteTemplate(
        template: CuttingTemplate,
        onDeleted: (CuttingTemplate) -> Unit = {},
    ) {
        viewModelScope.launch {
            when (val result = deleteTemplate(template)) {
                is DeleteTemplateResult.Success -> onDeleted(template)
                is DeleteTemplateResult.Failure ->
                    actionError.update { result.message }
            }
        }
    }

    companion object {
        const val KEY_SEARCH_QUERY = "templateList.searchQuery"
        const val KEY_STARRED_ONLY = "templateList.starredOnly"
        const val KEY_BOX_TYPE_FILTER = "templateList.boxTypeFilter"
    }
}
