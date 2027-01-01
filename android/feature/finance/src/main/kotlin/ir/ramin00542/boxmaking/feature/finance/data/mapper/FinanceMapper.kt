package ir.ramin00542.boxmaking.feature.finance.data.mapper

import ir.ramin00542.boxmaking.core.database.entity.CustomerEntity
import ir.ramin00542.boxmaking.core.database.entity.CuttingTemplateEntity
import ir.ramin00542.boxmaking.core.database.entity.ExpenseCategoryEntity
import ir.ramin00542.boxmaking.core.database.entity.ExpenseEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceItemEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoicePaymentEntity
import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpenseCategory
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpensePaymentType
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceInvoice
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceInvoiceItem
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceLinkOption
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePayment
import ir.ramin00542.boxmaking.feature.finance.domain.model.normalizeExpenseCategoryName
import java.math.BigInteger

fun ExpenseEntity.toDomain(): Expense = Expense(
    id = id,
    title = title,
    amount = amount,
    categoryName = normalizeExpenseCategoryName(categoryName),
    categoryDetail = categoryDetail?.trim()?.ifBlank { null },
    expenseAt = expenseAt,
    paymentType = ExpensePaymentType.fromValue(paymentType),
    checkNumber = checkNumber,
    checkDueAt = checkDueAt,
    customerId = customerId,
    customerName = customerName,
    templateId = templateId,
    templateName = templateName,
    invoiceId = invoiceId,
    invoiceNumber = invoiceNumber,
    receiptPhotoPath = receiptPhotoPath,
    notes = notes,
    isRecurring = isRecurring,
    recurringDay = recurringDay,
    recurringSourceId = recurringSourceId,
    recurringMonthKey = recurringMonthKey,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Expense.toEntity(): ExpenseEntity = ExpenseEntity(
    id = id,
    title = title.trim(),
    amount = amount,
    categoryName = normalizeExpenseCategoryName(categoryName),
    categoryDetail = categoryDetail?.trim()?.ifBlank { null },
    expenseAt = expenseAt,
    paymentType = paymentType.value,
    checkNumber = checkNumber?.trim()?.ifBlank { null },
    checkDueAt = checkDueAt,
    customerId = customerId,
    customerName = customerName?.trim()?.ifBlank { null },
    templateId = templateId,
    templateName = templateName?.trim()?.ifBlank { null },
    invoiceId = invoiceId,
    invoiceNumber = invoiceNumber?.trim()?.ifBlank { null },
    receiptPhotoPath = receiptPhotoPath,
    notes = notes?.trim()?.ifBlank { null },
    isRecurring = isRecurring,
    recurringDay = recurringDay,
    recurringSourceId = recurringSourceId,
    recurringMonthKey = recurringMonthKey,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun ExpenseCategoryEntity.toDomain(): ExpenseCategory = ExpenseCategory(
    id = id,
    name = normalizeExpenseCategoryName(name),
    isCustom = isCustom,
)

fun InvoiceEntity.toFinanceInvoice(customerLabel: String?): FinanceInvoice =
    FinanceInvoice(
        id = id,
        number = number,
        type = type,
        status = status,
        issuedAt = issuedAt,
        dueAt = dueAt,
        customerId = customerId,
        customerName = customerLabel ?: customerName,
        total = total,
        paidAmount = paidAmount,
        vatAmount = vatAmount,
        extraFee = extraFee,
    )

fun InvoiceItemEntity.toFinanceItem(): FinanceInvoiceItem = FinanceInvoiceItem(
    invoiceId = invoiceId,
    templateId = templateId,
    lineTotal = lineTotal,
    quantity = quantity,
    netUnitPrice = netUnitPrice(),
    purchaseUnitPrice = purchaseUnitPrice,
)

/**
 * قیمت واحد پس از تخفیف واحد، با همان قاعده دامنه فاکتور: تخفیف
 * مبلغی مستقیم و تخفیف درصدی روی فی با گرد کردن نیم به بالا کم
 * می‌شود و نتیجه منفی نمی‌شود.
 */
private fun InvoiceItemEntity.netUnitPrice(): Long {
    val discountAmount = when (unitDiscountMode) {
        "percent" -> {
            val basisPoints = unitDiscountValue.coerceIn(0, 10_000)
            if (unitPrice <= 0 || basisPoints == 0L) {
                0L
            } else {
                ((BigInteger.valueOf(unitPrice) *
                    BigInteger.valueOf(basisPoints) +
                    BigInteger.valueOf(5_000)) /
                    BigInteger.valueOf(10_000))
                    .coerceAtMost(BigInteger.valueOf(Long.MAX_VALUE))
                    .toLong()
            }
        }
        else -> unitDiscountValue.coerceAtLeast(0)
    }
    return maxOf(0L, unitPrice - discountAmount)
}

fun InvoicePaymentEntity.toFinancePayment(): FinancePayment = FinancePayment(
    invoiceId = invoiceId,
    amount = amount,
    type = type,
    checkNumber = checkNumber,
    checkDueAt = checkDueAt,
    paidAt = paidAt,
)

fun CustomerEntity.toLinkOption(): FinanceLinkOption = FinanceLinkOption(
    id = id,
    label = if (brand.isNullOrBlank()) name else "$name · $brand",
    subLabel = mobile ?: phone ?: "",
    snapshotName = name,
)

fun CuttingTemplateEntity.toLinkOption(): FinanceLinkOption = FinanceLinkOption(
    id = id,
    label = "$name ($code)",
    subLabel = customerName ?: "",
    snapshotName = "$name ($code)",
)

fun InvoiceEntity.toLinkOption(customerLabel: String?): FinanceLinkOption {
    val customer = customerLabel ?: customerName ?: "بدون مشتری"
    return FinanceLinkOption(
        id = id,
        label = "فاکتور $number",
        subLabel = customer,
        snapshotName = number,
    )
}
