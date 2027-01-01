package ir.ramin00542.boxmaking.feature.invoices.presentation.detail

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.ScrollChromeContainer
import ir.ramin00542.boxmaking.core.designsystem.component.ExpandableFabBottomPadding
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.HandoverStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolder
import ir.ramin00542.boxmaking.feature.invoices.presentation.list.MoveInvoiceToFolderSheet
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.feature.invoices.presentation.list.InvoiceStatusChip
import ir.ramin00542.boxmaking.feature.invoices.presentation.preview.InvoicePreviewDialog
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceShareSheet
import kotlinx.coroutines.launch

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
    onConfirmCreditReversal: () -> Unit = {},
    onDismissCreditReversal: () -> Unit = {},
    onPaymentTypeChange: (PaymentType) -> Unit = {},
    onCheckNumberChange: (String) -> Unit = {},
    onCheckDueAtChange: (Long?) -> Unit = {},
    onIssueInvoice: () -> Unit = {},
    onRevertToProforma: () -> Unit = {},
    onSetDeliveryStatus: (DeliveryStatus) -> Unit = {},
    onSetHandoverStatus: (HandoverStatus) -> Unit = {},
    onReceiptPhotoPathChange: (String?) -> Unit = {},
    settings: AppSettings,
    onShareTextWithFileChange: (Boolean) -> Unit = {},
    customerInfo: InvoiceCustomerExportInfo = InvoiceCustomerExportInfo(),
    folders: List<InvoiceFolder> = emptyList(),
    onMoveInvoiceToFolder: (Long?, (Boolean) -> Unit) -> Unit =
        { _, result -> result(false) },
    onCreateFolder: (String, (String?) -> Unit) -> Unit =
        { _, result -> result(null) },
) {
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }
    var showCancelConfirm by rememberSaveable { mutableStateOf(false) }
    var showIssueConfirm by rememberSaveable { mutableStateOf(false) }
    var showRevertConfirm by rememberSaveable { mutableStateOf(false) }
    var showMarkPaidConfirm by rememberSaveable { mutableStateOf(false) }
    var showPreview by rememberSaveable { mutableStateOf(false) }
    var showShareSheet by rememberSaveable { mutableStateOf(false) }
    var showApplyCreditConfirm by rememberSaveable { mutableStateOf(false) }
    var showMoveToFolder by rememberSaveable { mutableStateOf(false) }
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
    // سربرگ جزو محتوای اسکرول‌شونده است؛ نوار ثابت بالای صفحه نیست.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(detailScrollState),
    ) {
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

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxWidth().height(420.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = WorkshopColors.KraftDeep)
            }
            return@Column
        }
        if (invoice == null) {
            Box(modifier = Modifier.fillMaxWidth().height(420.dp), contentAlignment = Alignment.Center) {
                Text(text = "این فاکتور پیدا نشد.", color = WorkshopColors.Muted)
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
            InvoiceDetailHeroCard(invoice = invoice)
            InvoiceDetailFolderSection(
                invoice = invoice,
                folders = folders,
                isBusy = uiState.isBusy,
                onMoveClick = { showMoveToFolder = true },
            )
            InvoiceDetailCreditSection(
                invoice = invoice,
                customerInfo = customerInfo,
                isBusy = uiState.isBusy,
                onApplyCreditClick = { showApplyCreditConfirm = true },
            )
            InvoiceDetailDocumentSection(
                invoice = invoice,
                isBusy = uiState.isBusy,
                onSetDeliveryStatus = onSetDeliveryStatus,
                onSetHandoverStatus = onSetHandoverStatus,
            )
            InvoiceDetailItemsSection(invoice = invoice)
            InvoiceDetailAmountsSection(invoice = invoice)
            InvoiceDetailPurchaseProfitSection(invoice = invoice)
            InvoiceDetailInvoiceProfitSection(invoiceProfit = uiState.profit)
            InvoiceDetailLedgerSection(
                invoice = invoice,
                isBusy = uiState.isBusy,
                creditDone = uiState.creditDone,
                paymentDone = uiState.paymentDone,
                onReceiptPhotoPathChange = onReceiptPhotoPathChange,
            )
            InvoiceDetailPaymentSection(
                invoice = invoice,
                uiState = uiState,
                customerInfo = customerInfo,
                onPaymentTextChange = onPaymentTextChange,
                onRecordPayment = onRecordPayment,
                onPaymentTypeChange = onPaymentTypeChange,
                onCheckNumberChange = onCheckNumberChange,
                onCheckDueAtChange = onCheckDueAtChange,
                onPaymentSectionPositioned = { paymentSectionY = it },
                onMarkPaidClick = { showMarkPaidConfirm = true },
            )
            // هشدار سند دفتر پیش از حذف، در خود جزئیات هم دیده می‌شود.
            if (uiState.hasLedgerDocument) {
                InvoiceDetailLedgerWarning()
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
            InvoiceDetailActionFab(
                invoice = invoice,
                uiState = uiState,
                onShareClick = { showShareSheet = true },
                onPreviewClick = { showPreview = true },
                onPaymentClick = {
                    detailScope.launch {
                        detailScrollState.animateScrollTo(paymentSectionY)
                    }
                },
                onMarkPaidClick = { showMarkPaidConfirm = true },
                onEdit = onEdit,
                onSetDeliveryStatus = onSetDeliveryStatus,
                onIssueClick = { showIssueConfirm = true },
                onRevertClick = { showRevertConfirm = true },
                onSetStatus = onSetStatus,
                onCancelClick = { showCancelConfirm = true },
                onDeleteClick = { showDeleteConfirm = true },
                onMoveToFolderClick = { showMoveToFolder = true },
            )
        }
        if (showMoveToFolder && invoice != null) {
            MoveInvoiceToFolderSheet(
                invoice = invoice,
                folders = folders,
                onMove = onMoveInvoiceToFolder,
                onDismiss = { showMoveToFolder = false },
                onCreateFolder = onCreateFolder,
            )
        }
    }
    }

    InvoiceDetailConfirmDialogs(
        invoice = invoice,
        uiState = uiState,
        customerInfo = customerInfo,
        showApplyCreditConfirm = showApplyCreditConfirm,
        showIssueConfirm = showIssueConfirm,
        showRevertConfirm = showRevertConfirm,
        showMarkPaidConfirm = showMarkPaidConfirm,
        showCancelConfirm = showCancelConfirm,
        showDeleteConfirm = showDeleteConfirm,
        onDismissApplyCredit = { showApplyCreditConfirm = false },
        onApplyCustomerCredit = onApplyCustomerCredit,
        onDismissIssue = { showIssueConfirm = false },
        onIssueInvoice = onIssueInvoice,
        onDismissRevert = { showRevertConfirm = false },
        onRevertToProforma = onRevertToProforma,
        onDismissMarkPaid = { showMarkPaidConfirm = false },
        onMarkPaid = onMarkPaid,
        onDismissCancel = { showCancelConfirm = false },
        onSetStatus = onSetStatus,
        onDismissDelete = { showDeleteConfirm = false },
        onDelete = onDelete,
        onConfirmCreditReversal = onConfirmCreditReversal,
        onDismissCreditReversal = onDismissCreditReversal,
    )
}
