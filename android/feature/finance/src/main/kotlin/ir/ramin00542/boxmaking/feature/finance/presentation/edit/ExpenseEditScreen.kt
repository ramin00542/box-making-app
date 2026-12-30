package ir.ramin00542.boxmaking.feature.finance.presentation.edit

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.parseMoneyInput
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.designsystem.component.AmountChipsRow
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.ExpenseCategoryIcon
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.PillSearchField
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.SaveButtonState
import ir.ramin00542.boxmaking.core.designsystem.component.SavePillButton
import ir.ramin00542.boxmaking.core.designsystem.component.StatusChip
import ir.ramin00542.boxmaking.core.designsystem.component.WORKSHOP_RECEIPT_PHOTO_HELPER
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.expenseAmountChips
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopPhotoField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSegmentedSelector
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpensePaymentType
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceLinkOption

@Composable
fun ExpenseEditRoute(
    onBack: () -> Unit,
    viewModel: ExpenseEditViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            kotlinx.coroutines.delay(650)
            onBack()
        }
    }
    ExpenseEditScreen(
        uiState = uiState,
        onUpdate = viewModel::update,
        onSave = viewModel::save,
        onBack = onBack,
    )
}

@Composable
fun ExpenseEditScreen(
    uiState: ExpenseEditUiState,
    onUpdate: ((ExpenseEditUiState) -> ExpenseEditUiState) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    var showDiscardConfirm by remember { mutableStateOf(false) }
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
                onBack()
            },
            onDismiss = { showDiscardConfirm = false },
        )
    }
    Column(modifier = Modifier.fillMaxSize()) {
        CurvedHeader(
            title = if (uiState.isNew) "خرج تازه" else "ویرایش خرج",
            subtitle = "خرج کارگاه و اتصال مستقیمش به فاکتور، مشتری یا قالب برش",
            onBack = requestBack,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = WorkshopColors.KraftDeep)
            }
            return@Column
        }
        if (uiState.notFound) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "این خرج پیدا نشد؛ شاید حذف شده باشد.",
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
            // کارت پیش‌نمایش زنده مثل کارت خرج داشبورد: آیکون دسته،
            // وضعیت روش پرداخت و مبلغ بزرگ همان‌طور که تایپ می‌شود.
            // مبلغ نامعتبر پیش‌نمایش ندارد و خطایش کنار فیلد می‌آید.
            val previewAmountToman = try {
                parseMoneyInput(uiState.amountText, uiState.currencyUnit)
            } catch (e: NumberFormatException) {
                null
            }
            WorkshopCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ExpenseCategoryIcon(
                        categoryName = uiState.categoryName,
                        size = 48.dp,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.title.ifBlank {
                                if (uiState.isNew) "خرج تازه" else "ویرایش خرج"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = WorkshopColors.Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = uiState.categoryName,
                            color = WorkshopColors.Muted,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusChip(
                        text = uiState.paymentType.label,
                        containerColor = WorkshopColors.KraftSoft,
                        contentColor = WorkshopColors.KraftDeep,
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "مبلغ خرج",
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                if (previewAmountToman != null && previewAmountToman > 0) {
                    RollingMoneyText(
                        amountToman = previewAmountToman,
                        unit = uiState.currencyUnit,
                        style = MaterialTheme.typography.headlineSmall,
                        color = WorkshopColors.Danger,
                        fontWeight = FontWeight.ExtraBold,
                    )
                } else {
                    Text(
                        text = "مبلغ را وارد کن تا اینجا دیده شود.",
                        color = WorkshopColors.Muted,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            FormSection(title = "مشخصات خرج") {
                WorkshopTextField(
                    label = "عنوان خرج *",
                    value = uiState.title,
                    error = uiState.fieldErrors["title"],
                    placeholder = "مثلاً خرید مقوای سه‌لا…",
                    onValueChange = { value -> onUpdate { it.copy(title = value) } },
                )
                WorkshopTextField(
                    label = "مبلغ (${uiState.currencyUnit.label}) *",
                    value = uiState.amountText,
                    error = uiState.fieldErrors["amount"],
                    helper = "مبلغ را به ${uiState.currencyUnit.label} " +
                        "وارد کن؛ ذخیره همیشه تومان صحیح است" +
                        (if (uiState.currencyUnit == CurrencyUnit.RIAL) {
                            " و مبلغ ریالی باید مضرب ۱۰ باشد."
                        } else {
                            "."
                        }),
                    placeholder = "۰",
                    keyboardType = KeyboardType.Number,
                    onValueChange = { value ->
                        onUpdate { it.copy(amountText = value) }
                    },
                )
                // چیپ مبلغ آماده: مبلغ‌های اخیر خرج‌ها و مبلغ‌های گرد؛
                // مبلغ تومان است و با واحد جاری در فیلد نوشته می‌شود.
                AmountChipsRow(
                    options = expenseAmountChips(
                        uiState.data.expenses
                            .sortedByDescending { it.expenseAt }
                            .map { it.amount },
                    ),
                    unit = uiState.currencyUnit,
                    onPick = { amountToman ->
                        onUpdate {
                            it.copy(
                                amountText = amountToman.toMoneyInputText(
                                    it.currencyUnit,
                                ),
                            )
                        }
                    },
                )
                val categoryNames = uiState.data.categories.map { it.name }
                    .ifEmpty { listOf(uiState.categoryName) }
                WorkshopDropdown(
                    label = "دسته خرج *",
                    selectedText = uiState.categoryName,
                    options = categoryNames,
                    selectedIndex = categoryNames.indexOf(uiState.categoryName)
                        .takeIf { it >= 0 },
                    error = uiState.fieldErrors["category"],
                    onSelectIndex = { index ->
                        onUpdate {
                            it.copy(
                                categoryName = categoryNames[index],
                                newCategoryText = "",
                            )
                        }
                    },
                )
                WorkshopTextField(
                    label = "افزودن دسته تازه",
                    value = uiState.newCategoryText,
                    helper = "اگر دسته خرج موردنظرت در فهرست نیست، نامش " +
                        "را اینجا بنویس؛ با ذخیره خرج، دسته تازه ساخته و " +
                        "برای خرج‌های بعدی هم نگه داشته می‌شود.",
                    placeholder = "نام دسته خرج تازه…",
                    onValueChange = { value ->
                        onUpdate { it.copy(newCategoryText = value) }
                    },
                )
                WorkshopDateField(
                    label = "تاریخ خرج *",
                    millis = uiState.expenseAtMillis,
                    error = uiState.fieldErrors["expenseAt"],
                    onSelect = { millis ->
                        onUpdate { it.copy(expenseAtMillis = millis) }
                    },
                )
            }
            FormSection(title = "روش پرداخت") {
                WorkshopSegmentedSelector(
                    label = "روش پرداخت",
                    options = ExpensePaymentType.entries.map { it.label },
                    selectedIndex = uiState.paymentType.ordinal,
                    onSelectIndex = { index ->
                        onUpdate {
                            it.copy(
                                paymentType =
                                    ExpensePaymentType.entries[index],
                            )
                        }
                    },
                )
                if (uiState.paymentType == ExpensePaymentType.CHECK) {
                    WorkshopTextField(
                        label = "شماره چک *",
                        value = uiState.checkNumber,
                        error = uiState.fieldErrors["checkNumber"],
                        placeholder = "شماره چک…",
                        keyboardType = KeyboardType.Number,
                        onValueChange = { value ->
                            onUpdate { it.copy(checkNumber = value) }
                        },
                    )
                    WorkshopDateField(
                        label = "سررسید چک *",
                        millis = uiState.checkDueAtMillis,
                        error = uiState.fieldErrors["checkDueAt"],
                        onSelect = { millis ->
                            onUpdate { it.copy(checkDueAtMillis = millis) }
                        },
                    )
                }
            }
            FormSection(title = "اتصال مستقیم (اختیاری)") {
                Text(
                    text = "اگر این خرج مستقیم برای یک فاکتور، مشتری یا " +
                        "قالب برش مشخص است، به همان وصلش کن تا سود همان " +
                        "کار درست حساب شود؛ اگر وصل نکنی، خرج عمومی " +
                        "کارگاه می‌ماند و فقط در سود خالص دوره می‌آید.",
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodyMedium,
                )
                SearchableLinkSelector(
                    label = "فاکتور",
                    selectedText = uiState.invoiceNumber?.let { "فاکتور $it" }
                        ?: "بدون اتصال مستقیم",
                    options = uiState.data.invoiceOptions,
                    selectedId = uiState.invoiceId,
                    onSelect = { option ->
                        onUpdate {
                            it.copy(
                                invoiceId = option?.id,
                                invoiceNumber = option?.snapshotName,
                            )
                        }
                    },
                )
                SearchableLinkSelector(
                    label = "مشتری",
                    selectedText = uiState.customerName ?: "بدون اتصال مستقیم",
                    options = uiState.data.customerOptions,
                    selectedId = uiState.customerId,
                    onSelect = { option ->
                        onUpdate {
                            it.copy(
                                customerId = option?.id,
                                customerName = option?.snapshotName,
                            )
                        }
                    },
                )
                SearchableLinkSelector(
                    label = "قالب برش",
                    selectedText = uiState.templateName ?: "بدون اتصال مستقیم",
                    options = uiState.data.templateOptions,
                    selectedId = uiState.templateId,
                    onSelect = { option ->
                        onUpdate {
                            it.copy(
                                templateId = option?.id,
                                templateName = option?.snapshotName,
                            )
                        }
                    },
                )
            }
            FormSection(title = "تکرار، رسید و یادداشت") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "خرج تکرارشونده ماهانه",
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "مثل اجاره و دستمزد؛ خرج هر ماه " +
                                "خودکار ثبت نمی‌شود و در حساب کارگاه با " +
                                "دکمه ثبت خرج این ماه دستی ثبت می‌شود.",
                            color = WorkshopColors.Muted,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    Switch(
                        checked = uiState.isRecurring,
                        onCheckedChange = { checked ->
                            onUpdate { it.copy(isRecurring = checked) }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = WorkshopColors.OnKraft,
                            checkedTrackColor = WorkshopColors.Kraft,
                        ),
                    )
                }
                if (uiState.isRecurring) {
                    WorkshopTextField(
                        label = "روز سررسید ماه شمسی *",
                        value = uiState.recurringDayText,
                        error = uiState.fieldErrors["recurringDay"],
                        helper = "روز سررسید باید عددی بین ۱ تا ۳۱ باشد؛ " +
                            "در ماه کوتاه‌تر آخرین روز ماه است.",
                        placeholder = "۱",
                        keyboardType = KeyboardType.Number,
                        onValueChange = { value ->
                            onUpdate { it.copy(recurringDayText = value) }
                        },
                    )
                }
                WorkshopPhotoField(
                    label = "عکس رسید",
                    photoPath = uiState.receiptPhotoPath,
                    directoryName = "expense-receipts",
                    helper = WORKSHOP_RECEIPT_PHOTO_HELPER,
                    deleteFileOnRemove = false,
                    onPhotoPathChange = { path ->
                        onUpdate { it.copy(receiptPhotoPath = path) }
                    },
                )
                WorkshopTextField(
                    label = "یادداشت",
                    value = uiState.notes,
                    placeholder = "هر نکته‌ای درباره این خرج…",
                    singleLine = false,
                    minLines = 3,
                    onValueChange = { value ->
                        onUpdate { it.copy(notes = value) }
                    },
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
        uiState.fieldErrors.values.firstOrNull()?.let { firstError ->
            Text(
                text = firstError,
                color = WorkshopColors.Danger,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        SavePillButton(
            text = "ذخیره خرج",
            state = when {
                uiState.isSaved -> SaveButtonState.SUCCESS
                uiState.isSaving -> SaveButtonState.SAVING
                else -> SaveButtonState.IDLE
            },
            onClick = onSave,
            enabled = !uiState.notFound,
            // پدینگ بیرون ارتفاع است تا دکمه تمام‌عرض بلندتر شود و
            // فشرده نشود.
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .height(56.dp),
        )
    }
}

/** انتخاب اتصال با برگه پایینی جستجوشونده؛ گزینه اول «بدون اتصال» است. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchableLinkSelector(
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
            sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true,
            ),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = WorkshopColors.Surface,
            scrimColor = Color.Black.copy(alpha = 0.62f),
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

@Composable
private fun LinkOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (selected) WorkshopColors.KraftSoft else WorkshopColors.Surface2,
            )
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(20.dp))
            .semantics {
                role = Role.Button
                contentDescription = title
            }
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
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
