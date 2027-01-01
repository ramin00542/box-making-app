package ir.ramin00542.boxmaking.feature.invoices.presentation.list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.core.common.InvoiceListMode
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolder
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolderSelection
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.countWithoutFolder
import ir.ramin00542.boxmaking.feature.invoices.domain.model.filterByFolderSelection
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.CreateInvoiceFolderUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.DeleteInvoiceFolderUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.MoveInvoiceToFolderUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveInvoiceFoldersUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveInvoicesUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.RenameInvoiceFolderUseCase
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
import kotlinx.coroutines.launch

data class InvoiceListUiState(
    val isLoading: Boolean = true,
    val invoices: List<InvoiceListItem> = emptyList(),
    val openRemaining: Long = 0,
    /** کل داده بدون جستجو و فیلتر؛ مبنای دکمه + شناور است. */
    val hasAnyData: Boolean = false,
    /** همه پوشه‌ها با شمار فاکتور هر پوشه. */
    val folders: List<InvoiceFolder> = emptyList(),
    /** نمای پوشه فعلی: همه، بدون پوشه یا یک پوشه مشخص. */
    val folderSelection: InvoiceFolderSelection =
        InvoiceFolderSelection.All,
    /** شمار همه فاکتورها بدون جستجو و فیلتر، برای چیپ «همه فاکتورها». */
    val totalInvoiceCount: Int = 0,
    /** شمار فاکتورهای بدون پوشه، برای چیپ «بدون پوشه». */
    val noFolderInvoiceCount: Int = 0,
    /** کلید «پوشه‌ها / همه کارت‌ها»؛ از تنظیمات ماندگار می‌آید. */
    val listMode: InvoiceListMode = InvoiceListMode.FOLDERS,
    /** مانده باز هر پوشه با همان قاعده مانده کل. */
    val folderRemaining: Map<Long, Long> = emptyMap(),
    /** مانده باز فاکتورهای بدون پوشه. */
    val noFolderRemaining: Long = 0,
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
    observeInvoiceFolders: ObserveInvoiceFoldersUseCase,
    private val createInvoiceFolder: CreateInvoiceFolderUseCase,
    private val renameInvoiceFolder: RenameInvoiceFolderUseCase,
    private val deleteInvoiceFolder: DeleteInvoiceFolderUseCase,
    private val moveInvoiceToFolder: MoveInvoiceToFolderUseCase,
    private val settingsRepository: SettingsRepository,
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

    // نمای پوشه هم در SavedStateHandle می‌ماند تا مرگ پروسه کاربر را
    // بی‌صدا از داخل پوشه بیرون نیندازد.
    private val folderSelection =
        MutableStateFlow(restoredFolderSelection(savedStateHandle))

    val uiState: StateFlow<InvoiceListUiState> = combine(
        filter.flatMapLatest { current ->
            observeInvoices(current.query, current.status, current.type)
        },
        observeOpenRemaining(),
        filter,
        observeInvoices("", null, null),
        combine(
            observeInvoiceFolders(),
            folderSelection,
            settingsRepository.settings,
        ) { folders, sel, settings ->
            Triple(folders, sel, settings.invoiceListMode)
        },
    ) { invoices, openRemaining, current, all, folderState ->
        val (folders, selection, listMode) = folderState
        // پوشه حذف‌شده نمای فهرست را قفل نمی‌کند؛ به همه برمی‌گردد.
        val effectiveSelection = when (selection) {
            is InvoiceFolderSelection.Folder ->
                if (folders.any { it.id == selection.folderId }) {
                    selection
                } else {
                    InvoiceFolderSelection.All
                }
            else -> selection
        }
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
                .filterByQuickFilter(current.quickFilter)
                .filterByFolderSelection(effectiveSelection),
            openRemaining = openRemaining,
            hasAnyData = all.isNotEmpty(),
            folders = folders,
            folderSelection = effectiveSelection,
            totalInvoiceCount = all.size,
            noFolderInvoiceCount = all.countWithoutFolder(),
            listMode = listMode,
            folderRemaining = folders.associate { folder ->
                folder.id to all.openRemainingOf { it.folderId == folder.id }
            },
            noFolderRemaining = all.openRemainingOf { it.folderId == null },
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

    fun onFolderSelectionChange(selection: InvoiceFolderSelection) {
        savedStateHandle[KEY_FOLDER] = when (selection) {
            InvoiceFolderSelection.All -> "all"
            InvoiceFolderSelection.NoFolder -> "none"
            is InvoiceFolderSelection.Folder -> selection.folderId.toString()
        }
        folderSelection.value = selection
    }

    /** کلید «پوشه‌ها / همه کارت‌ها»؛ انتخاب در تنظیمات ذخیره می‌شود. */
    fun onListModeChange(mode: InvoiceListMode) {
        settingsRepository.update { it.copy(invoiceListMode = mode) }
    }

    /** ساخت پوشه؛ نتیجه null یعنی ساخته شد، متن یعنی خطای فارسی. */
    fun onCreateFolder(name: String, onResult: (String?) -> Unit) {
        viewModelScope.launch { onResult(createInvoiceFolder(name)) }
    }

    /** تغییر نام پوشه؛ قرارداد نتیجه مثل ساخت پوشه است. */
    fun onRenameFolder(id: Long, name: String, onResult: (String?) -> Unit) {
        viewModelScope.launch { onResult(renameInvoiceFolder(id, name)) }
    }

    /** حذف پوشه؛ فاکتورهای داخلش بدون پوشه می‌شوند. */
    fun onDeleteFolder(id: Long, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val deleted = deleteInvoiceFolder(id)
            if (deleted) {
                onFolderSelectionChange(InvoiceFolderSelection.All)
            }
            onResult(deleted)
        }
    }

    /** انتقال فاکتور به پوشه یا بیرون آوردن از پوشه با شناسه خالی. */
    fun onMoveInvoiceToFolder(
        invoiceId: Long,
        folderId: Long?,
        onResult: (Boolean) -> Unit,
    ) {
        viewModelScope.launch {
            onResult(moveInvoiceToFolder(invoiceId, folderId))
        }
    }

    private companion object {
        const val KEY_QUERY = "invoice_list_query"
        const val KEY_STATUS = "invoice_list_status"
        const val KEY_TYPE = "invoice_list_type"
        const val KEY_DELIVERY = "invoice_list_delivery"
        const val KEY_QUICK = "invoice_list_quick"
        const val KEY_FOLDER = "invoice_list_folder"
    }
}

