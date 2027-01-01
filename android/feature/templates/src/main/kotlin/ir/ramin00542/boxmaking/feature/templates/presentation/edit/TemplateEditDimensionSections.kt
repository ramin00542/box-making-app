package ir.ramin00542.boxmaking.feature.templates.presentation.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.BladeType
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField

/** بخش ابعاد تیغ‌به‌تیغ و نوع تیغه؛ از TemplateEditScreen جدا شده است. */
@Composable
internal fun TemplateEditBladeDimensionsSection(
    uiState: TemplateEditUiState,
    onUpdate: ((TemplateEditUiState) -> TemplateEditUiState) -> Unit,
) {
    FormSection(title = "تیغ به تیغ قالب (میلی‌متر)") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                WorkshopTextField(
                    label = "طول",
                    value = uiState.lengthMm,
                    error = uiState.fieldErrors["lengthMm"],
                    keyboardType = KeyboardType.Decimal,
                    onValueChange = { value ->
                        onUpdate { it.copy(lengthMm = value) }
                    },
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                WorkshopTextField(
                    label = "عرض",
                    value = uiState.widthMm,
                    error = uiState.fieldErrors["widthMm"],
                    keyboardType = KeyboardType.Decimal,
                    onValueChange = { value ->
                        onUpdate { it.copy(widthMm = value) }
                    },
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                WorkshopTextField(
                    label = "ارتفاع",
                    value = uiState.heightMm,
                    error = uiState.fieldErrors["heightMm"],
                    keyboardType = KeyboardType.Decimal,
                    onValueChange = { value ->
                        onUpdate { it.copy(heightMm = value) }
                    },
                )
            }
        }
        val bladeOptions = listOf("ثبت نشده") + BladeType.entries.map { it.label }
        WorkshopDropdown(
            label = "نوع تیغه",
            selectedText = uiState.bladeType?.label ?: "ثبت نشده",
            selectedIndex = if (uiState.bladeType == null) {
                0
            } else {
                BladeType.entries.indexOf(uiState.bladeType) + 1
            },
            options = bladeOptions,
            helper = "ضخامت تیغه قالب برش",
            onSelectIndex = { index ->
                onUpdate {
                    it.copy(
                        bladeType = if (index == 0) {
                            null
                        } else {
                            BladeType.entries[index - 1]
                        },
                    )
                }
            },
        )
    }
}

/** بخش اندازه ورق؛ از TemplateEditScreen جدا شده است. */
@Composable
internal fun TemplateEditSheetSizeSection(
    uiState: TemplateEditUiState,
    onUpdate: ((TemplateEditUiState) -> TemplateEditUiState) -> Unit,
) {
    FormSection(title = "اندازه ورق (میلی‌متر)") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                WorkshopTextField(
                    label = "عرض ورق",
                    value = uiState.sheetWidthMm,
                    error = uiState.fieldErrors["sheetWidthMm"],
                    keyboardType = KeyboardType.Decimal,
                    onValueChange = { value ->
                        onUpdate { it.copy(sheetWidthMm = value) }
                    },
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                WorkshopTextField(
                    label = "طول ورق",
                    value = uiState.sheetHeightMm,
                    error = uiState.fieldErrors["sheetHeightMm"],
                    keyboardType = KeyboardType.Decimal,
                    onValueChange = { value ->
                        onUpdate { it.copy(sheetHeightMm = value) }
                    },
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                WorkshopTextField(
                    label = "تعداد در هر ورق",
                    value = uiState.perSheet,
                    error = uiState.fieldErrors["perSheet"],
                    keyboardType = KeyboardType.Number,
                    onValueChange = { value ->
                        onUpdate { it.copy(perSheet = value) }
                    },
                )
            }
        }
    }
}
