package ir.ramin00542.boxmaking.core.common

import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * رنگ تأکید برنامه؛ انتخاب کاربر در تنظیمات به صورت ARGB ماندگار
 * ذخیره می‌شود و همه سطح‌های تأکیدی (دکمه اصلی، تب فعال، چیپ
 * انتخاب‌شده، نمودار و نوار پیشرفت) از همین یک منبع رنگ می‌گیرند.
 * رنگ‌های وضعیت موفق/مانده/خطر جزو این انتخاب نیستند و ثابت می‌مانند.
 *
 * این فایل عمداً بدون وابستگی به Compose است تا منطق خوانایی و
 * مشتق‌سازی رنگ با تست واحد ساده پوشش داده شود؛ تم فقط نتیجه را
 * به رنگ Compose تبدیل می‌کند.
 */

/** لیمویی فعلی برنامه؛ پیش‌فرض و دقیقاً همان پالت همیشگی هر دو تم. */
const val DEFAULT_ACCENT_ARGB: Long = 0xFFC8F542L

/** یک رنگ آماده پالت تنظیمات؛ همه‌شان روی کارت تیره خوانا هستند. */
data class AccentColorPreset(
    val argb: Long,
    val label: String,
)

/** رنگ‌های آماده خوانا؛ اولی همان لیمویی پیش‌فرض برنامه است. */
val AccentColorPresets: List<AccentColorPreset> = listOf(
    AccentColorPreset(DEFAULT_ACCENT_ARGB, "لیمویی"),
    AccentColorPreset(0xFF2DD4BFL, "فیروزه‌ای"),
    AccentColorPreset(0xFF38BDF8L, "آسمانی"),
    AccentColorPreset(0xFF60A5FAL, "آبی"),
    AccentColorPreset(0xFFA78BFAL, "بنفش"),
    AccentColorPreset(0xFFF472B6L, "صورتی"),
    AccentColorPreset(0xFFFB923CL, "نارنجی"),
    AccentColorPreset(0xFFFBBF24L, "کهربایی"),
)

/** آلفای رنگ تأکید همیشه کامل است؛ مقدار خراب یا قدیمی هم سالم می‌شود. */
fun normalizeAccentArgb(argb: Long): Long =
    0xFF000000L or (argb and 0x00FFFFFFL)

/**
 * خواندن کد هگز شش‌رقمی کاربر، با یا بدون `#` و با رقم فارسی/عربی؛
 * ورودی ناقص یا نامعتبر null است تا رنگ قبلی دست نخورد.
 */
fun parseAccentHex(raw: String): Long? {
    val cleaned = normalizeNumberText(raw).trim().removePrefix("#")
    if (cleaned.length != 6) return null
    if (cleaned.any { it !in '0'..'9' && it !in 'a'..'f' && it !in 'A'..'F' }) {
        return null
    }
    return normalizeAccentArgb(cleaned.toLong(16))
}

/** نمایش کد هگز رنگ انتخاب‌شده، مثل `#C8F542`. */
fun formatAccentHex(argb: Long): String =
    "#%06X".format(Locale.ROOT, normalizeAccentArgb(argb) and 0x00FFFFFFL)

/** روشنایی نسبی WCAG یک رنگ ARGB، بین صفر و یک. */
fun accentRelativeLuminance(argb: Long): Double {
    fun channel(value: Long): Double {
        val srgb = value.toDouble() / 255.0
        return if (srgb <= 0.03928) {
            srgb / 12.92
        } else {
            ((srgb + 0.055) / 1.055).pow(2.4)
        }
    }
    val rgb = normalizeAccentArgb(argb)
    return 0.2126 * channel((rgb shr 16) and 0xFF) +
        0.7152 * channel((rgb shr 8) and 0xFF) +
        0.0722 * channel(rgb and 0xFF)
}

/** نسبت کنتراست WCAG دو رنگ؛ یک یعنی یکسان و ۲۱ یعنی مشکی و سفید. */
fun accentContrastRatio(firstArgb: Long, secondArgb: Long): Double {
    val first = accentRelativeLuminance(firstArgb)
    val second = accentRelativeLuminance(secondArgb)
    return (max(first, second) + 0.05) / (min(first, second) + 0.05)
}

/**
 * رنگ متن روی رنگ تأکید: مشکی یا سفید، هرکدام کنتراست بیشتری بدهد.
 * برای هر رنگی یکی از این دو دست‌کم کنتراست AA ‏(۴٫۵) دارد، پس متن
 * دکمه و تب فعال با هیچ انتخابی ناخوانا نمی‌شود.
 */
