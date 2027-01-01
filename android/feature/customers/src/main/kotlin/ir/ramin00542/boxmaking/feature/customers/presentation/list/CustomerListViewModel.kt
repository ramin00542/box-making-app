package ir.ramin00542.boxmaking.feature.customers.presentation.list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.feature.customers.domain.model.Customer
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerListItem
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.DeleteCustomerResult
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.DeleteCustomerUseCase
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.ObserveCustomersUseCase
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.stateIn

data class CustomerListUiState(
    val isLoading: Boolean = true,
    val customers: List<CustomerListItem> = emptyList(),
    /** شمار همه مشتری‌ها بدون جستجو؛ کنار «همه مشتری‌ها» می‌آید. */
    val totalCount: Int = customers.size,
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
    private val deleteCustomer: DeleteCustomerUseCase,
) : ViewModel() {

    // جستجو در SavedStateHandle می‌ماند تا مرگ پروسه آن را پاک نکند.
    val searchQuery: StateFlow<String> =
        savedStateHandle.getStateFlow(KEY_SEARCH_QUERY, "")

    private val localError = MutableStateFlow<String?>(null)
    private val deletingIds = MutableStateFlow<Set<Long>>(emptySet())

    val uiState: StateFlow<CustomerListUiState> = combine(
        searchQuery.flatMapLatest { query -> observeCustomers(query) },
        observeCustomers(""),
        localError,
    ) { customers, all, error ->
        CustomerListUiState(
            isLoading = false,
            customers = customers,
            totalCount = all.size,
            hasAnyData = all.isNotEmpty(),
            actionError = error,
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

    /** حذف مشتری از کارت فهرست؛ قالب و فاکتورش حذف نمی‌شود. */
    fun onDeleteCustomer(customer: Customer) {
        if (customer.id in deletingIds.value) return
        deletingIds.update { it + customer.id }
        localError.value = null
        viewModelScope.launch {
            try {
                when (val result = deleteCustomer(customer)) {
                    is DeleteCustomerResult.Success -> Unit
                    is DeleteCustomerResult.Failure ->
                        localError.value = result.message
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                localError.value =
                    "حذف مشتری انجام نشد؛ مشتری سر جایش ماند."
            } finally {
                deletingIds.update { it - customer.id }
            }
        }
    }

    fun clearActionError() {
        localError.value = null
    }

    fun onSearchQueryChange(query: String) {
        savedStateHandle[KEY_SEARCH_QUERY] = query
    }

    companion object {
        const val KEY_SEARCH_QUERY = "customerList.searchQuery"
    }
}
