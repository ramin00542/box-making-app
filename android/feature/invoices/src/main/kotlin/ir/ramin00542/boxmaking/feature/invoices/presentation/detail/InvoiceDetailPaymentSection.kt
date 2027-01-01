package ir.ramin00542.boxmaking.feature.invoices.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.checkMoneyInput
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.AmountChipsRow
import ir.ramin00542.boxmaking.core.designsystem.component.AmountWordsCaption
import ir.ramin00542.boxmaking.core.designsystem.component.AmountSlider
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.SegmentedProgressBar
import ir.ramin00542.boxmaking.core.designsystem.component.paidFraction
import ir.ramin00542.boxmaking.core.designsystem.component.paymentAmountChips
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.canAcceptPayment
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.formatGoalPercent

@Composable
internal fun InvoiceDetailPaymentSection(
    invoice: Invoice,
    uiState: InvoiceDetailUiState,
    customerInfo: InvoiceCustomerExportInfo,
    onPaymentTextChange: (String) -> Unit,
    onRecordPayment: () -> Unit,
    onPaymentTypeChange: (PaymentType) -> Unit,
    onCheckNumberChange: (String) -> Unit,
    onCheckDueAtChange: (Long?) -> Unit,
    onPaymentSectionPositioned: (Int) -> Unit,
    onMarkPaidClick: () -> Unit,
) {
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
            onPaymentSectionPositioned(coordinates.positionInParent().y.toInt())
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
                isMoney = true,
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
            val excessAfterPayment = overpaymentExcessToman(
                sliderPaymentToman,
                invoice.remaining,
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
                    AmountWordsCaption(
                        amountToman = remainingAfterPayment,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Right,
                    )
                }
                if (excessAfterPayment > 0) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "اضافه به بستانکاری مشتری",
                            color = WorkshopColors.Muted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        RollingMoneyText(
                            amountToman = excessAfterPayment,
                            unit = paymentCurrencyUnit,
                            color = WorkshopColors.Ok,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        AmountWordsCaption(
                            amountToman = excessAfterPayment,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Right,
                        )
                    }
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
                    // حروف بستانکاری قابل اعمال بعد از پرداخت،
                    // مبلغ اصلی همین پیام.
                    AmountWordsCaption(
                        amountToman = creditAfterPayment,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Right,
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
                    // نوع پرداخت پیش از تأیید عوض نمی‌شود؛ انصراف یعنی هیچ تغییری.
                    onClick = { onMarkPaidClick() },
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
      }
    }
}