fun readableOnAccentArgb(accentArgb: Long): Long {
    val black = 0xFF000000L
    val white = 0xFFFFFFFFL
    return if (
        accentContrastRatio(black, accentArgb) >=
        accentContrastRatio(white, accentArgb)
    ) {
        black
    } else {
        white
    }
}

/** اجزای HSL رنگ برای اسلایدرهای انتخاب رنگ دلخواه در تنظیمات. */
data class AccentHsl(
    /** درجه رنگ، صفر تا ۳۶۰. */
    val hue: Float,
    /** اشباع، صفر تا یک. */
    val saturation: Float,
    /** روشنایی، صفر تا یک. */
    val lightness: Float,
)

/** تبدیل رنگ انتخاب‌شده به HSL تا اسلایدرها از همان‌جا شروع کنند. */
fun accentHsl(argb: Long): AccentHsl {
    val rgb = normalizeAccentArgb(argb)
    val red = ((rgb shr 16) and 0xFF).toFloat() / 255f
    val green = ((rgb shr 8) and 0xFF).toFloat() / 255f
    val blue = (rgb and 0xFF).toFloat() / 255f
    val highest = max(red, max(green, blue))
    val lowest = min(red, min(green, blue))
    val lightness = (highest + lowest) / 2f
    val delta = highest - lowest
    if (delta == 0f) return AccentHsl(0f, 0f, lightness)
    val saturation = if (lightness > 0.5f) {
        delta / (2f - highest - lowest)
    } else {
        delta / (highest + lowest)
    }
    val hue = when (highest) {
        red -> 60f * (((green - blue) / delta) % 6f)
        green -> 60f * (((blue - red) / delta) + 2f)
        else -> 60f * (((red - green) / delta) + 4f)
    }
    return AccentHsl(
        hue = if (hue < 0f) hue + 360f else hue,
        saturation = saturation.coerceIn(0f, 1f),
        lightness = lightness.coerceIn(0f, 1f),
    )
}

/** ساخت رنگ از اسلایدرهای HSL؛ خروجی همیشه آلفای کامل دارد. */
fun accentArgbFromHsl(hue: Float, saturation: Float, lightness: Float): Long {
    val safeHue = ((hue % 360f) + 360f) % 360f
    val safeSaturation = saturation.coerceIn(0f, 1f)
    val safeLightness = lightness.coerceIn(0f, 1f)
    val chroma = (1f - abs(2f * safeLightness - 1f)) * safeSaturation
    val second = chroma * (1f - abs((safeHue / 60f) % 2f - 1f))
    val match = safeLightness - chroma / 2f
    val (red, green, blue) = when {
        safeHue < 60f -> Triple(chroma, second, 0f)
        safeHue < 120f -> Triple(second, chroma, 0f)
        safeHue < 180f -> Triple(0f, chroma, second)
        safeHue < 240f -> Triple(0f, second, chroma)
        safeHue < 300f -> Triple(second, 0f, chroma)
        else -> Triple(chroma, 0f, second)
    }
    fun channel(value: Float): Long =
        ((value + match) * 255f).roundToInt().coerceIn(0, 255).toLong()
    return 0xFF000000L or
        (channel(red) shl 16) or
        (channel(green) shl 8) or
        channel(blue)
}

/**
 * رنگ‌های مشتق‌شده تأکید برای یک تم: خود رنگ، نسخه متنی آن روی
 * کارت و زمینه نرم، زمینه نرم چیپ و متن خوانا روی خود رنگ.
 */
data class DerivedAccentPalette(
    val kraftArgb: Long,
    val kraftDeepArgb: Long,
    val kraftSoftArgb: Long,
    val onKraftArgb: Long,
)

/**
 * مشتق‌سازی پالت تأکید از رنگ انتخابی کاربر برای تم روشن یا تیره.
 *
 * رنگ انتخابی تا جای ممکن عیناً می‌ماند؛ فقط وقتی روی کارت همان تم
 * کنتراست AA ندارد، با حفظ درجه و اشباع، روشنایی‌اش آن‌قدر جابه‌جا
 * می‌شود که خوانا شود (در تم روشن تیره‌تر و در تم تیره روشن‌تر).
 * لیمویی پیش‌فرض دقیقاً همان مقادیر همیشگی برنامه را می‌دهد تا
 * ظاهر فعلی هیچ کاربری بی‌دلیل عوض نشود.
 */
