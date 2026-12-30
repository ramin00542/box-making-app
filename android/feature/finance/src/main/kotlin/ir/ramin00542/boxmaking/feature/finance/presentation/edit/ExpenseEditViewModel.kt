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
    savedStateHandle: SavedStateHandle,
    observeData: ObserveFinanceDataUseCase,
    private val getExpense: GetExpenseUseCase,
    private val saveExpense: SaveExpenseUseCase,
    private val settingsRepository: SettingsRepository,
    private val application: Application,
) : ViewModel() {

    private val expenseId: Long =
        savedStateHandle.get<Long>(ARG_EXPENSE_ID) ?: 0L
    private var existing: Expense? = null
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
                            recurringDayText =
                                expense.recurringDay?.toString().orEmpty(),
                        )
                    }
                }
                initialState = local.value
            }
        }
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
    }
}
