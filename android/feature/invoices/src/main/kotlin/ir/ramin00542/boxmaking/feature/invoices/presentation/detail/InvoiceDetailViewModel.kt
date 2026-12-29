package ir.ramin00542.boxmaking.feature.invoices.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.core.common.parseMoneyInput
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.DeleteInvoiceUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.MarkInvoicePaidUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveInvoiceUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.RecordPaymentResult
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.RecordPaymentUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SetInvoiceStatusUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InvoiceDetailUiState(
    val isLoading: Boolean = true,
    val invoice: Invoice? = null,
    val paymentText: String = "",
    val paymentError: String? = null,
    val paymentDone: Boolean = false,
    val isDeleted: Boolean = false,
    val isBusy: Boolean = false,
)

@HiltViewModel
class InvoiceDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeInvoice: ObserveInvoiceUseCase,
    private val recordPayment: RecordPaymentUseCase,
    private val markPaid: MarkInvoicePaidUseCase,
    private val setStatus: SetInvoiceStatusUseCase,
    private val deleteInvoice: DeleteInvoiceUseCase,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val invoiceId: Long = savedStateHandle.get<Long>(ARG_INVOICE_ID) ?: 0L

    private val local = MutableStateFlow(InvoiceDetailUiState(isLoading = false))

    val uiState: StateFlow<InvoiceDetailUiState> = combine(
        observeInvoice(invoiceId),
        local,
    ) { invoice, localState ->
        localState.copy(isLoading = false, invoice = invoice)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InvoiceDetailUiState(),
    )

    fun onPaymentTextChange(text: String) {
        local.update { it.copy(paymentText = text, paymentError = null, paymentDone = false) }
    }

    fun onRecordPayment() {
        if (local.value.isBusy) return
        val invoice = uiState.value.invoice ?: return
        val amount = try {
            parseMoneyInput(
                local.value.paymentText,
                settingsRepository.settings.value.currencyUnit,
            )
        } catch (e: NumberFormatException) {
            null
        }
        local.update { it.copy(isBusy = true) }
        viewModelScope.launch {
            try {
                when (val result = recordPayment(invoice, amount)) {
                    is RecordPaymentResult.Success -> local.update {
                        it.copy(paymentText = "", paymentError = null, paymentDone = true)
                    }
                    is RecordPaymentResult.Invalid -> local.update {
                        it.copy(paymentError = result.message, paymentDone = false)
                    }
                }
            } finally {
                local.update { it.copy(isBusy = false) }
            }
        }
    }

    fun onMarkPaid() {
        if (local.value.isBusy) return
        local.update { it.copy(isBusy = true, paymentDone = true) }
        viewModelScope.launch {
            try {
                markPaid(invoiceId)
            } finally {
                local.update { it.copy(isBusy = false) }
            }
        }
    }

    fun onSetStatus(choice: InvoiceStatus) {
        if (local.value.isBusy) return
        local.update { it.copy(isBusy = true) }
        viewModelScope.launch {
            try {
                setStatus(invoiceId, choice)
            } finally {
                local.update { it.copy(isBusy = false) }
            }
        }
    }

    fun onDelete() {
        if (local.value.isBusy) return
        val invoice = uiState.value.invoice ?: return
        local.update { it.copy(isBusy = true) }
        viewModelScope.launch {
            try {
                deleteInvoice(invoice)
                local.update { it.copy(isDeleted = true) }
            } finally {
                local.update { it.copy(isBusy = false) }
            }
        }
    }

    companion object {
        const val ARG_INVOICE_ID = "invoiceId"
    }
}
