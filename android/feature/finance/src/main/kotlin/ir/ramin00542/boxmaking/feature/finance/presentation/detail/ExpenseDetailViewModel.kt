package ir.ramin00542.boxmaking.feature.finance.presentation.detail

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.core.designsystem.component.deleteWorkshopPhotoFile
import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.usecase.DeleteExpenseUseCase
import ir.ramin00542.boxmaking.feature.finance.domain.usecase.ObserveExpenseUseCase
import ir.ramin00542.boxmaking.feature.finance.domain.usecase.SetExpenseReceiptPhotoUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExpenseDetailUiState(
    val isLoading: Boolean = true,
    val expense: Expense? = null,
    val isDeleted: Boolean = false,
    val isBusy: Boolean = false,
    val actionError: String? = null,
)

@HiltViewModel
class ExpenseDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeExpense: ObserveExpenseUseCase,
    private val deleteExpense: DeleteExpenseUseCase,
    private val setReceiptPhoto: SetExpenseReceiptPhotoUseCase,
    private val application: Application,
) : ViewModel() {

    val expenseId: Long = savedStateHandle.get<Long>(ARG_EXPENSE_ID) ?: 0L
    private val local = MutableStateFlow(ExpenseDetailUiState(isLoading = false))

    val uiState: StateFlow<ExpenseDetailUiState> = combine(
        observeExpense(expenseId),
        local,
    ) { expense, localState ->
        localState.copy(isLoading = false, expense = expense)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExpenseDetailUiState(),
    )

    fun onReceiptPhotoPathChange(path: String?) {
        val expense = uiState.value.expense ?: return
        if (local.value.isBusy) return
        val previousPath = expense.receiptPhotoPath
        local.update { it.copy(isBusy = true, actionError = null) }
        viewModelScope.launch {
            try {
                if (setReceiptPhoto(expense.id, path) &&
                    previousPath != path
                ) {
                    deleteWorkshopPhotoFile(application, previousPath)
                } else if (path != previousPath) {
                    local.update {
                        it.copy(actionError = "ذخیره عکس رسید انجام نشد؛ دوباره تلاش کن.")
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                local.update {
                    it.copy(actionError = "ذخیره عکس رسید انجام نشد؛ دوباره تلاش کن.")
                }
            } finally {
                local.update { it.copy(isBusy = false) }
            }
        }
    }

    fun onDelete() {
        val expense = uiState.value.expense ?: return
        if (local.value.isBusy) return
        local.update { it.copy(isBusy = true, actionError = null) }
        viewModelScope.launch {
            try {
                deleteExpense(expense)
                deleteWorkshopPhotoFile(application, expense.receiptPhotoPath)
                local.update { it.copy(isBusy = false, isDeleted = true) }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                local.update {
                    it.copy(
                        isBusy = false,
                        actionError = "حذف خرج انجام نشد؛ خرج سر جایش ماند.",
                    )
                }
            }
        }
    }

    companion object {
        const val ARG_EXPENSE_ID = "expenseId"
    }
}
