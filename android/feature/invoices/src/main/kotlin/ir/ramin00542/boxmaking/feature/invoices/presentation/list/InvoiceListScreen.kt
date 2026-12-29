package ir.ramin00542.boxmaking.feature.invoices.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.CodePill
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.DashedDivider
import ir.ramin00542.boxmaking.core.designsystem.component.EmptyState
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.PillSearchField
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.StatusChip
import ir.ramin00542.boxmaking.core.designsystem.component.SummaryChip
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType

object InvoiceListTestTags {
    const val SEARCH_FIELD = "invoice_search_field"
    const val LIST = "invoice_list"
    const val EMPTY = "invoice_empty"
    const val ADD_BUTTON = "invoice_add_button"
}

@Composable
fun InvoiceListRoute(
    onAddInvoice: () -> Unit,
    onOpenInvoice: (Long) -> Unit,
    viewModel: InvoiceListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()
    val typeFilter by viewModel.typeFilter.collectAsStateWithLifecycle()
    InvoiceListScreen(
        uiState = uiState,
        searchQuery = searchQuery,
        statusFilter = statusFilter,
        typeFilter = typeFilter,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onStatusFilterChange = viewModel::onStatusFilterChange,
        onTypeFilterChange = viewModel::onTypeFilterChange,
        onAddInvoice = onAddInvoice,
        onOpenInvoice = onOpenInvoice,
    )
}

@Composable
fun InvoiceListScreen(
    uiState: InvoiceListUiState,
    searchQuery: String,
    statusFilter: InvoiceStatus?,
    typeFilter: InvoiceType?,
    onSearchQueryChange: (String) -> Unit,
    onStatusFilterChange: (InvoiceStatus?) -> Unit,
    onTypeFilterChange: (InvoiceType?) -> Unit,
    onAddInvoice: () -> Unit,
    onOpenInvoice: (Long) -> Unit,
) {
    var filtersOpen by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        CurvedHeader(
            title = "فاکتورها",
            subtitle = "فاکتور، پیش‌فاکتور و پیگیری پرداخت",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            action = {
                PrimaryPillButton(
                    text = "فاکتور تازه",
                    onClick = onAddInvoice,
                    onDarkHeader = true,
                    icon = Icons.Filled.Add,
                    testTag = InvoiceListTestTags.ADD_BUTTON,
                )
            },
        )
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SummaryChip(
                text = "مانده کل ${uiState.openRemaining.toPersianText()} تومان",
                emphasized = true,
            )
            SummaryChip(text = "${uiState.invoices.size.toPersianText()} سند")
        }
        Spacer(modifier = Modifier.height(12.dp))
        PillSearchField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = "جستجو با شماره، مشتری یا شرح ردیف",
            modifier = Modifier.padding(horizontal = 16.dp),
            testTag = InvoiceListTestTags.SEARCH_FIELD,
        )
        Spacer(modifier = Modifier.height(10.dp))

        // فیلترها پیش‌فرض بسته‌اند تا صفحه اول را پر نکنند.
        val activeFilter = listOfNotNull(statusFilter?.label, typeFilter?.label)
            .joinToString("، ")
        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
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
        }
        if (filtersOpen) {
            Spacer(modifier = Modifier.height(10.dp))
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                FormSection(title = "فیلتر فاکتورها") {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            WorkshopDropdown(
                                label = "وضعیت",
                                selectedText = statusFilter?.label ?: "همه وضعیت‌ها",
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
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))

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
                    .padding(horizontal = 16.dp)
                    .testTag(InvoiceListTestTags.EMPTY),
            ) {
                EmptyState(
                    icon = Icons.Filled.ShoppingCart,
                    title = if (searchQuery.isNotBlank() ||
                        statusFilter != null || typeFilter != null
                    ) {
                        "چیزی پیدا نشد"
                    } else {
                        "هنوز فاکتوری صادر نشده"
                    },
                    message = if (searchQuery.isNotBlank()) {
                        "شماره، مشتری یا شرح دیگری را امتحان کن."
                    } else {
                        "با دکمه «فاکتور تازه» اولین سند را صادر کن."
                    },
                )
            }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(InvoiceListTestTags.LIST),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(uiState.invoices, key = { it.invoice.id }) { item ->
                    InvoiceCard(item = item, onClick = { onOpenInvoice(item.invoice.id) })
                }
            }
        }
    }
}

/** کارت فاکتور نسخه وب با چیپ وضعیت و مانده رنگی. */
@Composable
private fun InvoiceCard(item: InvoiceListItem, onClick: () -> Unit) {
    val invoice = item.invoice
    val overdue = invoice.isOverdue(System.currentTimeMillis())
    WorkshopCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CodePill(text = invoice.number.toPersianDigits())
            Spacer(modifier = Modifier.width(10.dp))
            InvoiceStatusChip(status = invoice.status)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "${invoice.type.label} · ${invoice.displayCustomer}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = "${ir.ramin00542.boxmaking.core.designsystem.component
                .formatPersianDate(invoice.issuedAt)} · " +
                "${item.itemCount.toPersianText()} ردیف" +
                (invoice.dueAt?.let {
                    " · سررسید " +
                        ir.ramin00542.boxmaking.core.designsystem.component
                            .formatPersianDate(it)
                } ?: ""),
            style = MaterialTheme.typography.bodyMedium,
            color = WorkshopColors.Muted,
        )
        Spacer(modifier = Modifier.height(10.dp))
        DashedDivider()
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "جمع کل ${invoice.total.toPersianText()} تومان",
                fontWeight = FontWeight.Bold,
            )
            when {
                invoice.remaining > 0 &&
                    invoice.status != InvoiceStatus.CANCELLED &&
                    invoice.status != InvoiceStatus.DRAFT -> Text(
                    text = "مانده ${invoice.remaining.toPersianText()} تومان" +
                        if (overdue) " · سررسید گذشته" else "",
                    color = if (overdue) {
                        WorkshopColors.Danger
                    } else {
                        Color(0xFF9A5A12)
                    },
                    fontWeight = FontWeight.ExtraBold,
                )
                invoice.status == InvoiceStatus.PAID -> Text(
                    text = "تسویه‌شده",
                    color = WorkshopColors.Ok,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

/** چیپ وضعیت فاکتور با رنگ‌های نسخه وب. */
@Composable
fun InvoiceStatusChip(status: InvoiceStatus) {
    val (container, content) = when (status) {
        InvoiceStatus.DRAFT -> Color(0xFFE9E2D4) to WorkshopColors.Muted
        InvoiceStatus.ISSUED -> Color(0xFFF7E8C3) to WorkshopColors.Warn
        InvoiceStatus.PARTIAL -> Color(0xFFF9DFC4) to Color(0xFF9A5A12)
        InvoiceStatus.PAID -> Color(0xFFE0EDD8) to WorkshopColors.Ok
        InvoiceStatus.CANCELLED -> Color(0xFFF6DCD4) to WorkshopColors.Danger
    }
    StatusChip(text = status.label, containerColor = container, contentColor = content)
}
