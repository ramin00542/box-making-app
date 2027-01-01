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
import ir.ramin00542.boxmaking.core.designsystem.component.AmountWordsCaption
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

/**
 * دفتر پرداخت سند: آخرین پرداخت جدا و همه پرداخت‌ها با نوع، تاریخ و برای
 * چک شماره و سررسید. سند قدیمیِ بدون دفتر، آخرین پرداخت ذخیره‌شده روی
 * خودش را نشان می‌دهد.
 */
@Composable
internal fun PaymentLedgerSection(invoice: Invoice) {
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
internal fun PaymentRow(payment: InvoicePayment) {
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
                text = if (
                    payment.type == PaymentType.CREDIT &&
                    payment.amount < 0L
                ) {
                    "برگشت بستانکاری"
                } else {
                    payment.type.label
                },
                fontWeight = FontWeight.ExtraBold,
            )
            RollingMoneyText(
                amountToman = payment.amount,
                unit = LocalCurrencyUnit.current,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        // حروف مبلغ پرداخت زیر مبلغ و هم‌لبه چپ آن.
        AmountWordsCaption(amountToman = payment.amount)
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
