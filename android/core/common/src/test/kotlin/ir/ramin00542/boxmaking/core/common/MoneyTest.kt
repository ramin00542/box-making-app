package ir.ramin00542.boxmaking.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class MoneyTest {

    @Test
    fun `stored toman displays in chosen unit`() {
        assertEquals("۸۵٬۰۰۰ تومان", 85000L.toMoneyText(CurrencyUnit.TOMAN))
        assertEquals("۸۵۰٬۰۰۰ ریال", 85000L.toMoneyText(CurrencyUnit.RIAL))
        assertEquals("850000", 85000L.toMoneyInputText(CurrencyUnit.RIAL))
    }


    @Test
    fun `compact money text matches user design lists`() {
        assertEquals(
            "۳٫۴۵۵ میلیارد ریال",
            345_500_000L.toCompactMoneyText(CurrencyUnit.RIAL),
        )
        assertEquals(
            "۹۳ میلیون ریال",
            9_300_000L.toCompactMoneyText(CurrencyUnit.RIAL),
        )
        assertEquals(
            "۸۵۰٬۰۰۰ ریال",
            85_000L.toCompactMoneyText(CurrencyUnit.RIAL),
        )
        assertEquals(
            "−۱٫۵ میلیون تومان",
            (-1_500_000L).toCompactMoneyText(CurrencyUnit.TOMAN),
        )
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

    @Test
    fun `payment amount check rejects over remaining and overflow`() {
        // مانده ۷۱٬۳۴۵٬۰۰۰ ریال و مبلغ تایپ‌شده ۸۰٬۰۰۰٬۰۰۰ ریال:
        // خطای روشن می‌گیرد و مبلغ معتبر برنمی‌گردد تا ثبت نشود.
        val over = checkMoneyInput(
            raw = "80000000",
            unit = CurrencyUnit.RIAL,
            maxToman = 7_134_500L,
        )
        assertNull(over.amountToman)
        assertTrue(over.error!!.contains("بیشتر"))
        // مبلغ خیلی بزرگ سرریز هم خطا می‌گیرد، نه صفر بی‌صدا.
        val huge = checkMoneyInput(
            raw = "11111111111111111111",
            unit = CurrencyUnit.RIAL,
            maxToman = 7_134_500L,
        )
        assertNull(huge.amountToman)
        assertTrue(huge.error!!.contains("خیلی بزرگ"))
        // دقیقاً مانده کامل معتبر است.
        val exact = checkMoneyInput(
            raw = "71345000",
            unit = CurrencyUnit.RIAL,
            maxToman = 7_134_500L,
        )
        assertEquals(7_134_500L, exact.amountToman)
        assertNull(exact.error)
    }

    @Test
    fun `money amount check boundaries zero negative rial and empty`() {
        assertTrue(
            checkMoneyInput("0", CurrencyUnit.TOMAN).error!!
                .contains("بیشتر از صفر"),
        )
        assertTrue(
            checkMoneyInput("-5000", CurrencyUnit.TOMAN).error!!
                .contains("بیشتر از صفر"),
        )
        assertTrue(
            checkMoneyInput("850005", CurrencyUnit.RIAL).error!!
                .contains("مضرب ۱۰"),
        )
        assertTrue(
            checkMoneyInput("abc", CurrencyUnit.TOMAN).error != null,
        )
        // خالی هنگام تایپ خطا ندارد ولی هنگام ثبت خطا می‌گیرد.
        assertNull(
            checkMoneyInput(
                "",
                CurrencyUnit.TOMAN,
                allowEmpty = true,
            ).error,
        )
        assertTrue(checkMoneyInput("", CurrencyUnit.TOMAN).error != null)
        // رقم فارسی و جداکننده همان مبلغ تومان است.
        assertEquals(
            85_000L,
            checkMoneyInput("۸۵٬۰۰۰", CurrencyUnit.TOMAN).amountToman,
        )
    }

    @Test
    fun `display value converts to toman only when exact`() {
        // جمع زنده فرم با واحد نمایشی است؛ حروفش از تومان دقیق می‌آید.
        assertEquals(
            70_000L,
            700_000L.displayMoneyValueToTomanOrNull(CurrencyUnit.RIAL),
        )
        assertEquals(
            70_000L,
            70_000L.displayMoneyValueToTomanOrNull(CurrencyUnit.TOMAN),
        )
        assertEquals(
            -50_000L,
            (-500_000L).displayMoneyValueToTomanOrNull(CurrencyUnit.RIAL),
        )
        // ریالی غیرمضرب ۱۰ تومان صحیح ندارد و حروف نادرست نمی‌گیرد.
        assertNull(
            700_005L.displayMoneyValueToTomanOrNull(CurrencyUnit.RIAL),
        )
    }

    @Test
    fun `rial display saturates instead of overflowing`() {
        // مبلغ افراطی در نمایش ریال منفی یا کوچک نمی‌شود.
        assertEquals(
            Long.MAX_VALUE.toPersianText() + " ریال",
            Long.MAX_VALUE.toMoneyText(CurrencyUnit.RIAL),
        )
        assertEquals(
            Long.MAX_VALUE.toString(),
            Long.MAX_VALUE.toMoneyInputText(CurrencyUnit.RIAL),
        )
        assertEquals(
            Long.MIN_VALUE.toPersianText() + " ریال",
            Long.MIN_VALUE.toMoneyText(CurrencyUnit.RIAL),
        )
    }
}
