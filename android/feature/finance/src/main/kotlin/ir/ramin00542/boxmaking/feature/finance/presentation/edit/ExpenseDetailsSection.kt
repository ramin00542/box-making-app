package ir.ramin00542.boxmaking.feature.finance.presentation.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.feature.finance.domain.model.BLADE_CATEGORY_NAME
import ir.ramin00542.boxmaking.feature.finance.domain.model.buildBladeCategoryDetail

@Composable
internal fun ExpenseDetailsSection(
    uiState: ExpenseEditUiState,
    categoryNames: List<String>,
    effectiveCategoryName: String,
    onUpdate: ((ExpenseEditUiState) -> ExpenseEditUiState) -> Unit,
    onOpenBladeSheet: () -> Unit,
) {
    FormSection(title = "مشخصات خرج") {
        WorkshopTextField(
            label = "عنوان خرج *",
            value = uiState.title,
            error = uiState.fieldErrors["title"],
            placeholder = "مثلاً خرید مقوای سه‌لا…",
            onValueChange = { value -> onUpdate { it.copy(title = value) } },
        )
        WorkshopDropdown(
            label = "دسته خرج *",
            selectedText = uiState.categoryName,
            options = categoryNames,
            selectedIndex = categoryNames.indexOf(uiState.categoryName)
                .takeIf { it >= 0 },
            error = uiState.fieldErrors["category"],
            onSelectIndex = { index ->
                onUpdate {
                    it.copy(
                        categoryName = categoryNames[index],
                        newCategoryText = "",
                    )
                }
                if (categoryNames[index] == BLADE_CATEGORY_NAME) {
                    onOpenBladeSheet()
                }
            },
        )
        if (effectiveCategoryName == BLADE_CATEGORY_NAME) {
            // ردیف جزئیات دسته تیک‌دار؛ زدن آن پاپ‌آپ تیک‌های
            // تیغ و قالب و زینک را باز می‌کند.
            val bladeDetailText = buildBladeCategoryDetail(
                selected = uiState.bladeSelected,
                otherText = uiState.bladeOtherText,
            )
            Column {
                Text(
                    text = "جزئیات تیغ و قالب و زینک *",
                    style = MaterialTheme.typography.labelLarge,
                    color = WorkshopColors.Ink,
                    modifier = Modifier.padding(
                        start = 8.dp,
                        bottom = 5.dp,
                    ),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = WorkshopSizes.FieldHeight)
                        .clip(RoundedCornerShape(20.dp))
                        .background(WorkshopColors.Surface2)
                        .border(
                            1.dp,
                            if (uiState.fieldErrors
                                    .containsKey("categoryDetail")
                            ) {
                                WorkshopColors.Danger
                            } else {
                                WorkshopColors.Line
                            },
                            RoundedCornerShape(20.dp),
                        )
                        .semantics {
                            role = Role.Button
                            contentDescription =
                                "جزئیات تیغ و قالب و زینک: " +
                                    (bladeDetailText
                                        ?: "انتخاب نشده")
                        }
                        .clickable { onOpenBladeSheet() }
                        .padding(
                            horizontal = 16.dp,
                            vertical = 12.dp,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = bladeDetailText
                            ?: "تیغ، قالب یا زینک را تیک بزن…",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (bladeDetailText == null) {
                            WorkshopColors.Muted
                        } else {
                            WorkshopColors.Ink
                        },
                    )
                    Icon(
                        imageVector =
                            Icons.Filled.KeyboardArrowDown,
                        contentDescription =
                            "انتخاب جزئیات تیغ و قالب و زینک",
                        tint = WorkshopColors.Muted,
                        modifier = Modifier.size(20.dp),
                    )
                }
                uiState.fieldErrors["categoryDetail"]?.let { error ->
                    Text(
                        text = error,
                        color = WorkshopColors.Danger,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(
                            start = 8.dp,
                            top = 4.dp,
                        ),
                    )
                }
            }
        }
        WorkshopTextField(
            label = "افزودن دسته تازه",
            value = uiState.newCategoryText,
            helper = "اگر دسته خرج موردنظرت در فهرست نیست، نامش " +
                "را اینجا بنویس؛ با ذخیره خرج، دسته تازه ساخته و " +
                "برای خرج‌های بعدی هم نگه داشته می‌شود.",
            placeholder = "نام دسته خرج تازه…",
            onValueChange = { value ->
                onUpdate { it.copy(newCategoryText = value) }
            },
        )
        WorkshopDateField(
            label = "تاریخ خرج *",
            millis = uiState.expenseAtMillis,
            error = uiState.fieldErrors["expenseAt"],
            onSelect = { millis ->
                onUpdate { it.copy(expenseAtMillis = millis) }
            },
        )
    }
}
