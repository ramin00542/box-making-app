package ir.ramin00542.boxmaking.feature.invoices.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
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
    /** کل داده بدون جستجو و فیلتر؛ مبنای دکمه + شناور است. */
    val hasAnyData: Boolean = false,
)

private data class InvoiceFilter(
    val query: String = "",
    val status: InvoiceStatus? = null,
    val type: InvoiceType? = null,
    val deliveryStatus: DeliveryStatus? = null,
    val quickFilter: InvoiceQuickFilter = InvoiceQuickFilter.ALL,
)

/** فیلتر سریع بالای فهرست فاکتورها؛ روی فهرست خوانده‌شده اعمال می‌شود. */
enum class InvoiceQuickFilter(val label: String) {
    ALL("همه"),
    UNPAID("پرداخت نشده"),
    NOT_SENT("ارسال نشده"),
    PROFORMA("پیش‌فاکتور"),
    CANCELLED("لغو شده"),
}

/**
 * آیا سند با فیلتر سریع جور است؟ پرداخت نشده یعنی فاکتور (نه پیش‌فاکتور)
 * صادرشده یا مانده‌دار که هنوز مانده دارد؛ ارسال نشده سند لغوشده را
 * نمی‌آورد چون دیگر ارسال نمی‌شود.
 */
fun Invoice.matchesQuickFilter(quickFilter: InvoiceQuickFilter): Boolean =
    when (quickFilter) {
        InvoiceQuickFilter.ALL -> true
        InvoiceQuickFilter.UNPAID ->
            type == InvoiceType.INVOICE && remaining > 0 &&
                (status == InvoiceStatus.ISSUED || status == InvoiceStatus.PARTIAL)
        InvoiceQuickFilter.NOT_SENT ->
            deliveryStatus == DeliveryStatus.NOT_SENT &&
                status != InvoiceStatus.CANCELLED
        InvoiceQuickFilter.PROFORMA -> type == InvoiceType.PROFORMA
        InvoiceQuickFilter.CANCELLED -> status == InvoiceStatus.CANCELLED
    }

/** اعمال فیلتر سریع روی فهرست خوانده‌شده، بدون تغییر کوئری دیتابیس. */
fun List<InvoiceListItem>.filterByQuickFilter(
    quickFilter: InvoiceQuickFilter,
): List<InvoiceListItem> =
    if (quickFilter == InvoiceQuickFilter.ALL) {
        this
    } else {
        filter { it.invoice.matchesQuickFilter(quickFilter) }
    }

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

    private val _deliveryFilter = MutableStateFlow<DeliveryStatus?>(null)
    val deliveryFilter: StateFlow<DeliveryStatus?> = _deliveryFilter.asStateFlow()

    private val _quickFilter = MutableStateFlow(InvoiceQuickFilter.ALL)
    val quickFilter: StateFlow<InvoiceQuickFilter> = _quickFilter.asStateFlow()

    val uiState: StateFlow<InvoiceListUiState> = combine(
        filter.flatMapLatest { current ->
            observeInvoices(current.query, current.status, current.type)
        },
        observeOpenRemaining(),
        filter,
        observeInvoices("", null, null),
    ) { invoices, openRemaining, current, all ->
        InvoiceListUiState(
            isLoading = false,
            // فیلتر وضعیت ارسال و فیلتر سریع روی همان فهرست خوانده‌شده
            // اعمال می‌شوند و با جستجو و فیلترهای دیگر ترکیب می‌شوند.
            invoices = invoices
                .let { list ->
                    if (current.deliveryStatus == null) {
                        list
                    } else {
                        list.filter {
                            it.invoice.deliveryStatus == current.deliveryStatus
                        }
                    }
                }
                .filterByQuickFilter(current.quickFilter),
            openRemaining = openRemaining,
            hasAnyData = all.isNotEmpty(),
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

    fun onDeliveryFilterChange(deliveryStatus: DeliveryStatus?) {
        _deliveryFilter.value = deliveryStatus
        filter.value = filter.value.copy(deliveryStatus = deliveryStatus)
    }

    fun onQuickFilterChange(quickFilter: InvoiceQuickFilter) {
        _quickFilter.value = quickFilter
        filter.value = filter.value.copy(quickFilter = quickFilter)
    }
}
