package ir.ramin00542.boxmaking.feature.invoices.presentation.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSegmentedSelector
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType

@Composable
internal fun InvoiceEditDocumentSection(
    uiState: InvoiceEditUiState,
    customerOptions: List<InvoiceCustomerOption>,
    onUpdate: ((InvoiceEditUiState) -> InvoiceEditUiState) -> Unit,
    onShowCustomerPicker: () -> Unit,
) {
    FormSection(title = "مشخصات سند") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                WorkshopTextField(
                    label = "شماره سند *",
                    value = uiState.number,
                    error = uiState.fieldErrors["number"],
                    helper = "شماره بعدی خودکار پیشنهاد شده؛ قابل ویرایش است",
                    placeholder = "۱۰۰۱",
                    keyboardType = KeyboardType.Number,
                    onValueChange = { value ->
                        onUpdate { it.copy(number = value) }
                    },
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                WorkshopDropdown(
                    label = "نوع سند",
                    selectedText = uiState.type.label,
                    selectedIndex = InvoiceType.entries.indexOf(uiState.type),
                    options = InvoiceType.entries.map { it.label },
                    onSelectIndex = { index ->
                        onUpdate { it.copy(type = InvoiceType.entries[index]) }
                    },
                )
            }
        }
        val selectedCustomer =
            customerOptions.firstOrNull { it.id == uiState.customerId }
        Text(
            text = "مشتری",
            style = MaterialTheme.typography.labelLarge,
            color = WorkshopColors.Ink,
            modifier = Modifier.padding(start = 8.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(WorkshopColors.Surface2)
                .border(1.dp, WorkshopColors.Line, RoundedCornerShape(24.dp))
                .clickable { onShowCustomerPicker() }
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = selectedCustomer?.label
                    ?: uiState.customerName.ifBlank { "بدون مشتری" },
                style = MaterialTheme.typography.bodyLarge,
                color = WorkshopColors.Ink,
                modifier = Modifier.weight(1f),
            )
            Text(text = "انتخاب", color = WorkshopColors.KraftDeep)
        }
        Text(
            text = "جستجو با نام و موبایل؛ مشتری عمومی و افزودن سریع هم هست",
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
            modifier = Modifier.padding(start = 8.dp),
        )
        WorkshopTextField(
            label = "مشتری (متن آزاد)",
            value = uiState.customerName,
            enabled = uiState.customerId == null,
            helper = if (uiState.customerId == null) {
                "فقط وقتی مشتری ثبت‌شده انتخاب نشده"
            } else {
                "مشتری ثبت‌شده انتخاب شده؛ متن آزاد استفاده نمی‌شود"
            },
            placeholder = "نام مشتری…",
            onValueChange = { value ->
                onUpdate { it.copy(customerName = value) }
            },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                WorkshopDateField(
                    label = "تاریخ صدور *",
                    millis = uiState.issuedAtMillis,
                    error = uiState.fieldErrors["issuedAt"],
                    helper = "از تقویم شمسی انتخاب کن",
                    onSelect = { millis ->
                        if (millis != null) {
                            onUpdate { it.copy(issuedAtMillis = millis) }
                        }
                    },
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                WorkshopDateField(
                    label = "تاریخ سررسید",
                    millis = uiState.dueAtMillis,
                    error = uiState.fieldErrors["dueAt"],
                    helper = "اختیاری؛ از تقویم انتخاب کن",
                    allowClear = true,
                    onSelect = { millis ->
                        onUpdate { it.copy(dueAtMillis = millis) }
                    },
                )
            }
        }
        WorkshopDropdown(
            label = "وضعیت",
            selectedText = uiState.statusChoice.label,
            selectedIndex = InvoiceStatus.choices.indexOf(uiState.statusChoice)
                .takeIf { it >= 0 },
            options = InvoiceStatus.choices.map { it.label },
            helper = "پرداخت‌شده و مانده‌دار از مبلغ پرداخت خودکار حساب می‌شود",
            onSelectIndex = { index ->
                onUpdate { it.copy(statusChoice = InvoiceStatus.choices[index]) }
            },
        )
        WorkshopSegmentedSelector(
            label = "وضعیت ارسال",
            options = DeliveryStatus.entries.map { it.label },
            selectedIndex = DeliveryStatus.entries.indexOf(uiState.deliveryStatus),
            onSelectIndex = { index ->
                onUpdate { it.copy(deliveryStatus = DeliveryStatus.entries[index]) }
            },
        )
        uiState.fieldErrors["deliveryStatus"]?.let { deliveryError ->
            Text(text = deliveryError, color = WorkshopColors.Danger)
        }
    }
}
