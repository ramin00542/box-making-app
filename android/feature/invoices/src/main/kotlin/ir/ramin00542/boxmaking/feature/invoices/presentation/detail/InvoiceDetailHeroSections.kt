package ir.ramin00542.boxmaking.feature.invoices.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSegmentedSelector
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalWorkshopName
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.HandoverStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolder
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.canAcceptPayment
import ir.ramin00542.boxmaking.feature.invoices.presentation.KpiPanel
import ir.ramin00542.boxmaking.feature.invoices.presentation.KpiRow
import ir.ramin00542.boxmaking.feature.invoices.presentation.StatusDotLabel

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun InvoiceDetailHeroCard(invoice: Invoice) {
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
            KpiRow(label = "جمع کل",
                amountToman = invoice.total,
            ) {
                RollingMoneyText(
                    amountToman = invoice.total,
                    unit = LocalCurrencyUnit.current,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            KpiRow(label = "مانده",
                amountToman = invoice.remaining,
            ) {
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
}

@Composable
internal fun InvoiceDetailCreditSection(
    invoice: Invoice,
    customerInfo: InvoiceCustomerExportInfo,
    isBusy: Boolean,
    onApplyCreditClick: () -> Unit,
) {
    // بستانکاری مشتری و اضافه‌پرداخت سند در کارت اصلی روشن است.
    if (invoice.overpaidAmount > 0 ||
        (customerInfo.availableCreditToman ?: 0L) > 0
    ) {
        FormSection(title = "بستانکاری مشتری") {
            if (invoice.overpaidAmount > 0) {
                KpiRow(label = "اضافه‌پرداخت این سند",
                    amountToman = invoice.overpaidAmount,
                ) {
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
                KpiRow(label = "بستانکاری قابل اعمال",
                    amountToman = availableCredit,
                ) {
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
                        onClick = { onApplyCreditClick() },
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
internal fun InvoiceDetailDocumentSection(
    invoice: Invoice,
    isBusy: Boolean,
    onSetDeliveryStatus: (DeliveryStatus) -> Unit,
    onSetHandoverStatus: (HandoverStatus) -> Unit = {},
) {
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
            enabled = !isBusy &&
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
        // وضعیت تحویل سند به مشتری، کنار وضعیت ارسال و با هر سه
        // گزینه روشن؛ انتخاب همان لحظه ذخیره می‌شود.
        WorkshopSegmentedSelector(
            label = "وضعیت تحویل",
            options = HandoverStatus.entries.map { it.label },
            selectedIndex =
                HandoverStatus.entries.indexOf(invoice.handoverStatus),
            enabled = !isBusy,
            helper = "تحویل سند به مشتری؛ ارسال شده یا حضوری",
            onSelectIndex = { index ->
                val target = HandoverStatus.entries[index]
                if (target != invoice.handoverStatus) {
                    onSetHandoverStatus(target)
                }
            },
        )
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
}

/**
 * بخش پوشه جزئیات فاکتور: پوشه فعلی یا «بدون پوشه» روشن است و دکمه
 * انتقال، فاکتور بیرون از پوشه را به پوشه دلخواه می‌برد و فاکتور
 * داخل پوشه را به پوشه دیگر یا بیرون از پوشه منتقل می‌کند.
 */
@Composable
internal fun InvoiceDetailFolderSection(
    invoice: Invoice,
    folders: List<InvoiceFolder>,
    isBusy: Boolean,
    onMoveClick: () -> Unit,
) {
    val folderName = folders.firstOrNull {
        it.id == invoice.folderId
    }?.name
    FormSection(title = "پوشه فاکتور") {
        KpiRow(
            label = "پوشه",
            value = folderName ?: "بدون پوشه",
        )
        PrimaryPillButton(
            text = if (folderName == null) {
                "انتقال به پوشه"
            } else {
                "انتقال به پوشه دیگر یا بیرون آوردن"
            },
            onClick = onMoveClick,
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
