package ir.ramin00542.boxmaking.feature.invoices.presentation.edit

import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import ir.ramin00542.boxmaking.core.common.parseMoneyInput
import ir.ramin00542.boxmaking.core.common.parseOptionalLong
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DEFAULT_VAT_BASIS_POINTS
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceExtraCharge
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.MAX_SURCHARGE_BASIS_POINTS
import ir.ramin00542.boxmaking.feature.invoices.domain.model.MAX_VAT_BASIS_POINTS
import ir.ramin00542.boxmaking.feature.invoices.domain.model.UnitDiscountMode
import ir.ramin00542.boxmaking.feature.invoices.domain.model.isDueDayBeforeIssuedDay
import ir.ramin00542.boxmaking.feature.invoices.domain.model.isUnchangedLegacyDueDate
import ir.ramin00542.boxmaking.feature.invoices.domain.model.parseSurchargePercentText

/** نتیجه اعتبارسنجی فرم و سند ساخته‌شده برای ذخیره. */
internal data class InvoiceSavePreparation(
    val errors: Map<String, String>,
    val invoice: Invoice,
    val itemFormIndices: List<Int>,
    val extraChargeFormIndices: List<Int>,
)

/**
 * اعتبارسنجی همه فیلدها و ساخت سند ذخیره از وضعیت فرم؛ ترتیب بررسی‌ها و
 * خطاها همان ترتیب فرم است تا اولین خطای نمایش‌داده‌شده عوض نشود.
 */
