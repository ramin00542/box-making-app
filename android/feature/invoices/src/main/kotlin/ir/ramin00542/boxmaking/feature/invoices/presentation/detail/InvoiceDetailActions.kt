package ir.ramin00542.boxmaking.feature.invoices.presentation.detail

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.ExpandableActionFab
import ir.ramin00542.boxmaking.core.designsystem.component.ExpandableFabAction
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopIcons
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.canAcceptPayment
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.INVOICE_LEDGER_DELETE_WARNING

@Composable
internal fun InvoiceDetailActionFab(
    invoice: Invoice,
    uiState: InvoiceDetailUiState,
    onShareClick: () -> Unit,
    onPreviewClick: () -> Unit,
    onPaymentClick: () -> Unit,
    onMarkPaidClick: () -> Unit,
    onEdit: () -> Unit,
    onSetDeliveryStatus: (DeliveryStatus) -> Unit,
    onIssueClick: () -> Unit,
    onRevertClick: () -> Unit,
    onSetStatus: (InvoiceStatus) -> Unit,
    onCancelClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onMoveToFolderClick: () -> Unit = {},
) {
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
    // اعمال بستانکاری فقط دکمه بدنه بخش «بستانکاری مشتری» است تا یک
    // اقدام دو جا تکرار نشود؛ شرط نمایشش همان شرط قبلی شناور است.
    ExpandableActionFab(
        contentDescription = "اقدام‌های فاکتور",
        actions = buildList {
            add(
                ExpandableFabAction(
                    label = "اشتراک‌گذاری",
                    icon = Icons.Filled.Share,
                    isPrimary = true,
                    enabled = !uiState.isBusy,
                    onClick = { onShareClick() },
                ),
            )
            add(
                ExpandableFabAction(
                    label = "پیش‌نمایش فاکتور",
                    icon = Icons.Filled.Search,
                    enabled = !uiState.isBusy,
                    onClick = { onPreviewClick() },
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
                        onClick = onPaymentClick,
                    ),
                )
            }
            if (invoice.canAcceptPayment() && invoice.remaining > 0) {
                add(
                    ExpandableFabAction(
                        label = "تسویه کامل",
                        icon = Icons.Filled.Check,
                        enabled = !uiState.isBusy,
                        onClick = { onMarkPaidClick() },
                    ),
                )
            }
            add(
                ExpandableFabAction(
                    label = "انتقال به پوشه",
                    icon = WorkshopIcons.Folder,
                    enabled = !uiState.isBusy,
                    onClick = onMoveToFolderClick,
                ),
            )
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
                        onClick = { onIssueClick() },
                    ),
                )
            }
            if (canRevert) {
                add(
                    ExpandableFabAction(
                        label = "برگرداندن به پیش‌فاکتور",
                        icon = Icons.Filled.Edit,
                        enabled = !uiState.isBusy,
                        onClick = { onRevertClick() },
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
                        onClick = { onCancelClick() },
                    ),
                )
            }
            add(
                ExpandableFabAction(
                    label = "حذف فاکتور",
                    icon = Icons.Filled.Delete,
                    isDanger = true,
                    enabled = !uiState.isBusy,
                    onClick = { onDeleteClick() },
                ),
            )
        },
    )
}

