package ir.ramin00542.boxmaking.feature.invoices.data.mapper

import ir.ramin00542.boxmaking.core.database.dao.InvoiceListRow
import ir.ramin00542.boxmaking.core.database.dao.InvoiceWithItems
import ir.ramin00542.boxmaking.core.database.entity.InvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceExtraChargeEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceItemEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoicePaymentEntity
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.HandoverStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceExtraCharge
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoicePayment
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.UnitDiscountMode
import ir.ramin00542.boxmaking.feature.invoices.domain.model.extraChargesTotal

/** تبدیل بین مدل دامنه و ردیف‌های Room. */
/**
 * تبدیل ردیف فاکتور به دامنه. وقتی هزینه‌های اضافی جدول تازه خوانده
 * شده‌اند فهرستشان پر می‌شود و `extraFee` دامنه جمع همان فهرست است؛
 * سند قدیمیِ بدون ردیف هزینه، همان `extraFee` و برچسب قدیمی را دارد.
 */
fun InvoiceEntity.toDomain(
    customerLabel: String? = null,
    items: List<InvoiceItem> = emptyList(),
    payments: List<InvoicePayment> = emptyList(),
    extraCharges: List<InvoiceExtraCharge> = emptyList(),
): Invoice = Invoice(
    id = id,
    number = number,
    type = InvoiceType.fromValue(type),
    status = InvoiceStatus.fromValue(status),
    issuedAt = issuedAt,
    dueAt = dueAt,
    customerId = customerId,
    customerName = customerName,
    customerLabel = customerLabel,
    discount = discount,
    subtotal = subtotal,
    total = total,
    paidAmount = paidAmount,
    notes = notes,
    isSample = isSample,
    items = items,
    surchargeBasisPoints = surchargeBasisPoints,
    surchargeAmount = surchargeAmount,
    deliveryStatus = DeliveryStatus.fromValue(deliveryStatus),
    handoverStatus = HandoverStatus.fromValue(handoverStatus),
    receiptPhotoPath = receiptPhotoPath,
    issuedConfirmedAt = issuedConfirmedAt,
    payments = payments,
    lastPaymentType = PaymentType.fromValue(lastPaymentType),
    lastPaymentAmount = lastPaymentAmount,
    lastPaymentAt = lastPaymentAt,
    lastPaymentCheckNumber = lastPaymentCheckNumber,
    lastPaymentCheckDueAt = lastPaymentCheckDueAt,
    extraFee = extraChargesTotal(extraCharges, extraFee),
    extraFeeLabel = when {
        extraCharges.isEmpty() -> extraFeeLabel
        !extraFeeLabel.isNullOrBlank() -> extraFeeLabel
        extraCharges.size == 1 -> extraCharges.first().title
        else -> "هزینه‌های اضافی"
    },
    vatEnabled = vatEnabled,
    vatBasisPoints = vatBasisPoints,
    vatAmount = vatAmount,
    printNotes = printNotes,
    extraCharges = extraCharges,
    folderId = folderId,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Invoice.toEntity(): InvoiceEntity = InvoiceEntity(
    id = id,
    number = number,
    type = type.value,
    status = status.value,
    issuedAt = issuedAt,
    dueAt = dueAt,
    customerId = customerId,
    customerName = customerName,
    discount = discount,
    subtotal = subtotal,
    total = total,
    paidAmount = paidAmount,
    notes = notes,
    isSample = isSample,
    createdAt = createdAt,
    updatedAt = updatedAt,
    surchargeBasisPoints = surchargeBasisPoints,
    surchargeAmount = surchargeAmount,
    deliveryStatus = deliveryStatus.value,
    handoverStatus = handoverStatus.value,
    receiptPhotoPath = receiptPhotoPath,
    issuedConfirmedAt = issuedConfirmedAt,
    lastPaymentType = lastPaymentType?.value,
    lastPaymentAmount = lastPaymentAmount,
    lastPaymentAt = lastPaymentAt,
    lastPaymentCheckNumber = lastPaymentCheckNumber,
    lastPaymentCheckDueAt = lastPaymentCheckDueAt,
    // جمع هزینه‌های اضافی در ستون قدیمی هم می‌نشیند تا خواننده‌های
    // قدیمی و فهرست‌ها همان جمع درست را ببینند.
    extraFee = effectiveExtraFee,
    extraFeeLabel = when {
        extraCharges.isEmpty() -> extraFeeLabel
        extraCharges.size == 1 -> extraCharges.first().title
        !extraFeeLabel.isNullOrBlank() -> extraFeeLabel
        else -> "هزینه‌های اضافی"
    },
    vatEnabled = vatEnabled,
    vatBasisPoints = vatBasisPoints,
    vatAmount = vatAmount,
    printNotes = printNotes,
    folderId = folderId,
)

fun InvoiceItemEntity.toDomain(): InvoiceItem = InvoiceItem(
    id = id,
    templateId = templateId,
    description = description,
    quantity = quantity,
    unitPrice = unitPrice,
    unit = unit,
    unitDiscountMode = UnitDiscountMode.fromValue(unitDiscountMode),
    unitDiscountValue = unitDiscountValue,
    purchaseUnitPrice = purchaseUnitPrice,
    storedLineTotal = lineTotal,
)

fun InvoiceItem.toEntity(invoiceId: Long, sortOrder: Int): InvoiceItemEntity =
    InvoiceItemEntity(
        id = 0,
        invoiceId = invoiceId,
        templateId = templateId,
        description = description,
        quantity = quantity,
        unitPrice = unitPrice,
        lineTotal = lineTotal,
        sortOrder = sortOrder,
        unit = unit,
        unitDiscountMode = unitDiscountMode.value,
        unitDiscountValue = unitDiscountValue,
        purchaseUnitPrice = purchaseUnitPrice,
    )

fun InvoiceExtraChargeEntity.toDomain(): InvoiceExtraCharge = InvoiceExtraCharge(
    id = id,
    title = title,
    amount = amount,
    sortOrder = sortOrder,
)

fun InvoiceExtraCharge.toEntity(invoiceId: Long, sortOrder: Int): InvoiceExtraChargeEntity =
    InvoiceExtraChargeEntity(
        id = 0,
        invoiceId = invoiceId,
        title = title.trim(),
        amount = amount,
        sortOrder = sortOrder,
    )

fun InvoicePaymentEntity.toDomain(): InvoicePayment = InvoicePayment(
    id = id,
    invoiceId = invoiceId,
    amount = amount,
    type = PaymentType.fromValue(type) ?: PaymentType.CASH,
    checkNumber = checkNumber,
    checkDueAt = checkDueAt,
    paidAt = paidAt,
    createdAt = createdAt,
)

fun InvoicePayment.toEntity(): InvoicePaymentEntity = InvoicePaymentEntity(
    id = id,
    invoiceId = invoiceId,
    amount = amount,
    type = type.value,
    checkNumber = checkNumber,
    checkDueAt = checkDueAt,
    paidAt = paidAt,
    createdAt = createdAt,
)

fun InvoiceListRow.toDomain(): InvoiceListItem = InvoiceListItem(
    invoice = invoice.toDomain(
        customerLabel = customer?.let {
            listOfNotNull(it.name, it.brand?.takeIf { b -> b.isNotBlank() })
                .joinToString(" · ")
        },
        extraCharges = extraCharges
            .sortedWith(
                compareBy<InvoiceExtraChargeEntity> { it.sortOrder }
                    .thenBy { it.id },
            )
            .map { it.toDomain() },
    ),
    itemCount = itemCount,
)

fun InvoiceWithItems.toDomain(): Invoice = invoice.toDomain(
    customerLabel = customer?.let { listOfNotNull(it.name, it.brand?.takeIf { b -> b.isNotBlank() }).joinToString(" · ") },
    items = items.sortedBy { it.sortOrder }.map { it.toDomain() },
    payments = payments
        .sortedWith(compareBy<InvoicePaymentEntity> { it.paidAt }.thenBy { it.id })
        .map { it.toDomain() },
    extraCharges = extraCharges
        .sortedWith(
            compareBy<InvoiceExtraChargeEntity> { it.sortOrder }.thenBy { it.id },
        )
        .map { it.toDomain() },
)
