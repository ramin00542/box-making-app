package ir.ramin00542.boxmaking.feature.invoices.presentation.detail

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.DangerPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.DetailRow
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.SectionTitle
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalWorkshopName
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.presentation.list.InvoiceStatusChip

@Composable
fun InvoiceDetailRoute(
    onBack: () -> Unit,
    onEditInvoice: (Long) -> Unit,
    viewModel: InvoiceDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) onBack()
    }
    InvoiceDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onEdit = { onEditInvoice(viewModel.invoiceId) },
        onPaymentTextChange = viewModel::onPaymentTextChange,
        onRecordPayment = viewModel::onRecordPayment,
        onMarkPaid = viewModel::onMarkPaid,
        onSetStatus = viewModel::onSetStatus,
        onDelete = viewModel::onDelete,
    )
}

@Composable
fun InvoiceDetailScreen(
    uiState: InvoiceDetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onPaymentTextChange: (String) -> Unit,
    onRecordPayment: () -> Unit,
    onMarkPaid: () -> Unit,
    onSetStatus: (InvoiceStatus) -> Unit,
    onDelete: () -> Unit,
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showCancelConfirm by remember { mutableStateOf(false) }
    val invoice = uiState.invoice
    // حین پرداخت/حذف/تغییر وضعیت برگشت عملیات را نیمه‌کاره نمی‌کند.
    BackHandler(enabled = uiState.isBusy) { }

    Column(modifier = Modifier.fillMaxSize()) {
        CurvedHeader(
            title = invoice?.let { "${it.type.label} ${it.number.toPersianDigits()}" }
                ?: "فاکتور",
            subtitle = invoice?.displayCustomer,
            onBack = { if (!uiState.isBusy) onBack() },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            action = invoice?.let { { InvoiceStatusChip(status = it.status) } },
        )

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            FormSection(title = "مشخصات سند") {
                val workshopName = LocalWorkshopName.current
                if (workshopName.isNotBlank()) {
                    DetailRow(label = "کارگاه", value = workshopName)
                }
                DetailRow(label = "مشتری", value = invoice.displayCustomer)
                DetailRow(
                    label = "تاریخ صدور",
                    value = formatPersianDate(invoice.issuedAt),
                )
                DetailRow(
                    label = "تاریخ سررسید",
                    value = invoice.dueAt?.let { formatPersianDate(it) } ?: "ندارد",
                )
                if (!invoice.notes.isNullOrBlank()) {
                    DetailRow(label = "توضیحات", value = invoice.notes)
                }
            }

            SectionTitle(text = "ردیف‌های سند")
            invoice.items.forEach { item ->
                WorkshopCard {
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${item.quantity.toPersianText()} × " +
                                "${item.unitPrice.toMoneyText(LocalCurrencyUnit.current)}",
                            color = WorkshopColors.Muted,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        RollingMoneyText(
                            amountToman = item.lineTotal,
                            unit = LocalCurrencyUnit.current,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }

            FormSection(title = "مبلغ‌ها") {
                DetailRow(label = "جمع ردیف‌ها") {
                    RollingMoneyText(
                        amountToman = invoice.subtotal,
                        unit = LocalCurrencyUnit.current,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (invoice.discount > 0) {
                    DetailRow(label = "تخفیف") {
                        RollingMoneyText(
                            amountToman = invoice.discount,
                            unit = LocalCurrencyUnit.current,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                DetailRow(label = "جمع کل") {
                    RollingMoneyText(
                        amountToman = invoice.total,
                        unit = LocalCurrencyUnit.current,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                DetailRow(label = "پرداخت‌شده") {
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
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (invoice.remaining > 0) {
                                WorkshopColors.Warn.copy(alpha = 0.16f)
                            } else {
                                WorkshopColors.Ok.copy(alpha = 0.16f)
                            },
                        )
                        .border(1.dp, WorkshopColors.Line, RoundedCornerShape(18.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(text = "مانده", fontWeight = FontWeight.ExtraBold)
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
            }

            if (uiState.paymentDone) {
                Text(
                    text = "پرداخت ثبت شد.",
                    color = WorkshopColors.Ok,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
            }
            if (invoice.status != InvoiceStatus.CANCELLED &&
                invoice.status != InvoiceStatus.DRAFT &&
                invoice.remaining > 0
            ) {
                FormSection(title = "ثبت پرداخت") {
                    WorkshopTextField(
                        label = "ثبت پرداخت تازه (${LocalCurrencyUnit.current.label})",
                        value = uiState.paymentText,
                        error = uiState.paymentError,
                        helper = "مانده فعلی ${invoice.remaining.toMoneyText(LocalCurrencyUnit.current)}؛ " +
                            "رقم فارسی هم قبول است",
                        placeholder = invoice.remaining.toMoneyInputText(LocalCurrencyUnit.current)
                            .toPersianDigits(),
                        keyboardType = KeyboardType.Number,
                        onValueChange = onPaymentTextChange,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PrimaryPillButton(
                            text = "ثبت پرداخت",
                            onClick = onRecordPayment,
                            enabled = !uiState.isBusy,
                            icon = Icons.Filled.Check,
                            modifier = Modifier.weight(1f),
                        )
                        GhostPillButton(
                            text = "تسویه کامل",
                            onClick = onMarkPaid,
                            enabled = !uiState.isBusy,
                        )
                    }
                }
            }

            SectionTitle(text = "کارهای سند")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryPillButton(
                    text = "ویرایش فاکتور",
                    onClick = onEdit,
                    enabled = !uiState.isBusy,
                    icon = Icons.Filled.Edit,
                    modifier = Modifier.weight(1f),
                )
                DangerPillButton(
                    text = "حذف",
                    onClick = { showDeleteConfirm = true },
                    enabled = !uiState.isBusy,
                    icon = Icons.Filled.Delete,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                when (invoice.status) {
                    InvoiceStatus.DRAFT -> GhostPillButton(
                        text = "صدور سند",
                        onClick = { onSetStatus(InvoiceStatus.ISSUED) },
                        enabled = !uiState.isBusy,
                    )
                    InvoiceStatus.CANCELLED -> GhostPillButton(
                        text = "برگرداندن از لغو",
                        onClick = { onSetStatus(InvoiceStatus.ISSUED) },
                        enabled = !uiState.isBusy,
                    )
                    else -> GhostPillButton(
                        text = "لغو سند",
                        onClick = { showCancelConfirm = true },
                        enabled = !uiState.isBusy,
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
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
            title = "حذف فاکتور",
            message = "سند شماره ${invoice?.number?.toPersianDigits()} حذف شود؟ " +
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
