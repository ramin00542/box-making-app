package ir.ramin00542.boxmaking.feature.finance.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.SettlementRingCard
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpensePaymentType
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.reportInsight

/**
 * کشویی دوره و دکمه فیلترها هم‌ردیف مثل نمونه مرجع: دوره باکس داخلی
 * تیره با گوشه ۱۴ و پیکان پایین در سمت چپ، فیلترها قرص مات با آیکون
 * فیلتر؛ فیلتر باز یا فعال لیمویی با متن خوانا و نقطه وضعیت است تا
 * فقط به رنگ وابسته نباشد. متن دکمه بریده نمی‌شود و در عرض ۳۶۰ و
 * فونت بزرگ دوخطی می‌شود و ردیف بلندتر می‌شود، روی هم نمی‌افتد.
 */
@Composable
internal fun FilterDropdownPill(
    text: String,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    showChevron: Boolean = false,
) {
    val shape = if (showChevron) {
        RoundedCornerShape(14.dp)
    } else {
        RoundedCornerShape(50)
    }
    Row(
        modifier = modifier
            .heightIn(min = WorkshopSizes.CompactChipHeight)
            .clip(shape)
            .background(
                when {
                    emphasized -> WorkshopColors.Kraft
                    showChevron -> WorkshopColors.Surface2
                    else -> WorkshopColors.Surface
                },
            )
            .border(1.dp, WorkshopColors.Line, shape)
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
        if (emphasized) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(WorkshopColors.OnKraft),
            )
            Spacer(modifier = Modifier.width(7.dp))
        }
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (emphasized) {
                    WorkshopColors.OnKraft
                } else {
                    WorkshopColors.Ink
                },
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            color = if (emphasized) {
                WorkshopColors.OnKraft
            } else {
                WorkshopColors.Ink
            },
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge,
            textAlign = if (showChevron) {
                TextAlign.Right
            } else {
                TextAlign.Center
            },
            modifier = if (showChevron) {
                Modifier.weight(1f)
            } else {
                Modifier
            },
        )
        if (showChevron) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = WorkshopColors.Muted,
                modifier = Modifier.size(20.dp),
            )
        }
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
 * خلاصه دوره طبق نمونه مرجع: عنوان دوره، کارت جمع‌شونده «نحوه
 * محاسبه» و شاخص‌ها (سود خالص دوره و فروش و برگشت از فروش و کل
 * خرج‌ها و دریافتی) به‌صورت فهرست داخل یک کارت با جداکننده، هرکدام
 * با مبلغ و حروف و خط تغییر و مبنای مقایسه نسبت به دوره قبل هم‌طول.
 * حلقه تسویه طلب‌ها زیر همان فهرست و داخل کارت مات خودش می‌ماند.
 * داده و منطق پول همان قبلی است؛ فقط چیدمان عوض شده است.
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
        verticalArrangement = Arrangement.spacedBy(
            WorkshopSpacing.SmallGap,
        ),
    ) {
        // عنوان خلاصه دوره با نقطه تأکید، مثل عنوان کارت‌های نمونه؛
        // برچسب بازه بلند دوخطی می‌شود و بریده نمی‌شود.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(WorkshopSpacing.SmallGap)
                    .clip(RoundedCornerShape(50))
                    .background(WorkshopColors.Kraft),
            )
            Spacer(modifier = Modifier.width(WorkshopSpacing.SmallGap))
            Text(
                text = "خلاصه ${uiState.range.label}",
                style = MaterialTheme.typography.titleLarge,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f),
            )
        }
        val insight = FinanceCalculator.reportInsight(summary)
        FinanceCalculationDetails(
            text = "تغییر هر عدد نسبت به " +
                comparison.previousRange.label +
                " است؛ فروش و سود پس از کسر برگشت و بدون مالیات و " +
                "هزینه اضافی است؛ درصد سود خالص از فروش: " +
                FinanceCalculator.formatProfitPercent(
                    summary.profitPercentBasisPoints,
                ) +
                "؛ سود خالص دوره از فروش منهای کل خرج‌های دوره " +
                "حساب شده است.",
        )
        FinanceMetricListCard(
            insightText = insight.text,
            insightPositive = insight.positive,
            metrics = listOf(
                FinanceAccountMetric(
                    label = if (summary.netProfit < 0) {
                        "زیان خالص دوره"
                    } else {
                        "سود خالص دوره"
                    },
                    valueToman = summary.netProfit,
                    changePercent = comparison.netProfitChangePercent,
                    statusLabel = profitStatus.first,
                    statusPositive = profitStatus.second,
                    amountColor = if (summary.netProfit < 0) {
                        WorkshopColors.Danger
                    } else {
                        WorkshopColors.Ok
                    },
                ),
                FinanceAccountMetric(
                    label = "فروش در دوره",
                    valueToman = summary.sales,
                    changePercent = comparison.salesChangePercent,
                    statusLabel = salesStatus.first,
                    statusPositive = salesStatus.second,
                    amountColor = WorkshopColors.Ink,
                ),
                FinanceAccountMetric(
                    label = "برگشت از فروش",
                    valueToman = summary.returnsToman,
                    changePercent = comparison.returnsChangePercent,
                    statusLabel = returnsStatus.first,
                    statusPositive = returnsStatus.second,
                    amountColor = WorkshopColors.Ink,
                ),
                FinanceAccountMetric(
                    label = "کل خرج‌ها",
                    valueToman = summary.expenses,
                    changePercent = comparison.expensesChangePercent,
                    statusLabel = expensesStatus.first,
                    statusPositive = expensesStatus.second,
                    amountColor = WorkshopColors.Ink,
                ),
                FinanceAccountMetric(
                    label = "دریافتی ثبت‌شده در دوره",
                    valueToman = summary.received,
                    changePercent = comparison.receivedChangePercent,
                    statusLabel = receivedStatus.first,
                    statusPositive = receivedStatus.second,
                    amountColor = WorkshopColors.Ink,
                ),
            ),
        )
        FinanceSectionCard {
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
}
