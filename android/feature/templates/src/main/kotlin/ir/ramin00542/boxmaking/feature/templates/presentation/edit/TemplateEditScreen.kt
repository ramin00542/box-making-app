package ir.ramin00542.boxmaking.feature.templates.presentation.edit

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.SaveButtonState
import ir.ramin00542.boxmaking.core.designsystem.component.CollapsibleChrome
import ir.ramin00542.boxmaking.core.designsystem.component.FloatingSaveBottomPadding
import ir.ramin00542.boxmaking.core.designsystem.component.FloatingSaveButton
import ir.ramin00542.boxmaking.core.designsystem.component.ScrollChromeContainer
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.common.BladeType
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopPhotoField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.templates.data.repository.AddCustomOptionResult
import ir.ramin00542.boxmaking.feature.templates.data.repository.CustomOptionItem
import ir.ramin00542.boxmaking.feature.templates.data.repository.RenameCustomOptionResult
import ir.ramin00542.boxmaking.feature.templates.domain.model.CustomerOption
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateStatus
import ir.ramin00542.boxmaking.feature.templates.presentation.KpiGrid
import ir.ramin00542.boxmaking.feature.templates.presentation.KpiPanel
import ir.ramin00542.boxmaking.feature.templates.presentation.StatusDotLabel

@Composable
fun TemplateEditRoute(
    onBack: () -> Unit,
    viewModel: TemplateEditViewModel = hiltViewModel(),
    boxTypeOptionsViewModel: BoxTypeOptionsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val customerOptions by viewModel.customerOptions.collectAsStateWithLifecycle()
    // گزینه‌های «نوع جعبه» ساخته کاربر؛ لیست از خالی شروع می‌شود.
    val boxTypeOptions by boxTypeOptionsViewModel.boxTypeOptions
        .collectAsStateWithLifecycle()
    // گزینه‌های «نوع چاپ» ساخته کاربر؛ لیست از خالی شروع می‌شود.
    val printTypeOptions by boxTypeOptionsViewModel.printTypeOptions
        .collectAsStateWithLifecycle()

    // برگشت فقط یک بار: اگر کاربر در مکث «ذخیره شد» خودش برگردد،
    // برگشت خودکار صفحه زیرین را هم بیرون نمی‌اندازد.
    var backHandled by remember { mutableStateOf(false) }
    val backOnce: () -> Unit = {
        if (!backHandled) {
            backHandled = true
            onBack()
        }
    }
    LaunchedEffect(uiState.isSaved) {
        // مکث کوتاه تا حالت «ذخیره شد» دکمه دیده شود، بعد برگشت.
        if (uiState.isSaved) {
            kotlinx.coroutines.delay(650)
            backOnce()
        }
    }

    TemplateEditScreen(
        uiState = uiState,
        customerOptions = customerOptions,
        boxTypeOptions = boxTypeOptions,
        printTypeOptions = printTypeOptions,
        onUpdate = viewModel::update,
        onSave = viewModel::save,
        onBack = backOnce,
        onPhotoPathChange = viewModel::onPhotoPathChange,
        onDiscardForm = viewModel::onDiscardForm,
        onAddBoxType = boxTypeOptionsViewModel::addBoxType,
        onRenameBoxType = boxTypeOptionsViewModel::renameBoxType,
        onCountBoxTypeUsage = boxTypeOptionsViewModel::countTemplatesUsingBoxType,
        onDeleteBoxType = boxTypeOptionsViewModel::deleteBoxType,
        onAddPrintType = boxTypeOptionsViewModel::addPrintType,
        onRenamePrintType = boxTypeOptionsViewModel::renamePrintType,
        onCountPrintTypeUsage =
            boxTypeOptionsViewModel::countTemplatesUsingPrintType,
        onDeletePrintType = boxTypeOptionsViewModel::deletePrintType,
    )
}

