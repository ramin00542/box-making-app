package ir.ramin00542.boxmaking.feature.invoices.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopIcons
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSheetDragHandle
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolder
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolderSelection
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.invoiceFolderNameError

/**
 * بخش پوشه‌های بالای فهرست فاکتورها: «همه فاکتورها»، هر پوشه با
 * نام و شمار فاکتورش و «بدون پوشه» در یک ردیف لغزنده، دکمه
 * «پوشه تازه» برای ساخت پوشه با اسم دلخواه و وقتی پوشه‌ای باز
 * است تغییر نام و حذف همان پوشه. حذف با برگه تأیید یکدست برنامه
 * است و فاکتورهای پوشه حذف نمی‌شوند؛ بدون پوشه می‌شوند.
 */
@Composable
internal fun InvoiceFolderSection(
    folders: List<InvoiceFolder>,
    selection: InvoiceFolderSelection,
    totalInvoiceCount: Int,
    noFolderInvoiceCount: Int,
    onSelect: (InvoiceFolderSelection) -> Unit,
    onCreateFolder: (String, (String?) -> Unit) -> Unit,
    onRenameFolder: (Long, String, (String?) -> Unit) -> Unit,
    onDeleteFolder: (Long, (Boolean) -> Unit) -> Unit,
) {
    var createOpen by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<InvoiceFolder?>(null) }
    var deleteTarget by remember { mutableStateOf<InvoiceFolder?>(null) }
    val selectedFolder = (selection as? InvoiceFolderSelection.Folder)
        ?.let { selected -> folders.firstOrNull { it.id == selected.folderId } }

    // یک ردیف فشرده: برچسب «پوشه‌ها» ثابت، چیپ‌های پوشه در وسط
    // اسکرول افقی و «پوشه تازه» کوچک ثابت در انتها؛ هیچ‌کدام ردیف
    // جدا نمی‌گیرند تا کارت اول فاکتور بالاتر دیده شود.
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            WorkshopSpacing.SmallGap,
        ),
    ) {
        Text(
            text = "پوشه‌ها",
            style = MaterialTheme.typography.labelLarge,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(
                WorkshopSpacing.SmallGap,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            InvoiceFolderChip(
                name = "همه فاکتورها",
                invoiceCount = totalInvoiceCount,
                selected = selection == InvoiceFolderSelection.All,
                onClick = { onSelect(InvoiceFolderSelection.All) },
            )
            folders.forEach { folder ->
                InvoiceFolderChip(
                    name = folder.name,
                    invoiceCount = folder.invoiceCount,
                    selected = selection ==
                        InvoiceFolderSelection.Folder(folder.id),
                    onClick = {
                        onSelect(InvoiceFolderSelection.Folder(folder.id))
                    },
                )
            }
            InvoiceFolderChip(
                name = "بدون پوشه",
                invoiceCount = noFolderInvoiceCount,
                selected = selection == InvoiceFolderSelection.NoFolder,
                onClick = { onSelect(InvoiceFolderSelection.NoFolder) },
            )
        }
        GhostPillButton(
            text = "پوشه تازه",
            onClick = { createOpen = true },
            icon = Icons.Filled.Add,
            compact = true,
        )
    }
    if (selectedFolder != null) {
        Spacer(modifier = Modifier.height(WorkshopSizes.CompactChromeGap))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                WorkshopSpacing.SmallGap,
            ),
        ) {
            GhostPillButton(
                text = "تغییر نام پوشه",
                onClick = { renameTarget = selectedFolder },
                icon = Icons.Filled.Edit,
                compact = true,
                modifier = Modifier.weight(1f),
            )
            GhostPillButton(
                text = "حذف پوشه",
                onClick = { deleteTarget = selectedFolder },
                icon = Icons.Filled.Delete,
                compact = true,
                modifier = Modifier.weight(1f),
            )
        }
    }

    if (createOpen) {
        InvoiceFolderNameSheet(
            title = "پوشه تازه",
            message = "اسم دلخواه پوشه را بنویس، مثل «مشتری ۱»؛ " +
                "بعد فاکتورهایش را داخلش منتقل کن.",
            initialName = "",
            confirmText = "ساخت پوشه",
            existingFolders = folders,
            excludeFolderId = null,
            onConfirm = onCreateFolder,
            onDismiss = { createOpen = false },
        )
    }
    renameTarget?.let { folder ->
        InvoiceFolderNameSheet(
            title = "تغییر نام پوشه",
            message = "نام تازه پوشه «${folder.name}» را بنویس.",
            initialName = folder.name,
            confirmText = "ذخیره نام",
            existingFolders = folders,
            excludeFolderId = folder.id,
            onConfirm = { name, onResult ->
                onRenameFolder(folder.id, name, onResult)
            },
            onDismiss = { renameTarget = null },
        )
    }
    deleteTarget?.let { folder ->
        ConfirmDialog(
            title = "حذف «${folder.name}»؟",
            message = "پوشه حذف می‌شود و فاکتورهای داخلش بدون پوشه " +
                "می‌شوند؛ خود فاکتورها حذف نمی‌شوند و برگشت ندارد.",
            confirmText = "حذف کن",
            onConfirm = {
                deleteTarget = null
                onDeleteFolder(folder.id) { }
            },
            onDismiss = { deleteTarget = null },
        )
    }
}

/** چیپ یک نما یا پوشه: آیکون پوشه، نام و شمار سند؛ انتخاب‌شده لیمویی. */
@Composable
private fun InvoiceFolderChip(
    name: String,
    invoiceCount: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val contentColor = if (selected) {
        WorkshopColors.OnKraft
    } else {
        WorkshopColors.Ink
    }
    Row(
        modifier = Modifier
            // چیپ یک‌خطی فشرده؛ شمار سند کوچک کنار نام است، نه زیر آن.
            .heightIn(min = WorkshopSizes.CompactChipHeight)
            .clip(RoundedCornerShape(50))
            .then(
                if (selected) {
                    Modifier.background(WorkshopColors.KraftGradient)
                } else {
                    Modifier
                        .background(WorkshopColors.Surface)
                        .border(1.dp, WorkshopColors.Line, RoundedCornerShape(50))
                },
            )
            .semantics {
                role = Role.Button
                this.selected = selected
                contentDescription =
                    "$name، ${invoiceCount.toPersianText()} سند"
            }
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = WorkshopIcons.Folder,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "${invoiceCount.toPersianText()} سند",
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) contentColor else WorkshopColors.Muted,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

/**
 * ردیف پوشه روی کارت فاکتور: نام پوشه فعلی یا «بدون پوشه» و دکمه
 * «انتقال به پوشه»؛ کلیکش داخل کارت مصرف می‌شود و زدن بقیه کارت
 * همچنان جزئیات را باز می‌کند.
 */
@Composable
internal fun InvoiceFolderCardRow(
    folderName: String?,
    onMoveClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = WorkshopIcons.Folder,
            contentDescription = null,
            tint = WorkshopColors.Muted,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = folderName ?: "بدون پوشه",
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(50))
                .semantics { role = Role.Button }
                .clickable { onMoveClick() }
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "انتقال به پوشه",
                style = MaterialTheme.typography.labelLarge,
                color = WorkshopColors.KraftDeep,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
            )
        }
    }
}
