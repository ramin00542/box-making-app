package ir.ramin00542.boxmaking.feature.invoices.presentation.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.parseOptionalLong
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.DashedDivider
import ir.ramin00542.boxmaking.core.designsystem.component.DetailRow
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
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
        if (uiState.isSaved) onBack()
    }
    InvoiceEditScreen(
        uiState = uiState,
        customerOptions = customerOptions,
        templateOptions = templateOptions,
        onUpdate = viewModel::update,
        onAddRow = viewModel::addRow,
        onRemoveRow = viewModel::removeRow,
        onUpdateRow = viewModel::updateRow,
        onPickTemplate = viewModel::pickTemplate,
        onSave = viewModel::save,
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
    onUpdateRow: (Int, (InvoiceItemRowState) -> InvoiceItemRowState) -> Unit,
    onPickTemplate: (Int, InvoiceTemplateOption?) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CurvedHeader(
            title = if (uiState.isNew) "فاکتور تازه" else "ویرایش فاکتور",
            subtitle = "سند، ردیف‌ها و مبلغ‌ها",
            onBack = onBack,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = WorkshopColors.KraftDeep)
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
            FormSection(title = "مشخصات سند") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "شماره سند *",
                            value = uiState.number.toPersianDigits(),
                            error = uiState.fieldErrors["number"],
                            helper = "شماره بعدی خودکار پیشنهاد شده؛ قابل ویرایش است",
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
                    selectedText = selectedCustomer?.label ?: "بدون مشتری ثبت‌شده",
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
                    helper = "فقط وقتی مشتری ثبت‌شده انتخاب نشده",
                    placeholder = "نام مشتری…",
                    onValueChange = { value ->
                        onUpdate { it.copy(customerName = value) }
                    },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "تاریخ صدور *",
                            value = uiState.issuedAtText,
                            error = uiState.fieldErrors["issuedAt"],
                            helper = "شمسی، مثل ۱۴۰۵/۰۹/۰۸",
                            keyboardType = KeyboardType.Number,
                            onValueChange = { value ->
                                onUpdate { it.copy(issuedAtText = value) }
                            },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "تاریخ سررسید",
                            value = uiState.dueAtText,
                            error = uiState.fieldErrors["dueAt"],
                            helper = "شمسی و اختیاری",
                            keyboardType = KeyboardType.Number,
                            onValueChange = { value ->
                                onUpdate { it.copy(dueAtText = value) }
                            },
                        )
                    }
                }
                WorkshopDropdown(
                    label = "وضعیت",
                    selectedText = uiState.statusChoice.label,
                    options = InvoiceStatus.choices.map { it.label },
                    helper = "پرداخت‌شده و مانده‌دار از مبلغ پرداخت خودکار حساب می‌شود",
                    onSelectIndex = { index ->
                        onUpdate { it.copy(statusChoice = InvoiceStatus.choices[index]) }
                    },
                )
            }

            FormSection(title = "ردیف‌های کالا / خدمت") {
                uiState.fieldErrors["items"]?.let { error ->
                    Text(text = error, color = WorkshopColors.Danger)
                }
                uiState.rows.forEachIndexed { index, row ->
                    InvoiceRowEditor(
                        index = index,
                        row = row,
                        templateOptions = templateOptions,
                        error = uiState.fieldErrors["item-$index"],
                        canRemove = uiState.rows.size > 1,
                        onUpdateRow = { transform -> onUpdateRow(index, transform) },
                        onPickTemplate = { template -> onPickTemplate(index, template) },
                        onRemove = { onRemoveRow(index) },
                    )
                }
                GhostPillButton(
                    text = "افزودن ردیف",
                    onClick = onAddRow,
                    icon = Icons.Filled.Add,
                )
            }

            FormSection(title = "مبلغ‌ها (تومان)") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
                }
                DetailRow(
                    label = "جمع ردیف‌ها",
                    value = "${uiState.subtotal.toPersianText()} تومان",
                )
                DetailRow(
                    label = "جمع کل",
                    value = "${uiState.total.toPersianText()} تومان",
                )
                DetailRow(
                    label = "مانده",
                    value = "${uiState.remaining.toPersianText()} تومان",
                )
                WorkshopTextField(
                    label = "توضیحات",
                    value = uiState.notes,
                    placeholder = "شرایط پرداخت، تحویل و هر نکته‌ای…",
                    singleLine = false,
                    minLines = 3,
                    onValueChange = { value -> onUpdate { it.copy(notes = value) } },
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        PrimaryPillButton(
            text = if (uiState.isSaving) "در حال ذخیره…" else "ذخیره فاکتور",
            onClick = onSave,
            enabled = !uiState.isSaving,
            icon = Icons.Filled.Check,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        )
    }
}

/** یک ردیف فاکتور در فرم؛ قالب اختیاری شرح را خودکار پر می‌کند. */
@Composable
private fun InvoiceRowEditor(
    index: Int,
    row: InvoiceItemRowState,
    templateOptions: List<InvoiceTemplateOption>,
    error: String?,
    canRemove: Boolean,
    onUpdateRow: ((InvoiceItemRowState) -> InvoiceItemRowState) -> Unit,
    onPickTemplate: (InvoiceTemplateOption?) -> Unit,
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
    val lineTotal = if (quantity > 0 && price >= 0) quantity * price else 0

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
        val selectedTemplate = templateOptions.firstOrNull { it.id == row.templateId }
        WorkshopDropdown(
            label = "قالب برش (اختیاری)",
            selectedText = selectedTemplate?.label ?: "بدون قالب — شرح دستی",
            options = listOf("بدون قالب — شرح دستی") +
                templateOptions.map { it.label },
            onSelectIndex = { selected ->
                onPickTemplate(
                    if (selected == 0) null else templateOptions[selected - 1],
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
                    label = "قیمت واحد (تومان) *",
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
                Text(
                    text = "${lineTotal.toPersianText()} تومان",
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            if (canRemove) {
                Spacer(modifier = Modifier.padding(horizontal = 5.dp))
                GhostPillButton(
                    text = "حذف ردیف",
                    onClick = onRemove,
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
