package ir.ramin00542.boxmaking.core.designsystem

import androidx.compose.ui.graphics.Color
import ir.ramin00542.boxmaking.core.designsystem.component.donutSliceColors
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
            "سبز اصلی روی کارت" to (WorkshopColors.Kraft to WorkshopColors.Surface),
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
    fun `تم روشن سفید و خاکستری با سبز فقط برای تأکید خوانا است`() {
        WorkshopColors.applyPalette(dark = false)
        // پس‌زمینه و کارت سفید، فیلد خاکستری خیلی روشن و حاشیه خاکستری؛
        // سبز فقط تأکید و دکمه اصلی و سود است، نه سطح‌های پهن.
        assertEquals(Color(0xFFFFFFFF), WorkshopColors.Bg)
        assertEquals(Color(0xFFFFFFFF), WorkshopColors.Surface)
        assertEquals(Color(0xFFF3F4F6), WorkshopColors.Surface2)
        assertEquals(Color(0xFF111111), WorkshopColors.Ink)
        assertEquals(Color(0xFF5B6472), WorkshopColors.Muted)
        assertEquals(Color(0xFFD9DEE6), WorkshopColors.Line)
        assertEquals(Color(0xFF4D7C0F), WorkshopColors.Kraft)
        assertReadablePairs()
    }

    @Test
    fun `رنگ تأکید دلخواه در هر دو تم خوانا است و وضعیت‌ها ثابت‌اند`() {
        // آسمانی آماده و یک رنگ دلخواه خیلی تیره؛ هر دو باید روی
        // کارت و زمینه نرم و زیر متن دکمه کنتراست AA بگیرند.
        listOf(0xFF38BDF8L, 0xFF0B1D5CL).forEach { accent ->
            WorkshopColors.applyPalette(dark = true, accentArgb = accent)
            assertReadablePairs()
            // رنگ‌های وضعیت با انتخاب کاربر عوض نمی‌شوند.
            assertEquals(Color(0xFF34D399), WorkshopColors.Ok)
            assertEquals(Color(0xFFFFAD1F), WorkshopColors.Warn)
            assertEquals(Color(0xFFFF8A75), WorkshopColors.Danger)

            WorkshopColors.applyPalette(dark = false, accentArgb = accent)
            assertReadablePairs()
            assertEquals(Color(0xFF047857), WorkshopColors.Ok)
            assertEquals(Color(0xFF92400E), WorkshopColors.Warn)
            assertEquals(Color(0xFFB42318), WorkshopColors.Danger)
        }
        // برگشت به پیش‌فرض لیمویی دقیقاً همان پالت همیشگی است.
        WorkshopColors.applyPalette(dark = true)
        assertEquals(Color(0xFFC8F542), WorkshopColors.Kraft)
        assertEquals(Color(0xFF111111), WorkshopColors.OnKraft)
    }

    @Test
    fun `رنگ برش‌های دونات روی کارت هر دو تم خوانا است`() {
        listOf(true, false).forEach { dark ->
            WorkshopColors.applyPalette(dark = dark)
            donutSliceColors().forEach { color ->
                val ratio = contrast(color, WorkshopColors.Surface)
                assertTrue(
                    "رنگ دونات در تم ${if (dark) "تیره" else "روشن"} خوانا نیست: $ratio",
                    ratio >= 3.0,
                )
            }
            // تب فعال و غیرفعال ناوبری شناور روی سطح همان تم خوانا می‌مانند:
            // در تم روشن قرص سفید با متن خاکستری و تب فعال سبز است.
            assertTrue(
                contrast(WorkshopColors.KraftDeep, WorkshopColors.Surface) >= 4.5,
            )
            assertTrue(
                contrast(WorkshopColors.Muted, WorkshopColors.Surface) >= 4.5,
            )
        }
    }
}
