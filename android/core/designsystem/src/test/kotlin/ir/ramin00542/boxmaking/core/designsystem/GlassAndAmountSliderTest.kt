package ir.ramin00542.boxmaking.core.designsystem

import androidx.compose.ui.graphics.Color
import ir.ramin00542.boxmaking.core.designsystem.component.amountFromSliderFraction
import ir.ramin00542.boxmaking.core.designsystem.component.amountSliderFraction
import ir.ramin00542.boxmaking.core.designsystem.component.amountSliderStepToman
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class GlassAndAmountSliderTest {

    // ---------- منطق خالص اسلایدر مبلغ ----------

    @Test
    fun `گام اسلایدر با سقف متناسب و گرد است`() {
        assertEquals(1L, amountSliderStepToman(0L))
        assertEquals(1L, amountSliderStepToman(-5_000L))
        assertEquals(1L, amountSliderStepToman(80L))
        assertEquals(10L, amountSliderStepToman(1_000L))
        assertEquals(100L, amountSliderStepToman(10_000L))
        assertEquals(1_000L, amountSliderStepToman(100_000L))
        assertEquals(5_000L, amountSliderStepToman(500_000L))
        assertEquals(10_000L, amountSliderStepToman(2_000_000L))
        assertEquals(50_000L, amountSliderStepToman(10_000_000L))
        assertEquals(100_000L, amountSliderStepToman(50_000_000L))
        assertEquals(500_000L, amountSliderStepToman(200_000_000L))
        assertEquals(1_000_000L, amountSliderStepToman(900_000_000L))
    }

    @Test
    fun `کسر اسلایدر در دو سر دقیق و بیرون بازه محدود است`() {
        val maxToman = 37_000_000L
        assertEquals(0f, amountSliderFraction(0L, maxToman), 0f)
        assertEquals(1f, amountSliderFraction(maxToman, maxToman), 0f)
        assertEquals(0.5f, amountSliderFraction(maxToman / 2, maxToman), 0.0001f)
        assertEquals(0f, amountSliderFraction(-1L, maxToman), 0f)
        assertEquals(1f, amountSliderFraction(maxToman + 1L, maxToman), 0f)
        // سقف نامعتبر همیشه ابتدای مسیر است.
        assertEquals(0f, amountSliderFraction(100L, 0L), 0f)
        assertEquals(0f, amountSliderFraction(100L, -100L), 0f)
    }

    @Test
    fun `مبلغ از کسر در دو سر دقیق و بیرون بازه محدود است`() {
        val maxToman = 37_000_000L
        assertEquals(0L, amountFromSliderFraction(0f, maxToman))
        assertEquals(maxToman, amountFromSliderFraction(1f, maxToman))
        assertEquals(0L, amountFromSliderFraction(-0.25f, maxToman))
        assertEquals(maxToman, amountFromSliderFraction(1.25f, maxToman))
        assertEquals(maxToman, amountFromSliderFraction(Float.POSITIVE_INFINITY, maxToman))
        assertEquals(0L, amountFromSliderFraction(Float.NEGATIVE_INFINITY, maxToman))
        // NaN امن است و مبلغ ساختگی نمی‌سازد.
        assertEquals(0L, amountFromSliderFraction(Float.NaN, maxToman))
        // سقف نامعتبر همیشه صفر است.
        assertEquals(0L, amountFromSliderFraction(0.5f, 0L))
        assertEquals(0L, amountFromSliderFraction(0.5f, -100L))
        assertEquals(0L, amountFromSliderFraction(1f, 0L))
    }

    @Test
    fun `مبلغ میانی به گام گرد می‌نشیند و نزدیک سقف همان سقف دقیق است`() {
        // سقف پنجاه میلیون: گام صد هزار تومان.
        assertEquals(25_000_000L, amountFromSliderFraction(0.5f, 50_000_000L))
        assertEquals(12_500_000L, amountFromSliderFraction(0.25f, 50_000_000L))
        // سقف بزرگ: گام یک میلیون تومان.
        assertEquals(450_000_000L, amountFromSliderFraction(0.5f, 900_000_000L))
        // مبلغ کوچک دقیق‌تر است: سقف هشت هزار، گام صد تومان.
        assertEquals(4_000L, amountFromSliderFraction(0.5f, 8_000L))
        assertEquals(2_500L, amountFromSliderFraction(0.3125f, 8_000L))
        // سقف خیلی کوچک گام یک دارد و مبلغ دقیق برمی‌گردد.
        assertEquals(40L, amountFromSliderFraction(0.5f, 80L))
        // نزدیک سقفِ غیرگرد، گرد شدن به گام بعدی از سقف رد نمی‌شود و
        // همان سقف دقیق برمی‌گردد، نه مبلغ اضافه.
        assertEquals(37_160_000L, amountFromSliderFraction(0.9999f, 37_160_000L))
        assertEquals(0L, amountFromSliderFraction(0.0001f, 37_123_456L))
    }

    @Test
    fun `خروجی اسلایدر همیشه تومان صحیح در بازه و مضرب گام یا سقف است`() {
        val maxes = listOf(80L, 8_000L, 123_456L, 37_000_000L, 900_000_000L)
        maxes.forEach { maxToman ->
            val step = amountSliderStepToman(maxToman)
            var previous = -1L
            for (i in 0..200) {
                val amount = amountFromSliderFraction(i / 200f, maxToman)
                assertTrue(amount in 0L..maxToman)
                assertTrue(
                    "مبلغ $amount مضرب گام $step یا سقف $maxToman نیست",
                    amount == maxToman || amount % step == 0L,
                )
                // معادل ریالی تومان صحیح همیشه دقیق و مضرب ده است.
                assertEquals(0L, (amount * 10L) % 10L)
                // با جلو رفتن دسته مبلغ عقب نمی‌رود.
                assertTrue(amount >= previous)
                previous = amount
            }
            assertEquals(maxToman, previous)
        }
    }

    @Test
    fun `رفت و برگشت مبلغ و کسر روی گام‌ها پایدار است`() {
        val maxToman = 50_000_000L
        listOf(0L, 100_000L, 12_500_000L, 25_000_000L, 49_900_000L, maxToman)
            .forEach { amount ->
                val roundTrip = amountFromSliderFraction(
                    amountSliderFraction(amount, maxToman),
                    maxToman,
                )
                assertEquals(amount, roundTrip)
            }
    }

    // ---------- کنتراست سطح شیشه‌ای ----------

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

    /** رنگ مرکب سطح نیمه‌شفاف روی پس‌زمینه، همان که چشم می‌بیند. */
    private fun compositeOver(foreground: Color, background: Color): Color {
        val alpha = foreground.alpha
        return Color(
            red = foreground.red * alpha + background.red * (1f - alpha),
            green = foreground.green * alpha + background.green * (1f - alpha),
            blue = foreground.blue * alpha + background.blue * (1f - alpha),
            alpha = 1f,
        )
    }

    @Test
    fun `متن اصلی و فرعی روی شیشه هر دو تم کنتراست AA دارد`() {
        listOf(true, false).forEach { dark ->
            WorkshopColors.applyPalette(dark = dark)
            val themeName = if (dark) "تیره" else "روشن"
            // شیشه تقریباً مات است تا محتوای پشت آن خوانده نشود.
            assertTrue(
                "آلفای سطح شیشه در تم $themeName کم است",
                WorkshopColors.GlassSurface.alpha >= 0.8f,
            )
            assertTrue(
                "آلفای هایلایت شیشه در تم $themeName کم است",
                WorkshopColors.GlassHighlight.alpha >= 0.14f,
            )
            // سطح برگه انتخاب کاملاً مات است تا صفحه پشت آن دیده نشود
            // و متن اصلی و فرعی روی آن کنتراست AA دارد.
            assertTrue(
                "سطح برگه در تم $themeName مات نیست",
                WorkshopColors.SheetSurface.alpha == 1f,
            )
            assertTrue(
                "متن اصلی روی برگه در تم $themeName خوانا نیست",
                contrast(WorkshopColors.Ink, WorkshopColors.SheetSurface) >= 4.5,
            )
            assertTrue(
                "متن فرعی روی برگه در تم $themeName خوانا نیست",
                contrast(WorkshopColors.Muted, WorkshopColors.SheetSurface) >= 4.5,
            )
            val glassOnBg = compositeOver(WorkshopColors.GlassSurface, WorkshopColors.Bg)
            // هایلایت لایه روشن روی خود سطح شیشه است، نه رنگ مستقل.
            val highlightOnBg =
                compositeOver(WorkshopColors.GlassHighlight, glassOnBg)
            listOf(
                "متن اصلی روی شیشه" to (WorkshopColors.Ink to glassOnBg),
                "متن فرعی روی شیشه" to (WorkshopColors.Muted to glassOnBg),
                "متن اصلی روی هایلایت شیشه" to (WorkshopColors.Ink to highlightOnBg),
                "متن فرعی روی هایلایت شیشه" to (WorkshopColors.Muted to highlightOnBg),
                // تب فعال و درصد اسلایدر سبز روی شیشه هم خوانا می‌مانند.
                "سبز تأکیدی روی شیشه" to (WorkshopColors.KraftDeep to glassOnBg),
            ).forEach { (name, pair) ->
                val ratio = contrast(pair.first, pair.second)
                assertTrue(
                    "$name در تم $themeName کنتراست AA ندارد: $ratio",
                    ratio >= 4.5,
                )
            }
        }
    }
}
