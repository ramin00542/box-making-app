package ir.ramin00542.boxmaking.core.common

import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** تست اصلاح‌های کوچک نسخه ۰٫۱۲٫۳ در منطق‌های مشترک. */
class SmallFixes0123Test {

    @Test
    fun persianDigitsDoNotCrashOnPersianOrMixedDigits() {
        assertEquals("۰۹۱۲", "۰۹۱۲".toPersianDigits())
        assertEquals("۰۹۱۲۳۴۵", "09۱۲3۴۵".toPersianDigits())
        assertEquals("٠٩١٢", "٠٩١٢".toPersianDigits())
        assertEquals("فاکتور ۱۰۰۱", "فاکتور 1001".toPersianDigits())
    }

    @Test
    fun compactMoneyBoundaryPromotesToBillion() {
        assertEquals(
            "۱ میلیارد تومان",
            999_999_500L.toCompactMoneyText(CurrencyUnit.TOMAN),
        )
        assertEquals(
            "−۱ میلیارد تومان",
            (-999_999_500L).toCompactMoneyText(CurrencyUnit.TOMAN),
        )
        assertEquals(
            "۹۹۹٫۹۹۹ میلیون تومان",
            999_999_499L.toCompactMoneyText(CurrencyUnit.TOMAN),
        )
    }

    @Test
    fun normalizeStripsDirectionMarksZwnjAndArabicComma() {
        assertEquals("12500", normalizeNumberText("۱۲‌٬۵۰۰‏"))
        assertEquals("12500", normalizeNumberText("12،500"))
        assertEquals("3.5", normalizeNumberText("‎۳٫۵‌"))
        // شماره سند و کد رنگ: حروف و # می‌مانند.
        assertEquals("INV-2050", normalizeNumberText("INV‌-۲۰۵۰"))
        assertEquals(2050L, trailingDocumentNumber("INV‌-۲۰۵۰"))
        assertEquals(
            DEFAULT_ACCENT_ARGB,
            parseAccentHex("#C8‌F542"),
        )
    }

    @Test
    fun parseOptionalDoubleRejectsNonPlainFormats() {
        for (raw in listOf("12f", "1e3", "0x1p3", "NaN", "Infinity", "1_000")) {
            assertThrows(NumberFormatException::class.java) {
                parseOptionalDouble(raw)
            }
        }
        assertEquals(12.5, parseOptionalDouble("۱۲٫۵")!!, 0.0)
        assertEquals(-3.0, parseOptionalDouble("-3")!!, 0.0)
        assertNull(parseOptionalDouble(" ‌ "))
    }

    @Test
    fun measureTextHasNoScientificNotationOrFloatNoise() {
        assertEquals("۰٫۳", (0.1 + 0.2).toPersianMeasureText())
        assertEquals("۱۲٫۵", 12.5.toPersianMeasureText())
        assertEquals("۲۰۰", 200.0.toPersianMeasureText())
        assertEquals("۰٫۰۰۰۱", 0.0001.toPersianMeasureText())
        assertEquals(
            "۱۲۳۴۵۶۷۸۹۰۱۲۳۰۰۰",
            1.234567890123e15.toPersianMeasureText(),
        )
        assertEquals("−۱۲٫۵", (-12.5).toPersianMeasureText())
    }

    @Test
    fun measureParserTreatsCommaAsDecimalAndRejectsManySeparators() {
        assertEquals(12.5, parseOptionalMeasureDouble("12,5")!!, 0.0)
        assertEquals(12.5, parseOptionalMeasureDouble("۱۲،۵")!!, 0.0)
        assertEquals(12.5, parseOptionalMeasureDouble("۱۲٫۵")!!, 0.0)
        assertEquals(1234.5, parseOptionalMeasureDouble("۱٬۲۳۴٫۵")!!, 0.0)
        assertNull(parseOptionalMeasureDouble(""))
        for (raw in listOf("1,2,3", "1,2.3", "1.2.3", "12f")) {
            assertThrows(NumberFormatException::class.java) {
                parseOptionalMeasureDouble(raw)
            }
        }
    }

    @Test
    fun normalizePhoneStripsInvisibleCharsAndDots() {
        assertEquals(
            "09123456789",
            normalizePhone("۰۹۱۲.۳۴۵‌.۶۷۸۹‏"),
        )
        assertEquals("09123456789", normalizePhone("+98.912.345.6789"))
    }

    @Test
    fun dayBoundaryIgnoresTimeOfDay() {
        val zone = ZoneId.of("Asia/Tehran")
        val day = LocalDate.of(2027, 1, 1)
        val startOfDay = day.atStartOfDay(zone).toInstant().toEpochMilli()
        val noon = day.atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
        val yesterdayNoon = day.minusDays(1).atTime(12, 0)
            .atZone(zone).toInstant().toEpochMilli()
        assertFalse(isMillisDayBefore(startOfDay, noon, zone))
        assertFalse(isMillisDayBefore(noon, startOfDay, zone))
        assertTrue(isMillisDayBefore(yesterdayNoon, startOfDay, zone))
    }
}
