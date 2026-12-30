package ir.ramin00542.boxmaking.feature.finance.presentation.list

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.DetailRow
import ir.ramin00542.boxmaking.core.designsystem.component.EmptyState
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.MeasurePill
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.SectionTitle
import ir.ramin00542.boxmaking.core.designsystem.component.StatusChip
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopListScaffold
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.component.jalaliDisplayText
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpensePaymentType
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriod
import ir.ramin00542.boxmaking.feature.finance.domain.model.MonthlyFinancePoint
import kotlin.math.abs
import kotlin.math.max

object FinanceListTestTags {
    const val SEARCH_FIELD = "finance_search_field"
    const val LIST = "finance_list"
    const val EMPTY = "finance_empty"
    const val ADD_BUTTON = "finance_add_button"
    const val SUMMARY = "finance_summary"
}

@Composable
fun FinanceListRoute(
    isActiveTab: Boolean = true,
    onAddExpense: () -> Unit,
    onOpenExpense: (Long) -> Unit,
    onOpenInvoice: (Long) -> Unit,
    viewModel: FinanceListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    FinanceListScreen(
        isActiveTab = isActiveTab,
        uiState = uiState,
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onAddExpense = onAddExpense,
        onOpenExpense = onOpenExpense,
        onOpenInvoice = onOpenInvoice,
        onPeriodChange = viewModel::onPeriodChange,
        onCustomFromChange = viewModel::onCustomFromChange,
        onCustomToChange = viewModel::onCustomToChange,
        onFiltersChange = viewModel::onFiltersChange,
        onClearFilters = viewModel::clearFilters,
        onCreateRecurring = viewModel::onCreateRecurring,
    )
}

