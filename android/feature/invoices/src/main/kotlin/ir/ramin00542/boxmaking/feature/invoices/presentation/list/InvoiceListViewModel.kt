package ir.ramin00542.boxmaking.feature.invoices.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveInvoicesUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveOpenRemainingUseCase
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class InvoiceListUiState(
    val isLoading: Boolean = true,
    val invoices: List<InvoiceListItem> = emptyList(),
    val openRemaining: Long = 0,
)

private data class InvoiceFilter(
    val query: String = "",
    val status: InvoiceStatus? = null,
    val type: InvoiceType? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class InvoiceListViewModel @Inject constructor(
    observeInvoices: ObserveInvoicesUseCase,
    observeOpenRemaining: ObserveOpenRemainingUseCase,
) : ViewModel() {

    private val filter = MutableStateFlow(InvoiceFilter())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusFilter = MutableStateFlow<InvoiceStatus?>(null)
    val statusFilter: StateFlow<InvoiceStatus?> = _statusFilter.asStateFlow()

    private val _typeFilter = MutableStateFlow<InvoiceType?>(null)
    val typeFilter: StateFlow<InvoiceType?> = _typeFilter.asStateFlow()

    val uiState: StateFlow<InvoiceListUiState> = combine(
        filter.flatMapLatest { current ->
            observeInvoices(current.query, current.status, current.type)
        },
        observeOpenRemaining(),
    ) { invoices, openRemaining ->
        InvoiceListUiState(
            isLoading = false,
            invoices = invoices,
            openRemaining = openRemaining,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InvoiceListUiState(),
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        filter.value = filter.value.copy(query = query)
    }

    fun onStatusFilterChange(status: InvoiceStatus?) {
        _statusFilter.value = status
        filter.value = filter.value.copy(status = status)
    }

    fun onTypeFilterChange(type: InvoiceType?) {
        _typeFilter.value = type
        filter.value = filter.value.copy(type = type)
    }
}
