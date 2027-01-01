package ir.ramin00542.boxmaking.feature.templates.presentation.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField

/** بخش نگهداری قالب در کارگاه؛ از TemplateEditScreen جدا شده است. */
@Composable
internal fun TemplateEditStorageSection(
    uiState: TemplateEditUiState,
    onUpdate: ((TemplateEditUiState) -> TemplateEditUiState) -> Unit,
) {
    FormSection(title = "نگهداری در کارگاه") {
        WorkshopTextField(
            label = "محل قالب",
            value = uiState.storageLocation,
            helper = "مثل قفسه ۲، ردیف ۳، جا ۵",
            onValueChange = { value ->
                onUpdate { it.copy(storageLocation = value) }
            },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                WorkshopTextField(
                    label = "سازنده قالب",
                    value = uiState.maker,
                    onValueChange = { value ->
                        onUpdate { it.copy(maker = value) }
                    },
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                WorkshopTextField(
                    label = "هزینه ساخت (${uiState.currencyUnit.label})",
                    isMoney = true,
                    value = uiState.madeCost,
                    error = uiState.fieldErrors["madeCost"],
                    keyboardType = KeyboardType.Number,
                    onValueChange = { value ->
                        onUpdate { it.copy(madeCost = value) }
                    },
                )
            }
        }
        WorkshopTextField(
            label = "تعداد دفعات استفاده",
            value = uiState.usageCount,
            error = uiState.fieldErrors["usageCount"],
            keyboardType = KeyboardType.Number,
            onValueChange = { value -> onUpdate { it.copy(usageCount = value) } },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                WorkshopDateField(
                    label = "تاریخ ساخت قالب",
                    millis = uiState.madeAt,
                    allowClear = true,
                    helper = "روزی که قالب ساخته شده",
                    onSelect = { millis ->
                        onUpdate { it.copy(madeAt = millis) }
                    },
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                WorkshopDateField(
                    label = "آخرین استفاده",
                    millis = uiState.lastUsedAt,
                    allowClear = true,
                    helper = "آخرین باری که با قالب برش زده شد",
                    onSelect = { millis ->
                        onUpdate { it.copy(lastUsedAt = millis) }
                    },
                )
            }
        }
    }
}