/** نمای پوشه ذخیره‌شده؛ مقدار ناشناخته یعنی همه فاکتورها. */
private fun restoredFolderSelection(
    savedStateHandle: SavedStateHandle,
): InvoiceFolderSelection =
    when (val saved = savedStateHandle.get<String>("invoice_list_folder")) {
        null, "all" -> InvoiceFolderSelection.All
        "none" -> InvoiceFolderSelection.NoFolder
        else -> saved.toLongOrNull()?.let {
            InvoiceFolderSelection.Folder(it)
        } ?: InvoiceFolderSelection.All
    }

/**
 * مانده باز زیرمجموعه‌ای از فاکتورها با همان قاعده مانده کل:
 * فقط فاکتور صادرشده و مانده‌دار؛ پیش‌فاکتور و لغوشده نمی‌آیند.
 */
private fun List<InvoiceListItem>.openRemainingOf(
    predicate: (Invoice) -> Boolean,
): Long = filter { item ->
    val invoice = item.invoice
    invoice.type == InvoiceType.INVOICE &&
        (invoice.status == InvoiceStatus.ISSUED ||
            invoice.status == InvoiceStatus.PARTIAL) &&
        predicate(invoice)
}.fold(0L) { sum, item ->
    val remaining = item.invoice.remaining
    if (sum > Long.MAX_VALUE - remaining) Long.MAX_VALUE else sum + remaining
}
