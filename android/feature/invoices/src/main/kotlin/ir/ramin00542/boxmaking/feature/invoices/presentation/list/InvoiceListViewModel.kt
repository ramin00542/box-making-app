package ir.ramin00542.boxmaking.feature.invoices.presentation.list

import androidx.lifecycle.SavedStateHandle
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
    private val savedStateHandle: SavedStateHandle,
    observeInvoices: ObserveInvoicesUseCase,
    observeOpenRemaining: ObserveOpenRemainingUseCase,
) : ViewModel() {

    // جستجو و فیلترها در SavedStateHandle می‌مانند تا مرگ پروسه در
    // پس‌زمینه آن‌ها را بی‌صدا پاک نکند.
    private val restoredQuery: String =
        savedStateHandle.get<String>(KEY_QUERY).orEmpty()
    private val restoredStatus: InvoiceStatus? = InvoiceStatus.entries
        .firstOrNull { it.name == savedStateHandle.get<String>(KEY_STATUS) }
    private val restoredType: InvoiceType? = InvoiceType.entries
        .firstOrNull { it.name == savedStateHandle.get<String>(KEY_TYPE) }
    private val restoredDelivery: DeliveryStatus? = DeliveryStatus.entries
        .firstOrNull { it.name == savedStateHandle.get<String>(KEY_DELIVERY) }
    private val restoredQuick: InvoiceQuickFilter = InvoiceQuickFilter.entries
        .firstOrNull { it.name == savedStateHandle.get<String>(KEY_QUICK) }
        ?: InvoiceQuickFilter.ALL

    private val filter = MutableStateFlow(
        InvoiceFilter(
            query = restoredQuery,
            status = restoredStatus,
            type = restoredType,
            deliveryStatus = restoredDelivery,
            quickFilter = restoredQuick,
        ),
    )

    private val _searchQuery = MutableStateFlow(restoredQuery)
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusFilter = MutableStateFlow(restoredStatus)
    val statusFilter: StateFlow<InvoiceStatus?> = _statusFilter.asStateFlow()

    private val _typeFilter = MutableStateFlow(restoredType)
    val typeFilter: StateFlow<InvoiceType?> = _typeFilter.asStateFlow()

    private val _deliveryFilter = MutableStateFlow(restoredDelivery)
    val deliveryFilter: StateFlow<DeliveryStatus?> = _deliveryFilter.asStateFlow()

    private val _quickFilter = MutableStateFlow(restoredQuick)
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
        savedStateHandle[KEY_QUERY] = query
        _searchQuery.value = query
        filter.value = filter.value.copy(query = query)
    }

    fun onStatusFilterChange(status: InvoiceStatus?) {
        savedStateHandle[KEY_STATUS] = status?.name
        _statusFilter.value = status
        filter.value = filter.value.copy(status = status)
    }

    fun onTypeFilterChange(type: InvoiceType?) {
        savedStateHandle[KEY_TYPE] = type?.name
        _typeFilter.value = type
        filter.value = filter.value.copy(type = type)
    }

    fun onDeliveryFilterChange(deliveryStatus: DeliveryStatus?) {
        savedStateHandle[KEY_DELIVERY] = deliveryStatus?.name
        _deliveryFilter.value = deliveryStatus
        filter.value = filter.value.copy(deliveryStatus = deliveryStatus)
    }

    fun onQuickFilterChange(quickFilter: InvoiceQuickFilter) {
        savedStateHandle[KEY_QUICK] = quickFilter.name
        _quickFilter.value = quickFilter
        filter.value = filter.value.copy(quickFilter = quickFilter)
    }

    private companion object {
        const val KEY_QUERY = "invoice_list_query"
        const val KEY_STATUS = "invoice_list_status"
        const val KEY_TYPE = "invoice_list_type"
        const val KEY_DELIVERY = "invoice_list_delivery"
        const val KEY_QUICK = "invoice_list_quick"
    }
}
