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
    listState: LazyListState? = null,
) {
    // برگشت با جستجوی فعال اول جستجو را پاک می‌کند؛ خروج از برنامه
    // فقط از تب اصلی بدون جستجو است.
    BackHandler(enabled = isActiveTab && searchQuery.isNotBlank()) {
        onSearchQueryChange("")
    }
    var filtersOpen by rememberSaveable { mutableStateOf(false) }
    val hasActiveFilter = searchQuery.isNotBlank() ||
        statusFilter != null || typeFilter != null || deliveryFilter != null ||
        quickFilter != InvoiceQuickFilter.ALL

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
                    title = if (hasActiveFilter) {
                        "چیزی پیدا نشد"
                    } else {
                        "هنوز فاکتوری صادر نشده"
                    },
                    message = if (hasActiveFilter) {
                        "شماره، مشتری یا شرح دیگری را امتحان کن، یا فیلترها را بردار."
                    } else {
                        "با دکمه «فاکتور تازه» اولین سند را صادر کن."
                    },
                    // در جستجوی بی‌نتیجه دکمه افزودن شناور هست و
                    // دکمه دوم نمی‌آید؛ به‌جایش فیلترها پاک می‌شود.
                    actionLabel = if (hasActiveFilter) {
                        "برداشتن فیلترها"
                    } else {
                        "فاکتور تازه"
                    },
                    onAction = if (hasActiveFilter) {
                        {
                            onSearchQueryChange("")
                            onStatusFilterChange(null)
                            onTypeFilterChange(null)
                            onDeliveryFilterChange(null)
                            onQuickFilterChange(InvoiceQuickFilter.ALL)
                        }
                    } else {
                        onAddInvoice
                    },
                    actionTestTag = if (hasActiveFilter) {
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
                item { MinimalSectionLabel(text = "همه سندها") }
                items(uiState.invoices, key = { it.invoice.id }) { item ->
                    InvoiceCard(item = item, onClick = { onOpenInvoice(item.invoice.id) })
                }
            }
        }
    }
}