internal fun prepareInvoiceForSave(
    state: InvoiceEditUiState,
    existing: Invoice?,
): InvoiceSavePreparation {
    val errors = mutableMapOf<String, String>()
    val issuedAt = state.issuedAtMillis
    val dueAt = state.dueAtMillis

    fun money(field: String, label: String, raw: String): Long =
        try {
            val value = parseMoneyInput(raw, state.currencyUnit) ?: 0
            if (value < 0) errors[field] = "$label نمی‌تواند منفی باشد."
            value
        } catch (e: NumberFormatException) {
            errors[field] = "$label باید عدد صحیح ${state.currencyUnit.label} باشد."
            0
        }

    val items = mutableListOf<InvoiceItem>(); val itemFormIndices = mutableListOf<Int>()
    state.rows.forEachIndexed { index, row ->
        if (row.description.isBlank() &&
            row.quantity.isBlank() && row.unitPrice.isBlank() &&
            row.unitDiscountText.isBlank() &&
            row.purchaseUnitPrice.isBlank()
        ) {
            return@forEachIndexed // ردیف خالی نادیده گرفته می‌شود
        }
        val quantity = try {
            parseOptionalLong(row.quantity)
        } catch (e: NumberFormatException) {
            null
        }
        val unitPrice = try {
            parseMoneyInput(row.unitPrice, state.currencyUnit)
        } catch (e: NumberFormatException) {
            null
        }
        val purchaseUnitPrice: Long? =
            if (row.purchaseUnitPrice.isBlank()) {
                null
            } else {
                try {
                    parseMoneyInput(
                        row.purchaseUnitPrice,
                        state.currencyUnit,
                    )
                } catch (e: NumberFormatException) {
                    null
                }
            }
        val purchaseInvalid = row.purchaseUnitPrice.isNotBlank() &&
            (purchaseUnitPrice == null || purchaseUnitPrice < 0)
        val unitDiscountValue: Long? = if (row.unitDiscountText.isBlank()) {
            0L
        } else when (row.unitDiscountMode) {
            UnitDiscountMode.AMOUNT -> try {
                parseMoneyInput(row.unitDiscountText, state.currencyUnit)
            } catch (e: NumberFormatException) {
                null
            }
            UnitDiscountMode.PERCENT ->
                parseSurchargePercentText(row.unitDiscountText)?.toLong()
        }
        when {
            row.description.isBlank() ->
                errors["item-$index"] = "شرح ردیف ${index + 1} را وارد کن."
            quantity == null || quantity <= 0 || quantity > Int.MAX_VALUE ->
                errors["item-$index"] =
                    "تعداد ردیف ${index + 1} باید عدد صحیح بزرگ‌تر از صفر باشد."
            unitPrice == null || unitPrice < 0 ->
                errors["item-$index"] =
                    "قیمت واحد ردیف ${index + 1} باید عدد صحیح ${state.currencyUnit.label} و نامنفی باشد."
            purchaseInvalid ->
                errors["item-$index"] =
                    "قیمت خرید ردیف ${index + 1} باید عدد صحیح " +
                        "${state.currencyUnit.label} و نامنفی باشد، " +
                        "یا خالی بماند."
            unitDiscountValue == null ->
                errors["item-$index"] = when (row.unitDiscountMode) {
                    UnitDiscountMode.AMOUNT ->
                        "تخفیف واحد ردیف ${index + 1} باید عدد صحیح ${state.currencyUnit.label} باشد."
                    UnitDiscountMode.PERCENT ->
                        "درصد تخفیف واحد ردیف ${index + 1} باید عدد باشد؛ مثل ۱۰"
                }
            (unitDiscountValue ?: 0) < 0 -> errors["item-$index"] = "تخفیف واحد ردیف ${index + 1} نمی‌تواند منفی باشد."
            row.unitDiscountMode == UnitDiscountMode.AMOUNT && (unitDiscountValue ?: 0) > (unitPrice ?: 0) -> errors["item-$index"] = "تخفیف واحد ردیف ${index + 1} نمی‌تواند از قیمت واحد بیشتر باشد."
            row.unitDiscountMode == UnitDiscountMode.PERCENT && (unitDiscountValue ?: 0) > 10_000 -> errors["item-$index"] = "درصد تخفیف واحد ردیف ${index + 1} نمی‌تواند از ۱۰۰ بیشتر باشد."
            else -> items += InvoiceItem(
                templateId = row.templateId,
                description = row.description,
                quantity = quantity.toInt(),
                unitPrice = unitPrice,
                unit = row.unit.trim().ifBlank { "عدد" },
                unitDiscountMode = row.unitDiscountMode,
                unitDiscountValue = unitDiscountValue,
                purchaseUnitPrice = purchaseUnitPrice,
            ).also { itemFormIndices += index }
        }
    }

    if (isDueDayBeforeIssuedDay(dueAt, issuedAt) && !isUnchangedLegacyDueDate(dueAt, issuedAt, existing)) {
        errors["dueAt"] = "سررسید نمی‌تواند قبل از تاریخ صدور باشد."
    }

    val surchargeBasisPoints = state.surchargeBasisPoints
    when {
        surchargeBasisPoints == null -> errors["surcharge"] =
            "درصد اضافه باید عدد باشد؛ مثل ۷٫۵"
        surchargeBasisPoints < 0 -> errors["surcharge"] =
            "درصد اضافه نمی‌تواند منفی باشد."
        surchargeBasisPoints > MAX_SURCHARGE_BASIS_POINTS ->
            errors["surcharge"] =
                "درصد اضافه بیش از حد بزرگ است (حداکثر ۱۰۰۰ درصد)."
    }

    val vatBasisPoints = state.vatBasisPoints
    when {
        vatBasisPoints == null -> errors["vat"] =
            "درصد مالیات باید عدد باشد؛ مثل ۱۰"
        vatBasisPoints < 0 -> errors["vat"] =
            "درصد مالیات نمی‌تواند منفی باشد."
        vatBasisPoints > MAX_VAT_BASIS_POINTS -> errors["vat"] =
            "درصد مالیات نمی‌تواند از ۱۰۰ درصد بیشتر باشد."
    }

    val extraChargeRows = mutableListOf<InvoiceExtraCharge>(); val extraChargeFormIndices = mutableListOf<Int>()
    state.extraCharges.forEachIndexed { index, row ->
        if (row.title.isBlank() && row.amount.isBlank()) {
            return@forEachIndexed
        }
        val amount = try {
            parseMoneyInput(row.amount, state.currencyUnit)
        } catch (e: NumberFormatException) {
            null
        }
        when {
            row.title.isBlank() -> errors["extraCharge-$index"] =
                "عنوان هزینه اضافی ${index + 1} را وارد کن."
            amount == null || amount < 0 ->
                errors["extraCharge-$index"] =
                    "مبلغ هزینه اضافی ${index + 1} باید عدد صحیح " +
                        "${state.currencyUnit.label} و نامنفی باشد."
            else -> extraChargeRows += InvoiceExtraCharge(
                id = row.id,
                title = row.title.trim(),
                amount = amount,
                sortOrder = extraChargeRows.size,
            ).also { extraChargeFormIndices += index }
        }
    }

    val invoice = Invoice(
        id = state.invoiceId,
        number = normalizeNumberText(state.number),
        type = state.type,
        issuedAt = issuedAt,
        dueAt = dueAt,
        customerId = state.customerId,
        customerName = state.customerName.ifBlank { null },
        discount = money("discount", "تخفیف", state.discount),
        paidAmount = money("paidAmount", "پرداخت‌شده", state.paidAmount),
        notes = state.notes.ifBlank { null },
        printNotes = state.printNotes.ifBlank { null },
        // جمع سازگاری هزینه‌های چندگانه؛ محاسبه از خود ردیف‌هاست.
        extraFee = if (extraChargeRows.isEmpty()) {
            money("extraFee", "هزینه اضافی", state.extraFee)
        } else {
            extraChargeRows.sumOf { it.amount }
        },
        extraFeeLabel = if (extraChargeRows.size == 1) {
            extraChargeRows.first().title
        } else {
            state.extraFeeLabel.ifBlank { null }
        },
        extraCharges = extraChargeRows,
        vatEnabled = state.vatEnabled,
        vatBasisPoints = vatBasisPoints ?: DEFAULT_VAT_BASIS_POINTS,
        surchargeBasisPoints = surchargeBasisPoints ?: 0,
        deliveryStatus = state.deliveryStatus,
        receiptPhotoPath = state.receiptPhotoPath,
        issuedConfirmedAt = existing?.issuedConfirmedAt,
        // ویرایش سند پوشه‌اش را عوض نمی‌کند؛ انتقال از فهرست است.
        folderId = existing?.folderId,
        isSample = existing?.isSample ?: false,
        items = items,
        createdAt = existing?.createdAt ?: 0,
        updatedAt = existing?.updatedAt ?: 0,
    )
    return InvoiceSavePreparation(
        errors = errors,
        invoice = invoice,
        itemFormIndices = itemFormIndices,
        extraChargeFormIndices = extraChargeFormIndices,
    )
}
