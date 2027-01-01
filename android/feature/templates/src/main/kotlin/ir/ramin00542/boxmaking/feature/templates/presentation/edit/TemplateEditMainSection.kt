package ir.ramin00542.boxmaking.feature.templates.presentation.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.feature.templates.data.repository.AddCustomOptionResult
import ir.ramin00542.boxmaking.feature.templates.data.repository.CustomOptionItem
import ir.ramin00542.boxmaking.feature.templates.data.repository.RenameCustomOptionResult
import ir.ramin00542.boxmaking.feature.templates.domain.model.CustomerOption
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateStatus

/** بخش «مشخصات اصلی» فرم قالب؛ از TemplateEditScreen جدا شده است. */
@Composable
internal fun TemplateEditMainSection(
    uiState: TemplateEditUiState,
    customerOptions: List<CustomerOption>,
    displayBoxType: String,
    boxTypeOptions: List<CustomOptionItem>?,
    onSelectBoxType: (String) -> Unit,
    onAddBoxType: suspend (String) -> AddCustomOptionResult,
    onRenameBoxType: suspend (Long, String) -> RenameCustomOptionResult,
    onCountBoxTypeUsage: suspend (String) -> Int,
    onDeleteBoxType: suspend (Long) -> Boolean,
    onUpdate: ((TemplateEditUiState) -> TemplateEditUiState) -> Unit,
) {
    FormSection(title = "مشخصات اصلی") {
        WorkshopTextField(
            label = "کد قالب *",
            value = uiState.code,
            error = uiState.fieldErrors["code"],
            helper = "مثل D-1024؛ یکتا باشد",
            capitalization = KeyboardCapitalization.Characters,
            autoCorrectEnabled = false,
            onValueChange = { value -> onUpdate { it.copy(code = value) } },
        )
        WorkshopTextField(
            label = "نام قالب یا جعبه *",
            value = uiState.name,
            error = uiState.fieldErrors["name"],
            placeholder = "مثل جعبه درب‌دار شیرینی…",
            onValueChange = { value -> onUpdate { it.copy(name = value) } },
        )
        val selectedCustomer = customerOptions.firstOrNull { it.id == uiState.customerId }
        WorkshopDropdown(
            label = "مشتری ثبت‌شده",
            selectedText = selectedCustomer?.label
                ?: if (uiState.customerId != null) {
                    "مشتری انتخاب‌شده…"
                } else {
                    "بدون مشتری ثبت‌شده"
                },
            selectedIndex = if (uiState.customerId == null) {
                0
            } else {
                customerOptions.indexOfFirst { it.id == uiState.customerId }
                    .takeIf { it >= 0 }?.plus(1)
            },
            options = listOf("بدون مشتری ثبت‌شده") +
                customerOptions.map { it.label },
            helper = "اگر مشتری در فهرست نیست، اول از بخش مشتری‌ها ثبتش کن",
            onSelectIndex = { index ->
                val id = if (index == 0) null else customerOptions[index - 1].id
                onUpdate { it.copy(customerId = id, customerName = "") } // snapshot متن آزاد نمی‌شود
            },
        )
        WorkshopTextField(
            label = "مشتری یا برند (متن آزاد)",
            value = uiState.customerName,
            enabled = uiState.customerId == null,
            helper = if (uiState.customerId == null) {
                "فقط وقتی مشتری ثبت‌شده انتخاب نشده"
            } else {
                "مشتری ثبت‌شده انتخاب شده؛ متن آزاد استفاده نمی‌شود"
            },
            onValueChange = { value -> onUpdate { it.copy(customerName = value) } },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                BoxTypeOptionField(
                    selectedValue = displayBoxType,
                    options = boxTypeOptions,
                    error = uiState.fieldErrors["boxType"]
                        ?: uiState.fieldErrors["customBoxType"],
                    onSelect = onSelectBoxType,
                    onAddOption = onAddBoxType,
                    onRenameOption = onRenameBoxType,
                    onCountOptionUsage = onCountBoxTypeUsage,
                    onDeleteOption = onDeleteBoxType,
                    onSelectedValueRenamed = onSelectBoxType,
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                WorkshopDropdown(
                    label = "وضعیت",
                    selectedText = uiState.status.label,
                    selectedIndex = TemplateStatus.entries.indexOf(uiState.status),
                    options = TemplateStatus.entries.map { it.label },
                    onSelectIndex = { index ->
                        onUpdate {
                            it.copy(status = TemplateStatus.entries[index])
                        }
                    },
                )
            }
        }
    }
}
