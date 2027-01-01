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

@Composable
fun ExpenseEditRoute(
    onBack: () -> Unit,
    viewModel: ExpenseEditViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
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
        if (uiState.isSaved) {
            kotlinx.coroutines.delay(650)
            navigateBackOnce()
        }
    }
    ExpenseEditScreen(
        uiState = uiState,
        onUpdate = viewModel::update,
        onSave = viewModel::save,
        onDiscardForm = viewModel::onDiscardForm,
        onBack = navigateBackOnce,
    )
}

@Composable
fun ExpenseEditScreen(
    uiState: ExpenseEditUiState,
    onUpdate: ((ExpenseEditUiState) -> ExpenseEditUiState) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    onDiscardForm: () -> Unit = {},
) {
    var showDiscardConfirm by remember { mutableStateOf(false) }
    var showBladeSheet by remember { mutableStateOf(false) }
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
    // مبلغ معتبر جاری برای کارت مبلغ بالای فرم و متن دکمه ذخیره؛
    // مبلغ خالی یا نامعتبر پیش‌نمایش و مبلغ روی دکمه ندارد و خطایش
    // کنار فیلد مبلغ می‌آید. تعریف بیرون ستون فرم است چون دکمه
    // ذخیره شناور هم بیرون ستون است و به همین مقدار نیاز دارد.
    val amountCheck = checkMoneyInput(
        raw = uiState.amountText,
        unit = uiState.currencyUnit,
        allowEmpty = true,
    )
    val previewAmountToman = amountCheck.amountToman
    ScrollChromeContainer {
    Column(modifier = Modifier.fillMaxSize()) {
        CollapsibleChrome {
        CurvedHeader(
            pill = true,
            title = if (uiState.isNew) "خرج تازه" else "ویرایش خرج",
            subtitle = "خرج کارگاه و اتصال مستقیمش به فاکتور، مشتری یا قالب برش",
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
        val categoryNames = uiState.data.categories.map { it.name }
            .ifEmpty { listOf(uiState.categoryName) }
        // دسته‌های پرتکرار و اخیر برای چیپ‌های سریع زیر مبلغ؛ فهرست
        // کامل دسته‌ها همچنان در کشویی مشخصات خرج است.
        val frequentCategories = remember(uiState.data.expenses, categoryNames) {
            FinanceCalculator.frequentExpenseCategories(
                expenses = uiState.data.expenses,
                categoryNames = categoryNames,
                limit = 6,
            ).distinct().filter { it.isNotBlank() }
        }
        // دسته‌ای که با ذخیره ثبت می‌شود: دسته تازه تایپ‌شده بر دسته
        // انتخاب‌شده مقدم است، مثل خود ذخیره.
        val effectiveCategoryName = uiState.newCategoryText.trim()
            .ifBlank { uiState.categoryName }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = WorkshopSpacing.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(WorkshopSpacing.CardGap),
        ) {
            uiState.fieldErrors["form"]?.let { formError ->
                Text(text = formError, color = WorkshopColors.Danger)
            }
            // کارت خرج سریع بالای فرم: عنوان و دسته و روش پرداخت، مبلغ
            // غلتان بزرگ، فیلد مبلغ و چیپ‌های آماده و دسته‌های پرتکرار
            // همان‌جا؛ عنوان خرج و بقیه مشخصات بعد از این کارت می‌آید.
            WorkshopCard(glass = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ExpenseCategoryIcon(
                        categoryName = effectiveCategoryName,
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
                            text = if (effectiveCategoryName ==
                                BLADE_CATEGORY_NAME
                            ) {
                                val detail = buildBladeCategoryDetail(
                                    selected = uiState.bladeSelected,
                                    otherText = uiState.bladeOtherText,
                                )
                                if (detail == null) {
                                    effectiveCategoryName
                                } else {
                                    "$effectiveCategoryName · $detail"
                                }
                            } else {
                                effectiveCategoryName
                            },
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
                        style = MaterialTheme.typography.headlineMedium,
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
                Spacer(modifier = Modifier.height(14.dp))
                WorkshopTextField(
                    label = "مبلغ (${uiState.currencyUnit.label}) *",
                    value = uiState.amountText,
                    error = amountCheck.error
                        ?: uiState.fieldErrors["amount"],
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
                Spacer(modifier = Modifier.height(10.dp))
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
                if (frequentCategories.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "دسته‌های پرتکرار و اخیر",
                        style = MaterialTheme.typography.labelMedium,
                        color = WorkshopColors.Muted,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        frequentCategories.forEach { categoryName ->
                            FrequentCategoryChip(
                                categoryName = categoryName,
                                // وقتی دسته تازه تایپ شده، ذخیره همان
                                // را می‌گیرد و هیچ چیپی انتخاب‌شده نیست.
                                selected = uiState.newCategoryText.isBlank() &&
                                    categoryName == uiState.categoryName,
                                onClick = {
                                    onUpdate {
                                        it.copy(
                                            categoryName = categoryName,
                                            newCategoryText = "",
                                        )
                                    }
                                    if (categoryName ==
                                        BLADE_CATEGORY_NAME
                                    ) {
                                        showBladeSheet = true
                                    }
                                },
                            )
                        }
                    }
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
                        if (categoryNames[index] == BLADE_CATEGORY_NAME) {
                            showBladeSheet = true
                        }
                    },
                )
                if (effectiveCategoryName == BLADE_CATEGORY_NAME) {
                    // ردیف جزئیات دسته تیک‌دار؛ زدن آن پاپ‌آپ تیک‌های
                    // تیغ و قالب و زینک را باز می‌کند.
                    val bladeDetailText = buildBladeCategoryDetail(
                        selected = uiState.bladeSelected,
                        otherText = uiState.bladeOtherText,
                    )
                    Column {
                        Text(
                            text = "جزئیات تیغ و قالب و زینک *",
                            style = MaterialTheme.typography.labelLarge,
                            color = WorkshopColors.Ink,
                            modifier = Modifier.padding(
                                start = 8.dp,
                                bottom = 5.dp,
                            ),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = WorkshopSizes.FieldHeight)
                                .clip(RoundedCornerShape(20.dp))
                                .background(WorkshopColors.Surface2)
                                .border(
                                    1.dp,
                                    if (uiState.fieldErrors
                                            .containsKey("categoryDetail")
                                    ) {
                                        WorkshopColors.Danger
                                    } else {
                                        WorkshopColors.Line
                                    },
                                    RoundedCornerShape(20.dp),
                                )
                                .semantics {
                                    role = Role.Button
                                    contentDescription =
                                        "جزئیات تیغ و قالب و زینک: " +
                                            (bladeDetailText
                                                ?: "انتخاب نشده")
                                }
                                .clickable { showBladeSheet = true }
                                .padding(
                                    horizontal = 16.dp,
                                    vertical = 12.dp,
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = bladeDetailText
                                    ?: "تیغ، قالب یا زینک را تیک بزن…",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (bladeDetailText == null) {
                                    WorkshopColors.Muted
                                } else {
                                    WorkshopColors.Ink
                                },
                            )
                            Icon(
                                imageVector =
                                    Icons.Filled.KeyboardArrowDown,
                                contentDescription =
                                    "انتخاب جزئیات تیغ و قالب و زینک",
                                tint = WorkshopColors.Muted,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        uiState.fieldErrors["categoryDetail"]?.let { error ->
                            Text(
                                text = error,
                                color = WorkshopColors.Danger,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(
                                    start = 8.dp,
                                    top = 4.dp,
                                ),
                            )
                        }
                    }
                }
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
                        label = if (uiState.isRecurringInstance) {
                            "شماره چک"
                        } else {
                            "شماره چک *"
                        },
                        value = uiState.checkNumber,
                        error = uiState.fieldErrors["checkNumber"],
                        helper = if (uiState.isRecurringInstance) {
                            "این خرج نمونه تکرارشونده است؛ شماره چک تازه " +
                                "را هر وقت گرفتی وارد کن، بدون آن هم " +
                                "ویرایش ذخیره می‌شود."
                        } else {
                            null
                        },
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = uiState.isRecurring &&
                                !uiState.isRecurringInstance,
                            enabled = !uiState.isRecurringInstance,
                            role = Role.Switch,
                        ) { checked ->
                            onUpdate { it.copy(isRecurring = checked) }
                        },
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
                        enabled = !uiState.isRecurringInstance,
                        checked = uiState.isRecurring && !uiState.isRecurringInstance,
                        onCheckedChange = null,
                        colors = SwitchDefaults.colors(checkedThumbColor = WorkshopColors.OnKraft, checkedTrackColor = WorkshopColors.Kraft),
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
            Spacer(modifier = Modifier.height(FloatingSaveBottomPadding))
        }
    }
    // دکمه ذخیره شناور روی محتوا، بدون قاب یا نوار سیاه پشت آن؛
    // پدینگ پایین اسکرول محتوا را از زیر آن بیرون نگه می‌دارد.
    if (!uiState.isLoading && !uiState.notFound) FloatingSaveButton(
        text = if (previewAmountToman != null && previewAmountToman > 0) {
            "ذخیره خرج · " + previewAmountToman.toMoneyText(uiState.currencyUnit)
        } else {
            "ذخیره خرج"
        },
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
    if (showBladeSheet) {
        BladeCategorySheet(
            selected = uiState.bladeSelected,
            otherText = uiState.bladeOtherText,
            onDismiss = { showBladeSheet = false },
            onConfirm = { selected, otherText ->
                onUpdate {
                    it.copy(
                        categoryName = BLADE_CATEGORY_NAME,
                        newCategoryText = "",
                        bladeSelected = selected,
                        bladeOtherText = otherText,
                    )
                }
                showBladeSheet = false
            },
        )
    }
}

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
private fun BladeCategorySheet(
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
private fun FrequentCategoryChip(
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
