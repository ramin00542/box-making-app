package ir.ramin00542.boxmaking.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class NumberTextTest {

    @Test
    fun `persian digits and separators normalize to latin`() {
        assertEquals("12500", normalizeNumberText("۱۲٬۵۰۰"))
        assertEquals("3.5", normalizeNumberText("۳٫۵"))
        assertEquals("200", normalizeNumberText(" ٢٠٠ "))
    }

    @Test
    fun `optional parsers return null for blank and throw for invalid`() {
        assertNull(parseOptionalDouble(""))
        assertEquals(150.5, parseOptionalDouble("۱۵۰٫۵")!!, 0.0)
        assertEquals(12, parseOptionalInt("۱۲"))
        assertThrows(NumberFormatException::class.java) { parseOptionalInt("دوازده") }
    }

    @Test
    fun `non finite doubles are rejected`() {
        assertThrows(NumberFormatException::class.java) { parseOptionalDouble("NaN") }
        assertThrows(NumberFormatException::class.java) { parseOptionalDouble("Infinity") }
    }

    @Test
    fun `search digits and like escaping`() {
        assertEquals("200", searchDigits("جعبه ۲۰۰"))
        assertEquals("0912", searchDigits("علی ۰۹۱۲"))
        assertEquals("D\\_1\\%", escapeLikePattern("D_1%"))
    }

}
