package ir.ramin00542.boxmaking.feature.invoices.presentation.detail

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.checkMoneyInput
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianMeasureText
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.AmountChipsRow
import ir.ramin00542.boxmaking.core.designsystem.component.AmountSlider
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.SegmentedProgressBar
import ir.ramin00542.boxmaking.core.designsystem.component.paidFraction
import ir.ramin00542.boxmaking.core.designsystem.component.paymentAmountChips
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WORKSHOP_RECEIPT_PHOTO_HELPER
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopPhotoField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.component.CollapsibleChrome
import ir.ramin00542.boxmaking.core.designsystem.component.ScrollChromeContainer
import ir.ramin00542.boxmaking.core.designsystem.component.ExpandableActionFab
import ir.ramin00542.boxmaking.core.designsystem.component.ExpandableFabAction
import ir.ramin00542.boxmaking.core.designsystem.component.ExpandableFabBottomPadding
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSegmentedSelector
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalWorkshopName
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoicePayment
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.canAcceptPayment
import ir.ramin00542.boxmaking.feature.invoices.domain.model.paidPercentInt
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.feature.invoices.domain.model.UnitDiscountMode
import ir.ramin00542.boxmaking.feature.invoices.presentation.list.InvoiceStatusChip
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.invoices.presentation.preview.InvoicePreviewDialog
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceShareSheet
import ir.ramin00542.boxmaking.feature.invoices.presentation.KpiPanel
import ir.ramin00542.boxmaking.feature.invoices.presentation.KpiRow
import ir.ramin00542.boxmaking.feature.invoices.presentation.MinimalSectionLabel
import ir.ramin00542.boxmaking.feature.invoices.presentation.StatusDotLabel
import kotlinx.coroutines.launch

