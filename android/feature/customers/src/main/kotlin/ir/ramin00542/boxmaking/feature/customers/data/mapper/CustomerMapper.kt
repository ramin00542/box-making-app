package ir.ramin00542.boxmaking.feature.customers.data.mapper

import ir.ramin00542.boxmaking.core.common.toPersianMeasureText
import ir.ramin00542.boxmaking.core.database.dao.InvoiceListRow
import ir.ramin00542.boxmaking.core.database.dao.TemplateWithCustomer
import ir.ramin00542.boxmaking.core.database.entity.CustomerEntity
import ir.ramin00542.boxmaking.feature.customers.domain.model.Customer
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerInvoiceSummary
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerTemplateSummary

/** تبدیل بین مدل دامنه و ردیف Room. */
fun CustomerEntity.toDomain(): Customer = Customer(
    id = id,
    name = name,
    brand = brand,
    mobile = mobile,
    phone = phone,
    address = address,
    notes = notes,
    isSample = isSample,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Customer.toEntity(): CustomerEntity = CustomerEntity(
    id = id,
    name = name,
    brand = brand,
    mobile = mobile,
    phone = phone,
    address = address,
    notes = notes,
    isSample = isSample,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun TemplateWithCustomer.toSummary(): CustomerTemplateSummary {
    val dims = listOfNotNull(template.lengthMm, template.widthMm, template.heightMm)
    return CustomerTemplateSummary(
        id = template.id,
        code = template.code,
        name = template.name,
        boxType = template.boxType,
        statusValue = template.status,
        dimensionsText = if (dims.isEmpty()) {
            null
        } else {
            dims.joinToString("×") { it.toPersianMeasureText() }
        },
        storageLocation = template.storageLocation,
    )
}

fun InvoiceListRow.toSummary(
    creditAppliedAmount: Long = 0,
): CustomerInvoiceSummary = CustomerInvoiceSummary(
    id = invoice.id,
    number = invoice.number,
    typeValue = invoice.type,
    statusValue = invoice.status,
    issuedAt = invoice.issuedAt,
    total = invoice.total,
    paidAmount = invoice.paidAmount,
    itemCount = itemCount,
    creditAppliedAmount = creditAppliedAmount,
)
