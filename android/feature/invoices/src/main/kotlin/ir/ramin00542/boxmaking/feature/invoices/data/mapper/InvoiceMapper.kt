package ir.ramin00542.boxmaking.feature.invoices.data.mapper

import ir.ramin00542.boxmaking.core.database.dao.InvoiceListRow
import ir.ramin00542.boxmaking.core.database.dao.InvoiceWithItems
import ir.ramin00542.boxmaking.core.database.entity.InvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceItemEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoicePaymentEntity
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoicePayment
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.UnitDiscountMode

/** تبدیل بین مدل دامنه و ردیف‌های Room. */
fun InvoiceEntity.toDomain(
    customerLabel: String? = null,
    items: List<InvoiceItem> = emptyList(),
    payments: List<InvoicePayment> = emptyList(),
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
    receiptPhotoPath = receiptPhotoPath,
    issuedConfirmedAt = issuedConfirmedAt,
    payments = payments,
    lastPaymentType = PaymentType.fromValue(lastPaymentType),
    lastPaymentAmount = lastPaymentAmount,
    lastPaymentAt = lastPaymentAt,
    lastPaymentCheckNumber = lastPaymentCheckNumber,
    lastPaymentCheckDueAt = lastPaymentCheckDueAt,
    extraFee = extraFee,
    extraFeeLabel = extraFeeLabel,
    vatEnabled = vatEnabled,
    vatBasisPoints = vatBasisPoints,
    vatAmount = vatAmount,
    printNotes = printNotes,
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
    receiptPhotoPath = receiptPhotoPath,
    issuedConfirmedAt = issuedConfirmedAt,
    lastPaymentType = lastPaymentType?.value,
    lastPaymentAmount = lastPaymentAmount,
    lastPaymentAt = lastPaymentAt,
    lastPaymentCheckNumber = lastPaymentCheckNumber,
    lastPaymentCheckDueAt = lastPaymentCheckDueAt,
    extraFee = extraFee,
    extraFeeLabel = extraFeeLabel,
    vatEnabled = vatEnabled,
    vatBasisPoints = vatBasisPoints,
    vatAmount = vatAmount,
    printNotes = printNotes,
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
    invoice = invoice.toDomain(customerLabel = customer?.let { listOfNotNull(it.name, it.brand?.takeIf { b -> b.isNotBlank() }).joinToString(" · ") }),
    itemCount = itemCount,
)

fun InvoiceWithItems.toDomain(): Invoice = invoice.toDomain(
    customerLabel = customer?.let { listOfNotNull(it.name, it.brand?.takeIf { b -> b.isNotBlank() }).joinToString(" · ") },
    items = items.sortedBy { it.sortOrder }.map { it.toDomain() },
    payments = payments
        .sortedWith(compareBy<InvoicePaymentEntity> { it.paidAt }.thenBy { it.id })
        .map { it.toDomain() },
)
