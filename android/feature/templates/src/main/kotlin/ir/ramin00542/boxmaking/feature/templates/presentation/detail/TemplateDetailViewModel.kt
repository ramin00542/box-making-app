package ir.ramin00542.boxmaking.feature.templates.presentation.detail

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.core.designsystem.component.deleteWorkshopPhotoFile
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.DeleteTemplateResult
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.DeleteTemplateUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.ObserveTemplateUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.SetTemplatePhotoPathUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.SetTemplateStarredUseCase
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TemplateDetailUiState(
    val isLoading: Boolean = true,
    val template: CuttingTemplate? = null,
    /** خطای کارهای صفحه (ذخیره عکس) برای نمایش در جزئیات. */
    val actionError: String? = null,
    val isDeleted: Boolean = false,
    val isBusy: Boolean = false,
)

@HiltViewModel
class TemplateDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    observeTemplate: ObserveTemplateUseCase,
    private val setTemplatePhotoPath: SetTemplatePhotoPathUseCase,
    private val setTemplateStarred: SetTemplateStarredUseCase,
    private val deleteTemplate: DeleteTemplateUseCase,
    private val application: Application,
) : ViewModel() {

    val templateId: Long = savedStateHandle.get<Long>(ARG_TEMPLATE_ID) ?: 0L

    private val local = MutableStateFlow(
        TemplateDetailUiState(
            isLoading = false,
            // حذف پیش از مرگ پروسه تمام شده بود؛ صفحه خودش برمی‌گردد.
            isDeleted = savedStateHandle.get<Boolean>(KEY_DELETED) ?: false,
        ),
    )

    val uiState: StateFlow<TemplateDetailUiState> = combine(
        observeTemplate(templateId),
        local,
    ) { template, localState ->
        localState.copy(isLoading = false, template = template)
    }.catch {
        emit(
            local.value.copy(
                isLoading = false,
                actionError = "خواندن قالب انجام نشد؛ دوباره تلاش کن.",
            ),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TemplateDetailUiState(),
    )

    /**
     * ذخیره مسیر عکس یا نقشه قالب؛ فایل قبلی فقط بعد از ذخیره موفق پاک
     * می‌شود و اگر ذخیره نشد، فایل تازه کپی‌شده بی‌مصرف نمی‌ماند.
     */
    fun onPhotoPathChange(path: String?) {
        if (local.value.isBusy) return
        val previousPath = uiState.value.template?.photoPath
        local.update { it.copy(isBusy = true, actionError = null) }
        viewModelScope.launch {
            try {
                if (setTemplatePhotoPath(templateId, path)) {
                    if (previousPath != null && previousPath != path) {
                        deleteWorkshopPhotoFile(application, previousPath)
                    }
                } else {
                    if (path != null && path != previousPath) {
                        deleteWorkshopPhotoFile(application, path)
                    }
                    local.update {
                        it.copy(actionError = "ذخیره عکس قالب انجام نشد.")
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (path != null && path != previousPath) {
                    deleteWorkshopPhotoFile(application, path)
                }
                local.update {
                    it.copy(actionError = "ذخیره عکس قالب انجام نشد.")
                }
            } finally {
                local.update { it.copy(isBusy = false) }
            }
        }
    }

    /** ستاره قالب را برعکس می‌کند؛ مشاهده زنده صفحه را به‌روز می‌کند. */
    fun onToggleStarred() {
        if (local.value.isBusy) return
        val template = uiState.value.template ?: return
        local.update { it.copy(actionError = null) }
        viewModelScope.launch {
            try {
                if (!setTemplateStarred(template.id, !template.isStarred)) {
                    local.update {
                        it.copy(actionError = "تغییر ستاره قالب انجام نشد.")
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                local.update {
                    it.copy(actionError = "تغییر ستاره قالب انجام نشد.")
                }
            }
        }
    }

    fun onDelete() {
        if (local.value.isBusy) return
        val template = uiState.value.template ?: return
        local.update { it.copy(isBusy = true, actionError = null) }
        viewModelScope.launch {
            try {
                when (val result = deleteTemplate(template)) {
                    is DeleteTemplateResult.Success -> {
                        // عکس فقط بعد از موفقیت حذف دیتابیس پاک می‌شود.
                        deleteWorkshopPhotoFile(application, template.photoPath)
                        savedStateHandle[KEY_DELETED] = true
                        local.update { it.copy(isDeleted = true) }
                    }
                    is DeleteTemplateResult.Failure -> local.update {
                        it.copy(actionError = result.message)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                local.update {
                    it.copy(
                        actionError =
                            "حذف قالب انجام نشد؛ قالب و عکسش سر جایشان ماندند.",
                    )
                }
            } finally {
                local.update { it.copy(isBusy = false) }
            }
        }
    }

    fun clearActionError() {
        local.update { it.copy(actionError = null) }
    }

    companion object {
        const val ARG_TEMPLATE_ID = "templateId"
        private const val KEY_DELETED = "templateDetail.deleted"
    }
}
