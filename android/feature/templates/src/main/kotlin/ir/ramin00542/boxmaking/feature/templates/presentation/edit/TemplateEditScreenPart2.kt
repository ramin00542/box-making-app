package ir.ramin00542.boxmaking.feature.templates.presentation.edit

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.FloatingSaveBottomPadding
import ir.ramin00542.boxmaking.core.designsystem.component.FloatingSaveButton
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.SaveButtonState
import ir.ramin00542.boxmaking.core.designsystem.component.ScrollChromeContainer
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopPhotoField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.templates.data.repository.AddCustomOptionResult
import ir.ramin00542.boxmaking.feature.templates.data.repository.CustomOptionItem
import ir.ramin00542.boxmaking.feature.templates.data.repository.RenameCustomOptionResult
import ir.ramin00542.boxmaking.feature.templates.domain.model.CustomerOption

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
    // سربرگ جزو محتوای اسکرول‌شونده است؛ نوار ثابت بالای صفحه نیست
    // و محتوا زیر آن بریده نمی‌شود.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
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

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = WorkshopColors.KraftDeep)
            }
            return@Column
        }

        if (uiState.notFound) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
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
                .fillMaxWidth()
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
            TemplateEditSummaryCard(
                uiState = uiState,
                displayBoxType = displayBoxType,
            )
            TemplateEditMainSection(
                uiState = uiState,
                customerOptions = customerOptions,
                displayBoxType = displayBoxType,
                boxTypeOptions = boxTypeOptions,
                onSelectBoxType = selectBoxType,
                onAddBoxType = onAddBoxType,
                onRenameBoxType = onRenameBoxType,
                onCountBoxTypeUsage = onCountBoxTypeUsage,
                onDeleteBoxType = onDeleteBoxType,
                onUpdate = onUpdate,
            )

            TemplateEditBladeDimensionsSection(
                uiState = uiState,
                onUpdate = onUpdate,
            )

            TemplateEditSheetSizeSection(uiState = uiState, onUpdate = onUpdate)

            TemplateEditMaterialSection(
                uiState = uiState,
                printTypeOptions = printTypeOptions,
                onAddPrintType = onAddPrintType,
                onRenamePrintType = onRenamePrintType,
                onCountPrintTypeUsage = onCountPrintTypeUsage,
                onDeletePrintType = onDeletePrintType,
                onUpdate = onUpdate,
            )

            TemplateGlossSection(uiState = uiState, onUpdate = onUpdate)

            TemplateCellophaneSection(uiState = uiState, onUpdate = onUpdate)

            TemplateEditStorageSection(uiState = uiState, onUpdate = onUpdate)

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
