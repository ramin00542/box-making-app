package ir.ramin00542.boxmaking.feature.invoices.presentation.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.component.DragReorderColumn
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption

@Composable
internal fun InvoiceEditItemsSection(
    uiState: InvoiceEditUiState,
    templateOptions: List<InvoiceTemplateOption>,
    onAddRow: () -> Unit,
    onRemoveRow: (Int) -> Unit,
    onMoveRow: (Int, Int) -> Unit,
    onUpdateRow: (Int, (InvoiceItemRowState) -> InvoiceItemRowState) -> Unit,
    onPickTemplate: (Int, InvoiceTemplateOption?, String?) -> Unit,
    onShowTemplateMultiPicker: () -> Unit,
) {
    FormSection(title = "ردیف‌های کالا / خدمت") {
        uiState.fieldErrors["items"]?.let { error ->
            Text(text = error, color = WorkshopColors.Danger)
        }
        Text(
            text = "برای مرتب‌کردن ردیف‌ها، دسته کنار هر ردیف را بکش.",
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
        )
        DragReorderColumn(
            items = uiState.rows,
            itemKey = { it.rowId },
            onMove = onMoveRow,
        ) { row, index, dragHandle ->
            InvoiceRowEditor(
                currencyLabel = uiState.currencyUnit.label,
                index = index,
                row = row,
                templateOptions = templateOptions,
                error = uiState.fieldErrors["item-$index"],
                canRemove = uiState.rows.size > 1,
                dragHandle = dragHandle,
                onUpdateRow = { transform -> onUpdateRow(index, transform) },
                onPickTemplate = { template, previous ->
                    onPickTemplate(index, template, previous)
                },
                onRemove = { onRemoveRow(index) },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GhostPillButton(
                text = "افزودن ردیف",
                onClick = onAddRow,
                icon = Icons.Filled.Add,
            )
            GhostPillButton(
                text = "افزودن چند قالب",
                onClick = onShowTemplateMultiPicker,
                icon = Icons.Filled.Add,
            )
        }
    }
}
