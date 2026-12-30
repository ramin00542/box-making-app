package ir.ramin00542.boxmaking.core.designsystem

import androidx.compose.ui.graphics.Color
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class WorkshopColorsTest {

    private fun luminance(color: Color): Double {
        fun channel(value: Float): Double {
            val v = value.toDouble()
            return if (v <= 0.03928) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(color.red) +
            0.7152 * channel(color.green) +
            0.0722 * channel(color.blue)
    }

    private fun contrast(foreground: Color, background: Color): Double {
        val first = luminance(foreground)
        val second = luminance(background)
        return (max(first, second) + 0.05) / (min(first, second) + 0.05)
    }

    private fun assertReadablePairs() {
        val pairs = listOf(
            "متن اصلی روی پس‌زمینه" to (WorkshopColors.Ink to WorkshopColors.Bg),
            "متن اصلی روی کارت" to (WorkshopColors.Ink to WorkshopColors.Surface),
            "متن فرعی روی پس‌زمینه" to (WorkshopColors.Muted to WorkshopColors.Bg),
            "متن فرعی روی کارت" to (WorkshopColors.Muted to WorkshopColors.Surface),
            "متن دکمه اصلی" to (WorkshopColors.OnKraft to WorkshopColors.Kraft),
            "سبز تأکیدی روی کارت" to (WorkshopColors.KraftDeep to WorkshopColors.Surface),
            "سبز تأکیدی روی زمینه نرم سبز" to
                (WorkshopColors.KraftDeep to WorkshopColors.KraftSoft),
            "وضعیت موفق" to (WorkshopColors.Ok to WorkshopColors.OkSoft),
            "وضعیت هشدار" to (WorkshopColors.Warn to WorkshopColors.WarnSoft),
            "وضعیت خطر" to (WorkshopColors.Danger to WorkshopColors.DangerSoft),
            "متن روی چیپ خنثی" to (WorkshopColors.Ink to WorkshopColors.NeutralSoft),
        )
        pairs.forEach { (name, pair) ->
            val ratio = contrast(pair.first, pair.second)
            assertTrue("$name کنتراست AA ندارد: $ratio", ratio >= 4.5)
        }
    }

    @Test
    fun `تم تیره مشکی خالص و سبز لیمویی خوانا است`() {
        WorkshopColors.applyPalette(dark = true)
        assertEquals(Color(0xFF000000), WorkshopColors.Bg)
        assertEquals(Color(0xFFC8F542), WorkshopColors.Kraft)
        assertReadablePairs()
    }

    @Test
    fun `تم روشن سبز تیره خوانا است`() {
        WorkshopColors.applyPalette(dark = false)
        assertEquals(Color(0xFFF7F7F2), WorkshopColors.Bg)
        assertEquals(Color(0xFF4D7C0F), WorkshopColors.Kraft)
        assertReadablePairs()
    }
}
