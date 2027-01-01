package ir.ramin00542.boxmaking.feature.invoices.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopIcons
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSheetDragHandle
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolder
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.invoiceFolderNameError

/**
 * برگه نام پوشه برای ساخت و تغییر نام؛ نام خالی یا تکراری همان‌جا
 * خطای روشن فارسی می‌گیرد و برگه باز می‌ماند.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun InvoiceFolderNameSheet(
    title: String,
    message: String,
    initialName: String,
    confirmText: String,
    existingFolders: List<InvoiceFolder>,
    excludeFolderId: Long?,
    onConfirm: (String, (String?) -> Unit) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    ModalBottomSheet(
        onDismissRequest = { if (!busy) onDismiss() },
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = WorkshopColors.SheetSurface,
        contentColor = WorkshopColors.Ink,
        scrimColor = Color.Black.copy(alpha = 0.62f),
        dragHandle = { WorkshopSheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Muted,
            )
            Spacer(modifier = Modifier.height(16.dp))
            WorkshopTextField(
                label = "نام پوشه",
                value = name,
                onValueChange = {
                    name = it
                    error = null
                },
                error = error,
                placeholder = "مثل مشتری ۱",
                imeAction = ImeAction.Done,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PrimaryPillButton(
                    text = confirmText,
                    enabled = !busy,
                    onClick = {
                        val nameError = invoiceFolderNameError(
                            name,
                            existingFolders,
                            excludeFolderId,
                        )
                        if (nameError != null) {
                            error = nameError
                        } else {
                            busy = true
                            onConfirm(name) { result ->
                                busy = false
                                if (result == null) {
                                    onDismiss()
                                } else {
                                    error = result
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                GhostPillButton(
                    text = "انصراف",
                    enabled = !busy,
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(WorkshopSizes.PrimaryButtonHeight),
                )
            }
        }
    }
}

/**
 * برگه انتقال یک فاکتور به پوشه؛ پوشه فعلی تیک دارد و «بدون پوشه»
 * فاکتور را از پوشه‌اش بیرون می‌آورد.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MoveInvoiceToFolderSheet(
    invoice: Invoice,
    folders: List<InvoiceFolder>,
    onMove: (Long?, (Boolean) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onCreateFolder: ((String, (String?) -> Unit) -> Unit)? = null,
) {
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    // پوشه تازه ساخته‌شده از فهرست زنده پوشه‌ها پیدا و فاکتور همان‌جا
    // به آن منتقل می‌شود تا کاربر برای ساخت پوشه به فهرست برنگردد.
    var pendingCreateName by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(folders, pendingCreateName) {
        val pending = pendingCreateName ?: return@LaunchedEffect
        val created = folders.firstOrNull {
            it.name.trim() == pending.trim()
        } ?: return@LaunchedEffect
        pendingCreateName = null
        onMove(created.id) { moved ->
            busy = false
            if (moved) {
                onDismiss()
            } else {
                error = "انتقال انجام نشد؛ فاکتور یا پوشه پیدا نشد."
            }
        }
    }
    ModalBottomSheet(
        onDismissRequest = { if (!busy) onDismiss() },
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = WorkshopColors.SheetSurface,
        contentColor = WorkshopColors.Ink,
        scrimColor = Color.Black.copy(alpha = 0.62f),
        dragHandle = { WorkshopSheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(
                WorkshopSpacing.SmallGap,
            ),
        ) {
            Text(
                text = "انتقال به پوشه",
                style = MaterialTheme.typography.titleMedium,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "${invoice.type.label} " +
                    "${invoice.number.toPersianDigits()} · " +
                    "${invoice.displayCustomer} داخل کدام پوشه باشد؟",
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Muted,
            )
            if (folders.isEmpty()) {
                Text(
                    text = "هنوز پوشه‌ای نساخته‌ای؛ همین‌جا با نام " +
                        "دلخواه پوشه بساز تا فاکتور داخلش برود.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WorkshopColors.Muted,
                )
            }
            MoveFolderOption(
                name = "بدون پوشه",
                selected = invoice.folderId == null,
                enabled = !busy,
                onClick = {
                    busy = true
                    onMove(null) { moved ->
                        busy = false
                        if (moved) {
                            onDismiss()
                        } else {
                            error = "انتقال انجام نشد؛ فاکتور پیدا نشد."
                        }
                    }
                },
            )
            folders.forEach { folder ->
                MoveFolderOption(
                    name = folder.name,
                    selected = invoice.folderId == folder.id,
                    enabled = !busy,
                    onClick = {
                        busy = true
                        onMove(folder.id) { moved ->
                            busy = false
                            if (moved) {
                                onDismiss()
                            } else {
                                error =
                                    "انتقال انجام نشد؛ فاکتور یا پوشه پیدا نشد."
                            }
                        }
                    },
                )
            }
            if (onCreateFolder != null) {
                WorkshopTextField(
                    label = "پوشه تازه",
                    value = newFolderName,
                    onValueChange = {
                        newFolderName = it
                        error = null
                    },
                    placeholder = "مثل مشتری ۱",
                    imeAction = ImeAction.Done,
                )
                PrimaryPillButton(
                    text = "پوشه را بساز و فاکتور را داخلش بگذار",
                    enabled = !busy,
                    onClick = {
                        val nameError = invoiceFolderNameError(
                            newFolderName,
                            folders,
                            null,
                        )
                        if (nameError != null) {
                            error = nameError
                        } else {
                            busy = true
                            pendingCreateName = newFolderName
                            onCreateFolder(newFolderName) { result ->
                                if (result != null) {
                                    busy = false
                                    pendingCreateName = null
                                    error = result
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            error?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WorkshopColors.Danger,
                    fontWeight = FontWeight.Bold,
                )
            }
            GhostPillButton(
                text = "انصراف",
                enabled = !busy,
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** یک گزینه در برگه انتقال؛ پوشه فعلی فاکتور تیک لیمویی دارد. */
@Composable
private fun MoveFolderOption(
    name: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(WorkshopColors.Surface2)
            .semantics {
                role = Role.Button
                this.selected = selected
            }
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = WorkshopIcons.Folder,
            contentDescription = null,
            tint = WorkshopColors.KraftDeep,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "پوشه فعلی",
                tint = WorkshopColors.KraftDeep,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

