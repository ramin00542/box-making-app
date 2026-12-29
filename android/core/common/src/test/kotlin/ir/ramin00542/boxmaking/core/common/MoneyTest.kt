package ir.ramin00542.boxmaking.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class MoneyTest {

    @Test
    fun `stored toman displays in chosen unit`() {
        assertEquals("۸۵٬۰۰۰ تومان", 85000L.toMoneyText(CurrencyUnit.TOMAN))
        assertEquals("۸۵۰٬۰۰۰ ریال", 85000L.toMoneyText(CurrencyUnit.RIAL))
        assertEquals("850000", 85000L.toMoneyInputText(CurrencyUnit.RIAL))
    }

    @Test
    fun `money input parses back to stored toman`() {
        assertEquals(85000L, parseMoneyInput("۸۵٬۰۰۰", CurrencyUnit.TOMAN))
        assertEquals(85000L, parseMoneyInput("850000", CurrencyUnit.RIAL))
        assertNull(parseMoneyInput("", CurrencyUnit.RIAL))
        // مبلغ ریالی غیرمضرب ۱۰ تومان صحیح نمی‌شود و باید خطا بدهد.
        assertThrows(NumberFormatException::class.java) {
            parseMoneyInput("850005", CurrencyUnit.RIAL)
        }
    }
}
