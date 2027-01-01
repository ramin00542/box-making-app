package ir.ramin00542.boxmaking.feature.invoices.presentation.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.app.Application
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import ir.ramin00542.boxmaking.core.common.parseMoneyInput
import ir.ramin00542.boxmaking.core.common.parseOptionalLong
import ir.ramin00542.boxmaking.core.common.toDisplayMoneyValue
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.deleteWorkshopPhotoFile
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceExtraCharge
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DEFAULT_VAT_BASIS_POINTS
import ir.ramin00542.boxmaking.feature.invoices.domain.model.MAX_SURCHARGE_BASIS_POINTS
import ir.ramin00542.boxmaking.feature.invoices.domain.model.MAX_VAT_BASIS_POINTS
import ir.ramin00542.boxmaking.feature.invoices.domain.model.UnitDiscountMode
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.AddQuickCustomerUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.model.computeTotals
import ir.ramin00542.boxmaking.feature.invoices.domain.model.deriveStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.invoiceExtraFeeFormText
import ir.ramin00542.boxmaking.feature.invoices.domain.model.isDueDayBeforeIssuedDay
import ir.ramin00542.boxmaking.feature.invoices.domain.model.isUnchangedLegacyDueDate
import ir.ramin00542.boxmaking.feature.invoices.domain.model.remapInvoiceRowErrors
import ir.ramin00542.boxmaking.feature.invoices.domain.model.parseSurchargePercentText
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
                _uiState.update { state ->
                    if (invoice == null) {
                        state.copy(isLoading = false, notFound = true)
                    } else {
                        state.copy(
                            isLoading = false,
                            number = invoice.number,
                            type = invoice.type,
                            statusChoice = when (invoice.status) {
                                InvoiceStatus.DRAFT -> InvoiceStatus.DRAFT
                                InvoiceStatus.CANCELLED -> InvoiceStatus.CANCELLED
                                else -> InvoiceStatus.ISSUED
                            },
                            customerId = invoice.customerId,
                            customerName = invoice.customerName.orEmpty(),
                            issuedAtMillis = invoice.issuedAt,
                            dueAtMillis = invoice.dueAt,
                            rows = invoice.items.map { item ->
                                InvoiceItemRowState(
                                    templateId = item.templateId,
                                    description = item.description,
                                    quantity = item.quantity.toString(),
                                    unitPrice = item.unitPrice.toMoneyInputText(state.currencyUnit),
                                    unit = item.unit,
                                    unitDiscountMode = item.unitDiscountMode,
                                    purchaseUnitPrice = item.purchaseUnitPrice
                                        ?.toMoneyInputText(state.currencyUnit)
                                        .orEmpty(),
                                    unitDiscountText = when (item.unitDiscountMode) {
                                        UnitDiscountMode.AMOUNT ->
                                            item.unitDiscountValue
                                                .takeIf { it != 0L }
                                                ?.toMoneyInputText(state.currencyUnit)
                                                .orEmpty()
                                        UnitDiscountMode.PERCENT ->
                                            surchargeBasisPointsToText(
                                                item.unitDiscountValue
                                                    .coerceIn(
                                                        Int.MIN_VALUE.toLong(),
                                                        Int.MAX_VALUE.toLong(),
                                                    ).toInt(),
                                            )
                                    },
                                )
                            }.ifEmpty { listOf(InvoiceItemRowState()) },
                            discount = invoice.discount.takeIf { it != 0L }
                                ?.toMoneyInputText(state.currencyUnit).orEmpty(),
                            paidAmount = invoice.paidAmount.takeIf { it != 0L }
                                ?.toMoneyInputText(state.currencyUnit).orEmpty(),
                            notes = invoice.notes.orEmpty(),
                            printNotes = invoice.printNotes.orEmpty(),
                            extraFee = invoiceExtraFeeFormText(invoice.extraFee, invoice.extraCharges.isNotEmpty() || invoice.extraFee > 0, state.currencyUnit),
                            extraFeeLabel = if (invoice.extraCharges.isNotEmpty() || invoice.extraFee > 0) "" else invoice.extraFeeLabel.orEmpty(),
                            // سند تازه چند ردیف هزینه دارد؛ سند قدیمی
                            // با یک هزینه همان یک ردیف را در فرم می‌بیند
                            // و سالم می‌ماند.
                            extraCharges = when {
                                invoice.extraCharges.isNotEmpty() ->
                                    invoice.extraCharges
                                        .sortedBy { it.sortOrder }
                                        .map { charge ->
                                            InvoiceExtraChargeRowState(
                                                id = charge.id,
                                                title = charge.title,
                                                amount = charge.amount
                                                    .toMoneyInputText(
                                                        state.currencyUnit,
                                                    ),
                                            )
                                        }
                                invoice.extraFee > 0 -> listOf(
                                    InvoiceExtraChargeRowState(
                                        title = invoice.extraFeeLabel
                                            ?.takeIf { it.isNotBlank() }
                                            ?: "هزینه اضافی",
                                        amount = invoice.extraFee
                                            .toMoneyInputText(
                                                state.currencyUnit,
                                            ),
                                    ),
                                )
                                else -> emptyList()
                            },
                            vatEnabled = invoice.vatEnabled,
                            vatPercentText = surchargeBasisPointsToText(
                                invoice.vatBasisPoints,
                            ).ifBlank { "۰" },
                            // ویرایش نباید درصد اضافه، وضعیت ارسال و عکس
                            // رسید سند موجود را پاک کند.
                            surchargePercentText = surchargeBasisPointsToText(
                                invoice.surchargeBasisPoints,
                            ),
                            deliveryStatus = invoice.deliveryStatus,
                            receiptPhotoPath = invoice.receiptPhotoPath,
                        )
                    }
                }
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
            val next = transform(state).copy(fieldErrors = emptyMap())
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
    fun previewInvoice(): Invoice {
        val state = _uiState.value
        fun toman(raw: String): Long = try {
            parseMoneyInput(raw, state.currencyUnit) ?: 0
        } catch (e: NumberFormatException) {
            0
        }
        val items = state.rows.mapNotNull { row ->
            val quantity = safeLong(row.quantity)
            if (row.description.isBlank() || quantity <= 0 ||
                quantity > Int.MAX_VALUE
            ) {
                null
            } else {
                InvoiceItem(
                    templateId = row.templateId,
                    description = row.description,
                    quantity = quantity.toInt(),
                    unitPrice = toman(row.unitPrice).coerceAtLeast(0),
                    unit = row.unit.ifBlank { "عدد" },
                    unitDiscountMode = row.unitDiscountMode,
                    unitDiscountValue = when (row.unitDiscountMode) {
                        UnitDiscountMode.AMOUNT ->
                            toman(row.unitDiscountText).coerceAtLeast(0)
                        UnitDiscountMode.PERCENT ->
                            (parseSurchargePercentText(row.unitDiscountText) ?: 0)
                                .coerceAtLeast(0).toLong()
                    },
                    purchaseUnitPrice = if (row.purchaseUnitPrice.isBlank()) {
                        null
                    } else {
                        toman(row.purchaseUnitPrice).coerceAtLeast(0)
                    },
                )
            }
        }
        val discount = toman(state.discount).coerceAtLeast(0)
        val previewExtraCharges = state.extraCharges
            .mapIndexed { index, row ->
                InvoiceExtraCharge(
                    id = row.id,
                    title = row.title.trim().ifBlank { "هزینه اضافی" },
                    amount = toman(row.amount).coerceAtLeast(0),
                    sortOrder = index,
                )
            }
        val extraFee = if (previewExtraCharges.isEmpty()) {
            toman(state.extraFee).coerceAtLeast(0)
        } else {
            previewExtraCharges.sumOf { it.amount }
        }
        val paid = toman(state.paidAmount).coerceAtLeast(0)
        val totals = computeTotals(
            items = items,
            discount = discount,
            paidAmount = paid,
            surchargeBasisPoints = state.surchargeBasisPoints ?: 0,
            extraFee = extraFee,
            vatEnabled = state.vatEnabled,
            vatBasisPoints = state.vatBasisPoints ?: DEFAULT_VAT_BASIS_POINTS,
            extraCharges = previewExtraCharges,
        )
        val selectedCustomer = customerOptions.value
            .firstOrNull { it.id == state.customerId }
        return Invoice(
            id = state.invoiceId,
            number = state.number.ifBlank { "—" },
            type = state.type,
            status = deriveStatus(state.statusChoice, totals.total, paid),
            issuedAt = state.issuedAtMillis,
            dueAt = state.dueAtMillis,
            customerId = state.customerId,
            customerName = state.customerName.ifBlank { null },
            customerLabel = selectedCustomer?.label,
            discount = discount,
            subtotal = totals.subtotal,
            total = totals.total,
            paidAmount = paid,
            notes = state.notes.ifBlank { null },
            items = items,
            surchargeBasisPoints = state.surchargeBasisPoints ?: 0,
            surchargeAmount = totals.surchargeAmount,
            deliveryStatus = state.deliveryStatus,
            extraFee = extraFee,
            extraFeeLabel = state.extraFeeLabel.ifBlank { null },
            extraCharges = previewExtraCharges,
            vatEnabled = state.vatEnabled,
            vatBasisPoints = state.vatBasisPoints ?: DEFAULT_VAT_BASIS_POINTS,
            vatAmount = totals.vatAmount,
            printNotes = state.printNotes.ifBlank { null },
        )
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving || state.notFound || state.isLoading) return

        val errors = mutableMapOf<String, String>()
        val issuedAt = state.issuedAtMillis
        val dueAt = state.dueAtMillis

        fun money(field: String, label: String, raw: String): Long =
            try {
                val value = parseMoneyInput(raw, state.currencyUnit) ?: 0
                if (value < 0) errors[field] = "$label نمی‌تواند منفی باشد."
                value
            } catch (e: NumberFormatException) {
                errors[field] = "$label باید عدد صحیح ${state.currencyUnit.label} باشد."
                0
            }

        val items = mutableListOf<InvoiceItem>(); val itemFormIndices = mutableListOf<Int>()
        state.rows.forEachIndexed { index, row ->
            if (row.description.isBlank() &&
                row.quantity.isBlank() && row.unitPrice.isBlank() &&
                row.unitDiscountText.isBlank() &&
                row.purchaseUnitPrice.isBlank()
            ) {
                return@forEachIndexed // ردیف خالی نادیده گرفته می‌شود
            }
            val quantity = try {
                parseOptionalLong(row.quantity)
            } catch (e: NumberFormatException) {
                null
            }
            val unitPrice = try {
                parseMoneyInput(row.unitPrice, state.currencyUnit)
            } catch (e: NumberFormatException) {
                null
            }
            val purchaseUnitPrice: Long? =
                if (row.purchaseUnitPrice.isBlank()) {
                    null
                } else {
                    try {
                        parseMoneyInput(
                            row.purchaseUnitPrice,
                            state.currencyUnit,
                        )
                    } catch (e: NumberFormatException) {
                        null
                    }
                }
            val purchaseInvalid = row.purchaseUnitPrice.isNotBlank() &&
                (purchaseUnitPrice == null || purchaseUnitPrice < 0)
            val unitDiscountValue: Long? = if (row.unitDiscountText.isBlank()) {
                0L
            } else when (row.unitDiscountMode) {
                UnitDiscountMode.AMOUNT -> try {
                    parseMoneyInput(row.unitDiscountText, state.currencyUnit)
                } catch (e: NumberFormatException) {
                    null
                }
                UnitDiscountMode.PERCENT ->
                    parseSurchargePercentText(row.unitDiscountText)?.toLong()
            }
            when {
                row.description.isBlank() ->
                    errors["item-$index"] = "شرح ردیف ${index + 1} را وارد کن."
                quantity == null || quantity <= 0 || quantity > Int.MAX_VALUE ->
                    errors["item-$index"] =
                        "تعداد ردیف ${index + 1} باید عدد صحیح بزرگ‌تر از صفر باشد."
                unitPrice == null || unitPrice < 0 ->
                    errors["item-$index"] =
                        "قیمت واحد ردیف ${index + 1} باید عدد صحیح ${state.currencyUnit.label} و نامنفی باشد."
                purchaseInvalid ->
                    errors["item-$index"] =
                        "قیمت خرید ردیف ${index + 1} باید عدد صحیح " +
                            "${state.currencyUnit.label} و نامنفی باشد، " +
                            "یا خالی بماند."
                unitDiscountValue == null ->
                    errors["item-$index"] = when (row.unitDiscountMode) {
                        UnitDiscountMode.AMOUNT ->
                            "تخفیف واحد ردیف ${index + 1} باید عدد صحیح ${state.currencyUnit.label} باشد."
                        UnitDiscountMode.PERCENT ->
                            "درصد تخفیف واحد ردیف ${index + 1} باید عدد باشد؛ مثل ۱۰"
                    }
                (unitDiscountValue ?: 0) < 0 -> errors["item-$index"] = "تخفیف واحد ردیف ${index + 1} نمی‌تواند منفی باشد."
                row.unitDiscountMode == UnitDiscountMode.AMOUNT && (unitDiscountValue ?: 0) > (unitPrice ?: 0) -> errors["item-$index"] = "تخفیف واحد ردیف ${index + 1} نمی‌تواند از قیمت واحد بیشتر باشد."
                row.unitDiscountMode == UnitDiscountMode.PERCENT && (unitDiscountValue ?: 0) > 10_000 -> errors["item-$index"] = "درصد تخفیف واحد ردیف ${index + 1} نمی‌تواند از ۱۰۰ بیشتر باشد."
                else -> items += InvoiceItem(
                    templateId = row.templateId,
                    description = row.description,
                    quantity = quantity.toInt(),
                    unitPrice = unitPrice,
                    unit = row.unit.trim().ifBlank { "عدد" },
                    unitDiscountMode = row.unitDiscountMode,
                    unitDiscountValue = unitDiscountValue,
                    purchaseUnitPrice = purchaseUnitPrice,
                ).also { itemFormIndices += index }
            }
        }

        if (isDueDayBeforeIssuedDay(dueAt, issuedAt) && !isUnchangedLegacyDueDate(dueAt, issuedAt, existing)) {
            errors["dueAt"] = "سررسید نمی‌تواند قبل از تاریخ صدور باشد."
        }

        val surchargeBasisPoints = state.surchargeBasisPoints
        when {
            surchargeBasisPoints == null -> errors["surcharge"] =
                "درصد اضافه باید عدد باشد؛ مثل ۷٫۵"
            surchargeBasisPoints < 0 -> errors["surcharge"] =
                "درصد اضافه نمی‌تواند منفی باشد."
            surchargeBasisPoints > MAX_SURCHARGE_BASIS_POINTS ->
                errors["surcharge"] =
                    "درصد اضافه بیش از حد بزرگ است (حداکثر ۱۰۰۰ درصد)."
        }

        val vatBasisPoints = state.vatBasisPoints
        when {
            vatBasisPoints == null -> errors["vat"] =
                "درصد مالیات باید عدد باشد؛ مثل ۱۰"
            vatBasisPoints < 0 -> errors["vat"] =
                "درصد مالیات نمی‌تواند منفی باشد."
            vatBasisPoints > MAX_VAT_BASIS_POINTS -> errors["vat"] =
                "درصد مالیات نمی‌تواند از ۱۰۰ درصد بیشتر باشد."
        }

        val extraChargeRows = mutableListOf<InvoiceExtraCharge>(); val extraChargeFormIndices = mutableListOf<Int>()
        state.extraCharges.forEachIndexed { index, row ->
            if (row.title.isBlank() && row.amount.isBlank()) {
                return@forEachIndexed
            }
            val amount = try {
                parseMoneyInput(row.amount, state.currencyUnit)
            } catch (e: NumberFormatException) {
                null
            }
            when {
                row.title.isBlank() -> errors["extraCharge-$index"] =
                    "عنوان هزینه اضافی ${index + 1} را وارد کن."
                amount == null || amount < 0 ->
                    errors["extraCharge-$index"] =
                        "مبلغ هزینه اضافی ${index + 1} باید عدد صحیح " +
                            "${state.currencyUnit.label} و نامنفی باشد."
                else -> extraChargeRows += InvoiceExtraCharge(
                    id = row.id,
                    title = row.title.trim(),
                    amount = amount,
                    sortOrder = extraChargeRows.size,
                ).also { extraChargeFormIndices += index }
            }
        }

        val invoice = Invoice(
            id = state.invoiceId,
            number = normalizeNumberText(state.number),
            type = state.type,
            issuedAt = issuedAt,
            dueAt = dueAt,
            customerId = state.customerId,
            customerName = state.customerName.ifBlank { null },
            discount = money("discount", "تخفیف", state.discount),
            paidAmount = money("paidAmount", "پرداخت‌شده", state.paidAmount),
            notes = state.notes.ifBlank { null },
            printNotes = state.printNotes.ifBlank { null },
            // جمع سازگاری هزینه‌های چندگانه؛ محاسبه از خود ردیف‌هاست.
            extraFee = if (extraChargeRows.isEmpty()) {
                money("extraFee", "هزینه اضافی", state.extraFee)
            } else {
                extraChargeRows.sumOf { it.amount }
            },
            extraFeeLabel = if (extraChargeRows.size == 1) {
                extraChargeRows.first().title
            } else {
                state.extraFeeLabel.ifBlank { null }
            },
            extraCharges = extraChargeRows,
            vatEnabled = state.vatEnabled,
            vatBasisPoints = vatBasisPoints ?: DEFAULT_VAT_BASIS_POINTS,
            surchargeBasisPoints = surchargeBasisPoints ?: 0,
            deliveryStatus = state.deliveryStatus,
            receiptPhotoPath = state.receiptPhotoPath,
            issuedConfirmedAt = existing?.issuedConfirmedAt,
            isSample = existing?.isSample ?: false,
            items = items,
            createdAt = existing?.createdAt ?: 0,
            updatedAt = existing?.updatedAt ?: 0,
        )

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        _uiState.update { it.copy(isSaving = true, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            when (val result = saveInvoice(invoice, state.statusChoice)) {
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
