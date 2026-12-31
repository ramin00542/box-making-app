package ir.ramin00542.boxmaking.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AccentColorTest {

    @Test
    fun `رنگ پیش‌فرض لیمویی فعلی و اولین رنگ آماده است`() {
        assertEquals(0xFFC8F542L, DEFAULT_ACCENT_ARGB)
        assertEquals(DEFAULT_ACCENT_ARGB, AccentColorPresets.first().argb)
        assertEquals(DEFAULT_ACCENT_ARGB, AppSettings().accentColorArgb)
        // همه رنگ‌های آماده روی کارت تیره کنتراست AA دارند.
        AccentColorPresets.forEach { preset ->
            val ratio = accentContrastRatio(preset.argb, 0xFF151515L)
            assertTrue(
                "رنگ آماده ${preset.label} روی کارت تیره خوانا نیست: $ratio",
                ratio >= 4.5,
            )
        }
    }

    @Test
    fun `متن روی رنگ بر اساس روشنایی مشکی یا سفید خوانا انتخاب می‌شود`() {
        // لیمویی و زرد روشن متن مشکی می‌گیرند و سرمه‌ای متن سفید.
        assertEquals(0xFF000000L, readableOnAccentArgb(0xFFC8F542L))
        assertEquals(0xFF000000L, readableOnAccentArgb(0xFFFFFF00L))
        assertEquals(0xFFFFFFFFL, readableOnAccentArgb(0xFF0B1D5CL))
        assertEquals(0xFFFFFFFFL, readableOnAccentArgb(0xFF000000L))
        // برای هر رنگی، حتی خاکستری میانی، متن انتخابی AA دارد.
        listOf(
            0xFF808080L,
            0xFF777777L,
            0xFF3B82F6L,
            0xFFDC2626L,
            0xFF16A34AL,
        ).forEach { accent ->
            val ratio = accentContrastRatio(
                readableOnAccentArgb(accent),
                accent,
            )
            assertTrue("متن روی $accent خوانا نیست: $ratio", ratio >= 4.5)
        }
    }

    @Test
    fun `کد هگز خوانده و برگردانده می‌شود و ورودی خراب رد می‌شود`() {
        assertEquals(0xFFC8F542L, parseAccentHex("#C8F542"))
        assertEquals(0xFF38BDF8L, parseAccentHex("38bdf8"))
        assertEquals(0xFF38BDF8L, parseAccentHex(" #۳۸BDF۸ "))
        assertEquals("#C8F542", formatAccentHex(0xFFC8F542L))
        assertEquals(
            0xFFA78BFAL,
            parseAccentHex(formatAccentHex(0xFFA78BFAL)),
        )
        assertNull(parseAccentHex(""))
        assertNull(parseAccentHex("#C8F54"))
        assertNull(parseAccentHex("#C8F5420"))
        assertNull(parseAccentHex("#GGGGGG"))
        assertNull(parseAccentHex("لیمویی"))
    }

    @Test
    fun `آلفای رنگ انتخابی همیشه کامل می‌شود`() {
        assertEquals(0xFFC8F542L, normalizeAccentArgb(0x00C8F542L))
        assertEquals(0xFFC8F542L, normalizeAccentArgb(0x80C8F542L))
    }

    @Test
    fun `لیمویی پیش‌فرض دقیقاً پالت همیشگی هر دو تم را نگه می‌دارد`() {
        val dark = deriveAccentPalette(DEFAULT_ACCENT_ARGB, dark = true)
        assertEquals(0xFFC8F542L, dark.kraftArgb)
        assertEquals(0xFFD9FF6AL, dark.kraftDeepArgb)
        assertEquals(0xFF26330FL, dark.kraftSoftArgb)
        assertEquals(0xFF111111L, dark.onKraftArgb)

        val light = deriveAccentPalette(DEFAULT_ACCENT_ARGB, dark = false)
        assertEquals(0xFF4D7C0FL, light.kraftArgb)
        assertEquals(0xFF3F6212L, light.kraftDeepArgb)
        assertEquals(0xFFE9F5C8L, light.kraftSoftArgb)
        assertEquals(0xFFFFFFFFL, light.onKraftArgb)
    }

    @Test
    fun `رنگ آماده در تم تیره عیناً می‌ماند و در تم روشن خوانا می‌شود`() {
        AccentColorPresets.drop(1).forEach { preset ->
            val dark = deriveAccentPalette(preset.argb, dark = true)
            assertEquals(preset.argb, dark.kraftArgb)
            assertEquals(0xFF000000L, dark.onKraftArgb)
        }
    }

    @Test
    fun `پالت مشتق هر رنگی در هر دو تم خوانا است`() {
        val samples = AccentColorPresets.map { it.argb } + listOf(
            0xFFFFFFFFL, // سفید خالص
            0xFF000000L, // مشکی خالص
            0xFF0B1D5CL, // سرمه‌ای خیلی تیره
            0xFFFFFF00L, // زرد خالص
            0xFF808080L, // خاکستری میانی
            0xFFFF0000L,
            0xFF0000FFL,
            0xFFF5F5DCL, // کرمی خیلی روشن
        )
        samples.forEach { accent ->
            listOf(true, false).forEach { dark ->
                val palette = deriveAccentPalette(accent, dark)
                val surface = if (dark) 0xFF151515L else 0xFFFFFFFFL
                val surface2 = if (dark) 0xFF1F1F1FL else 0xFFF3F4F6L
                val ink = if (dark) 0xFFF2F2F2L else 0xFF111111L
                val themeName = if (dark) "تیره" else "روشن"
                val pairs = listOf(
                    "رنگ تأکید روی کارت" to
                        (palette.kraftArgb to surface),
                    "رنگ تأکید روی سطح دوم" to
                        (palette.kraftArgb to surface2),
                    "نسخه متنی روی زمینه نرم" to
                        (palette.kraftDeepArgb to palette.kraftSoftArgb),
                    "نسخه متنی روی کارت" to
                        (palette.kraftDeepArgb to surface),
                    "متن روی رنگ تأکید" to
                        (palette.onKraftArgb to palette.kraftArgb),
                    "متن اصلی روی زمینه نرم" to
                        (ink to palette.kraftSoftArgb),
                )
                pairs.forEach { (name, pair) ->
                    val ratio = accentContrastRatio(pair.first, pair.second)
                    assertTrue(
                        "$name برای رنگ $accent در تم $themeName " +
                            "کنتراست AA ندارد: $ratio",
                        ratio >= 4.5,
                    )
                }
            }
        }
    }

    @Test
    fun `تبدیل HSL رفت و برگشت رنگ را نگه می‌دارد`() {
        listOf(0xFFC8F542L, 0xFF38BDF8L, 0xFFF472B6L, 0xFF808080L)
            .forEach { accent ->
                val hsl = accentHsl(accent)
                val back = accentArgbFromHsl(
                    hsl.hue,
                    hsl.saturation,
                    hsl.lightness,
                )
                assertEquals(accent, back)
            }
    }
}
