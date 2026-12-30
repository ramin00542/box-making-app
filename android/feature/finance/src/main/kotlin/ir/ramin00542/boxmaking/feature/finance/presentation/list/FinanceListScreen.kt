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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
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
import ir.ramin00542.boxmaking.core.designsystem.component.ExpenseCategoryIcon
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
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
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
        subtitle = "خرج‌ها، سود فاکتور و مشتری و قالب برش، و گزارش دوره",
        actionLabel = "خرج تازه",
        actionIcon = Icons.Filled.Add,
        onAction = onAddExpense,
        actionTestTag = FinanceListTestTags.ADD_BUTTON,
        searchValue = searchQuery,
        onSearchValueChange = onSearchQueryChange,
        searchPlaceholder = "جستجو در عنوان، دسته خرج، مشتری و شماره چک",
        searchTestTag = FinanceListTestTags.SEARCH_FIELD,
        isActiveTab = isActiveTab,
        hasData = !uiState.isLoading && uiState.hasAnyData,
        extra = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // چیپ فیلترها اول ردیف است تا در راست‌چین سمت راست و
                    // همیشه دیده شود و بیرون صفحه نماند.
                    FilterChip(
                        text = if (uiState.filters.isActive) {
                            "فیلتر فعال است"
                        } else {
                            "فیلترها"
                        },
                        selected = filtersOpen || uiState.filters.isActive,
                        onClick = { filtersOpen = !filtersOpen },
                    )
                    FinancePeriod.entries.forEach { period ->
                        FilterChip(
                            text = period.label,
                            selected = uiState.period == period,
                            onClick = { onPeriodChange(period) },
                        )
                    }
                }
                if (uiState.period == FinancePeriod.CUSTOM) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            WorkshopDateField(
                                label = "گزارش از تاریخ",
                                millis = customFrom,
                                onSelect = {
                                    customFrom = it
                                    onCustomFromChange(it)
                                },
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            WorkshopDateField(
                                label = "گزارش تا تاریخ",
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
                    .padding(horizontal = WorkshopSizes.ScreenPadding)
                    .testTag(FinanceListTestTags.EMPTY),
                contentAlignment = Alignment.Center,
            ) {
                EmptyState(
                    icon = Icons.Filled.Star,
                    title = "هنوز خرجی ثبت نشده است",
                    message = "خرج‌های کارگاه را ثبت کن تا سود هر فاکتور، " +
                        "مشتری و قالب برش و گزارش دوره اینجا دیده شود.",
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
                    start = WorkshopSizes.ScreenPadding,
                    end = WorkshopSizes.ScreenPadding,
                    bottom = WorkshopSizes.ListBottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "summary") {
                    SummarySection(uiState = uiState)
                }
                item(key = "share") {
                    GhostPillButton(
                        text = "اشتراک‌گذاری گزارش ${uiState.range.label}",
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
                                Intent.createChooser(intent, "اشتراک‌گذاری گزارش"),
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
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            SectionTitle(text = "خرج تکرارشونده ماهانه")
                            Text(
                                text = "مثل اجاره و دستمزد؛ خرج این ماه " +
                                    "خودکار ثبت نمی‌شود و با دکمه ثبت خرج " +
                                    "این ماه دستی ثبت می‌شود.",
                                color = WorkshopColors.Muted,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 6.dp),
                            )
                        }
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
                                        text = if (due.overdueThisMonth) {
                                            "سررسید این ماه: " +
                                                jalaliDisplayText(due.nextDueAt) +
                                                " · هنوز ثبت نشده است"
                                        } else {
                                            "سررسید بعدی: " +
                                                jalaliDisplayText(due.nextDueAt)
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
                                    text = "خرج این ماه ثبت شد",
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
                        SectionTitle(text = "چک‌های سررسیدگذشته و ۳۰ روز آینده")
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
                                        text = (check.checkNumber?.let {
                                            "شماره چک ${it.toPersianDigits()} · "
                                        } ?: "") +
                                            "سررسید " +
                                            jalaliDisplayText(check.dueAt) +
                                            if (overdue) {
                                                " · از سررسید گذشته است"
                                            } else {
                                                ""
                                            },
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
                        SectionTitle(text = "فاکتورهای دارای مانده")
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
                                            "سررسید فاکتور ${jalaliDisplayText(it)}"
                                        } ?: "سررسید فاکتور ثبت نشده است",
                                        color = WorkshopColors.Muted,
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "مانده فاکتور",
                                        color = WorkshopColors.Muted,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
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
                }
                if (uiState.invoiceProfits.isNotEmpty()) {
                    item(key = "invoice-profit-title") {
                        SectionTitle(text = "سود ناخالص فاکتورها (همه دوره‌ها)")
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
                            DetailRow(label = "فروش فاکتور") {
                                RollingMoneyText(
                                    amountToman = profit.sales,
                                    unit = unit,
                                )
                            }
                            DetailRow(label = "خرج وصل‌شده به فاکتور") {
                                RollingMoneyText(
                                    amountToman = profit.expenses,
                                    unit = unit,
                                )
                            }
                            DetailRow(label = "دریافتی ثبت‌شده تا امروز") {
                                RollingMoneyText(
                                    amountToman = profit.received,
                                    unit = unit,
                                )
                            }
                            if (profit.remaining > 0) {
                                DetailRow(label = "مانده فاکتور") {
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
                        SectionTitle(text = "سود ناخالص مشتری‌ها (همه دوره‌ها)")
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
                            DetailRow(label = "فروش فاکتورهای صادرشده") {
                                RollingMoneyText(
                                    amountToman = profit.sales,
                                    unit = unit,
                                )
                            }
                            DetailRow(
                                label = "خرج وصل‌شده به مشتری یا فاکتورهایش",
                            ) {
                                RollingMoneyText(
                                    amountToman = profit.expenses,
                                    unit = unit,
                                )
                            }
                            DetailRow(label = "دریافتی ثبت‌شده تا امروز") {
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
                        SectionTitle(text = "سود ناخالص قالب‌های برش (همه دوره‌ها)")
                    }
                    items(
                        uiState.templateProfits.take(10),
                        key = { "template-profit-${it.templateId}" },
                    ) { profit ->
                        WorkshopCard {
                            ProfitHeader(
                                title = profit.label,
                                subtitle = "فروش ردیف‌های قالب برش",
                                profit = profit.profit,
                                percentBasisPoints =
                                    profit.profitPercentBasisPoints,
                            )
                            DetailRow(label = "فروش ردیف‌های قالب برش") {
                                RollingMoneyText(
                                    amountToman = profit.sales,
                                    unit = unit,
                                )
                            }
                            DetailRow(label = "خرج مستقیم قالب برش") {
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
                                " (فیلتر فعال است)"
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
                                    "هنوز خرجی ثبت نشده است؛ با دکمه + " +
                                        "اولین خرج را ثبت کن."
                                } else {
                                    "هیچ خرجی با جستجو و فیلترهای فعلی " +
                                        "پیدا نشد."
                                },
                                color = WorkshopColors.Muted,
                            )
                            if (uiState.data.expenses.isNotEmpty() &&
                                (searchQuery.isNotBlank() ||
                                    uiState.filters.isActive)
                            ) {
                                Spacer(modifier = Modifier.height(10.dp))
                                GhostPillButton(
                                    text = "پاک‌کردن فیلترها",
                                    onClick = {
                                        onSearchQueryChange("")
                                        onClearFilters()
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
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
            .heightIn(min = 48.dp)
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
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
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

/** چیپ فیلتر دسته خرج با آیکون برداری ثابت همان دسته. */
@Composable
private fun CategoryFilterChip(
    text: String,
    categoryName: String?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) {
                    WorkshopColors.KraftGradient
                } else {
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        listOf(WorkshopColors.Surface, WorkshopColors.Surface),
                    )
                },
            )
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(50))
            .semantics {
                role = Role.Tab
                this.selected = selected
                contentDescription = "دسته خرج $text"
            }
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (categoryName != null) {
            ExpenseCategoryIcon(categoryName = categoryName, size = 30.dp)
        }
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
        Text(
            text = "دسته خرج",
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryFilterChip(
                text = "همه دسته‌ها",
                categoryName = null,
                selected = filters.categoryName == null,
                onClick = {
                    onFiltersChange(filters.copy(categoryName = null))
                },
            )
            uiState.data.categories.forEach { category ->
                CategoryFilterChip(
                    text = category.name,
                    categoryName = category.name,
                    selected = filters.categoryName == category.name,
                    onClick = {
                        onFiltersChange(
                            filters.copy(categoryName = category.name),
                        )
                    },
                )
            }
        }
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
                    label = "از تاریخ خرج",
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
                    label = "تا تاریخ خرج",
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
    val unit = LocalCurrencyUnit.current
    Column(
        modifier = Modifier.testTag(FinanceListTestTags.SUMMARY),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionTitle(text = "خلاصه ${uiState.range.label}")
        // سلسله‌مراتب خلاصه: سود خالص دوره عدد اصلی بزرگ است و فروش و
        // خرج و دریافتی و مانده طلب عددهای فرعی کنارش‌اند؛ برچسب دقیق
        // دامنه هر عدد همان قبلی می‌ماند تا معنا عوض نشود.
        WorkshopCard {
            Text(
                text = if (summary.netProfit < 0) {
                    "زیان خالص دوره"
                } else {
                    "سود خالص دوره"
                },
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            RollingMoneyText(
                amountToman = summary.netProfit,
                unit = unit,
                style = MaterialTheme.typography.headlineMedium,
                color = if (summary.netProfit < 0) {
                    WorkshopColors.Danger
                } else {
                    WorkshopColors.Ok
                },
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "درصد سود خالص از فروش: " +
                    FinanceCalculator.formatProfitPercent(
                        summary.profitPercentBasisPoints,
                    ),
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        // کارت‌های هر ردیف هم‌ارتفاع‌اند تا برچسب بلندتر کارت کنارش را
        // کوتاه‌تر نشان ندهد.
        Row(
            modifier = Modifier.height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SummaryCard(
                label = "فروش در دوره",
                amount = summary.sales,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            SummaryCard(
                label = "کل خرج‌ها",
                amount = summary.expenses,
                amountColor = WorkshopColors.Danger,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
        Row(
            modifier = Modifier.height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SummaryCard(
                label = "دریافتی ثبت‌شده در دوره",
                amount = summary.received,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            SummaryCard(
                label = "کل مانده طلب مشتری‌ها (همه فاکتورهای صادرشده)",
                amount = summary.receivable,
                amountColor = WorkshopColors.Danger,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
        SummaryCard(
            label = "از کل خرج‌ها، خرج عمومی کارگاه",
            amount = summary.generalExpenses,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = "فروش و سود فقط از فاکتورهای صادرشده حساب می‌شود؛ " +
                "پیش‌فاکتور، پیش‌نویس و فاکتور لغوشده در آن نیست. " +
                "دریافتی دوره از دفتر پرداخت است و در سود حساب نمی‌شود.",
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
        // جای دو خط برچسب همیشه رزرو است تا کارت‌های هم‌ردیف هم‌ارتفاع
        // بمانند و برچسب دامنه‌دار بلند بریده نشود.
        Text(
            text = label,
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.heightIn(min = 44.dp),
        )
        Spacer(modifier = Modifier.height(6.dp))
        // مبلغ بزرگ با استایل کوچک‌تر می‌آید تا در نیم‌کارت بریده نشود.
        val amountDigits = amount.toString().trimStart('-').length
        RollingMoneyText(
            amountToman = amount,
            unit = unit,
            style = when {
                amountDigits > 12 -> MaterialTheme.typography.bodyLarge
                amountDigits > 9 -> MaterialTheme.typography.titleSmall
                else -> MaterialTheme.typography.titleMedium
            },
            color = amountColor,
            fontWeight = FontWeight.ExtraBold,
        )
        // جای زیرعنوان هم رزرو است؛ کارت بدون زیرعنوان کوتاه‌تر نمی‌شود.
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle ?: " ",
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.heightIn(min = 20.dp),
        )
    }
}

/**
 * نمودار ماهانه تعاملی فروش و خرج و سود با رسم برداری خود برنامه؛
 * ستون سبز لیمویی فروش، ستون قرمز خرج و ستون سبز زمردی یا قرمز سود است و سود
 * منفی زیر خط صفر می‌رود. با لمس یا کشیدن افقی روی ماه‌ها، ماه
 * انتخاب‌شده برجسته می‌شود و فروش و خرج و سود همان ماه با رقم غلتان
 * زنده عوض می‌شود. حرکت عمودی اسکرول فهرست می‌ماند و فقط حرکت افقی
 * غالب روی خود نمودار مصرف می‌شود تا با کشیدن بین تب‌ها قاطی نشود.
 */
@Composable
private fun MonthlyChart(points: List<MonthlyFinancePoint>) {
    val salesColor = WorkshopColors.Kraft
    val expenseColor = WorkshopColors.Danger
    val profitColor = WorkshopColors.Ok
    val lineColor = WorkshopColors.Line
    val highlightColor = WorkshopColors.KraftSoft
    val unit = LocalCurrencyUnit.current
    // ماه جاری (آخرین نقطه) پیش‌فرض انتخاب است؛ با عوض‌شدن داده
    // انتخاب به ماه جاری برمی‌گردد تا عدد کهنه نماند.
    var selectedIndex by remember(points) {
        mutableStateOf((points.size - 1).coerceAtLeast(0))
    }
    val selected = points.getOrNull(selectedIndex)
    WorkshopCard {
        SectionTitle(text = "نمودار شش ماه اخیر: فروش، خرج‌ها و سود خالص")
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "روی ماه‌ها بکش یا بزن تا فروش و خرج و سود همان ماه را ببینی.",
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            LegendDot(color = salesColor, text = "فروش")
            LegendDot(color = expenseColor, text = "خرج‌ها")
            LegendDot(color = profitColor, text = "سود خالص")
        }
        Spacer(modifier = Modifier.height(12.dp))
        // مقیاس دو طرف خط صفر جدا و متناسب با بیشینه واقعی همان طرف
        // است: اگر سود منفی کوچک باشد، بخش زیر صفر کل نمودار را
        // نمی‌خورد و اگر منفی نباشد خط صفر پایین نمودار است.
        val maxPositive = points.maxOfOrNull {
            max(max(it.sales, it.expenses), it.profit)
        }?.coerceAtLeast(0L) ?: 0L
        val maxNegative = points.maxOfOrNull {
            max(
                max(-it.sales, -it.expenses),
                -it.profit,
            )
        }?.coerceAtLeast(0L) ?: 0L
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .semantics {
                    contentDescription =
                        "نمودار شش ماه اخیر: فروش، خرج‌ها و سود خالص؛ " +
                            "ستون سبز لیمویی فروش، ستون قرمز خرج‌ها و ستون " +
                            "سبز زمردی یا قرمز سود خالص است" +
                            (selected?.let {
                                "؛ ماه انتخاب‌شده ${it.label}"
                            } ?: "")
                }
                .pointerInput(points.size) {
                    if (points.isEmpty()) return@pointerInput
                    fun indexAt(x: Float): Int {
                        val groupWidth = size.width / points.size
                        // ماه قدیمی سمت راست است؛ شاخص از راست حساب می‌شود.
                        return ((size.width - x) / groupWidth).toInt()
                            .coerceIn(0, points.size - 1)
                    }
                    awaitPointerEventScope {
                        while (true) {
                            val down = awaitPointerEvent(PointerEventPass.Initial)
                                .changes.firstOrNull { it.pressed }
                                ?: continue
                            val start = down.position
                            var scrubbing = false
                            var vertical = false
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull {
                                    it.id == down.id
                                } ?: break
                                val dx = change.position.x - start.x
                                val dy = change.position.y - start.y
                                if (!scrubbing && !vertical) {
                                    when {
                                        abs(dx) > viewConfiguration.touchSlop &&
                                            abs(dx) > abs(dy) -> scrubbing = true
                                        abs(dy) > viewConfiguration.touchSlop &&
                                            abs(dy) >= abs(dx) -> vertical = true
                                    }
                                }
                                if (scrubbing) {
                                    selectedIndex = indexAt(change.position.x)
                                    // فقط حرکت افقی روی نمودار مصرف می‌شود؛
                                    // اسکرول عمودی و کشیدن تب دست نمی‌خورد.
                                    change.consume()
                                }
                                if (!change.pressed) {
                                    if (!scrubbing && !vertical) {
                                        selectedIndex = indexAt(change.position.x)
                                    }
                                    break
                                }
                            }
                        }
                    }
                },
        ) {
            val topY = 8.dp.toPx()
            val bottomY = size.height - 8.dp.toPx()
            val span = (maxPositive + maxNegative).toFloat()
            val zeroY = if (span <= 0f) {
                (topY + bottomY) / 2f
            } else {
                topY + (bottomY - topY) * (maxPositive.toFloat() / span)
            }
            if (points.isEmpty()) return@Canvas
            val groupWidth = size.width / points.size
            // پس‌زمینه گروه ماه انتخاب‌شده تا چشم همان ماه را دنبال کند.
            val selectedStart = size.width - groupWidth * (selectedIndex + 1)
            drawRoundRect(
                color = highlightColor,
                topLeft = Offset(selectedStart + 2.dp.toPx(), 0f),
                size = Size(groupWidth - 4.dp.toPx(), size.height),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
            )
            drawLine(
                color = lineColor,
                start = Offset(0f, zeroY),
                end = Offset(size.width, zeroY),
                strokeWidth = 2f,
            )
            val barWidth = groupWidth / 5f
            points.forEachIndexed { index, point ->
                // در راست‌چین ماه تازه سمت راست است؛ گروه‌ها از راست چیده می‌شوند.
                val groupStart = size.width - groupWidth * (index + 1)
                val alpha = if (index == selectedIndex) 1f else 0.42f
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
                    // مقدار صفر ستون ندارد؛ حداقل ارتفاع ستون واقعی با
                    // dp است تا در تراکم‌های مختلف یکی دیده شود.
                    if (value == 0L) return@forEachIndexed
                    val x = groupStart + barWidth * (barIndex + 1)
                    val minHeight = 3.dp.toPx()
                    val corner = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    if (value > 0) {
                        val available = zeroY - topY
                        val height = max(
                            minHeight,
                            available * (value.toFloat() /
                                maxPositive.toFloat()),
                        ).coerceAtMost(available)
                        drawRoundRect(
                            color = color.copy(alpha = alpha),
                            topLeft = Offset(x, zeroY - height),
                            size = Size(barWidth * 0.82f, height),
                            cornerRadius = corner,
                        )
                    } else {
                        val available = bottomY - zeroY
                        val height = max(
                            minHeight,
                            available * (abs(value).toFloat() /
                                maxNegative.toFloat()),
                        ).coerceAtMost(available)
                        drawRoundRect(
                            color = color.copy(alpha = alpha),
                            topLeft = Offset(x, zeroY),
                            size = Size(barWidth * 0.82f, height),
                            cornerRadius = corner,
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            // ردیف راست‌چین از راست چیده می‌شود و گروه‌های نمودار هم
            // ماه قدیمی را سمت راست می‌گذارند؛ برچسب‌ها با همان ترتیب
            // نقاط می‌آیند تا زیر ستون خودشان باشند، نه برعکس.
            points.forEachIndexed { index, point ->
                Text(
                    text = point.label,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .clickable { selectedIndex = index }
                        .padding(vertical = 4.dp),
                    color = if (index == selectedIndex) {
                        WorkshopColors.KraftDeep
                    } else {
                        WorkshopColors.Muted
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (index == selectedIndex) {
                        FontWeight.ExtraBold
                    } else {
                        FontWeight.Normal
                    },
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        selected?.let { point ->
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "ماه ${point.label}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = WorkshopColors.KraftDeep,
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "سود خالص ${point.label}",
                        color = WorkshopColors.Muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    RollingMoneyText(
                        amountToman = point.profit,
                        unit = unit,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (point.profit < 0) {
                            WorkshopColors.Danger
                        } else {
                            WorkshopColors.Ok
                        },
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "فروش ${point.label}",
                        color = WorkshopColors.Muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    RollingMoneyText(
                        amountToman = point.sales,
                        unit = unit,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "خرج‌های ${point.label}",
                        color = WorkshopColors.Muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    RollingMoneyText(
                        amountToman = point.expenses,
                        unit = unit,
                        color = WorkshopColors.Danger,
                        fontWeight = FontWeight.Bold,
                    )
                }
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
    WorkshopCard {
        SectionTitle(
            text = "سهم دسته‌های خرج از کل خرج‌های ${uiState.range.label}",
        )
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            uiState.categoryShares.forEach { share ->
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ExpenseCategoryIcon(
                            categoryName = share.categoryName,
                            size = 32.dp,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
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
                                    // نوار نسبت به کل خرج دوره است، نه
                                    // بزرگ‌ترین دسته؛ درصد کنارش هم
                                    // همان مبنا را دارد.
                                    fraction = (
                                        (share.percentBasisPoints ?: 0L)
                                            .toFloat() / 10_000f
                                        ).coerceIn(
                                        if (share.amount > 0) 0.01f else 0f,
                                        1f,
                                    ),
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
            Text(
                text = "سود ناخالص",
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodySmall,
            )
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
                text = "درصد سود از فروش: " +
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
            ExpenseCategoryIcon(categoryName = expense.categoryName)
            Spacer(modifier = Modifier.width(10.dp))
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
                    text = "خرج تکرارشونده ماهانه",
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
                text = "شماره چک " +
                    "${expense.checkNumber?.toPersianDigits() ?: "—"}" +
                    " · سررسید چک ${jalaliDisplayText(expense.checkDueAt)}",
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