/**
 * کارت فاکتور به زبان نمونه: شماره و مشتری بزرگ، شاخص‌های تاریخ،
 * سررسید، جمع کل و مانده در کارت داخلی گرد، وضعیت‌ها با نقطه و
 * برچسب و نوار پیشرفت بخش‌بخش پرداخت با درصد. زدن کارت جزئیات
 * را باز می‌کند.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InvoiceCard(item: InvoiceListItem, onClick: () -> Unit) {
    val invoice = item.invoice
    var stagesExpanded by rememberSaveable(invoice.id) { mutableStateOf(false) }
    val overdue = invoice.isOverdue(System.currentTimeMillis())
    val remainingColor = when {
        overdue -> WorkshopColors.Danger
        invoice.remaining > 0 -> WorkshopColors.Warn
        else -> WorkshopColors.Ok
    }
    WorkshopCard(onClick = onClick) {
        Text(
            text = "${invoice.type.label} ${invoice.number.toPersianDigits()}",
            style = MaterialTheme.typography.labelLarge,
            color = WorkshopColors.KraftDeep,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = invoice.displayCustomer,
            style = MaterialTheme.typography.titleLarge,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            InvoiceStatusDot(status = invoice.status)
            InvoiceDeliveryDot(status = invoice.deliveryStatus)
            if (overdue) {
                StatusDotLabel(
                    text = "سررسید گذشته",
                    color = WorkshopColors.Danger,
                )
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        // بدون قاب داخلی دوم؛ ردیف‌ها مستقیم روی کارت فهرست‌اند.
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiRow(
                label = "تاریخ صدور",
                value = formatPersianDate(invoice.issuedAt),
            )
            KpiRow(
                label = "سررسید",
                value = invoice.dueAt?.let { formatPersianDate(it) }
                    ?: "ثبت نشده",
                valueColor = if (overdue) {
                    WorkshopColors.Danger
                } else {
                    WorkshopColors.Ink
                },
            )
            KpiRow(
                label = "ردیف‌ها",
                value = "${item.itemCount.toPersianText()} ردیف",
            )
            KpiRow(label = "جمع کل") {
                RollingMoneyText(
                    amountToman = invoice.total,
                    unit = LocalCurrencyUnit.current,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            KpiRow(label = "مانده") {
                if (invoice.status == InvoiceStatus.PAID) {
                    Text(
                        text = "تسویه‌شده",
                        style = MaterialTheme.typography.titleMedium,
                        color = WorkshopColors.Ok,
                        fontWeight = FontWeight.ExtraBold,
                    )
                } else {
                    RollingMoneyText(
                        amountToman = invoice.remaining,
                        unit = LocalCurrencyUnit.current,
                        style = MaterialTheme.typography.titleMedium,
                        color = remainingColor,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
        // نوار پیشرفت بخش‌بخش پرداخت؛ پیش‌نویس و لغوشده و پیش‌فاکتور
        // پرداخت ندارند و نوار نمی‌گیرند تا کارت شلوغ نشود.
        if (invoice.total > 0 &&
            invoice.type == InvoiceType.INVOICE &&
            invoice.status != InvoiceStatus.CANCELLED &&
            invoice.status != InvoiceStatus.DRAFT
        ) {
            val paidPercent = paidPercentInt(
                invoice.paidAmount,
                invoice.total,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "پیشرفت پرداخت",
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${paidPercent.toPersianText()}٪ پرداخت‌شده",
                    color = if (invoice.remaining > 0) {
                        WorkshopColors.Warn
                    } else {
                        WorkshopColors.Ok
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            SegmentedProgressBar(
                fraction = paidFraction(invoice.paidAmount, invoice.total),
                filledColor = if (invoice.remaining > 0) {
                    WorkshopColors.Kraft
                } else {
                    WorkshopColors.Ok
                },
                contentDescription = "پیشرفت پرداخت فاکتور " +
                    "${invoice.number.toPersianDigits()}: " +
                    "${paidPercent.toPersianText()} درصد پرداخت‌شده",
            )
        }
        Spacer(modifier = Modifier.height(WorkshopSpacing.ContentGap))
        InvoiceStagesToggle(
            expanded = stagesExpanded,
            onToggle = { stagesExpanded = !stagesExpanded },
        )
        AnimatedVisibility(
            visible = stagesExpanded,
            enter = expandVertically(
                animationSpec = WorkshopMotion.sectionSpec(),
            ) + fadeIn(animationSpec = WorkshopMotion.sectionSpec()),
            exit = shrinkVertically(
                animationSpec = WorkshopMotion.sectionSpec(),
            ) + fadeOut(animationSpec = WorkshopMotion.sectionSpec()),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = WorkshopSpacing.SmallGap),
                verticalArrangement = Arrangement.spacedBy(
                    WorkshopSpacing.SmallGap,
                ),
            ) {
                invoiceStages(invoice).forEach { stage ->
                    InvoiceStageRow(
                        label = stage.label,
                        stageState = stage.state,
                    )
                }
            }
        }
    }
}

/**
 * دکمه باز و بسته کردن مراحل سند داخل کارت فاکتور؛ کلیکش داخل کارت
 * مصرف می‌شود و زدن بقیه کارت همچنان جزئیات را باز می‌کند. هدف لمسی
 * دست‌کم ۴۸ است و جهت فلش با منحنی Carbon می‌چرخد.
 */
@Composable
private fun InvoiceStagesToggle(expanded: Boolean, onToggle: () -> Unit) {
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "invoiceStagesArrow",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button) { onToggle() }
            .semantics { selected = expanded }
            .padding(horizontal = WorkshopSpacing.ContentGap),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "مراحل سند",
            color = WorkshopColors.Ink,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.ExtraBold,
        )
        Box(
            modifier = Modifier.graphicsLayer {
                rotationZ = arrowRotation
            },
        ) {
            androidx.compose.material3.Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = if (expanded) {
                    "بستن مراحل سند"
                } else {
                    "باز کردن مراحل سند"
                },
                tint = WorkshopColors.KraftDeep,
            )
        }
    }
}

