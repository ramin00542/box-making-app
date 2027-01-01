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

/** برگه انتخاب مشتری با جستجوی نام و موبایل و گزینه‌های سریع. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CustomerPickerSheet(
    customerOptions: List<InvoiceCustomerOption>,
    selectedCustomerId: Long?,
    onDismiss: () -> Unit,
    onPickCustomer: (InvoiceCustomerOption) -> Unit,
    onPickGeneral: (Boolean) -> Unit,
    onAddQuickCustomer: (String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val normalizedQuery = normalizeNumberText(query).trim()
    val filtered = customerOptions.filter { customer ->
        normalizedQuery.isEmpty() ||
            customer.name.contains(query.trim(), ignoreCase = true) ||
            (customer.brand?.contains(query.trim(), ignoreCase = true) == true) ||
            (customer.mobile != null &&
                normalizeNumberText(customer.mobile).contains(normalizedQuery))
    }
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "انتخاب مشتری",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = WorkshopColors.Ink,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostPillButton(
                    text = "مشتری عمومی",
                    onClick = { onPickGeneral(true) },
                    modifier = Modifier.weight(1f),
                )
                GhostPillButton(
                    text = "بدون مشتری",
                    onClick = { onPickGeneral(false) },
                    modifier = Modifier.weight(1f),
                )
            }
            PillSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "جستجو با نام یا موبایل…",
            )
            Column(
                modifier = Modifier
                    .height(320.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                filtered.forEach { customer ->
                    val selected = customer.id == selectedCustomerId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                if (selected) {
                                    WorkshopColors.KraftSoft
                                } else {
                                    WorkshopColors.Surface2
                                },
                            )
                            .border(
                                1.dp,
                                if (selected) {
                                    WorkshopColors.Kraft
                                } else {
                                    WorkshopColors.Line
                                },
                                RoundedCornerShape(24.dp),
                            )
                            .clickable { onPickCustomer(customer) }
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = customer.label,
                                fontWeight = FontWeight.Bold,
                                color = WorkshopColors.Ink,
                            )
                            if (!customer.mobile.isNullOrBlank()) {
                                Text(
                                    text = customer.mobile,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WorkshopColors.Muted,
                                )
                            }
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "انتخاب‌شده",
                                tint = WorkshopColors.KraftDeep,
                            )
                        }
                    }
                }
                if (filtered.isEmpty()) {
                    Text(
                        text = "مشتری‌ای با این جستجو پیدا نشد.",
                        color = WorkshopColors.Muted,
                    )
                    if (query.isNotBlank()) {
                        PrimaryPillButton(
                            text = "افزودن «${query.trim()}» به‌عنوان مشتری تازه",
                            onClick = { onAddQuickCustomer(query) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

/** برگه انتخاب چند قالب با هم برای افزودن چند ردیف فاکتور در یک بار. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TemplateMultiPickerSheet(
    templateOptions: List<InvoiceTemplateOption>,
    onDismiss: () -> Unit,
    onConfirm: (List<InvoiceTemplateOption>) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var onlyStarred by remember { mutableStateOf(false) }
    var pickedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    val filtered = templateOptions.filter { template ->
        (!onlyStarred || template.isStarred) &&
            (query.isBlank() ||
                template.name.contains(query.trim(), ignoreCase = true) ||
                template.code.contains(query.trim(), ignoreCase = true))
    }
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "افزودن چند قالب",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = WorkshopColors.Ink,
            )
            PillSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "جستجو با نام یا کد قالب…",
            )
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
            Column(
                modifier = Modifier
                    .height(320.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                filtered.forEach { template ->
                    val picked = template.id in pickedIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                if (picked) {
                                    WorkshopColors.KraftSoft
                                } else {
                                    WorkshopColors.Surface2
                                },
                            )
                            .border(
                                1.dp,
                                if (picked) {
                                    WorkshopColors.Kraft
                                } else {
                                    WorkshopColors.Line
                                },
                                RoundedCornerShape(24.dp),
                            )
                            .clickable {
                                pickedIds = if (picked) {
                                    pickedIds - template.id
                                } else {
                                    pickedIds + template.id
                                }
                            }
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = template.label,
                                fontWeight = FontWeight.Bold,
                                color = WorkshopColors.Ink,
                            )
                            if (!template.dimensionsText.isNullOrBlank()) {
                                Text(
                                    text = "${template.dimensionsText} میلی‌متر",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WorkshopColors.Muted,
                                )
                            }
                        }
                        if (template.isStarred) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "قالب ستاره‌دار",
                                tint = WorkshopColors.KraftDeep,
                            )
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                        }
                        if (picked) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "انتخاب‌شده",
                                tint = WorkshopColors.KraftDeep,
                            )
                        }
                    }
                }
                if (filtered.isEmpty()) {
                    Text(
                        text = "قالبی پیدا نشد.",
                        color = WorkshopColors.Muted,
                    )
                }
            }
            PrimaryPillButton(
                text = if (pickedIds.isEmpty()) {
                    "قالبی انتخاب نشده"
                } else {
                    "افزودن ${pickedIds.size} ردیف"
                },
                onClick = {
                    onConfirm(templateOptions.filter { it.id in pickedIds })
                },
                enabled = pickedIds.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
