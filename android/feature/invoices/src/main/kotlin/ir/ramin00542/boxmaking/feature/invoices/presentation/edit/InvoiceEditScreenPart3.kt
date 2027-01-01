package ir.ramin00542.boxmaking.feature.invoices.presentation.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.border
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.parseOptionalLong
import ir.ramin00542.boxmaking.core.common.displayMoneyValueToTomanOrNull
import ir.ramin00542.boxmaking.core.designsystem.component.AmountWordsCaption
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSheetDragHandle
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.DashedDivider
import ir.ramin00542.boxmaking.core.designsystem.component.DragHandleDots
import ir.ramin00542.boxmaking.core.designsystem.component.DragReorderColumn
import ir.ramin00542.boxmaking.core.designsystem.component.RollingAmountText
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.SaveButtonState
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WORKSHOP_RECEIPT_PHOTO_HELPER
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopPhotoField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSegmentedSelector
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import ir.ramin00542.boxmaking.core.designsystem.component.PillSearchField
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.component.CollapsibleChrome
import ir.ramin00542.boxmaking.core.designsystem.component.ScrollChromeContainer
import ir.ramin00542.boxmaking.core.designsystem.component.FloatingSaveButton
import ir.ramin00542.boxmaking.core.designsystem.component.FloatingSaveBottomPadding
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCardIconButton
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.INVOICE_ITEM_UNITS
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.UnitDiscountMode
import ir.ramin00542.boxmaking.feature.invoices.presentation.preview.InvoicePreviewDialog
import ir.ramin00542.boxmaking.feature.invoices.presentation.KpiPanel
import ir.ramin00542.boxmaking.feature.invoices.presentation.KpiRow
import ir.ramin00542.boxmaking.feature.invoices.presentation.StatusDotLabel

