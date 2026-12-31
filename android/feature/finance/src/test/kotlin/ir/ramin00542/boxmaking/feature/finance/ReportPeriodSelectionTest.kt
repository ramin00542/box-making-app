package ir.ramin00542.boxmaking.feature.finance

import ir.ramin00542.boxmaking.core.common.JalaliDate
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriod
import ir.ramin00542.boxmaking.feature.finance.presentation.list.isReportQuickPeriodSelected
import ir.ramin00542.boxmaking.feature.finance.presentation.list.normalizedReportCustomRange
import ir.ramin00542.boxmaking.feature.finance.presentation.list.reportCustomRangeLabel
import ir.ramin00542.boxmaking.feature.finance.presentation.list.reportMonthLabel
import ir.ramin00542.boxmaking.feature.finance.presentation.list.reportPeriodButtonLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * منطق انتخاب دوره گزارش: برچسب دکمه دوره باید با انتخاب واقعی
 * هم‌خوان باشد و نشان انتخاب برگه ماه مشخص را با گزینه سریع قاطی نکند.
 */
class ReportPeriodSelectionTest {

    private fun millis(year: Int, month: Int, day: Int): Long =
        FinanceCalculator.jalaliToMillis(JalaliDate(year, month, day))

    @Test
    fun `month label is the jalali month and year`() {
        assertEquals("دی ۱۴۰۵", reportMonthLabel(1405, 10))
        assertEquals("فروردین ۱۴۰۴", reportMonthLabel(1404, 1))
    }

    @Test
    fun `button label follows the actual selection`() {
        assertEquals(
            "امروز",
            reportPeriodButtonLabel(FinancePeriod.TODAY, null, null, null, null),
        )
        assertEquals(
            "این هفته",
            reportPeriodButtonLabel(FinancePeriod.WEEK, null, null, null, null),
        )
        assertEquals(
            "این ماه",
            reportPeriodButtonLabel(FinancePeriod.MONTH, null, null, null, null),
        )
        // ماه مشخص نام همان ماه را دارد، حتی وقتی دوره ذخیره‌شده
        // بازه دلخواه است؛ با «این ماه» قاطی نمی‌شود.
        assertEquals(
            "مهر ۱۴۰۳",
            reportPeriodButtonLabel(
                FinancePeriod.CUSTOM, 1403, 7, null, null,
            ),
        )
    }

    @Test
    fun `custom button label shows both dates`() {
        assertEquals(
            "۱ تا ۱۰ دی ۱۴۰۵",
            reportPeriodButtonLabel(
                FinancePeriod.CUSTOM, null, null,
                millis(1405, 10, 1), millis(1405, 10, 10),
            ),
        )
        // بازه ناتمام قدیمی فقط نام خودش را دارد.
        assertEquals(
            "بازه دلخواه",
            reportPeriodButtonLabel(
                FinancePeriod.CUSTOM, null, null, millis(1405, 10, 1), null,
            ),
        )
    }

    @Test
    fun `custom range label compacts repeated month and year`() {
        assertEquals(
            "۵ دی ۱۴۰۵",
            reportCustomRangeLabel(millis(1405, 10, 5), millis(1405, 10, 5)),
        )
        assertEquals(
            "۱ دی تا ۱۰ بهمن ۱۴۰۵",
            reportCustomRangeLabel(millis(1405, 10, 1), millis(1405, 11, 10)),
        )
        assertEquals(
            "۱ دی ۱۴۰۴ تا ۱۰ فروردین ۱۴۰۵",
            reportCustomRangeLabel(millis(1404, 10, 1), millis(1405, 1, 10)),
        )
        // ترتیب وارونه از/تا مرتب خوانده می‌شود.
        assertEquals(
            "۱ تا ۱۰ دی ۱۴۰۵",
            reportCustomRangeLabel(millis(1405, 10, 10), millis(1405, 10, 1)),
        )
    }

    @Test
    fun `quick option is selected only without a specific month`() {
        assertTrue(
            isReportQuickPeriodSelected(
                FinancePeriod.MONTH, FinancePeriod.MONTH, null,
            ),
        )
        assertFalse(
            isReportQuickPeriodSelected(
                FinancePeriod.WEEK, FinancePeriod.MONTH, null,
            ),
        )
        // ماه مشخص انتخاب شده؛ هیچ گزینه سریعی انتخاب‌شده نیست،
        // حتی «این ماه» و «بازه دلخواه».
        assertFalse(
            isReportQuickPeriodSelected(
                FinancePeriod.MONTH, FinancePeriod.CUSTOM, 1405,
            ),
        )
        assertFalse(
            isReportQuickPeriodSelected(
                FinancePeriod.CUSTOM, FinancePeriod.CUSTOM, 1405,
            ),
        )
    }

    @Test
    fun `custom range is normalized before applying`() {
        val from = millis(1405, 10, 1)
        val to = millis(1405, 10, 10)
        assertEquals(from to to, normalizedReportCustomRange(from, to))
        assertEquals(from to to, normalizedReportCustomRange(to, from))
    }
}
