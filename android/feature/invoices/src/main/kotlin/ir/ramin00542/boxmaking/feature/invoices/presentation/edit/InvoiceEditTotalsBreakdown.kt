package ir.ramin00542.boxmaking.feature.invoices.presentation.edit

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import ir.ramin00542.boxmaking.core.common.parseOptionalLong
import ir.ramin00542.boxmaking.core.designsystem.component.RollingAmountText
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.invoices.presentation.KpiRow

@Composable
internal fun InvoiceEditTotalsBreakdown(uiState: InvoiceEditUiState) {
    KpiRow(label = "جمع ردیف‌ها") {
        RollingAmountText(
            displayValue = uiState.subtotal,
            unitLabel = uiState.currencyUnit.label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
    }
    if (uiState.surchargeAmount > 0) KpiRow(
        label = if (uiState.surchargePercentText.isBlank()) {
            "درصد اضافه"
        } else {
            "درصد اضافه (${uiState.surchargePercentText.trim()}٪)"
        },
    ) {
        RollingAmountText(
            displayValue = uiState.surchargeAmount,
            unitLabel = uiState.currencyUnit.label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
    }
    if (uiState.discountAmount > 0) KpiRow(label = "تخفیف") {
        RollingAmountText(
            displayValue = uiState.discountAmount,
            unitLabel = uiState.currencyUnit.label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
    }
    uiState.extraCharges.forEach { charge ->
        val chargeAmount = try {
            parseOptionalLong(charge.amount) ?: 0L
        } catch (e: NumberFormatException) {
            0L
        }
        if (chargeAmount > 0) KpiRow(
            label = charge.title.ifBlank { "هزینه اضافی" },
        ) {
            RollingAmountText(
                displayValue = chargeAmount,
                unitLabel = uiState.currencyUnit.label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
    if (uiState.extraCharges.size > 1 &&
        uiState.extraFeeAmount > 0
    ) KpiRow(label = "جمع هزینه‌های اضافی") {
        RollingAmountText(
            displayValue = uiState.extraFeeAmount,
            unitLabel = uiState.currencyUnit.label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
    }
    if (uiState.vatEnabled && uiState.vatAmount > 0) KpiRow(
        label = "مالیات بر ارزش افزوده (${uiState.vatPercentText.trim()}٪)",
    ) {
        RollingAmountText(
            displayValue = uiState.vatAmount,
            unitLabel = uiState.currencyUnit.label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
    }
    KpiRow(label = "جمع کل") {
        RollingAmountText(
            displayValue = uiState.total,
            unitLabel = uiState.currencyUnit.label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
        )
    }
    KpiRow(label = "مانده") {
        RollingAmountText(
            displayValue = uiState.remaining,
            unitLabel = uiState.currencyUnit.label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
        )
    }
    if (uiState.overpaidAmount > 0) {
        Text(
            text = "پرداخت‌شده از جمع کل بیشتر است؛ اضافه آن " +
                "بستانکاری مشتری می‌شود و بعداً روی فاکتور " +
                "دیگرش قابل اعمال است.",
            color = WorkshopColors.Ok,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
        )
    }
    // سود داخلی ردیف‌ها فقط در فرم و جزئیات دیده می‌شود و
    // در خروجی مشتری نمی‌آید.
    val knownProfit = uiState.knownItemProfit
    if (knownProfit != null) {
        KpiRow(
            label = if (uiState.itemProfitIsComplete) {
                "سود واقعی ردیف‌ها"
            } else {
                "سود شناخته‌شده ردیف‌ها"
            },
        ) {
            RollingAmountText(
                displayValue = knownProfit,
                unitLabel = uiState.currencyUnit.label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (knownProfit < 0) {
                    WorkshopColors.Danger
                } else {
                    WorkshopColors.Ok
                },
                fontWeight = FontWeight.ExtraBold,
            )
        }
        if (!uiState.itemProfitIsComplete) {
            Text(
                text = "قیمت خرید بعضی ردیف‌ها ثبت نشده؛ " +
                    "این سود فقط ردیف‌های دارای قیمت خرید است.",
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
