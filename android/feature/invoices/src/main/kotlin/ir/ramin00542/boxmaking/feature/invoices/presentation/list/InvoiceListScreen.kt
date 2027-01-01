package ir.ramin00542.boxmaking.feature.invoices.presentation.list

import androidx.activity.compose.BackHandler
import ir.ramin00542.boxmaking.feature.invoices.domain.model.invoiceStages
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStageState
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Column
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.EmptyState
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.StatusChip
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.SegmentedProgressBar
import ir.ramin00542.boxmaking.core.designsystem.component.paidFraction
import ir.ramin00542.boxmaking.core.designsystem.component.SummaryChip
import ir.ramin00542.boxmaking.core.designsystem.component.SummaryMoneyChip
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopListScaffold
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolderSelection
import ir.ramin00542.boxmaking.feature.invoices.presentation.KpiRow
import ir.ramin00542.boxmaking.feature.invoices.presentation.MinimalSectionLabel
import ir.ramin00542.boxmaking.feature.invoices.presentation.StatusDotLabel
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.paidPercentInt

object InvoiceListTestTags {
    const val SEARCH_FIELD = "invoice_search_field"
    const val LIST = "invoice_list"
    const val EMPTY = "invoice_empty"
    const val ADD_BUTTON = "invoice_add_button"
}

