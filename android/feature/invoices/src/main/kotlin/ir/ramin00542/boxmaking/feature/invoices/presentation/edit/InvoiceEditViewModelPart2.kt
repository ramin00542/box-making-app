package ir.ramin00542.boxmaking.feature.invoices.presentation.edit

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.core.designsystem.component.deleteWorkshopPhotoFile
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.remapInvoiceRowErrors
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.AddQuickCustomerUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.GetInvoiceUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveInvoiceCustomerExportInfoUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveInvoiceCustomerOptionsUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveInvoiceTemplateOptionsUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SaveInvoiceResult
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SaveInvoiceUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SuggestNextInvoiceNumberUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class InvoiceEditViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val application: Application,
    private val getInvoice: GetInvoiceUseCase,
    private val saveInvoice: SaveInvoiceUseCase,
    private val suggestNextNumber: SuggestNextInvoiceNumberUseCase,
    observeCustomerOptions: ObserveInvoiceCustomerOptionsUseCase,
    private val observeCustomerExportInfo:
        ObserveInvoiceCustomerExportInfoUseCase,
    observeTemplateOptions: ObserveInvoiceTemplateOptionsUseCase,
    private val addQuickCustomer: AddQuickCustomerUseCase,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val invoiceId: Long = savedStateHandle.get<Long>(ARG_INVOICE_ID) ?: 0L
    private val presetCustomerId: Long =
        savedStateHandle.get<Long>(ARG_CUSTOMER_ID) ?: 0L
    private var existing: Invoice? = null

    /**
     * پیش‌نویس فرم از SavedStateHandle؛ مرگ پروسه در پس‌زمینه فرم
     * نیمه‌کاره را بی‌صدا از دست نمی‌دهد و با برگشت، همان فرم با
     * هشدار تغییرات ذخیره‌نشده برمی‌گردد.
     */
    private val restoredDraftText: String? =
        savedStateHandle.get<String>(KEY_DRAFT)

    /** مسیر عکس‌هایی که در همین نشست فرم کپی شده‌اند؛ برای پاک‌سازی. */
    private val sessionPhotoPaths = mutableSetOf<String>()

    private val _uiState = MutableStateFlow(
        InvoiceEditUiState(
            invoiceId = invoiceId,
            customerId = presetCustomerId.takeIf { it != 0L },
            isLoading = invoiceId != 0L,
            currencyUnit = settingsRepository.settings.value.currencyUnit,
            // توضیحات پیش‌فرض تنظیمات در فاکتور تازه خودکار پر می‌شود.
            printNotes = if (invoiceId == 0L) {
                settingsRepository.settings.value.defaultInvoiceNotes
            } else {
                ""
            },
        ),
    )

    /** تنظیمات کارگاه برای سربرگ پیش‌نمایش فاکتور. */
    val settings: StateFlow<AppSettings> = settingsRepository.settings

    /** کلید ارسال متن همراه فایل؛ انتخاب کاربر ماندگار ذخیره می‌شود. */
    fun onShareTextWithFileChange(shareText: Boolean) {
        settingsRepository.update {
            it.copy(shareInvoiceTextWithFile = shareText)
        }
    }
    val uiState: StateFlow<InvoiceEditUiState> = _uiState.asStateFlow()

    private var initialState: InvoiceEditUiState? =
        if (invoiceId == 0L) _uiState.value else null

    /**
     * نشانی و مانده کل حساب مشتری انتخاب‌شده فرم برای پیش‌نمایش و
     * خروجی؛ مانده از فاکتورهای صادرشده ثبت‌شده همان مشتری است.
     */
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val customerExportInfo: StateFlow<InvoiceCustomerExportInfo> =
        _uiState
            .map { it.customerId }
            .distinctUntilChanged()
            .flatMapLatest { customerId ->
                observeCustomerExportInfo(customerId)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = InvoiceCustomerExportInfo(),
            )

    val customerOptions: StateFlow<List<InvoiceCustomerOption>> =
        observeCustomerOptions().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val templateOptions: StateFlow<List<InvoiceTemplateOption>> =
        observeTemplateOptions().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    init {
        viewModelScope.launch {
            if (invoiceId == 0L) {
                // شماره بعدی خودکار پیشنهاد می‌شود و قابل ویرایش است.
                val suggested = suggestNextNumber()
                _uiState.update { state ->
                    if (state.number.isBlank()) {
                        state.copy(number = suggested)
                    } else {
                        state
                    }
                }
                // شماره پیشنهادی تغییر کاربر نیست؛ مبنای تشخیص تغییر است.
                if (!_uiState.value.isDirty) initialState = _uiState.value
                applyRestoredDraft()
            } else {
                val invoice = getInvoice(invoiceId)
                existing = invoice
                _uiState.update { state -> state.withLoadedInvoice(invoice) }
                initialState = _uiState.value
                if (invoice != null) applyRestoredDraft()
            }
        }
    }

    /** پیش‌نویس برگشته از مرگ پروسه روی فرم تازه یا سند خوانده‌شده می‌نشیند. */
    private fun applyRestoredDraft() {
        val text = restoredDraftText ?: return
        val draft = decodeInvoiceDraft(text, _uiState.value) ?: return
        val initial = initialState
        draft.receiptPhotoPath
            ?.takeIf { it != existing?.receiptPhotoPath }
            ?.let { sessionPhotoPaths += it }
        _uiState.value = draft.copy(
            isLoading = false,
            isSaving = false,
            isSaved = false,
            fieldErrors = emptyMap(),
            isDirty = initial == null ||
                draft.normalized() != initial.normalized(),
        )
    }

    private fun persistDraft() {
        savedStateHandle[KEY_DRAFT] = encodeInvoiceDraft(_uiState.value)
    }

    private fun clearDraft() {
        savedStateHandle.remove<String>(KEY_DRAFT)
    }

    fun update(transform: (InvoiceEditUiState) -> InvoiceEditUiState) {
        _uiState.update { state ->
            val next = transform(state).copy(
                fieldErrors = emptyMap(),
                pendingCreditReversal = null,
            )
            val initial = initialState
            next.copy(
                isDirty = initial != null &&
                    next.normalized() != initial.normalized(),
            )
        }
        persistDraft()
    }

    private fun InvoiceEditUiState.normalized(): InvoiceEditUiState = copy(
        isLoading = false,
        isSaving = false,
        isSaved = false,
        fieldErrors = emptyMap(),
        pendingCreditReversal = null,
        notFound = false,
        isDirty = false,
    )

    fun addRow() {
        update { it.copy(rows = it.rows + InvoiceItemRowState()) }
    }

    /** جابه‌جایی ردیف با کشیدن؛ ترتیب تازه در ذخیره با sortOrder می‌ماند. */
    fun moveRow(fromIndex: Int, toIndex: Int) {
        update { state ->
            state.copy(rows = moveInvoiceRow(state.rows, fromIndex, toIndex))
        }
    }

    fun removeRow(index: Int) {
        update { state ->
            if (state.rows.size <= 1) {
                state
            } else {
                state.copy(rows = state.rows.filterIndexed { i, _ -> i != index })
            }
        }
    }

    fun addExtraCharge() {
        update {
            it.copy(
                extraCharges = it.extraCharges + InvoiceExtraChargeRowState(),
            )
        }
    }

    fun removeExtraCharge(index: Int) {
        update { state ->
            val remaining = state.extraCharges.filterIndexed { i, _ -> i != index }
            state.copy(extraCharges = remaining, extraFee = if (remaining.isEmpty()) "" else state.extraFee, extraFeeLabel = if (remaining.isEmpty()) "" else state.extraFeeLabel)
        }
    }

    fun updateExtraCharge(
        index: Int,
        transform: (InvoiceExtraChargeRowState) -> InvoiceExtraChargeRowState,
    ) {
        update { state ->
            state.copy(
                extraCharges = state.extraCharges.mapIndexed { i, row ->
                    if (i == index) transform(row) else row
                },
            )
        }
    }

    fun updateRow(index: Int, transform: (InvoiceItemRowState) -> InvoiceItemRowState) {
        update { state ->
            state.copy(
                rows = state.rows.mapIndexed { i, row ->
                    if (i == index) transform(row) else row
                },
            )
        }
    }

    /**
     * انتخاب قالب در ردیف، شرح را با نام و ابعاد قالب پر می‌کند؛ ولی شرحی
     * که کاربر خودش تایپ کرده بی‌هشدار بازنویسی نمی‌شود.
     */
    fun pickTemplate(
        index: Int,
        template: InvoiceTemplateOption?,
        previousDescription: String? = null,
    ) {
        updateRow(index) { row ->
            if (template == null) {
                row.copy(templateId = null)
            } else {
                val keepTyped = row.description.isNotBlank() &&
                    row.description != previousDescription
                row.copy(
                    templateId = template.id,
                    description = if (keepTyped) row.description else template.description,
                )
            }
        }
    }

    /** افزودن چند قالب با هم به‌عنوان ردیف‌های تازه فاکتور. */
    fun addTemplateRows(templates: List<InvoiceTemplateOption>) {
        if (templates.isEmpty()) return
        update { state ->
            val newRows = templates.map { template ->
                InvoiceItemRowState(
                    templateId = template.id,
                    description = template.description,
                )
            }
            val kept = state.rows.filterNot { row ->
                row.templateId == null && row.description.isBlank() &&
                    row.quantity.isBlank() && row.unitPrice.isBlank() &&
                    row.purchaseUnitPrice.isBlank()
            }
            state.copy(rows = kept + newRows)
        }
    }

    /** مشتری عمومی یا بدون مشتری؛ مشتری ثبت‌شده جدا می‌شود. */
    fun pickGeneralCustomer(general: Boolean) {
        update {
            it.copy(
                customerId = null,
                customerName = if (general) "مشتری عمومی" else "",
            )
        }
    }

    /** افزودن سریع مشتری با نام تایپ‌شده و انتخاب همان مشتری. */
    fun addQuickCustomerAndPick(name: String) {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            val created = addQuickCustomer(cleaned) ?: return@launch
            update { it.copy(customerId = created.id, customerName = "") }
        }
    }

    /**
     * پاک‌کردن فرم فاکتور تازه با نگه‌داشتن شماره پیشنهادی و واحد پول و
     * توضیحات پیش‌فرض؛ برای ویرایش سند موجود کاری نمی‌کند.
     */
    fun clearNewForm() {
        val state = _uiState.value
        if (!state.isNew || state.isSaving) return
        onDiscardForm()
        val fresh = InvoiceEditUiState(
            invoiceId = 0,
            number = state.number,
            currencyUnit = state.currencyUnit,
            printNotes = settingsRepository.settings.value.defaultInvoiceNotes,
        )
        _uiState.value = fresh
        initialState = fresh
    }

    /** سند فعلی فرم برای پیش‌نمایش، بدون ذخیره؛ مبلغ‌ها تومان صحیح‌اند. */
    fun previewInvoice(): Invoice =
        buildInvoicePreview(_uiState.value, customerOptions.value)

    /** تأیید برگشت بستانکاری و ادامه ذخیره با همان فرم. */
    fun confirmCreditReversalAndSave() {
        _uiState.update { it.copy(pendingCreditReversal = null) }
        save(creditReversalConfirmed = true)
    }

    fun dismissCreditReversal() {
        _uiState.update { it.copy(pendingCreditReversal = null) }
    }

    fun save(creditReversalConfirmed: Boolean = false) {
        val state = _uiState.value
        if (state.isSaving || state.notFound || state.isLoading) return

        val (errors, invoice, itemFormIndices, extraChargeFormIndices) =
            prepareInvoiceForSave(state, existing)

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        _uiState.update { it.copy(isSaving = true, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            when (
                val result = saveInvoice(
                    invoice,
                    state.statusChoice,
                    creditReversalConfirmed,
                )
            ) {
                is SaveInvoiceResult.Success -> {
                    // عکس قبلی فقط بعد از ذخیره موفق پاک می‌شود تا انصراف
                    // از فرم عکس ذخیره‌شده را از بین نبرد.
                    val previousPhotoPath = existing?.receiptPhotoPath
                    if (previousPhotoPath != null &&
                        previousPhotoPath != state.receiptPhotoPath
                    ) {
                        deleteWorkshopPhotoFile(application, previousPhotoPath)
                    }
                    // عکس‌های میانی جایگزینی در فرم هم بی‌مصرف نمی‌مانند.
                    sessionPhotoPaths
                        .filter { it != state.receiptPhotoPath }
                        .forEach { deleteWorkshopPhotoFile(application, it) }
                    sessionPhotoPaths.clear()
                    clearDraft()
                    _uiState.update { it.copy(isSaving = false, isSaved = true) }
                }
                is SaveInvoiceResult.Invalid ->
                    _uiState.update {
                        it.copy(isSaving = false, fieldErrors = remapInvoiceRowErrors(result.fieldErrors, itemFormIndices, extraChargeFormIndices))
                    }
                is SaveInvoiceResult.NeedsCreditConfirmation ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            pendingCreditReversal = result.plan,
                        )
                    }
            }
        }
    }

    /**
     * انصراف از فرم: عکس تازه کپی‌شده‌ای که ذخیره نشده پاک می‌شود و عکس
     * قبلی سند سر جایش می‌ماند.
     */
    fun onDiscardForm() {
        clearDraft()
        sessionPhotoPaths
            .filter { it != existing?.receiptPhotoPath }
            .forEach { deleteWorkshopPhotoFile(application, it) }
        sessionPhotoPaths.clear()
    }

    /** تغییر عکس رسید در فرم؛ مسیر تازه برای پاک‌سازی نشست نگه داشته می‌شود. */
    fun onReceiptPhotoPathChange(path: String?) {
        if (path != null) sessionPhotoPaths += path
        update { it.copy(receiptPhotoPath = path) }
    }

    companion object {
        const val ARG_INVOICE_ID = "invoiceId"
        const val ARG_CUSTOMER_ID = "customerId"
        private const val KEY_DRAFT = "invoice_edit_draft"
    }
}