/** یک مرحله سند: انجام‌شده تیک سبز، فعلی برجسته و انجام‌نشده کم‌رنگ. */
@Composable
private fun InvoiceStageRow(label: String, stageState: InvoiceStageState) {
    val stateText = when (stageState) {
        InvoiceStageState.DONE -> "انجام شد"
        InvoiceStageState.CURRENT -> "مرحله فعلی"
        InvoiceStageState.TODO -> "انجام نشده"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "مرحله $label: $stateText"
            }
            .padding(horizontal = WorkshopSpacing.ContentGap),
        horizontalArrangement = Arrangement.spacedBy(WorkshopSpacing.ContentGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    when (stageState) {
                        InvoiceStageState.DONE -> WorkshopColors.Ok
                        InvoiceStageState.CURRENT -> WorkshopColors.KraftSoft
                        InvoiceStageState.TODO -> WorkshopColors.Surface2
                    },
                )
                .border(
                    width = 1.dp,
                    color = when (stageState) {
                        InvoiceStageState.DONE -> WorkshopColors.Ok
                        InvoiceStageState.CURRENT -> WorkshopColors.Kraft
                        InvoiceStageState.TODO -> WorkshopColors.Line
                    },
                    shape = RoundedCornerShape(50),
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (stageState == InvoiceStageState.DONE) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = WorkshopColors.Surface,
                    modifier = Modifier.size(16.dp),
                )
            } else if (stageState == InvoiceStageState.CURRENT) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(WorkshopColors.Kraft),
                )
            }
        }
        Text(
            text = label,
            color = when (stageState) {
                InvoiceStageState.TODO -> WorkshopColors.Muted
                else -> WorkshopColors.Ink
            },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (stageState == InvoiceStageState.CURRENT) {
                FontWeight.ExtraBold
            } else {
                FontWeight.Bold
            },
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stateText,
            color = when (stageState) {
                InvoiceStageState.DONE -> WorkshopColors.Ok
                InvoiceStageState.CURRENT -> WorkshopColors.KraftDeep
                InvoiceStageState.TODO -> WorkshopColors.Muted
            },
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

/** وضعیت فاکتور با نقطه و برچسب روی کارت فهرست. */
@Composable
private fun InvoiceStatusDot(status: InvoiceStatus) {
    val color = when (status) {
        InvoiceStatus.DRAFT -> WorkshopColors.Muted
        InvoiceStatus.ISSUED -> WorkshopColors.Warn
        InvoiceStatus.PARTIAL -> WorkshopColors.Warn
        InvoiceStatus.PAID -> WorkshopColors.Ok
        InvoiceStatus.CANCELLED -> WorkshopColors.Danger
    }
    StatusDotLabel(text = status.label, color = color)
}

/** وضعیت ارسال با نقطه و برچسب روی کارت فهرست. */
@Composable
private fun InvoiceDeliveryDot(status: DeliveryStatus) {
    StatusDotLabel(
        text = status.label,
        color = if (status == DeliveryStatus.SENT) {
            WorkshopColors.Ok
        } else {
            WorkshopColors.Muted
        },
    )
}

/** چیپ وضعیت فاکتور با رنگ‌های نسخه وب. */
@Composable
fun InvoiceStatusChip(status: InvoiceStatus) {
    val (container, content) = when (status) {
        InvoiceStatus.DRAFT -> WorkshopColors.NeutralSoft to WorkshopColors.Muted
        InvoiceStatus.ISSUED -> WorkshopColors.WarnSoft to WorkshopColors.Warn
        InvoiceStatus.PARTIAL -> WorkshopColors.WarnSoft to WorkshopColors.Warn
        InvoiceStatus.PAID -> WorkshopColors.OkSoft to WorkshopColors.Ok
        InvoiceStatus.CANCELLED -> WorkshopColors.DangerSoft to WorkshopColors.Danger
    }
    StatusChip(text = status.label, containerColor = container, contentColor = content)
}

/** چیپ فیلتر سریع؛ انتخاب‌شده با سبز مشخص است. */
@Composable
private fun QuickFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            // هدف لمسی چیپ فیلتر سریع دست‌کم ۴۸dp است.
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(50))
            .then(
                if (selected) {
                    Modifier.background(WorkshopColors.KraftGradient)
                } else {
                    Modifier
                        .background(WorkshopColors.Surface)
                        .border(1.5.dp, WorkshopColors.Line, RoundedCornerShape(50))
                },
            )
            .semantics {
                role = Role.Button
                this.selected = selected
            }
            .clickable { onClick() }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) WorkshopColors.OnKraft else WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
        )
    }
}

/** چیپ وضعیت ارسال سند؛ ارسال‌شده سبز و ارسال‌نشده خنثی است. */
@Composable
fun InvoiceDeliveryChip(status: DeliveryStatus) {
    val (container, content) = when (status) {
        DeliveryStatus.SENT -> WorkshopColors.OkSoft to WorkshopColors.Ok
        DeliveryStatus.NOT_SENT -> WorkshopColors.NeutralSoft to WorkshopColors.Muted
    }
    StatusChip(text = status.label, containerColor = container, contentColor = content)
}
