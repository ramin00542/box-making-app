package ir.ramin00542.boxmaking.feature.templates.presentation.edit

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.core.common.parseOptionalDouble
import ir.ramin00542.boxmaking.core.common.parseOptionalInt
import ir.ramin00542.boxmaking.core.common.BladeType
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.core.common.parseMoneyInput
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.designsystem.component.deleteWorkshopPhotoFile
import ir.ramin00542.boxmaking.feature.templates.domain.model.BOX_TYPES
import ir.ramin00542.boxmaking.feature.templates.domain.model.CustomerOption
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateStatus
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.GetTemplateUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.ObserveCustomerOptionsUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.SaveTemplateResult
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.SaveTemplateUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** وضعیت فرم قالب؛ همه ورودی‌ها متن‌اند تا رقم فارسی و خالی‌ماندن فیلدها ساده باشد. */
data class TemplateEditUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val templateId: Long = 0,
    val code: String = "",
    val name: String = "",
    val customerName: String = "",
    val customerId: Long? = null,
    val boxType: String = BOX_TYPES.first(),
    /** متن نوع سفارشی وقتی گزینه «سایر» انتخاب شده است. */
    val customBoxType: String = "",
    val bladeType: BladeType? = null,
    val currencyUnit: CurrencyUnit = CurrencyUnit.TOMAN,
    val status: TemplateStatus = TemplateStatus.ACTIVE,
    val lengthMm: String = "",
    val widthMm: String = "",
    val heightMm: String = "",
    val sheetWidthMm: String = "",
    val sheetHeightMm: String = "",
    val perSheet: String = "",
    val material: String = "",
    val thicknessMm: String = "",
    val printCoating: String = "",
    val storageLocation: String = "",
    val maker: String = "",
    val madeCost: String = "",
    val usageCount: String = "0",
    val notes: String = "",
    val tags: String = "",
    /** مسیر عکس یا نقشه قالب؛ null یعنی عکس ندارد. */
    val photoPath: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val notFound: Boolean = false,
    val isDirty: Boolean = false,
) {
    val isNew: Boolean get() = templateId == 0L
}

