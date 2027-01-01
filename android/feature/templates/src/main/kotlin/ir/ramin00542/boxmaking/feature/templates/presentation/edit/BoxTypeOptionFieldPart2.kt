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

@Composable
internal fun BoxTypeOptionSheet(
    label: String,
    emptyListText: String,
    addPlaceholderText: String,
    allowClear: Boolean,
    clearText: String,
    selectedValue: String,
    options: List<CustomOptionItem>?,
    onSelect: (String) -> Unit,
    onAddOption: suspend (String) -> AddCustomOptionResult,
    onRenameOption: suspend (Long, String) -> RenameCustomOptionResult,
    onCountOptionUsage: suspend (String) -> Int,
    onDeleteOption: suspend (Long) -> Boolean,
    onSelectedValueRenamed: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val loadedOptions = options.orEmpty()
    var addText by remember { mutableStateOf("") }
    var addError by remember { mutableStateOf<String?>(null) }
    var adding by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<CustomOptionItem?>(null) }
    var editText by remember { mutableStateOf("") }
    var editError by remember { mutableStateOf<String?>(null) }
    var savingEdit by remember { mutableStateOf(false) }
    var sheetMessage by remember { mutableStateOf<String?>(null) }
    // حذف گزینه استفاده‌شده تا تأیید کاربر نگه داشته می‌شود.
    var pendingDelete by remember { mutableStateOf<Pair<CustomOptionItem, Int>?>(null) }

    fun requestDelete(item: CustomOptionItem) {
        scope.launch {
            val usageCount = onCountOptionUsage(item.value)
            if (usageCount > 0) {
                pendingDelete = item to usageCount
            } else if (!onDeleteOption(item.id)) {
                sheetMessage = "حذف گزینه انجام نشد؛ دوباره تلاش کن."
            } else {
                sheetMessage = null
                if (editingItem?.id == item.id) editingItem = null
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "گزینه‌ها را خودت می‌سازی؛ یک بار اضافه کن، همیشه می‌ماند. " +
                "برای ویرایش به راست بکش، برای حذف به چپ بکش.",
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
        )
        Spacer(modifier = Modifier.height(14.dp))

        if (options == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator(
                    color = WorkshopColors.KraftDeep,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "در حال خواندن گزینه‌ها…",
                    color = WorkshopColors.Muted,
                )
            }
        } else {
            if (isOrphanBoxTypeValue(selectedValue, loadedOptions)) {
                // مقدار ذخیره‌شده قالب که در لیست نیست؛ حفظ می‌شود و
                // انتخابش همان مقدار را نگه می‌دارد، کشیدنی هم نیست
                // چون ردیفی در لیست ندارد.
                BoxTypeOptionRow(
                    text = selectedValue,
                    selected = true,
                    badge = "مقدار فعلی قالب",
                    onClick = { onSelect(selectedValue) },
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
            if (allowClear && selectedValue.isNotBlank()) {
                // انتخاب اختیاری (مثل نوع چاپ) خالی هم می‌شود.
                BoxTypeOptionRow(
                    text = clearText,
                    selected = false,
                    badge = null,
                    onClick = { onSelect("") },
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
            if (loadedOptions.isEmpty()) {
                Text(
                    text = emptyListText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WorkshopColors.Muted,
                    modifier = Modifier.padding(vertical = 10.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 330.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(loadedOptions, key = { it.id }) { item ->
                        SwipeableBoxTypeOptionRow(
                            item = item,
                            selected = item.value == selectedValue,
                            onClick = { onSelect(item.value) },
                            onEdit = {
                                editingItem = item
                                editText = item.value
                                editError = null
                                sheetMessage = null
                            },
                            onDelete = { requestDelete(item) },
                        )
                    }
                }
            }
        }

        sheetMessage?.let { message ->
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Danger,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        val editing = editingItem
        if (editing != null) {
            WorkshopTextField(
                label = "ویرایش گزینه",
                value = editText,
                error = editError,
                helper = "متن قالب‌های قبلی با ویرایش نام گزینه عوض نمی‌شود",
                placeholder = "نام تازه گزینه…",
                onValueChange = { value ->
                    editText = value
                    editError = null
                },
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GhostPillButton(
                    text = "انصراف",
                    onClick = {
                        editingItem = null
                        editError = null
                    },
                    modifier = Modifier.weight(1f),
                )
                PrimaryPillButton(
                    text = "ذخیره ویرایش",
                    enabled = !savingEdit,
                    onClick = {
                        val newValue = normalizeCustomOptionValue(editText)
                        when {
                            newValue.isEmpty() ->
                                editError = "نام گزینه را بنویس."
                            loadedOptions.any {
                                it.id != editing.id && it.value == newValue
                            } -> editError = "این گزینه از قبل در لیست هست."
                            newValue == editing.value -> editingItem = null
                            else -> {
                                savingEdit = true
                                scope.launch {
                                    when (val result =
                                        onRenameOption(editing.id, newValue)) {
                                        RenameCustomOptionResult.Renamed -> {
                                            editingItem = null
                                            // اگر همین گزینه روی فرم بود، فرم
                                            // نام تازه را می‌گیرد؛ قالب‌های
                                            // قبلی متن خودشان را نگه می‌دارند.
                                            if (selectedValue == editing.value) {
                                                onSelectedValueRenamed(newValue)
                                            }
                                        }
                                        RenameCustomOptionResult.Duplicate ->
                                            editError =
                                                "این گزینه از قبل در لیست هست."
                                        RenameCustomOptionResult.Blank ->
                                            editError = "نام گزینه را بنویس."
                                        is RenameCustomOptionResult.Failure ->
                                            editError = result.message
                                    }
                                    savingEdit = false
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1.4f),
                )
            }
        } else {
            WorkshopTextField(
                label = "گزینه تازه",
                value = addText,
                error = addError,
                placeholder = addPlaceholderText,
                onValueChange = { value ->
                    addText = value
                    addError = null
                },
            )
            Spacer(modifier = Modifier.height(10.dp))
            PrimaryPillButton(
                text = "افزودن و انتخاب",
                icon = Icons.Filled.Add,
                enabled = !adding,
                onClick = {
                    val newValue = normalizeCustomOptionValue(addText)
                    if (newValue.isEmpty()) {
                        addError = "نام گزینه را بنویس."
                    } else {
                        adding = true
                        scope.launch {
                            when (val result = onAddOption(newValue)) {
                                is AddCustomOptionResult.Added -> {
                                    addText = ""
                                    onSelect(result.item.value)
                                }
                                // از قبل در لیست هست؛ همان انتخاب می‌شود
                                // و ردیف تکراری ساخته نمی‌شود.
                                is AddCustomOptionResult.AlreadyExists -> {
                                    addText = ""
                                    onSelect(result.item.value)
                                }
                                AddCustomOptionResult.Blank ->
                                    addError = "نام گزینه را بنویس."
                                is AddCustomOptionResult.Failure ->
                                    addError = result.message
                            }
                            adding = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    pendingDelete?.let { (item, usageCount) ->
        ConfirmDialog(
            title = "حذف گزینه «${item.value}»؟",
            message = "این گزینه در ${usageCount.toString().toPersianDigits()} " +
                "قالب استفاده شده است. " +
                "حذفش از لیست، متن ذخیره‌شده آن قالب‌ها را تغییر نمی‌دهد " +
                "و همان مقدار روی قالب‌ها می‌ماند.",
            confirmText = "حذف کن",
            onConfirm = {
                pendingDelete = null
                scope.launch {
                    if (!onDeleteOption(item.id)) {
                        sheetMessage = "حذف گزینه انجام نشد؛ دوباره تلاش کن."
                    } else if (editingItem?.id == item.id) {
                        editingItem = null
                    }
                }
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

/** ردیف گزینه نوع جعبه با نشان انتخاب و برچسب اختیاری مقدار فعلی. */
@Composable
internal fun BoxTypeOptionRow(
    text: String,
    selected: Boolean,
    badge: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (selected) WorkshopColors.KraftSoft else WorkshopColors.Surface2,
            )
            .semantics {
                role = Role.Button
                this.selected = selected
            }
            .clickable { onClick() }
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                color = WorkshopColors.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (badge != null) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopColors.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (selected) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(WorkshopColors.KraftGradient),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "انتخاب‌شده",
                    tint = WorkshopColors.OnKraft,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
