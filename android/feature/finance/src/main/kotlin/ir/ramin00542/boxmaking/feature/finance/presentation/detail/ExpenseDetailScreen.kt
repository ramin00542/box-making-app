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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.AmountWordsCaption
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.DangerPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.DetailRow
import ir.ramin00542.boxmaking.core.designsystem.component.ExpenseCategoryIcon
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.SectionTitle
import ir.ramin00542.boxmaking.core.designsystem.component.StatusChip
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WORKSHOP_RECEIPT_PHOTO_HELPER
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopPhotoField
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.component.jalaliDisplayText
import ir.ramin00542.boxmaking.core.designsystem.component.ScrollChromeContainer
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpensePaymentType
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator

@Composable
fun ExpenseDetailRoute(
    onBack: () -> Unit,
    onEditExpense: (Long) -> Unit,
    viewModel: ExpenseDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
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
    ExpenseDetailScreen(
        uiState = uiState,
        onBack = navigateBackOnce,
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
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }
    if (showDeleteConfirm) {
        ConfirmDialog(
            title = "حذف این خرج؟",
            message = "این خرج و عکس رسیدش حذف می‌شود؛ سود و گزارش دوباره " +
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
            title = expense?.title ?: "خرج",
            subtitle = expense?.categoryLabel,
            onBack = { if (!uiState.isBusy) onBack() },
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
        if (expense == null) {
            Box(modifier = Modifier.fillMaxWidth().height(420.dp), contentAlignment = Alignment.Center) {
                Text(
                    text = "این خرج پیدا نشد؛ شاید حذف شده باشد.",
                    color = WorkshopColors.Muted,
                )
            }
            return@Column
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WorkshopSpacing.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(WorkshopSpacing.CardGap),
        ) {
            uiState.actionError?.let { message ->
                Text(text = message, color = WorkshopColors.Danger, fontWeight = FontWeight.ExtraBold)
            }
            // کارت اصلی جزئیات مثل کارت خرج داشبورد: آیکون دسته،
            // وضعیت پرداخت با نقطه و برچسب، مبلغ بزرگ و ردیف‌های
            // شاخص/مقدار.
            val (statusText, statusContainer, statusContent) =
                expenseDetailPaymentStatus(expense)
            WorkshopCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ExpenseCategoryIcon(
                        categoryName = expense.categoryName,
                        size = 52.dp,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = expense.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = WorkshopColors.Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = expense.categoryLabel + " · " +
                                formatPersianDate(expense.expenseAt),
                            color = WorkshopColors.Muted,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusChip(
                        text = statusText,
                        containerColor = statusContainer,
                        contentColor = statusContent,
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "مبلغ خرج",
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                RollingMoneyText(
                    amountToman = expense.amount,
                    unit = LocalCurrencyUnit.current,
                    style = MaterialTheme.typography.headlineMedium,
                    color = WorkshopColors.Danger,
                    fontWeight = FontWeight.ExtraBold,
                )
                AmountWordsCaption(
                    amountToman = expense.amount,
                    textAlign = TextAlign.Right,
                )
                Spacer(modifier = Modifier.height(10.dp))
                DetailRow(
                    label = "عنوان",
                    value = expense.title,
                    showDivider = false,
                )
                DetailRow(label = "دسته خرج", value = expense.categoryLabel)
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
            WorkshopCard {
                SectionTitle(text = "اتصال مستقیم")
                Spacer(modifier = Modifier.height(8.dp))
                DetailRow(
                    showDivider = false,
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
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "خرج عمومی کارگاه است و در سود خالص دوره " +
                            "حساب می‌شود، نه سود یک سفارش مشخص.",
                        color = WorkshopColors.Muted,
                    )
                }
            }
            WorkshopCard {
                SectionTitle(text = "عکس رسید")
                Spacer(modifier = Modifier.height(12.dp))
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PrimaryPillButton(
                text = "ویرایش خرج",
                icon = Icons.Filled.Edit,
                enabled = !uiState.isBusy,
                onClick = onEdit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            )
            DangerPillButton(
                text = "حذف خرج",
                icon = Icons.Filled.Delete,
                enabled = !uiState.isBusy,
                onClick = { showDeleteConfirm = true },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    }
}

/**
 * وضعیت پرداخت خرج در جزئیات، همان منطق کارت خرج داشبورد: نقدی و
 * کارت‌به‌کارت پرداخت‌شده است و چک بر اساس سررسیدش سنجیده می‌شود.
 */
private fun expenseDetailPaymentStatus(
    expense: Expense,
): Triple<String, Color, Color> {
    if (expense.paymentType != ExpensePaymentType.CHECK) {
        return Triple("پرداخت‌شده", WorkshopColors.OkSoft, WorkshopColors.Ok)
    }
    val dueAt = expense.checkDueAt
        ?: return Triple("چک ثبت‌شده", WorkshopColors.WarnSoft, WorkshopColors.Warn)
    val todayStart = FinanceCalculator.startOfDayMillis(
        System.currentTimeMillis(),
    )
    val tomorrowStart = FinanceCalculator.customRange(
        todayStart,
        todayStart,
    ).endMillis
    return when {
        dueAt < todayStart -> Triple(
            "چک سررسیدگذشته",
            WorkshopColors.DangerSoft,
            WorkshopColors.Danger,
        )
        dueAt < tomorrowStart -> Triple(
            "چک سررسید امروز",
            WorkshopColors.WarnSoft,
            WorkshopColors.Warn,
        )
        else -> Triple(
            "چک پیش‌رو",
            WorkshopColors.WarnSoft,
            WorkshopColors.Warn,
        )
    }
}