@HiltViewModel
class TemplateEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getTemplate: GetTemplateUseCase,
    private val saveTemplate: SaveTemplateUseCase,
    observeCustomerOptions: ObserveCustomerOptionsUseCase,
    private val settingsRepository: SettingsRepository,
    private val application: Application,
) : ViewModel() {

    private val templateId: Long = savedStateHandle.get<Long>(ARG_TEMPLATE_ID) ?: 0L

    /** قالب موجود نگه داشته می‌شود تا فیلدهایی که فرم ندارد (تاریخ‌ها، مشتری) گم نشوند. */
    private var existing: CuttingTemplate? = null

    /** مسیر عکس‌هایی که در همین نشست فرم کپی شده‌اند؛ برای پاک‌سازی. */
    private val sessionPhotoPaths = mutableSetOf<String>()

    private val _uiState = MutableStateFlow(
        TemplateEditUiState(
            templateId = templateId,
            isLoading = templateId != 0L,
            // قالب تازه با تیغه پیش‌فرض تنظیمات شروع می‌شود.
            bladeType = if (templateId == 0L) {
                settingsRepository.settings.value.defaultBladeType
            } else {
                null
            },
            currencyUnit = settingsRepository.settings.value.currencyUnit,
        ),
    )

    /** نسخه اولیه فرم برای تشخیص تغییرات ذخیره‌نشده. */
    private var initialState: TemplateEditUiState? =
        if (templateId == 0L) _uiState.value else null
    val uiState: StateFlow<TemplateEditUiState> = _uiState.asStateFlow()

    /** مشتری‌های ثبت‌شده برای انتخاب در فرم. */
    val customerOptions: StateFlow<List<CustomerOption>> = observeCustomerOptions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    init {
        if (templateId != 0L) {
            viewModelScope.launch {
                val template = getTemplate(templateId)
                existing = template
                _uiState.update { state ->
                    if (template == null) {
                        state.copy(isLoading = false, notFound = true)
                    } else {
                        state.copy(
                            isLoading = false,
                            code = template.code,
                            name = template.name,
                            customerName = template.customerName.orEmpty(),
                            customerId = template.customerId,
                            boxType = if (template.boxType in BOX_TYPES) {
                                template.boxType
                            } else {
                                "سایر"
                            },
                            customBoxType = if (template.boxType in BOX_TYPES) {
                                ""
                            } else {
                                template.boxType
                            },
                            bladeType = template.bladeType,
                            status = template.status,
                            lengthMm = template.lengthMm.asFieldText(),
                            widthMm = template.widthMm.asFieldText(),
                            heightMm = template.heightMm.asFieldText(),
                            sheetWidthMm = template.sheetWidthMm.asFieldText(),
                            sheetHeightMm = template.sheetHeightMm.asFieldText(),
                            perSheet = template.perSheet?.toString().orEmpty(),
                            material = template.material.orEmpty(),
                            thicknessMm = template.thicknessMm.asFieldText(),
                            printCoating = template.printCoating.orEmpty(),
                            storageLocation = template.storageLocation.orEmpty(),
                            maker = template.maker.orEmpty(),
                            madeCost = template.madeCost?.toMoneyInputText(state.currencyUnit).orEmpty(),
                            usageCount = template.usageCount.toString(),
                            notes = template.notes.orEmpty(),
                            tags = template.tags.orEmpty(),
                            photoPath = template.photoPath,
                        )
                    }
                }
                initialState = _uiState.value
            }
        }
    }

    fun update(transform: (TemplateEditUiState) -> TemplateEditUiState) {
        _uiState.update { state ->
            val next = transform(state).copy(fieldErrors = emptyMap())
            val initial = initialState
            next.copy(
                isDirty = initial != null &&
                    next.normalized() != initial.normalized(),
            )
        }
    }

    private fun TemplateEditUiState.normalized(): TemplateEditUiState = copy(
        isLoading = false,
        isSaving = false,
        isSaved = false,
        fieldErrors = emptyMap(),
        notFound = false,
        isDirty = false,
    )

    fun save() {
        val state = _uiState.value
        if (state.isSaving || state.notFound || state.isLoading) return

        val errors = mutableMapOf<String, String>()
        fun doubleField(field: String, label: String, raw: String): Double? =
            try {
                parseOptionalDouble(raw)
            } catch (e: NumberFormatException) {
                errors[field] = "$label باید عدد باشد."
                null
            }

        fun intField(field: String, label: String, raw: String): Int? =
            try {
                parseOptionalInt(raw)
            } catch (e: NumberFormatException) {
                errors[field] = "$label باید عدد صحیح باشد."
                null
            }

        if (state.boxType == "سایر" && state.customBoxType.isBlank()) {
            errors["customBoxType"] = "نوع جعبه را بنویس."
        }
        val template = CuttingTemplate(
            id = state.templateId,
            code = state.code,
            name = state.name,
            customerName = state.customerName.ifBlank { null },
            customerId = state.customerId,
            boxType = if (state.boxType == "سایر") {
                state.customBoxType.trim()
            } else {
                state.boxType
            },
            bladeType = state.bladeType,
            status = state.status,
            lengthMm = doubleField("lengthMm", "طول", state.lengthMm),
            widthMm = doubleField("widthMm", "عرض", state.widthMm),
            heightMm = doubleField("heightMm", "ارتفاع", state.heightMm),
            sheetWidthMm = doubleField("sheetWidthMm", "عرض ورق", state.sheetWidthMm),
            sheetHeightMm = doubleField("sheetHeightMm", "طول ورق", state.sheetHeightMm),
            perSheet = intField("perSheet", "تعداد در هر ورق", state.perSheet),
            material = state.material.ifBlank { null },
            thicknessMm = doubleField("thicknessMm", "ضخامت", state.thicknessMm),
            printCoating = state.printCoating.ifBlank { null },
            storageLocation = state.storageLocation.ifBlank { null },
            madeAt = existing?.madeAt,
            maker = state.maker.ifBlank { null },
            madeCost = try {
                parseMoneyInput(state.madeCost, state.currencyUnit)
            } catch (e: NumberFormatException) {
                errors["madeCost"] =
                    "هزینه ساخت باید عدد صحیح ${state.currencyUnit.label} باشد."
                null
            },
            usageCount = intField("usageCount", "تعداد استفاده", state.usageCount) ?: 0,
            lastUsedAt = existing?.lastUsedAt,
            notes = state.notes.ifBlank { null },
            tags = state.tags.ifBlank { null },
            // عکس قالب با ویرایش پاک نمی‌شود؛ مسیر فعلی فرم ذخیره می‌شود.
            photoPath = state.photoPath,
            // فرم ستاره ندارد؛ ستاره قالب موجود با ویرایش پاک نمی‌شود.
            isStarred = existing?.isStarred ?: false,
            createdAt = existing?.createdAt ?: 0,
            updatedAt = existing?.updatedAt ?: 0,
        )

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        _uiState.update { it.copy(isSaving = true, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            when (val result = saveTemplate(template)) {
                is SaveTemplateResult.Success -> {
                    // عکس قبلی فقط بعد از ذخیره موفق پاک می‌شود تا انصراف
                    // از فرم عکس ذخیره‌شده قالب را از بین نبرد.
                    val previousPhotoPath = existing?.photoPath
                    if (previousPhotoPath != null &&
                        previousPhotoPath != state.photoPath
                    ) {
                        deleteWorkshopPhotoFile(application, previousPhotoPath)
                    }
                    // عکس‌های میانی جایگزینی در فرم هم بی‌مصرف نمی‌مانند.
                    sessionPhotoPaths
                        .filter { it != state.photoPath }
                        .forEach { deleteWorkshopPhotoFile(application, it) }
                    sessionPhotoPaths.clear()
                    _uiState.update { it.copy(isSaving = false, isSaved = true) }
                }
                is SaveTemplateResult.Invalid ->
                    _uiState.update {
                        it.copy(isSaving = false, fieldErrors = result.fieldErrors)
                    }
            }
        }
    }

    /**
     * انصراف از فرم: عکس تازه کپی‌شده‌ای که ذخیره نشده پاک می‌شود و عکس
     * قبلی قالب سر جایش می‌ماند.
     */
    fun onDiscardForm() {
        sessionPhotoPaths
            .filter { it != existing?.photoPath }
            .forEach { deleteWorkshopPhotoFile(application, it) }
        sessionPhotoPaths.clear()
    }

    /** تغییر عکس قالب در فرم؛ مسیر تازه برای پاک‌سازی نشست نگه داشته می‌شود. */
    fun onPhotoPathChange(path: String?) {
        if (path != null) sessionPhotoPaths += path
        update { it.copy(photoPath = path) }
    }

    companion object {
        const val ARG_TEMPLATE_ID = "templateId"
    }
}

private fun Double?.asFieldText(): String = when {
    this == null -> ""
    this % 1.0 == 0.0 -> toLong().toString()
    else -> toString()
}
