package ir.ramin00542.boxmaking.core.designsystem

import ir.ramin00542.boxmaking.core.common.JalaliCalendar
import ir.ramin00542.boxmaking.core.common.JalaliDate
import ir.ramin00542.boxmaking.core.designsystem.component.clampJalaliDate
import ir.ramin00542.boxmaking.core.designsystem.component.jalaliWheelYearRange
import ir.ramin00542.boxmaking.core.designsystem.component.shiftJalaliMonthClamped
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** منطق خالص چرخ انتخاب تاریخ شمسی: اصلاح روز نامعتبر و بازه سال. */
class JalaliWheelLogicTest {

    @Test
    fun `30 Esfand in a non-leap year clamps to 29 Esfand`() {
        // ۱۴۰۴ کبیسه نیست؛ اسفندش ۲۹ روز است.
        assertEquals(JalaliDate(1404, 12, 29), clampJalaliDate(1404, 12, 30))
        assertEquals(JalaliDate(1404, 12, 29), clampJalaliDate(1404, 12, 31))
    }

    @Test
    fun `30 Esfand in a leap year stays valid`() {
        // ۱۴۰۳ کبیسه است؛ ۳۰ اسفندش تاریخ واقعی است و دست نمی‌خورد.
        assertTrue(JalaliCalendar.isLeapYear(1403))
        assertEquals(JalaliDate(1403, 12, 30), clampJalaliDate(1403, 12, 30))
    }

    @Test
    fun `day clamps to the real length of 30-day months`() {
        assertEquals(JalaliDate(1405, 7, 30), clampJalaliDate(1405, 7, 31))
        assertEquals(JalaliDate(1405, 6, 31), clampJalaliDate(1405, 6, 31))
        assertEquals(JalaliDate(1405, 1, 1), clampJalaliDate(1405, 1, 0))
    }

    @Test
    fun `month shift clamps the day across month lengths and years`() {
        assertEquals(
            JalaliDate(1405, 7, 30),
            shiftJalaliMonthClamped(JalaliDate(1405, 6, 31), 1),
        )
        assertEquals(
            JalaliDate(1405, 1, 29),
            shiftJalaliMonthClamped(JalaliDate(1404, 12, 29), 1),
        )
        assertEquals(
            JalaliDate(1404, 12, 29),
            shiftJalaliMonthClamped(JalaliDate(1405, 1, 31), -1),
        )
    }

    @Test
    fun `wheel year range covers far past and near future`() {
        val range = jalaliWheelYearRange(todayYear = 1405, anchorYear = 1405)
        assertEquals(1285, range.first)
        assertEquals(1435, range.last)
        assertTrue(1405 in range)
    }

    @Test
    fun `wheel year range stretches to an anchor outside it`() {
        val past = jalaliWheelYearRange(todayYear = 1405, anchorYear = 1200)
        assertEquals(1200, past.first)
        assertTrue(1405 in past)
        val future = jalaliWheelYearRange(todayYear = 1405, anchorYear = 1500)
        assertEquals(1500, future.last)
        assertTrue(1405 in future)
    }
}
