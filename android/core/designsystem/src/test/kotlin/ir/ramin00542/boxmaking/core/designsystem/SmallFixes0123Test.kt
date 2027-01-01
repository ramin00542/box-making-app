package ir.ramin00542.boxmaking.core.designsystem

import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.component.compactAxisMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.persianPercentText
import org.junit.Assert.assertEquals
import org.junit.Test

class SmallFixes0123Test {

    @Test
    fun compactAxisBoundaryPromotesScale() {
        assertEquals(
            "۱ میلیون",
            compactAxisMoneyText(999_950, CurrencyUnit.TOMAN),
        )
        assertEquals(
            "۱ میلیارد",
            compactAxisMoneyText(999_950_000, CurrencyUnit.TOMAN),
        )
        assertEquals(
            "۹۹۹",
            compactAxisMoneyText(999, CurrencyUnit.TOMAN),
        )
        assertEquals(
            "۹۹۹٫۹ هزار",
            compactAxisMoneyText(999_949, CurrencyUnit.TOMAN),
        )
        assertEquals(
            "−۱ میلیون",
            compactAxisMoneyText(-999_950, CurrencyUnit.TOMAN),
        )
    }

    @Test
    fun percentBelowHundredDoesNotDisplayAsHundred() {
        assertEquals("۹۹٫۹٪", persianPercentText(99.96))
        assertEquals("۱۰۰٪", persianPercentText(100.0))
        assertEquals("۱۲۰٪", persianPercentText(120.0))
        assertEquals("۴۵٪", persianPercentText(45.04))
    }
}
