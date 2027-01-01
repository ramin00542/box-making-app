package ir.ramin00542.boxmaking.feature.invoices.presentation.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.app.Application
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import ir.ramin00542.boxmaking.core.common.parseMoneyInput
import ir.ramin00542.boxmaking.core.common.parseOptionalLong
import ir.ramin00542.boxmaking.core.common.toDisplayMoneyValue
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.deleteWorkshopPhotoFile
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceExtraCharge
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DEFAULT_VAT_BASIS_POINTS
import ir.ramin00542.boxmaking.feature.invoices.domain.model.MAX_SURCHARGE_BASIS_POINTS
import ir.ramin00542.boxmaking.feature.invoices.domain.model.MAX_VAT_BASIS_POINTS
import ir.ramin00542.boxmaking.feature.invoices.domain.model.UnitDiscountMode
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.AddQuickCustomerUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.model.computeTotals
import ir.ramin00542.boxmaking.feature.invoices.domain.model.deriveStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.invoiceExtraFeeFormText
import ir.ramin00542.boxmaking.feature.invoices.domain.model.isDueDayBeforeIssuedDay
import ir.ramin00542.boxmaking.feature.invoices.domain.model.isUnchangedLegacyDueDate
import ir.ramin00542.boxmaking.feature.invoices.domain.model.remapInvoiceRowErrors
import ir.ramin00542.boxmaking.feature.invoices.domain.model.parseSurchargePercentText
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.GetInvoiceUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveInvoiceCustomerExportInfoUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveInvoiceCustomerOptionsUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveInvoiceTemplateOptionsUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SaveInvoiceResult
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SaveInvoiceUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SuggestNextInvoiceNumberUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** جابه‌جایی یک ردیف در فهرست فرم؛ شاخص نامعتبر فهرست را دست نمی‌زند. */
fun moveInvoiceRow(
    rows: List<InvoiceItemRowState>,
    fromIndex: Int,
    toIndex: Int,
): List<InvoiceItemRowState> {
    if (fromIndex !in rows.indices || toIndex !in rows.indices || fromIndex == toIndex) {
        return rows
    }
    val reordered = rows.toMutableList()
    val row = reordered.removeAt(fromIndex)
    reordered.add(toIndex, row)
    return reordered
}

/**
 * درصد اضافه ذخیره‌شده (یک‌صدم درصد) به متن فارسی فرم؛ 750 یعنی «۷٫۵» و
 * صفر یعنی متن خالی تا فیلد تمیز بماند.
 */
fun surchargeBasisPointsToText(basisPoints: Int): String {
    if (basisPoints == 0) return ""
    val sign = if (basisPoints < 0) "-" else ""
    val absolute = kotlin.math.abs(basisPoints.toLong())
    val whole = absolute / 100
    val fraction = absolute % 100
    val fractionText = fraction.toString().padStart(2, '0').trimEnd('0')
    val latin = if (fraction == 0L) "$sign$whole" else "$sign$whole.$fractionText"
    return latin.toPersianDigits().replace('.', '٫')
}

/**
 * کدگذاری پیش‌نویس فرم فاکتور برای SavedStateHandle: فیلدها با
 * طولشان پشت سر هم می‌آیند تا هر متنی (خط تازه و جداکننده هم) سالم
 * برگردد. واحد پول و شناسه سند از وضعیت پایه می‌آید و در پیش‌نویس
 * نیست.
 */
fun encodeInvoiceDraft(state: InvoiceEditUiState): String {
    val fields = mutableListOf(
        state.number,
        state.type.name,
        state.statusChoice.name,
        state.customerId?.toString().orEmpty(),
        state.customerName,
        state.issuedAtMillis.toString(),
        state.dueAtMillis?.toString().orEmpty(),
        state.discount,
        state.surchargePercentText,
        state.deliveryStatus.name,
        state.receiptPhotoPath.orEmpty(),
        state.paidAmount,
        state.notes,
        state.printNotes,
        state.extraFee,
        state.extraFeeLabel,
        state.vatEnabled.toString(),
        state.vatPercentText,
        state.rows.size.toString(),
    )
    state.rows.forEach { row ->
        fields += row.templateId?.toString().orEmpty()
        fields += row.description
        fields += row.quantity
        fields += row.unitPrice
        fields += row.unit
        fields += row.unitDiscountMode.name
        fields += row.unitDiscountText
        fields += row.purchaseUnitPrice
    }
    fields += state.extraCharges.size.toString()
    state.extraCharges.forEach { charge ->
        fields += charge.id.toString()
        fields += charge.title
        fields += charge.amount
    }
    return fields.joinToString("") { "${it.length}:${it}" }
}

