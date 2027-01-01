package ir.ramin00542.boxmaking.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DocumentNumbersTest {

    @Test
    fun `trailing number is read from plain and prefixed numbers`() {
        assertEquals(1001L, trailingDocumentNumber("1001"))
        assertEquals(2050L, trailingDocumentNumber("INV-2050"))
        assertEquals(1005L, trailingDocumentNumber("۱۰۰۵"))
        assertEquals(42L, trailingDocumentNumber(" 42 "))
        assertNull(trailingDocumentNumber("پیش‌فاکتور"))
        assertNull(trailingDocumentNumber(""))
        assertNull(trailingDocumentNumber("1001-الف"))
    }

    @Test
    fun `initial counter follows largest existing number or base`() {
        assertEquals(1000L, initialInvoiceCounter(emptyList()))
        assertEquals(1000L, initialInvoiceCounter(listOf("999", "پیش")))
        assertEquals(1010L, initialInvoiceCounter(listOf("1001", "INV-1010", "1007")))
    }

    @Test
    fun `next number comes from counter and starts at 1001`() {
        assertEquals("1001", nextInvoiceNumberFromCounter(1000))
        assertEquals("1001", nextInvoiceNumberFromCounter(0))
        assertEquals("1011", nextInvoiceNumberFromCounter(1010))
    }

    @Test
    fun `counter advances only on the automatic number`() {
        assertEquals(1001L, invoiceCounterAfterSave(1000, "1001"))
        assertEquals(1002L, invoiceCounterAfterSave(1001, "1002"))
        // شماره تایپی بزرگ شمارنده را جلو نمی‌برد؛ شماره خودکار بعدی
        // از آخرین شماره خودکار ادامه پیدا می‌کند.
        assertEquals(1001L, invoiceCounterAfterSave(1001, "5000"))
        assertEquals(
            "1002",
            nextInvoiceNumberFromCounter(
                invoiceCounterAfterSave(1001, "5000"),
            ),
        )
        // شماره دستی جلوتر از خودکار ولی نه بزرگ هم شمارنده را
        // جلو نمی‌اندازد.
        assertEquals(1001L, invoiceCounterAfterSave(1001, "1010"))
        // ذخیره شماره کوچک‌تر یا بدون بخش عددی شمارنده را عقب نمی‌برد؛
        // حذف سند هم شمارنده را دست نمی‌زند و شماره حذف‌شده آزاد
        // نمی‌شود و دوباره پیشنهاد نمی‌شود.
        assertEquals(1002L, invoiceCounterAfterSave(1002, "1001"))
        assertEquals(1002L, invoiceCounterAfterSave(1002, "الف"))
        assertEquals("1003", nextInvoiceNumberFromCounter(1002))
    }
}
