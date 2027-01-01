package ir.ramin00542.boxmaking.feature.templates.presentation.edit

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.core.common.parseOptionalMeasureDouble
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
import kotlinx.coroutines.CancellationException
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
    /** نوع چاپ از لیست سفارشی کاربر؛ خالی یعنی ثبت نشده. */
    val printType: String = "",
    val glossLengthMm: String = "",
    val glossWidthMm: String = "",
    val perGloss: String = "",
    /** سلفون دارد یا نه؛ null یعنی هنوز انتخاب نشده. */
    val hasCellophane: Boolean? = null,
    val cellophaneLengthMm: String = "",
    val cellophaneWidthMm: String = "",
    val storageLocation: String = "",
    val maker: String = "",
    /** تاریخ ساخت قالب (میلی‌ثانیه epoch)؛ در فرم قابل تنظیم است. */
    val madeAt: Long? = null,
    val madeCost: String = "",
    val usageCount: String = "0",
    /** آخرین استفاده از قالب؛ در فرم قابل تنظیم است. */
    val lastUsedAt: Long? = null,
    val notes: String = "",
    val tags: String = "",
    /** مسیر عکس یا نقشه قالب؛ null یعنی عکس ندارد. */
    val photoPath: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val notFound: Boolean = false,
    val isDirty: Boolean = false,
    /** پیش‌نویس ذخیره‌نشده بعد از مرگ پروسه برگردانده شده است. */
    val restoredDraft: Boolean = false,
) {
    val isNew: Boolean get() = templateId == 0L
}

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
            clearDraft()
        } else if (templateId == 0L) {
            val draft = readDraft()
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
                val draft = if (template == null) null else readDraft()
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
        if (!_uiState.value.isSaved) persistDraft(_uiState.value)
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
                    clearDraft()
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
        clearDraft()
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

    /** نوشتن پیش‌نویس فرم در SavedStateHandle برای مرگ پروسه. */
    private fun persistDraft(state: TemplateEditUiState) {
        savedStateHandle[KEY_DRAFT_PRESENT] = true
        savedStateHandle[KEY_DRAFT_TEMPLATE_ID] = state.templateId
        savedStateHandle[KEY_DRAFT_CODE] = state.code
        savedStateHandle[KEY_DRAFT_NAME] = state.name
        savedStateHandle[KEY_DRAFT_CUSTOMER_NAME] = state.customerName
        if (state.customerId == null) {
            savedStateHandle.remove<Long>(KEY_DRAFT_CUSTOMER_ID)
        } else {
            savedStateHandle[KEY_DRAFT_CUSTOMER_ID] = state.customerId
        }
        savedStateHandle[KEY_DRAFT_BOX_TYPE] = state.boxType
        savedStateHandle[KEY_DRAFT_CUSTOM_BOX_TYPE] = state.customBoxType
        if (state.bladeType == null) {
            savedStateHandle.remove<String>(KEY_DRAFT_BLADE_TYPE)
        } else {
            savedStateHandle[KEY_DRAFT_BLADE_TYPE] = state.bladeType.name
        }
        savedStateHandle[KEY_DRAFT_CURRENCY] = state.currencyUnit.name
        savedStateHandle[KEY_DRAFT_STATUS] = state.status.name
        savedStateHandle[KEY_DRAFT_LENGTH] = state.lengthMm
        savedStateHandle[KEY_DRAFT_WIDTH] = state.widthMm
        savedStateHandle[KEY_DRAFT_HEIGHT] = state.heightMm
        savedStateHandle[KEY_DRAFT_SHEET_WIDTH] = state.sheetWidthMm
        savedStateHandle[KEY_DRAFT_SHEET_HEIGHT] = state.sheetHeightMm
        savedStateHandle[KEY_DRAFT_PER_SHEET] = state.perSheet
        savedStateHandle[KEY_DRAFT_MATERIAL] = state.material
        savedStateHandle[KEY_DRAFT_PRINT_TYPE] = state.printType
        savedStateHandle[KEY_DRAFT_GLOSS_LENGTH] = state.glossLengthMm
        savedStateHandle[KEY_DRAFT_GLOSS_WIDTH] = state.glossWidthMm
        savedStateHandle[KEY_DRAFT_PER_GLOSS] = state.perGloss
        if (state.hasCellophane == null) {
            savedStateHandle.remove<Boolean>(KEY_DRAFT_HAS_CELLOPHANE)
        } else {
            savedStateHandle[KEY_DRAFT_HAS_CELLOPHANE] = state.hasCellophane
        }
        savedStateHandle[KEY_DRAFT_CELLOPHANE_LENGTH] =
            state.cellophaneLengthMm
        savedStateHandle[KEY_DRAFT_CELLOPHANE_WIDTH] =
            state.cellophaneWidthMm
        savedStateHandle[KEY_DRAFT_STORAGE] = state.storageLocation
        savedStateHandle[KEY_DRAFT_MAKER] = state.maker
        if (state.madeAt == null) {
            savedStateHandle.remove<Long>(KEY_DRAFT_MADE_AT)
        } else {
            savedStateHandle[KEY_DRAFT_MADE_AT] = state.madeAt
        }
        savedStateHandle[KEY_DRAFT_MADE_COST] = state.madeCost
        savedStateHandle[KEY_DRAFT_USAGE_COUNT] = state.usageCount
        if (state.lastUsedAt == null) {
            savedStateHandle.remove<Long>(KEY_DRAFT_LAST_USED_AT)
        } else {
            savedStateHandle[KEY_DRAFT_LAST_USED_AT] = state.lastUsedAt
        }
        savedStateHandle[KEY_DRAFT_NOTES] = state.notes
        savedStateHandle[KEY_DRAFT_TAGS] = state.tags
        if (state.photoPath == null) {
            savedStateHandle.remove<String>(KEY_DRAFT_PHOTO_PATH)
        } else {
            savedStateHandle[KEY_DRAFT_PHOTO_PATH] = state.photoPath
        }
    }

    /** خواندن پیش‌نویس همین قالب؛ پیش‌نویس قالب دیگر خوانده نمی‌شود. */
    private fun readDraft(): TemplateEditUiState? {
        val present = savedStateHandle.get<Boolean>(KEY_DRAFT_PRESENT) ?: false
        val draftTemplateId =
            savedStateHandle.get<Long>(KEY_DRAFT_TEMPLATE_ID) ?: return null
        if (!present || draftTemplateId != templateId) return null
        fun text(key: String): String =
            savedStateHandle.get<String>(key).orEmpty()
        return TemplateEditUiState(
            templateId = templateId,
            code = text(KEY_DRAFT_CODE),
            name = text(KEY_DRAFT_NAME),
            customerName = text(KEY_DRAFT_CUSTOMER_NAME),
            customerId = savedStateHandle.get<Long>(KEY_DRAFT_CUSTOMER_ID),
            boxType = text(KEY_DRAFT_BOX_TYPE).ifBlank { BOX_TYPES.first() },
            customBoxType = text(KEY_DRAFT_CUSTOM_BOX_TYPE),
            bladeType = savedStateHandle.get<String>(KEY_DRAFT_BLADE_TYPE)
                ?.let { name ->
                    BladeType.entries.firstOrNull { it.name == name }
                },
            currencyUnit = savedStateHandle.get<String>(KEY_DRAFT_CURRENCY)
                ?.let { name ->
                    CurrencyUnit.entries.firstOrNull { it.name == name }
                } ?: settingsRepository.settings.value.currencyUnit,
            status = savedStateHandle.get<String>(KEY_DRAFT_STATUS)
                ?.let { name ->
                    TemplateStatus.entries.firstOrNull { it.name == name }
                } ?: TemplateStatus.ACTIVE,
            lengthMm = text(KEY_DRAFT_LENGTH),
            widthMm = text(KEY_DRAFT_WIDTH),
            heightMm = text(KEY_DRAFT_HEIGHT),
            sheetWidthMm = text(KEY_DRAFT_SHEET_WIDTH),
            sheetHeightMm = text(KEY_DRAFT_SHEET_HEIGHT),
            perSheet = text(KEY_DRAFT_PER_SHEET),
            material = text(KEY_DRAFT_MATERIAL),
            printType = text(KEY_DRAFT_PRINT_TYPE),
            glossLengthMm = text(KEY_DRAFT_GLOSS_LENGTH),
            glossWidthMm = text(KEY_DRAFT_GLOSS_WIDTH),
            perGloss = text(KEY_DRAFT_PER_GLOSS),
            hasCellophane =
                savedStateHandle.get<Boolean>(KEY_DRAFT_HAS_CELLOPHANE),
            cellophaneLengthMm = text(KEY_DRAFT_CELLOPHANE_LENGTH),
            cellophaneWidthMm = text(KEY_DRAFT_CELLOPHANE_WIDTH),
            storageLocation = text(KEY_DRAFT_STORAGE),
            maker = text(KEY_DRAFT_MAKER),
            madeAt = savedStateHandle.get<Long>(KEY_DRAFT_MADE_AT),
            madeCost = text(KEY_DRAFT_MADE_COST),
            usageCount = text(KEY_DRAFT_USAGE_COUNT).ifBlank { "0" },
            lastUsedAt = savedStateHandle.get<Long>(KEY_DRAFT_LAST_USED_AT),
            notes = text(KEY_DRAFT_NOTES),
            tags = text(KEY_DRAFT_TAGS),
            photoPath = savedStateHandle.get<String>(KEY_DRAFT_PHOTO_PATH),
        )
    }

    private fun clearDraft() {
        DRAFT_KEYS.forEach { key -> savedStateHandle.remove<Any>(key) }
    }

    companion object {
        const val ARG_TEMPLATE_ID = "templateId"
        private const val KEY_SAVED = "templateEdit.saved"
        private const val KEY_DRAFT_PRESENT = "templateEdit.draft.present"
        private const val KEY_DRAFT_TEMPLATE_ID = "templateEdit.draft.templateId"
        private const val KEY_DRAFT_CODE = "templateEdit.draft.code"
        private const val KEY_DRAFT_NAME = "templateEdit.draft.name"
        private const val KEY_DRAFT_CUSTOMER_NAME =
            "templateEdit.draft.customerName"
        private const val KEY_DRAFT_CUSTOMER_ID =
            "templateEdit.draft.customerId"
        private const val KEY_DRAFT_BOX_TYPE = "templateEdit.draft.boxType"
        private const val KEY_DRAFT_CUSTOM_BOX_TYPE =
            "templateEdit.draft.customBoxType"
        private const val KEY_DRAFT_BLADE_TYPE = "templateEdit.draft.bladeType"
        private const val KEY_DRAFT_CURRENCY = "templateEdit.draft.currency"
        private const val KEY_DRAFT_STATUS = "templateEdit.draft.status"
        private const val KEY_DRAFT_LENGTH = "templateEdit.draft.lengthMm"
        private const val KEY_DRAFT_WIDTH = "templateEdit.draft.widthMm"
        private const val KEY_DRAFT_HEIGHT = "templateEdit.draft.heightMm"
        private const val KEY_DRAFT_SHEET_WIDTH =
            "templateEdit.draft.sheetWidthMm"
        private const val KEY_DRAFT_SHEET_HEIGHT =
            "templateEdit.draft.sheetHeightMm"
        private const val KEY_DRAFT_PER_SHEET = "templateEdit.draft.perSheet"
        private const val KEY_DRAFT_MATERIAL = "templateEdit.draft.material"
        private const val KEY_DRAFT_PRINT_TYPE =
            "templateEdit.draft.printType"
        private const val KEY_DRAFT_GLOSS_LENGTH =
            "templateEdit.draft.glossLengthMm"
        private const val KEY_DRAFT_GLOSS_WIDTH =
            "templateEdit.draft.glossWidthMm"
        private const val KEY_DRAFT_PER_GLOSS = "templateEdit.draft.perGloss"
        private const val KEY_DRAFT_HAS_CELLOPHANE =
            "templateEdit.draft.hasCellophane"
        private const val KEY_DRAFT_CELLOPHANE_LENGTH =
            "templateEdit.draft.cellophaneLengthMm"
        private const val KEY_DRAFT_CELLOPHANE_WIDTH =
            "templateEdit.draft.cellophaneWidthMm"
        private const val KEY_DRAFT_STORAGE =
            "templateEdit.draft.storageLocation"
        private const val KEY_DRAFT_MAKER = "templateEdit.draft.maker"
        private const val KEY_DRAFT_MADE_AT = "templateEdit.draft.madeAt"
        private const val KEY_DRAFT_MADE_COST = "templateEdit.draft.madeCost"
        private const val KEY_DRAFT_USAGE_COUNT =
            "templateEdit.draft.usageCount"
        private const val KEY_DRAFT_LAST_USED_AT =
            "templateEdit.draft.lastUsedAt"
        private const val KEY_DRAFT_NOTES = "templateEdit.draft.notes"
        private const val KEY_DRAFT_TAGS = "templateEdit.draft.tags"
        private const val KEY_DRAFT_PHOTO_PATH = "templateEdit.draft.photoPath"
        private val DRAFT_KEYS = listOf(
            KEY_DRAFT_PRESENT,
            KEY_DRAFT_TEMPLATE_ID,
            KEY_DRAFT_CODE,
            KEY_DRAFT_NAME,
            KEY_DRAFT_CUSTOMER_NAME,
            KEY_DRAFT_CUSTOMER_ID,
            KEY_DRAFT_BOX_TYPE,
            KEY_DRAFT_CUSTOM_BOX_TYPE,
            KEY_DRAFT_BLADE_TYPE,
            KEY_DRAFT_CURRENCY,
            KEY_DRAFT_STATUS,
            KEY_DRAFT_LENGTH,
            KEY_DRAFT_WIDTH,
            KEY_DRAFT_HEIGHT,
            KEY_DRAFT_SHEET_WIDTH,
            KEY_DRAFT_SHEET_HEIGHT,
            KEY_DRAFT_PER_SHEET,
            KEY_DRAFT_MATERIAL,
            KEY_DRAFT_PRINT_TYPE,
            KEY_DRAFT_GLOSS_LENGTH,
            KEY_DRAFT_GLOSS_WIDTH,
            KEY_DRAFT_PER_GLOSS,
            KEY_DRAFT_HAS_CELLOPHANE,
            KEY_DRAFT_CELLOPHANE_LENGTH,
            KEY_DRAFT_CELLOPHANE_WIDTH,
            KEY_DRAFT_STORAGE,
            KEY_DRAFT_MAKER,
            KEY_DRAFT_MADE_AT,
            KEY_DRAFT_MADE_COST,
            KEY_DRAFT_USAGE_COUNT,
            KEY_DRAFT_LAST_USED_AT,
            KEY_DRAFT_NOTES,
            KEY_DRAFT_TAGS,
            KEY_DRAFT_PHOTO_PATH,
        )
    }
}

private fun Double?.asFieldText(): String = when {
    this == null -> ""
    this % 1.0 == 0.0 -> toLong().toString()
    else -> toString()
}
