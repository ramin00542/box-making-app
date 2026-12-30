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

    @Test
    fun `rolling digit cells keep places and separators fixed`() {
        assertEquals(
            listOf(
                MoneyDigitCell.Digit(7, '۱'),
                MoneyDigitCell.Digit(6, '۲'),
                MoneyDigitCell.Fixed("sep-6", "٬"),
                MoneyDigitCell.Digit(5, '۴'),
                MoneyDigitCell.Digit(4, '۸'),
                MoneyDigitCell.Digit(3, '۰'),
                MoneyDigitCell.Fixed("sep-3", "٬"),
                MoneyDigitCell.Digit(2, '۰'),
                MoneyDigitCell.Digit(1, '۰'),
                MoneyDigitCell.Digit(0, '۰'),
            ),
            moneyDigitCells(12_480_000),
        )
        assertEquals(
            listOf(MoneyDigitCell.Digit(0, '۰')),
            moneyDigitCells(0),
        )
        // جایگاه یکان همیشه ۰ است تا فقط رقم عوض‌شده بغلتد.
        assertEquals(
            MoneyDigitCell.Digit(0, '۵'),
            moneyDigitCells(85).last(),
        )
        assertEquals(
            MoneyDigitCell.Fixed("sign", "-"),
            moneyDigitCells(-500).first(),
        )
    }

    @Test
    fun `rolling cells for 37 million rial read left to right`() {
        // باگ نمایش راست‌چین: ۳۷٬۰۰۰٬۰۰۰ ریال برعکس دیده می‌شد.
        // خانه‌ها باید از چپ به راست همین ترتیب را داشته باشند و
        // RollingMoney آن‌ها را در ردیف چپ‌چین می‌چیند.
        val rendered = moneyDigitCells(37_000_000).joinToString("") { cell ->
            when (cell) {
                is MoneyDigitCell.Digit -> cell.digit.toString()
                is MoneyDigitCell.Fixed -> cell.text
            }
        }
        assertEquals("۳۷٬۰۰۰٬۰۰۰", rendered)
        assertEquals("۳۷٬۰۰۰٬۰۰۰ ریال", 3_700_000L.toMoneyText(CurrencyUnit.RIAL))
    }

    @Test
    fun `display money value converts rial without overflow crash`() {
        assertEquals(850_000L, 85_000L.toDisplayMoneyValue(CurrencyUnit.RIAL))
        assertEquals(85_000L, 85_000L.toDisplayMoneyValue(CurrencyUnit.TOMAN))
        assertEquals(
            Long.MAX_VALUE,
            Long.MAX_VALUE.toDisplayMoneyValue(CurrencyUnit.RIAL),
        )
    }
}
