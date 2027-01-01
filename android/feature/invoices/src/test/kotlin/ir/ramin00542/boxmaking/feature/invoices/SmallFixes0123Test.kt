package ir.ramin00542.boxmaking.feature.invoices

import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceValidator
import ir.ramin00542.boxmaking.feature.invoices.domain.model.UnitDiscountMode
import ir.ramin00542.boxmaking.feature.invoices.domain.model.invoiceExtraFeeFormText
import ir.ramin00542.boxmaking.feature.invoices.domain.model.isDueDayBeforeIssuedDay
import ir.ramin00542.boxmaking.feature.invoices.domain.model.isUnchangedLegacyDueDate
import ir.ramin00542.boxmaking.feature.invoices.domain.model.remapInvoiceRowErrors
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceCsvText
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceTableRows
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmallFixes0123Test {

    private val zone: ZoneId = ZoneId.systemDefault()
    private val today: LocalDate = LocalDate.now(zone)
    private val startOfToday: Long =
        today.atStartOfDay(zone).toInstant().toEpochMilli()
    private val noonToday: Long =
        today.atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
    private val yesterday: Long =
        today.minusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()

    @Test
    fun extraFeeFormTextIsEmptyWhenChargeRowsLoaded() {
        // حذف همه ردیف‌ها هزینه را حذف می‌کند؛ فیلد قدیمی خالی است.
        assertEquals("", invoiceExtraFeeFormText(50_000, true, CurrencyUnit.TOMAN))
        assertEquals(
            "50000",
            invoiceExtraFeeFormText(50_000, false, CurrencyUnit.TOMAN),
        )
        assertEquals("", invoiceExtraFeeFormText(0, false, CurrencyUnit.TOMAN))
    }

    @Test
    fun rowErrorsRemapFromFilteredToFormIndex() {
        val errors = mapOf(
            "item-1" to "تخفیف واحد ردیف ۲ نمی‌تواند از قیمت واحد بیشتر باشد.",
            "extraCharge-0" to "مبلغ هزینه اضافی ۱ باید عدد صحیح تومان باشد.",
            "number" to "شماره فاکتور را وارد کن.",
        )
        val remapped = remapInvoiceRowErrors(
            errors,
            itemFormIndices = listOf(0, 2),
            extraChargeFormIndices = listOf(1),
        )
        assertEquals(
            "تخفیف واحد ردیف ۳ نمی‌تواند از قیمت واحد بیشتر باشد.",
            remapped["item-2"],
        )
        assertEquals(
            "مبلغ هزینه اضافی ۲ باید عدد صحیح تومان باشد.",
            remapped["extraCharge-1"],
        )
        assertEquals("شماره فاکتور را وارد کن.", remapped["number"])
    }

    @Test
    fun dueTodayIsNotBeforeIssuedTodayAndNotOverdue() {
        assertFalse(isDueDayBeforeIssuedDay(startOfToday, noonToday))
        assertTrue(isDueDayBeforeIssuedDay(yesterday, startOfToday))
        val invoice = Invoice(
            number = "1001",
            status = InvoiceStatus.ISSUED,
            issuedAt = noonToday,
            dueAt = startOfToday,
            total = 100_000,
            paidAmount = 0,
            items = listOf(
                InvoiceItem(description = "جعبه", quantity = 1, unitPrice = 100_000),
            ),
        )
        assertFalse(InvoiceValidator.validate(invoice).containsKey("dueAt"))
        assertFalse(invoice.isOverdue(noonToday))
        assertTrue(invoice.copy(dueAt = yesterday).isOverdue(noonToday))
    }

    @Test
    fun issuedProformaWithPastDueDoesNotLockNextEdit() {
        val existing = Invoice(
            id = 7,
            number = "1001",
            status = InvoiceStatus.ISSUED,
            issuedAt = noonToday,
            dueAt = yesterday,
        )
        assertTrue(
            isUnchangedLegacyDueDate(yesterday, noonToday, existing),
        )
        // تغییر تاریخ یعنی بررسی عادی و معافیت نیست.
        assertFalse(
            isUnchangedLegacyDueDate(yesterday, startOfToday, existing),
        )
        assertFalse(isUnchangedLegacyDueDate(yesterday, noonToday, null))
    }

    @Test
    fun amountDiscountIsCappedAtUnitPriceInExportAndCsv() {
        val item = InvoiceItem(
            description = "جعبه",
            quantity = 2,
            unitPrice = 100_000,
            unitDiscountMode = UnitDiscountMode.AMOUNT,
            unitDiscountValue = 150_000,
        )
        assertEquals(100_000L, item.unitDiscountAmount)
        assertEquals(0L, item.netUnitPrice)
        val invoice = Invoice(
            number = "1001",
            issuedAt = noonToday,
            items = listOf(item),
        )
        assertEquals(200_000L, invoiceTableRows(invoice).single().discountToman)
        val csv = invoiceCsvText(invoice, AppSettings(), CurrencyUnit.TOMAN)
        assertTrue(csv.contains("100000"))
        assertFalse(csv.contains("150000"))
        // اعتبارسنجی دامنه همچنان خطای فیلد می‌دهد.
        assertTrue(InvoiceValidator.validate(invoice).containsKey("item-0"))
        val negative = invoice.copy(
            items = listOf(item.copy(unitDiscountValue = -1)),
        )
        assertEquals(0L, negative.items.single().unitDiscountAmount)
        assertTrue(InvoiceValidator.validate(negative).containsKey("item-0"))
    }
}
