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

@Composable
fun InvoiceEditRoute(
    onBack: () -> Unit,
    viewModel: InvoiceEditViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val customerOptions by viewModel.customerOptions.collectAsStateWithLifecycle()
    val customerExportInfo by viewModel.customerExportInfo
        .collectAsStateWithLifecycle()
    val templateOptions by viewModel.templateOptions.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    // برگشت فقط یک بار: اگر کاربر در مکث «ذخیره شد» خودش برگردد،
    // برگشت زمان‌دار دوم صفحه قبلی را هم نمی‌بندد.
    var navigatedBack by remember { mutableStateOf(false) }
    val navigateBackOnce: () -> Unit = {
        if (!navigatedBack) {
            navigatedBack = true
            onBack()
        }
    }
    LaunchedEffect(uiState.isSaved) {
        // مکث کوتاه تا حالت «ذخیره شد» دکمه دیده شود، بعد برگشت.
        if (uiState.isSaved) {
            kotlinx.coroutines.delay(650)
            navigateBackOnce()
        }
    }
    InvoiceEditScreen(
        uiState = uiState,
        customerOptions = customerOptions,
        templateOptions = templateOptions,
        onUpdate = viewModel::update,
        onAddRow = viewModel::addRow,
        onAddExtraCharge = viewModel::addExtraCharge,
        onRemoveExtraCharge = viewModel::removeExtraCharge,
        onUpdateExtraCharge = viewModel::updateExtraCharge,
        onRemoveRow = viewModel::removeRow,
        onMoveRow = viewModel::moveRow,
        onUpdateRow = viewModel::updateRow,
        onPickTemplate = viewModel::pickTemplate,
        onSave = viewModel::save,
        onDiscardForm = viewModel::onDiscardForm,
        onReceiptPhotoPathChange = viewModel::onReceiptPhotoPathChange,
        settings = settings,
        previewInvoice = viewModel::previewInvoice,
        onAddTemplateRows = viewModel::addTemplateRows,
        onPickGeneralCustomer = viewModel::pickGeneralCustomer,
        onAddQuickCustomer = viewModel::addQuickCustomerAndPick,
        onClearNewForm = viewModel::clearNewForm,
        onShareTextWithFileChange =
            viewModel::onShareTextWithFileChange,
        customerInfo = customerExportInfo,
        onBack = navigateBackOnce,
    )
}

