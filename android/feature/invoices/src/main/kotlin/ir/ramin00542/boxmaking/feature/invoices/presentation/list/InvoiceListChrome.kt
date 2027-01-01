package ir.ramin00542.boxmaking.feature.invoices.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType

/**
 * پنل فیلترهای فهرست فاکتورها؛ پیش‌فرض بسته است و با آیکون
 * فیلترها در ردیف ابزارها باز می‌شود. هر سه کشویی قبلی
 * (وضعیت، نوع سند و وضعیت ارسال) سر جایشان‌اند.
 */
@Composable
internal fun InvoiceFiltersPanel(
    statusFilter: InvoiceStatus?,
    typeFilter: InvoiceType?,
    deliveryFilter: DeliveryStatus?,
    onStatusFilterChange: (InvoiceStatus?) -> Unit,
    onTypeFilterChange: (InvoiceType?) -> Unit,
    onDeliveryFilterChange: (DeliveryStatus?) -> Unit,
) {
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
