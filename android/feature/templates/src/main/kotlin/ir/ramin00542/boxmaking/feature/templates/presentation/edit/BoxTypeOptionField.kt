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
 * مقدار پیش‌فرض قدیمی فرم قالب تازه («درب‌دار» از فهرست آماده قبلی).
 * از نسخه ۰.۱۲.۰ فهرست آماده‌ای نیست و لیست از خالی شروع می‌شود؛ این
 * مقدار فقط برای شناختن قالب تازه‌ای است که هنوز چیزی انتخاب نکرده و
 * نباید «درب‌دار» را انتخاب‌شده نشان بدهد. اگر خود کاربر «درب‌دار» را
 * به لیستش اضافه کند، گزینه عادی خودش است و نشان داده می‌شود.
 */
internal const val LEGACY_DEFAULT_BOX_TYPE = "درب‌دار"

/** گزینه «سایر» فهرست آماده قدیمی؛ متن واقعی کاربر کنارش ذخیره می‌شد. */
internal const val LEGACY_OTHER_BOX_TYPE = "سایر"

/**
 * مقدار واقعی نوع جعبه از وضعیت فرم: در مدل قدیمی وقتی گزینه «سایر»
 * بود، متن نوشته کاربر در customBoxType می‌نشست و همان ذخیره می‌شد.
 * اگر متن خالی باشد، خود «سایر» مقدار ذخیره‌شده قالب است.
 */
internal fun effectiveBoxTypeValue(boxType: String, customBoxType: String): String =
    if (boxType == LEGACY_OTHER_BOX_TYPE) {
        customBoxType.trim().ifBlank { LEGACY_OTHER_BOX_TYPE }
    } else {
        boxType.trim()
    }

/**
 * برگرداندن مقدار انتخاب‌شده به دو فیلد وضعیت فرم، طوری که ذخیره‌سازی
 * فعلی همان متن را بنویسد؛ برای خود «سایر» متن هم «سایر» می‌شود تا
 * خطای «نوع جعبه را بنویس» نگیرد و همان ذخیره شود.
 */
internal fun boxTypeFormValues(selectedValue: String): Pair<String, String> =
    if (selectedValue == LEGACY_OTHER_BOX_TYPE) {
        LEGACY_OTHER_BOX_TYPE to LEGACY_OTHER_BOX_TYPE
    } else {
        selectedValue to ""
    }

/**
 * مقداری که در فیلد نشان داده می‌شود: قالب تازه‌ای که هنوز انتخابی
 * نکرده و مقدارش همان پیش‌فرض قدیمیِ بیرون از لیست است، خالی نشان
 * داده می‌شود تا لیست واقعاً از خالی شروع شود. مقدار قالب موجود، حتی
 * اگر در لیست نباشد، حفظ و نشان داده می‌شود.
 */
internal fun displayBoxTypeValue(
    isNewTemplate: Boolean,
    effectiveValue: String,
    options: List<CustomOptionItem>,
    userChoseValue: Boolean,
): String =
    if (
        isNewTemplate &&
        !userChoseValue &&
        effectiveValue == LEGACY_DEFAULT_BOX_TYPE &&
        options.none { it.value == effectiveValue }
    ) {
        ""
    } else {
        effectiveValue
    }

/** مقدار فعلی قالب در لیست کاربر نیست و باید به‌عنوان مقدار فعلی بماند. */
internal fun isOrphanBoxTypeValue(
    value: String,
    options: List<CustomOptionItem>,
): Boolean = value.isNotBlank() && options.none { it.value == value }

