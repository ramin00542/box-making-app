package ir.ramin00542.boxmaking.feature.invoices.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.AmountWordsCaption
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopIcons
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolder
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolderSelection

/**
 * خلاصه فشرده: برچسب مانده و شمار سند و متن وضعیت راست، مبلغ
 * بزرگ چپ و حروف مبلغ زیر برچسب؛ مبلغ کامل است و بریده نمی‌شود.
 */
@Composable
internal fun InvoiceListCompactSummary(
    uiState: InvoiceListUiState,
    selectedFolder: InvoiceFolder?,
) {
    val remaining = when {
        selectedFolder != null ->
            uiState.folderRemaining[selectedFolder.id] ?: 0L
        uiState.folderSelection == InvoiceFolderSelection.NoFolder ->
            uiState.noFolderRemaining
        else -> uiState.openRemaining
    }
    val count = when {
        selectedFolder != null -> selectedFolder.invoiceCount
        uiState.folderSelection == InvoiceFolderSelection.NoFolder ->
            uiState.noFolderInvoiceCount
        else -> uiState.totalInvoiceCount
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(WorkshopColors.Surface)
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            WorkshopSpacing.SmallGap,
        ),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "مانده کل · ${count.toPersianText()} سند",
                style = MaterialTheme.typography.labelMedium,
                color = WorkshopColors.Muted,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
            )
            Text(
                text = when {
                    selectedFolder != null ->
                        "سندهای پوشه «${selectedFolder.name}»"
                    uiState.folderSelection ==
                        InvoiceFolderSelection.NoFolder ->
                        "سندهای بدون پوشه"
                    else -> "همه سندها"
                },
                style = MaterialTheme.typography.labelMedium,
                color = WorkshopColors.Muted,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            AmountWordsCaption(
                amountToman = remaining,
                textAlign = TextAlign.Right,
            )
        }
        RollingMoneyText(
            amountToman = remaining,
            unit = LocalCurrencyUnit.current,
            style = MaterialTheme.typography.titleMedium,
            color = WorkshopColors.KraftDeep,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

/**
 * کارت یک پوشه در نمای «پوشه‌ها»: نام و آیکون راست، شمار سند و
 * مانده چپ؛ لمسش فقط فاکتورهای همان پوشه را نشان می‌دهد.
 */
@Composable
internal fun InvoiceFolderCard(
    name: String,
    invoiceCount: Int,
    remainingToman: Long,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(WorkshopSizes.CardRadius))
            .background(WorkshopColors.Surface)
            .border(
                1.dp,
                WorkshopColors.Line,
                RoundedCornerShape(WorkshopSizes.CardRadius),
            )
            .semantics {
                role = Role.Button
                contentDescription =
                    "$name، ${invoiceCount.toPersianText()} سند"
            }
            .clickable { onClick() }
            .padding(
                horizontal = WorkshopSpacing.CardPadding,
                vertical = 14.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            WorkshopSpacing.SmallGap,
        ),
    ) {
        Icon(
            imageVector = WorkshopIcons.Folder,
            contentDescription = null,
            tint = WorkshopColors.KraftDeep,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium,
            color = WorkshopColors.KraftDeep,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${invoiceCount.toPersianText()} سند",
                style = MaterialTheme.typography.labelLarge,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
            )
            Text(
                text = "مانده ${remainingToman.toMoneyText(
                    LocalCurrencyUnit.current,
                )}",
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                textAlign = TextAlign.Left,
            )
            AmountWordsCaption(
                amountToman = remainingToman,
                textAlign = TextAlign.Left,
            )
        }
    }
}
