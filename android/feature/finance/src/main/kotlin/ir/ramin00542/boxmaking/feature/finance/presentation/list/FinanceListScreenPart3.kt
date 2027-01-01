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
import ir.ramin00542.boxmaking.feature.finance.domain.model.reportInsight

/**
 * کشویی کوچک فیلتر مثل نمونه داشبورد: قرص تخت با برچسب و پیکان پایین؛
 * انتخاب‌شده سبز لیمویی با متن مشکی است و نقطه وضعیت دارد تا فقط به
 * رنگ وابسته نباشد.
 */
@Composable
internal fun FilterDropdownPill(
    text: String,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            // قرص فشرده کادر بالا؛ هدف لمسی حداقل ۴۴dp می‌ماند.
            .heightIn(min = WorkshopSizes.CompactChipHeight)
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
            .padding(horizontal = 12.dp, vertical = 6.dp),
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

@Composable
internal fun ExpenseFilters(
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
internal fun trendStatus(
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
 * کارت KPI جدولی بالای داشبورد: سود خالص دوره و فروش و برگشت از
 * فروش و خرج و دریافتی با تغییر درصدی نسبت به دوره قبل هم‌طول و
 * وضعیت هرکدام.
 */
@Composable
internal fun KpiSection(uiState: FinanceUiState) {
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
    val returnsStatus = trendStatus(
        comparison.returnsChangePercent,
        increaseIsGood = false,
    )
    Column(
        modifier = Modifier.testTag(FinanceListTestTags.SUMMARY),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val insight = FinanceCalculator.reportInsight(summary)
        KpiTableCard(
            title = "خلاصه ${uiState.range.label}",
            subtitle = "تغییر هر عدد نسبت به " +
                comparison.previousRange.label +
                " است؛ فروش و سود پس از کسر برگشت و بدون مالیات و هزینه اضافی است؛ " +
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
                    label = "برگشت از فروش",
                    valueToman = summary.returnsToman,
                    changePercent = comparison.returnsChangePercent,
                    statusLabel = returnsStatus.first,
                    statusPositive = returnsStatus.second,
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
