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
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.deleteWorkshopPhotoFile
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.MAX_SURCHARGE_BASIS_POINTS
import ir.ramin00542.boxmaking.feature.invoices.domain.model.computeTotals
import ir.ramin00542.boxmaking.feature.invoices.domain.model.parseSurchargePercentText
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.GetInvoiceUseCase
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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** یک ردیف فرم فاکتور؛ ورودی‌ها متن‌اند تا رقم فارسی ساده باشد. */
data class InvoiceItemRowState(
    val rowId: Long = nextInvoiceRowId(),
    val templateId: Long? = null,
    val description: String = "",
    val quantity: String = "",
    val unitPrice: String = "",
)

private val invoiceRowIdCounter = java.util.concurrent.atomic.AtomicLong(0)

private fun nextInvoiceRowId(): Long = invoiceRowIdCounter.incrementAndGet()

private fun safeLong(raw: String): Long = try {
    parseOptionalLong(raw) ?: 0
} catch (e: NumberFormatException) {
    0
}

data class InvoiceEditUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val invoiceId: Long = 0,
    val number: String = "",
    val type: InvoiceType = InvoiceType.INVOICE,
    val statusChoice: InvoiceStatus = InvoiceStatus.ISSUED,
    val customerId: Long? = null,
    val customerName: String = "",
    val issuedAtMillis: Long = System.currentTimeMillis(),
    val dueAtMillis: Long? = null,
    val currencyUnit: CurrencyUnit = CurrencyUnit.TOMAN,
    val rows: List<InvoiceItemRowState> = listOf(InvoiceItemRowState()),
    val discount: String = "",
    /** درصد اضافه به متن فارسی/اعشاری، مثل «۷٫۵»؛ خالی یعنی صفر. */
    val surchargePercentText: String = "",
    val deliveryStatus: DeliveryStatus = DeliveryStatus.NOT_SENT,
    /** مسیر فایل خصوصی عکس رسید؛ null یعنی عکس ندارد. */
    val receiptPhotoPath: String? = null,
    val paidAmount: String = "",
    val notes: String = "",
    val fieldErrors: Map<String, String> = emptyMap(),
    val notFound: Boolean = false,
    val isDirty: Boolean = false,
) {
    val isNew: Boolean get() = invoiceId == 0L

    /** جمع زنده فرم، مثل نسخه وب. */
    val subtotal: Long
        get() = rows.fold(0L) { acc, row ->
            val quantity = safeLong(row.quantity)
            val price = safeLong(row.unitPrice)
            val line = if (quantity > 0 && price >= 0) {
                try {
                    Math.multiplyExact(quantity, price)
                } catch (e: ArithmeticException) {
                    Long.MAX_VALUE
                }
            } else {
                0
            }
            try {
                Math.addExact(acc, line)
            } catch (e: ArithmeticException) {
                Long.MAX_VALUE
            }
        }
    /** درصد اضافه خوانده‌شده؛ متن خالی صفر و متن نامعتبر null است. */
    val surchargeBasisPoints: Int?
        get() = if (surchargePercentText.isBlank()) {
            0
        } else {
            parseSurchargePercentText(surchargePercentText)
        }

    // ترتیب محاسبه همان دامنه است: جمع ردیف‌ها، درصد اضافه روی آن، بعد
    // تخفیف. ورودی‌های فرم با واحد نمایشی‌اند و درصد روی همان واحد هم
    // همان مبلغ نمایشی را می‌دهد.
    private val liveTotals
        get() = computeTotals(
            items = if (subtotal > 0) {
                listOf(
                    InvoiceItem(
                        description = "",
                        quantity = 1,
                        unitPrice = subtotal,
                    ),
                )
            } else {
                emptyList()
            },
            discount = safeLong(discount).coerceAtLeast(0),
            paidAmount = safeLong(paidAmount).coerceAtLeast(0),
            surchargeBasisPoints = surchargeBasisPoints ?: 0,
        )

    /** مبلغ درصد اضافه با واحد نمایشی فرم، برای نمایش زنده کنار درصد. */
    val surchargeAmount: Long get() = liveTotals.surchargeAmount
    /** تخفیف با واحد نمایشی فرم، برای نمایش در ترتیب محاسبه. */
    val discountAmount: Long get() = safeLong(discount).coerceAtLeast(0)
    val total: Long get() = liveTotals.total
    val remaining: Long get() = liveTotals.remaining
}

