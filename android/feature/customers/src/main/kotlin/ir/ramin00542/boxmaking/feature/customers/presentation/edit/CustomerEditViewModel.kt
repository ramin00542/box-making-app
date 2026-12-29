package ir.ramin00542.boxmaking.feature.customers.presentation.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.feature.customers.domain.model.Customer
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.GetCustomerUseCase
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.SaveCustomerResult
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.SaveCustomerUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CustomerEditUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val customerId: Long = 0,
    val name: String = "",
    val brand: String = "",
    val mobile: String = "",
    val phone: String = "",
    val address: String = "",
    val notes: String = "",
    val fieldErrors: Map<String, String> = emptyMap(),
    val notFound: Boolean = false,
    val isDirty: Boolean = false,
) {
    val isNew: Boolean get() = customerId == 0L
}

@HiltViewModel
class CustomerEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCustomer: GetCustomerUseCase,
    private val saveCustomer: SaveCustomerUseCase,
) : ViewModel() {

    private val customerId: Long = savedStateHandle.get<Long>(ARG_CUSTOMER_ID) ?: 0L
    private var existing: Customer? = null

    private val _uiState = MutableStateFlow(
        CustomerEditUiState(customerId = customerId, isLoading = customerId != 0L),
    )
    private var initialState: CustomerEditUiState? =
        if (customerId == 0L) _uiState.value else null
    val uiState: StateFlow<CustomerEditUiState> = _uiState.asStateFlow()

    init {
        if (customerId != 0L) {
            viewModelScope.launch {
                val customer = getCustomer(customerId)
                existing = customer
                _uiState.update { state ->
                    if (customer == null) {
                        state.copy(isLoading = false, notFound = true)
                    } else {
                        state.copy(
                            isLoading = false,
                            name = customer.name,
                            brand = customer.brand.orEmpty(),
                            mobile = customer.mobile.orEmpty(),
                            phone = customer.phone.orEmpty(),
                            address = customer.address.orEmpty(),
                            notes = customer.notes.orEmpty(),
                        )
                    }
                }
                initialState = _uiState.value
            }
        }
    }

    fun update(transform: (CustomerEditUiState) -> CustomerEditUiState) {
        _uiState.update { state ->
            val next = transform(state).copy(fieldErrors = emptyMap())
            val initial = initialState
            next.copy(
                isDirty = initial != null &&
                    next.normalized() != initial.normalized(),
            )
        }
    }

    private fun CustomerEditUiState.normalized(): CustomerEditUiState = copy(
        isLoading = false,
        isSaving = false,
        isSaved = false,
        fieldErrors = emptyMap(),
        notFound = false,
        isDirty = false,
    )

    fun save() {
        val state = _uiState.value
        if (state.isSaving || state.notFound || state.isLoading) return
        _uiState.update { it.copy(isSaving = true, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            val customer = Customer(
                id = state.customerId,
                name = state.name,
                brand = state.brand.ifBlank { null },
                mobile = state.mobile.ifBlank { null },
                phone = state.phone.ifBlank { null },
                address = state.address.ifBlank { null },
                notes = state.notes.ifBlank { null },
                isSample = existing?.isSample ?: false,
                createdAt = existing?.createdAt ?: 0,
                updatedAt = existing?.updatedAt ?: 0,
            )
            when (val result = saveCustomer(customer)) {
                is SaveCustomerResult.Success ->
                    _uiState.update { it.copy(isSaving = false, isSaved = true) }
                is SaveCustomerResult.Invalid ->
                    _uiState.update {
                        it.copy(isSaving = false, fieldErrors = result.fieldErrors)
                    }
            }
        }
    }

    companion object {
        const val ARG_CUSTOMER_ID = "customerId"
    }
}
