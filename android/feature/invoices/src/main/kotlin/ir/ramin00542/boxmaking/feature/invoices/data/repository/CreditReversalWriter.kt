package ir.ramin00542.boxmaking.feature.invoices.data.repository

import ir.ramin00542.boxmaking.core.database.dao.InvoiceDao
import ir.ramin00542.boxmaking.core.database.entity.InvoicePaymentEntity
import ir.ramin00542.boxmaking.feature.invoices.data.mapper.toDomain
import ir.ramin00542.boxmaking.feature.invoices.domain.model.CreditReversalConfirmationRequired
import ir.ramin00542.boxmaking.feature.invoices.domain.model.CreditReversalPlan
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.creditReversalPlan
import ir.ramin00542.boxmaking.feature.invoices.domain.model.deriveStatus

/**
 * برگشت بستانکاری در لایه داده: برنامه از سندها و دفتر مشتری‌های
 * درگیر خوانده می‌شود و برگشت‌ها با ردیف منفی بستانکاری در دفتر
 * پرداخت فاکتورهای اعمال‌شده ثبت و مانده و وضعیتشان به‌روز می‌شود.
 * همه داخل تراکنش ذخیره یا حذف صدا زده می‌شود.
 */
internal class CreditReversalWriter(
    private val invoiceDao: InvoiceDao,
) {

    /** برنامه برگشت برای ذخیره [proposed] روی سند موجود خودش. */
    suspend fun planForSave(proposed: Invoice): CreditReversalPlan {
        if (proposed.id == 0L) return CreditReversalPlan()
        val existing = invoiceDao.getById(proposed.id)?.toDomain()
            ?: return CreditReversalPlan()
        return plan(existing, proposed)
    }

    /** برنامه برگشت برای حذف [invoice]. */
    suspend fun planForDelete(invoice: Invoice): CreditReversalPlan {
        val existing = invoiceDao.getById(invoice.id)?.toDomain()
            ?: return CreditReversalPlan()
        return plan(existing, null)
    }

    private suspend fun plan(
        existing: Invoice,
        proposed: Invoice?,
    ): CreditReversalPlan {
        val customers = setOfNotNull(
            existing.customerId,
            proposed?.customerId,
        )
        if (customers.isEmpty()) return CreditReversalPlan()
        val invoices = customers.flatMap { customerId ->
            invoiceDao.getForCustomer(customerId).map { it.toDomain() }
        }.distinctBy { it.id }
        val payments = customers.flatMap { customerId ->
            invoiceDao.getPaymentsForCustomer(customerId)
                .map { it.toDomain() }
        }.distinctBy { it.id }
        return creditReversalPlan(existing, proposed, invoices, payments)
    }

    /**
     * اگر برنامه برگشت لازم دارد و تأیید نشده، اقدام متوقف می‌شود؛
     * با تأیید، برگشت‌ها در دفتر ثبت می‌شوند. [skipInvoiceId] سندی
     * است که خودش در حال حذف است و برگشت رویش معنا ندارد.
     */
    suspend fun requireConfirmationOrApply(
        plan: CreditReversalPlan,
        confirmed: Boolean,
        now: Long,
        skipInvoiceId: Long? = null,
    ) {
        if (!plan.needsConfirmation) return
        if (!confirmed) throw CreditReversalConfirmationRequired(plan)
        for (entry in plan.entries) {
            if (entry.invoiceId == skipInvoiceId) continue
            val entity = invoiceDao.getById(entry.invoiceId) ?: continue
            invoiceDao.insertPayment(
                InvoicePaymentEntity(
                    invoiceId = entry.invoiceId,
                    amount = -entry.amount,
                    type = PaymentType.CREDIT.value,
                    checkNumber = null,
                    checkDueAt = null,
                    paidAt = now,
                    createdAt = now,
                ),
            )
            val newPaid = entity.paidAmount - entry.amount
            invoiceDao.update(
                entity.copy(
                    paidAmount = newPaid,
                    status = deriveStatus(
                        InvoiceStatus.ISSUED,
                        entity.total,
                        newPaid,
                    ).value,
                    lastPaymentType = PaymentType.CREDIT.value,
                    lastPaymentAmount = -entry.amount,
                    lastPaymentAt = now,
                    lastPaymentCheckNumber = null,
                    lastPaymentCheckDueAt = null,
                    updatedAt = now,
                ),
            )
        }
    }
}