@Composable
fun InvoiceEditScreen(
    uiState: InvoiceEditUiState,
    customerOptions: List<InvoiceCustomerOption>,
    templateOptions: List<InvoiceTemplateOption>,
    onUpdate: ((InvoiceEditUiState) -> InvoiceEditUiState) -> Unit,
    onAddRow: () -> Unit,
    onAddExtraCharge: () -> Unit = {},
    onRemoveExtraCharge: (Int) -> Unit = {},
    onUpdateExtraCharge: (
        Int,
        (InvoiceExtraChargeRowState) -> InvoiceExtraChargeRowState,
    ) -> Unit = { _, _ -> },
    onRemoveRow: (Int) -> Unit,
    onMoveRow: (Int, Int) -> Unit,
    onUpdateRow: (Int, (InvoiceItemRowState) -> InvoiceItemRowState) -> Unit,
    onPickTemplate: (Int, InvoiceTemplateOption?, String?) -> Unit,
    onSave: () -> Unit,
    onDiscardForm: () -> Unit = {},
    onReceiptPhotoPathChange: (String?) -> Unit = {},
    settings: AppSettings,
    previewInvoice: () -> ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice =
        { ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice(number = "") },
    onAddTemplateRows: (List<InvoiceTemplateOption>) -> Unit = {},
    onPickGeneralCustomer: (Boolean) -> Unit = {},
    onAddQuickCustomer: (String) -> Unit = {},
    onClearNewForm: () -> Unit = {},
    onShareTextWithFileChange: (Boolean) -> Unit = {},
    customerInfo: InvoiceCustomerExportInfo = InvoiceCustomerExportInfo(),
    onBack: () -> Unit,
) {
    var showDiscardConfirm by rememberSaveable { mutableStateOf(false) }
    var showClearConfirm by rememberSaveable { mutableStateOf(false) }
    var showPreview by rememberSaveable { mutableStateOf(false) }
    var showCustomerPicker by remember { mutableStateOf(false) }
    var showTemplateMultiPicker by remember { mutableStateOf(false) }
    if (showPreview) {
        InvoicePreviewDialog(
            invoice = previewInvoice(),
            settings = settings,
            currencyUnit = uiState.currencyUnit,
            onDismiss = { showPreview = false },
            onShareTextWithFileChange = onShareTextWithFileChange,
            customerInfo = customerInfo,
            // اشتراک فقط از سند ذخیره‌شده و داده تازه است؛ پیش‌نمایش
            // فرم ذخیره‌نشده ممکن است ناقص باشد و مانده کل مشتری در
            // آن سند تازه یا تغییرها را ندارد.
            shareBlockedReason = if (uiState.isNew || uiState.isDirty) {
                "این پیش‌نمایش از فرم ذخیره‌نشده است و ممکن است ناقص " +
                    "باشد؛ اشتراک‌گذاری فقط بعد از ذخیره سند و با " +
                    "مانده کل تازه مشتری انجام می‌شود."
            } else {
                null
            },
            onSaveBeforeShare = {
                showPreview = false
                onSave()
            },
        )
    }
    if (showCustomerPicker) {
        CustomerPickerSheet(
            customerOptions = customerOptions,
            selectedCustomerId = uiState.customerId,
            onDismiss = { showCustomerPicker = false },
            onPickCustomer = { customer ->
                onUpdate { it.copy(customerId = customer.id, customerName = "") }
                showCustomerPicker = false
            },
            onPickGeneral = { general ->
                onPickGeneralCustomer(general)
                showCustomerPicker = false
            },
            onAddQuickCustomer = { name ->
                onAddQuickCustomer(name)
                showCustomerPicker = false
            },
        )
    }
    if (showTemplateMultiPicker) {
        TemplateMultiPickerSheet(
            templateOptions = templateOptions,
            onDismiss = { showTemplateMultiPicker = false },
            onConfirm = { picked ->
                onAddTemplateRows(picked)
                showTemplateMultiPicker = false
            },
        )
    }
    if (showClearConfirm) {
        ConfirmDialog(
            title = "پاک‌کردن فرم",
            message = "همه فیلدهای این فاکتور تازه پاک شود؟ شماره سند می‌ماند.",
            confirmText = "پاک کن",
            onConfirm = {
                showClearConfirm = false
                onClearNewForm()
            },
            onDismiss = { showClearConfirm = false },
        )
    }
    // حین ذخیره برگشت عملیات را لغو نمی‌کند و تغییر ذخیره‌نشده بی‌هشدار گم نمی‌شود.
    val requestBack: () -> Unit = {
        when {
            uiState.isSaving -> Unit
            uiState.isDirty && !uiState.isSaved -> showDiscardConfirm = true
            else -> onBack()
        }
    }
    BackHandler(
        enabled = uiState.isSaving || (uiState.isDirty && !uiState.isSaved),
    ) { requestBack() }
    if (showDiscardConfirm) {
        ConfirmDialog(
            title = "تغییرات ذخیره نشده",
            message = "اگر خارج شوی، تغییرهای این فرم از بین می‌رود.",
            confirmText = "خارج شو",
            onConfirm = {
                showDiscardConfirm = false
                onDiscardForm()
                onBack()
            },
            onDismiss = { showDiscardConfirm = false },
        )
    }
    ScrollChromeContainer {
    Column(modifier = Modifier.fillMaxSize()) {
        CollapsibleChrome {
        CurvedHeader(
            pill = true,
            title = if (uiState.isNew) "فاکتور تازه" else "ویرایش فاکتور",
            subtitle = "سند، ردیف‌ها و مبلغ‌ها",
            onBack = requestBack,
            modifier = Modifier.padding(
                horizontal = WorkshopSizes.ScreenPadding,
                vertical = WorkshopSizes.HeaderVerticalPadding,
            ),
        )
        }
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = WorkshopColors.KraftDeep)
            }
            return@Column
        }

        if (uiState.notFound) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "این سند پیدا نشد؛ شاید حذف شده باشد.",
                    color = WorkshopColors.Muted,
                )
                Spacer(modifier = Modifier.height(16.dp))
                GhostPillButton(text = "برگشت", onClick = onBack)
            }
            return@Column
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(
                    start = WorkshopSpacing.ScreenHorizontal,
                    end = WorkshopSpacing.ScreenHorizontal,
                    top = WorkshopSizes.SectionGap,
                ),
            verticalArrangement = Arrangement.spacedBy(WorkshopSpacing.CardGap),
        ) {
            uiState.fieldErrors["form"]?.let { formError ->
                Text(text = formError, color = WorkshopColors.Danger)
            }
            // خلاصه زنده سند مثل کارت فاکتور نمونه؛ جمع و مانده با
            // رقم غلتان و وضعیت‌ها با نقطه و برچسب.
            WorkshopCard {
                Text(
                    text = "${uiState.type.label} " +
                        uiState.number.ifBlank { "—" }.toPersianDigits(),
                    style = MaterialTheme.typography.labelLarge,
                    color = WorkshopColors.KraftDeep,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = customerOptions.firstOrNull { it.id == uiState.customerId }?.label ?: uiState.customerName.ifBlank { "مشتری سند" },
                    style = MaterialTheme.typography.headlineSmall,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatusDotLabel(
                        text = uiState.statusChoice.label,
                        color = when (uiState.statusChoice) {
                            InvoiceStatus.CANCELLED -> WorkshopColors.Danger
                            InvoiceStatus.DRAFT -> WorkshopColors.Muted
                            else -> WorkshopColors.Warn
                        },
                    )
                    StatusDotLabel(
                        text = uiState.deliveryStatus.label,
                        color = if (
                            uiState.deliveryStatus == DeliveryStatus.SENT
                        ) {
                            WorkshopColors.Ok
                        } else {
                            WorkshopColors.Muted
                        },
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                KpiPanel {
                    KpiRow(label = "جمع کل") {
                        RollingAmountText(
                            displayValue = uiState.total,
                            unitLabel = uiState.currencyUnit.label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    KpiRow(label = "مانده") {
                        RollingAmountText(
                            displayValue = uiState.remaining,
                            unitLabel = uiState.currencyUnit.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (uiState.remaining > 0) {
                                WorkshopColors.Warn
                            } else {
                                WorkshopColors.Ok
                            },
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
            FormSection(title = "راهنمای کوتاه") {
                Text(
                    text = "۱) مشتری را انتخاب کن یا مشتری عمومی بزن. " +
                        "۲) ردیف‌ها را از قالب یا دستی اضافه کن. " +
                        "۳) مبلغ‌ها و مالیات را بررسی و پیش‌نمایش بگیر. " +
                        "۴) ذخیره کن؛ پرداخت و ارسال بعداً از جزئیات ثبت می‌شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopColors.Muted,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GhostPillButton(
                        text = "پیش‌نمایش فاکتور",
                        onClick = { showPreview = true },
                    )
                    if (uiState.isNew) {
                        GhostPillButton(
                            text = "پاک‌کردن فرم",
                            onClick = { showClearConfirm = true },
                        )
                    }
                }
            }
            FormSection(title = "مشخصات سند") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "شماره سند *",
                            value = uiState.number,
                            error = uiState.fieldErrors["number"],
                            helper = "شماره بعدی خودکار پیشنهاد شده؛ قابل ویرایش است",
                            placeholder = "۱۰۰۱",
                            keyboardType = KeyboardType.Number,
                            onValueChange = { value ->
                                onUpdate { it.copy(number = value) }
                            },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopDropdown(
                            label = "نوع سند",
                            selectedText = uiState.type.label,
                            selectedIndex = InvoiceType.entries.indexOf(uiState.type),
                            options = InvoiceType.entries.map { it.label },
                            onSelectIndex = { index ->
                                onUpdate { it.copy(type = InvoiceType.entries[index]) }
                            },
                        )
                    }
                }
                val selectedCustomer =
                    customerOptions.firstOrNull { it.id == uiState.customerId }
                Text(
                    text = "مشتری",
                    style = MaterialTheme.typography.labelLarge,
                    color = WorkshopColors.Ink,
                    modifier = Modifier.padding(start = 8.dp),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(WorkshopColors.Surface2)
                        .border(1.dp, WorkshopColors.Line, RoundedCornerShape(24.dp))
                        .clickable { showCustomerPicker = true }
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = selectedCustomer?.label
                            ?: uiState.customerName.ifBlank { "بدون مشتری" },
                        style = MaterialTheme.typography.bodyLarge,
                        color = WorkshopColors.Ink,
                        modifier = Modifier.weight(1f),
                    )
                    Text(text = "انتخاب", color = WorkshopColors.KraftDeep)
                }
                Text(
                    text = "جستجو با نام و موبایل؛ مشتری عمومی و افزودن سریع هم هست",
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopColors.Muted,
                    modifier = Modifier.padding(start = 8.dp),
                )
                WorkshopTextField(
                    label = "مشتری (متن آزاد)",
                    value = uiState.customerName,
                    enabled = uiState.customerId == null,
                    helper = if (uiState.customerId == null) {
                        "فقط وقتی مشتری ثبت‌شده انتخاب نشده"
                    } else {
                        "مشتری ثبت‌شده انتخاب شده؛ متن آزاد استفاده نمی‌شود"
                    },
                    placeholder = "نام مشتری…",
                    onValueChange = { value ->
                        onUpdate { it.copy(customerName = value) }
                    },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopDateField(
                            label = "تاریخ صدور *",
                            millis = uiState.issuedAtMillis,
                            error = uiState.fieldErrors["issuedAt"],
                            helper = "از تقویم شمسی انتخاب کن",
                            onSelect = { millis ->
                                if (millis != null) {
                                    onUpdate { it.copy(issuedAtMillis = millis) }
                                }
                            },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopDateField(
                            label = "تاریخ سررسید",
                            millis = uiState.dueAtMillis,
                            error = uiState.fieldErrors["dueAt"],
                            helper = "اختیاری؛ از تقویم انتخاب کن",
                            allowClear = true,
                            onSelect = { millis ->
                                onUpdate { it.copy(dueAtMillis = millis) }
                            },
                        )
                    }
                }
                WorkshopDropdown(
                    label = "وضعیت",
                    selectedText = uiState.statusChoice.label,
                    selectedIndex = InvoiceStatus.choices.indexOf(uiState.statusChoice)
                        .takeIf { it >= 0 },
                    options = InvoiceStatus.choices.map { it.label },
                    helper = "پرداخت‌شده و مانده‌دار از مبلغ پرداخت خودکار حساب می‌شود",
                    onSelectIndex = { index ->
                        onUpdate { it.copy(statusChoice = InvoiceStatus.choices[index]) }
                    },
                )
                WorkshopSegmentedSelector(
                    label = "وضعیت ارسال",
                    options = DeliveryStatus.entries.map { it.label },
                    selectedIndex = DeliveryStatus.entries.indexOf(uiState.deliveryStatus),
                    onSelectIndex = { index ->
                        onUpdate { it.copy(deliveryStatus = DeliveryStatus.entries[index]) }
                    },
                )
                uiState.fieldErrors["deliveryStatus"]?.let { deliveryError ->
                    Text(text = deliveryError, color = WorkshopColors.Danger)
                }
            }

            FormSection(title = "ردیف‌های کالا / خدمت") {
                uiState.fieldErrors["items"]?.let { error ->
                    Text(text = error, color = WorkshopColors.Danger)
                }
                Text(
                    text = "برای مرتب‌کردن ردیف‌ها، دسته کنار هر ردیف را بکش.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopColors.Muted,
                )
                DragReorderColumn(
                    items = uiState.rows,
                    itemKey = { it.rowId },
                    onMove = onMoveRow,
                ) { row, index, dragHandle ->
                    InvoiceRowEditor(
                        currencyLabel = uiState.currencyUnit.label,
                        index = index,
                        row = row,
                        templateOptions = templateOptions,
                        error = uiState.fieldErrors["item-$index"],
                        canRemove = uiState.rows.size > 1,
                        dragHandle = dragHandle,
                        onUpdateRow = { transform -> onUpdateRow(index, transform) },
                        onPickTemplate = { template, previous ->
                            onPickTemplate(index, template, previous)
                        },
                        onRemove = { onRemoveRow(index) },
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GhostPillButton(
                        text = "افزودن ردیف",
                        onClick = onAddRow,
                        icon = Icons.Filled.Add,
                    )
                    GhostPillButton(
                        text = "افزودن چند قالب",
                        onClick = { showTemplateMultiPicker = true },
                        icon = Icons.Filled.Add,
                    )
                }
            }

            FormSection(title = "مبلغ‌ها (${uiState.currencyUnit.label})") {
                Text(
                    text = "ترتیب محاسبه: جمع ردیف‌ها + درصد اضافه − تخفیف کل + هزینه اضافی + مالیات = جمع کل",
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopColors.Muted,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "درصد اضافه (٪)",
                            value = uiState.surchargePercentText,
                            error = uiState.fieldErrors["surcharge"],
                            helper = "روی جمع ردیف‌ها حساب می‌شود؛ اعشاری هم می‌شود، مثل ۷٫۵",
                            placeholder = "۰",
                            keyboardType = KeyboardType.Decimal,
                            onValueChange = { value ->
                                onUpdate { it.copy(surchargePercentText = value) }
                            },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "تخفیف",
                            value = uiState.discount,
                            error = uiState.fieldErrors["discount"],
                            helper = "رقم فارسی و جداکننده هم قبول است",
                            placeholder = "۰",
                            keyboardType = KeyboardType.Number,
                            onValueChange = { value ->
                                onUpdate { it.copy(discount = value) }
                            },
                        )
                    }
                }
                // هزینه‌های اضافی چندگانه: هر ردیف عنوان و مبلغ خودش
                // را دارد و جمعشان در محاسبه و خروجی می‌آید. سند قدیمی
                // تک‌هزینه‌ای همان یک ردیف را اینجا می‌بیند.
                Text(
                    text = "هزینه‌های اضافی",
                    style = MaterialTheme.typography.labelLarge,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                )
                if (uiState.extraCharges.isEmpty()) {
                    Text(
                        text = "هزینه اضافی ثبت نشده؛ مثل بسته‌بندی یا ارسال را با دکمه زیر اضافه کن.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WorkshopColors.Muted,
                    )
                }
                uiState.extraCharges.forEachIndexed { index, charge ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                WorkshopTextField(
                                    label = "عنوان هزینه ${index + 1}",
                                    value = charge.title,
                                    placeholder = "بسته‌بندی…",
                                    onValueChange = { value ->
                                        onUpdateExtraCharge(index) {
                                            it.copy(title = value)
                                        }
                                    },
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                WorkshopTextField(
                                    label = "مبلغ (${uiState.currencyUnit.label})",
                                    value = charge.amount,
                                    placeholder = "۰",
                                    keyboardType = KeyboardType.Number,
                                    onValueChange = { value ->
                                        onUpdateExtraCharge(index) {
                                            it.copy(amount = value)
                                        }
                                    },
                                )
                            }
                            WorkshopCardIconButton(
                                icon = Icons.Filled.Delete,
                                description = "حذف هزینه اضافی ${index + 1}",
                                tint = WorkshopColors.Danger,
                                onClick = { onRemoveExtraCharge(index) },
                            )
                        }
                        uiState.fieldErrors["extraCharge-$index"]?.let { error ->
                            Text(text = error, color = WorkshopColors.Danger)
                        }
                    }
                }
                GhostPillButton(
                    text = "افزودن هزینه اضافی",
                    onClick = onAddExtraCharge,
                    icon = Icons.Filled.Add,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = uiState.vatEnabled,
                            role = Role.Switch,
                        ) { checked ->
                            onUpdate { it.copy(vatEnabled = checked) }
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مالیات بر ارزش افزوده",
                            style = MaterialTheme.typography.labelLarge,
                            color = WorkshopColors.Ink,
                        )
                        Text(
                            text = "روی جمع پس از تخفیف و هزینه اضافی حساب می‌شود",
                            style = MaterialTheme.typography.bodySmall,
                            color = WorkshopColors.Muted,
                        )
                    }
                    Switch(
                        checked = uiState.vatEnabled,
                        onCheckedChange = null,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = WorkshopColors.OnKraft,
                            checkedTrackColor = WorkshopColors.Kraft,
                        ),
                    )
                }
                if (uiState.vatEnabled) {
                    WorkshopTextField(
                        label = "درصد مالیات (٪)",
                        value = uiState.vatPercentText,
                        error = uiState.fieldErrors["vat"],
                        helper = "پیش‌فرض ۱۰ درصد؛ اعشاری هم می‌شود",
                        placeholder = "۱۰",
                        keyboardType = KeyboardType.Decimal,
                        onValueChange = { value ->
                            onUpdate { it.copy(vatPercentText = value) }
                        },
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "پرداخت‌شده تا حالا",
                            value = uiState.paidAmount,
                            error = uiState.fieldErrors["paidAmount"],
                            helper = "بیشتر از جمع کل هم می‌شود؛ اضافه‌اش " +
                                "بستانکاری مشتری است. با ذخیره، اختلافش " +
                                "با دفتر پرداخت ردیف دفتر می‌گیرد؛ " +
                                "پرداخت‌های بعدی را از جزئیات سند ثبت کن.",
                            placeholder = "۰",
                            keyboardType = KeyboardType.Number,
                            onValueChange = { value ->
                                onUpdate { it.copy(paidAmount = value) }
                            },
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }
                KpiRow(label = "جمع ردیف‌ها") {
                    RollingAmountText(
                        displayValue = uiState.subtotal,
                        unitLabel = uiState.currencyUnit.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (uiState.surchargeAmount > 0) KpiRow(
                    label = if (uiState.surchargePercentText.isBlank()) {
                        "درصد اضافه"
                    } else {
                        "درصد اضافه (${uiState.surchargePercentText.trim()}٪)"
                    },
                ) {
                    RollingAmountText(
                        displayValue = uiState.surchargeAmount,
                        unitLabel = uiState.currencyUnit.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (uiState.discountAmount > 0) KpiRow(label = "تخفیف") {
                    RollingAmountText(
                        displayValue = uiState.discountAmount,
                        unitLabel = uiState.currencyUnit.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                uiState.extraCharges.forEach { charge ->
                    val chargeAmount = try {
                        parseOptionalLong(charge.amount) ?: 0L
                    } catch (e: NumberFormatException) {
                        0L
                    }
                    if (chargeAmount > 0) KpiRow(
                        label = charge.title.ifBlank { "هزینه اضافی" },
                    ) {
                        RollingAmountText(
                            displayValue = chargeAmount,
                            unitLabel = uiState.currencyUnit.label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                if (uiState.extraCharges.size > 1 &&
                    uiState.extraFeeAmount > 0
                ) KpiRow(label = "جمع هزینه‌های اضافی") {
                    RollingAmountText(
                        displayValue = uiState.extraFeeAmount,
                        unitLabel = uiState.currencyUnit.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (uiState.vatEnabled && uiState.vatAmount > 0) KpiRow(
                    label = "مالیات بر ارزش افزوده (${uiState.vatPercentText.trim()}٪)",
                ) {
                    RollingAmountText(
                        displayValue = uiState.vatAmount,
                        unitLabel = uiState.currencyUnit.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                KpiRow(label = "جمع کل") {
                    RollingAmountText(
                        displayValue = uiState.total,
                        unitLabel = uiState.currencyUnit.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                KpiRow(label = "مانده") {
                    RollingAmountText(
                        displayValue = uiState.remaining,
                        unitLabel = uiState.currencyUnit.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                if (uiState.overpaidAmount > 0) {
                    Text(
                        text = "پرداخت‌شده از جمع کل بیشتر است؛ اضافه آن " +
                            "بستانکاری مشتری می‌شود و بعداً روی فاکتور " +
                            "دیگرش قابل اعمال است.",
                        color = WorkshopColors.Ok,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                // سود داخلی ردیف‌ها فقط در فرم و جزئیات دیده می‌شود و
                // در خروجی مشتری نمی‌آید.
                val knownProfit = uiState.knownItemProfit
                if (knownProfit != null) {
                    KpiRow(
                        label = if (uiState.itemProfitIsComplete) {
                            "سود واقعی ردیف‌ها"
                        } else {
                            "سود شناخته‌شده ردیف‌ها"
                        },
                    ) {
                        RollingAmountText(
                            displayValue = knownProfit,
                            unitLabel = uiState.currencyUnit.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (knownProfit < 0) {
                                WorkshopColors.Danger
                            } else {
                                WorkshopColors.Ok
                            },
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    if (!uiState.itemProfitIsComplete) {
                        Text(
                            text = "قیمت خرید بعضی ردیف‌ها ثبت نشده؛ " +
                                "این سود فقط ردیف‌های دارای قیمت خرید است.",
                            color = WorkshopColors.Muted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                WorkshopTextField(
                    label = "توضیحات چاپی",
                    value = uiState.printNotes,
                    helper = "در پیش‌نمایش و چاپ فاکتور دیده می‌شود",
                    placeholder = "شرایط پرداخت، تحویل و هر نکته‌ای…",
                    singleLine = false,
                    minLines = 2,
                    onValueChange = { value ->
                        onUpdate { it.copy(printNotes = value) }
                    },
                )
                WorkshopTextField(
                    label = "یادداشت داخلی",
                    value = uiState.notes,
                    helper = "در چاپ دیده نمی‌شود؛ فقط برای خودت است",
                    placeholder = "یادداشت داخلی…",
                    singleLine = false,
                    minLines = 2,
                    onValueChange = { value -> onUpdate { it.copy(notes = value) } },
                )
            }

            FormSection(title = "عکس رسید") {
                WorkshopPhotoField(
                    label = "عکس رسید",
                    photoPath = uiState.receiptPhotoPath,
                    directoryName = "invoice-receipts",
                    helper = WORKSHOP_RECEIPT_PHOTO_HELPER,
                    // فایل قبلی بعد از ذخیره موفق پاک می‌شود تا انصراف از
                    // فرم عکس ذخیره‌شده سند را از بین نبرد.
                    deleteFileOnRemove = false,
                    onPhotoPathChange = onReceiptPhotoPathChange,
                )
            }
            // پدینگ پایین اسکرول فرم: آخرین کارت عکس رسید و
            // دکمه‌های انتخاب عکسش کامل بالای دکمه ذخیره شناور
            // دیده می‌شوند و زیر آن نمی‌افتند.
            Spacer(modifier = Modifier.height(FloatingSaveBottomPadding))
        }

    }
    // دکمه ذخیره شناور روی محتوا، بدون قاب یا نوار سیاه پشت آن؛
    // پدینگ پایین اسکرول محتوا را از زیر آن بیرون نگه می‌دارد.
    if (!uiState.isLoading && !uiState.notFound) FloatingSaveButton(
        text = "ذخیره فاکتور",
        state = when {
            uiState.isSaved -> SaveButtonState.SUCCESS
            uiState.isSaving -> SaveButtonState.SAVING
            else -> SaveButtonState.IDLE
        },
        onClick = onSave,
        enabled = !uiState.notFound,
        errorText = uiState.fieldErrors.values.firstOrNull(),
        modifier = Modifier.align(Alignment.BottomCenter),
    )
    }
}

/** یک ردیف فاکتور در فرم؛ قالب اختیاری شرح را خودکار پر می‌کند. */
@Composable
private fun InvoiceRowEditor(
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
    val unitDiscountPerUnit = when (row.unitDiscountMode) {
        UnitDiscountMode.AMOUNT -> try {
            (parseOptionalLong(row.unitDiscountText) ?: 0).coerceAtLeast(0)
        } catch (e: NumberFormatException) {
            0
        }
        UnitDiscountMode.PERCENT -> {
            val basisPoints = (
                ir.ramin00542.boxmaking.feature.invoices.domain.model
                    .parseSurchargePercentText(row.unitDiscountText) ?: 0
                ).coerceIn(0, 10_000)
            if (price > 0 && basisPoints > 0) {
                (price * basisPoints + 5_000) / 10_000
            } else {
                0
            }
        }
    }
    val netPrice = maxOf(0L, price - unitDiscountPerUnit)
    val lineTotal = if (quantity > 0 && price >= 0) {
        try {
            Math.multiplyExact(quantity, netPrice)
        } catch (e: ArithmeticException) {
            Long.MAX_VALUE
        }
    } else {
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
    val unitProfit = purchasePrice?.let { netPrice - it }
    val lineProfit = unitProfit?.let { profit ->
        if (quantity > 0) {
            try {
                Math.multiplyExact(quantity, profit)
            } catch (e: ArithmeticException) {
                if (profit < 0) Long.MIN_VALUE else Long.MAX_VALUE
            }
        } else {
            0L
        }
    }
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

/** برگه انتخاب مشتری با جستجوی نام و موبایل و گزینه‌های سریع. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomerPickerSheet(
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
private fun TemplateMultiPickerSheet(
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
