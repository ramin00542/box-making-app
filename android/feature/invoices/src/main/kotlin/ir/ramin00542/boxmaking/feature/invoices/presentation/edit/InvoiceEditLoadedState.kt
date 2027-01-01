package ir.ramin00542.boxmaking.feature.invoices.presentation.edit

import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.UnitDiscountMode
import ir.ramin00542.boxmaking.feature.invoices.domain.model.invoiceExtraFeeFormText

/** نگاشت سند ذخیره‌شده روی وضعیت فرم ویرایش؛ سند ناموجود یعنی پیدا نشد. */
internal fun InvoiceEditUiState.withLoadedInvoice(
    invoice: Invoice?,
): InvoiceEditUiState {
    val state = this
    return if (invoice == null) {
        state.copy(isLoading = false, notFound = true)
    } else {
        state.copy(
            isLoading = false,
            number = invoice.number,
            type = invoice.type,
            statusChoice = when (invoice.status) {
                InvoiceStatus.DRAFT -> InvoiceStatus.DRAFT
                InvoiceStatus.CANCELLED -> InvoiceStatus.CANCELLED
                else -> InvoiceStatus.ISSUED
            },
            customerId = invoice.customerId,
            customerName = invoice.customerName.orEmpty(),
            issuedAtMillis = invoice.issuedAt,
            dueAtMillis = invoice.dueAt,
            rows = invoice.items.map { item ->
                InvoiceItemRowState(
                    templateId = item.templateId,
                    description = item.description,
                    quantity = item.quantity.toString(),
                    unitPrice = item.unitPrice.toMoneyInputText(state.currencyUnit),
                    unit = item.unit,
                    unitDiscountMode = item.unitDiscountMode,
                    purchaseUnitPrice = item.purchaseUnitPrice
                        ?.toMoneyInputText(state.currencyUnit)
                        .orEmpty(),
                    unitDiscountText = when (item.unitDiscountMode) {
                        UnitDiscountMode.AMOUNT ->
                            item.unitDiscountValue
                                .takeIf { it != 0L }
                                ?.toMoneyInputText(state.currencyUnit)
                                .orEmpty()
                        UnitDiscountMode.PERCENT ->
                            surchargeBasisPointsToText(
                                item.unitDiscountValue
                                    .coerceIn(
                                        Int.MIN_VALUE.toLong(),
                                        Int.MAX_VALUE.toLong(),
                                    ).toInt(),
                            )
                    },
                )
            }.ifEmpty { listOf(InvoiceItemRowState()) },
            discount = invoice.discount.takeIf { it != 0L }
                ?.toMoneyInputText(state.currencyUnit).orEmpty(),
            paidAmount = invoice.paidAmount.takeIf { it != 0L }
                ?.toMoneyInputText(state.currencyUnit).orEmpty(),
            notes = invoice.notes.orEmpty(),
            printNotes = invoice.printNotes.orEmpty(),
            extraFee = invoiceExtraFeeFormText(invoice.extraFee, invoice.extraCharges.isNotEmpty() || invoice.extraFee > 0, state.currencyUnit),
            extraFeeLabel = if (invoice.extraCharges.isNotEmpty() || invoice.extraFee > 0) "" else invoice.extraFeeLabel.orEmpty(),
            // سند تازه چند ردیف هزینه دارد؛ سند قدیمی
            // با یک هزینه همان یک ردیف را در فرم می‌بیند
            // و سالم می‌ماند.
            extraCharges = when {
                invoice.extraCharges.isNotEmpty() ->
                    invoice.extraCharges
                        .sortedBy { it.sortOrder }
                        .map { charge ->
                            InvoiceExtraChargeRowState(
                                id = charge.id,
                                title = charge.title,
                                amount = charge.amount
                                    .toMoneyInputText(
                                        state.currencyUnit,
                                    ),
                            )
                        }
                invoice.extraFee > 0 -> listOf(
                    InvoiceExtraChargeRowState(
                        title = invoice.extraFeeLabel
                            ?.takeIf { it.isNotBlank() }
                            ?: "هزینه اضافی",
                        amount = invoice.extraFee
                            .toMoneyInputText(
                                state.currencyUnit,
                            ),
                    ),
                )
                else -> emptyList()
            },
            vatEnabled = invoice.vatEnabled,
            vatPercentText = surchargeBasisPointsToText(
                invoice.vatBasisPoints,
            ).ifBlank { "۰" },
            // ویرایش نباید درصد اضافه، وضعیت ارسال و عکس
            // رسید سند موجود را پاک کند.
            surchargePercentText = surchargeBasisPointsToText(
                invoice.surchargeBasisPoints,
            ),
            deliveryStatus = invoice.deliveryStatus,
            receiptPhotoPath = invoice.receiptPhotoPath,
        )
    }
}
