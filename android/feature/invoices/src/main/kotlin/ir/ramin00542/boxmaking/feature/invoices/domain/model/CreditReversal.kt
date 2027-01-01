package ir.ramin00542.boxmaking.feature.invoices.domain.model

/**
 * سیاست بستانکاری انتخاب‌شده کاربر: «بستانکاری با تأیید برگشت بخورد
 * و ثبت شود». وقتی مشتری فاکتور عوض می‌شود یا سند منبع بستانکاری
 * حذف یا کوچک می‌شود، بستانکاری اعمال‌شده‌ای که منبعش را از دست
 * می‌دهد بی‌صدا نمی‌ماند: اول هشدار با مبلغش نشان داده می‌شود و فقط
 * با تأیید کاربر، همان مبلغ با ردیف منفی نوع بستانکاری در دفتر
 * پرداخت فاکتورهای اعمال‌شده برگشت می‌خورد تا مانده‌شان برگردد،
 * بستانکاری دو بار خرج نشود و بدهی پنهان ساخته نشود. سابقه برگشت
 * در دفتر پرداخت همان فاکتورها دیده می‌شود.
 */

/** برگشت بستانکاری روی یک فاکتور اعمال‌شده؛ مبلغ مثبت تومان است. */
data class CreditReversalEntry(
    val invoiceId: Long,
    val invoiceNumber: String,
    val amount: Long,
)

/**
 * برنامه برگشت بستانکاری یک اقدام (ذخیره یا حذف سند):
 * [entries] برگشت‌های دفتری لازم و [availableCreditLost] بستانکاری
 * قابل اعمال مشتری قبلی است که با این اقدام از بین می‌رود یا به
 * مشتری دیگر منتقل می‌شود و برگشت دفتری ندارد، ولی هشدارش لازم است.
 */
data class CreditReversalPlan(
    val entries: List<CreditReversalEntry> = emptyList(),
    val availableCreditLost: Long = 0,
) {
    /** جمع برگشت دفتری بستانکاری اعمال‌شده. */
    val reversalAmount: Long get() = entries.sumOf { it.amount }

    /** اقدام هشدار و تأیید کاربر می‌خواهد؟ */
    val needsConfirmation: Boolean
        get() = reversalAmount > 0L || availableCreditLost > 0L
}

/** ذخیره یا حذف بدون تأیید برگشت بستانکاری انجام نمی‌شود. */
class CreditReversalConfirmationRequired(
    val plan: CreditReversalPlan,
) : IllegalStateException(
    "برگشت بستانکاری ${plan.reversalAmount} تومان تأیید کاربر می‌خواهد.",
)

private fun isIssuedSale(invoice: Invoice): Boolean =
    invoice.type == InvoiceType.INVOICE &&
        invoice.status in setOf(
            InvoiceStatus.ISSUED,
            InvoiceStatus.PARTIAL,
            InvoiceStatus.PAID,
        )

/** بستانکاری اعمال‌شده بی‌منبع یک مشتری: اعمال‌شده منهای اضافه‌پرداخت. */
private fun orphanCredit(summary: CustomerCreditSummary): Long =
    maxOf(
        0L,
        saturatingMoneySubtract(
            summary.creditAppliedAmount,
            summary.overpaidAmount,
        ),
    )

/**
 * برنامه برگشت بستانکاری برای جایگزین‌شدن [existing] با [proposed]
 * (ذخیره ویرایش) یا حذفش ([proposed] برابر null). [invoices] و
 * [payments] باید سندها و دفتر پرداخت مشتری‌های درگیر باشند.
 *
 * فقط بستانکاری بی‌منبعی برگشت می‌خورد که همین اقدام می‌سازد؛
 * بی‌منبع قدیمیِ از قبل موجود دست نمی‌خورد. برگشت از تازه‌ترین
 * اعمال بستانکاری شروع می‌شود و اگر فاکتور اعمال‌شده خودش هم
 * اضافه‌پرداخت داشته باشد، برگشت می‌تواند منبع را کمتر کند و
 * برگشت بعدی لازم شود؛ حلقه تا پایدارشدن ادامه دارد.
 */
