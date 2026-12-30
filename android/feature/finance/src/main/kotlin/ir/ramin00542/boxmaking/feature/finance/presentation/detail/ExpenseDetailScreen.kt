package ir.ramin00542.boxmaking.feature.finance.presentation.detail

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.DangerPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.DetailRow
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.WORKSHOP_RECEIPT_PHOTO_HELPER
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopPhotoField
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.component.jalaliDisplayText
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpensePaymentType

@Composable
fun ExpenseDetailRoute(
    onBack: () -> Unit,
    onEditExpense: (Long) -> Unit,
    viewModel: ExpenseDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) onBack()
    }
    ExpenseDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onEdit = { onEditExpense(viewModel.expenseId) },
        onDelete = viewModel::onDelete,
        onReceiptPhotoPathChange = viewModel::onReceiptPhotoPathChange,
    )
}

@Composable
fun ExpenseDetailScreen(
    uiState: ExpenseDetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onReceiptPhotoPathChange: (String?) -> Unit = {},
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    if (showDeleteConfirm) {
        ConfirmDialog(
            title = "حذف خرج",
            message = "این خرج و عکس رسیدش حذف شود؟ سود و گزارش دوباره " +
                "بدون آن حساب می‌شود.",
            confirmText = "حذف کن",
            onConfirm = {
                showDeleteConfirm = false
                onDelete()
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }
    val expense = uiState.expense
    Column(modifier = Modifier.fillMaxSize()) {
        CurvedHeader(
            title = expense?.title ?: "خرج",
            subtitle = expense?.categoryName,
            onBack = { if (!uiState.isBusy) onBack() },
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = WorkshopColors.KraftDeep)
            }
            return@Column
        }
        if (expense == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "این خرج پیدا نشد؛ شاید حذف شده باشد.",
                    color = WorkshopColors.Muted,
                )
            }
            return@Column
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            FormSection(title = "مشخصات خرج") {
                DetailRow(label = "عنوان", value = expense.title)
                DetailRow(label = "مبلغ") {
                    RollingMoneyText(
                        amountToman = expense.amount,
                        unit = LocalCurrencyUnit.current,
                        color = WorkshopColors.Danger,
                    )
                }
                DetailRow(label = "دسته خرج", value = expense.categoryName)
                DetailRow(
                    label = "تاریخ خرج",
                    value = formatPersianDate(expense.expenseAt),
                )
                DetailRow(label = "روش پرداخت", value = expense.paymentType.label)
                if (expense.paymentType == ExpensePaymentType.CHECK) {
                    DetailRow(
                        label = "شماره چک",
                        value = expense.checkNumber?.toPersianDigits() ?: "—",
                    )
                    DetailRow(
                        label = "سررسید چک",
                        value = jalaliDisplayText(expense.checkDueAt),
                    )
                }
                if (expense.isRecurring) {
                    DetailRow(
                        label = "خرج تکرارشونده ماهانه",
                        value = "روز ${expense.recurringDay} هر ماه شمسی"
                            .toPersianDigits(),
                    )
                }
                if (!expense.notes.isNullOrBlank()) {
                    DetailRow(label = "یادداشت", value = expense.notes)
                }
            }
            FormSection(title = "اتصال مستقیم") {
                DetailRow(
                    label = "فاکتور",
                    value = expense.invoiceNumber?.let {
                        "فاکتور ${it.toPersianDigits()}"
                    } ?: "بدون اتصال مستقیم",
                )
                DetailRow(
                    label = "مشتری",
                    value = expense.customerName ?: "بدون اتصال مستقیم",
                )
                DetailRow(
                    label = "قالب برش",
                    value = expense.templateName ?: "بدون اتصال مستقیم",
                )
                if (expense.isGeneral) {
                    Text(
                        text = "خرج عمومی کارگاه است و در سود خالص دوره " +
                            "حساب می‌شود، نه سود یک سفارش مشخص.",
                        color = WorkshopColors.Muted,
                    )
                }
            }
            FormSection(title = "عکس رسید") {
                WorkshopPhotoField(
                    label = "عکس رسید",
                    photoPath = expense.receiptPhotoPath,
                    directoryName = "expense-receipts",
                    helper = WORKSHOP_RECEIPT_PHOTO_HELPER,
                    enabled = !uiState.isBusy,
                    deleteFileOnRemove = false,
                    onPhotoPathChange = onReceiptPhotoPathChange,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DangerPillButton(
                text = "حذف",
                icon = Icons.Filled.Delete,
                enabled = !uiState.isBusy,
                onClick = { showDeleteConfirm = true },
                modifier = Modifier.weight(1f),
            )
            PrimaryPillButton(
                text = "ویرایش خرج",
                icon = Icons.Filled.Edit,
                enabled = !uiState.isBusy,
                onClick = onEdit,
                modifier = Modifier.weight(1.4f),
            )
        }
    }
}
