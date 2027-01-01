package ir.ramin00542.boxmaking.feature.invoices.presentation.edit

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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.FloatingSaveBottomPadding
import ir.ramin00542.boxmaking.core.designsystem.component.FloatingSaveButton
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.SaveButtonState
import ir.ramin00542.boxmaking.core.designsystem.component.ScrollChromeContainer
import ir.ramin00542.boxmaking.core.designsystem.component.WORKSHOP_RECEIPT_PHOTO_HELPER
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopPhotoField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption
import ir.ramin00542.boxmaking.feature.invoices.presentation.preview.InvoicePreviewDialog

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
    onConfirmCreditReversal: () -> Unit = {},
    onDismissCreditReversal: () -> Unit = {},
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
    uiState.pendingCreditReversal?.let { plan ->
        ConfirmDialog(
            title = "برگشت بستانکاری مشتری",
            message = buildString {
                append(
                    "این تغییر منبع بستانکاری مشتری را کم می‌کند. ",
                )
                if (plan.reversalAmount > 0L) {
                    append(
                        "بستانکاری اعمال‌شده به مبلغ " +
                            plan.reversalAmount.toMoneyText(
                                uiState.currencyUnit,
                            ) +
                            " روی فاکتورهای " +
                            plan.entries.joinToString("، ") {
                                it.invoiceNumber.toPersianDigits()
                            } +
                            " با ثبت برگشت در دفتر پرداخت برمی‌گردد و " +
                            "مانده آن فاکتورها دوباره برمی‌گردد. ",
                    )
                }
                if (plan.availableCreditLost > 0L) {
                    append(
                        "بستانکاری قابل اعمال مشتری قبلی به مبلغ " +
                            plan.availableCreditLost.toMoneyText(
                                uiState.currencyUnit,
                            ) +
                            " هم از بین می‌رود یا به مشتری دیگر " +
                            "منتقل می‌شود. ",
                    )
                }
                append("با تأیید تو ذخیره و برگشت با هم انجام شود؟")
            },
            amountToman = plan.reversalAmount.takeIf { it > 0L }
                ?: plan.availableCreditLost.takeIf { it > 0L },
            confirmText = "برگردان و ذخیره کن",
            onConfirm = onConfirmCreditReversal,
            onDismiss = onDismissCreditReversal,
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
    // سربرگ جزو محتوای اسکرول‌شونده است؛ نوار ثابت بالای صفحه نیست
    // و محتوا زیر آن بریده نمی‌شود.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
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
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxWidth().height(420.dp), contentAlignment = Alignment.Center) {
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
                .fillMaxWidth()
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
            InvoiceEditSummarySection(
                uiState = uiState,
                customerOptions = customerOptions,
                onShowPreview = { showPreview = true },
                onShowClearConfirm = { showClearConfirm = true },
            )
            InvoiceEditDocumentSection(
                uiState = uiState,
                customerOptions = customerOptions,
                onUpdate = onUpdate,
                onShowCustomerPicker = { showCustomerPicker = true },
            )

            InvoiceEditItemsSection(
                uiState = uiState,
                templateOptions = templateOptions,
                onAddRow = onAddRow,
                onRemoveRow = onRemoveRow,
                onMoveRow = onMoveRow,
                onUpdateRow = onUpdateRow,
                onPickTemplate = onPickTemplate,
                onShowTemplateMultiPicker = { showTemplateMultiPicker = true },
            )

            InvoiceEditAmountsSection(
                uiState = uiState,
                onUpdate = onUpdate,
                onAddExtraCharge = onAddExtraCharge,
                onRemoveExtraCharge = onRemoveExtraCharge,
                onUpdateExtraCharge = onUpdateExtraCharge,
            )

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