@Composable
fun InvoiceListRoute(
    isActiveTab: Boolean = true,
    onOpenProfile: () -> Unit = {},
    onAddInvoice: () -> Unit,
    onOpenInvoice: (Long) -> Unit,
    listState: LazyListState? = null,
    viewModel: InvoiceListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()
    val typeFilter by viewModel.typeFilter.collectAsStateWithLifecycle()
    val deliveryFilter by viewModel.deliveryFilter.collectAsStateWithLifecycle()
    val quickFilter by viewModel.quickFilter.collectAsStateWithLifecycle()
    InvoiceListScreen(
        isActiveTab = isActiveTab,
        onOpenProfile = onOpenProfile,
        uiState = uiState,
        searchQuery = searchQuery,
        statusFilter = statusFilter,
        typeFilter = typeFilter,
        deliveryFilter = deliveryFilter,
        quickFilter = quickFilter,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onStatusFilterChange = viewModel::onStatusFilterChange,
        onTypeFilterChange = viewModel::onTypeFilterChange,
        onDeliveryFilterChange = viewModel::onDeliveryFilterChange,
        onQuickFilterChange = viewModel::onQuickFilterChange,
        onFolderSelectionChange = viewModel::onFolderSelectionChange,
        onCreateFolder = viewModel::onCreateFolder,
        onRenameFolder = viewModel::onRenameFolder,
        onDeleteFolder = viewModel::onDeleteFolder,
        onMoveInvoiceToFolder = viewModel::onMoveInvoiceToFolder,
        onAddInvoice = onAddInvoice,
        onOpenInvoice = onOpenInvoice,
        listState = listState,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InvoiceListScreen(
    isActiveTab: Boolean = true,
    onOpenProfile: () -> Unit = {},
    uiState: InvoiceListUiState,
    searchQuery: String,
    statusFilter: InvoiceStatus?,
    typeFilter: InvoiceType?,
    onSearchQueryChange: (String) -> Unit,
    onStatusFilterChange: (InvoiceStatus?) -> Unit,
    onTypeFilterChange: (InvoiceType?) -> Unit,
    onAddInvoice: () -> Unit,
    onOpenInvoice: (Long) -> Unit,
    deliveryFilter: DeliveryStatus? = null,
    onDeliveryFilterChange: (DeliveryStatus?) -> Unit = {},
    quickFilter: InvoiceQuickFilter = InvoiceQuickFilter.ALL,
    onQuickFilterChange: (InvoiceQuickFilter) -> Unit = {},
    onFolderSelectionChange: (InvoiceFolderSelection) -> Unit = {},
    onCreateFolder: (String, (String?) -> Unit) -> Unit = { _, r -> r(null) },
    onRenameFolder: (Long, String, (String?) -> Unit) -> Unit =
        { _, _, r -> r(null) },
    onDeleteFolder: (Long, (Boolean) -> Unit) -> Unit = { _, r -> r(false) },
    onMoveInvoiceToFolder: (Long, Long?, (Boolean) -> Unit) -> Unit =
        { _, _, r -> r(false) },
    listState: LazyListState? = null,
) {
    // برگشت با جستجوی فعال اول جستجو را پاک می‌کند؛ خروج از برنامه
    // فقط از تب اصلی بدون جستجو است.
    BackHandler(enabled = isActiveTab && searchQuery.isNotBlank()) {
        onSearchQueryChange("")
    }
    // برگشت از داخل پوشه اول به همه فاکتورها برمی‌گردد.
    BackHandler(
        enabled = isActiveTab && searchQuery.isBlank() &&
            uiState.folderSelection != InvoiceFolderSelection.All,
    ) {
        onFolderSelectionChange(InvoiceFolderSelection.All)
    }
    var moveTarget by androidx.compose.runtime.remember {
        mutableStateOf<InvoiceListItem?>(null)
    }
    var filtersOpen by rememberSaveable { mutableStateOf(false) }
    val hasActiveFilter = searchQuery.isNotBlank() ||
        statusFilter != null || typeFilter != null || deliveryFilter != null ||
        quickFilter != InvoiceQuickFilter.ALL
    val selectedFolder = (uiState.folderSelection as?
        InvoiceFolderSelection.Folder)?.let { selected ->
        uiState.folders.firstOrNull { it.id == selected.folderId }
    }

    WorkshopListScaffold(
        title = "فاکتورها",
        subtitle = "پیش‌فاکتور و پیگیری پرداخت",
        actionLabel = "فاکتور تازه",
        actionIcon = Icons.Filled.Add,
        onAction = onAddInvoice,
        actionTestTag = InvoiceListTestTags.ADD_BUTTON,
        searchValue = searchQuery,
        onSearchValueChange = onSearchQueryChange,
        searchPlaceholder = "جستجو با شماره یا مشتری",
        onOpenProfile = onOpenProfile,
        searchTestTag = InvoiceListTestTags.SEARCH_FIELD,
        isActiveTab = isActiveTab,
        hasData = !uiState.isLoading && uiState.hasAnyData,
        extra = {
            // پوشه‌ها بالای فهرست‌اند تا فاکتورهای هر مشتری مرتب دیده شوند.
            InvoiceFolderSection(
                folders = uiState.folders,
                selection = uiState.folderSelection,
                totalInvoiceCount = uiState.totalInvoiceCount,
                noFolderInvoiceCount = uiState.noFolderInvoiceCount,
                onSelect = onFolderSelectionChange,
                onCreateFolder = onCreateFolder,
                onRenameFolder = onRenameFolder,
                onDeleteFolder = onDeleteFolder,
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (!uiState.isLoading) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SummaryMoneyChip(
                        label = "مانده کل",
                        amountToman = uiState.openRemaining,
                        unit = LocalCurrencyUnit.current,
                        emphasized = true,
                        compact = true,
                    )
                    SummaryChip(text = "${uiState.invoices.size.toPersianText()} سند")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            // فیلتر سریع؛ یک ردیف لغزنده تا کنار جستجو شلوغ نشود.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InvoiceQuickFilter.entries.forEach { option ->
                    QuickFilterChip(
                        text = option.label,
                        selected = option == quickFilter,
                        onClick = { onQuickFilterChange(option) },
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            // فیلترها پیش‌فرض بسته‌اند تا صفحه اول را پر نکنند.
            val activeFilter = listOfNotNull(
                statusFilter?.label,
                typeFilter?.label,
                deliveryFilter?.label,
            ).joinToString("، ")
            GhostPillButton(
                text = if (activeFilter.isBlank()) {
                    "فیلترها"
                } else {
                    "فیلترها · $activeFilter"
                },
                onClick = { filtersOpen = !filtersOpen },
                icon = if (filtersOpen) {
                    Icons.Filled.KeyboardArrowUp
                } else {
                    Icons.Filled.KeyboardArrowDown
                },
            )
            if (filtersOpen) {
                Spacer(modifier = Modifier.height(10.dp))
                FormSection(title = "فیلتر فاکتورها") {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            WorkshopDropdown(
                                label = "وضعیت",
                                selectedText = statusFilter?.label ?: "همه وضعیت‌ها",
                                selectedIndex = if (statusFilter == null) {
                                    0
                                } else {
                                    InvoiceStatus.entries.indexOf(statusFilter) + 1
                                },
                                options = listOf("همه وضعیت‌ها") +
                                    InvoiceStatus.entries.map { it.label },
                                onSelectIndex = { index ->
                                    onStatusFilterChange(
                                        if (index == 0) {
                                            null
                                        } else {
                                            InvoiceStatus.entries[index - 1]
                                        },
                                    )
                                },
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            WorkshopDropdown(
                                label = "نوع سند",
                                selectedText = typeFilter?.label ?: "فاکتور و پیش‌فاکتور",
                                selectedIndex = if (typeFilter == null) {
                                    0
                                } else {
                                    InvoiceType.entries.indexOf(typeFilter) + 1
                                },
                                options = listOf("فاکتور و پیش‌فاکتور") +
                                    InvoiceType.entries.map { it.label },
                                onSelectIndex = { index ->
                                    onTypeFilterChange(
                                        if (index == 0) {
                                            null
                                        } else {
                                            InvoiceType.entries[index - 1]
                                        },
                                    )
                                },
                            )
                        }
                    }
                    WorkshopDropdown(
                        label = "وضعیت ارسال",
                        selectedText = deliveryFilter?.label ?: "ارسال‌شده و ارسال‌نشده",
                        selectedIndex = if (deliveryFilter == null) {
                            0
                        } else {
                            DeliveryStatus.entries.indexOf(deliveryFilter) + 1
                        },
                        options = listOf("ارسال‌شده و ارسال‌نشده") +
                            DeliveryStatus.entries.map { it.label },
                        onSelectIndex = { index ->
                            onDeliveryFilterChange(
                                if (index == 0) {
                                    null
                                } else {
                                    DeliveryStatus.entries[index - 1]
                                },
                            )
                        },
                    )
                }
            }
        },
    ) {
        when {
            uiState.isLoading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = WorkshopColors.KraftDeep)
            }

            uiState.invoices.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = WorkshopSizes.ScreenPadding)
                    .testTag(InvoiceListTestTags.EMPTY),
            ) {
                EmptyState(
                    icon = Icons.Filled.ShoppingCart,
                    title = when {
                        hasActiveFilter -> "چیزی پیدا نشد"
                        selectedFolder != null -> "این پوشه خالی است"
                        uiState.folderSelection ==
                            InvoiceFolderSelection.NoFolder &&
                            uiState.hasAnyData -> "فاکتور بدون پوشه نیست"
                        else -> "هنوز فاکتوری صادر نشده"
                    },
                    message = when {
                        hasActiveFilter ->
                            "شماره، مشتری یا شرح دیگری را امتحان کن، یا فیلترها را بردار."
                        selectedFolder != null ->
                            "فاکتوری داخل پوشه «${selectedFolder.name}» نیست؛ " +
                                "از «همه فاکتورها» روی کارت فاکتور «انتقال به پوشه» را بزن."
                        uiState.folderSelection ==
                            InvoiceFolderSelection.NoFolder &&
                            uiState.hasAnyData ->
                            "همه فاکتورها داخل پوشه‌اند؛ از «همه فاکتورها» آن‌ها را ببین."
                        else -> "با دکمه «فاکتور تازه» اولین سند را صادر کن."
                    },
                    // در جستجوی بی‌نتیجه دکمه افزودن شناور هست و
                    // دکمه دوم نمی‌آید؛ به‌جایش فیلترها پاک می‌شود.
                    actionLabel = when {
                        hasActiveFilter -> "برداشتن فیلترها"
                        uiState.folderSelection !=
                            InvoiceFolderSelection.All &&
                            uiState.hasAnyData -> "همه فاکتورها"
                        else -> "فاکتور تازه"
                    },
                    onAction = when {
                        hasActiveFilter -> {
                            {
                                onSearchQueryChange("")
                                onStatusFilterChange(null)
                                onTypeFilterChange(null)
                                onDeliveryFilterChange(null)
                                onQuickFilterChange(InvoiceQuickFilter.ALL)
                            }
                        }
                        uiState.folderSelection !=
                            InvoiceFolderSelection.All &&
                            uiState.hasAnyData -> {
                            {
                                onFolderSelectionChange(
                                    InvoiceFolderSelection.All,
                                )
                            }
                        }
                        else -> onAddInvoice
                    },
                    actionTestTag = if (
                        hasActiveFilter ||
                        uiState.folderSelection !=
                            InvoiceFolderSelection.All &&
                        uiState.hasAnyData
                    ) {
                        null
                    } else {
                        InvoiceListTestTags.ADD_BUTTON
                    },
                )
            }

            else -> LazyColumn(
                state = listState ?: rememberLazyListState(),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(InvoiceListTestTags.LIST),
                contentPadding = PaddingValues(
                    start = WorkshopSizes.ScreenPadding,
                    end = WorkshopSizes.ScreenPadding,
                    bottom = WorkshopSizes.ListBottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(WorkshopSpacing.CardGap),
            ) {
                item {
                    MinimalSectionLabel(
                        text = when {
                            selectedFolder != null ->
                                "سندهای پوشه «${selectedFolder.name}»"
                            uiState.folderSelection ==
                                InvoiceFolderSelection.NoFolder ->
                                "سندهای بدون پوشه"
                            else -> "همه سندها"
                        },
                    )
                }
                items(uiState.invoices, key = { it.invoice.id }) { item ->
                    InvoiceCard(
                        item = item,
                        folderName = uiState.folders.firstOrNull {
                            it.id == item.invoice.folderId
                        }?.name,
                        onMoveToFolder = { moveTarget = item },
                        onClick = { onOpenInvoice(item.invoice.id) },
                    )
                }
            }
        }
    }
    moveTarget?.let { target ->
        MoveInvoiceToFolderSheet(
            invoice = target.invoice,
            folders = uiState.folders,
            onMove = { folderId, onResult ->
                onMoveInvoiceToFolder(target.invoice.id, folderId, onResult)
            },
            onDismiss = { moveTarget = null },
            onCreateFolder = onCreateFolder,
        )
    }
}