fun creditReversalPlan(
    existing: Invoice?,
    proposed: Invoice?,
    invoices: List<Invoice>,
    payments: List<InvoicePayment>,
): CreditReversalPlan {
    if (existing == null) return CreditReversalPlan()
    val affectedCustomers = setOfNotNull(
        existing.customerId,
        proposed?.customerId,
    )
    if (affectedCustomers.isEmpty()) return CreditReversalPlan()

    val baselineOrphan = affectedCustomers.associateWith { customerId ->
        orphanCredit(customerCreditSummary(customerId, invoices, payments))
    }
    val baselineAvailable = existing.customerId?.let { customerId ->
        customerCreditSummary(customerId, invoices, payments).availableCredit
    } ?: 0L

    // حالت بعد از اقدام روی کپی سندها و دفتر شبیه‌سازی می‌شود.
    val state = invoices.associateBy { it.id }.toMutableMap()
    if (proposed == null) {
        state.remove(existing.id)
    } else {
        state[proposed.id] = proposed
    }
    val ledger = payments.toMutableList()
    if (proposed != null) {
        // ردیف‌های تطبیق دفترِ خود ذخیره هم در شبیه‌سازی می‌آیند تا
        // کاهش پرداخت‌شده فرم و برگشت بستانکاری دوبار شمرده نشوند.
        ledger += paymentLedgerAdjustments(
            isNew = false,
            existingPaidAmount = existing.paidAmount,
            ledgerSum = payments
                .filter { it.invoiceId == existing.id }
                .sumOf { it.amount },
            newPaidAmount = proposed.paidAmount,
            issuedAt = proposed.issuedAt,
            now = 0L,
            existingCreditAmount = payments
                .filter {
                    it.invoiceId == existing.id &&
                        it.type == PaymentType.CREDIT
                }
                .sumOf { it.amount },
        ).map { it.copy(invoiceId = existing.id) }
    }
    val reversedByInvoice = linkedMapOf<Long, Long>()

    repeat(100) {
        var reversedThisRound = false
        for (customerId in affectedCustomers) {
            val summary = customerCreditSummary(
                customerId,
                state.values.toList(),
                ledger,
            )
            val excess = orphanCredit(summary) -
                (baselineOrphan[customerId] ?: 0L)
            if (excess <= 0L) continue
            // تازه‌ترین اعمال بستانکاری اول برگشت می‌خورد.
            val candidates = state.values
                .filter { it.customerId == customerId && isIssuedSale(it) }
                .map { invoice ->
                    val netCredit = ledger
                        .filter {
                            it.invoiceId == invoice.id &&
                                it.type == PaymentType.CREDIT
                        }
                        .sumOf { it.amount }
                    val latestCreditAt = ledger
                        .filter {
                            it.invoiceId == invoice.id &&
                                it.type == PaymentType.CREDIT &&
                                it.amount > 0L
                        }
                        .maxOfOrNull { it.paidAt } ?: 0L
                    Triple(invoice, netCredit, latestCreditAt)
                }
                .filter { it.second > 0L }
                .sortedWith(
                    compareByDescending<Triple<Invoice, Long, Long>> {
                        it.third
                    }.thenByDescending { it.first.id },
                )
            val (target, netCredit, _) = candidates.firstOrNull()
                ?: continue
            val amount = minOf(excess, netCredit)
            if (amount <= 0L) continue
            ledger += InvoicePayment(
                invoiceId = target.id,
                amount = -amount,
                type = PaymentType.CREDIT,
            )
            val newPaid = target.paidAmount - amount
            state[target.id] = target.copy(
                paidAmount = newPaid,
                status = deriveStatus(
                    InvoiceStatus.ISSUED,
                    target.total,
                    newPaid,
                ),
            )
            reversedByInvoice[target.id] =
                (reversedByInvoice[target.id] ?: 0L) + amount
            reversedThisRound = true
            break
        }
        if (!reversedThisRound) return@repeat
    }

    val availableAfter = existing.customerId?.let { customerId ->
        customerCreditSummary(
            customerId,
            state.values.toList(),
            ledger,
        ).availableCredit
    } ?: 0L
    return CreditReversalPlan(
        entries = reversedByInvoice.map { (invoiceId, amount) ->
            CreditReversalEntry(
                invoiceId = invoiceId,
                invoiceNumber = state[invoiceId]?.number
                    ?: invoices.firstOrNull { it.id == invoiceId }?.number
                    ?: "",
                amount = amount,
            )
        },
        availableCreditLost = maxOf(0L, baselineAvailable - availableAfter),
    )
}
