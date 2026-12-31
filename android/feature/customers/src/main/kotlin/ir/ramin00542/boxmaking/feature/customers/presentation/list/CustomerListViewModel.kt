package ir.ramin00542.boxmaking.feature.customers.presentation.list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerListItem
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.ObserveCustomersUseCase
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class CustomerListUiState(
    val isLoading: Boolean = true,
    val customers: List<CustomerListItem> = emptyList(),
    /** کل داده بدون جستجو؛ مبنای دکمه + شناور است، نه نتیجه فیلتر. */
    val hasAnyData: Boolean = false,
    /** خطای خواندن مشتری‌ها برای نمایش به کاربر. */
    val actionError: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CustomerListViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    observeCustomers: ObserveCustomersUseCase,
) : ViewModel() {

    // جستجو در SavedStateHandle می‌ماند تا مرگ پروسه آن را پاک نکند.
    val searchQuery: StateFlow<String> =
        savedStateHandle.getStateFlow(KEY_SEARCH_QUERY, "")

    val uiState: StateFlow<CustomerListUiState> = combine(
        searchQuery.flatMapLatest { query -> observeCustomers(query) },
        observeCustomers(""),
    ) { customers, all ->
        CustomerListUiState(
            isLoading = false,
            customers = customers,
            hasAnyData = all.isNotEmpty(),
        )
    }.catch {
        emit(
            CustomerListUiState(
                isLoading = false,
                actionError = "خواندن مشتری‌ها انجام نشد؛ برنامه را دوباره باز کن.",
            ),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CustomerListUiState(),
    )

    fun onSearchQueryChange(query: String) {
        savedStateHandle[KEY_SEARCH_QUERY] = query
    }

    companion object {
        const val KEY_SEARCH_QUERY = "customerList.searchQuery"
    }
}
