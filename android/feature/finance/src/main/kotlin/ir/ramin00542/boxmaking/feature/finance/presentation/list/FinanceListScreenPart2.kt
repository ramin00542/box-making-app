package ir.ramin00542.boxmaking.feature.finance.presentation.list

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.component.EmptyState
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.SectionTitle
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopListScaffold
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriod
import ir.ramin00542.boxmaking.feature.finance.domain.model.reportText
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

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
    onOpenWorkshop: () -> Unit = {},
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
            FinanceListFilterBar(
                uiState = uiState,
                filtersOpen = filtersOpen,
                customFrom = customFrom,
                customTo = customTo,
                onOpenPeriodSheet = { periodSheetOpen = true },
                onToggleFilters = { filtersOpen = !filtersOpen },
                onCustomFromChange = {
                    customFrom = it
                    onCustomFromChange(it)
                },
                onCustomToChange = {
                    customTo = it
                    onCustomToChange(it)
                },
                onFiltersChange = onFiltersChange,
                onClearFilters = onClearFilters,
            )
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
                item(key = "workshop-entry") {
                    PrimaryPillButton(
                        text = "تأمین‌کننده و خرید و موجودی مواد و برگشت از فروش",
                        onClick = onOpenWorkshop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(WorkshopSizes.PrimaryButtonHeight),
                    )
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
                            .height(WorkshopSizes.PrimaryButtonHeight),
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
                        OutstandingInvoiceCard(
                            invoice = invoice,
                            unit = unit,
                            onClick = { onOpenInvoice(invoice.invoiceId) },
                        )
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
                        InvoiceProfitCard(
                            profit = profit,
                            unit = unit,
                            onClick = { onOpenInvoice(profit.invoiceId) },
                        )
                    }
                }
                // گزارش‌های برتر کنار کارت‌های سود موجود؛ هیچ بخشی
                // حذف نشده و داده همان customerProfits و
                // templateProfits وضعیت صفحه است.
                item(key = "top-customers") {
                    TopCustomersCard(
                        customerProfits = uiState.customerProfits,
                        unit = unit,
                    )
                }
                item(key = "top-templates") {
                    TopTemplatesCard(
                        templateProfits = uiState.templateProfits,
                        unit = unit,
                    )
                }
                if (uiState.customerProfits.isNotEmpty()) {
                    item(key = "customer-profit-title") {
                        SectionTitle(text = "سود ناخالص مشتری‌ها (همه دوره‌ها)")
                    }
                    items(
                        uiState.customerProfits.take(10),
                        key = { "customer-profit-${it.key}" },
                    ) { profit ->
                        CustomerProfitCard(
                            profit = profit,
                            unit = unit,
                        )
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
                        TemplateProfitCard(
                            profit = profit,
                            unit = unit,
                        )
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
                        FinanceSectionCard {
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
