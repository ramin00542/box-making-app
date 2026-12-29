package ir.ramin00542.boxmaking.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JalaliCalendarTest {

    @Test
    fun `known gregorian dates convert to jalali`() {
        assertEquals(JalaliDate(1403, 1, 1), JalaliCalendar.fromGregorian(2024, 3, 20))
        assertEquals(JalaliDate(1404, 1, 1), JalaliCalendar.fromGregorian(2025, 3, 21))
        assertEquals(JalaliDate(1405, 10, 8), JalaliCalendar.fromGregorian(2026, 12, 29))
        assertEquals(JalaliDate(1402, 12, 29), JalaliCalendar.fromGregorian(2024, 3, 19))
    }

    @Test
    fun `jalali dates convert back to gregorian`() {
        assertEquals(Triple(2024, 3, 20), JalaliCalendar.toGregorian(JalaliDate(1403, 1, 1)))
        assertEquals(Triple(2025, 3, 20), JalaliCalendar.toGregorian(JalaliDate(1403, 12, 30)))
        assertEquals(Triple(2026, 12, 29), JalaliCalendar.toGregorian(JalaliDate(1405, 10, 8)))
    }

    @Test
    fun `leap years and month lengths`() {
        assertTrue(JalaliCalendar.isLeapYear(1403))
        assertFalse(JalaliCalendar.isLeapYear(1404))
        assertEquals(31, JalaliCalendar.daysInMonth(1405, 1))
        assertEquals(30, JalaliCalendar.daysInMonth(1405, 7))
        assertEquals(30, JalaliCalendar.daysInMonth(1403, 12))
        assertEquals(29, JalaliCalendar.daysInMonth(1404, 12))
        assertTrue(JalaliCalendar.isValid(JalaliDate(1403, 12, 30)))
        assertFalse(JalaliCalendar.isValid(JalaliDate(1404, 12, 30)))
    }

    @Test
    fun `first weekday and month shifting`() {
        // ۱ فروردین ۱۴۰۳ چهارشنبه بود؛ در ترتیب شنبه‌مبدأ شاخص ۴.
        assertEquals(4, JalaliCalendar.firstWeekdayOfMonth(1403, 1))
        assertEquals(1404 to 1, JalaliCalendar.shiftMonth(1403, 12, 1))
        assertEquals(1403 to 12, JalaliCalendar.shiftMonth(1404, 1, -1))
    }
}