/** یک ردیف فاکتور در فرم؛ قالب اختیاری شرح را خودکار پر می‌کند. */
@Composable
internal fun InvoiceRowEditor(
    currencyLabel: String,
    index: Int,
    row: InvoiceItemRowState,
    templateOptions: List<InvoiceTemplateOption>,
    error: String?,
    canRemove: Boolean,
    dragHandle: Modifier,
    onUpdateRow: ((InvoiceItemRowState) -> InvoiceItemRowState) -> Unit,
    onPickTemplate: (InvoiceTemplateOption?, String?) -> Unit,
    onRemove: () -> Unit,
) {
    val quantity = try {
        parseOptionalLong(row.quantity) ?: 0
    } catch (e: NumberFormatException) {
        0
    }
    val price = try {
        parseOptionalLong(row.unitPrice) ?: 0
    } catch (e: NumberFormatException) {
        0
    }
    val purchasePrice = if (row.purchaseUnitPrice.isBlank()) {
        null
    } else {
        try {
            parseOptionalLong(row.purchaseUnitPrice)
        } catch (e: NumberFormatException) {
            null
        }
    }
    // محاسبه زنده فرم از همان منطق دامنه است تا با ذخیره یکی باشد؛
    // تخفیف درصدی روی جمع ردیف گرد می‌شود، نه روی قیمت واحد.
    val previewItem =
        ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceItem(
            description = row.description,
            quantity = quantity.coerceIn(0, Int.MAX_VALUE.toLong()).toInt(),
            unitPrice = price.coerceAtLeast(0),
            unit = row.unit,
            unitDiscountMode = row.unitDiscountMode,
            unitDiscountValue = when (row.unitDiscountMode) {
                UnitDiscountMode.AMOUNT -> try {
                    (parseOptionalLong(row.unitDiscountText) ?: 0)
                        .coerceAtLeast(0)
                } catch (e: NumberFormatException) {
                    0
                }
                UnitDiscountMode.PERCENT -> (
                    ir.ramin00542.boxmaking.feature.invoices.domain.model
                        .parseSurchargePercentText(
                            row.unitDiscountText,
                        ) ?: 0
                    ).coerceIn(0, 10_000).toLong()
            },
            purchaseUnitPrice = purchasePrice,
        )
    // مبلغ‌های زنده ردیف با واحد نمایشی فرم‌اند؛ حروف از تومان
    // دقیقشان می‌آید.
    val formUnit = LocalCurrencyUnit.current
    val lineTotal = previewItem.lineTotal
    val unitProfit = previewItem.unitProfit
    val lineProfit = previewItem.lineProfit
    var showDeleteConfirm by remember { mutableStateOf(false) }
    if (showDeleteConfirm) {
        ConfirmDialog(
            title = "حذف ردیف ${index + 1}",
            message = "این ردیف از سند حذف شود؟",
            confirmText = "حذف کن",
            onConfirm = {
                showDeleteConfirm = false
                onRemove()
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(WorkshopColors.Surface2)
            .border(
                1.5.dp,
                WorkshopColors.Kraft.copy(alpha = 0.45f),
                RoundedCornerShape(24.dp),
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = dragHandle
                    .clip(RoundedCornerShape(14.dp))
                    .background(WorkshopColors.KraftSoft)
                    .padding(horizontal = 15.dp, vertical = 11.dp),
                contentAlignment = Alignment.Center,
            ) {
                DragHandleDots()
            }
            Spacer(modifier = Modifier.padding(horizontal = 5.dp))
            Text(
                text = "ردیف ${index + 1}",
                style = MaterialTheme.typography.labelLarge,
                color = WorkshopColors.KraftDeep,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        val selectedTemplate = templateOptions.firstOrNull { it.id == row.templateId }
        var onlyStarred by remember { mutableStateOf(false) }
        val visibleTemplates = if (onlyStarred) {
            templateOptions.filter { it.isStarred }
        } else {
            templateOptions
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = onlyStarred, role = Role.Switch) {
                    onlyStarred = it
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "فقط قالب‌های ستاره‌دار",
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = onlyStarred,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = WorkshopColors.OnKraft,
                    checkedTrackColor = WorkshopColors.Kraft,
                ),
            )
        }
        WorkshopDropdown(
            label = "قالب برش (اختیاری)",
            selectedText = selectedTemplate?.label
                ?: if (row.templateId != null) {
                    "قالب انتخاب‌شده…"
                } else {
                    "بدون قالب — شرح دستی"
                },
            selectedIndex = if (row.templateId == null) {
                0
            } else {
                visibleTemplates.indexOfFirst { it.id == row.templateId }
                    .takeIf { it >= 0 }?.plus(1)
            },
            options = listOf("بدون قالب — شرح دستی") +
                visibleTemplates.map {
                    if (it.isStarred) "★ ${it.label}" else it.label
                },
            onSelectIndex = { selected ->
                onPickTemplate(
                    if (selected == 0) null else visibleTemplates[selected - 1],
                    selectedTemplate?.description,
                )
            },
        )
        WorkshopTextField(
            label = "شرح *",
            value = row.description,
            placeholder = "مثلاً جعبه درب‌دار شیرینی…",
            onValueChange = { value -> onUpdateRow { it.copy(description = value) } },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                WorkshopTextField(
                    label = "قیمت خرید واحد ($currencyLabel)",
                    isMoney = true,
                    value = row.purchaseUnitPrice,
                    helper = "خالی یعنی ثبت نشده؛ سود نامشخص می‌ماند",
                    placeholder = "۷۰۰۰",
                    keyboardType = KeyboardType.Number,
                    onValueChange = { value ->
                        onUpdateRow { it.copy(purchaseUnitPrice = value) }
                    },
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                WorkshopTextField(
                    label = "قیمت فروش واحد ($currencyLabel) *",
                    isMoney = true,
                    value = row.unitPrice,
                    placeholder = "۸۵۰۰",
                    keyboardType = KeyboardType.Number,
                    onValueChange = { value -> onUpdateRow { it.copy(unitPrice = value) } },
                )
            }
        }
        // تعداد و سود زنده هر واحد و کل ردیف زیر قیمت فروش و خرید؛
        // قیمت خرید و سود داخلی در خروجی مشتری دیده نمی‌شود.
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                WorkshopTextField(
                    label = "تعداد *",
                    value = row.quantity,
                    placeholder = "۱۰۰۰",
                    keyboardType = KeyboardType.Number,
                    onValueChange = { value -> onUpdateRow { it.copy(quantity = value) } },
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(WorkshopColors.KraftSoft)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (unitProfit == null || lineProfit == null) {
                        Text(
                            text = "سود ردیف",
                            style = MaterialTheme.typography.bodySmall,
                            color = WorkshopColors.Muted,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "با قیمت خرید حساب می‌شود",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WorkshopColors.Muted,
                            fontWeight = FontWeight.Bold,
                        )
                    } else {
                        Text(
                            text = "سود هر واحد",
                            style = MaterialTheme.typography.bodySmall,
                            color = WorkshopColors.Muted,
                            fontWeight = FontWeight.Bold,
                        )
                        RollingAmountText(
                            displayValue = unitProfit,
                            unitLabel = currencyLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (unitProfit < 0) {
                                WorkshopColors.Danger
                            } else {
                                WorkshopColors.Ok
                            },
                            fontWeight = FontWeight.ExtraBold,
                        )
                        AmountWordsCaption(
                            amountToman = unitProfit
                                .displayMoneyValueToTomanOrNull(formUnit),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Right,
                        )
                        Text(
                            text = "سود کل ردیف",
                            style = MaterialTheme.typography.bodySmall,
                            color = WorkshopColors.Muted,
                            fontWeight = FontWeight.Bold,
                        )
                        RollingAmountText(
                            displayValue = lineProfit,
                            unitLabel = currencyLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (lineProfit < 0) {
                                WorkshopColors.Danger
                            } else {
                                WorkshopColors.Ok
                            },
                            fontWeight = FontWeight.ExtraBold,
                        )
                        AmountWordsCaption(
                            amountToman = lineProfit
                                .displayMoneyValueToTomanOrNull(formUnit),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Right,
                        )
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                val unitOptions = INVOICE_ITEM_UNITS + "سایر (متن سفارشی)"
                WorkshopDropdown(
                    label = "واحد",
                    selectedText = row.unit.ifBlank { "عدد" },
                    selectedIndex = INVOICE_ITEM_UNITS.indexOf(row.unit)
                        .takeIf { it >= 0 } ?: unitOptions.lastIndex,
                    options = unitOptions,
                    onSelectIndex = { index ->
                        onUpdateRow {
                            it.copy(
                                unit = if (index < INVOICE_ITEM_UNITS.size) {
                                    INVOICE_ITEM_UNITS[index]
                                } else {
                                    ""
                                },
                            )
                        }
                    },
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                WorkshopSegmentedSelector(
                    label = "تخفیف واحد",
                    options = UnitDiscountMode.entries.map { it.label },
                    selectedIndex = UnitDiscountMode.entries
                        .indexOf(row.unitDiscountMode),
                    onSelectIndex = { index ->
                        onUpdateRow {
                            it.copy(
                                unitDiscountMode = UnitDiscountMode.entries[index],
                                unitDiscountText = "",
                            )
                        }
                    },
                )
            }
        }
        if (row.unit !in INVOICE_ITEM_UNITS) {
            WorkshopTextField(
                label = "واحد سفارشی",
                value = row.unit,
                placeholder = "مثل طاقه…",
                onValueChange = { value -> onUpdateRow { it.copy(unit = value) } },
            )
        }
        WorkshopTextField(
            label = when (row.unitDiscountMode) {
                UnitDiscountMode.AMOUNT -> "تخفیف هر واحد ($currencyLabel)"
                UnitDiscountMode.PERCENT -> "درصد تخفیف هر واحد (٪)"
            },
            isMoney = row.unitDiscountMode == UnitDiscountMode.AMOUNT,
            value = row.unitDiscountText,
            helper = when (row.unitDiscountMode) {
                UnitDiscountMode.AMOUNT ->
                    "از قیمت واحد کم می‌شود؛ بیشتر از قیمت واحد نمی‌شود"
                UnitDiscountMode.PERCENT ->
                    "روی قیمت واحد حساب می‌شود؛ حداکثر ۱۰۰ درصد"
            },
            placeholder = "۰",
            keyboardType = KeyboardType.Decimal,
            onValueChange = { value ->
                onUpdateRow { it.copy(unitDiscountText = value) }
            },
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(WorkshopColors.KraftSoft)
                    .padding(horizontal = 15.dp, vertical = 9.dp),
            ) {
                Text(
                    text = "جمع ردیف",
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopColors.Muted,
                )
                RollingAmountText(
                    displayValue = lineTotal,
                    unitLabel = currencyLabel,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
                AmountWordsCaption(
                    amountToman = lineTotal
                        .displayMoneyValueToTomanOrNull(formUnit),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Right,
                )
            }
            if (canRemove) {
                Spacer(modifier = Modifier.padding(horizontal = 5.dp))
                GhostPillButton(
                    text = "حذف ردیف",
                    onClick = { showDeleteConfirm = true },
                    icon = Icons.Filled.Delete,
                )
            }
        }
        if (error != null) {
            DashedDivider()
            Text(text = error, color = WorkshopColors.Danger)
        }
    }
}