/** خواندن پیش‌نویس فرم؛ متن خراب یا ناقص null است و فرم عادی باز می‌شود. */
fun decodeInvoiceDraft(
    text: String,
    base: InvoiceEditUiState,
): InvoiceEditUiState? {
    val fields = mutableListOf<String>()
    var index = 0
    while (index < text.length) {
        val colon = text.indexOf(':', index)
        if (colon < 0) return null
        val length = text.substring(index, colon).toIntOrNull() ?: return null
        val start = colon + 1
        if (length < 0 || start + length > text.length) return null
        fields += text.substring(start, start + length)
        index = start + length
    }
    if (fields.size < 19) return null
    val rowCount = fields[18].toIntOrNull() ?: return null
    if (rowCount < 0) return null
    // قالب قدیمی پیش‌نویس (بدون قیمت خرید و هزینه چندگانه) هم خوانده
    // می‌شود تا فرم نیمه‌کاره نسخه قبل گم نشود.
    val legacyDraft = fields.size == 19 + rowCount * 7
    val chargeCountIndex = 19 + rowCount * 8
    val chargeCount = if (legacyDraft) {
        0
    } else {
        fields.getOrNull(chargeCountIndex)?.toIntOrNull() ?: return null
    }
    if (chargeCount < 0 ||
        (!legacyDraft && fields.size != chargeCountIndex + 1 + chargeCount * 3)
    ) {
        return null
    }
    fun indexOfName(names: List<String>, value: String): Int =
        names.indexOf(value)
    val typeIndex = indexOfName(InvoiceType.entries.map { it.name }, fields[1])
    val statusIndex =
        indexOfName(InvoiceStatus.entries.map { it.name }, fields[2])
    val deliveryIndex =
        indexOfName(DeliveryStatus.entries.map { it.name }, fields[9])
    if (typeIndex < 0 || statusIndex < 0 || deliveryIndex < 0) return null
    val rows = (0 until rowCount).map { rowIndex ->
        val offset = 19 + rowIndex * if (legacyDraft) 7 else 8
        val modeIndex = indexOfName(
            UnitDiscountMode.entries.map { it.name },
            fields[offset + 5],
        )
        if (modeIndex < 0) return null
        InvoiceItemRowState(
            templateId = fields[offset].toLongOrNull(),
            description = fields[offset + 1],
            quantity = fields[offset + 2],
            unitPrice = fields[offset + 3],
            unit = fields[offset + 4].ifBlank { "عدد" },
            unitDiscountMode = UnitDiscountMode.entries[modeIndex],
            unitDiscountText = fields[offset + 6],
            purchaseUnitPrice = if (legacyDraft) {
                ""
            } else {
                fields[offset + 7]
            },
        )
    }
    val extraCharges = (0 until chargeCount).map { chargeIndex ->
        val offset = chargeCountIndex + 1 + chargeIndex * 3
        InvoiceExtraChargeRowState(
            id = fields[offset].toLongOrNull() ?: 0L,
            title = fields[offset + 1],
            amount = fields[offset + 2],
        )
    }
    return base.copy(
        number = fields[0],
        type = InvoiceType.entries[typeIndex],
        statusChoice = InvoiceStatus.entries[statusIndex],
        customerId = fields[3].toLongOrNull(),
        customerName = fields[4],
        issuedAtMillis = fields[5].toLongOrNull() ?: base.issuedAtMillis,
        dueAtMillis = fields[6].toLongOrNull(),
        discount = fields[7],
        surchargePercentText = fields[8],
        deliveryStatus = DeliveryStatus.entries[deliveryIndex],
        receiptPhotoPath = fields[10].ifBlank { null },
        paidAmount = fields[11],
        notes = fields[12],
        printNotes = fields[13],
        extraFee = if (extraCharges.isNotEmpty() || (legacyDraft && fields[14].isNotBlank())) "" else fields[14],
        extraFeeLabel = fields[15],
        vatEnabled = fields[16].toBooleanStrictOrNull() ?: base.vatEnabled,
        vatPercentText = fields[17],
        rows = rows.ifEmpty { listOf(InvoiceItemRowState()) },
        extraCharges = if (legacyDraft) {
            // هزینه تک‌ردیفی پیش‌نویس قدیمی به یک ردیف هزینه می‌شود.
            val legacyAmount = fields[14]
            if (legacyAmount.isBlank()) {
                emptyList()
            } else {
                listOf(
                    InvoiceExtraChargeRowState(
                        title = fields[15].ifBlank { "هزینه اضافی" },
                        amount = legacyAmount,
                    ),
                )
            }
        } else {
            extraCharges
        },
    )
}