@Composable
internal fun InvoiceDetailConfirmDialogs(
    invoice: Invoice?,
    uiState: InvoiceDetailUiState,
    customerInfo: InvoiceCustomerExportInfo,
    showApplyCreditConfirm: Boolean,
    showIssueConfirm: Boolean,
    showRevertConfirm: Boolean,
    showMarkPaidConfirm: Boolean,
    showCancelConfirm: Boolean,
    showDeleteConfirm: Boolean,
    onDismissApplyCredit: () -> Unit,
    onApplyCustomerCredit: (Long) -> Unit,
    onDismissIssue: () -> Unit,
    onIssueInvoice: () -> Unit,
    onDismissRevert: () -> Unit,
    onRevertToProforma: () -> Unit,
    onDismissMarkPaid: () -> Unit,
    onMarkPaid: () -> Unit,
    onDismissCancel: () -> Unit,
    onSetStatus: (InvoiceStatus) -> Unit,
    onDismissDelete: () -> Unit,
    onDelete: () -> Unit,
    onConfirmCreditReversal: () -> Unit = {},
    onDismissCreditReversal: () -> Unit = {},
) {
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
                amountToman = applyAmount,
                confirmText = "اعمال کن",
                onConfirm = {
                    onDismissApplyCredit()
                    onApplyCustomerCredit(applyAmount)
                },
                onDismiss = { onDismissApplyCredit() },
            )
        } else {
            LaunchedEffect(Unit) { onDismissApplyCredit() }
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
                onDismissIssue()
                onIssueInvoice()
            },
            onDismiss = { onDismissIssue() },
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
                onDismissRevert()
                onRevertToProforma()
            },
            onDismiss = { onDismissRevert() },
        )
    }
    if (showMarkPaidConfirm && invoice != null) {
        ConfirmDialog(
            title = "تسویه کامل",
            message = "مانده سند (${invoice.remaining.toMoneyText(LocalCurrencyUnit.current)}) " +
                "به صورت ${if (uiState.paymentType == PaymentType.CHECK && (uiState.checkNumber.isBlank() || uiState.checkDueAtMillis == null)) "نقدی (چک ناقص است)" else uiState.paymentType.label} تسویه و در دفتر پرداخت ثبت شود؟",
            amountToman = invoice.remaining,
            confirmText = "تسویه کن",
            onConfirm = {
                onDismissMarkPaid()
                onMarkPaid()
            },
            onDismiss = { onDismissMarkPaid() },
        )
    }
    if (showCancelConfirm) {
        ConfirmDialog(
            title = "لغو سند",
            message = "سند شماره ${invoice?.number?.toPersianDigits()} لغو شود؟",
            confirmText = "لغو کن",
            onConfirm = {
                onDismissCancel()
                onSetStatus(InvoiceStatus.CANCELLED)
            },
            onDismiss = { onDismissCancel() },
        )
    }
    uiState.pendingCreditReversal?.let { plan ->
        ConfirmDialog(
            title = "برگشت بستانکاری مشتری",
            message = buildString {
                append(
                    "این سند منبع بستانکاری مشتری است و حذفش آن را " +
                        "کم می‌کند. ",
                )
                if (plan.reversalAmount > 0L) {
                    append(
                        "بستانکاری اعمال‌شده به مبلغ " +
                            plan.reversalAmount.toMoneyText(
                                LocalCurrencyUnit.current,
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
                        "بستانکاری قابل اعمال مشتری به مبلغ " +
                            plan.availableCreditLost.toMoneyText(
                                LocalCurrencyUnit.current,
                            ) +
                            " هم با حذف این سند از بین می‌رود. ",
                    )
                }
                if (uiState.hasLedgerDocument) {
                    append(INVOICE_LEDGER_DELETE_WARNING + " ")
                }
                append("با تأیید تو حذف و برگشت با هم انجام شود؟")
            },
            amountToman = plan.reversalAmount.takeIf { it > 0L }
                ?: plan.availableCreditLost.takeIf { it > 0L },
            confirmText = "برگردان و حذف کن",
            onConfirm = onConfirmCreditReversal,
            onDismiss = onDismissCreditReversal,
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
                (if (uiState.hasLedgerDocument) {
                    INVOICE_LEDGER_DELETE_WARNING + " "
                } else {
                    ""
                }) +
                "این کار برگشت ندارد.",
            confirmText = "حذف کن",
            onConfirm = {
                onDismissDelete()
                onDelete()
            },
            onDismiss = { onDismissDelete() },
        )
    }
}
