package ir.ramin00542.boxmaking.feature.invoices.presentation.list

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.AmountWordsCaption
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.SummaryChip
import ir.ramin00542.boxmaking.core.designsystem.component.SummaryMoneyChip
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolder
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolderSelection
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType

/**
 * کادر فشرده بالای فهرست فاکتورها زیر ردیف پوشه‌ها: خط خلاصه
 * (مانده کل، شمار سند و متن وضعیت)، مبلغ به حروف و ردیف فیلترهای
 * سریع و دکمه فیلترها با پنل بازشونده‌اش. همه داخل
 * CollapsibleChrome اسکلت فهرست‌اند و با اسکرول نرم جمع می‌شوند.
 */
@Composable
internal fun ColumnScope.InvoiceListSummaryAndFilters(
    uiState: InvoiceListUiState,
    selectedFolder: InvoiceFolder?,
    statusFilter: InvoiceStatus?,
    typeFilter: InvoiceType?,
    deliveryFilter: DeliveryStatus?,
    quickFilter: InvoiceQuickFilter,
    filtersOpen: Boolean,
    onQuickFilterChange: (InvoiceQuickFilter) -> Unit,
    onToggleFilters: () -> Unit,
    onStatusFilterChange: (InvoiceStatus?) -> Unit,
    onTypeFilterChange: (InvoiceType?) -> Unit,
    onDeliveryFilterChange: (DeliveryStatus?) -> Unit,
) {
    Spacer(modifier = Modifier.height(WorkshopSizes.CompactChromeGap))
    if (!uiState.isLoading) {
        // یک خط فشرده: مانده کل، شمار سند و متن وضعیت فهرست
        // («همه سندها» یا پوشه انتخاب‌شده) کنار هم؛ متن وضعیت
        // دیگر ردیف جدا بالای کارت اول نمی‌گیرد.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(
                WorkshopSpacing.SmallGap,
            ),
        ) {
            SummaryMoneyChip(
                label = "مانده کل",
                amountToman = uiState.openRemaining,
                unit = LocalCurrencyUnit.current,
                emphasized = true,
                compact = true,
                dense = true,
            )
            SummaryChip(
                text = "${uiState.invoices.size.toPersianText()} سند",
                dense = true,
            )
            Text(
                text = when {
                    selectedFolder != null ->
                        "سندهای پوشه «${selectedFolder.name}»"
                    uiState.folderSelection ==
                        InvoiceFolderSelection.NoFolder ->
                        "سندهای بدون پوشه"
                    else -> "همه سندها"
                },
                style = MaterialTheme.typography.labelMedium,
                color = WorkshopColors.Muted,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
        // حروف مانده کل زیر چیپ خلاصه، هم‌لبه راست آن.
        AmountWordsCaption(
            amountToman = uiState.openRemaining,
            textAlign = TextAlign.Right,
        )
    }
    Spacer(modifier = Modifier.height(WorkshopSizes.CompactChromeGap))
    // فیلترهای سریع و دکمه فیلترها در یک ردیف افقی: چیپ‌ها
    // اسکرول می‌شوند و دکمه فیلترها ثابت در انتهاست؛ فیلترها
    // پیش‌فرض بسته‌اند تا صفحه اول را پر نکنند.
    val activeFilter = listOfNotNull(
        statusFilter?.label,
        typeFilter?.label,
        deliveryFilter?.label,
    ).joinToString("، ")
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            WorkshopSpacing.SmallGap,
        ),
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(
                WorkshopSpacing.SmallGap,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            InvoiceQuickFilter.entries.forEach { option ->
                QuickFilterChip(
                    text = option.label,
                    selected = option == quickFilter,
                    onClick = { onQuickFilterChange(option) },
                )
            }
        }
        GhostPillButton(
            text = if (activeFilter.isBlank()) {
                "فیلترها"
            } else {
                "فیلترها · $activeFilter"
            },
            onClick = onToggleFilters,
            icon = if (filtersOpen) {
                Icons.Filled.KeyboardArrowUp
            } else {
                Icons.Filled.KeyboardArrowDown
            },
            compact = true,
            modifier = Modifier.widthIn(max = 168.dp),
        )
    }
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
}
