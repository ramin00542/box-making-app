package ir.ramin00542.boxmaking.feature.finance.presentation.edit

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.SheetValue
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.checkMoneyInput
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.AmountChipsRow
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSheetDragHandle
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.ExpenseCategoryIcon
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.PillSearchField
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.SaveButtonState
import ir.ramin00542.boxmaking.core.designsystem.component.StatusChip
import ir.ramin00542.boxmaking.core.designsystem.component.WORKSHOP_RECEIPT_PHOTO_HELPER
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.expenseAmountChips
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopPhotoField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSegmentedSelector
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.component.CollapsibleChrome
import ir.ramin00542.boxmaking.core.designsystem.component.ScrollChromeContainer
import ir.ramin00542.boxmaking.core.designsystem.component.FloatingSaveButton
import ir.ramin00542.boxmaking.core.designsystem.component.FloatingSaveBottomPadding
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.finance.domain.model.BLADE_CATEGORY_NAME
import ir.ramin00542.boxmaking.feature.finance.domain.model.BLADE_CATEGORY_OPTIONS
import ir.ramin00542.boxmaking.feature.finance.domain.model.BLADE_CATEGORY_OTHER
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpensePaymentType
import ir.ramin00542.boxmaking.feature.finance.domain.model.buildBladeCategoryDetail
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceLinkOption

/**
 * پاپ‌آپ تیک‌های دسته «تیغ و قالب و زینک»: فقط هر کدام از تیغ و
 * قالب و زینک جدا تیک می‌خورد و گزینه «سایر» برای انتخاب تازه
 * نیست. اگر خرج قدیمی «سایر» با متن داشته باشد، همان متن فقط
 * خواندنی دیده و در تأیید حفظ می‌شود تا گم نشود. برگه مات است و
 * با لمس بیرون و برگشت و دکمه انصراف بدون تغییر بسته می‌شود؛
 * تأیید وقتی فعال است که دست‌کم یک تیک یا جزئیات قدیمی باشد.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BladeCategorySheet(
    selected: Set<String>,
    otherText: String,
    onDismiss: () -> Unit,
    onConfirm: (Set<String>, String) -> Unit,
) {
    var picked by remember(selected) { mutableStateOf(selected) }
    // متن «سایر» فقط یادگار خرج قدیمی است و دست‌نخورده برمی‌گردد.
    val legacyOther = BLADE_CATEGORY_OTHER in selected
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = WorkshopColors.SheetSurface,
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
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = BLADE_CATEGORY_NAME,
                style = MaterialTheme.typography.titleMedium,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "هر کدام را که این خرج برایش است تیک بزن؛ " +
                    "می‌تواند چند تا با هم باشد.",
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodyMedium,
            )
            BLADE_CATEGORY_OPTIONS
                .forEach { option ->
                    val checked = option in picked
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (checked) {
                                    WorkshopColors.KraftSoft
                                } else {
                                    WorkshopColors.Surface2
                                },
                            )
                            .border(
                                1.dp,
                                if (checked) {
                                    WorkshopColors.Kraft
                                } else {
                                    WorkshopColors.Line
                                },
                                RoundedCornerShape(20.dp),
                            )
                            .semantics {
                                role = Role.Checkbox
                                this.selected = checked
                                contentDescription = option
                            }
                            .clickable {
                                picked = if (checked) {
                                    picked - option
                                } else {
                                    picked + option
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                picked = if (isChecked) {
                                    picked + option
                                } else {
                                    picked - option
                                }
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = WorkshopColors.Kraft,
                                checkmarkColor = WorkshopColors.OnKraft,
                                uncheckedColor = WorkshopColors.Muted,
                            ),
                        )
                        Text(
                            text = option,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge,
                            color = WorkshopColors.Ink,
                            fontWeight = if (checked) {
                                FontWeight.ExtraBold
                            } else {
                                FontWeight.Medium
                            },
                        )
                    }
                }
            if (legacyOther) {
                Text(
                    text = "جزئیات قدیمی این خرج: " +
                        if (otherText.isBlank()) {
                            BLADE_CATEGORY_OTHER
                        } else {
                            "$BLADE_CATEGORY_OTHER: $otherText"
                        } +
                        "؛ با ویرایش حفظ می‌شود.",
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
            }
            if (picked.isEmpty()) {
                Text(
                    text = "دست‌کم یکی از تیغ، قالب یا زینک را تیک بزن.",
                    color = WorkshopColors.Danger,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            PrimaryPillButton(
                text = "تأیید جزئیات",
                onClick = { onConfirm(picked, otherText.trim()) },
                enabled = picked.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            )
            GhostPillButton(
                text = "انصراف",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * چیپ دسته پرتکرار یا اخیر زیر مبلغ: آیکون دسته و نامش، انتخاب‌شده
 * سبز با متن روی سبز و هدف لمسی دست‌کم ۴۸؛ رنگ با منحنی Carbon عوض
 * می‌شود و وضعیت انتخاب فقط به رنگ وابسته نیست و در semantics هم هست.
 */
