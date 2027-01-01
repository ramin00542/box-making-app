package ir.ramin00542.boxmaking.feature.templates.presentation.edit

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.core.common.parseOptionalMeasureDouble
import ir.ramin00542.boxmaking.core.common.parseOptionalInt
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.core.common.parseMoneyInput
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.designsystem.component.deleteWorkshopPhotoFile
import ir.ramin00542.boxmaking.feature.templates.domain.model.BOX_TYPES
import ir.ramin00542.boxmaking.feature.templates.domain.model.CustomerOption
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TemplateEditViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getTemplate: GetTemplateUseCase,
    private val saveTemplate: SaveTemplateUseCase,
    observeCustomerOptions: ObserveCustomerOptionsUseCase,
    private val settingsRepository: SettingsRepository,
    private val application: Application,
) : ViewModel() {

    private val templateId: Long = savedStateHandle.get<Long>(ARG_TEMPLATE_ID) ?: 0L

    /** پیش‌نویس فرم؛ خواندن و نوشتنش در SavedStateHandle اینجاست. */
    private val draftStore = TemplateEditDraftStore(
        savedStateHandle = savedStateHandle,
        templateId = templateId,
        settingsRepository = settingsRepository,
    )

    /** قالب موجود نگه داشته می‌شود تا فیلدهایی که فرم ندارد (تاریخ‌ها، مشتری) گم نشوند. */
    private var existing: CuttingTemplate? = null

    /** مسیر عکس‌هایی که در همین نشست فرم کپی شده‌اند؛ برای پاک‌سازی. */
    private val sessionPhotoPaths = mutableSetOf<String>()

    private val restoredSaved: Boolean =
        savedStateHandle.get<Boolean>(KEY_SAVED) ?: false

    private val _uiState = MutableStateFlow(
        TemplateEditUiState(
            templateId = templateId,
            isLoading = templateId != 0L && !restoredSaved,
            isSaved = restoredSaved,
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
        if (restoredSaved) {
            // ذخیره پیش از مرگ پروسه تمام شده بود؛ فرم دوباره ذخیره
            // نمی‌شود و صفحه خودش برمی‌گردد.
            draftStore.clearDraft()
        } else if (templateId == 0L) {
            val draft = draftStore.readDraft()
            if (draft != null) {
                draft.photoPath?.let { sessionPhotoPaths += it }
                _uiState.value = draft.copy(
                    isLoading = false,
                    restoredDraft = true,
                    isDirty = draft.normalized() !=
                        initialState?.normalized(),
                )
            }
        } else {
            viewModelScope.launch {
                val template = try {
                    getTemplate(templateId)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            fieldErrors = mapOf(
                                "form" to
                                    "خواندن قالب انجام نشد؛ دوباره تلاش کن.",
                            ),
                        )
                    }
                    return@launch
                }
                existing = template
                val loaded = if (template == null) {
                    _uiState.value.copy(isLoading = false, notFound = true)
                } else {
                    _uiState.value.copy(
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
                        printType = template.printType.orEmpty(),
                        glossLengthMm = template.glossLengthMm.asFieldText(),
                        glossWidthMm = template.glossWidthMm.asFieldText(),
                        perGloss = template.perGloss?.toString().orEmpty(),
                        hasCellophane = template.hasCellophane,
                        cellophaneLengthMm =
                            template.cellophaneLengthMm.asFieldText(),
                        cellophaneWidthMm =
                            template.cellophaneWidthMm.asFieldText(),
                        storageLocation = template.storageLocation.orEmpty(),
                        maker = template.maker.orEmpty(),
                        madeAt = template.madeAt,
                        madeCost = template.madeCost
                            ?.toMoneyInputText(_uiState.value.currencyUnit)
                            .orEmpty(),
                        usageCount = template.usageCount.toString(),
                        lastUsedAt = template.lastUsedAt,
                        notes = template.notes.orEmpty(),
                        tags = template.tags.orEmpty(),
                        photoPath = template.photoPath,
                    )
                }
                initialState = loaded
                // پیش‌نویس برگردانده‌شده روی داده ذخیره‌شده می‌نشیند و
                // کثیف‌بودنش نسبت به همان داده سنجیده می‌شود تا هشدار
                // تغییرات ذخیره‌نشده کار کند.
                val draft = if (template == null) null else draftStore.readDraft()
                _uiState.value = if (draft == null) {
                    loaded
                } else {
                    if (draft.photoPath != null &&
                        draft.photoPath != template?.photoPath
                    ) {
                        sessionPhotoPaths += draft.photoPath
                    }
                    draft.copy(
                        isLoading = false,
                        restoredDraft = true,
                        isDirty = draft.normalized() != loaded.normalized(),
                    )
                }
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
        // هر تغییر فرم همان لحظه در SavedStateHandle می‌نشیند تا مرگ
        // پروسه در پس‌زمینه فرم نیمه‌کاره را بی‌صدا از بین نبرد.
        if (!_uiState.value.isSaved) draftStore.persistDraft(_uiState.value)
    }

    private fun TemplateEditUiState.normalized(): TemplateEditUiState = copy(
        isLoading = false,
        isSaving = false,
        isSaved = false,
        fieldErrors = emptyMap(),
        notFound = false,
        isDirty = false,
        restoredDraft = false,
    )

    fun save() {
        val state = _uiState.value
        if (state.isSaving || state.notFound || state.isLoading) return

        val errors = mutableMapOf<String, String>()
        fun doubleField(field: String, label: String, raw: String): Double? =
            try {
                parseOptionalMeasureDouble(raw) // کاما در اندازه اعشار است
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
            customerName = templateCustomerNameForSave(state.customerName, state.customerId, existing?.customerName, existing?.customerId),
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
            // ضخامت و چاپ و روکش از فرم حذف شده‌اند؛ مقدار قدیمی قالب
            // موجود با ویرایش پاک نمی‌شود و همان‌طور می‌ماند.
            thicknessMm = existing?.thicknessMm,
            printCoating = existing?.printCoating,
            glossLengthMm = doubleField(
                "glossLengthMm", "طول گلاسه", state.glossLengthMm,
            ),
            glossWidthMm = doubleField(
                "glossWidthMm", "عرض گلاسه", state.glossWidthMm,
            ),
            perGloss = intField(
                "perGloss", "تعداد از هر گلاسه", state.perGloss,
            ),
            hasCellophane = state.hasCellophane,
            // ابعاد سلفون فقط وقتی سلفون دارد ذخیره می‌شود؛ «ندارد»
            // ابعاد قبلی را پاک می‌کند تا داده متناقض نماند.
            cellophaneLengthMm = if (state.hasCellophane == true) {
                doubleField(
                    "cellophaneLengthMm",
                    "طول سلفون",
                    state.cellophaneLengthMm,
                )
            } else {
                null
            },
            cellophaneWidthMm = if (state.hasCellophane == true) {
                doubleField(
                    "cellophaneWidthMm",
                    "عرض سلفون",
                    state.cellophaneWidthMm,
                )
            } else {
                null
            },
            printType = state.printType.trim().ifBlank { null },
            storageLocation = state.storageLocation.ifBlank { null },
            madeAt = state.madeAt,
            maker = state.maker.ifBlank { null },
            madeCost = try {
                parseMoneyInput(state.madeCost, state.currencyUnit)
            } catch (e: NumberFormatException) {
                errors["madeCost"] =
                    "هزینه ساخت باید عدد صحیح ${state.currencyUnit.label} باشد."
                null
            },
            usageCount = intField("usageCount", "تعداد استفاده", state.usageCount) ?: 0,
            lastUsedAt = state.lastUsedAt,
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
            val result = try {
                saveTemplate(template)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SaveTemplateResult.Failure(
                    "ذخیره قالب انجام نشد؛ دوباره تلاش کن.",
                )
            }
            when (result) {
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
                    draftStore.clearDraft()
                    savedStateHandle[KEY_SAVED] = true
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isSaved = true,
                            isDirty = false,
                            restoredDraft = false,
                        )
                    }
                }
                is SaveTemplateResult.Invalid ->
                    _uiState.update {
                        it.copy(isSaving = false, fieldErrors = result.fieldErrors)
                    }
                is SaveTemplateResult.Failure ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            fieldErrors = mapOf("form" to result.message),
                        )
                    }
            }
        }
    }

    /**
     * انصراف از فرم: عکس تازه کپی‌شده‌ای که ذخیره نشده پاک می‌شود و عکس
     * قبلی قالب سر جایش می‌ماند.
     */
    fun onDiscardForm() {
        draftStore.clearDraft()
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
        private const val KEY_SAVED = "templateEdit.saved"
    }
}
