package ir.ramin00542.boxmaking.feature.templates.presentation.edit

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSheetDragHandle
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.templates.data.repository.AddCustomOptionResult
import ir.ramin00542.boxmaking.feature.templates.data.repository.CustomOptionItem
import ir.ramin00542.boxmaking.feature.templates.data.repository.RenameCustomOptionResult
import ir.ramin00542.boxmaking.feature.templates.data.repository.normalizeCustomOptionValue
import kotlinx.coroutines.launch

/**
 * ردیف کشیدنی گزینه: در راست‌چین کشیدن راست‌به‌چپ (StartToEnd) حذف و
 * چپ‌به‌راست (EndToStart) ویرایش است. ردیف خودش بسته نمی‌شود و سر
 * جایش برمی‌گردد؛ حذف واقعی از داده می‌آید و تأیید حذف گزینه
 * استفاده‌شده پیش از آن گرفته می‌شود.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SwipeableBoxTypeOptionRow(
    item: CustomOptionItem,
    selected: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var lastActionAt by remember(item.id) { mutableStateOf(0L) }
    fun runAction(action: () -> Unit) {
        val now = System.currentTimeMillis()
        if (now - lastActionAt > 600L) {
            lastActionAt = now
            action()
        }
    }
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> runAction(onDelete)
                SwipeToDismissBoxValue.EndToStart -> runAction(onEdit)
                SwipeToDismissBoxValue.Settled -> Unit
            }
            false
        },
        positionalThreshold = { distance -> distance * 0.32f },
    )
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val isDelete = direction == SwipeToDismissBoxValue.StartToEnd
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (isDelete) {
                            WorkshopColors.DangerSoft
                        } else {
                            WorkshopColors.KraftSoft
                        },
                    )
                    .padding(horizontal = 20.dp),
                contentAlignment = if (isDelete) {
                    Alignment.CenterStart
                } else {
                    Alignment.CenterEnd
                },
            ) {
                if (direction != SwipeToDismissBoxValue.Settled) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isDelete) {
                                Icons.Filled.Delete
                            } else {
                                Icons.Filled.Edit
                            },
                            contentDescription = null,
                            tint = if (isDelete) {
                                WorkshopColors.Danger
                            } else {
                                WorkshopColors.KraftDeep
                            },
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isDelete) "حذف" else "ویرایش",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isDelete) {
                                WorkshopColors.Danger
                            } else {
                                WorkshopColors.KraftDeep
                            },
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        },
    ) {
        BoxTypeOptionRow(
            text = item.value,
            selected = selected,
            badge = null,
            onClick = onClick,
            modifier = Modifier.semantics {
                // ویرایش و حذف فقط با کشیدن نباشد؛ برای دسترس‌پذیری هم هست.
                customActions = listOf(
                    CustomAccessibilityAction("ویرایش گزینه") {
                        onEdit()
                        true
                    },
                    CustomAccessibilityAction("حذف گزینه") {
                        onDelete()
                        true
                    },
                )
            },
        )
    }
}