@HiltViewModel
class InvoiceEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val application: Application,
    private val getInvoice: GetInvoiceUseCase,
    private val saveInvoice: SaveInvoiceUseCase,
    private val suggestNextNumber: SuggestNextInvoiceNumberUseCase,
    observeCustomerOptions: ObserveInvoiceCustomerOptionsUseCase,
    observeTemplateOptions: ObserveInvoiceTemplateOptionsUseCase,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val invoiceId: Long = savedStateHandle.get<Long>(ARG_INVOICE_ID) ?: 0L
    private val presetCustomerId: Long =
        savedStateHandle.get<Long>(ARG_CUSTOMER_ID) ?: 0L
    private var existing: Invoice? = null

    /** مسیر عکس‌هایی که در همین نشست فرم کپی شده‌اند؛ برای پاک‌سازی. */
    private val sessionPhotoPaths = mutableSetOf<String>()

    private val _uiState = MutableStateFlow(
        InvoiceEditUiState(
            invoiceId = invoiceId,
            customerId = presetCustomerId.takeIf { it != 0L },
            isLoading = invoiceId != 0L,
            currencyUnit = settingsRepository.settings.value.currencyUnit,
        ),
    )
    val uiState: StateFlow<InvoiceEditUiState> = _uiState.asStateFlow()

    private var initialState: InvoiceEditUiState? =
        if (invoiceId == 0L) _uiState.value else null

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
                                )
                            }.ifEmpty { listOf(InvoiceItemRowState()) },
                            discount = invoice.discount.takeIf { it != 0L }
                                ?.toMoneyInputText(state.currencyUnit).orEmpty(),
                            paidAmount = invoice.paidAmount.takeIf { it != 0L }
                                ?.toMoneyInputText(state.currencyUnit).orEmpty(),
                            notes = invoice.notes.orEmpty(),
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
            }
        }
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

        val items = mutableListOf<InvoiceItem>()
        state.rows.forEachIndexed { index, row ->
            if (row.description.isBlank() &&
                row.quantity.isBlank() && row.unitPrice.isBlank()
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
            when {
                row.description.isBlank() ->
                    errors["item-$index"] = "شرح ردیف ${index + 1} را وارد کن."
                quantity == null || quantity <= 0 || quantity > Int.MAX_VALUE ->
                    errors["item-$index"] =
                        "تعداد ردیف ${index + 1} باید عدد صحیح بزرگ‌تر از صفر باشد."
                unitPrice == null || unitPrice < 0 ->
                    errors["item-$index"] =
                        "قیمت واحد ردیف ${index + 1} باید عدد صحیح ${state.currencyUnit.label} و نامنفی باشد."
                else -> items += InvoiceItem(
                    templateId = row.templateId,
                    description = row.description,
                    quantity = quantity.toInt(),
                    unitPrice = unitPrice,
                )
            }
        }

        if (dueAt != null && dueAt < issuedAt) {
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
                    _uiState.update { it.copy(isSaving = false, isSaved = true) }
                }
                is SaveInvoiceResult.Invalid ->
                    _uiState.update {
                        it.copy(isSaving = false, fieldErrors = result.fieldErrors)
                    }
            }
        }
    }

    /**
     * انصراف از فرم: عکس تازه کپی‌شده‌ای که ذخیره نشده پاک می‌شود و عکس
     * قبلی سند سر جایش می‌ماند.
     */
    fun onDiscardForm() {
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
    }
}

/** جابه‌جایی یک ردیف در فهرست فرم؛ شاخص نامعتبر فهرست را دست نمی‌زند. */
fun moveInvoiceRow(
    rows: List<InvoiceItemRowState>,
    fromIndex: Int,
    toIndex: Int,
): List<InvoiceItemRowState> {
    if (fromIndex !in rows.indices || toIndex !in rows.indices ||
        fromIndex == toIndex
    ) {
        return rows
    }
    val reordered = rows.toMutableList()
    val row = reordered.removeAt(fromIndex)
    reordered.add(toIndex, row)
    return reordered
}

/**
 * درصد اضافه ذخیره‌شده (یک‌صدم درصد) به متن فارسی فرم؛ 750 یعنی «۷٫۵» و
 * صفر یعنی متن خالی تا فیلد تمیز بماند.
 */
fun surchargeBasisPointsToText(basisPoints: Int): String {
    if (basisPoints == 0) return ""
    val sign = if (basisPoints < 0) "-" else ""
    val absolute = kotlin.math.abs(basisPoints.toLong())
    val whole = absolute / 100
    val fraction = absolute % 100
    val latin = if (fraction == 0L) {
        "$sign$whole"
    } else {
        val fractionText = fraction.toString().padStart(2, '0').trimEnd('0')
        "$sign$whole.$fractionText"
    }
    return latin.toPersianDigits().replace('.', '٫')
}
