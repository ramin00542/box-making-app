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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import ir.ramin00542.boxmaking.core.common.toCompactMoneyText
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
import ir.ramin00542.boxmaking.feature.finance.domain.model.reportText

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
        ReportPeriodSheet(
            period = uiState.period,
            reportYear = uiState.reportYear,
            reportMonth = uiState.reportMonth,
            customFrom = uiState.customFrom,
            customTo = uiState.customTo,
            onDismiss = { periodSheetOpen = false },
            onSelectPeriod = { period ->
                onPeriodChange(period)
                periodSheetOpen = false
            },
            onSelectMonth = { year, month ->
                onReportMonthChange(year, month)
                periodSheetOpen = false
            },
            onSelectCustom = { from, to ->
                // هر دو سر بازه با هم اعمال می‌شود تا گزارش روی
                // بازه نیمه‌کاره نرود؛ فیلدهای زیر دکمه هم همان را
                // نشان می‌دهند.
                customFrom = from
                customTo = to
                onCustomFromChange(from)
                onCustomToChange(to)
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
                    // برچسب دکمه از همان منطق برگه دوره می‌آید تا
                    // با انتخاب واقعی هم‌خوان بماند: ماه مشخص نام
                    // ماه، بازه دلخواه هر دو تاریخش.
                    val periodLabel = reportPeriodButtonLabel(
                        period = uiState.period,
                        reportYear = uiState.reportYear,
                        reportMonth = uiState.reportMonth,
                        customFrom = uiState.customFrom,
                        customTo = uiState.customTo,
                    )
                    FilterDropdownPill(
                        text = "دوره: $periodLabel",
                        contentDescription =
                            "فیلتر دوره گزارش: $periodLabel",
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
                            DetailRow(label = "فروش فاکتور", showDivider = false) {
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
                            DetailRow(label = "فروش فاکتورهای صادرشده", showDivider = false) {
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
                            DetailRow(label = "فروش ردیف‌های قالب برش", showDivider = false) {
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