@Composable
fun TemplateEditScreen(
    uiState: TemplateEditUiState,
    customerOptions: List<CustomerOption>,
    onUpdate: ((TemplateEditUiState) -> TemplateEditUiState) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    onPhotoPathChange: (String?) -> Unit = {},
    onDiscardForm: () -> Unit = {},
    // گزینه‌های «نوع جعبه» ساخته کاربر؛ null یعنی هنوز خوانده نشده و
    // فهرست خالی یعنی کاربر هنوز گزینه‌ای نساخته است.
    boxTypeOptions: List<CustomOptionItem>? = null,
    onAddBoxType: suspend (String) -> AddCustomOptionResult = {
        AddCustomOptionResult.Failure("افزودن گزینه انجام نشد؛ دوباره تلاش کن.")
    },
    onRenameBoxType: suspend (Long, String) -> RenameCustomOptionResult =
        { _, _ ->
            RenameCustomOptionResult.Failure(
                "ویرایش گزینه انجام نشد؛ دوباره تلاش کن.",
            )
        },
    onCountBoxTypeUsage: suspend (String) -> Int = { 0 },
    onDeleteBoxType: suspend (Long) -> Boolean = { false },
    // گزینه‌های «نوع چاپ» ساخته کاربر؛ مثل نوع جعبه از خالی شروع می‌شود.
    printTypeOptions: List<CustomOptionItem>? = null,
    onAddPrintType: suspend (String) -> AddCustomOptionResult = {
        AddCustomOptionResult.Failure("افزودن گزینه انجام نشد؛ دوباره تلاش کن.")
    },
    onRenamePrintType: suspend (Long, String) -> RenameCustomOptionResult =
        { _, _ ->
            RenameCustomOptionResult.Failure(
                "ویرایش گزینه انجام نشد؛ دوباره تلاش کن.",
            )
        },
    onCountPrintTypeUsage: suspend (String) -> Int = { 0 },
    onDeletePrintType: suspend (Long) -> Boolean = { false },
) {
    var showDiscardConfirm by rememberSaveable { mutableStateOf(false) }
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
    // نوع جعبه از لیست ساخته کاربر می‌آید و گزینه آماده‌ای ندارد.
    // مقدار واقعی فرم از دو فیلد قدیمی خوانده می‌شود تا متن ذخیره‌شده
    // قالب‌های قبلی (از جمله «سایر» با متن کاربر) حفظ شود؛ قالب تازه‌ای
    // که هنوز انتخاب نکرده، خالی نشان داده می‌شود نه پیش‌فرض قدیمی.
    var userChoseBoxType by rememberSaveable { mutableStateOf(false) }
    val effectiveBoxType = effectiveBoxTypeValue(
        uiState.boxType,
        uiState.customBoxType,
    )
    val displayBoxType = displayBoxTypeValue(
        isNewTemplate = uiState.isNew,
        effectiveValue = effectiveBoxType,
        options = boxTypeOptions.orEmpty(),
        userChoseValue = userChoseBoxType,
    )
    val selectBoxType: (String) -> Unit = { value ->
        userChoseBoxType = true
        val (boxType, customBoxType) = boxTypeFormValues(value)
        onUpdate { it.copy(boxType = boxType, customBoxType = customBoxType) }
    }
    val handleSave: () -> Unit = {
        // پیش از ذخیره، وضعیت فرم با همان چیزی که کاربر می‌بیند یکی
        // می‌شود: قالب تازه بدون انتخاب با مقدار خالی ذخیره می‌شود تا
        // خطای «نوع جعبه را انتخاب کن» بگیرد، و «سایر» ذخیره‌شده قبلی
        // بدون متن جدا هم همان «سایر» می‌ماند و خطای متن نمی‌گیرد.
        when {
            displayBoxType.isBlank() && effectiveBoxType.isNotBlank() ->
                onUpdate { it.copy(boxType = "", customBoxType = "") }
            uiState.boxType == "سایر" && uiState.customBoxType.isBlank() ->
                onUpdate { it.copy(customBoxType = "سایر") }
        }
        onSave()
    }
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
            title = if (uiState.isNew) "قالب برش تازه" else "ویرایش قالب",
            subtitle = "مشخصات، ابعاد و محل نگهداری قالب",
            onBack = requestBack,
            pill = true,
            modifier = Modifier.padding(
                horizontal = WorkshopSizes.ScreenPadding,
                vertical = WorkshopSizes.HeaderVerticalPadding,
            ),
        )
        }

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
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
                    text = "این قالب پیدا نشد؛ شاید حذف شده باشد.",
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
                    horizontal = WorkshopSpacing.ScreenHorizontal,
                    vertical = WorkshopSizes.SectionGap,
                ),
            verticalArrangement = Arrangement.spacedBy(WorkshopSpacing.CardGap),
        ) {
            uiState.fieldErrors["form"]?.let { formError ->
                Text(text = formError, color = WorkshopColors.Danger)
            }
            if (uiState.restoredDraft) {
                Text(
                    text = "پیش‌نویس ذخیره‌نشده قبلی برگردانده شد؛ " +
                        "هنوز ذخیره نشده است.",
                    color = WorkshopColors.Warn,
                    fontWeight = FontWeight.Bold,
                )
            }
            // خلاصه زنده فرم مثل کارت نمونه؛ با تایپ همان لحظه تازه می‌شود.
            WorkshopCard {
                Text(
                    text = uiState.code.ifBlank { "کد قالب" },
                    style = MaterialTheme.typography.labelLarge,
                    color = WorkshopColors.KraftDeep,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = uiState.name.ifBlank { "نام قالب یا جعبه" },
                    style = MaterialTheme.typography.headlineSmall,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(10.dp))
                StatusDotLabel(
                    text = uiState.status.label,
                    color = when (uiState.status) {
                        TemplateStatus.ACTIVE -> WorkshopColors.Ok
                        TemplateStatus.REPAIR -> WorkshopColors.Warn
                        TemplateStatus.ARCHIVED -> WorkshopColors.Muted
                        TemplateStatus.LOST -> WorkshopColors.Danger
                    },
                )
                Spacer(modifier = Modifier.height(18.dp))
                KpiPanel {
                    KpiGrid(
                        items = listOf(
                            "ابعاد" to listOf(
                                uiState.lengthMm,
                                uiState.widthMm,
                                uiState.heightMm,
                            ).filter { it.isNotBlank() }
                                .joinToString("×")
                                .ifBlank { "ثبت نشده" },
                            "تیغه" to (uiState.bladeType?.label ?: "ثبت نشده"),
                            "نوع جعبه" to displayBoxType.ifBlank { "ثبت نشده" },
                            "محل نگهداری" to uiState.storageLocation
                                .ifBlank { "ثبت نشده" },
                        ),
                    )
                }
            }
            FormSection(title = "مشخصات اصلی") {
                WorkshopTextField(
                    label = "کد قالب *",
                    value = uiState.code,
                    error = uiState.fieldErrors["code"],
                    helper = "مثل D-1024؛ یکتا باشد",
                    capitalization = KeyboardCapitalization.Characters,
                    autoCorrectEnabled = false,
                    onValueChange = { value -> onUpdate { it.copy(code = value) } },
                )
                WorkshopTextField(
                    label = "نام قالب یا جعبه *",
                    value = uiState.name,
                    error = uiState.fieldErrors["name"],
                    placeholder = "مثل جعبه درب‌دار شیرینی…",
                    onValueChange = { value -> onUpdate { it.copy(name = value) } },
                )
                val selectedCustomer = customerOptions.firstOrNull { it.id == uiState.customerId }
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
                        onUpdate { it.copy(customerId = id, customerName = "") } // snapshot متن آزاد نمی‌شود
                    },
                )
                WorkshopTextField(
                    label = "مشتری یا برند (متن آزاد)",
                    value = uiState.customerName,
                    enabled = uiState.customerId == null,
                    helper = if (uiState.customerId == null) {
                        "فقط وقتی مشتری ثبت‌شده انتخاب نشده"
                    } else {
                        "مشتری ثبت‌شده انتخاب شده؛ متن آزاد استفاده نمی‌شود"
                    },
                    onValueChange = { value -> onUpdate { it.copy(customerName = value) } },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        BoxTypeOptionField(
                            selectedValue = displayBoxType,
                            options = boxTypeOptions,
                            error = uiState.fieldErrors["boxType"]
                                ?: uiState.fieldErrors["customBoxType"],
                            onSelect = selectBoxType,
                            onAddOption = onAddBoxType,
                            onRenameOption = onRenameBoxType,
                            onCountOptionUsage = onCountBoxTypeUsage,
                            onDeleteOption = onDeleteBoxType,
                            onSelectedValueRenamed = selectBoxType,
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopDropdown(
                            label = "وضعیت",
                            selectedText = uiState.status.label,
                            selectedIndex = TemplateStatus.entries.indexOf(uiState.status),
                            options = TemplateStatus.entries.map { it.label },
                            onSelectIndex = { index ->
                                onUpdate {
                                    it.copy(status = TemplateStatus.entries[index])
                                }
                            },
                        )
                    }
                }
            }

            FormSection(title = "تیغ به تیغ قالب (میلی‌متر)") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "طول",
                            value = uiState.lengthMm,
                            error = uiState.fieldErrors["lengthMm"],
                            keyboardType = KeyboardType.Decimal,
                            onValueChange = { value ->
                                onUpdate { it.copy(lengthMm = value) }
                            },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "عرض",
                            value = uiState.widthMm,
                            error = uiState.fieldErrors["widthMm"],
                            keyboardType = KeyboardType.Decimal,
                            onValueChange = { value ->
                                onUpdate { it.copy(widthMm = value) }
                            },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "ارتفاع",
                            value = uiState.heightMm,
                            error = uiState.fieldErrors["heightMm"],
                            keyboardType = KeyboardType.Decimal,
                            onValueChange = { value ->
                                onUpdate { it.copy(heightMm = value) }
                            },
                        )
                    }
                }
                val bladeOptions = listOf("ثبت نشده") + BladeType.entries.map { it.label }
                WorkshopDropdown(
                    label = "نوع تیغه",
                    selectedText = uiState.bladeType?.label ?: "ثبت نشده",
                    selectedIndex = if (uiState.bladeType == null) {
                        0
                    } else {
                        BladeType.entries.indexOf(uiState.bladeType) + 1
                    },
                    options = bladeOptions,
                    helper = "ضخامت تیغه قالب برش",
                    onSelectIndex = { index ->
                        onUpdate {
                            it.copy(
                                bladeType = if (index == 0) {
                                    null
                                } else {
                                    BladeType.entries[index - 1]
                                },
                            )
                        }
                    },
                )
            }

            FormSection(title = "اندازه ورق (میلی‌متر)") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "عرض ورق",
                            value = uiState.sheetWidthMm,
                            error = uiState.fieldErrors["sheetWidthMm"],
                            keyboardType = KeyboardType.Decimal,
                            onValueChange = { value ->
                                onUpdate { it.copy(sheetWidthMm = value) }
                            },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "طول ورق",
                            value = uiState.sheetHeightMm,
                            error = uiState.fieldErrors["sheetHeightMm"],
                            keyboardType = KeyboardType.Decimal,
                            onValueChange = { value ->
                                onUpdate { it.copy(sheetHeightMm = value) }
                            },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "تعداد در هر ورق",
                            value = uiState.perSheet,
                            error = uiState.fieldErrors["perSheet"],
                            keyboardType = KeyboardType.Number,
                            onValueChange = { value ->
                                onUpdate { it.copy(perSheet = value) }
                            },
                        )
                    }
                }
            }

            FormSection(title = "جنس و چاپ (نوع چاپ)") {
                WorkshopTextField(
                    label = "مقوا یا کارتن (چاپ)",
                    value = uiState.material,
                    onValueChange = { value -> onUpdate { it.copy(material = value) } },
                )
                // نوع چاپ لیست سفارشی کاربر است، مثل نوع جعبه: یک بار
                // اضافه می‌شود و ماندگار است؛ انتخابش اختیاری است.
                // ضخامت و چاپ و روکش قدیمی از فرم حذف شده‌اند ولی داده
                // قالب‌های قبلی در جزئیات قالب حفظ و دیده می‌شود.
                BoxTypeOptionField(
                    selectedValue = uiState.printType,
                    options = printTypeOptions,
                    error = uiState.fieldErrors["printType"],
                    onSelect = { value ->
                        onUpdate { it.copy(printType = value) }
                    },
                    onAddOption = onAddPrintType,
                    onRenameOption = onRenamePrintType,
                    onCountOptionUsage = onCountPrintTypeUsage,
                    onDeleteOption = onDeletePrintType,
                    label = "نوع چاپ",
                    placeholderText = "انتخاب نوع چاپ (اختیاری)",
                    emptyListText = "هنوز گزینه‌ای نساخته‌ای. " +
                        "اولین نوع چاپ را پایین اضافه کن.",
                    addPlaceholderText = "مثل افست، فلکسو…",
                    allowClear = true,
                    clearText = "بدون نوع چاپ",
                    onSelectedValueRenamed = { value ->
                        onUpdate { it.copy(printType = value) }
                    },
                )
            }

            TemplateGlossSection(uiState = uiState, onUpdate = onUpdate)

            TemplateCellophaneSection(uiState = uiState, onUpdate = onUpdate)

            FormSection(title = "نگهداری در کارگاه") {
                WorkshopTextField(
                    label = "محل قالب",
                    value = uiState.storageLocation,
                    helper = "مثل قفسه ۲، ردیف ۳، جا ۵",
                    onValueChange = { value ->
                        onUpdate { it.copy(storageLocation = value) }
                    },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "سازنده قالب",
                            value = uiState.maker,
                            onValueChange = { value ->
                                onUpdate { it.copy(maker = value) }
                            },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "هزینه ساخت (${uiState.currencyUnit.label})",
                            value = uiState.madeCost,
                            error = uiState.fieldErrors["madeCost"],
                            keyboardType = KeyboardType.Number,
                            onValueChange = { value ->
                                onUpdate { it.copy(madeCost = value) }
                            },
                        )
                    }
                }
                WorkshopTextField(
                    label = "تعداد دفعات استفاده",
                    value = uiState.usageCount,
                    error = uiState.fieldErrors["usageCount"],
                    keyboardType = KeyboardType.Number,
                    onValueChange = { value -> onUpdate { it.copy(usageCount = value) } },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopDateField(
                            label = "تاریخ ساخت قالب",
                            millis = uiState.madeAt,
                            allowClear = true,
                            helper = "روزی که قالب ساخته شده",
                            onSelect = { millis ->
                                onUpdate { it.copy(madeAt = millis) }
                            },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopDateField(
                            label = "آخرین استفاده",
                            millis = uiState.lastUsedAt,
                            allowClear = true,
                            helper = "آخرین باری که با قالب برش زده شد",
                            onSelect = { millis ->
                                onUpdate { it.copy(lastUsedAt = millis) }
                            },
                        )
                    }
                }
            }

            FormSection(title = "عکس یا نقشه قالب") {
                WorkshopPhotoField(
                    label = "عکس یا نقشه قالب",
                    photoPath = uiState.photoPath,
                    directoryName = "template-photos",
                    helper = "عکس قالب یا نقشه‌اش از گالری یا فایل انتخاب " +
                        "می‌شود و داخل برنامه نگه داشته می‌شود؛ حداکثر ۱۰ مگابایت.",
                    // فایل قبلی بعد از ذخیره موفق پاک می‌شود تا انصراف از
                    // فرم عکس ذخیره‌شده قالب را از بین نبرد.
                    deleteFileOnRemove = false,
                    onPhotoPathChange = onPhotoPathChange,
                )
            }

            FormSection(title = "توضیحات") {
                WorkshopTextField(
                    label = "برچسب‌ها",
                    value = uiState.tags,
                    helper = "با ویرگول جدا کن",
                    onValueChange = { value -> onUpdate { it.copy(tags = value) } },
                )
                WorkshopTextField(
                    label = "توضیحات",
                    value = uiState.notes,
                    singleLine = false,
                    minLines = 3,
                    onValueChange = { value -> onUpdate { it.copy(notes = value) } },
                )
            }
            Spacer(modifier = Modifier.height(FloatingSaveBottomPadding))
        }
    }
    // دکمه ذخیره شناور مثل فرم مشتری و فاکتور؛ خطا بالای همان دکمه.
    if (!uiState.isLoading && !uiState.notFound) FloatingSaveButton(
        text = "ذخیره قالب",
        state = when {
            uiState.isSaved -> SaveButtonState.SUCCESS
            uiState.isSaving -> SaveButtonState.SAVING
            else -> SaveButtonState.IDLE
        },
        onClick = handleSave,
        enabled = !uiState.notFound,
        errorText = uiState.fieldErrors.values.firstOrNull(),
        modifier = Modifier.align(Alignment.BottomCenter),
    )
    }
}
