package ir.ramin00542.boxmaking.feature.invoices.presentation.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.displayMoneyValueToTomanOrNull
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.RollingAmountText
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.presentation.KpiPanel
import ir.ramin00542.boxmaking.feature.invoices.presentation.KpiRow
import ir.ramin00542.boxmaking.feature.invoices.presentation.StatusDotLabel

@Composable
internal fun InvoiceEditSummarySection(
    uiState: InvoiceEditUiState,
    customerOptions: List<InvoiceCustomerOption>,
    onShowPreview: () -> Unit,
    onShowClearConfirm: () -> Unit,
) {
    // خلاصه زنده سند مثل کارت فاکتور نمونه؛ جمع و مانده با
    // رقم غلتان و وضعیت‌ها با نقطه و برچسب.
    WorkshopCard {
        Text(
            text = "${uiState.type.label} " +
                uiState.number.ifBlank { "—" }.toPersianDigits(),
            style = MaterialTheme.typography.labelLarge,
            color = WorkshopColors.KraftDeep,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = customerOptions.firstOrNull { it.id == uiState.customerId }?.label ?: uiState.customerName.ifBlank { "مشتری سند" },
            style = MaterialTheme.typography.headlineSmall,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            StatusDotLabel(
                text = uiState.statusChoice.label,
                color = when (uiState.statusChoice) {
                    InvoiceStatus.CANCELLED -> WorkshopColors.Danger
                    InvoiceStatus.DRAFT -> WorkshopColors.Muted
                    else -> WorkshopColors.Warn
                },
            )
            StatusDotLabel(
                text = uiState.deliveryStatus.label,
                color = if (
                    uiState.deliveryStatus == DeliveryStatus.SENT
                ) {
                    WorkshopColors.Ok
                } else {
                    WorkshopColors.Muted
                },
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        KpiPanel {
            KpiRow(
                label = "جمع کل",
                amountToman = uiState.total
                    .displayMoneyValueToTomanOrNull(uiState.currencyUnit),
            ) {
                RollingAmountText(
                    displayValue = uiState.total,
                    unitLabel = uiState.currencyUnit.label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            KpiRow(
                label = "مانده",
                amountToman = uiState.remaining
                    .displayMoneyValueToTomanOrNull(uiState.currencyUnit),
            ) {
                RollingAmountText(
                    displayValue = uiState.remaining,
                    unitLabel = uiState.currencyUnit.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (uiState.remaining > 0) {
                        WorkshopColors.Warn
                    } else {
                        WorkshopColors.Ok
                    },
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
    FormSection(title = "راهنمای کوتاه") {
        Text(
            text = "۱) مشتری را انتخاب کن یا مشتری عمومی بزن. " +
                "۲) ردیف‌ها را از قالب یا دستی اضافه کن. " +
                "۳) مبلغ‌ها و مالیات را بررسی و پیش‌نمایش بگیر. " +
                "۴) ذخیره کن؛ پرداخت و ارسال بعداً از جزئیات ثبت می‌شود.",
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GhostPillButton(
                text = "پیش‌نمایش فاکتور",
                onClick = onShowPreview,
            )
            if (uiState.isNew) {
                GhostPillButton(
                    text = "پاک‌کردن فرم",
                    onClick = onShowClearConfirm,
                )
            }
        }
    }
}
