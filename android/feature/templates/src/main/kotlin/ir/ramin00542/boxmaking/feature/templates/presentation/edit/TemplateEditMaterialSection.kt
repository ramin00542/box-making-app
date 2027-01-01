package ir.ramin00542.boxmaking.feature.templates.presentation.edit

import androidx.compose.runtime.Composable
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.feature.templates.data.repository.AddCustomOptionResult
import ir.ramin00542.boxmaking.feature.templates.data.repository.CustomOptionItem
import ir.ramin00542.boxmaking.feature.templates.data.repository.RenameCustomOptionResult

/** بخش جنس و نوع چاپ فرم قالب؛ از TemplateEditScreen جدا شده است. */
@Composable
internal fun TemplateEditMaterialSection(
    uiState: TemplateEditUiState,
    printTypeOptions: List<CustomOptionItem>?,
    onAddPrintType: suspend (String) -> AddCustomOptionResult,
    onRenamePrintType: suspend (Long, String) -> RenameCustomOptionResult,
    onCountPrintTypeUsage: suspend (String) -> Int,
    onDeletePrintType: suspend (Long) -> Boolean,
    onUpdate: ((TemplateEditUiState) -> TemplateEditUiState) -> Unit,
) {
    FormSection(title = "جنس و چاپ (نوع چاپ)") {
        WorkshopTextField(
            label = "مقوا یا کارتن (چاپ)",
            value = uiState.material,
            onValueChange = { value -> onUpdate { it.copy(material = value) } },
        )
        // نوع چاپ لیست سفارشی کاربر است، مثل نوع جعبه: یک بار
        // اضافه می‌شود و ماندگار است؛ انتخابش اختیاری است.
        // ضخامت و چاپ و روکش قدیمی از فرم حذف شده‌اند ولی داده
        // قالب‌های قبلی در جزئیات قالب حفظ و دیده می‌شود.
        BoxTypeOptionField(
            selectedValue = uiState.printType,
            options = printTypeOptions,
            error = uiState.fieldErrors["printType"],
            onSelect = { value ->
                onUpdate { it.copy(printType = value) }
            },
            onAddOption = onAddPrintType,
            onRenameOption = onRenamePrintType,
            onCountOptionUsage = onCountPrintTypeUsage,
            onDeleteOption = onDeletePrintType,
            label = "نوع چاپ",
            placeholderText = "انتخاب نوع چاپ (اختیاری)",
            emptyListText = "هنوز گزینه‌ای نساخته‌ای. " +
                "اولین نوع چاپ را پایین اضافه کن.",
            addPlaceholderText = "مثل افست، فلکسو…",
            allowClear = true,
            clearText = "بدون نوع چاپ",
            onSelectedValueRenamed = { value ->
                onUpdate { it.copy(printType = value) }
            },
        )
    }
}
