package ir.ramin00542.boxmaking.feature.invoices.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.InvoiceListMode
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.AmountWordsCaption
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopIcons
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolder
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolderSelection

object InvoiceListRedesignTags {
    const val MODE_FOLDERS = "invoice_mode_folders"
    const val MODE_ALL_CARDS = "invoice_mode_all_cards"
    const val NEW_FOLDER = "invoice_new_folder"
    const val FILTERS = "invoice_filters_button"
    const val BACK_TO_FOLDERS = "invoice_back_to_folders"
}

/**
 * کادر بالای بازطراحی‌شده فهرست فاکتورها طبق نمونه تأییدشده:
 * کلید «پوشه‌ها / همه کارت‌ها»، خلاصه فشرده مانده، ردیف ابزارها
 * (کشویی پوشه، کشویی وضعیت، آیکون پوشه تازه و فیلترها) و پنل
 * فیلترهای قبلی. همه متن و دکمه‌های قبلی سر جایشان‌اند؛ فقط
 * چیدمان فشرده شده و داخل اسکرول سربرگ جمع می‌شود.
 */
@Composable
internal fun ColumnScope.InvoiceListRedesignChrome(
    uiState: InvoiceListUiState,
    selectedFolder: InvoiceFolder?,
    quickFilter: InvoiceQuickFilter,
    filtersOpen: Boolean,
    onModeChange: (InvoiceListMode) -> Unit,
    onFolderSelectionChange: (InvoiceFolderSelection) -> Unit,
    onQuickFilterChange: (InvoiceQuickFilter) -> Unit,
    onToggleFilters: () -> Unit,
    onCreateFolder: (String, (String?) -> Unit) -> Unit,
    onRenameFolder: (Long, String, (String?) -> Unit) -> Unit,
    onDeleteFolder: (Long, (Boolean) -> Unit) -> Unit,
    filtersPanel: @Composable () -> Unit,
) {
    var createOpen by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<InvoiceFolder?>(null) }
    var deleteTarget by remember { mutableStateOf<InvoiceFolder?>(null) }

    InvoiceListModeSegment(
        mode = uiState.listMode,
        onModeChange = onModeChange,
    )
    Spacer(modifier = Modifier.height(WorkshopSizes.CompactChromeGap))
    if (!uiState.isLoading) {
        InvoiceListCompactSummary(
            uiState = uiState,
            selectedFolder = selectedFolder,
        )
        Spacer(modifier = Modifier.height(WorkshopSizes.CompactChromeGap))
    }
    // ردیف ابزارها: کشویی پوشه و وضعیت هر کدام یک سهم، آیکون
    // پوشه تازه و فیلترها ثابت؛ در عرض ۳۶۰ و فونت بزرگ متن
    // کشویی‌ها بریده نمی‌شود و ردیف روی هم نمی‌افتد.
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val folderOptions = listOf("همه پوشه‌ها") +
            uiState.folders.map { it.name } + "بدون پوشه"
        val folderIndex = when (val selection = uiState.folderSelection) {
            InvoiceFolderSelection.All -> 0
            InvoiceFolderSelection.NoFolder -> folderOptions.lastIndex
            is InvoiceFolderSelection.Folder ->
                uiState.folders.indexOfFirst { it.id == selection.folderId }
                    .let { if (it < 0) 0 else it + 1 }
        }
        Box(modifier = Modifier.weight(1f)) {
            WorkshopDropdown(
                label = "پوشه‌ها",
                selectedText = folderOptions[folderIndex],
                selectedIndex = folderIndex,
                options = folderOptions,
                compact = true,
                onSelectIndex = { index ->
                    onFolderSelectionChange(
                        when {
                            index == 0 -> InvoiceFolderSelection.All
                            index == folderOptions.lastIndex ->
                                InvoiceFolderSelection.NoFolder
                            else -> InvoiceFolderSelection.Folder(
                                uiState.folders[index - 1].id,
                            )
                        },
                    )
                },
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            WorkshopDropdown(
                label = "وضعیت",
                selectedText = if (quickFilter == InvoiceQuickFilter.ALL) {
                    "همه وضعیت‌ها"
                } else {
                    quickFilter.label
                },
                selectedIndex = InvoiceQuickFilter.entries.indexOf(quickFilter),
                options = InvoiceQuickFilter.entries.map { option ->
                    if (option == InvoiceQuickFilter.ALL) {
                        "همه وضعیت‌ها"
                    } else {
                        option.label
                    }
                },
                compact = true,
                onSelectIndex = { index ->
                    onQuickFilterChange(InvoiceQuickFilter.entries[index])
                },
            )
        }
        InvoiceToolIconButton(
            icon = WorkshopIcons.FolderPlus,
            description = "پوشه تازه",
            testTag = InvoiceListRedesignTags.NEW_FOLDER,
            onClick = { createOpen = true },
        )
        InvoiceToolIconButton(
            icon = WorkshopIcons.Filter,
            description = "فیلترها",
            testTag = InvoiceListRedesignTags.FILTERS,
            selected = filtersOpen,
            onClick = onToggleFilters,
        )
    }
    if (filtersOpen) {
        Spacer(modifier = Modifier.height(WorkshopSizes.CompactChromeGap))
        filtersPanel()
    }
    // داخل یک پوشه: برگشت به فهرست پوشه‌ها و تغییر نام و حذف
    // همان پوشه، مثل قبل و بدون گم‌شدن اقدامی.
    if (selectedFolder != null) {
        Spacer(modifier = Modifier.height(WorkshopSizes.CompactChromeGap))
        if (uiState.listMode == InvoiceListMode.FOLDERS) {
            GhostPillButton(
                text = "بازگشت به پوشه‌ها",
                onClick = {
                    onFolderSelectionChange(InvoiceFolderSelection.All)
                },
                compact = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(InvoiceListRedesignTags.BACK_TO_FOLDERS),
            )
            Spacer(modifier = Modifier.height(WorkshopSizes.CompactChromeGap))
        }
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
            existingFolders = uiState.folders,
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
            existingFolders = uiState.folders,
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

/** کلید دوحالته «پوشه‌ها / همه کارت‌ها» در قاب کپسولی مشترک. */
@Composable
private fun InvoiceListModeSegment(
    mode: InvoiceListMode,
    onModeChange: (InvoiceListMode) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.Surface)
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(50))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        InvoiceModeOption(
            text = "پوشه‌ها",
            selected = mode == InvoiceListMode.FOLDERS,
            testTag = InvoiceListRedesignTags.MODE_FOLDERS,
            modifier = Modifier.weight(1f),
            onClick = { onModeChange(InvoiceListMode.FOLDERS) },
        )
        InvoiceModeOption(
            text = "همه کارت‌ها",
            selected = mode == InvoiceListMode.ALL_CARDS,
            testTag = InvoiceListRedesignTags.MODE_ALL_CARDS,
            modifier = Modifier.weight(1f),
            onClick = { onModeChange(InvoiceListMode.ALL_CARDS) },
        )
    }
}

