package ir.ramin00542.boxmaking.core.designsystem

import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.component.DonutSlice
import ir.ramin00542.boxmaking.core.designsystem.component.compactAxisMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.donutShares
import ir.ramin00542.boxmaking.core.designsystem.component.expenseAmountChips
import ir.ramin00542.boxmaking.core.designsystem.component.goalFilledSegments
import ir.ramin00542.boxmaking.core.designsystem.component.goalFraction
import ir.ramin00542.boxmaking.core.designsystem.component.kpiAmountFontSizeSp
import ir.ramin00542.boxmaking.core.designsystem.component.kpiChangeText
import ir.ramin00542.boxmaking.core.designsystem.component.persianPercentText
import ir.ramin00542.boxmaking.core.designsystem.component.paidFraction
import ir.ramin00542.boxmaking.core.designsystem.component.paymentAmountChips
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FinanceWidgetsTest {

    @Test
    fun paymentChipsStartWithRemainingAndHalf() {
        val chips = paymentAmountChips(remainingToman = 3_000_000)
        assertEquals("مانده کامل", chips[0].label)
        assertEquals(3_000_000L, chips[0].amountToman)
        assertEquals("نصف مانده", chips[1].label)
        assertEquals(1_500_000L, chips[1].amountToman)
        assertTrue(chips.all { it.amountToman in 1..3_000_000 })
        assertEquals(chips.size, chips.distinctBy { it.amountToman }.size)
    }

    @Test
    fun paymentChipsEmptyWhenNothingRemains() {
        assertTrue(paymentAmountChips(0).isEmpty())
        assertTrue(paymentAmountChips(-5).isEmpty())
    }

    @Test
    fun expenseChipsPreferRecentAndStayUnique() {
        val chips = expenseAmountChips(
            recentAmountsToman = listOf(750_000, 500_000, 750_000, 0, -1),
        )
        assertEquals(750_000L, chips[0].amountToman)
        assertEquals("مبلغ اخیر", chips[0].label)
        assertEquals(500_000L, chips[1].amountToman)
        assertEquals(chips.size, chips.distinctBy { it.amountToman }.size)
        assertTrue(chips.all { it.amountToman > 0 })
    }

    @Test
    fun paidFractionIsClamped() {
        assertEquals(0f, paidFraction(0, 1_000), 0.0001f)
        assertEquals(0f, paidFraction(500, 0), 0.0001f)
        assertEquals(0.5f, paidFraction(500, 1_000), 0.0001f)
        assertEquals(1f, paidFraction(2_000, 1_000), 0.0001f)
    }

    @Test
    fun kpiChangeTextIsPersianSignedAndDashWhenUnknown() {
        assertEquals("+۱۲٫۵٪", kpiChangeText(12.5))
        assertEquals("−۳٪", kpiChangeText(-3.0))
        assertEquals("۰٪", kpiChangeText(0.0))
        assertEquals("—", kpiChangeText(null))
        assertEquals("—", kpiChangeText(Double.NaN))
        assertEquals("۴۵٪", persianPercentText(45.04))
    }

    @Test
    fun kpiAmountFontSizeKeepsFullAmountInColumn() {
        // ستون مقدار در عرض پایه ۳۹۰ حدود ۱۳۱dp است؛ مبلغ نه‌رقمی
        // تومان با متن اصلی ۱۴ کامل جا می‌شود.
        assertEquals(
            14,
            kpiAmountFontSizeSp(
                displayValues = listOf(123_456_789L, 45_000_000L),
                unit = CurrencyUnit.TOMAN,
                columnWidthDp = 131f,
            ),
        )
        // مبلغ ده‌رقمی و زیان منفی نه‌رقمی یک پله کوچک‌تر می‌شوند تا
        // هیچ رقمی و واحد پول بریده نشود.
        assertEquals(
            12,
            kpiAmountFontSizeSp(
                displayValues = listOf(1_234_567_890L),
                unit = CurrencyUnit.TOMAN,
                columnWidthDp = 131f,
            ),
        )
        assertEquals(
            13,
            kpiAmountFontSizeSp(
                displayValues = listOf(-123_456_789L),
                unit = CurrencyUnit.TOMAN,
                columnWidthDp = 131f,
            ),
        )
        // ستون باریک گوشی کوچک: آخرین پله هم مبلغ را کامل نگه می‌دارد.
        assertEquals(
            11,
            kpiAmountFontSizeSp(
                displayValues = listOf(123_456_789L),
                unit = CurrencyUnit.TOMAN,
                columnWidthDp = 103f,
            ),
        )
    }

    @Test
    fun donutSharesIgnoreNegativeAndEmptyTotal() {
        val shares = donutShares(
            listOf(
                DonutSlice("مقوا", 300),
                DonutSlice("چاپ", 100),
                DonutSlice("منفی", -50),
            ),
        )
        assertEquals(0.75f, shares[0], 0.0001f)
        assertEquals(0.25f, shares[1], 0.0001f)
        assertEquals(0f, shares[2], 0.0001f)
        assertTrue(donutShares(emptyList()).isEmpty())
        assertEquals(
            listOf(0f, 0f),
            donutShares(listOf(DonutSlice("الف", 0), DonutSlice("ب", 0))),
        )
    }

    @Test
    fun goalFilledSegmentsClampsPercentToFortyCells() {
        assertEquals(0, goalFilledSegments(0f))
        assertEquals(20, goalFilledSegments(50f))
        assertEquals(40, goalFilledSegments(100f))
        assertEquals(40, goalFilledSegments(140f))
        assertEquals(0, goalFilledSegments(-5f))
        assertEquals(0, goalFilledSegments(Float.NaN))
        assertEquals(0.75f, goalFraction(0.75f), 0.0001f)
        assertEquals(0.75f, goalFraction(75f), 0.0001f)
        assertEquals(1f, goalFraction(140f), 0.0001f)
        assertEquals(0f, goalFraction(Float.NaN), 0.0001f)
    }

    @Test
    fun compactAxisMoneyTextScalesAndKeepsSign() {
        assertEquals("۰", compactAxisMoneyText(0, CurrencyUnit.TOMAN))
        assertEquals("۸۵۰", compactAxisMoneyText(850, CurrencyUnit.TOMAN))
        assertEquals(
            "۱۲٫۵ میلیون",
            compactAxisMoneyText(12_500_000, CurrencyUnit.TOMAN),
        )
        assertEquals(
            "−۲٫۵ میلیون",
            compactAxisMoneyText(-2_500_000, CurrencyUnit.TOMAN),
        )
        // در حالت ریال مقدار نمایشی ده برابر تومان ذخیره‌شده است.
        assertEquals(
            "۱۲۵ میلیون",
            compactAxisMoneyText(12_500_000, CurrencyUnit.RIAL),
        )
        assertEquals(
            "۳ میلیارد",
            compactAxisMoneyText(3_000_000_000, CurrencyUnit.TOMAN),
        )
    }
}
