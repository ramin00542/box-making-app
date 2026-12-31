package ir.ramin00542.boxmaking.feature.finance.presentation.edit

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.core.common.checkMoneyInput
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.designsystem.component.deleteWorkshopPhotoFile
import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.BLADE_CATEGORY_NAME
import ir.ramin00542.boxmaking.feature.finance.domain.model.BLADE_CATEGORY_OTHER
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpensePaymentType
import ir.ramin00542.boxmaking.feature.finance.domain.model.buildBladeCategoryDetail
import ir.ramin00542.boxmaking.feature.finance.domain.model.normalizeExpenseCategoryName
import ir.ramin00542.boxmaking.feature.finance.domain.model.parseBladeCategoryDetail
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceData
import ir.ramin00542.boxmaking.feature.finance.domain.usecase.GetExpenseUseCase
import ir.ramin00542.boxmaking.feature.finance.domain.usecase.ObserveFinanceDataUseCase
import ir.ramin00542.boxmaking.feature.finance.domain.usecase.SaveExpenseResult
import ir.ramin00542.boxmaking.feature.finance.domain.usecase.SaveExpenseUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExpenseEditUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val expenseId: Long = 0,
    val title: String = "",
    val amountText: String = "",
    val categoryName: String = "مقوا و ورق",
    val newCategoryText: String = "",
    /** تیک‌های دسته تیغ و قالب و زینک و متن گزینه سایر آن. */
    val bladeSelected: Set<String> = emptySet(),
    val bladeOtherText: String = "",
    val expenseAtMillis: Long? = null,
    val paymentType: ExpensePaymentType = ExpensePaymentType.CASH,
    val checkNumber: String = "",
    val checkDueAtMillis: Long? = null,
    val customerId: Long? = null,
    val customerName: String? = null,
    val templateId: Long? = null,
    val templateName: String? = null,
    val invoiceId: Long? = null,
    val invoiceNumber: String? = null,
    val receiptPhotoPath: String? = null,
    val notes: String = "",
    val isRecurring: Boolean = false,
    /** نمونه ساخته‌شده از خرج تکرارشونده است؛ شماره چک تازه‌اش اختیاری است. */
    val isRecurringInstance: Boolean = false,
    val recurringDayText: String = "",
    val currencyUnit: CurrencyUnit = CurrencyUnit.TOMAN,
    val data: FinanceData = FinanceData(),
    val fieldErrors: Map<String, String> = emptyMap(),
    val notFound: Boolean = false,
    val isDirty: Boolean = false,
) {
    val isNew: Boolean get() = expenseId == 0L
}

