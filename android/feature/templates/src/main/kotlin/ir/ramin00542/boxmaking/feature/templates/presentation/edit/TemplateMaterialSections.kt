package ir.ramin00542.boxmaking.feature.templates.presentation.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSegmentedSelector
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField

/**
 * بخش‌های گلاسه و سلفون فرم قالب (نسخه ۰.۱۲.۱)؛ جدا از
 * TemplateEditScreen نگه داشته می‌شوند تا آن فایل سنگین‌تر نشود.
 * همه فیلدها اختیاری‌اند و خالی‌ماندنشان یعنی «ثبت نشده».
 */
@Composable
fun TemplateGlossSection(
    uiState: TemplateEditUiState,
    onUpdate: ((TemplateEditUiState) -> TemplateEditUiState) -> Unit,
) {
    FormSection(title = "اندازه گلاسه و مقوای خریداری‌شده") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                WorkshopTextField(
                    label = "طول گلاسه (میلی‌متر)",
                    value = uiState.glossLengthMm,
                    error = uiState.fieldErrors["glossLengthMm"],
                    keyboardType = KeyboardType.Decimal,
                    onValueChange = { value ->
                        onUpdate { it.copy(glossLengthMm = value) }
                    },
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                WorkshopTextField(
                    label = "عرض گلاسه (میلی‌متر)",
                    value = uiState.glossWidthMm,
                    error = uiState.fieldErrors["glossWidthMm"],
                    keyboardType = KeyboardType.Decimal,
                    onValueChange = { value ->
                        onUpdate { it.copy(glossWidthMm = value) }
                    },
                )
            }
        }
        WorkshopTextField(
            label = "از هر گلاسه چند عدد درمی‌آید",
            value = uiState.perGloss,
            error = uiState.fieldErrors["perGloss"],
            keyboardType = KeyboardType.Number,
            onValueChange = { value ->
                onUpdate { it.copy(perGloss = value) }
            },
        )
    }
}

/**
 * بخش سلفون فرم قالب: اول دارد/ندارد انتخاب می‌شود و طول و عرض
 * سلفون فقط وقتی «دارد» است دیده می‌شود؛ ابعادش هم خالی می‌تواند
 * بماند. انتخاب‌نشده (قالب‌های قبلی) یعنی هیچ‌کدام روشن نیست.
 */
@Composable
fun TemplateCellophaneSection(
    uiState: TemplateEditUiState,
    onUpdate: ((TemplateEditUiState) -> TemplateEditUiState) -> Unit,
) {
    FormSection(title = "سلفون") {
        WorkshopSegmentedSelector(
            label = "سلفون",
            options = listOf("دارد", "ندارد"),
            // ‎-1 یعنی هنوز انتخاب نشده و هیچ نشانی دیده نمی‌شود.
            selectedIndex = when (uiState.hasCellophane) {
                true -> 0
                false -> 1
                null -> -1
            },
            onSelectIndex = { index ->
                onUpdate { it.copy(hasCellophane = index == 0) }
            },
        )
        if (uiState.hasCellophane == true) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    WorkshopTextField(
                        label = "طول سلفون (میلی‌متر)",
                        value = uiState.cellophaneLengthMm,
                        error = uiState.fieldErrors["cellophaneLengthMm"],
                        keyboardType = KeyboardType.Decimal,
                        onValueChange = { value ->
                            onUpdate { it.copy(cellophaneLengthMm = value) }
                        },
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    WorkshopTextField(
                        label = "عرض سلفون (میلی‌متر)",
                        value = uiState.cellophaneWidthMm,
                        error = uiState.fieldErrors["cellophaneWidthMm"],
                        keyboardType = KeyboardType.Decimal,
                        onValueChange = { value ->
                            onUpdate { it.copy(cellophaneWidthMm = value) }
                        },
                    )
                }
            }
        }
    }
}
