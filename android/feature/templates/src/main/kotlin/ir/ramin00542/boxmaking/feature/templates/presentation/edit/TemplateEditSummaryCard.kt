package ir.ramin00542.boxmaking.feature.templates.presentation.edit

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateStatus
import ir.ramin00542.boxmaking.feature.templates.presentation.KpiGrid
import ir.ramin00542.boxmaking.feature.templates.presentation.KpiPanel
import ir.ramin00542.boxmaking.feature.templates.presentation.StatusDotLabel

/** کارت خلاصه زنده فرم قالب؛ از TemplateEditScreen جدا شده است. */
@Composable
internal fun TemplateEditSummaryCard(
    uiState: TemplateEditUiState,
    displayBoxType: String,
) {
    // خلاصه زنده فرم مثل کارت نمونه؛ با تایپ همان لحظه تازه می‌شود.
    WorkshopCard {
        Text(
            text = uiState.code.ifBlank { "کد قالب" },
            style = MaterialTheme.typography.labelLarge,
            color = WorkshopColors.KraftDeep,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = uiState.name.ifBlank { "نام قالب یا جعبه" },
            style = MaterialTheme.typography.headlineSmall,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(10.dp))
        StatusDotLabel(
            text = uiState.status.label,
            color = when (uiState.status) {
                TemplateStatus.ACTIVE -> WorkshopColors.Ok
                TemplateStatus.REPAIR -> WorkshopColors.Warn
                TemplateStatus.ARCHIVED -> WorkshopColors.Muted
                TemplateStatus.LOST -> WorkshopColors.Danger
            },
        )
        Spacer(modifier = Modifier.height(18.dp))
        KpiPanel {
            KpiGrid(
                items = listOf(
                    "ابعاد" to listOf(
                        uiState.lengthMm,
                        uiState.widthMm,
                        uiState.heightMm,
                    ).filter { it.isNotBlank() }
                        .joinToString("×")
                        .ifBlank { "ثبت نشده" },
                    "تیغه" to (uiState.bladeType?.label ?: "ثبت نشده"),
                    "نوع جعبه" to displayBoxType.ifBlank { "ثبت نشده" },
                    "محل نگهداری" to uiState.storageLocation
                        .ifBlank { "ثبت نشده" },
                ),
            )
        }
    }
}