@Composable
fun FinanceListScreen(
    isActiveTab: Boolean = true,
    uiState: FinanceUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAddExpense: () -> Unit,
    onOpenExpense: (Long) -> Unit,
    onOpenInvoice: (Long) -> Unit = {},
    onPeriodChange: (FinancePeriod) -> Unit = {},
    onCustomFromChange: (Long?) -> Unit = {},
    onCustomToChange: (Long?) -> Unit = {},
    onFiltersChange: (FinanceFilters) -> Unit = {},
    onClearFilters: () -> Unit = {},
    onCreateRecurring: (Long) -> Unit = {},
) {
    BackHandler(enabled = isActiveTab && searchQuery.isNotBlank()) {
        onSearchQueryChange("")
    }
    var filtersOpen by remember { mutableStateOf(false) }
    var customFrom by remember { mutableStateOf<Long?>(null) }
    var customTo by remember { mutableStateOf<Long?>(null) }
    val context = LocalContext.current
    val unit = LocalCurrencyUnit.current

    WorkshopListScaffold(
        title = "حساب کارگاه",
        subtitle = "خرج‌ها، سود کارها و گزارش",
        actionLabel = "خرج تازه",
        actionIcon = Icons.Filled.Add,
        onAction = onAddExpense,
        actionTestTag = FinanceListTestTags.ADD_BUTTON,
        searchValue = searchQuery,
        onSearchValueChange = onSearchQueryChange,
        searchPlaceholder = "جستجو در خرج‌ها",
        searchTestTag = FinanceListTestTags.SEARCH_FIELD,
        isActiveTab = isActiveTab,
        hasData = !uiState.isLoading && uiState.hasAnyData,
        extra = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FinancePeriod.entries.forEach { period ->
                        FilterChip(
                            text = period.label,
                            selected = uiState.period == period,
                            onClick = { onPeriodChange(period) },
                        )
                    }
                    FilterChip(
                        text = if (uiState.filters.isActive) {
                            "فیلترها فعال"
                        } else {
                            "فیلترها"
                        },
                        selected = filtersOpen || uiState.filters.isActive,
                        onClick = { filtersOpen = !filtersOpen },
                    )
                }
                if (uiState.period == FinancePeriod.CUSTOM) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            WorkshopDateField(
                                label = "از تاریخ",
                                millis = customFrom,
                                onSelect = {
                                    customFrom = it
                                    onCustomFromChange(it)
                                },
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            WorkshopDateField(
                                label = "تا تاریخ",
                                millis = customTo,
                                onSelect = {
                                    customTo = it
                                    onCustomToChange(it)
                                },
                            )
                        }
                    }
                }
                if (filtersOpen) {
                    ExpenseFilters(
                        uiState = uiState,
                        onFiltersChange = onFiltersChange,
                        onClearFilters = onClearFilters,
                    )
                }
                uiState.message?.let { message ->
                    Text(
                        text = message,
                        color = WorkshopColors.Ok,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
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

            !uiState.hasAnyData -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .testTag(FinanceListTestTags.EMPTY),
                contentAlignment = Alignment.Center,
            ) {
                EmptyState(
                    icon = Icons.Filled.Star,
                    title = "هنوز خرجی ثبت نشده",
                    message = "خرج‌های کارگاه را ثبت کن تا سود هر کار و " +
                        "گزارش ماهانه اینجا دیده شود.",
                    actionLabel = "خرج تازه",
                    onAction = onAddExpense,
                    actionTestTag = FinanceListTestTags.ADD_BUTTON,
                )
            }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(FinanceListTestTags.LIST),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    bottom = 96.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "summary") {
                    SummarySection(uiState = uiState)
                }
                item(key = "share") {
                    GhostPillButton(
                        text = "اشتراک گزارش ${uiState.range.label}",
                        onClick = {
                            val text = FinanceCalculator.reportText(
                                data = uiState.data,
                                range = uiState.range,
                                unit = unit,
                            )
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "گزارش حساب کارگاه")
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            context.startActivity(
                                Intent.createChooser(intent, "اشتراک گزارش"),
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item(key = "chart") {
                    MonthlyChart(points = uiState.monthlyPoints)
                }
                if (uiState.categoryShares.isNotEmpty()) {
                    item(key = "categories") {
                        CategorySharesSection(uiState = uiState)
                    }
                }
                if (uiState.recurringDues.isNotEmpty()) {
                    item(key = "recurring-title") {
                        SectionTitle(text = "خرج‌های تکرارشونده ماهانه")
                    }
                    items(
                        uiState.recurringDues,
                        key = { "recurring-${it.definition.id}" },
                    ) { due ->
                        WorkshopCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = due.definition.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        text = "سررسید بعدی: " +
                                            jalaliDisplayText(due.nextDueAt) +
                                            if (due.overdueThisMonth) {
                                                " · این ماه عقب افتاده"
                                            } else {
                                                ""
                                            },
                                        color = if (due.overdueThisMonth) {
                                            WorkshopColors.Danger
                                        } else {
                                            WorkshopColors.Muted
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                                RollingMoneyText(
                                    amountToman = due.definition.amount,
                                    unit = unit,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WorkshopColors.KraftDeep,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            if (due.createdThisMonth) {
                                StatusChip(
                                    text = "خرج این ماه ثبت شده",
                                    containerColor = WorkshopColors.OkSoft,
                                    contentColor = WorkshopColors.Ok,
                                )
                            } else {
                                PrimaryPillButton(
                                    text = "ثبت خرج این ماه",
                                    icon = Icons.Filled.Refresh,
                                    onClick = {
                                        onCreateRecurring(due.definition.id)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
                if (uiState.upcomingChecks.isNotEmpty()) {
                    item(key = "checks-title") {
                        SectionTitle(text = "چک‌های نزدیک سررسید")
                    }
                    items(
                        uiState.upcomingChecks,
                        key = {
                            "check-${it.title}-${it.dueAt}-${it.checkNumber}"
                        },
                    ) { check ->
                        val overdue = check.dueAt <
                            FinanceCalculator.startOfDayMillis(
                                System.currentTimeMillis(),
                            )
                        WorkshopCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = check.title,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyLarge,
                                    )
                                    Text(
                                        text = jalaliDisplayText(check.dueAt) +
                                            (check.checkNumber?.let {
                                                " · چک ${it.toPersianDigits()}"
                                            } ?: "") +
                                            if (overdue) " · سررسید گذشته" else "",
                                        color = if (overdue) {
                                            WorkshopColors.Danger
                                        } else {
                                            WorkshopColors.Muted
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                                RollingMoneyText(
                                    amountToman = check.amount,
                                    unit = unit,
                                    color = if (check.isOutgoing) {
                                        WorkshopColors.Danger
                                    } else {
                                        WorkshopColors.Ok
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }
                if (uiState.outstanding.isNotEmpty()) {
                    item(key = "outstanding-title") {
                        SectionTitle(text = "فاکتورهای مانده‌دار")
                    }
                    items(
                        uiState.outstanding.take(10),
                        key = { "outstanding-${it.invoiceId}" },
                    ) { invoice ->
                        WorkshopCard(onClick = { onOpenInvoice(invoice.invoiceId) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "فاکتور " +
                                            invoice.number.toPersianDigits() +
                                            " · ${invoice.customerName}",
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = invoice.dueAt?.let {
                                            "سررسید ${jalaliDisplayText(it)}"
                                        } ?: "سررسید ثبت نشده",
                                        color = WorkshopColors.Muted,
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                                RollingMoneyText(
                                    amountToman = invoice.remaining,
                                    unit = unit,
                                    color = WorkshopColors.Danger,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }
                if (uiState.invoiceProfits.isNotEmpty()) {
                    item(key = "invoice-profit-title") {
                        SectionTitle(text = "سود فاکتورها")
                    }
                    items(
                        uiState.invoiceProfits.take(10),
                        key = { "invoice-profit-${it.invoiceId}" },
                    ) { profit ->
                        WorkshopCard(onClick = { onOpenInvoice(profit.invoiceId) }) {
                            ProfitHeader(
                                title = "فاکتور ${profit.number.toPersianDigits()}",
                                subtitle = profit.customerName,
                                profit = profit.profit,
                                percentBasisPoints =
                                    profit.profitPercentBasisPoints,
                            )
                            DetailRow(label = "فروش") {
                                RollingMoneyText(
                                    amountToman = profit.sales,
                                    unit = unit,
                                )
                            }
                            DetailRow(label = "خرج وصل‌شده") {
                                RollingMoneyText(
                                    amountToman = profit.expenses,
                                    unit = unit,
                                )
                            }
                            DetailRow(label = "دریافتی واقعی") {
                                RollingMoneyText(
                                    amountToman = profit.received,
                                    unit = unit,
                                )
                            }
                            if (profit.remaining > 0) {
                                DetailRow(label = "مانده") {
                                    RollingMoneyText(
                                        amountToman = profit.remaining,
                                        unit = unit,
                                        color = WorkshopColors.Danger,
                                    )
                                }
                            }
                        }
                    }
                }
                if (uiState.customerProfits.isNotEmpty()) {
                    item(key = "customer-profit-title") {
                        SectionTitle(text = "سود مشتری‌ها")
                    }
                    items(
                        uiState.customerProfits.take(10),
                        key = { "customer-profit-${it.key}" },
                    ) { profit ->
                        WorkshopCard {
                            ProfitHeader(
                                title = profit.label,
                                subtitle = "${profit.invoiceCount} فاکتور صادرشده"
                                    .toPersianDigits(),
                                profit = profit.profit,
                                percentBasisPoints =
                                    profit.profitPercentBasisPoints,
                            )
                            DetailRow(label = "فروش") {
                                RollingMoneyText(
                                    amountToman = profit.sales,
                                    unit = unit,
                                )
                            }
                            DetailRow(label = "خرج") {
                                RollingMoneyText(
                                    amountToman = profit.expenses,
                                    unit = unit,
                                )
                            }
                            DetailRow(label = "دریافتی واقعی") {
                                RollingMoneyText(
                                    amountToman = profit.received,
                                    unit = unit,
                                )
                            }
                        }
                    }
                }
                if (uiState.templateProfits.isNotEmpty()) {
                    item(key = "template-profit-title") {
                        SectionTitle(text = "سود قالب‌ها")
                    }
                    items(
                        uiState.templateProfits.take(10),
                        key = { "template-profit-${it.templateId}" },
                    ) { profit ->
                        WorkshopCard {
                            ProfitHeader(
                                title = profit.label,
                                subtitle = "فروش ردیف‌های وصل به قالب",
                                profit = profit.profit,
                                percentBasisPoints =
                                    profit.profitPercentBasisPoints,
                            )
                            DetailRow(label = "فروش") {
                                RollingMoneyText(
                                    amountToman = profit.sales,
                                    unit = unit,
                                )
                            }
                            DetailRow(label = "خرج مستقیم قالب") {
                                RollingMoneyText(
                                    amountToman = profit.expenses,
                                    unit = unit,
                                )
                            }
                        }
                    }
                }
                item(key = "expenses-title") {
                    SectionTitle(
                        text = "خرج‌ها" +
                            if (searchQuery.isNotBlank() ||
                                uiState.filters.isActive
                            ) {
                                " (فیلترشده)"
                            } else {
                                ""
                            },
                    )
                }
                if (uiState.filteredExpenses.isEmpty()) {
                    item(key = "expenses-empty") {
                        WorkshopCard {
                            Text(
                                text = if (uiState.data.expenses.isEmpty()) {
                                    "هنوز خرجی ثبت نشده؛ با دکمه + اولین خرج را ثبت کن."
                                } else {
                                    "با این جستجو و فیلتر خرجی پیدا نشد."
                                },
                                color = WorkshopColors.Muted,
                            )
                        }
                    }
                } else {
                    items(
                        uiState.filteredExpenses,
                        key = { "expense-${it.id}" },
                    ) { expense ->
                        ExpenseCard(
                            expense = expense,
                            onClick = { onOpenExpense(expense.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) WorkshopColors.KraftGradient
                else androidx.compose.ui.graphics.Brush.linearGradient(
                    listOf(WorkshopColors.Surface, WorkshopColors.Surface),
                ),
            )
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(50))
            .semantics {
                role = Role.Tab
                this.selected = selected
                contentDescription = text
            }
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 9.dp),
    ) {
        Text(
            text = text,
            color = if (selected) WorkshopColors.OnKraft else WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
    }
}

@Composable
private fun ExpenseFilters(
    uiState: FinanceUiState,
    onFiltersChange: (FinanceFilters) -> Unit,
    onClearFilters: () -> Unit,
) {
    val filters = uiState.filters
    var filterFrom by remember(filters.fromMillis) {
        mutableStateOf(filters.fromMillis)
    }
    var filterTo by remember(filters.toMillis) {
        mutableStateOf(filters.toMillis)
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val categoryNames = listOf("همه دسته‌ها") +
            uiState.data.categories.map { it.name }
        WorkshopDropdown(
            label = "دسته خرج",
            selectedText = filters.categoryName ?: "همه دسته‌ها",
            options = categoryNames,
            selectedIndex = categoryNames.indexOf(
                filters.categoryName ?: "همه دسته‌ها",
            ).takeIf { it >= 0 },
            onSelectIndex = { index ->
                onFiltersChange(
                    filters.copy(
                        categoryName = if (index == 0) {
                            null
                        } else {
                            categoryNames[index]
                        },
                    ),
                )
            },
        )
        val paymentNames = listOf("همه روش‌های پرداخت") +
            ExpensePaymentType.entries.map { it.label }
        WorkshopDropdown(
            label = "روش پرداخت",
            selectedText = filters.paymentType?.label ?: "همه روش‌های پرداخت",
            options = paymentNames,
            selectedIndex = paymentNames.indexOf(
                filters.paymentType?.label ?: "همه روش‌های پرداخت",
            ).takeIf { it >= 0 },
            onSelectIndex = { index ->
                onFiltersChange(
                    filters.copy(
                        paymentType = if (index == 0) {
                            null
                        } else {
                            ExpensePaymentType.entries[index - 1]
                        },
                    ),
                )
            },
        )
        val customerOptions = uiState.data.customerOptions
        val customerNames = listOf("همه مشتری‌ها") +
            customerOptions.map { it.label }
        WorkshopDropdown(
            label = "مشتری",
            selectedText = customerOptions
                .firstOrNull { it.id == filters.customerId }?.label
                ?: "همه مشتری‌ها",
            options = customerNames,
            selectedIndex = customerNames.indexOf(
                customerOptions.firstOrNull { it.id == filters.customerId }
                    ?.label ?: "همه مشتری‌ها",
            ).takeIf { it >= 0 },
            onSelectIndex = { index ->
                onFiltersChange(
                    filters.copy(
                        customerId = if (index == 0) {
                            null
                        } else {
                            customerOptions[index - 1].id
                        },
                    ),
                )
            },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                WorkshopDateField(
                    label = "خرج از تاریخ",
                    millis = filterFrom,
                    allowClear = true,
                    onSelect = {
                        filterFrom = it
                        onFiltersChange(filters.copy(fromMillis = it))
                    },
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                WorkshopDateField(
                    label = "خرج تا تاریخ",
                    millis = filterTo,
                    allowClear = true,
                    onSelect = {
                        filterTo = it
                        onFiltersChange(filters.copy(toMillis = it))
                    },
                )
            }
        }
        if (filters.isActive) {
            GhostPillButton(
                text = "پاک‌کردن فیلترها",
                onClick = {
                    filterFrom = null
                    filterTo = null
                    onClearFilters()
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SummarySection(uiState: FinanceUiState) {
    val summary = uiState.summary
    Column(
        modifier = Modifier.testTag(FinanceListTestTags.SUMMARY),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionTitle(text = "خلاصه ${uiState.range.label}")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryCard(
                label = "فروش",
                amount = summary.sales,
                modifier = Modifier.weight(1f),
            )
            SummaryCard(
                label = "دریافتی واقعی",
                amount = summary.received,
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryCard(
                label = "خرج‌ها",
                amount = summary.expenses,
                amountColor = WorkshopColors.Danger,
                modifier = Modifier.weight(1f),
            )
            SummaryCard(
                label = "سود خالص دوره",
                amount = summary.netProfit,
                amountColor = if (summary.netProfit < 0) {
                    WorkshopColors.Danger
                } else {
                    WorkshopColors.Ok
                },
                subtitle = "درصد سود " +
                    FinanceCalculator.formatProfitPercent(
                        summary.profitPercentBasisPoints,
                    ),
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryCard(
                label = "خرج عمومی کارگاه",
                amount = summary.generalExpenses,
                modifier = Modifier.weight(1f),
            )
            SummaryCard(
                label = "مانده طلب مشتری‌ها",
                amount = summary.receivable,
                amountColor = WorkshopColors.Danger,
                modifier = Modifier.weight(1f),
            )
        }
        Text(
            text = "فروش و سود فقط فاکتور صادرشده است؛ پیش‌فاکتور و لغوشده " +
                "نمی‌آید. دریافتی از دفتر پرداخت و جدا از سود است.",
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun SummaryCard(
    label: String,
    amount: Long,
    modifier: Modifier = Modifier,
    amountColor: Color = WorkshopColors.Ink,
    subtitle: String? = null,
) {
    val unit = LocalCurrencyUnit.current
    WorkshopCard(modifier = modifier) {
        Text(
            text = label,
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        RollingMoneyText(
            amountToman = amount,
            unit = unit,
            style = MaterialTheme.typography.titleMedium,
            color = amountColor,
            fontWeight = FontWeight.ExtraBold,
        )
        if (subtitle != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

/**
 * نمودار ماهانه فروش و خرج و سود با رسم برداری خود برنامه؛ ستون طلایی
 * فروش، ستون قرمز خرج و ستون سبز یا قرمز سود است و سود منفی زیر خط
 * صفر می‌رود.
 */
@Composable
private fun MonthlyChart(points: List<MonthlyFinancePoint>) {
    val salesColor = WorkshopColors.Kraft
    val expenseColor = WorkshopColors.Danger
    val profitColor = WorkshopColors.Ok
    val lineColor = WorkshopColors.Line
    WorkshopCard {
        SectionTitle(text = "نمودار ماهانه فروش و خرج و سود")
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            LegendDot(color = salesColor, text = "فروش")
            LegendDot(color = expenseColor, text = "خرج")
            LegendDot(color = profitColor, text = "سود")
        }
        Spacer(modifier = Modifier.height(12.dp))
        val maxValue = max(
            1L,
            points.maxOfOrNull {
                max(max(abs(it.sales), abs(it.expenses)), abs(it.profit))
            } ?: 1L,
        )
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .semantics {
                    contentDescription = "نمودار ماهانه فروش و خرج و سود"
                },
        ) {
            val zeroY = size.height * 0.78f
            val topY = 8f
            val bottomY = size.height - 8f
            drawLine(
                color = lineColor,
                start = Offset(0f, zeroY),
                end = Offset(size.width, zeroY),
                strokeWidth = 2f,
            )
            if (points.isEmpty()) return@Canvas
            val groupWidth = size.width / points.size
            val barWidth = groupWidth / 5f
            points.forEachIndexed { index, point ->
                // در راست‌چین ماه تازه سمت راست است؛ گروه‌ها از راست چیده می‌شوند.
                val groupStart = size.width - groupWidth * (index + 1)
                val values = listOf(
                    point.sales to salesColor,
                    point.expenses to expenseColor,
                    point.profit to if (point.profit < 0) {
                        expenseColor
                    } else {
                        profitColor
                    },
                )
                values.forEachIndexed { barIndex, (value, color) ->
                    val fraction = abs(value).toFloat() / maxValue.toFloat()
                    val x = groupStart + barWidth * (barIndex + 1)
                    if (value >= 0) {
                        val height = max(3f, (zeroY - topY) * fraction)
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(x, zeroY - height),
                            size = Size(barWidth * 0.82f, height),
                            cornerRadius = CornerRadius(6f, 6f),
                        )
                    } else {
                        val height = max(3f, (bottomY - zeroY) * fraction)
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(x, zeroY),
                            size = Size(barWidth * 0.82f, height),
                            cornerRadius = CornerRadius(6f, 6f),
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            points.asReversed().forEach { point ->
                Text(
                    text = point.label,
                    modifier = Modifier.weight(1f),
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = text, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun CategorySharesSection(uiState: FinanceUiState) {
    val unit = LocalCurrencyUnit.current
    val maxAmount = max(1L, uiState.categoryShares.maxOf { it.amount })
    WorkshopCard {
        SectionTitle(text = "سهم هر دسته از خرج ${uiState.range.label}")
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            uiState.categoryShares.forEach { share ->
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = share.categoryName,
                            modifier = Modifier.weight(1f),
                            fontWeight = FontWeight.Bold,
                        )
                        RollingMoneyText(
                            amountToman = share.amount,
                            unit = unit,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = FinanceCalculator.formatProfitPercent(
                                share.percentBasisPoints,
                            ),
                            color = WorkshopColors.Muted,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(WorkshopColors.Surface2),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(
                                    fraction = (share.amount.toFloat() /
                                        maxAmount.toFloat()).coerceIn(0.02f, 1f),
                                )
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(WorkshopColors.KraftGradient),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfitHeader(
    title: String,
    subtitle: String,
    profit: Long,
    percentBasisPoints: Long?,
) {
    val unit = LocalCurrencyUnit.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            RollingMoneyText(
                amountToman = profit,
                unit = unit,
                style = MaterialTheme.typography.titleMedium,
                color = if (profit < 0) {
                    WorkshopColors.Danger
                } else {
                    WorkshopColors.Ok
                },
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "سود " +
                    FinanceCalculator.formatProfitPercent(percentBasisPoints),
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
private fun ExpenseCard(expense: Expense, onClick: () -> Unit) {
    val unit = LocalCurrencyUnit.current
    WorkshopCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = formatPersianDate(expense.expenseAt) +
                        " · ${expense.paymentType.label}",
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            RollingMoneyText(
                amountToman = expense.amount,
                unit = unit,
                style = MaterialTheme.typography.titleMedium,
                color = WorkshopColors.Danger,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MeasurePill(text = expense.categoryName)
            if (expense.isRecurring) {
                StatusChip(
                    text = "تکرارشونده ماهانه",
                    containerColor = WorkshopColors.WarnSoft,
                    contentColor = WorkshopColors.Warn,
                )
            }
            expense.linkLabel?.let { label ->
                MeasurePill(text = label)
            }
            if (expense.receiptPhotoPath != null) {
                StatusChip(
                    text = "عکس رسید دارد",
                    containerColor = WorkshopColors.OkSoft,
                    contentColor = WorkshopColors.Ok,
                )
            }
        }
        if (expense.paymentType == ExpensePaymentType.CHECK) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "چک ${expense.checkNumber?.toPersianDigits() ?: "—"}" +
                    " · سررسید ${jalaliDisplayText(expense.checkDueAt)}",
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
