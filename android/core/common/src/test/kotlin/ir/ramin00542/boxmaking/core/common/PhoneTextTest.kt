package ir.ramin00542.boxmaking.core.common

import org.junit.Assert.assertEquals
import org.junit.Test

class PhoneTextTest {

    @Test
    fun `persian digits and country code normalize to local mobile`() {
        assertEquals("09123456789", normalizePhone("۰۹۱۲ ۳۴۵ ۶۷۸۹"))
        assertEquals("09123456789", normalizePhone("+98 912-345-6789"))
        assertEquals("09123456789", normalizePhone("00989123456789"))
        assertEquals("02112345678", normalizePhone("(۰۲۱) ۱۲۳۴۵۶۷۸"))
    }

    @Test
    fun `persian digit display keeps separators`() {
        assertEquals("۰۹۱۲", "0912".toPersianDigits())
        assertEquals("۱٬۰۰۱", 1001.toPersianText())
    }

    @Test
    fun `country code with trunk zero normalizes`() {
        assertEquals("09123456789", normalizePhone("+98 (0)912 345 6789"))
        assertEquals("09123456789", normalizePhone("989123456789"))
    }
}