@Composable
private fun InvoiceModeOption(
    text: String,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .heightIn(min = WorkshopSizes.CompactChipHeight)
            .clip(RoundedCornerShape(50))
            .then(
                if (selected) {
                    Modifier.background(WorkshopColors.KraftGradient)
                } else {
                    Modifier
                },
            )
            .semantics {
                role = Role.Button
                this.selected = selected
                contentDescription = text
            }
            .clickable { onClick() }
            .testTag(testTag)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) {
                WorkshopColors.OnKraft
            } else {
                WorkshopColors.Ink
            },
            fontWeight = FontWeight.ExtraBold,
            maxLines = 2,
            textAlign = TextAlign.Center,
        )
    }
}

/** دکمه آیکونی مربعی گرد ردیف ابزارها با هدف لمسی کامل. */
@Composable
private fun InvoiceToolIconButton(
    icon: ImageVector,
    description: String,
    testTag: String,
    selected: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(WorkshopSizes.CompactChipHeight)
            .clip(RoundedCornerShape(14.dp))
            .then(
                if (selected) {
                    Modifier.background(WorkshopColors.KraftGradient)
                } else {
                    Modifier
                        .background(WorkshopColors.Surface)
                        .border(
                            1.dp,
                            WorkshopColors.Line,
                            RoundedCornerShape(14.dp),
                        )
                },
            )
            .semantics {
                role = Role.Button
                this.selected = selected
                contentDescription = description
            }
            .clickable { onClick() }
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) {
                WorkshopColors.OnKraft
            } else {
                WorkshopColors.Ink
            },
            modifier = Modifier.size(22.dp),
        )
    }
}

