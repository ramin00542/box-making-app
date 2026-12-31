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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.JALALI_WEEKDAY_NAMES
import ir.ramin00542.boxmaking.core.common.JalaliCalendar
import ir.ramin00542.boxmaking.core.common.checkMoneyInput
import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.AmountChipsRow
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSheetDragHandle
import ir.ramin00542.boxmaking.core.designsystem.component.AmountSlider
import ir.ramin00542.boxmaking.core.designsystem.component.DashedDivider
import ir.ramin00542.boxmaking.core.designsystem.component.DetailRow
import ir.ramin00542.boxmaking.core.designsystem.component.DonutChartCard
import ir.ramin00542.boxmaking.core.designsystem.component.DonutSlice
import ir.ramin00542.boxmaking.core.designsystem.component.EmptyState
import ir.ramin00542.boxmaking.core.designsystem.component.ExpenseCategoryIcon
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.GoalProgressCard
import ir.ramin00542.boxmaking.core.designsystem.component.KpiMetric
import ir.ramin00542.boxmaking.core.designsystem.component.KpiTableCard
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.SectionTitle
import ir.ramin00542.boxmaking.core.designsystem.component.StatusChip
import ir.ramin00542.boxmaking.core.designsystem.component.compactAxisMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.kpiChangeText
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopListScaffold
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.component.workshopGlass
import ir.ramin00542.boxmaking.core.designsystem.component.expenseAmountChips
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.component.jalaliDisplayText
import ir.ramin00542.boxmaking.core.designsystem.component.SettlementRingCard
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpensePaymentType
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriod
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalendarDay
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalendarEntry
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalendarEntryKind
import ir.ramin00542.boxmaking.feature.finance.domain.model.MonthlyFinancePoint
import ir.ramin00542.boxmaking.feature.finance.domain.model.UpcomingPayment
import ir.ramin00542.boxmaking.feature.finance.domain.model.UpcomingPaymentKind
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
    onOpenProfile: () -> Unit = {},
    onAddExpense: () -> Unit,
    onOpenExpense: (Long) -> Unit,
    onOpenInvoice: (Long) -> Unit,
    listState: LazyListState? = null,
    viewModel: FinanceListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    FinanceListScreen(
        isActiveTab = isActiveTab,
        onOpenProfile = onOpenProfile,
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
        onMonthlyGoalChange = viewModel::onMonthlyGoalChange,
        onReportMonthChange = viewModel::onReportMonthChange,
        listState = listState,
    )
}

