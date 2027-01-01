package ir.ramin00542.boxmaking.core.common

import org.junit.Assert.assertEquals
import org.junit.Test

class AmountWordsTest {

    @Test
    fun `zero and small amounts in words`() {
        assertEquals("۰ تومان", amountInWords(0L, CurrencyUnit.TOMAN))
        assertEquals("۰ ریال", amountInWords(0L, CurrencyUnit.RIAL))
        assertEquals("۱ تومان", amountInWords(1L, CurrencyUnit.TOMAN))
        assertEquals("۹۹۹ تومان", amountInWords(999L, CurrencyUnit.TOMAN))
        assertEquals("۱ هزار تومان", amountInWords(1_000L, CurrencyUnit.TOMAN))
    }

    @Test
    fun `user sample amount in toman words`() {
        // نمونه کاربر: ۵۰۵٬۲۰۰٬۰۰۰ ریال وارد شده و زیرش «۵۰ میلیون و
        // ۵۲۰ هزار تومان» آمده؛ مبلغ ذخیره همان ۵۰٬۵۲۰٬۰۰۰ تومان است.
        assertEquals(
            "۵۰ میلیون و ۵۲۰ هزار تومان",
            amountInWords(50_520_000L, CurrencyUnit.TOMAN),
        )
        assertEquals(
            "۵۰ میلیون و ۵۲۰ هزار تومان",
            amountInWords(50520000L, CurrencyUnit.TOMAN),
        )
    }

    @Test
    fun `same amount in rial words is ten times`() {
        assertEquals(
            "۵۰۵ میلیون و ۲۰۰ هزار ریال",
            amountInWords(50_520_000L, CurrencyUnit.RIAL),
        )
        assertEquals("۱۰ ریال", amountInWords(1L, CurrencyUnit.RIAL))
    }

    @Test
    fun `billion and above scales`() {
        assertEquals(
            "۱ میلیارد تومان",
            amountInWords(1_000_000_000L, CurrencyUnit.TOMAN),
        )
        assertEquals(
            "۲ میلیارد و ۳۴۵ میلیون تومان",
            amountInWords(2_345_000_000L, CurrencyUnit.TOMAN),
        )
        assertEquals(
            "۳ تریلیون و ۵ تومان",
            amountInWords(3_000_000_000_005L, CurrencyUnit.TOMAN),
        )
    }

    @Test
    fun `negative amount in words`() {
        assertEquals(
            "منفی ۵۲۰ هزار تومان",
            amountInWords(-520_000L, CurrencyUnit.TOMAN),
        )
        assertEquals(
            "منفی ۱ تومان",
            amountInWords(-1L, CurrencyUnit.TOMAN),
        )
    }

    @Test
    fun `rial words saturate instead of overflowing`() {
        // مبلغ افراطی با واحد ریال منفی یا کوچک نمی‌شود؛ اشباع می‌شود.
        assertEquals(
            "۹ کوینتیلیون و ۲۲۳ کوادریلیون و ۳۷۲ تریلیون و " +
                "۳۶ میلیارد و ۸۵۴ میلیون و ۷۷۵ هزار و ۸۰۷ ریال",
            amountInWords(Long.MAX_VALUE, CurrencyUnit.RIAL),
        )
    }

    @Test
    fun `amount words settings default on and toman`() {
        // کاربر موجود بدون کلید ذخیره‌شده: روشن و تومان.
        assertEquals(true, AppSettings().showAmountInWords)
        assertEquals(CurrencyUnit.TOMAN, AppSettings().amountWordsUnit)
    }
}
