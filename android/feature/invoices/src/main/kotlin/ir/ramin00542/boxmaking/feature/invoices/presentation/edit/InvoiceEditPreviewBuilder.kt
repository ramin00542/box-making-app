package ir.ramin00542.boxmaking.feature.invoices.presentation.edit

import ir.ramin00542.boxmaking.core.common.parseMoneyInput
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DEFAULT_VAT_BASIS_POINTS
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceExtraCharge
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.UnitDiscountMode
import ir.ramin00542.boxmaking.feature.invoices.domain.model.computeTotals
import ir.ramin00542.boxmaking.feature.invoices.domain.model.deriveStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.parseSurchargePercentText

/** سند فعلی فرم برای پیش‌نمایش، بدون ذخیره؛ مبلغ‌ها تومان صحیح‌اند. */
internal fun buildInvoicePreview(
    state: InvoiceEditUiState,
    customerOptions: List<InvoiceCustomerOption>,
): Invoice {
    fun toman(raw: String): Long = try {
        parseMoneyInput(raw, state.currencyUnit) ?: 0
    } catch (e: NumberFormatException) {
        0
    }
    val items = state.rows.mapNotNull { row ->
        val quantity = safeLong(row.quantity)
        if (row.description.isBlank() || quantity <= 0 ||
            quantity > Int.MAX_VALUE
        ) {
            null
        } else {
            InvoiceItem(
                templateId = row.templateId,
                description = row.description,
                quantity = quantity.toInt(),
                unitPrice = toman(row.unitPrice).coerceAtLeast(0),
                unit = row.unit.ifBlank { "عدد" },
                unitDiscountMode = row.unitDiscountMode,
                unitDiscountValue = when (row.unitDiscountMode) {
                    UnitDiscountMode.AMOUNT ->
                        toman(row.unitDiscountText).coerceAtLeast(0)
                    UnitDiscountMode.PERCENT ->
                        (parseSurchargePercentText(row.unitDiscountText) ?: 0)
                            .coerceAtLeast(0).toLong()
                },
                purchaseUnitPrice = if (row.purchaseUnitPrice.isBlank()) {
                    null
                } else {
                    toman(row.purchaseUnitPrice).coerceAtLeast(0)
                },
            )
        }
    }
    val discount = toman(state.discount).coerceAtLeast(0)
    val previewExtraCharges = state.extraCharges
        .mapIndexed { index, row ->
            InvoiceExtraCharge(
                id = row.id,
                title = row.title.trim().ifBlank { "هزینه اضافی" },
                amount = toman(row.amount).coerceAtLeast(0),
                sortOrder = index,
            )
        }
    val extraFee = if (previewExtraCharges.isEmpty()) {
        toman(state.extraFee).coerceAtLeast(0)
    } else {
        previewExtraCharges.sumOf { it.amount }
    }
    val paid = toman(state.paidAmount).coerceAtLeast(0)
    val totals = computeTotals(
        items = items,
        discount = discount,
        paidAmount = paid,
        surchargeBasisPoints = state.surchargeBasisPoints ?: 0,
        extraFee = extraFee,
        vatEnabled = state.vatEnabled,
        vatBasisPoints = state.vatBasisPoints ?: DEFAULT_VAT_BASIS_POINTS,
        extraCharges = previewExtraCharges,
    )
    val selectedCustomer = customerOptions
        .firstOrNull { it.id == state.customerId }
    return Invoice(
        id = state.invoiceId,
        number = state.number.ifBlank { "—" },
        type = state.type,
        status = deriveStatus(state.statusChoice, totals.total, paid),
        issuedAt = state.issuedAtMillis,
        dueAt = state.dueAtMillis,
        customerId = state.customerId,
        customerName = state.customerName.ifBlank { null },
        customerLabel = selectedCustomer?.label,
        discount = discount,
        subtotal = totals.subtotal,
        total = totals.total,
        paidAmount = paid,
        notes = state.notes.ifBlank { null },
        items = items,
        surchargeBasisPoints = state.surchargeBasisPoints ?: 0,
        surchargeAmount = totals.surchargeAmount,
        deliveryStatus = state.deliveryStatus,
        extraFee = extraFee,
        extraFeeLabel = state.extraFeeLabel.ifBlank { null },
        extraCharges = previewExtraCharges,
        vatEnabled = state.vatEnabled,
        vatBasisPoints = state.vatBasisPoints ?: DEFAULT_VAT_BASIS_POINTS,
        vatAmount = totals.vatAmount,
        printNotes = state.printNotes.ifBlank { null },
    )
}
