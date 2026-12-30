package ir.ramin00542.boxmaking.feature.invoices.presentation.edit

import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.parseOptionalLong
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.DashedDivider
import ir.ramin00542.boxmaking.core.designsystem.component.DetailRow
import ir.ramin00542.boxmaking.core.designsystem.component.DragHandleDots
import ir.ramin00542.boxmaking.core.designsystem.component.DragReorderColumn
import ir.ramin00542.boxmaking.core.designsystem.component.RollingAmountText
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.SaveButtonState
import ir.ramin00542.boxmaking.core.designsystem.component.SavePillButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopPhotoField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSegmentedSelector
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType

@Composable
fun InvoiceEditRoute(
    onBack: () -> Unit,
    viewModel: InvoiceEditViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val customerOptions by viewModel.customerOptions.collectAsStateWithLifecycle()
    val templateOptions by viewModel.templateOptions.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isSaved) {
        // مکث کوتاه تا حالت «ذخیره شد» دکمه دیده شود، بعد برگشت.
        if (uiState.isSaved) {
            kotlinx.coroutines.delay(650)
            onBack()
        }
    }
    InvoiceEditScreen(
        uiState = uiState,
        customerOptions = customerOptions,
        templateOptions = templateOptions,
        onUpdate = viewModel::update,
        onAddRow = viewModel::addRow,
        onRemoveRow = viewModel::removeRow,
        onMoveRow = viewModel::moveRow,
        onUpdateRow = viewModel::updateRow,
        onPickTemplate = viewModel::pickTemplate,
        onSave = viewModel::save,
        onDiscardForm = viewModel::onDiscardForm,
        onReceiptPhotoPathChange = viewModel::onReceiptPhotoPathChange,
        onBack = onBack,
    )
}

