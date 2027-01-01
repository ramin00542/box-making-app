package ir.ramin00542.boxmaking.feature.invoices

import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoicePayment
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.UnitDiscountMode
import ir.ramin00542.boxmaking.feature.invoices.domain.model.creditReversalPlan
import ir.ramin00542.boxmaking.feature.invoices.domain.model.customerCreditSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * سیاست بستانکاری کاربر: «بستانکاری با تأیید برگشت بخورد و ثبت شود».
 * تغییر مشتری، حذف یا کوچک‌شدن سند منبع نباید بستانکاری را دو بار
 * خرج کند یا بدهی پنهان بسازد؛ برنامه برگشت مبلغ و سند اعمال‌شده را
 * برای هشدار و تأیید می‌دهد و برگشت با ردیف منفی دفتر ثبت می‌شود.
 */
class CreditReversalTest {

    private fun invoice(
        id: Long,
        customerId: Long?,
        total: Long,
        paid: Long,
    ): Invoice = Invoice(
        id = id,
        number = (1000 + id).toString(),
        status = if (paid >= total) {
            InvoiceStatus.PAID
        } else {
            InvoiceStatus.PARTIAL
        },
        customerId = customerId,
        total = total,
        paidAmount = paid,
    )

    // سند منبع: جمع ۱ میلیون، پرداخت ۱٫۱ میلیون، اضافه‌پرداخت ۱۰۰ هزار.
    private val source = invoice(1, customerId = 1, total = 1_000_000, paid = 1_100_000)

    // سند اعمال‌شده: بستانکاری ۱۰۰ هزار روی آن نشسته است.
    private val applied = invoice(2, customerId = 1, total = 1_000_000, paid = 100_000)

    private val payments = listOf(
        InvoicePayment(id = 1, invoiceId = 1, amount = 1_100_000, type = PaymentType.CASH, paidAt = 1),
        InvoicePayment(id = 2, invoiceId = 2, amount = 100_000, type = PaymentType.CREDIT, paidAt = 2),
    )

    private val invoices = listOf(source, applied)

    @Test
    fun changingSourceCustomerReversesAppliedCredit() {
        val plan = creditReversalPlan(
            existing = source,
            proposed = source.copy(customerId = 2),
            invoices = invoices,
            payments = payments,
        )
        assertTrue(plan.needsConfirmation)
        assertEquals(100_000L, plan.reversalAmount)
        assertEquals(2L, plan.entries.single().invoiceId)
        assertEquals("1002", plan.entries.single().invoiceNumber)
    }

    @Test
    fun changingAppliedCustomerReversesItsCredit() {
        val plan = creditReversalPlan(
            existing = applied,
            proposed = applied.copy(customerId = 2),
            invoices = invoices,
            payments = payments,
        )
        assertTrue(plan.needsConfirmation)
        assertEquals(100_000L, plan.reversalAmount)
        assertEquals(2L, plan.entries.single().invoiceId)
    }

    @Test
    fun deletingSourceReversesAppliedCredit() {
        val plan = creditReversalPlan(
            existing = source,
            proposed = null,
            invoices = invoices,
            payments = payments,
        )
        assertTrue(plan.needsConfirmation)
        assertEquals(100_000L, plan.reversalAmount)
        assertEquals(2L, plan.entries.single().invoiceId)
    }

    @Test
    fun shrinkingSourceByTotalReversesOnlyTheShortfall() {
        // جمع منبع ۴۰ هزار بیشتر می‌شود؛ اضافه‌پرداخت ۶۰ هزار می‌ماند
        // و فقط ۴۰ هزار از بستانکاری اعمال‌شده برمی‌گردد.
        val plan = creditReversalPlan(
            existing = source,
            proposed = source.copy(total = 1_040_000),
            invoices = invoices,
            payments = payments,
        )
        assertTrue(plan.needsConfirmation)
        assertEquals(40_000L, plan.reversalAmount)
    }

    @Test
    fun shrinkingSourceByPaidAmountReversesAppliedCredit() {
        val plan = creditReversalPlan(
            existing = source,
            proposed = source.copy(paidAmount = 1_000_000),
            invoices = invoices,
            payments = payments,
        )
        assertTrue(plan.needsConfirmation)
        assertEquals(100_000L, plan.reversalAmount)
    }

    @Test
    fun deletingUnusedCreditWarnsAboutLostAvailableCredit() {
        val plan = creditReversalPlan(
            existing = source,
            proposed = null,
            invoices = listOf(source),
            payments = payments.take(1),
        )
        assertTrue(plan.needsConfirmation)
        assertEquals(0L, plan.reversalAmount)
        assertEquals(100_000L, plan.availableCreditLost)
    }

    @Test
    fun noCreditMeansNoWarning() {
        val plain = invoice(3, customerId = 1, total = 500_000, paid = 500_000)
        val plan = creditReversalPlan(
            existing = plain,
            proposed = null,
            invoices = listOf(plain),
            payments = listOf(
                InvoicePayment(id = 3, invoiceId = 3, amount = 500_000, paidAt = 1),
            ),
        )
        assertFalse(plan.needsConfirmation)
        assertEquals(0L, plan.reversalAmount)
        assertEquals(0L, plan.availableCreditLost)
    }

    @Test
    fun afterReversalCreditCannotBeSpentTwice() {
        // بعد از حذف منبع و ثبت برگشت منفی در دفتر سند اعمال‌شده،
        // بستانکاری قابل اعمال مشتری صفر است و مانده سند اعمال‌شده
        // به جمع کاملش برمی‌گردد؛ بدهی پنهان نمی‌ماند.
        val afterInvoices = listOf(applied.copy(paidAmount = 0))
        val afterPayments = listOf(
            payments[1],
            InvoicePayment(
                id = 3,
                invoiceId = 2,
                amount = -100_000,
                type = PaymentType.CREDIT,
                paidAt = 3,
            ),
        )
        val summary = customerCreditSummary(1, afterInvoices, afterPayments)
        assertEquals(0L, summary.availableCredit)
        assertEquals(0L, summary.creditAppliedAmount)
        assertEquals(1_000_000L, summary.balance)
    }

    @Test
    fun percentDiscountRoundsOnLineTotalNotUnitPrice() {
        // ۳ عدد × ۱۰۰ تومان با تخفیف ۳۳٫۳۳٪: جمع ردیف ۳۰۰، تخفیف
        // گرد‌شده روی جمع ۱۰۰ و جمع ردیف ۲۰۰ می‌شود؛ گردکردن روی فی
        // (تخفیف ۳۳) جمع را ۲۰۱ می‌کرد.
        val item = InvoiceItem(
            description = "جعبه",
            quantity = 3,
            unitPrice = 100,
            unitDiscountMode = UnitDiscountMode.PERCENT,
            unitDiscountValue = 3_333,
        )
        assertEquals(300L, item.grossLineTotal)
        assertEquals(100L, item.lineDiscountAmount)
        assertEquals(200L, item.lineTotal)
    }

    @Test
    fun storedLineTotalOfOldInvoiceIsNotSilentlyChanged() {
        // فاکتور قبلی با قانون قدیم جمع ۲۰۱ ذخیره شده؛ خواندنش همان
        // ۲۰۱ را می‌دهد و تخفیف ردیفش با جمعش می‌خواند.
        val old = InvoiceItem(
            description = "جعبه",
            quantity = 3,
            unitPrice = 100,
            unitDiscountMode = UnitDiscountMode.PERCENT,
            unitDiscountValue = 3_333,
            storedLineTotal = 201,
        )
        assertEquals(201L, old.lineTotal)
        assertEquals(99L, old.lineDiscountAmount)
    }
}