@Composable
internal fun FrequentCategoryChip(
    categoryName: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            WorkshopColors.Kraft
        } else {
            WorkshopColors.Surface2
        },
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "frequentCategoryChipContainer-$categoryName",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            WorkshopColors.OnKraft
        } else {
            WorkshopColors.Ink
        },
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "frequentCategoryChipContent-$categoryName",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            WorkshopColors.Kraft
        } else {
            WorkshopColors.Line
        },
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "frequentCategoryChipBorder-$categoryName",
    )
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(50))
            .semantics(mergeDescendants = true) {
                role = Role.Button
                this.selected = selected
                contentDescription = "دسته خرج $categoryName"
            }
            .clickable { onClick() }
            .padding(start = 7.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ExpenseCategoryIcon(categoryName = categoryName, size = 32.dp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = categoryName,
            color = contentColor,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
        )
    }
}

/** انتخاب اتصال با برگه پایینی جستجوشونده؛ گزینه اول «بدون اتصال» است. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SearchableLinkSelector(
    label: String,
    selectedText: String,
    options: List<FinanceLinkOption>,
    selectedId: Long?,
    onSelect: (FinanceLinkOption?) -> Unit,
) {
    var sheetOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = WorkshopColors.Ink,
            modifier = Modifier.padding(start = 8.dp, bottom = 5.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(WorkshopSizes.FieldHeight)
                .clip(RoundedCornerShape(20.dp))
                .background(WorkshopColors.Surface)
                .border(1.5.dp, WorkshopColors.Line, RoundedCornerShape(20.dp))
                .semantics {
                    role = Role.Button
                    contentDescription = "$label: $selectedText"
                }
                .clickable {
                    query = ""
                    sheetOpen = true
                }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = selectedText,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = if (selectedId == null) {
                    WorkshopColors.Muted
                } else {
                    WorkshopColors.Ink
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = "انتخاب $label",
                tint = WorkshopColors.KraftDeep,
            )
        }
    }
    if (sheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { sheetOpen = false },
            sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = WorkshopColors.SheetSurface,
            scrimColor = Color.Black.copy(alpha = 0.62f),
            dragHandle = { WorkshopSheetDragHandle() },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "انتخاب $label",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                PillSearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "جستجو در گزینه‌ها…",
                )
                val filtered = options.filter { option ->
                    query.isBlank() ||
                        option.label.contains(query, ignoreCase = true) ||
                        option.subLabel.contains(query, ignoreCase = true)
                }
                LazyColumn(
                    modifier = Modifier.heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "none") {
                        LinkOptionRow(
                            title = "بدون اتصال مستقیم",
                            subtitle = "این مورد وصل نمی‌شود",
                            selected = selectedId == null,
                            onClick = {
                                onSelect(null)
                                sheetOpen = false
                            },
                        )
                    }
                    items(filtered, key = { it.id }) { option ->
                        LinkOptionRow(
                            title = option.label,
                            subtitle = option.subLabel,
                            selected = option.id == selectedId,
                            onClick = {
                                onSelect(option)
                                sheetOpen = false
                            },
                        )
                    }
                    if (filtered.isEmpty()) {
                        item(key = "empty") {
                            Text(
                                text = "گزینه‌ای با این جستجو پیدا نشد.",
                                color = WorkshopColors.Muted,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