fun deriveAccentPalette(accentArgb: Long, dark: Boolean): DerivedAccentPalette {
    val accent = normalizeAccentArgb(accentArgb)
    if (accent == DEFAULT_ACCENT_ARGB) {
        return if (dark) {
            DerivedAccentPalette(
                kraftArgb = 0xFFC8F542L,
                kraftDeepArgb = 0xFFD9FF6AL,
                kraftSoftArgb = 0xFF26330FL,
                onKraftArgb = 0xFF111111L,
            )
        } else {
            DerivedAccentPalette(
                kraftArgb = 0xFF4D7C0FL,
                kraftDeepArgb = 0xFF3F6212L,
                kraftSoftArgb = 0xFFE9F5C8L,
                onKraftArgb = 0xFFFFFFFFL,
            )
        }
    }
    // سطح‌های کارت هر تم از پالت تم؛ رنگ تأکید باید روی هر دو خوانا باشد.
    val surface = if (dark) 0xFF151515L else 0xFFFFFFFFL
    val surface2 = if (dark) 0xFF1F1F1FL else 0xFFF3F4F6L
    val kraft = adjustLightnessForContrast(
        accentArgb = accent,
        backgroundArgb = listOf(surface, surface2),
        dark = dark,
    )
    val kraftSoft = blendArgb(
        foregroundArgb = kraft,
        backgroundArgb = surface,
        foregroundFraction = if (dark) 0.16 else 0.14,
    )
    // نسخه متنی باید روی زمینه نرم و هر دو سطح کارت هم خوانا بماند.
    val kraftDeep = adjustLightnessForContrast(
        accentArgb = accent,
        backgroundArgb = listOf(kraftSoft, surface, surface2),
        dark = dark,
    )
    return DerivedAccentPalette(
        kraftArgb = kraft,
        kraftDeepArgb = kraftDeep,
        kraftSoftArgb = kraftSoft,
        onKraftArgb = readableOnAccentArgb(kraft),
    )
}

/** ترکیب دو رنگ؛ برای زمینه نرم چیپ از رنگ تأکید و سطح کارت. */
private fun blendArgb(
    foregroundArgb: Long,
    backgroundArgb: Long,
    foregroundFraction: Double,
): Long {
    val fraction = foregroundFraction.coerceIn(0.0, 1.0)
    fun channel(shift: Int): Long {
        val foreground = (foregroundArgb shr shift) and 0xFF
        val background = (backgroundArgb shr shift) and 0xFF
        return (foreground * fraction + background * (1.0 - fraction))
            .roundToInt()
            .coerceIn(0, 255)
            .toLong()
    }
    return 0xFF000000L or
        (channel(16) shl 16) or
        (channel(8) shl 8) or
        channel(0)
}

/**
 * کمترین جابه‌جایی روشنایی (با درجه و اشباع ثابت) تا رنگ روی همه
 * زمینه‌های داده‌شده کنتراست AA بگیرد؛ حاشیه امن کوچک جلوی افت
 * کنتراست بعد از گرد شدن کانال‌ها به عدد صحیح را می‌گیرد.
 */
private fun adjustLightnessForContrast(
    accentArgb: Long,
    backgroundArgb: List<Long>,
    dark: Boolean,
): Long {
    val target = 4.55
    fun passes(argb: Long): Boolean =
        backgroundArgb.all { accentContrastRatio(argb, it) >= target }
    if (passes(accentArgb)) return accentArgb
    val hsl = accentHsl(accentArgb)
    var lightness = hsl.lightness
    if (dark) {
        var low = lightness
        var high = 1f
        repeat(28) {
            val middle = (low + high) / 2f
            val candidate =
                accentArgbFromHsl(hsl.hue, hsl.saturation, middle)
            if (passes(candidate)) high = middle else low = middle
        }
        lightness = high
    } else {
        var low = 0f
        var high = lightness
        repeat(28) {
            val middle = (low + high) / 2f
            val candidate =
                accentArgbFromHsl(hsl.hue, hsl.saturation, middle)
            if (passes(candidate)) low = middle else high = middle
        }
        lightness = low
    }
    var result = accentArgbFromHsl(hsl.hue, hsl.saturation, lightness)
    var steps = 0
    while (!passes(result) && steps < 40) {
        lightness = if (dark) {
            (lightness + 0.005f).coerceAtMost(1f)
        } else {
            (lightness - 0.005f).coerceAtLeast(0f)
        }
        result = accentArgbFromHsl(hsl.hue, hsl.saturation, lightness)
        steps++
    }
    return result
}