@Composable
fun InvoiceDetailRoute(
    onBack: () -> Unit,
    onEditInvoice: (Long) -> Unit,
    viewModel: InvoiceDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val customerExportInfo by viewModel.customerExportInfo
        .collectAsStateWithLifecycle()
    var navigatedBack by remember { mutableStateOf(false) }
    val navigateBackOnce: () -> Unit = {
        if (!navigatedBack) {
            navigatedBack = true
            onBack()
        }
    }
    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) navigateBackOnce()
    }
    InvoiceDetailScreen(
        uiState = uiState,
        onBack = navigateBackOnce,
        onEdit = { onEditInvoice(viewModel.invoiceId) },
        onPaymentTextChange = viewModel::onPaymentTextChange,
        onPaymentTypeChange = viewModel::onPaymentTypeChange,
        onCheckNumberChange = viewModel::onCheckNumberChange,
        onCheckDueAtChange = viewModel::onCheckDueAtChange,
        onRecordPayment = viewModel::onRecordPayment,
        onApplyCustomerCredit = viewModel::onApplyCustomerCredit,
        onMarkPaid = viewModel::onMarkPaid,
        onSetStatus = viewModel::onSetStatus,
        onIssueInvoice = viewModel::onIssueInvoice,
        onRevertToProforma = viewModel::onRevertToProforma,
        onSetDeliveryStatus = viewModel::onSetDeliveryStatus,
        onReceiptPhotoPathChange = viewModel::onReceiptPhotoPathChange,
        onDelete = viewModel::onDelete,
        settings = settings,
        onShareTextWithFileChange =
            viewModel::onShareTextWithFileChange,
        customerInfo = customerExportInfo,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InvoiceDetailScreen(
    uiState: InvoiceDetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onPaymentTextChange: (String) -> Unit,
    onRecordPayment: () -> Unit,
    onApplyCustomerCredit: (Long) -> Unit = {},
    onMarkPaid: () -> Unit,
    onSetStatus: (InvoiceStatus) -> Unit,
    onDelete: () -> Unit,
    onPaymentTypeChange: (PaymentType) -> Unit = {},
    onCheckNumberChange: (String) -> Unit = {},
    onCheckDueAtChange: (Long?) -> Unit = {},
    onIssueInvoice: () -> Unit = {},
    onRevertToProforma: () -> Unit = {},
    onSetDeliveryStatus: (DeliveryStatus) -> Unit = {},
    onReceiptPhotoPathChange: (String?) -> Unit = {},
    settings: AppSettings,
    onShareTextWithFileChange: (Boolean) -> Unit = {},
    customerInfo: InvoiceCustomerExportInfo = InvoiceCustomerExportInfo(),
) {
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }
    var showCancelConfirm by rememberSaveable { mutableStateOf(false) }
    var showIssueConfirm by rememberSaveable { mutableStateOf(false) }
    var showRevertConfirm by rememberSaveable { mutableStateOf(false) }
    var showMarkPaidConfirm by rememberSaveable { mutableStateOf(false) }
    var showPreview by rememberSaveable { mutableStateOf(false) }
    var showShareSheet by rememberSaveable { mutableStateOf(false) }
    var showApplyCreditConfirm by rememberSaveable { mutableStateOf(false) }
    val detailScrollState = rememberScrollState()
    val detailScope = rememberCoroutineScope()
    var paymentSectionY by remember { mutableStateOf(0) }
    if (showPreview && uiState.invoice != null) {
        InvoicePreviewDialog(
            invoice = uiState.invoice,
            settings = settings,
            currencyUnit = LocalCurrencyUnit.current,
            onDismiss = { showPreview = false },
            onShareTextWithFileChange = onShareTextWithFileChange,
            customerInfo = customerInfo,
        )
    }
    if (showShareSheet && uiState.invoice != null) {
        InvoiceShareSheet(
            invoice = uiState.invoice,
            settings = settings,
            currencyUnit = LocalCurrencyUnit.current,
            onDismiss = { showShareSheet = false },
            onShareTextWithFileChange = onShareTextWithFileChange,
            customerInfo = customerInfo,
        )
    }
    val invoice = uiState.invoice
    // حین پرداخت/حذف/تغییر وضعیت برگشت عملیات را نیمه‌کاره نمی‌کند.
    BackHandler(enabled = uiState.isBusy) { }

    ScrollChromeContainer {
    Box(modifier = Modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize()) {
        CollapsibleChrome {
        CurvedHeader(
            pill = true,
            title = invoice?.let { "${it.type.label} ${it.number.toPersianDigits()}" }
                ?: "فاکتور",
            subtitle = invoice?.displayCustomer,
            onBack = { if (!uiState.isBusy) onBack() },
            modifier = Modifier.padding(
                horizontal = WorkshopSizes.ScreenPadding,
                vertical = WorkshopSizes.HeaderVerticalPadding,
            ),
            action = invoice?.let { { InvoiceStatusChip(status = it.status) } },
        )
        }

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = WorkshopColors.KraftDeep)
            }
            return@Column
        }
        if (invoice == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "این فاکتور پیدا نشد.", color = WorkshopColors.Muted)
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(detailScrollState)
                .padding(horizontal = WorkshopSpacing.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(WorkshopSpacing.CardGap),
        ) {
            // کارت قهرمان سند: شماره و مشتری بزرگ، وضعیت‌های نقطه‌ای
            // و شاخص‌های تاریخ/سررسید/جمع/مانده مثل KPI نمونه.
            WorkshopCard {
                Text(
                    text = "${invoice.type.label} ${invoice.number.toPersianDigits()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = WorkshopColors.KraftDeep,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = invoice.displayCustomer,
                    style = MaterialTheme.typography.headlineSmall,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StatusDotLabel(
                        text = invoice.status.label,
                        color = when (invoice.status) {
                            InvoiceStatus.PAID -> WorkshopColors.Ok
                            InvoiceStatus.CANCELLED -> WorkshopColors.Danger
                            InvoiceStatus.DRAFT -> WorkshopColors.Muted
                            else -> WorkshopColors.Warn
                        },
                    )
                    StatusDotLabel(
                        text = invoice.deliveryStatus.label,
                        color = if (
                            invoice.deliveryStatus == DeliveryStatus.SENT
                        ) {
                            WorkshopColors.Ok
                        } else {
                            WorkshopColors.Muted
                        },
                    )
                    if (invoice.isOverdue(System.currentTimeMillis())) {
                        StatusDotLabel(
                            text = "سررسید گذشته",
                            color = WorkshopColors.Danger,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                KpiPanel {
                    KpiRow(
                        label = "تاریخ صدور",
                        value = formatPersianDate(invoice.issuedAt),
                    )
                    KpiRow(
                        label = "سررسید",
                        value = invoice.dueAt?.let { formatPersianDate(it) }
                            ?: "ثبت نشده",
                    )
                    KpiRow(label = "جمع کل") {
                        RollingMoneyText(
                            amountToman = invoice.total,
                            unit = LocalCurrencyUnit.current,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    KpiRow(label = "مانده") {
                        RollingMoneyText(
                            amountToman = invoice.remaining,
                            unit = LocalCurrencyUnit.current,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (invoice.remaining > 0) {
                                WorkshopColors.Warn
                            } else {
                                WorkshopColors.Ok
                            },
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }

            // بستانکاری مشتری و اضافه‌پرداخت سند در کارت اصلی روشن است.
            if (invoice.overpaidAmount > 0 ||
                (customerInfo.availableCreditToman ?: 0L) > 0
            ) {
                FormSection(title = "بستانکاری مشتری") {
                    if (invoice.overpaidAmount > 0) {
                        KpiRow(label = "اضافه‌پرداخت این سند") {
                            RollingMoneyText(
                                amountToman = invoice.overpaidAmount,
                                unit = LocalCurrencyUnit.current,
                                style = MaterialTheme.typography.bodyMedium,
                                color = WorkshopColors.Ok,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                    val availableCredit =
                        customerInfo.availableCreditToman ?: 0L
                    if (availableCredit > 0) {
                        KpiRow(label = "بستانکاری قابل اعمال") {
                            RollingMoneyText(
                                amountToman = availableCredit,
                                unit = LocalCurrencyUnit.current,
                                style = MaterialTheme.typography.bodyMedium,
                                color = WorkshopColors.Ok,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        if (invoice.remaining > 0 &&
                            invoice.customerId != null &&
                            invoice.canAcceptPayment()
                        ) {
                            PrimaryPillButton(
                                text = "اعمال بستانکاری روی این فاکتور",
                                onClick = { showApplyCreditConfirm = true },
                                enabled = !uiState.isBusy,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            FormSection(title = "مشخصات سند") {
                val workshopName = LocalWorkshopName.current
                if (workshopName.isNotBlank()) {
                    KpiRow(label = "کارگاه", value = workshopName)
                }
                KpiRow(label = "مشتری", value = invoice.displayCustomer)
                KpiRow(
                    label = "تاریخ صدور",
                    value = formatPersianDate(invoice.issuedAt),
                )
                KpiRow(
                    label = "تاریخ سررسید",
                    value = invoice.dueAt?.let { formatPersianDate(it) } ?: "ندارد",
                )
                invoice.issuedConfirmedAt?.let { confirmedAt ->
                    KpiRow(
                        label = "تاریخ تأیید صدور",
                        value = formatPersianDate(confirmedAt),
                    )
                }
                // هر دو گزینه ارسال روشن و قابل تغییر است، نه فقط
                // یک دکمه ثبت؛ گزینه جاری برجسته دیده می‌شود.
                WorkshopSegmentedSelector(
                    label = "وضعیت ارسال",
                    options = listOf("ارسال نشده", "ارسال شده"),
                    selectedIndex = if (
                        invoice.deliveryStatus == DeliveryStatus.SENT
                    ) {
                        1
                    } else {
                        0
                    },
                    // پیش‌نویس و لغوشده تازه ارسال‌شده نمی‌شوند؛
                    // برگرداندن سند ارسال‌شده به ارسال‌نشده آزاد است.
                    enabled = !uiState.isBusy &&
                        (invoice.deliveryStatus == DeliveryStatus.SENT ||
                            (invoice.status != InvoiceStatus.DRAFT &&
                                invoice.status != InvoiceStatus.CANCELLED)),
                    helper = "وضعیت ارسال سند؛ در فیلتر فاکتورها هم همین است",
                    onSelectIndex = { index ->
                        val target = if (index == 1) {
                            DeliveryStatus.SENT
                        } else {
                            DeliveryStatus.NOT_SENT
                        }
                        if (target != invoice.deliveryStatus) {
                            onSetDeliveryStatus(target)
                        }
                    },
                )
                if ((invoice.status == InvoiceStatus.DRAFT ||
                        invoice.status == InvoiceStatus.CANCELLED) &&
                    invoice.deliveryStatus != DeliveryStatus.SENT
                ) {
                    Text(
                        text = "سند پیش‌نویس یا لغوشده ارسال‌شده نمی‌شود؛ " +
                            "اول سند را صادر کن.",
                        color = WorkshopColors.Muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                if (!invoice.printNotes.isNullOrBlank()) {
                    KpiRow(label = "توضیحات چاپی", value = invoice.printNotes)
                }
                if (!invoice.notes.isNullOrBlank()) {
                    KpiRow(
                        label = "یادداشت داخلی (در چاپ دیده نمی‌شود)",
                        value = invoice.notes,
                    )
                }
            }

            MinimalSectionLabel(text = "ردیف‌های سند")
            invoice.items.forEach { item ->
                WorkshopCard {
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.titleLarge,
                        color = WorkshopColors.Ink,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    KpiPanel {
                        KpiRow(
                            label = "تعداد",
                            value = "${item.quantity.toPersianText()} ${item.unit}",
                        )
                        KpiRow(
                            label = "فی",
                            value = item.unitPrice.toMoneyText(
                                LocalCurrencyUnit.current,
                            ),
                        )
                        if (item.unitDiscountValue > 0) {
                            KpiRow(
                                label = "تخفیف واحد",
                                value = when (item.unitDiscountMode) {
                                    UnitDiscountMode.AMOUNT ->
                                        item.unitDiscountAmount.toMoneyText(
                                            LocalCurrencyUnit.current,
                                        )
                                    UnitDiscountMode.PERCENT ->
                                        "${(item.unitDiscountValue / 100.0)
                                            .toPersianMeasureText()}٪"
                                },
                            )
                        }
                        KpiRow(label = "جمع ردیف") {
                            RollingMoneyText(
                                amountToman = item.lineTotal,
                                unit = LocalCurrencyUnit.current,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        // قیمت خرید و سود داخلی فقط در جزئیات کارگاه
                        // دیده می‌شود و در خروجی مشتری نیست.
                        if (item.purchaseUnitPrice != null) {
                            KpiRow(
                                label = "قیمت خرید واحد (داخلی)",
                                value = item.purchaseUnitPrice.toMoneyText(
                                    LocalCurrencyUnit.current,
                                ),
                            )
                            item.unitProfit?.let { unitProfit ->
                                KpiRow(label = "سود هر واحد") {
                                    RollingMoneyText(
                                        amountToman = unitProfit,
                                        unit = LocalCurrencyUnit.current,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (unitProfit < 0) {
                                            WorkshopColors.Danger
                                        } else {
                                            WorkshopColors.Ok
                                        },
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                            item.lineProfit?.let { lineProfit ->
                                KpiRow(label = "سود کل ردیف") {
                                    RollingMoneyText(
                                        amountToman = lineProfit,
                                        unit = LocalCurrencyUnit.current,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (lineProfit < 0) {
                                            WorkshopColors.Danger
                                        } else {
                                            WorkshopColors.Ok
                                        },
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        } else {
                            KpiRow(
                                label = "قیمت خرید و سود ردیف",
                                value = "ثبت نشده",
                            )
                        }
                    }
                }
            }

            FormSection(title = "مبلغ‌ها") {
                KpiRow(label = "جمع ردیف‌ها") {
                    RollingMoneyText(
                        amountToman = invoice.subtotal,
                        unit = LocalCurrencyUnit.current,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (invoice.surchargeBasisPoints > 0 || invoice.surchargeAmount > 0) {
                    KpiRow(
                        label = "درصد اضافه " +
                            "(${invoice.surchargePercent.toPersianMeasureText()}٪)",
                    ) {
                        RollingMoneyText(
                            amountToman = invoice.surchargeAmount,
                            unit = LocalCurrencyUnit.current,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                if (invoice.discount > 0) {
                    KpiRow(label = "تخفیف") {
                        RollingMoneyText(
                            amountToman = invoice.discount,
                            unit = LocalCurrencyUnit.current,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                if (invoice.extraCharges.isNotEmpty()) {
                    invoice.extraCharges
                        .sortedBy { it.sortOrder }
                        .forEach { charge ->
                            if (charge.amount > 0) {
                                KpiRow(
                                    label = charge.title
                                        .ifBlank { "هزینه اضافی" },
                                ) {
                                    RollingMoneyText(
                                        amountToman = charge.amount,
                                        unit = LocalCurrencyUnit.current,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    if (invoice.extraCharges.size > 1) {
                        KpiRow(label = "جمع هزینه‌های اضافی") {
                            RollingMoneyText(
                                amountToman = invoice.effectiveExtraFee,
                                unit = LocalCurrencyUnit.current,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                } else if (invoice.extraFee > 0) {
                    KpiRow(
                        label = invoice.extraFeeLabel
                            ?.takeIf { it.isNotBlank() } ?: "هزینه اضافی",
                    ) {
                        RollingMoneyText(
                            amountToman = invoice.extraFee,
                            unit = LocalCurrencyUnit.current,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                if (invoice.vatEnabled && invoice.vatAmount > 0) {
                    KpiRow(
                        label = "مالیات بر ارزش افزوده (" +
                            "${invoice.vatPercent.toPersianMeasureText()}٪)",
                    ) {
                        RollingMoneyText(
                            amountToman = invoice.vatAmount,
                            unit = LocalCurrencyUnit.current,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                KpiRow(label = "جمع کل") {
                    RollingMoneyText(
                        amountToman = invoice.total,
                        unit = LocalCurrencyUnit.current,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                KpiRow(label = "پرداخت‌شده") {
                    RollingMoneyText(
                        amountToman = invoice.paidAmount,
                        unit = LocalCurrencyUnit.current,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            if (invoice.remaining > 0) {
                                WorkshopColors.Warn.copy(alpha = 0.16f)
                            } else {
                                WorkshopColors.Ok.copy(alpha = 0.16f)
                            },
                        )
                        .border(1.dp, WorkshopColors.Line, RoundedCornerShape(24.dp))
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(text = "مانده فاکتور", fontWeight = FontWeight.ExtraBold)
                    RollingMoneyText(
                        amountToman = invoice.remaining,
                        unit = LocalCurrencyUnit.current,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (invoice.remaining > 0) {
                            WorkshopColors.Warn
                        } else {
                            WorkshopColors.Ok
                        },
                    )
                }
                if (invoice.total > 0 &&
                    invoice.status != InvoiceStatus.CANCELLED &&
                    invoice.status != InvoiceStatus.DRAFT
                ) {
                    val paidPercent = paidPercentInt(
                        invoice.paidAmount,
                        invoice.total,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "پیشرفت پرداخت فاکتور",
                            color = WorkshopColors.Muted,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${paidPercent.toPersianText()}٪ پرداخت‌شده",
                            color = if (invoice.remaining > 0) {
                                WorkshopColors.Warn
                            } else {
                                WorkshopColors.Ok
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    SegmentedProgressBar(
                        fraction = paidFraction(
                            invoice.paidAmount,
                            invoice.total,
                        ),
                        filledColor = if (invoice.remaining > 0) {
                            WorkshopColors.Kraft
                        } else {
                            WorkshopColors.Ok
                        },
                        contentDescription = "پیشرفت پرداخت فاکتور: " +
                            "${paidPercent.toPersianText()} درصد پرداخت‌شده",
                    )
                }
            }

            // سود خرید ردیف‌ها؛ وقتی همه ردیف‌ها قیمت خرید دارند
            // سود واقعی است و وقتی بعضی ندارند فقط سود شناخته‌شده.
            invoice.purchaseProfitSummary.let { summary ->
                if (summary.hasAnyPurchasePrice) {
                    FormSection(title = "سود خرید ردیف‌ها (داخلی)") {
                        KpiRow(label = "هزینه خرید شناخته‌شده") {
                            RollingMoneyText(
                                amountToman = summary.knownPurchaseCost,
                                unit = LocalCurrencyUnit.current,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        summary.knownItemProfit?.let { itemProfit ->
                            KpiRow(
                                label = if (summary.isComplete) {
                                    "سود واقعی ردیف‌ها"
                                } else {
                                    "سود شناخته‌شده ردیف‌ها"
                                },
                            ) {
                                RollingMoneyText(
                                    amountToman = itemProfit,
                                    unit = LocalCurrencyUnit.current,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (itemProfit < 0) {
                                        WorkshopColors.Danger
                                    } else {
                                        WorkshopColors.Ok
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                        if (summary.isPartial) {
                            Text(
                                text = "قیمت خرید " +
                                    "${(summary.itemCount - summary.pricedItemCount).toPersianText()} " +
                                    "ردیف ثبت نشده؛ سود بالا فقط ردیف‌های " +
                                    "دارای قیمت خرید است و در خروجی مشتری " +
                                    "دیده نمی‌شود.",
                                color = WorkshopColors.Muted,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }

            uiState.profit?.let { profit ->
                FormSection(title = "سود این فاکتور") {
                    KpiRow(label = "فروش") {
                        RollingMoneyText(
                            amountToman = profit.sales,
                            unit = LocalCurrencyUnit.current,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    KpiRow(label = "خرج وصل‌شده به فاکتور") {
                        RollingMoneyText(
                            amountToman = profit.expenses,
                            unit = LocalCurrencyUnit.current,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    KpiRow(label = "سود ناخالص") {
                        RollingMoneyText(
                            amountToman = profit.profit,
                            unit = LocalCurrencyUnit.current,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (profit.profit < 0) {
                                WorkshopColors.Danger
                            } else {
                                WorkshopColors.Ok
                            },
                        )
                    }
                    KpiRow(
                        label = "درصد سود از فروش",
                        value = FinanceCalculator.formatProfitPercent(
                            profit.profitPercentBasisPoints,
                        ),
                    )
                    KpiRow(label = "دریافتی ثبت‌شده تا امروز") {
                        RollingMoneyText(
                            amountToman = profit.received,
                            unit = LocalCurrencyUnit.current,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = "خرج عمومی کارگاه در سود این فاکتور نیست و " +
                            "در گزارش حساب کارگاه جدا حساب می‌شود.",
                        color = WorkshopColors.Muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            if (invoice.paidAmount > 0 && !invoice.canAcceptPayment()) {
                Text(
                    text = "این سند پرداخت ثبت‌شده دارد ولی چون " +
                        "${invoice.type.label} با وضعیت " +
                        "${invoice.status.label} است، پرداختش در گزارش " +
                        "مالی شمرده نمی‌شود و پرداخت تازه هم نمی‌گیرد؛ " +
                        "برای شمرده‌شدن آن را صادر کن یا پرداخت را از " +
                        "فرم ویرایش اصلاح کن. داده‌اش خودکار عوض نشده است.",
                    color = WorkshopColors.Warn,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
            }
            PaymentLedgerSection(invoice = invoice)

            FormSection(title = "عکس رسید") {
                WorkshopPhotoField(
                    label = "عکس رسید",
                    photoPath = invoice.receiptPhotoPath,
                    directoryName = "invoice-receipts",
                    helper = WORKSHOP_RECEIPT_PHOTO_HELPER,
                    enabled = !uiState.isBusy,
                    // فایل قبلی بعد از ذخیره موفق مسیر تازه پاک می‌شود.
                    deleteFileOnRemove = false,
                    onPhotoPathChange = onReceiptPhotoPathChange,
                )
            }

            if (uiState.creditDone) {
                Text(
                    text = "بستانکاری روی این فاکتور اعمال شد.",
                    color = WorkshopColors.Ok,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
            }
            if (uiState.paymentDone) {
                Text(
                    text = "پرداخت ثبت شد.",
                    color = WorkshopColors.Ok,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
            }
            if (!invoice.canAcceptPayment() && invoice.remaining > 0 &&
                invoice.status != InvoiceStatus.CANCELLED
            ) {
                FormSection(title = "ثبت پرداخت") {
                    Text(
                        text = if (invoice.type == InvoiceType.PROFORMA) {
                            "برای پیش‌فاکتور پرداخت ثبت نمی‌شود چون در " +
                                "گزارش مالی شمرده نمی‌شود؛ اول آن را با " +
                                "دکمه «صدور فاکتور» صادر کن، بعد پرداخت " +
                                "را همین‌جا ثبت کن."
                        } else {
                            "برای سند پیش‌نویس پرداخت ثبت نمی‌شود؛ اول " +
                                "آن را صادر کن."
                        },
                        color = WorkshopColors.Muted,
                    )
                }
            }
            if (invoice.canAcceptPayment()) {
              Box(
                modifier = Modifier.onGloballyPositioned { coordinates ->
                    paymentSectionY = coordinates.positionInParent().y.toInt()
                },
              ) {
                FormSection(
                    title = if (invoice.remaining > 0) {
                        "ثبت پرداخت"
                    } else {
                        "ثبت پرداخت اضافه و بستانکاری"
                    },
                ) {
                    WorkshopDropdown(
                        label = "نوع پرداخت",
                        selectedText = uiState.paymentType.label,
                        selectedIndex = PaymentType.selectable
                            .indexOf(uiState.paymentType)
                            .takeIf { it >= 0 },
                        options = PaymentType.selectable.map { it.label },
                        onSelectIndex = { index ->
                            onPaymentTypeChange(PaymentType.selectable[index])
                        },
                    )
                    if (uiState.paymentType == PaymentType.CHECK) {
                        WorkshopTextField(
                            label = "شماره چک *",
                            value = uiState.checkNumber,
                            error = uiState.checkNumberError,
                            helper = "برای پرداخت چکی شماره چک لازم است",
                            placeholder = "شماره چک…",
                            onValueChange = onCheckNumberChange,
                        )
                        WorkshopDateField(
                            label = "سررسید چک *",
                            millis = uiState.checkDueAtMillis,
                            error = uiState.checkDueError,
                            helper = "از تقویم شمسی انتخاب کن",
                            onSelect = onCheckDueAtChange,
                        )
                    }
                    // بررسی زنده مبلغ: تایپ و چیپ و اسلایدر و درصد و
                    // مانده بعد از پرداخت همیشه یک عددند. پرداخت بیشتر
                    // از مانده خطا نیست؛ اضافه‌اش بستانکاری مشتری
                    // می‌شود و پیش‌نمایشش پایین روشن دیده می‌شود.
                    val paymentUnitForCheck = LocalCurrencyUnit.current
                    val paymentCheck = checkMoneyInput(
                        raw = uiState.paymentText,
                        unit = paymentUnitForCheck,
                        allowEmpty = true,
                    )
                    // مبلغ ریالی غیرمضرب ۱۰ پیام نزدیک‌ترین مبلغ درست
                    // می‌گیرد؛ همان پیام کنار دکمه ثبت هم دیده می‌شود.
                    val paymentCheckError = rialMultipleOfTenError(
                        raw = uiState.paymentText,
                        unit = paymentUnitForCheck,
                    ) ?: paymentCheck.error
                    val paymentAmountError =
                        paymentCheckError ?: uiState.paymentError
                    WorkshopTextField(
                        label = "ثبت پرداخت تازه (${LocalCurrencyUnit.current.label})",
                        value = uiState.paymentText,
                        error = paymentAmountError,
                        helper = "مانده فعلی ${invoice.remaining.toMoneyText(LocalCurrencyUnit.current)}؛ " +
                            "بیشتر از مانده هم می‌شود و اضافه‌اش بستانکاری مشتری است",
                        placeholder = invoice.remaining.toMoneyInputText(LocalCurrencyUnit.current)
                            .toPersianDigits(),
                        keyboardType = KeyboardType.Number,
                        onValueChange = onPaymentTextChange,
                    )
                    // چیپ مبلغ آماده: مانده کامل، نصف مانده و مبلغ‌های
                    // گرد کوچک‌تر از مانده؛ با واحد جاری در فیلد نوشته
                    // می‌شود و از مانده بیشتر نمی‌شود.
                    val paymentCurrencyUnit = LocalCurrencyUnit.current
                    AmountChipsRow(
                        options = paymentAmountChips(invoice.remaining),
                        unit = paymentCurrencyUnit,
                        onPick = { amountToman ->
                            onPaymentTextChange(
                                amountToman.toMoneyInputText(
                                    paymentCurrencyUnit,
                                ),
                            )
                        },
                    )
                    // پیش‌نمایش فقط از مبلغ معتبر می‌آید؛ مبلغ نامعتبر
                    // اسلایدر و درصد و مانده بعد از پرداخت را روی صفر
                    // نگه می‌دارد و خطایش کنار فیلد دیده می‌شود.
                    val sliderPaymentToman = paymentCheck.amountToman ?: 0L
                    // سقف اسلایدر با مبلغ تایپ‌شده بزرگ می‌شود تا
                    // اضافه‌پرداخت روی اسلایدر و درصد درست دیده شود و
                    // به مانده بریده نشود.
                    val sliderMaxToman = maxOf(
                        invoice.remaining,
                        sliderPaymentToman,
                    )
                    AmountSlider(
                        label = "اسلایدر مبلغ پرداخت",
                        amountToman = sliderPaymentToman,
                        maxToman = sliderMaxToman,
                        unit = paymentCurrencyUnit,
                        helper = "با اسلایدر، مانده بعد از پرداخت و " +
                            "اضافه‌پرداخت و درصد پرداخت‌شده همان لحظه " +
                            "دیده می‌شود؛ مبلغ دقیق را هم می‌توانی در " +
                            "فیلد بالا بنویسی.",
                        onAmountChange = { amountToman ->
                            onPaymentTextChange(
                                if (amountToman == 0L) {
                                    ""
                                } else {
                                    amountToman.toMoneyInputText(
                                        paymentCurrencyUnit,
                                    )
                                },
                            )
                        },
                    )
                    val remainingAfterPayment = maxOf(
                        0L,
                        invoice.remaining - sliderPaymentToman,
                    )
                    val excessAfterPayment = maxOf(
                        0L,
                        sliderPaymentToman - invoice.remaining,
                    )
                    val creditAfterPayment =
                        (customerInfo.availableCreditToman ?: 0L) +
                            excessAfterPayment
                    val paidAfterPercent = if (invoice.total > 0) {
                        (invoice.paidAmount + sliderPaymentToman)
                            .toDouble() / invoice.total.toDouble() * 100.0
                    } else {
                        0.0
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "مانده بعد از این پرداخت",
                                color = WorkshopColors.Muted,
                                style = MaterialTheme.typography.bodySmall,
                            )
                            RollingMoneyText(
                                amountToman = remainingAfterPayment,
                                unit = paymentCurrencyUnit,
                                color = if (remainingAfterPayment == 0L) {
                                    WorkshopColors.Ok
                                } else {
                                    WorkshopColors.Danger
                                },
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "درصد پرداخت‌شده فاکتور",
                                color = WorkshopColors.Muted,
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                text = FinanceCalculator.formatGoalPercent(
                                    paidAfterPercent,
                                ),
                                color = WorkshopColors.KraftDeep,
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                    SegmentedProgressBar(
                        fraction = paidFraction(
                            invoice.paidAmount + sliderPaymentToman,
                            invoice.total,
                        ),
                        segments = 20,
                        contentDescription = "پیشرفت پرداخت فاکتور بعد از " +
                            "این پرداخت ${FinanceCalculator.formatGoalPercent(paidAfterPercent)}",
                    )
                    if (excessAfterPayment > 0) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(WorkshopColors.OkSoft)
                                .border(
                                    1.dp,
                                    WorkshopColors.Line,
                                    RoundedCornerShape(18.dp),
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "اضافه‌پرداخت و بستانکاری مشتری",
                                color = WorkshopColors.Ok,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "این پرداخت مانده را تسویه می‌کند و " +
                                    "${excessAfterPayment.toMoneyText(paymentCurrencyUnit)} " +
                                    "اضافه، بستانکاری مشتری می‌شود. " +
                                    "بستانکاری قابل اعمال او بعد از این " +
                                    "پرداخت ${creditAfterPayment.toMoneyText(paymentCurrencyUnit)} " +
                                    "خواهد بود و روی فاکتور دیگرش با تأیید " +
                                    "تو اعمال می‌شود.",
                                color = WorkshopColors.Ink,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // اضافه‌پرداخت دکمه را نمی‌بندد و لیمویی فعال
                        // است؛ مبلغ نامعتبر دلیل روشن کنار دکمه دارد
                        // و خود دکمه خوانا می‌ماند، نه خاکستری نامرئی.
                        PaymentRecordButton(
                            state = paymentButtonState(
                                check = paymentCheck,
                                remainingToman = invoice.remaining,
                                isBusy = uiState.isBusy,
                                paymentType = uiState.paymentType,
                                checkNumber = uiState.checkNumber,
                                checkDueAtMillis =
                                    uiState.checkDueAtMillis,
                                amountError = paymentCheckError,
                            ),
                            onClick = onRecordPayment,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (invoice.remaining > 0) GhostPillButton(
                            text = "تسویه کامل",
                            onClick = {
                                // چک ناقص تسویه را گیر نمی‌اندازد: نوع پرداخت
                                // به نقدی برمی‌گردد و تأیید تسویه نقدی می‌آید.
                                if (uiState.paymentType == PaymentType.CHECK &&
                                    (uiState.checkNumber.isBlank() ||
                                        uiState.checkDueAtMillis == null)
                                ) {
                                    onPaymentTypeChange(PaymentType.CASH)
                                }
                                showMarkPaidConfirm = true
                            },
                            enabled = !uiState.isBusy,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
              }
            }

            uiState.actionError?.let { actionError ->
                Text(
                    text = actionError,
                    color = WorkshopColors.Danger,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
            }
            if (invoice.paidAmount > 0 &&
                invoice.status != InvoiceStatus.CANCELLED &&
                invoice.type == InvoiceType.INVOICE
            ) {
                Text(
                    text = "چون برای این سند پرداخت ثبت شده است، لغو و " +
                        "برگرداندن به پیش‌فاکتور بسته است تا پرداختش از " +
                        "گزارش مالی حذف نشود.",
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
            }
            Spacer(modifier = Modifier.height(ExpandableFabBottomPadding))
        }
    }
        // همه اقدام‌های سند در شناور بازشونده سمت چپ پایین است؛
        // هیچ اقدامی از صفحه حذف نشده و دکمه بزرگ وسط صفحه نیست.
        if (invoice != null) {
        val canIssue = invoice.status != InvoiceStatus.CANCELLED &&
            (invoice.type == InvoiceType.PROFORMA ||
                invoice.status == InvoiceStatus.DRAFT)
        val hasPayments = invoice.paidAmount != 0L ||
            invoice.payments.any { it.amount != 0L }
        val canRevert = invoice.type == InvoiceType.INVOICE &&
            invoice.status != InvoiceStatus.CANCELLED &&
            !hasPayments &&
            (invoice.issuedConfirmedAt != null ||
                invoice.status != InvoiceStatus.DRAFT)
        val availableCreditForFab =
            customerInfo.availableCreditToman ?: 0L
        ExpandableActionFab(
            contentDescription = "اقدام‌های فاکتور",
            actions = buildList {
                add(
                    ExpandableFabAction(
                        label = "اشتراک‌گذاری",
                        icon = Icons.Filled.Share,
                        isPrimary = true,
                        enabled = !uiState.isBusy,
                        onClick = { showShareSheet = true },
                    ),
                )
                add(
                    ExpandableFabAction(
                        label = "پیش‌نمایش فاکتور",
                        icon = Icons.Filled.Search,
                        enabled = !uiState.isBusy,
                        onClick = { showPreview = true },
                    ),
                )
                if (invoice.canAcceptPayment()) {
                    add(
                        ExpandableFabAction(
                            label = if (invoice.remaining > 0) {
                                "ثبت پرداخت"
                            } else {
                                "ثبت پرداخت اضافه"
                            },
                            icon = Icons.Filled.Check,
                            enabled = !uiState.isBusy,
                            onClick = {
                                detailScope.launch {
                                    detailScrollState.animateScrollTo(
                                        paymentSectionY,
                                    )
                                }
                            },
                        ),
                    )
                }
                if (invoice.canAcceptPayment() && invoice.remaining > 0) {
                    add(
                        ExpandableFabAction(
                            label = "تسویه کامل",
                            icon = Icons.Filled.Check,
                            enabled = !uiState.isBusy,
                            onClick = {
                                if (uiState.paymentType == PaymentType.CHECK &&
                                    (uiState.checkNumber.isBlank() ||
                                        uiState.checkDueAtMillis == null)
                                ) {
                                    onPaymentTypeChange(PaymentType.CASH)
                                }
                                showMarkPaidConfirm = true
                            },
                        ),
                    )
                }
                if (availableCreditForFab > 0 &&
                    invoice.remaining > 0 &&
                    invoice.customerId != null &&
                    invoice.canAcceptPayment()
                ) {
                    add(
                        ExpandableFabAction(
                            label = "اعمال بستانکاری مشتری",
                            icon = Icons.Filled.Check,
                            enabled = !uiState.isBusy,
                            onClick = { showApplyCreditConfirm = true },
                        ),
                    )
                }
                add(
                    ExpandableFabAction(
                        label = "ویرایش فاکتور",
                        icon = Icons.Filled.Edit,
                        enabled = !uiState.isBusy,
                        onClick = onEdit,
                    ),
                )
                add(
                    ExpandableFabAction(
                        label = if (
                            invoice.deliveryStatus == DeliveryStatus.SENT
                        ) {
                            "ثبت ارسال نشده"
                        } else {
                            "ثبت ارسال شده"
                        },
                        icon = Icons.Filled.Check,
                        enabled = !uiState.isBusy &&
                            (invoice.deliveryStatus == DeliveryStatus.SENT ||
                                (invoice.status != InvoiceStatus.DRAFT &&
                                    invoice.status != InvoiceStatus.CANCELLED)),
                        onClick = {
                            onSetDeliveryStatus(
                                if (
                                    invoice.deliveryStatus ==
                                    DeliveryStatus.SENT
                                ) {
                                    DeliveryStatus.NOT_SENT
                                } else {
                                    DeliveryStatus.SENT
                                },
                            )
                        },
                    ),
                )
                if (canIssue) {
                    add(
                        ExpandableFabAction(
                            label = "صدور فاکتور",
                            icon = Icons.Filled.Check,
                            enabled = !uiState.isBusy,
                            onClick = { showIssueConfirm = true },
                        ),
                    )
                }
                if (canRevert) {
                    add(
                        ExpandableFabAction(
                            label = "برگرداندن به پیش‌فاکتور",
                            icon = Icons.Filled.Edit,
                            enabled = !uiState.isBusy,
                            onClick = { showRevertConfirm = true },
                        ),
                    )
                }
                when (invoice.status) {
                    InvoiceStatus.CANCELLED -> add(
                        ExpandableFabAction(
                            label = "برگرداندن از لغو",
                            icon = Icons.Filled.Check,
                            enabled = !uiState.isBusy,
                            onClick = {
                                onSetStatus(InvoiceStatus.ISSUED)
                            },
                        ),
                    )
                    InvoiceStatus.DRAFT -> Unit
                    else -> add(
                        ExpandableFabAction(
                            label = "لغو سند",
                            icon = Icons.Filled.Delete,
                            enabled = !uiState.isBusy && !hasPayments,
                            onClick = { showCancelConfirm = true },
                        ),
                    )
                }
                add(
                    ExpandableFabAction(
                        label = "حذف فاکتور",
                        icon = Icons.Filled.Delete,
                        isDanger = true,
                        enabled = !uiState.isBusy,
                        onClick = { showDeleteConfirm = true },
                    ),
                )
            },
        )
        }
    }
    }

    if (showApplyCreditConfirm && invoice != null) {
        val availableCredit = customerInfo.availableCreditToman ?: 0L
        val applyAmount = minOf(availableCredit, invoice.remaining)
        if (applyAmount > 0) {
            ConfirmDialog(
                title = "اعمال بستانکاری مشتری",
                message = "از بستانکاری مشتری " +
                    "${applyAmount.toMoneyText(LocalCurrencyUnit.current)} " +
                    "روی این فاکتور اعمال شود؟ مانده فاکتور از " +
                    "${invoice.remaining.toMoneyText(LocalCurrencyUnit.current)} " +
                    "به ${(invoice.remaining - applyAmount).toMoneyText(LocalCurrencyUnit.current)} " +
                    "می‌رسد و بستانکاری قابل اعمال مشتری " +
                    "${(availableCredit - applyAmount).toMoneyText(LocalCurrencyUnit.current)} " +
                    "می‌شود. این مبلغ دریافت تازه نیست و در دفتر پرداخت " +
                    "با نوع «بستانکاری» ثبت می‌شود.",
                confirmText = "اعمال کن",
                onConfirm = {
                    showApplyCreditConfirm = false
                    onApplyCustomerCredit(applyAmount)
                },
                onDismiss = { showApplyCreditConfirm = false },
            )
        }
    }
    if (showIssueConfirm) {
        ConfirmDialog(
            title = "صدور فاکتور",
            message = "سند شماره ${invoice?.number?.toPersianDigits()} به فاکتور " +
                "صادرشده تبدیل شود؟ تاریخ صدور امروز ثبت می‌شود و مانده‌اش " +
                "در حساب مشتری شمرده می‌شود.",
            confirmText = "صادر کن",
            onConfirm = {
                showIssueConfirm = false
                onIssueInvoice()
            },
            onDismiss = { showIssueConfirm = false },
        )
    }
    if (showRevertConfirm) {
        ConfirmDialog(
            title = "برگرداندن به پیش‌فاکتور",
            message = "سند شماره ${invoice?.number?.toPersianDigits()} به " +
                "پیش‌فاکتور پیش‌نویس برگردد؟ تاریخ تأیید صدور پاک می‌شود و " +
                "مانده‌اش دیگر در حساب مشتری شمرده نمی‌شود؛ پرداخت‌های " +
                "ثبت‌شده سر جایشان می‌مانند.",
            confirmText = "برگردان",
            onConfirm = {
                showRevertConfirm = false
                onRevertToProforma()
            },
            onDismiss = { showRevertConfirm = false },
        )
    }
    if (showMarkPaidConfirm && invoice != null) {
        ConfirmDialog(
            title = "تسویه کامل",
            message = "مانده سند (${invoice.remaining.toMoneyText(LocalCurrencyUnit.current)}) " +
                "به صورت ${uiState.paymentType.label} تسویه و در دفتر پرداخت ثبت شود؟",
            confirmText = "تسویه کن",
            onConfirm = {
                showMarkPaidConfirm = false
                onMarkPaid()
            },
            onDismiss = { showMarkPaidConfirm = false },
        )
    }
    if (showCancelConfirm) {
        ConfirmDialog(
            title = "لغو سند",
            message = "سند شماره ${invoice?.number?.toPersianDigits()} لغو شود؟",
            confirmText = "لغو کن",
            onConfirm = {
                showCancelConfirm = false
                onSetStatus(InvoiceStatus.CANCELLED)
            },
            onDismiss = { showCancelConfirm = false },
        )
    }
    if (showDeleteConfirm) {
        ConfirmDialog(
            title = "حذف فاکتور ${invoice?.number?.toPersianDigits()}؟",
            message = "این سند حذف می‌شود. " +
                (if ((invoice?.paidAmount ?: 0L) > 0L) {
                    "پرداخت‌های ثبت‌شده‌اش هم از دفتر و گزارش مالی " +
                        "حذف می‌شود. "
                } else {
                    ""
                }) +
                "این کار برگشت ندارد.",
            confirmText = "حذف کن",
            onConfirm = {
                showDeleteConfirm = false
                onDelete()
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }
}

/**
 * دفتر پرداخت سند: آخرین پرداخت جدا و همه پرداخت‌ها با نوع، تاریخ و برای
 * چک شماره و سررسید. سند قدیمیِ بدون دفتر، آخرین پرداخت ذخیره‌شده روی
 * خودش را نشان می‌دهد.
 */
@Composable
private fun PaymentLedgerSection(invoice: Invoice) {
    val payments = invoice.payments.sortedWith(
        compareByDescending<InvoicePayment> { it.paidAt }.thenByDescending { it.id },
    )
    val lastPayment = invoice.lastPayment
    FormSection(title = "دفتر پرداخت‌ها") {
        when {
            lastPayment != null -> {
                Text(
                    text = "آخرین پرداخت",
                    style = MaterialTheme.typography.labelLarge,
                    color = WorkshopColors.KraftDeep,
                    fontWeight = FontWeight.ExtraBold,
                )
                PaymentRow(payment = lastPayment)
            }
            invoice.lastPaymentType != null && invoice.lastPaymentAmount != null -> {
                Text(
                    text = "آخرین پرداخت",
                    style = MaterialTheme.typography.labelLarge,
                    color = WorkshopColors.KraftDeep,
                    fontWeight = FontWeight.ExtraBold,
                )
                PaymentRow(
                    payment = InvoicePayment(
                        amount = invoice.lastPaymentAmount,
                        type = invoice.lastPaymentType,
                        checkNumber = invoice.lastPaymentCheckNumber,
                        checkDueAt = invoice.lastPaymentCheckDueAt,
                        paidAt = invoice.lastPaymentAt ?: 0,
                    ),
                )
            }
            payments.isEmpty() -> Text(
                text = "هنوز پرداختی برای این سند ثبت نشده است.",
                color = WorkshopColors.Muted,
            )
        }
        if (payments.size > 1) {
            Text(
                text = "همه پرداخت‌ها",
                style = MaterialTheme.typography.labelLarge,
                color = WorkshopColors.KraftDeep,
                fontWeight = FontWeight.ExtraBold,
            )
            payments.forEach { payment ->
                PaymentRow(payment = payment)
            }
        }
    }
}

/** یک ردیف دفتر پرداخت با مبلغ غلتان، نوع و جزئیات چک. */
@Composable
private fun PaymentRow(payment: InvoicePayment) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(WorkshopColors.Surface2)
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(24.dp))
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = payment.type.label,
                fontWeight = FontWeight.ExtraBold,
            )
            RollingMoneyText(
                amountToman = payment.amount,
                unit = LocalCurrencyUnit.current,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        if (payment.paidAt > 0) {
            Text(
                text = "تاریخ پرداخت: ${formatPersianDate(payment.paidAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
            )
        }
        if (payment.type == PaymentType.CHECK) {
            Text(
                text = "شماره چک: ${payment.checkNumber?.toPersianDigits() ?: "—"}",
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
            )
            Text(
                text = "سررسید چک: " +
                    (payment.checkDueAt?.let { formatPersianDate(it) } ?: "—"),
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
            )
        }
    }
}
