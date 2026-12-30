package ir.ramin00542.boxmaking.feature.customers.presentation.list

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerListItem
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.ObserveCustomersUseCase
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import androidx.lifecycle.viewModelScope

data class CustomerListUiState(
    val isLoading: Boolean = true,
    val customers: List<CustomerListItem> = emptyList(),
    /** کل داده بدون جستجو؛ مبنای دکمه + شناور است، نه نتیجه فیلتر. */
    val hasAnyData: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CustomerListViewModel @Inject constructor(
    observeCustomers: ObserveCustomersUseCase,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val uiState: StateFlow<CustomerListUiState> = combine(
        _searchQuery.flatMapLatest { query -> observeCustomers(query) },
        observeCustomers(""),
    ) { customers, all ->
        CustomerListUiState(
            isLoading = false,
            customers = customers,
            hasAnyData = all.isNotEmpty(),
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CustomerListUiState(),
        )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }
}
