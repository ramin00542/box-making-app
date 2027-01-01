package ir.ramin00542.boxmaking.feature.finance.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopIcons
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriod

@Composable
internal fun FinanceListFilterBar(
    uiState: FinanceUiState,
    filtersOpen: Boolean,
    customFrom: Long?,
    customTo: Long?,
    onOpenPeriodSheet: () -> Unit,
    onToggleFilters: () -> Unit,
    onCustomFromChange: (Long?) -> Unit,
    onCustomToChange: (Long?) -> Unit,
    onFiltersChange: (FinanceFilters) -> Unit,
    onClearFilters: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // فیلتر دوره و فیلترهای خرج مثل نمونه داشبورد دو کشویی
        // کوچک کنار هم‌اند؛ رفتارشان همان قبلی است: دوره از
        // برگه پایینی انتخاب می‌شود و فیلترها همان پنل قبلی را
        // باز و بسته می‌کند.
        // دو دکمه هم‌ارتفاع می‌مانند حتی وقتی متن دوره در فونت بزرگ
        // دوخطی شود؛ ردیف از بلندترینشان قد می‌گیرد.
        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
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
                onClick = onOpenPeriodSheet,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                showChevron = true,
            )
            FilterDropdownPill(
                text = if (uiState.filters.isActive) {
                    "فیلتر فعال است"
                } else {
                    "فیلترها"
                },
                contentDescription = "فیلترهای فهرست خرج‌ها",
                selected = filtersOpen || uiState.filters.isActive,
                onClick = onToggleFilters,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                emphasized = filtersOpen || uiState.filters.isActive,
                leadingIcon = WorkshopIcons.Filter,
            )
        }
        if (uiState.period == FinancePeriod.CUSTOM && uiState.reportYear == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    WorkshopDateField(
                        label = "گزارش از تاریخ",
                        millis = customFrom,
                        onSelect = onCustomFromChange,
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    WorkshopDateField(
                        label = "گزارش تا تاریخ",
                        millis = customTo,
                        onSelect = onCustomToChange,
                    )
                }
            }
        }
        if (filtersOpen) {
            // پنل فیلترهای قبلی داخل کارت مات فشرده نمونه؛ همه
            // کشویی‌ها و تاریخ‌ها و پاک‌کردن فیلترها سر جایشان‌اند.
            FinanceSectionCard {
                ExpenseFilters(
                    uiState = uiState,
                    onFiltersChange = onFiltersChange,
                    onClearFilters = onClearFilters,
                )
            }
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
}