/**
 * فیلد «نوع جعبه» با لیست ساخته خود کاربر: گزینه آماده‌ای از پیش نیست،
 * لیست خالی شروع می‌شود و کاربر از داخل همین انتخاب‌گر گزینه اضافه
 * می‌کند؛ یک بار اضافه می‌شود و برای همیشه می‌ماند. مدیریت لیست با
 * کشیدن است: راست‌به‌چپ حذف و چپ‌به‌راست ویرایش. حذف گزینه‌ای که در
 * قالب‌ها استفاده شده تأیید می‌خواهد و متن ذخیره‌شده قالب‌های قبلی با
 * حذف یا ویرایش گزینه تغییر نمی‌کند. اگر مقدار فعلی قالب در لیست
 * نباشد، همان مقدار حفظ و به‌عنوان «مقدار فعلی قالب» نشان داده می‌شود.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoxTypeOptionField(
    selectedValue: String,
    options: List<CustomOptionItem>?,
    error: String?,
    onSelect: (String) -> Unit,
    onAddOption: suspend (String) -> AddCustomOptionResult,
    onRenameOption: suspend (Long, String) -> RenameCustomOptionResult,
    onCountOptionUsage: suspend (String) -> Int,
    onDeleteOption: suspend (Long) -> Boolean,
    modifier: Modifier = Modifier,
    label: String = "نوع جعبه",
    /** متن فیلد وقتی چیزی انتخاب نشده است. */
    placeholderText: String = "انتخاب نوع جعبه",
    /** متن برگه وقتی لیست کاربر هنوز خالی است. */
    emptyListText: String =
        "هنوز گزینه‌ای نساخته‌ای. اولین نوع جعبه را پایین اضافه کن.",
    /** نمونه داخل فیلد افزودن گزینه تازه. */
    addPlaceholderText: String = "مثل درب‌دار، کشویی…",
    /** انتخاب اختیاری است و می‌شود خالی‌اش کرد (مثل نوع چاپ). */
    allowClear: Boolean = false,
    clearText: String = "بدون انتخاب",
    // وقتی گزینه انتخاب‌شده ویرایش نام می‌شود، مقدار فرم بدون بسته‌شدن
    // برگه تازه می‌شود تا مدیریت لیست ادامه پیدا کند.
    onSelectedValueRenamed: (String) -> Unit = onSelect,
) {
    var sheetOpen by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val loadedOptions = options.orEmpty()
    val isOrphan = options != null && isOrphanBoxTypeValue(selectedValue, loadedOptions)
    val chevronRotation by animateFloatAsState(
        targetValue = if (sheetOpen) 180f else 0f,
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "boxTypeChevron",
    )
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = WorkshopColors.Muted,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(
                start = WorkshopSpacing.FieldLabelStart,
                bottom = 7.dp,
            ),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(WorkshopSizes.FieldHeight)
                .clip(RoundedCornerShape(20.dp))
                .background(WorkshopColors.Surface2)
                .border(
                    1.dp,
                    when {
                        error != null -> WorkshopColors.Danger
                        sheetOpen -> WorkshopColors.Kraft
                        else -> Color.Transparent
                    },
                    RoundedCornerShape(20.dp),
                )
                .semantics {
                    role = Role.Button
                    contentDescription = "$label: " +
                        selectedValue.ifBlank { "انتخاب نشده" }
                }
                .clickable {
                    focusManager.clearFocus()
                    sheetOpen = true
                }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = selectedValue.ifBlank { placeholderText },
                style = MaterialTheme.typography.bodyLarge,
                color = if (selectedValue.isBlank()) {
                    WorkshopColors.Muted
                } else {
                    WorkshopColors.Ink
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = "انتخاب $label",
                tint = WorkshopColors.Muted,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(chevronRotation),
            )
        }
        if (error != null || isOrphan) Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 20.dp)
                .padding(
                    start = WorkshopSpacing.FieldLabelStart,
                    top = 4.dp,
                ),
        ) {
            when {
                error != null -> Text(
                    text = error,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopColors.Danger,
                )
                isOrphan -> Text(
                    text = "مقدار فعلی قالب",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopColors.Muted,
                )
            }
        }
    }

    if (sheetOpen) {
        val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ModalBottomSheet(
            onDismissRequest = { sheetOpen = false },
            sheetState = rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
            ),
            shape = sheetShape,
            containerColor = WorkshopColors.SheetSurface,
            scrimColor = Color.Black.copy(alpha = 0.62f),
            dragHandle = { WorkshopSheetDragHandle() },
        ) {
            BoxTypeOptionSheet(
                label = label,
                emptyListText = emptyListText,
                addPlaceholderText = addPlaceholderText,
                allowClear = allowClear,
                clearText = clearText,
                selectedValue = selectedValue,
                options = options,
                onSelect = { value ->
                    onSelect(value)
                    sheetOpen = false
                },
                onAddOption = onAddOption,
                onRenameOption = onRenameOption,
                onCountOptionUsage = onCountOptionUsage,
                onDeleteOption = onDeleteOption,
                onSelectedValueRenamed = onSelectedValueRenamed,
            )
        }
    }
}