@HiltViewModel
class ExpenseEditViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    observeData: ObserveFinanceDataUseCase,
    private val getExpense: GetExpenseUseCase,
    private val saveExpense: SaveExpenseUseCase,
    private val settingsRepository: SettingsRepository,
    private val application: Application,
) : ViewModel() {

    private val expenseId: Long =
        savedStateHandle.get<Long>(ARG_EXPENSE_ID) ?: 0L
    private var existing: Expense? = null

    /** پیش‌نویس فرم از SavedStateHandle تا مرگ پروسه فرم را از دست ندهد. */
    private val restoredDraftText: String? =
        savedStateHandle.get<String>(KEY_DRAFT)
    private val photoPathsSeen = mutableSetOf<String>()

    private val local = MutableStateFlow(
        ExpenseEditUiState(
            isLoading = expenseId != 0L,
            expenseId = expenseId,
            expenseAtMillis = FinanceCalculator.startOfDayMillis(
                System.currentTimeMillis(),
            ),
            recurringDayText = FinanceCalculator.millisToJalali(
                System.currentTimeMillis(),
            ).day.toString(),
            currencyUnit = settingsRepository.settings.value.currencyUnit,
        ),
    )
    private var initialState: ExpenseEditUiState? =
        if (expenseId == 0L) local.value else null

    val uiState: StateFlow<ExpenseEditUiState> = combine(
        observeData(),
        local,
    ) { data, state ->
        state.copy(data = data)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = local.value,
    )

    init {
        if (expenseId == 0L) {
            applyRestoredDraft()
        }
        if (expenseId != 0L) {
            viewModelScope.launch {
                val expense = getExpense(expenseId)
                existing = expense
                expense?.receiptPhotoPath?.let { photoPathsSeen += it }
                local.update { state ->
                    if (expense == null) {
                        state.copy(isLoading = false, notFound = true)
                    } else {
                        state.copy(
                            isLoading = false,
                            title = expense.title,
                            amountText = expense.amount.toMoneyInputText(
                                state.currencyUnit,
                            ),
                            categoryName = expense.categoryName,
                            bladeSelected =
                                parseBladeCategoryDetail(
                                    expense.categoryDetail,
                                ).first,
                            bladeOtherText =
                                parseBladeCategoryDetail(
                                    expense.categoryDetail,
                                ).second,
                            expenseAtMillis = expense.expenseAt,
                            paymentType = expense.paymentType,
                            checkNumber = expense.checkNumber.orEmpty(),
                            checkDueAtMillis = expense.checkDueAt,
                            customerId = expense.customerId,
                            customerName = expense.customerName,
                            templateId = expense.templateId,
                            templateName = expense.templateName,
                            invoiceId = expense.invoiceId,
                            invoiceNumber = expense.invoiceNumber,
                            receiptPhotoPath = expense.receiptPhotoPath,
                            notes = expense.notes.orEmpty(),
                            isRecurring = expense.isRecurring,
                            isRecurringInstance =
                                expense.recurringSourceId != null &&
                                    !expense.isRecurring,
                            recurringDayText =
                                expense.recurringDay?.toString().orEmpty(),
                        )
                    }
                }
                initialState = local.value
                if (expense != null) applyRestoredDraft()
            }
        }
    }

    /** پیش‌نویس برگشته از مرگ پروسه روی فرم می‌نشیند و تغییرش هشدار دارد. */
    private fun applyRestoredDraft() {
        val text = restoredDraftText ?: return
        val draft = decodeExpenseDraft(text, local.value) ?: return
        val initial = initialState
        local.value = draft.copy(
            isLoading = false,
            isSaving = false,
            isSaved = false,
            fieldErrors = emptyMap(),
            isDirty = initial == null ||
                draft.normalized() != initial.normalized(),
        )
        draft.receiptPhotoPath?.let { photoPathsSeen += it }
    }

    private fun persistDraft() {
        savedStateHandle[KEY_DRAFT] = encodeExpenseDraft(local.value)
    }

    private fun clearDraft() {
        savedStateHandle.remove<String>(KEY_DRAFT)
    }

    /** انصراف از فرم: پیش‌نویس پاک می‌شود تا برگشت بعدی فرم تازه بیاید. */
    fun onDiscardForm() {
        clearDraft()
    }

    fun update(transform: (ExpenseEditUiState) -> ExpenseEditUiState) {
        local.update { state ->
            val next = transform(state).copy(fieldErrors = emptyMap())
            next.receiptPhotoPath?.let { photoPathsSeen += it }
            val initial = initialState
            next.copy(
                isDirty = initial != null &&
                    next.normalized() != initial.normalized(),
            )
        }
        persistDraft()
    }

    private fun ExpenseEditUiState.normalized(): ExpenseEditUiState = copy(
        isLoading = false,
        isSaving = false,
        isSaved = false,
        data = FinanceData(),
        fieldErrors = emptyMap(),
        notFound = false,
        isDirty = false,
    )

    fun save() {
        val state = local.value
        if (state.isSaving || state.notFound || state.isLoading) return
        val amountCheck = checkMoneyInput(
            raw = state.amountText,
            unit = state.currencyUnit,
            emptyMessage = "مبلغ خرج را وارد کن.",
        )
        val amount = amountCheck.amountToman
        if (amount == null) {
            local.update {
                it.copy(
                    fieldErrors = mapOf(
                        "amount" to (amountCheck.error
                            ?: "مبلغ خرج معتبر نیست."),
                    ),
                )
            }
            return
        }
        val category = normalizeExpenseCategoryName(
            state.newCategoryText.trim().ifBlank { state.categoryName },
        )
        val categoryDetail = if (category == BLADE_CATEGORY_NAME) {
            buildBladeCategoryDetail(
                selected = state.bladeSelected,
                otherText = state.bladeOtherText,
            )
        } else {
            null
        }
        if (category == BLADE_CATEGORY_NAME &&
            BLADE_CATEGORY_OTHER in state.bladeSelected &&
            state.bladeOtherText.isBlank()
        ) {
            local.update {
                it.copy(
                    fieldErrors = mapOf(
                        "categoryDetail" to
                            "متن گزینه «سایر» دسته تیغ و قالب و زینک را بنویس.",
                    ),
                )
            }
            return
        }
        val recurringDay = state.recurringDayText.trim()
            .let { text ->
                ir.ramin00542.boxmaking.core.common.normalizeNumberText(text)
                    .toIntOrNull()
            }
        val expense = Expense(
            id = state.expenseId,
            title = state.title,
            amount = amount,
            categoryName = category,
            categoryDetail = categoryDetail,
            expenseAt = state.expenseAtMillis ?: 0L,
            paymentType = state.paymentType,
            checkNumber = state.checkNumber.ifBlank { null }
                .takeIf { state.paymentType == ExpensePaymentType.CHECK },
            checkDueAt = state.checkDueAtMillis
                .takeIf { state.paymentType == ExpensePaymentType.CHECK },
            customerId = state.customerId,
            customerName = state.customerName,
            templateId = state.templateId,
            templateName = state.templateName,
            invoiceId = state.invoiceId,
            invoiceNumber = state.invoiceNumber,
            receiptPhotoPath = state.receiptPhotoPath,
            notes = state.notes.ifBlank { null },
            isRecurring = state.isRecurring,
            recurringDay = if (state.isRecurring) recurringDay else null,
            recurringSourceId = existing?.recurringSourceId,
            recurringMonthKey = existing?.recurringMonthKey,
            createdAt = existing?.createdAt ?: 0L,
            updatedAt = existing?.updatedAt ?: 0L,
        )
        local.update { it.copy(isSaving = true, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            when (val result = saveExpense(expense)) {
                is SaveExpenseResult.Success -> {
                    // عکس‌های جایگزین‌شده فرم بعد از ذخیره موفق پاک می‌شوند؛
                    // انصراف از فرم عکس ذخیره‌شده قبلی را از بین نمی‌برد.
                    val kept = expense.receiptPhotoPath
                    photoPathsSeen
                        .filter { it != kept }
                        .forEach { deleteWorkshopPhotoFile(application, it) }
                    clearDraft()
                    local.update { it.copy(isSaving = false, isSaved = true) }
                }
                is SaveExpenseResult.Invalid ->
                    local.update {
                        it.copy(isSaving = false, fieldErrors = result.fieldErrors)
                    }
            }
        }
    }

    companion object {
        const val ARG_EXPENSE_ID = "expenseId"
        private const val KEY_DRAFT = "expense_edit_draft"
    }
}

/**
 * کدگذاری پیش‌نویس فرم خرج برای SavedStateHandle؛ فیلدها با طولشان
 * پشت سر هم می‌آیند تا هر متنی سالم برگردد. داده مالی و واحد پول و
 * شناسه خرج از وضعیت پایه می‌آید.
 */
fun encodeExpenseDraft(state: ExpenseEditUiState): String {
    val fields = listOf(
        state.title,
        state.amountText,
        state.categoryName,
        state.newCategoryText,
        state.bladeSelected.joinToString("\u0001"),
        state.bladeOtherText,
        state.expenseAtMillis?.toString().orEmpty(),
        state.paymentType.name,
        state.checkNumber,
        state.checkDueAtMillis?.toString().orEmpty(),
        state.customerId?.toString().orEmpty(),
        state.customerName.orEmpty(),
        state.templateId?.toString().orEmpty(),
        state.templateName.orEmpty(),
        state.invoiceId?.toString().orEmpty(),
        state.invoiceNumber.orEmpty(),
        state.receiptPhotoPath.orEmpty(),
        state.notes,
        state.isRecurring.toString(),
        state.recurringDayText,
        state.isRecurringInstance.toString(),
    )
    return fields.joinToString("") { "${it.length}:${it}" }
}

/** خواندن پیش‌نویس فرم خرج؛ متن خراب یا ناقص null است. */
fun decodeExpenseDraft(
    text: String,
    base: ExpenseEditUiState,
): ExpenseEditUiState? {
    val fields = mutableListOf<String>()
    var index = 0
    while (index < text.length) {
        val colon = text.indexOf(':', index)
        if (colon < 0) return null
        val length = text.substring(index, colon).toIntOrNull() ?: return null
        val start = colon + 1
        if (length < 0 || start + length > text.length) return null
        fields += text.substring(start, start + length)
        index = start + length
    }
    if (fields.size != 21) return null
    val paymentIndex = ExpensePaymentType.entries
        .indexOfFirst { it.name == fields[7] }
    if (paymentIndex < 0) return null
    return base.copy(
        title = fields[0],
        amountText = fields[1],
        categoryName = fields[2],
        newCategoryText = fields[3],
        bladeSelected = fields[4].split("\u0001")
            .filter { it.isNotBlank() }.toSet(),
        bladeOtherText = fields[5],
        expenseAtMillis = fields[6].toLongOrNull(),
        paymentType = ExpensePaymentType.entries[paymentIndex],
        checkNumber = fields[8],
        checkDueAtMillis = fields[9].toLongOrNull(),
        customerId = fields[10].toLongOrNull(),
        customerName = fields[11].ifBlank { null },
        templateId = fields[12].toLongOrNull(),
        templateName = fields[13].ifBlank { null },
        invoiceId = fields[14].toLongOrNull(),
        invoiceNumber = fields[15].ifBlank { null },
        receiptPhotoPath = fields[16].ifBlank { null },
        notes = fields[17],
        isRecurring = fields[18].toBooleanStrictOrNull() ?: base.isRecurring,
        recurringDayText = fields[19],
        isRecurringInstance = fields[20].toBooleanStrictOrNull()
            ?: base.isRecurringInstance,
    )
}