@Composable
fun InvoiceEditScreen(
    uiState: InvoiceEditUiState,
    customerOptions: List<InvoiceCustomerOption>,
    templateOptions: List<InvoiceTemplateOption>,
    onUpdate: ((InvoiceEditUiState) -> InvoiceEditUiState) -> Unit,
    onAddRow: () -> Unit,
    onRemoveRow: (Int) -> Unit,
    onMoveRow: (Int, Int) -> Unit,
    onUpdateRow: (Int, (InvoiceItemRowState) -> InvoiceItemRowState) -> Unit,
    onPickTemplate: (Int, InvoiceTemplateOption?, String?) -> Unit,
    onSave: () -> Unit,
    onDiscardForm: () -> Unit = {},
    onReceiptPhotoPathChange: (String?) -> Unit = {},
    onBack: () -> Unit,
) {
    var showDiscardConfirm by remember { mutableStateOf(false) }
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
    Column(modifier = Modifier.fillMaxSize()) {
        CurvedHeader(
            title = if (uiState.isNew) "فاکتور تازه" else "ویرایش فاکتور",
            subtitle = "سند، ردیف‌ها و مبلغ‌ها",
            onBack = requestBack,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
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
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            uiState.fieldErrors["form"]?.let { formError ->
                Text(text = formError, color = WorkshopColors.Danger)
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
                WorkshopDropdown(
                    label = "مشتری ثبت‌شده",
                    selectedText = selectedCustomer?.label
                        ?: if (uiState.customerId != null) {
                            "مشتری انتخاب‌شده…"
                        } else {
                            "بدون مشتری ثبت‌شده"
                        },
                    selectedIndex = if (uiState.customerId == null) {
                        0
                    } else {
                        customerOptions.indexOfFirst { it.id == uiState.customerId }
                            .takeIf { it >= 0 }?.plus(1)
                    },
                    options = listOf("بدون مشتری ثبت‌شده") +
                        customerOptions.map { it.label },
                    helper = "اگر مشتری در فهرست نیست، اول از بخش مشتری‌ها ثبتش کن",
                    onSelectIndex = { index ->
                        val id = if (index == 0) null else customerOptions[index - 1].id
                        onUpdate { it.copy(customerId = id) }
                    },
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
                GhostPillButton(
                    text = "افزودن ردیف",
                    onClick = onAddRow,
                    icon = Icons.Filled.Add,
                )
            }

            FormSection(title = "مبلغ‌ها (${uiState.currencyUnit.label})") {
                Text(
                    text = "ترتیب محاسبه: جمع ردیف‌ها + درصد اضافه − تخفیف = جمع کل",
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
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "پرداخت‌شده تا حالا",
                            value = uiState.paidAmount,
                            error = uiState.fieldErrors["paidAmount"],
                            placeholder = "۰",
                            keyboardType = KeyboardType.Number,
                            onValueChange = { value ->
                                onUpdate { it.copy(paidAmount = value) }
                            },
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }
                DetailRow(label = "جمع ردیف‌ها") {
                    RollingAmountText(
                        displayValue = uiState.subtotal,
                        unitLabel = uiState.currencyUnit.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                DetailRow(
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
                DetailRow(label = "تخفیف") {
                    RollingAmountText(
                        displayValue = uiState.discountAmount,
                        unitLabel = uiState.currencyUnit.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                DetailRow(label = "جمع کل") {
                    RollingAmountText(
                        displayValue = uiState.total,
                        unitLabel = uiState.currencyUnit.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                DetailRow(label = "مانده") {
                    RollingAmountText(
                        displayValue = uiState.remaining,
                        unitLabel = uiState.currencyUnit.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                WorkshopTextField(
                    label = "توضیحات",
                    value = uiState.notes,
                    placeholder = "شرایط پرداخت، تحویل و هر نکته‌ای…",
                    singleLine = false,
                    minLines = 3,
                    onValueChange = { value -> onUpdate { it.copy(notes = value) } },
                )
            }

            FormSection(title = "عکس رسید") {
                WorkshopPhotoField(
                    label = "عکس رسید",
                    photoPath = uiState.receiptPhotoPath,
                    directoryName = "invoice-receipts",
                    helper = "عکس رسید پرداخت از گالری یا فایل انتخاب می‌شود و " +
                        "داخل برنامه نگه داشته می‌شود؛ حداکثر ۱۰ مگابایت.",
                    // فایل قبلی بعد از ذخیره موفق پاک می‌شود تا انصراف از
                    // فرم عکس ذخیره‌شده سند را از بین نبرد.
                    deleteFileOnRemove = false,
                    onPhotoPathChange = onReceiptPhotoPathChange,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        // خطا کنار دکمه ذخیره هم دیده می‌شود تا کاربر پایین فرم متوجه شود.
        uiState.fieldErrors.values.firstOrNull()?.let { firstError ->
            Text(
                text = firstError,
                color = WorkshopColors.Danger,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        SavePillButton(
            text = "ذخیره فاکتور",
            state = when {
                uiState.isSaved -> SaveButtonState.SUCCESS
                uiState.isSaving -> SaveButtonState.SAVING
                else -> SaveButtonState.IDLE
            },
            onClick = onSave,
            enabled = !uiState.notFound,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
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
    val lineTotal = if (quantity > 0 && price >= 0) {
        try {
            Math.multiplyExact(quantity, price)
        } catch (e: ArithmeticException) {
            Long.MAX_VALUE
        }
    } else {
        0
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
                    .padding(horizontal = 10.dp, vertical = 8.dp),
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
                templateOptions.indexOfFirst { it.id == row.templateId }
                    .takeIf { it >= 0 }?.plus(1)
            },
            options = listOf("بدون قالب — شرح دستی") +
                templateOptions.map { it.label },
            onSelectIndex = { selected ->
                onPickTemplate(
                    if (selected == 0) null else templateOptions[selected - 1],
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
                    label = "تعداد *",
                    value = row.quantity,
                    placeholder = "۱۰۰۰",
                    keyboardType = KeyboardType.Number,
                    onValueChange = { value -> onUpdateRow { it.copy(quantity = value) } },
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                WorkshopTextField(
                    label = "قیمت واحد ($currencyLabel) *",
                    value = row.unitPrice,
                    placeholder = "۸۵۰۰",
                    keyboardType = KeyboardType.Number,
                    onValueChange = { value -> onUpdateRow { it.copy(unitPrice = value) } },
                )
            }
        }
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