@Composable
fun FinanceListScreen(
    isActiveTab: Boolean = true,
    onOpenProfile: () -> Unit = {},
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
    onMonthlyGoalChange: (Long) -> Unit = {},
    onReportMonthChange: (Int, Int) -> Unit = { _, _ -> },
    listState: LazyListState? = null,
) {
    BackHandler(enabled = isActiveTab && searchQuery.isNotBlank()) {
        onSearchQueryChange("")
    }
    var filtersOpen by rememberSaveable { mutableStateOf(false) }
    var periodSheetOpen by remember { mutableStateOf(false) }
    // بازه دلخواه از وضعیت ماندگار می‌آید تا بعد از مرگ پروسه
    // فیلدهای تاریخ خالی دیده نشوند درحالی‌که گزارش روی همان بازه است.
    var customFrom by rememberSaveable(uiState.customFrom) {
        mutableStateOf(uiState.customFrom)
    }
    var customTo by rememberSaveable(uiState.customTo) {
        mutableStateOf(uiState.customTo)
    }
    var goalDialogOpen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val unit = LocalCurrencyUnit.current

    if (goalDialogOpen) {
        MonthlyGoalDialog(
            currentGoalToman = uiState.monthlyGoal.goalToman,
            currentMonthNetProfitToman =
                uiState.monthlyGoal.currentMonthNetProfitToman,
            onDismiss = { goalDialogOpen = false },
            onSave = { goalToman ->
                onMonthlyGoalChange(goalToman)
                goalDialogOpen = false
            },
        )
    }
    if (periodSheetOpen) {
        PeriodPickerSheet(
            selected = uiState.period,
            reportYear = uiState.reportYear,
            reportMonth = uiState.reportMonth,
            onDismiss = { periodSheetOpen = false },
            onSelect = { period ->
                onPeriodChange(period)
                periodSheetOpen = false
            },
            onSelectMonth = { year, month ->
                onReportMonthChange(year, month)
                periodSheetOpen = false
            },
        )
    }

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
        onOpenProfile = onOpenProfile,
        searchTestTag = FinanceListTestTags.SEARCH_FIELD,
        isActiveTab = isActiveTab,
        hasData = !uiState.isLoading && uiState.hasAnyData,
        extra = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // فیلتر دوره و فیلترهای خرج مثل نمونه داشبورد دو کشویی
                // کوچک کنار هم‌اند؛ رفتارشان همان قبلی است: دوره از
                // برگه پایینی انتخاب می‌شود و فیلترها همان پنل قبلی را
                // باز و بسته می‌کند.
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterDropdownPill(
                        text = "دوره: ${if (uiState.reportYear != null) uiState.range.label else uiState.period.label}",
                        contentDescription =
                            "فیلتر دوره گزارش: ${uiState.range.label}",
                        selected = true,
                        onClick = { periodSheetOpen = true },
                        modifier = Modifier.weight(1f),
                    )
                    FilterDropdownPill(
                        text = if (uiState.filters.isActive) {
                            "فیلتر فعال است"
                        } else {
                            "فیلترها"
                        },
                        contentDescription = "فیلترهای فهرست خرج‌ها",
                        selected = filtersOpen || uiState.filters.isActive,
                        onClick = { filtersOpen = !filtersOpen },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (uiState.period == FinancePeriod.CUSTOM && uiState.reportYear == null) {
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
                state = listState ?: rememberLazyListState(),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(FinanceListTestTags.LIST),
                contentPadding = PaddingValues(
                    start = WorkshopSizes.ScreenPadding,
                    end = WorkshopSizes.ScreenPadding,
                    bottom = WorkshopSizes.ListBottomPadding,
                ),
                // فاصله سخاوتمند بین کارت‌های داشبورد مثل نمونه.
                verticalArrangement = Arrangement.spacedBy(WorkshopSpacing.CardGap),
            ) {
                item(key = "summary") {
                    KpiSection(uiState = uiState)
                }
                item(key = "summary-extra") {
                    SummaryExtraCard(uiState = uiState)
                }
                item(key = "chart") {
                    MonthlyChart(points = uiState.monthlyPoints)
                }
                item(key = "goal") {
                    MonthlyGoalSection(
                        uiState = uiState,
                        onEditGoal = { goalDialogOpen = true },
                    )
                }
                item(key = "calendar") {
                    FinanceCalendarSection(
                        uiState = uiState,
                        onReportMonthChange = onReportMonthChange,
                        onOpenExpense = onOpenExpense,
                        onOpenInvoice = onOpenInvoice,
                    )
                }
                if (uiState.upcomingPayments.isNotEmpty()) {
                    item(key = "upcoming-payments") {
                        UpcomingPaymentsSection(
                            payments = uiState.upcomingPayments,
                            onCreateRecurring = onCreateRecurring,
                        )
                    }
                }
                if (uiState.categoryShares.isNotEmpty()) {
                    item(key = "categories") {
                        CategoryDonutSection(uiState = uiState)
                    }
                }
                item(key = "share") {
                    // دکمه بزرگ سبز تمام‌عرض اشتراک‌گذاری گزارش دوره.
                    PrimaryPillButton(
                        text = "اشتراک‌گذاری گزارش",
                        icon = Icons.Filled.Share,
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                    )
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
                            Spacer(modifier = Modifier.height(10.dp))
                            StatusChip(
                                text = "مانده‌دار",
                                containerColor = WorkshopColors.DangerSoft,
                                contentColor = WorkshopColors.Danger,
                            )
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

/**
 * کشویی کوچک فیلتر مثل نمونه داشبورد: قرص تخت با برچسب و پیکان پایین؛
 * انتخاب‌شده سبز لیمویی با متن مشکی است و نقطه وضعیت دارد تا فقط به
 * رنگ وابسته نباشد.
 */
@Composable
private fun FilterDropdownPill(
    text: String,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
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
                role = Role.Button
                this.selected = selected
                this.contentDescription = contentDescription
            }
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(WorkshopColors.OnKraft),
            )
            Spacer(modifier = Modifier.width(7.dp))
        }
        Text(
            text = text,
            color = if (selected) WorkshopColors.OnKraft else WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            tint = if (selected) WorkshopColors.OnKraft else WorkshopColors.KraftDeep,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** برگه پایینی انتخاب دوره گزارش؛ گزینه انتخاب‌شده تیک و نشان دارد. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PeriodPickerSheet(
    selected: FinancePeriod,
    reportYear: Int?,
    reportMonth: Int?,
    onDismiss: () -> Unit,
    onSelect: (FinancePeriod) -> Unit,
    onSelectMonth: (Int, Int) -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = WorkshopColors.SheetSurface,
        scrimColor = Color.Black.copy(alpha = 0.62f),
        dragHandle = { WorkshopSheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "دوره گزارش",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "یا ماه گزارش را با چرخ ماه انتخاب کن؛ بازه " +
                    "دقیقاً همان ماه شمسی می‌شود.",
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodySmall,
            )
            val today = FinanceCalculator.millisToJalali(
                System.currentTimeMillis(),
            )
            JalaliMonthWheel(
                selectedYear = reportYear ?: today.year,
                selectedMonth = reportMonth ?: today.month,
                onSelectMonth = onSelectMonth,
            )
            FinancePeriod.entries.forEach { period ->
                val isSelected = reportYear == null && period == selected
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (isSelected) {
                                WorkshopColors.KraftSoft
                            } else {
                                WorkshopColors.Surface2
                            },
                        )
                        .border(1.dp, WorkshopColors.Line, RoundedCornerShape(20.dp))
                        .semantics {
                            role = Role.Button
                            this.selected = isSelected
                            contentDescription = "دوره گزارش: ${period.label}"
                        }
                        .clickable { onSelect(period) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = period.label,
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.Bold,
                        color = WorkshopColors.Ink,
                        maxLines = 1,
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "انتخاب‌شده",
                            tint = WorkshopColors.KraftDeep,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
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
        // دسته خرج هم کشویی کوچک است، مثل بقیه فیلترها؛ رفتارش همان
        // انتخاب یک دسته یا همه دسته‌هاست.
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
                            uiState.data.categories[index - 1].name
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

/**
 * وضعیت روشن هر شاخص از روی تغییرش نسبت به دوره قبل؛ برای خرج‌ها
 * کمترشدن خوب است و برای سود و فروش و دریافتی بیشترشدن. تغییر null
 * یعنی دوره قبل صفر بوده و مبنای مقایسه نیست.
 */
private fun trendStatus(
    changePercent: Double?,
    increaseIsGood: Boolean,
): Pair<String, Boolean?> = when {
    changePercent == null -> "بدون مبنای مقایسه" to null
    changePercent > 0.0 ->
        (if (increaseIsGood) "رو به رشد" else "رو به افزایش") to increaseIsGood
    changePercent < 0.0 -> "رو به کاهش" to !increaseIsGood
    else -> "بدون تغییر" to null
}

/**
 * کارت KPI جدولی بالای داشبورد: سود خالص دوره و فروش و خرج و دریافتی
 * با تغییر درصدی نسبت به دوره قبل هم‌طول و وضعیت هرکدام.
 */
@Composable
private fun KpiSection(uiState: FinanceUiState) {
    val summary = uiState.summary
    val comparison = uiState.comparison
    val profitStatus = trendStatus(
        comparison.netProfitChangePercent,
        increaseIsGood = true,
    )
    val salesStatus = trendStatus(
        comparison.salesChangePercent,
        increaseIsGood = true,
    )
    val expensesStatus = trendStatus(
        comparison.expensesChangePercent,
        increaseIsGood = false,
    )
    val receivedStatus = trendStatus(
        comparison.receivedChangePercent,
        increaseIsGood = true,
    )
    Column(
        modifier = Modifier.testTag(FinanceListTestTags.SUMMARY),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val insight = FinanceCalculator.reportInsight(summary)
        KpiTableCard(
            title = "خلاصه ${uiState.range.label}",
            subtitle = "تغییر هر عدد نسبت به دوره قبل هم‌طول است؛ " +
                "درصد سود خالص از فروش: " +
                FinanceCalculator.formatProfitPercent(
                    summary.profitPercentBasisPoints,
                ),
            insightText = insight.text,
            insightPositive = insight.positive,
            metrics = listOf(
                KpiMetric(
                    label = if (summary.netProfit < 0) {
                        "زیان خالص دوره"
                    } else {
                        "سود خالص دوره"
                    },
                    valueToman = summary.netProfit,
                    changePercent = comparison.netProfitChangePercent,
                    statusLabel = profitStatus.first,
                    statusPositive = profitStatus.second,
                ),
                KpiMetric(
                    label = "فروش در دوره",
                    valueToman = summary.sales,
                    changePercent = comparison.salesChangePercent,
                    statusLabel = salesStatus.first,
                    statusPositive = salesStatus.second,
                ),
                KpiMetric(
                    label = "کل خرج‌ها",
                    valueToman = summary.expenses,
                    changePercent = comparison.expensesChangePercent,
                    statusLabel = expensesStatus.first,
                    statusPositive = expensesStatus.second,
                ),
                KpiMetric(
                    label = "دریافتی ثبت‌شده در دوره",
                    valueToman = summary.received,
                    changePercent = comparison.receivedChangePercent,
                    statusLabel = receivedStatus.first,
                    statusPositive = receivedStatus.second,
                ),
            ),
        )
        SettlementRingCard(
            fraction = FinanceCalculator.settlementFraction(
                paidToman = summary.issuedPaid,
                totalToman = summary.issuedTotal,
            ),
            percentLabel = FinanceCalculator.formatProfitPercent(
                FinanceCalculator.settlementPercentBasisPoints(
                    paidToman = summary.issuedPaid,
                    totalToman = summary.issuedTotal,
                ),
            ),
            paidToman = summary.issuedPaid,
            receivableToman = summary.receivable,
            hasBasis = summary.issuedTotal > 0L,
        )
    }
}

/**
 * دو عددی که در جدول KPI نیستند ولی نباید گم شوند: مانده طلب همه
 * فاکتورهای صادرشده و سهم خرج عمومی از کل خرج‌های دوره، با همان
 * برچسب دقیق دامنه و توضیح مبنای محاسبه.
 */
@Composable
private fun SummaryExtraCard(uiState: FinanceUiState) {
    val summary = uiState.summary
    val unit = LocalCurrencyUnit.current
    WorkshopCard {
        DetailRow(label = "کل مانده طلب مشتری‌ها (همه فاکتورهای صادرشده)") {
            RollingMoneyText(
                amountToman = summary.receivable,
                unit = unit,
                color = WorkshopColors.Danger,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        DetailRow(label = "از کل خرج‌ها، خرج عمومی کارگاه") {
            RollingMoneyText(
                amountToman = summary.generalExpenses,
                unit = unit,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "فروش و سود فقط از فاکتورهای صادرشده حساب می‌شود؛ " +
                "پیش‌فاکتور، پیش‌نویس و فاکتور لغوشده در آن نیست. " +
                "دریافتی دوره از دفتر پرداخت است و در سود حساب نمی‌شود.",
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

/**
 * کارت هدف ماهانه؛ مبنا دقیقاً سود خالص ماه جاری شمسی است و برچسبش
 * همین را می‌گوید. هدف تنظیم‌نشده کارت را دعوت به تنظیم می‌کند.
 */
@Composable
private fun MonthlyGoalSection(
    uiState: FinanceUiState,
    onEditGoal: () -> Unit,
) {
    val goal = uiState.monthlyGoal
    val unit = LocalCurrencyUnit.current
    val achievedText = goal.currentMonthNetProfitToman.toMoneyText(unit)
    if (!goal.isSet) {
        GoalProgressCard(
            title = "هدف سود خالص ماه جاری شمسی",
            percent = 0f,
            percentLabel = "—",
            remainingLabel = "هدفی برای این ماه تنظیم نشده است",
            message = "سود خالص ماه جاری شمسی تا امروز $achievedText است؛ " +
                "برای همین ماه هدف بگذار تا پیشرفتت را با نوار و درصد ببینی.",
            onEditGoal = onEditGoal,
        )
        return
    }
    GoalProgressCard(
        title = "هدف سود خالص ماه جاری شمسی",
        percent = goal.fraction,
        percentLabel = FinanceCalculator.formatGoalPercent(goal.percent),
        remainingLabel = if (goal.isReached) {
            "هدف این ماه کامل شد؛ هدف: ${goal.goalToman.toMoneyText(unit)}"
        } else {
            "مانده تا هدف: ${goal.remainingToman.toMoneyText(unit)} " +
                "از هدف ${goal.goalToman.toMoneyText(unit)}"
        },
        message = when {
            goal.isReached ->
                "آفرین! سود خالص ماه جاری شمسی تا امروز $achievedText " +
                    "است و به هدف رسید."
            goal.currentMonthNetProfitToman < 0 ->
                "سود خالص ماه جاری شمسی تا امروز $achievedText است؛ " +
                    "اول باید زیان این ماه جبران شود تا به هدف نزدیک شوی."
            goal.percent >= 75.0 ->
                "سود خالص ماه جاری شمسی تا امروز $achievedText است؛ " +
                    "نزدیک هدفی، ادامه بده."
            else ->
                "سود خالص ماه جاری شمسی تا امروز $achievedText است."
        },
        onEditGoal = onEditGoal,
    )
}

/**
 * دیالوگ ویرایش هدف ماهانه؛ مبلغ با واحد جاری وارد و نمایش داده
 * می‌شود و تومان صحیح ذخیره می‌شود. خالی یا صفر یعنی حذف هدف.
 */
@Composable
private fun MonthlyGoalDialog(
    currentGoalToman: Long,
    currentMonthNetProfitToman: Long,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit,
) {
    val unit = LocalCurrencyUnit.current
    var goalText by remember(currentGoalToman, unit) {
        mutableStateOf(
            if (currentGoalToman > 0) {
                currentGoalToman.toMoneyInputText(unit)
            } else {
                ""
            },
        )
    }
    var error by remember { mutableStateOf<String?>(null) }
    Dialog(onDismissRequest = onDismiss) {
        WorkshopCard {
            Text(
                text = "هدف سود خالص ماهانه",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = WorkshopColors.Ink,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "مبنای هدف، سود خالص ماه جاری شمسی است. مبلغ را " +
                    "به ${unit.label} وارد کن؛ ذخیره همیشه تومان صحیح " +
                    "است. خالی یا صفر یعنی هدف تنظیم نشده است.",
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(modifier = Modifier.height(16.dp))
            // بررسی زنده مبلغ هدف: خالی یا صفر یعنی هدف تنظیم نشده؛
            // مبلغ منفی و سرریز و ریالی غیرمضرب ۱۰ همان لحظه خطا
            // می‌گیرد و اسلایدر و درصد روی عدد نامعتبر نمی‌نشینند.
            val goalIsUnset = normalizeNumberText(goalText)
                .trimStart('0').isEmpty()
            val goalCheck = if (goalIsUnset) {
                null
            } else {
                checkMoneyInput(raw = goalText, unit = unit)
            }
            WorkshopTextField(
                label = "مبلغ هدف (${unit.label})",
                value = goalText,
                error = goalCheck?.error ?: error,
                helper = "مثلاً هدف سود خالص همین ماه شمسی را بنویس.",
                placeholder = "۰",
                keyboardType = KeyboardType.Number,
                onValueChange = { value ->
                    goalText = value
                    error = null
                },
            )
            AmountChipsRow(
                options = expenseAmountChips(emptyList()),
                unit = unit,
                onPick = { amountToman ->
                    goalText = amountToman.toMoneyInputText(unit)
                    error = null
                },
            )
            val sliderGoalToman = goalCheck?.amountToman ?: 0L
            val sliderMaxToman = maxOf(
                if (currentGoalToman > Long.MAX_VALUE / 2) currentGoalToman else currentGoalToman * 2,
                sliderGoalToman,
                currentMonthNetProfitToman.coerceAtLeast(0L),
                50_000_000L,
            )
            AmountSlider(
                label = "اسلایدر مبلغ هدف",
                amountToman = sliderGoalToman,
                maxToman = sliderMaxToman,
                unit = unit,
                helper = "با اسلایدر، درصد پیشرفت و مانده تا هدف " +
                    "همان لحظه دیده می‌شود؛ مبلغ دقیق را هم می‌توانی " +
                    "در فیلد بالا بنویسی.",
                onAmountChange = { amountToman ->
                    goalText = if (amountToman == 0L) {
                        ""
                    } else {
                        amountToman.toMoneyInputText(unit)
                    }
                    error = null
                },
            )
            val preview = FinanceCalculator.goalProgress(
                goalToman = sliderGoalToman,
                achievedToman = currentMonthNetProfitToman,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "پیشرفت با این هدف",
                        color = WorkshopColors.Muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = if (preview.isSet) {
                            FinanceCalculator.formatGoalPercent(preview.percent)
                        } else {
                            "—"
                        },
                        color = WorkshopColors.KraftDeep,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "مانده تا هدف",
                        color = WorkshopColors.Muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    if (preview.isSet) {
                        RollingMoneyText(
                            amountToman = preview.remainingToman,
                            unit = unit,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    } else {
                        Text(
                            text = "هدفی انتخاب نشده است",
                            color = WorkshopColors.Muted,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            PrimaryPillButton(
                text = "ذخیره هدف",
                enabled = goalCheck?.error == null,
                onClick = {
                    when {
                        goalIsUnset -> onSave(0L)
                        goalCheck?.error != null ->
                            error = goalCheck.error
                        else -> onSave(goalCheck?.amountToman ?: 0L)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            GhostPillButton(
                text = "انصراف",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * نمودار ماهانه دقیق فروش و خرج و سود با رسم برداری خود برنامه:
 * محور مبلغ با خط‌های راهنمای کم‌رنگ و برچسب فشرده خوانا، راهنمای
 * رنگی، خط صفر روشن برای سود منفی و مقیاس یکدست هر دو طرف خط صفر
 * تا بلندی ستون‌ها گمراه نکند. با لمس یا کشیدن افقی روی ماه‌ها، ماه
 * انتخاب‌شده برجسته می‌شود و حباب مقدار دقیق و تغییر درصدی نسبت به
 * ماه قبل و فروش و خرج و سود همان ماه با رقم غلتان زنده عوض می‌شود.
 * حرکت عمودی اسکرول فهرست می‌ماند و فقط حرکت افقی غالب روی خود
 * نمودار مصرف می‌شود تا با کشیدن بین تب‌ها قاطی نشود.
 */
@Composable
private fun MonthlyChart(points: List<MonthlyFinancePoint>) {
    val salesColor = WorkshopColors.Kraft
    val expenseColor = WorkshopColors.Danger
    val profitColor = WorkshopColors.Ok
    val lineColor = WorkshopColors.Line
    val mutedColor = WorkshopColors.Muted
    val highlightColor = WorkshopColors.KraftSoft
    val unit = LocalCurrencyUnit.current
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    // ماه جاری (آخرین نقطه) پیش‌فرض انتخاب است؛ با عوض‌شدن داده
    // انتخاب به ماه جاری برمی‌گردد تا عدد کهنه نماند.
    var selectedIndex by remember(points) {
        mutableStateOf((points.size - 1).coerceAtLeast(0))
    }
    val selectedPoint = points.getOrNull(selectedIndex)
    val previous = points.getOrNull(selectedIndex - 1)
    val maxPositive = points.maxOfOrNull {
        max(max(it.sales, it.expenses), it.profit)
    }?.coerceAtLeast(0L) ?: 0L
    val maxNegative = points.maxOfOrNull {
        max(max(-it.sales, -it.expenses), -it.profit)
    }?.coerceAtLeast(0L) ?: 0L
    val axis = remember(maxPositive, maxNegative) {
        FinanceCalculator.chartAxisScale(maxPositive, maxNegative)
    }
    // با فونت بزرگ گوشی نمودار بلندتر می‌شود تا برچسب محور و ماه‌ها
    // روی هم نیفتند و بریده نشوند.
    val chartHeight = (218f * density.fontScale.coerceIn(1f, 1.35f)).dp
    WorkshopCard {
        SectionTitle(text = "نمودار شش ماه اخیر: فروش، خرج‌ها و سود خالص")
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "روی ماه‌ها بکش یا بزن تا مقدار دقیق همان ماه را " +
                "ببینی؛ برچسب محور به ${unit.label} است.",
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            LegendDot(color = salesColor, text = "فروش")
            LegendDot(color = expenseColor, text = "خرج‌ها")
            LegendDot(color = profitColor, text = "سود خالص")
        }
        selectedPoint?.let { point ->
            Spacer(modifier = Modifier.height(12.dp))
            // حباب مقدار دقیق ماه انتخاب‌شده با تغییر سود نسبت به ماه قبل.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(WorkshopColors.Surface2)
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ماه ${point.label}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = WorkshopColors.KraftDeep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (previous == null) {
                            "ماه قبل در نمودار نیست؛ تغییر درصدی ندارد."
                        } else {
                            "سود نسبت به ماه ${previous.label}: " +
                                kpiChangeText(
                                    FinanceCalculator.changePercent(
                                        point.profit,
                                        previous.profit,
                                    ),
                                )
                        },
                        color = WorkshopColors.Muted,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (point.profit < 0) {
                            "زیان خالص"
                        } else {
                            "سود خالص"
                        },
                        color = WorkshopColors.Muted,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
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
        }
        Spacer(modifier = Modifier.height(12.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight)
                .semantics {
                    contentDescription =
                        "نمودار شش ماه اخیر: فروش، خرج‌ها و سود خالص؛ " +
                            "ستون سبز فروش، ستون قرمز خرج‌ها و ستون " +
                            "سبز یا قرمز سود خالص است و محور مبلغ " +
                            "به ${unit.label} خوانده می‌شود" +
                            (selectedPoint?.let {
                                "؛ ماه انتخاب‌شده ${it.label} با سود " +
                                    it.profit.toMoneyText(unit)
                            } ?: "")
                }
                .pointerInput(points.size) {
                    if (points.isEmpty()) return@pointerInput
                    fun indexAt(x: Float): Int {
                        // سمت چپ نمودار جای برچسب محور است و گروه‌های
                        // ماه در بقیه عرض‌اند؛ ماه قدیمی سمت راست است.
                        val axisGutter = 62.dp.toPx()
                        val plotWidth = (size.width - axisGutter)
                            .coerceAtLeast(1f)
                        val groupWidth = plotWidth / points.size
                        val fromRight = size.width - x
                        return (fromRight / groupWidth).toInt()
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
            if (points.isEmpty()) return@Canvas
            val axisGutter = 62.dp.toPx()
            val plotLeft = axisGutter
            val plotRight = size.width
            val plotWidth = (plotRight - plotLeft).coerceAtLeast(1f)
            val topY = 10.dp.toPx()
            val bottomY = size.height - 10.dp.toPx()
            val span = (axis.maxPositiveToman + axis.maxNegativeToman)
                .toFloat()
            val zeroY = if (span <= 0f) {
                (topY + bottomY) / 2f
            } else {
                topY + (bottomY - topY) *
                    (axis.maxPositiveToman.toFloat() / span)
            }
            // جای عمودی هر مبلغ با مقیاس یکدست هر دو طرف خط صفر.
            fun yFor(valueToman: Long): Float {
                if (span <= 0f) return zeroY
                val perToman = (bottomY - topY) / span
                return zeroY - valueToman.toFloat() * perToman
            }
            val groupWidth = plotWidth / points.size
            // پس‌زمینه گروه ماه انتخاب‌شده تا چشم همان ماه را دنبال کند.
            val selectedStart = plotRight - groupWidth * (selectedIndex + 1)
            drawRoundRect(
                color = highlightColor,
                topLeft = Offset(selectedStart + 2.dp.toPx(), 0f),
                size = Size(groupWidth - 4.dp.toPx(), size.height),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
            )
            // خط‌های راهنمای محور و برچسب فشرده هر خط؛ خط صفر روشن‌تر
            // و ضخیم‌تر است تا سود منفی زیر آن روشن دیده شود.
            val labelStyle = TextStyle(
                color = mutedColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            )
            axis.tickValuesToman.forEach { tick ->
                val y = yFor(tick)
                val isZero = tick == 0L
                drawLine(
                    color = lineColor.copy(alpha = if (isZero) 1f else 0.55f),
                    start = Offset(plotLeft, y),
                    end = Offset(plotRight, y),
                    strokeWidth = if (isZero) 2.5f else 1f,
                )
                val label = compactAxisMoneyText(tick, unit)
                val measured = textMeasurer.measure(
                    text = AnnotatedString(label),
                    style = labelStyle,
                    maxLines = 1,
                )
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(
                        x = (plotLeft - 6.dp.toPx() - measured.size.width)
                            .coerceAtLeast(0f),
                        y = (y - measured.size.height / 2f)
                            .coerceIn(0f, size.height - measured.size.height),
                    ),
                )
            }
            // خط راهنمای عمودی مرکز ماه انتخاب‌شده.
            val selectedCenter = selectedStart + groupWidth / 2f
            drawLine(
                color = salesColor.copy(alpha = 0.45f),
                start = Offset(selectedCenter, topY),
                end = Offset(selectedCenter, bottomY),
                strokeWidth = 1.5f,
            )
            val barWidth = groupWidth / 5f
            points.forEachIndexed { index, point ->
                // در راست‌چین ماه تازه سمت راست است؛ گروه‌ها از راست چیده می‌شوند.
                val groupStart = plotRight - groupWidth * (index + 1)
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
                    val valueY = yFor(value)
                    val barTop = minOf(zeroY, valueY)
                    val barHeight = max(minHeight, abs(zeroY - valueY))
                        .coerceAtMost(
                            if (value > 0) zeroY - topY else bottomY - zeroY,
                        )
                    drawRoundRect(
                        color = color.copy(alpha = alpha),
                        topLeft = Offset(
                            x,
                            if (value > 0) {
                                zeroY - barHeight
                            } else {
                                barTop
                            },
                        ),
                        size = Size(barWidth * 0.82f, barHeight),
                        cornerRadius = corner,
                    )
                    // نقطه سر ستون‌های ماه انتخاب‌شده برای خواندن دقیق.
                    if (index == selectedIndex) {
                        drawCircle(
                            color = color,
                            radius = 3.5.dp.toPx(),
                            center = Offset(
                                x + barWidth * 0.41f,
                                if (value > 0) {
                                    zeroY - barHeight
                                } else {
                                    zeroY + barHeight
                                },
                            ),
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 62.dp),
        ) {
            // ردیف راست‌چین از راست چیده می‌شود و گروه‌های نمودار هم
            // ماه قدیمی را سمت راست می‌گذارند؛ برچسب‌ها با همان ترتیب
            // نقاط می‌آیند تا زیر ستون خودشان باشند، نه برعکس. پدینگ
            // سمت چپ همان جای برچسب محور است.
            points.forEachIndexed { index, point ->
                Text(
                    text = point.label,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .semantics { selected = index == selectedIndex }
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
        selectedPoint?.let { point ->
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ChartMetricCell(
                    label = "فروش ${point.label}",
                    amountToman = point.sales,
                    color = salesColor,
                    changePercent = previous?.let {
                        FinanceCalculator.changePercent(point.sales, it.sales)
                    },
                    modifier = Modifier.weight(1f),
                )
                ChartMetricCell(
                    label = "خرج‌های ${point.label}",
                    amountToman = point.expenses,
                    color = expenseColor,
                    changePercent = previous?.let {
                        FinanceCalculator.changePercent(
                            point.expenses,
                            it.expenses,
                        )
                    },
                    modifier = Modifier.weight(1f),
                )
                ChartMetricCell(
                    label = if (point.profit < 0) {
                        "زیان خالص ${point.label}"
                    } else {
                        "سود خالص ${point.label}"
                    },
                    amountToman = point.profit,
                    color = if (point.profit < 0) {
                        expenseColor
                    } else {
                        profitColor
                    },
                    changePercent = previous?.let {
                        FinanceCalculator.changePercent(point.profit, it.profit)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
            if (previous != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "تغییر هر عدد نسبت به ماه ${previous.label} است؛ " +
                        "وقتی ماه قبل صفر بوده باشد تغییر درصدی ندارد.",
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

/** خانه مقدار دقیق ماه انتخاب‌شده با راهنمای رنگ و تغییر ماه قبل. */
@Composable
private fun ChartMetricCell(
    label: String,
    amountToman: Long,
    color: Color,
    changePercent: Double?,
    modifier: Modifier = Modifier,
) {
    val unit = LocalCurrencyUnit.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(WorkshopColors.Surface2)
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        RollingMoneyText(
            amountToman = amountToman,
            unit = unit,
            style = MaterialTheme.typography.bodyMedium,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = kpiChangeText(changePercent),
            style = MaterialTheme.typography.labelMedium,
            color = when {
                changePercent == null || !changePercent.isFinite() ||
                    changePercent == 0.0 -> WorkshopColors.Muted
                changePercent > 0.0 -> WorkshopColors.Ok
                else -> WorkshopColors.Danger
            },
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
        )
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

/**
 * دونات سهم دسته‌های خرج دوره با کل خرج‌های دوره وسط آن؛ برش‌ها همان
 * سهم دسته‌ها از کل خرج‌های دوره‌اند.
 */
@Composable
private fun CategoryDonutSection(uiState: FinanceUiState) {
    val unit = LocalCurrencyUnit.current
    DonutChartCard(
        title = "سهم دسته‌های خرج از کل خرج‌های ${uiState.range.label}",
        subtitle = "دسته‌ها از بزرگ‌ترین خرج مرتب‌اند؛ مبلغ و سهم " +
            "هر دسته کنار راهنمای رنگی آن است.",
        totalLabel = "کل خرج‌های دوره",
        totalValueLabel = uiState.summary.expenses.toMoneyText(unit),
        slices = uiState.categoryShares.map { share ->
            DonutSlice(
                label = share.categoryName,
                valueToman = share.amount,
            )
        },
    )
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

/**
 * وضعیت پرداخت خرج با نقطه و برچسب: نقدی و کارت‌به‌کارت پرداخت‌شده
 * است؛ چک بر اساس سررسیدش پیش‌رو، سررسید امروز یا سررسیدگذشته است.
 */
private fun expensePaymentStatus(
    expense: Expense,
): Triple<String, Color, Color> {
    if (expense.paymentType != ExpensePaymentType.CHECK) {
        return Triple(
            "پرداخت‌شده",
            WorkshopColors.OkSoft,
            WorkshopColors.Ok,
        )
    }
    val dueAt = expense.checkDueAt
        ?: return Triple("چک ثبت‌شده", WorkshopColors.WarnSoft, WorkshopColors.Warn)
    val todayStart = FinanceCalculator.startOfDayMillis(
        System.currentTimeMillis(),
    )
    val tomorrowStart = FinanceCalculator.customRange(
        todayStart,
        todayStart,
    ).endMillis
    return when {
        dueAt < todayStart -> Triple(
            "چک سررسیدگذشته",
            WorkshopColors.DangerSoft,
            WorkshopColors.Danger,
        )
        dueAt < tomorrowStart -> Triple(
            "چک سررسید امروز",
            WorkshopColors.WarnSoft,
            WorkshopColors.Warn,
        )
        else -> Triple(
            "چک پیش‌رو",
            WorkshopColors.WarnSoft,
            WorkshopColors.Warn,
        )
    }
}

/**
 * کارت خرج داشبوردی: آیکون دسته و عنوان بالا، وضعیت پرداخت با نقطه و
 * برچسب، مبلغ بزرگ و ردیف‌های شاخص/مقدار زیرش.
 */
@Composable
private fun ExpenseCard(expense: Expense, onClick: () -> Unit) {
    val unit = LocalCurrencyUnit.current
    val (statusText, statusContainer, statusContent) =
        expensePaymentStatus(expense)
    WorkshopCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ExpenseCategoryIcon(categoryName = expense.categoryName, size = 48.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = expense.categoryLabel + " · " +
                        formatPersianDate(expense.expenseAt),
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusChip(
                text = statusText,
                containerColor = statusContainer,
                contentColor = statusContent,
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "مبلغ خرج",
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(2.dp))
        RollingMoneyText(
            amountToman = expense.amount,
            unit = unit,
            style = MaterialTheme.typography.headlineSmall,
            color = WorkshopColors.Danger,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(modifier = Modifier.height(8.dp))
        DetailRow(label = "دسته خرج", value = expense.categoryLabel)
        DetailRow(
            label = "تاریخ خرج",
            value = formatPersianDate(expense.expenseAt),
        )
        DetailRow(label = "روش پرداخت", value = expense.paymentType.label)
        if (expense.paymentType == ExpensePaymentType.CHECK) {
            DetailRow(
                label = "شماره چک",
                value = expense.checkNumber?.toPersianDigits() ?: "—",
            )
            DetailRow(
                label = "سررسید چک",
                value = jalaliDisplayText(expense.checkDueAt),
            )
        }
        expense.linkLabel?.let { label ->
            DetailRow(label = "اتصال", value = label)
        }
        if (expense.isRecurring || expense.receiptPhotoPath != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (expense.isRecurring) {
                    StatusChip(
                        text = "خرج تکرارشونده ماهانه",
                        containerColor = WorkshopColors.WarnSoft,
                        contentColor = WorkshopColors.Warn,
                    )
                }
                if (expense.receiptPhotoPath != null) {
                    StatusChip(
                        text = "عکس رسید دارد",
                        containerColor = WorkshopColors.OkSoft,
                        contentColor = WorkshopColors.Ok,
                    )
                }
            }
        }
    }
}

/**
 * چرخ ماه شمسی گزارش: ماه‌ها در یک ردیف افقی قوسی حرکت می‌کنند، ماه
 * انتخاب‌شده بزرگ‌تر و سبز و ماه‌های کناری کم‌رنگ‌تر و پایین‌ترند.
 * اسکرول افقی فقط روی خود چرخ مصرف می‌شود تا اسکرول عمودی فهرست و
 * کشیدن بین تب‌ها دست نخورد؛ دکمه‌های ماه قبل و بعد هم هدف لمسی
 * ۴۸ دارند. انتخاب ماه بازه گزارش را همان ماه شمسی می‌کند.
 */
@Composable
private fun JalaliMonthWheel(
    selectedYear: Int,
    selectedMonth: Int,
    onSelectMonth: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = remember {
        FinanceCalculator.millisToJalali(System.currentTimeMillis())
    }
    // اگر ماه انتخابی با دکمه‌های ماه قبل و بعد از بازه ۳۶ ماهه دور
    // ماه جاری بیرون رفته باشد، چرخ دور همان ماه ساخته می‌شود تا
    // برچسب و جای انتخاب اشتباه نشود.
    val options = remember(
        today.year,
        today.month,
        selectedYear,
        selectedMonth,
    ) {
        FinanceCalculator.monthWheelOptionsForSelection(
            todayYear = today.year,
            todayMonth = today.month,
            selectedYear = selectedYear,
            selectedMonth = selectedMonth,
            radius = 36,
        )
    }
    val selectedIndex = FinanceCalculator.monthWheelIndex(
        options,
        selectedYear,
        selectedMonth,
    ).coerceAtLeast(0)
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (selectedIndex - 2).coerceAtLeast(0),
    )
    LaunchedEffect(selectedIndex) {
        listState.animateScrollToItem(
            (selectedIndex - 2).coerceAtLeast(0),
        )
    }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GhostPillButton(
                text = "ماه قبل",
                onClick = {
                    val (year, month) = JalaliCalendar.shiftMonth(
                        selectedYear,
                        selectedMonth,
                        -1,
                    )
                    onSelectMonth(year, month)
                },
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                // برچسب از خود ماه انتخابی است، نه از جای آن در چرخ.
                text = FinanceCalculator.monthWheelOptions(
                    selectedYear,
                    selectedMonth,
                    radius = 0,
                ).firstOrNull()?.label ?: "",
                modifier = Modifier.weight(1f),
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.width(8.dp))
            GhostPillButton(
                text = "ماه بعد",
                onClick = {
                    val (year, month) = JalaliCalendar.shiftMonth(
                        selectedYear,
                        selectedMonth,
                        1,
                    )
                    onSelectMonth(year, month)
                },
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .semantics {
                    contentDescription = "چرخ ماه شمسی گزارش"
                },
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(options, key = { "${it.year}-${it.month}" }) { option ->
                val index = FinanceCalculator.monthWheelIndex(
                    options,
                    option.year,
                    option.month,
                )
                val distance = abs(index - selectedIndex)
                val selected = distance == 0
                val targetScale = when (distance) {
                    0 -> 1f
                    1 -> 0.92f
                    else -> 0.84f
                }
                val itemScale by animateFloatAsState(
                    targetValue = targetScale,
                    animationSpec = WorkshopMotion.sectionSpec(),
                    label = "monthWheelScale",
                )
                val itemAlpha by animateFloatAsState(
                    targetValue = when (distance) {
                        0 -> 1f
                        1 -> 0.82f
                        else -> 0.58f
                    },
                    animationSpec = WorkshopMotion.sectionSpec(),
                    label = "monthWheelAlpha",
                )
                val itemOffset by animateDpAsState(
                    targetValue = when (distance) {
                        0 -> 0.dp
                        1 -> 5.dp
                        else -> 10.dp
                    },
                    animationSpec = WorkshopMotion.sectionSpec(),
                    label = "monthWheelArc",
                )
                val background by animateColorAsState(
                    targetValue = if (selected) {
                        WorkshopColors.Kraft
                    } else {
                        WorkshopColors.Surface2
                    },
                    animationSpec = WorkshopMotion.sectionSpec(),
                    label = "monthWheelBackground",
                )
                Column(
                    modifier = Modifier
                        .width(76.dp)
                        .heightIn(min = 64.dp)
                        .padding(top = itemOffset)
                        .scale(itemScale)
                        .alpha(itemAlpha)
                        .clip(RoundedCornerShape(22.dp))
                        .background(background)
                        .border(
                            1.dp,
                            if (selected) {
                                WorkshopColors.KraftDeep
                            } else {
                                WorkshopColors.GlassBorder
                            },
                            RoundedCornerShape(22.dp),
                        )
                        .semantics {
                            role = Role.Button
                            this.selected = selected
                            contentDescription =
                                "ماه گزارش ${option.label}"
                        }
                        .clickable {
                            onSelectMonth(option.year, option.month)
                        }
                        .padding(horizontal = 8.dp, vertical = 9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = option.label.substringBeforeLast(' '),
                        color = if (selected) {
                            WorkshopColors.OnKraft
                        } else {
                            WorkshopColors.Ink
                        },
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = option.year.toString().toPersianDigits(),
                        color = if (selected) {
                            WorkshopColors.OnKraft
                        } else {
                            WorkshopColors.Muted
                        },
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * تقویم شمسی حرکت‌های حساب کارگاه: هر روز نشانه خرج و دریافتی و
 * سررسید چک دارد و با لمس روز، جمع و فهرست همان روز زیر تقویم
 * دیده می‌شود. ماه تقویم با چرخ ماه همان ماه گزارش است.
 */
@Composable
private fun FinanceCalendarSection(
    uiState: FinanceUiState,
    onReportMonthChange: (Int, Int) -> Unit,
    onOpenExpense: (Long) -> Unit,
    onOpenInvoice: (Long) -> Unit,
) {
    val unit = LocalCurrencyUnit.current
    val today = remember {
        FinanceCalculator.millisToJalali(System.currentTimeMillis())
    }
    var year by remember(uiState.reportYear) {
        mutableStateOf(uiState.reportYear ?: today.year)
    }
    var month by remember(uiState.reportMonth) {
        mutableStateOf(uiState.reportMonth ?: today.month)
    }
    var selectedDay by rememberSaveable(year, month) {
        mutableStateOf(
            if (year == today.year && month == today.month) today.day else 1,
        )
    }
    val days = remember(uiState.data, year, month) {
        FinanceCalculator.calendarMonth(uiState.data, year, month)
    }
    val selected = days.firstOrNull { it.date.day == selectedDay }
        ?: days.firstOrNull()
    WorkshopCard(glass = true) {
        SectionTitle(text = "تقویم حرکت‌های حساب کارگاه")
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "نقطه قرمز خرج، نقطه سبز دریافتی و نقطه نارنجی " +
                "سررسید چک است؛ روز را لمس کن تا جمع و فهرست همان " +
                "روز دیده شود. ماه انتخابی، ماه گزارش هم هست.",
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(modifier = Modifier.height(12.dp))
        JalaliMonthWheel(
            selectedYear = year,
            selectedMonth = month,
            onSelectMonth = { selectedYear, selectedMonth ->
                year = selectedYear
                month = selectedMonth
                selectedDay = if (
                    selectedYear == today.year && selectedMonth == today.month
                ) {
                    today.day
                } else {
                    1
                }
                onReportMonthChange(selectedYear, selectedMonth)
            },
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            JALALI_WEEKDAY_NAMES.forEach { name ->
                Text(
                    text = name,
                    modifier = Modifier.weight(1f),
                    color = WorkshopColors.Muted,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        val firstWeekday = JalaliCalendar.firstWeekdayOfMonth(year, month)
        val cells: List<FinanceCalendarDay?> =
            List(firstWeekday) { null } + days
        cells.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                week.forEach { day ->
                    if (day == null) {
                        Spacer(modifier = Modifier.weight(1f).height(56.dp))
                    } else {
                        CalendarDayCell(
                            day = day,
                            selected = day.date.day == selectedDay,
                            isToday = day.date == today,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedDay = day.date.day },
                        )
                    }
                }
                repeat(7 - week.size) {
                    Spacer(modifier = Modifier.weight(1f).height(56.dp))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
        if (selected != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${selected.date.day} ${selected.date.monthName} " +
                    "${selected.date.year}".toPersianDigits(),
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalendarTotalChip(
                    label = "خرج روز",
                    amountToman = selected.expenseTotalToman,
                    color = WorkshopColors.Danger,
                    modifier = Modifier.weight(1f),
                )
                CalendarTotalChip(
                    label = "دریافتی روز",
                    amountToman = selected.receivedTotalToman,
                    color = WorkshopColors.Ok,
                    modifier = Modifier.weight(1f),
                )
            }
            if (selected.checkIncomingTotalToman > 0 ||
                selected.checkOutgoingTotalToman > 0
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CalendarTotalChip(
                        label = "چک دریافتی سررسید",
                        amountToman = selected.checkIncomingTotalToman,
                        color = WorkshopColors.Warn,
                        modifier = Modifier.weight(1f),
                    )
                    CalendarTotalChip(
                        label = "چک پرداختی سررسید",
                        amountToman = selected.checkOutgoingTotalToman,
                        color = WorkshopColors.Warn,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            if (selected.entries.isEmpty()) {
                Text(
                    text = "در این روز خرج، دریافتی یا سررسید چکی نیست.",
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                selected.entries.forEach { entry ->
                    CalendarEntryRow(
                        entry = entry,
                        unit = unit,
                        onOpenExpense = onOpenExpense,
                        onOpenInvoice = onOpenInvoice,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: FinanceCalendarDay,
    selected: Boolean,
    isToday: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val background by animateColorAsState(
        targetValue = when {
            selected -> WorkshopColors.Kraft
            day.hasActivity -> WorkshopColors.Surface2
            else -> WorkshopColors.Surface
        },
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "calendarDayBackground",
    )
    val description = buildString {
        append("${day.date.day} ${day.date.monthName}")
        if (day.expenseTotalToman > 0) append("، خرج دارد")
        if (day.receivedTotalToman > 0) append("، دریافتی دارد")
        if (day.checkIncomingTotalToman > 0 ||
            day.checkOutgoingTotalToman > 0
        ) {
            append("، سررسید چک دارد")
        }
        if (!day.hasActivity) append("، بدون حرکت")
    }.toPersianDigits()
    Column(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(background)
            .border(
                width = if (isToday) 2.dp else 1.dp,
                color = when {
                    selected -> WorkshopColors.KraftDeep
                    isToday -> WorkshopColors.KraftDeep
                    else -> WorkshopColors.Line.copy(alpha = 0.45f)
                },
                shape = RoundedCornerShape(16.dp),
            )
            .semantics {
                role = Role.Button
                this.selected = selected
                contentDescription = description
            }
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = day.date.day.toString().toPersianDigits(),
            color = if (selected) {
                WorkshopColors.OnKraft
            } else {
                WorkshopColors.Ink
            },
            fontWeight = if (selected || isToday) {
                FontWeight.ExtraBold
            } else {
                FontWeight.Bold
            },
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.height(7.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (day.expenseTotalToman > 0) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(WorkshopColors.Danger),
                )
            }
            if (day.receivedTotalToman > 0) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(WorkshopColors.Ok),
                )
            }
            if (day.checkIncomingTotalToman > 0 ||
                day.checkOutgoingTotalToman > 0
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(WorkshopColors.Warn),
                )
            }
        }
    }
}

@Composable
private fun CalendarTotalChip(
    label: String,
    amountToman: Long,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val unit = LocalCurrencyUnit.current
    Column(
        modifier = modifier
            .workshopGlass(RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        RollingMoneyText(
            amountToman = amountToman,
            unit = unit,
            color = color,
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun CalendarEntryRow(
    entry: FinanceCalendarEntry,
    unit: CurrencyUnit,
    onOpenExpense: (Long) -> Unit,
    onOpenInvoice: (Long) -> Unit,
) {
    val (label, color) = when (entry.kind) {
        FinanceCalendarEntryKind.EXPENSE -> "خرج" to WorkshopColors.Danger
        FinanceCalendarEntryKind.RECEIVED -> "دریافتی" to WorkshopColors.Ok
        FinanceCalendarEntryKind.CHECK_INCOMING ->
            "سررسید چک دریافتی" to WorkshopColors.Warn
        FinanceCalendarEntryKind.CHECK_OUTGOING ->
            "سررسید چک پرداختی" to WorkshopColors.Warn
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(WorkshopColors.Surface2)
            .border(1.dp, WorkshopColors.Line.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
            .semantics {
                role = Role.Button
                contentDescription = "$label: ${entry.title}"
            }
            .clickable {
                when {
                    entry.expenseId != null -> onOpenExpense(entry.expenseId)
                    entry.invoiceId != null -> onOpenInvoice(entry.invoiceId)
                }
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(RoundedCornerShape(50))
                .background(color),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.title,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label + (entry.checkNumber?.let {
                    " · شماره چک ${it.toPersianDigits()}"
                } ?: ""),
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        RollingMoneyText(
            amountToman = entry.amountToman,
            unit = unit,
            color = color,
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/**
 * کارت پرداخت‌های پیش‌رو: چک دریافتی و پرداختی و خرج تکرارشونده
 * سررسیدگذشته و ۳۰ روز آینده در یک فهرست تاریخ‌دار با مبلغ و روز
 * مانده؛ ثبت خرج تکرارشونده این ماه از همین کارت انجام می‌شود.
 */
@Composable
private fun UpcomingPaymentsSection(
    payments: List<UpcomingPayment>,
    onCreateRecurring: (Long) -> Unit,
) {
    val unit = LocalCurrencyUnit.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(text = "پرداخت‌های پیش‌رو")
        Text(
            text = "چک‌ها و خرج‌های تکرارشونده سررسیدگذشته و " +
                "۳۰ روز آینده، به ترتیب سررسید.",
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
        WorkshopCard(glass = true) {
            payments.forEachIndexed { index, payment ->
                if (index > 0) {
                    Spacer(modifier = Modifier.height(12.dp))
                    DashedDivider()
                    Spacer(modifier = Modifier.height(12.dp))
                }
                UpcomingPaymentRow(
                    payment = payment,
                    unit = unit,
                    onCreateRecurring = onCreateRecurring,
                )
            }
        }
    }
}

@Composable
private fun UpcomingPaymentRow(
    payment: UpcomingPayment,
    unit: CurrencyUnit,
    onCreateRecurring: (Long) -> Unit,
) {
    val kindLabel = when (payment.kind) {
        UpcomingPaymentKind.CHECK_INCOMING -> "چک دریافتی"
        UpcomingPaymentKind.CHECK_OUTGOING -> "چک پرداختی"
        UpcomingPaymentKind.RECURRING_EXPENSE -> "خرج تکرارشونده"
    }
    val daysLabel = when {
        payment.daysRemaining < 0 ->
            "${-payment.daysRemaining} روز از سررسید گذشته است"
        payment.daysRemaining == 0 -> "سررسید امروز است"
        payment.daysRemaining == 1 -> "۱ روز مانده است"
        else -> "${payment.daysRemaining} روز مانده است"
    }.toPersianDigits()
    val amountColor = if (payment.isOutgoing) {
        WorkshopColors.Danger
    } else {
        WorkshopColors.Ok
    }
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = payment.title,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "سررسید ${jalaliDisplayText(payment.dueAtMillis)}" +
                        (payment.checkNumber?.let {
                            " · شماره چک ${it.toPersianDigits()}"
                        } ?: ""),
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            RollingMoneyText(
                amountToman = payment.amountToman,
                unit = unit,
                color = amountColor,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Spacer(modifier = Modifier.height(9.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusChip(
                text = kindLabel,
                containerColor = if (payment.isOutgoing) {
                    WorkshopColors.DangerSoft
                } else {
                    WorkshopColors.OkSoft
                },
                contentColor = amountColor,
            )
            StatusChip(
                text = daysLabel,
                containerColor = if (payment.isOverdue) {
                    WorkshopColors.DangerSoft
                } else {
                    WorkshopColors.WarnSoft
                },
                contentColor = if (payment.isOverdue) {
                    WorkshopColors.Danger
                } else {
                    WorkshopColors.Warn
                },
            )
        }
        if (payment.kind == UpcomingPaymentKind.RECURRING_EXPENSE) {
            Spacer(modifier = Modifier.height(10.dp))
            if (payment.recurringCreatedThisMonth) {
                StatusChip(
                    text = "خرج این ماه ثبت شد",
                    containerColor = WorkshopColors.OkSoft,
                    contentColor = WorkshopColors.Ok,
                )
            } else if (payment.recurringDefinitionId != null) {
                PrimaryPillButton(
                    text = "ثبت خرج این ماه",
                    icon = Icons.Filled.Refresh,
                    onClick = {
                        onCreateRecurring(payment.recurringDefinitionId)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
