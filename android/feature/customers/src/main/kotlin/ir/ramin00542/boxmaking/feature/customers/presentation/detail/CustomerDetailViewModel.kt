package ir.ramin00542.boxmaking.feature.customers.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.feature.customers.domain.model.Customer
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerInvoices
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerTemplateSummary
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.DeleteCustomerUseCase
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.ObserveCustomerInvoicesUseCase
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.ObserveCustomerTemplatesUseCase
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.ObserveCustomerUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CustomerDetailUiState(
    val isLoading: Boolean = true,
    val customer: Customer? = null,
    val templates: List<CustomerTemplateSummary> = emptyList(),
    val invoices: CustomerInvoices = CustomerInvoices(emptyList(), 0),
    val isDeleted: Boolean = false,
    val isBusy: Boolean = false,
)

@HiltViewModel
class CustomerDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeCustomer: ObserveCustomerUseCase,
    observeTemplates: ObserveCustomerTemplatesUseCase,
    observeInvoices: ObserveCustomerInvoicesUseCase,
    private val deleteCustomer: DeleteCustomerUseCase,
) : ViewModel() {

    val customerId: Long = savedStateHandle.get<Long>(ARG_CUSTOMER_ID) ?: 0L

    private val local = MutableStateFlow(CustomerDetailUiState(isLoading = false))

    val uiState: StateFlow<CustomerDetailUiState> = combine(
        observeCustomer(customerId),
        observeTemplates(customerId),
        observeInvoices(customerId),
        local,
    ) { customer, templates, invoices, localState ->
        localState.copy(
            isLoading = false,
            customer = customer,
            templates = templates,
            invoices = invoices,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CustomerDetailUiState(),
    )

    fun onDelete() {
        if (local.value.isBusy) return
        val customer = uiState.value.customer ?: return
        local.update { it.copy(isBusy = true) }
        viewModelScope.launch {
            try {
                deleteCustomer(customer)
                local.update { it.copy(isDeleted = true) }
            } finally {
                local.update { it.copy(isBusy = false) }
            }
        }
    }

    companion object {
        const val ARG_CUSTOMER_ID = "customerId"
    }
}
