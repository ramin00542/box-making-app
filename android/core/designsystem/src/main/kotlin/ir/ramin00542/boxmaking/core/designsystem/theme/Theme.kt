package ir.ramin00542.boxmaking.core.designsystem.theme

import android.provider.Settings
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.DEFAULT_ACCENT_ARGB
import ir.ramin00542.boxmaking.core.common.deriveAccentPalette
import ir.ramin00542.boxmaking.core.common.ThemeMode

/**
 * سیستم طراحی «مشکی و سبز لیمویی» نمونه مرجع کاربر: پس‌زمینه مشکی
 * خالص و ساده، کارت‌های تخت ذغالی خیلی گرد با فاصله سخاوتمند، عنوان
 * کوچک وسط سربرگ، آیکون خطی مینیمال، دکمه بزرگ سبز تمام‌عرض‌پذیر و
 * ناوبری پایین شناور با تب فعال سبز، بدون ایموجی. در تم روشن
 * پس‌زمینه و کارت سفید و متن مشکی و خاکستری است و سبز فقط برای
 * تأکید و دکمه اصلی و بخش سود و وضعیت مثبت و نمودار می‌آید.
 *
 * رنگ‌های جاری برنامه. مقدارها state هستند تا با عوض‌شدن تم روشن/تیره
 * همه صفحه‌ها بدون بازسازی دستی دوباره رنگ بگیرند؛ [BoxMakingTheme]
 * قبل از نمایش محتوا پالت درست را اعمال می‌کند.
 */
object WorkshopColors {
    var Bg by mutableStateOf(Color(0xFFFFFFFF))
    var Surface by mutableStateOf(Color(0xFFFFFFFF))
    var Surface2 by mutableStateOf(Color(0xFFF3F4F6))
    var Ink by mutableStateOf(Color(0xFF111111))
    var Muted by mutableStateOf(Color(0xFF5B6472))
    var Line by mutableStateOf(Color(0xFFD9DEE6))
    // Kraft نام تاریخی توکن رنگ تأکید است؛ کاربر آن را از پالت
    // تنظیمات عوض می‌کند و مقدار هر تم نسخه خوانای همان رنگ است
    // (پیش‌فرض لیمویی: در تم تیره روشن با متن مشکی و در تم روشن
    // تیره‌تر با متن سفید) تا کنتراست AA در هر دو حفظ شود.
    var Kraft by mutableStateOf(Color(0xFF4D7C0F))
    var KraftDeep by mutableStateOf(Color(0xFF3F6212))
    var KraftSoft by mutableStateOf(Color(0xFFE9F5C8))
    var Danger by mutableStateOf(Color(0xFFB42318))
    var Ok by mutableStateOf(Color(0xFF047857))
    var Warn by mutableStateOf(Color(0xFF92400E))
    // پس‌زمینه نرم چیپ‌های وضعیت؛ در تم تیره نسخه تیره همان رنگ‌هاست تا
    // متن روشن چیپ روی پس‌زمینه روشن ثابت نیفتد و خوانا بماند. وضعیت‌ها
    // علاوه بر رنگ، برچسب و نقطه دارند و فقط به رنگ وابسته نیستند.
    var OkSoft by mutableStateOf(Color(0xFFD1FAE5))
    var WarnSoft by mutableStateOf(Color(0xFFFEF3C7))
    var DangerSoft by mutableStateOf(Color(0xFFFEE4E2))
    var NeutralSoft by mutableStateOf(Color(0xFFF3F4F6))
    var OnKraft by mutableStateOf(Color.White)

    // سطح مات طرح کاربر برای ناوبری و برگه‌ها و کارت برجسته: بدون
    // شیشه، بدون برق و گرادیان و شفافیت؛ همان کارت #151515 با حاشیه
    // #262626 در تم تیره و سفید با حاشیه خاکستری در تم روشن.
    var GlassSurface by mutableStateOf(Color(0xFFF7F8FA))
    /** سطح کاملاً مات برگه‌های انتخاب و منوهای کشویی؛ محتوای پشت برگه هرگز دیده نمی‌شود. */
    var SheetSurface by mutableStateOf(Color(0xFFFFFFFF))
    var GlassBorder by mutableStateOf(Color(0xE6C9D2DE))
    var GlassHighlight by mutableStateOf(Color(0xFFFFFFFF))
    val HeaderText = Color(0xFFF5F5F0)
    val HeaderSub = Color(0xFFC9D6B8)
    // متن روی دکمه سربرگ و آواتار؛ همراه رنگ تأکید عوض می‌شود تا
    // روی هر رنگ انتخابی خوانا بماند.
    var HeaderButtonText by mutableStateOf(Color(0xFF0A0F02))

    // سطح‌ها تخت و بدون گرادیان‌اند (طرح تأییدشده سبز و سیاه با
    // پس‌زمینه ساده)؛ براش‌ها فقط برای سازگاری کامپوننت‌های موجود
    // مانده‌اند و هر دو سرشان یک رنگ است.
    var KraftGradient by mutableStateOf(
        Brush.linearGradient(listOf(Color(0xFF4D7C0F), Color(0xFF4D7C0F))),
    )
    var DarkGradient: Brush by mutableStateOf(
        Brush.linearGradient(listOf(Color(0xFF111111), Color(0xFF111111))),
    )
    var CardGradient by mutableStateOf(
        Brush.linearGradient(listOf(Color(0xFFFFFFFF), Color(0xFFFFFFFF))),
    )
    var HeaderButtonGradient: Brush by mutableStateOf(
        Brush.linearGradient(listOf(Color(0xFFC8F542), Color(0xFFC8F542))),
    )
    var AvatarGradient: Brush by mutableStateOf(
        Brush.linearGradient(listOf(Color(0xFFC8F542), Color(0xFFC8F542))),
    )
    var DangerGradient: Brush by mutableStateOf(
        Brush.linearGradient(listOf(Color(0xFFB42318), Color(0xFFB42318))),
    )

    private var paletteKey: Pair<Boolean, Long>? = null

    /**
     * اعمال پالت روشن یا تیره با رنگ تأکید انتخابی کاربر؛ سطح‌ها و
     * رنگ‌های وضعیت ثابت‌اند و فقط خانواده Kraft از رنگ انتخابی
     * مشتق می‌شود تا دکمه اصلی و تب فعال و چیپ و نمودار و نوار
     * پیشرفت همه‌جا یکدست عوض شوند.
     */
    fun applyPalette(dark: Boolean, accentArgb: Long = DEFAULT_ACCENT_ARGB) {
        // فقط هنگام تغییر تم یا رنگ تأکید؛ وگرنه براش تازه در هر
        // بازترکیب خواننده‌ها را دوباره باطل می‌کند و حرکت تیک‌تیک می‌شود.
        val key = dark to accentArgb
        if (paletteKey == key) return
        paletteKey = key
        if (dark) {
            // پس‌زمینه اصلی مشکی طرح کاربر است و کارت #151515 با
            // حاشیه #262626 مستقیم روی آن می‌نشیند؛ هیچ قاب یا
            // کانتینری دور کل محتوای صفحه نیست.
            Bg = Color(0xFF000000)
            Surface = Color(0xFF151515)
            Surface2 = Color(0xFF1F1F1F)
            Ink = Color(0xFFF2F2F2)
            Muted = Color(0xFFA8A8A8)
            Line = Color(0xFF262626)
            Danger = Color(0xFFFF8A75)
            Ok = Color(0xFF34D399)
            Warn = Color(0xFFFFAD1F)
            OkSoft = Color(0xFF0C2B21)
            WarnSoft = Color(0xFF3A2A08)
            DangerSoft = Color(0xFF3D1D16)
            NeutralSoft = Color(0xFF262626)
            // سطح مات روی مشکی خالص، دقیقاً مثل عکس‌های طرح کاربر.
            GlassSurface = Color(0xFF151515)
            SheetSurface = Color(0xFF151515)
            GlassBorder = Color(0xFF262626)
            GlassHighlight = Color(0xFF151515)
            DarkGradient = Brush.linearGradient(
                listOf(Color(0xFF1E1E1E), Color(0xFF1E1E1E)),
            )
            CardGradient = Brush.linearGradient(
                listOf(Color(0xFF151515), Color(0xFF151515)),
            )
            DangerGradient = Brush.linearGradient(
                listOf(Color(0xFFB3402A), Color(0xFFB3402A)),
            )
        } else {
            Bg = Color(0xFFFFFFFF)
            Surface = Color(0xFFFFFFFF)
            Surface2 = Color(0xFFF3F4F6)
            Ink = Color(0xFF111111)
            Muted = Color(0xFF5B6472)
            Line = Color(0xFFD9DEE6)
            Danger = Color(0xFFB42318)
            Ok = Color(0xFF047857)
            Warn = Color(0xFF92400E)
            OkSoft = Color(0xFFD1FAE5)
            WarnSoft = Color(0xFFFEF3C7)
            DangerSoft = Color(0xFFFEE4E2)
            NeutralSoft = Color(0xFFF3F4F6)
            // سطح مات روشن با همان ساختار طرح کاربر.
            GlassSurface = Color(0xFFFFFFFF)
            SheetSurface = Color(0xFFFFFFFF)
            GlassBorder = Color(0xFFD9DEE6)
            GlassHighlight = Color(0xFFFFFFFF)
            DarkGradient = Brush.linearGradient(
                listOf(Color(0xFF111111), Color(0xFF111111)),
            )
            CardGradient = Brush.linearGradient(
                listOf(Color(0xFFFFFFFF), Color(0xFFFFFFFF)),
            )
            DangerGradient = Brush.linearGradient(
                listOf(Color(0xFFB42318), Color(0xFFB42318)),
            )
        }
        // خانواده رنگ تأکید از یک منبع: نسخه خوانای رنگ انتخابی
        // برای همین تم، با متن مشکی یا سفید بر اساس روشنایی خودش.
        val accent = deriveAccentPalette(accentArgb, dark)
        Kraft = Color(accent.kraftArgb)
        KraftDeep = Color(accent.kraftDeepArgb)
        KraftSoft = Color(accent.kraftSoftArgb)
        OnKraft = Color(accent.onKraftArgb)
        HeaderButtonText = OnKraft
        KraftGradient = Brush.linearGradient(listOf(Kraft, Kraft))
        HeaderButtonGradient = Brush.linearGradient(listOf(Kraft, Kraft))
        AvatarGradient = Brush.linearGradient(listOf(Kraft, Kraft))
    }
}

/** واحد پول انتخابی کاربر برای نمایش مبلغ‌ها در همه صفحه‌ها. */
val LocalCurrencyUnit = staticCompositionLocalOf { CurrencyUnit.TOMAN }

/** نوشتن مبلغ به حروف زیر فیلدهای مبلغ؛ از تنظیمات کاربر می‌آید. */
val LocalShowAmountInWords = staticCompositionLocalOf { true }

/** واحد حروف مبلغ (تومان یا ریال)؛ از تنظیمات کاربر می‌آید. */
val LocalAmountWordsUnit = staticCompositionLocalOf { CurrencyUnit.TOMAN }

/** نام کارگاه از تنظیمات، برای سربرگ فاکتور و صفحه تنظیمات. */
val LocalWorkshopName = staticCompositionLocalOf { "" }


/**
 * سیستم فاصله ثابت نسخه 0.10.6: یک حاشیه کناری صفحه و یک فاصله کارت
 * در همه پنج تب و فرم‌ها و جزئیات. فاصله‌های داخل کارت و چیپ و ردیف
 * هم از همین پلکان می‌خوانند تا فاصله سلیقه‌ای تازه ساخته نشود.
 */
object WorkshopSpacing {
    /** حاشیه کناری همه صفحه‌ها و فهرست‌ها و فرم‌ها. */
    val ScreenHorizontal: Dp = 16.dp

    /** فاصله بین کارت‌های یک فهرست یا بخش‌های یک فرم و جزئیات. */
    val CardGap: Dp = 12.dp

    /** پدینگ داخلی کارت‌ها. */
    val CardPadding: Dp = 16.dp

    /** فاصله محتوای داخل کارت و ردیف‌های هم‌خانواده. */
    val ContentGap: Dp = 10.dp

    /** فاصله ریز برچسب و چیپ و نقطه وضعیت. */
    val SmallGap: Dp = 8.dp

    /** تراز واحد شروع برچسب و راهنمای فیلد و عنوان بخش فرم. */
    val FieldLabelStart: Dp = 6.dp
}

/**
 * اندازه‌های ثابت چیدمان؛ همه بخش‌ها از همین توکن‌ها می‌خوانند تا سربرگ،
 * جستجو، دکمه اقدام و ناوبری در هر سه بخش دقیقاً هم‌اندازه بمانند و متن
 * بلندتر هیچ کادری را بزرگ نکند.
 */
object WorkshopSizes {
    // زبان نمونه مرجع: حاشیه صفحه سخاوتمند و فاصله کارت‌ها باز است تا
    // کارت‌های ذغالی روی مشکی خالص نفس بکشند.
    val ScreenPadding: Dp = WorkshopSpacing.ScreenHorizontal
    val HeaderHeight = 52.dp
    val HeaderVerticalPadding = 4.dp
    val HeaderActionWidth = 136.dp
    // دکمه‌های فرعی و فیلتر قرصی هدف لمسی ۴۸ دارند؛ دکمه اصلی نمونه
    // بزرگ‌تر است و توکن جدا دارد.
    val HeaderActionHeight = 48.dp

    /** ارتفاع دکمه اصلی و ذخیره؛ دکمه بزرگ سبز نمونه، تمام‌عرض‌پذیر. */
    val PrimaryButtonHeight = 52.dp
    val SearchHeight = 48.dp
    val SectionGap = 10.dp

    /**
     * سربرگ فشرده تب‌های اصلی: یک ردیف ۴۸dp بدون پدینگ عمودی اضافه؛
     * عنوان و زیرعنوان کنار هم در همان ردیف‌اند و دایره پروفایل و
     * جستجو با هدف لمسی ۴۸ داخلش جا می‌شوند. سربرگ فرم و جزئیات
     * همان [HeaderHeight] قبلی می‌ماند.
     */
    val CompactHeaderHeight = 48.dp

    /**
     * ارتفاع چیپ و دکمه قرصی فشرده بالای فهرست تب‌ها (پوشه، فیلتر
     * سریع، ستاره‌دارها، دوره و فیلتر حساب کارگاه)؛ حداقل هدف لمسی
     * ۴۴dp طراحی است و از دکمه فرعی ۴۸dp کوتاه‌تر است تا کارت اول
     * بالاتر دیده شود.
     */
    val CompactChipHeight = 44.dp

    /** چیپ خلاصه غیرقابل‌لمس (مانده کل و شمار سند)؛ لمسی نیست. */
    val CompactSummaryChipHeight = 34.dp

    /** فاصله ردیف‌های کادر بالای تب‌ها؛ از فاصله بخش‌ها تنگ‌تر است. */
    val CompactChromeGap: Dp = WorkshopSpacing.SmallGap
    val CardGap: Dp = WorkshopSpacing.CardGap

    /** شعاع کارت‌های تخت ذغالی نمونه؛ خیلی گرد و بدون سایه سنگین. */
    val CardRadius = 20.dp

    /** پدینگ داخلی کارت‌ها؛ فاصله سخاوتمند نمونه. */
    val CardPadding: Dp = WorkshopSpacing.CardPadding
    val EmptyStateHeight = 190.dp
    val BottomNavHeight = 56.dp
    val BottomNavHorizontalPadding = 14.dp
    val BottomNavBottomPadding = 10.dp
    val FieldHeight = 54.dp

    /**
     * پدینگ پایین اسکرول فهرست تب‌ها: منوی شناور پایین
     * (ارتفاع + فاصله از پایین) و دکمه + بالای آن (۵۲ ارتفاع و
     * ۱۰ فاصله) و ۱۶ فاصله امن؛ آخرین کارت کامل بالای هر دو
     * دیده می‌شود و محتوا پشت منو هم پس‌زمینه یکدست دارد.
     */
    val ListBottomPadding: Dp =
        BottomNavHeight + BottomNavBottomPadding + 78.dp
}

// رنگ‌های ثابت روشن؛ از WorkshopColors خوانده نمی‌شود چون آن پالت جاری
// (ممکن است تیره) را نگه می‌دارد و مقدار اشتباه در اسکیم روشن قفل می‌شد.
private val LightColors = lightColorScheme(
    primary = Color(0xFF4D7C0F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE9F5C8),
    onPrimaryContainer = Color(0xFF111111),
    secondary = Color(0xFF5B6472),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3F4F6),
    onSecondaryContainer = Color(0xFF111111),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF111111),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFF3F4F6),
    onSurfaceVariant = Color(0xFF5B6472),
    outline = Color(0xFFD9DEE6),
    error = Color(0xFFB42318),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFC8F542),
    onPrimary = Color(0xFF111111),
    primaryContainer = Color(0xFF26330F),
    onPrimaryContainer = Color(0xFFD9FF6A),
    secondary = Color(0xFFA8A8A8),
    onSecondary = Color(0xFF141414),
    secondaryContainer = Color(0xFF1F1F1F),
    onSecondaryContainer = Color(0xFFF2F2F2),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF2F2F2),
    surface = Color(0xFF151515),
    onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xFF1F1F1F),
    onSurfaceVariant = Color(0xFFA8A8A8),
    outline = Color(0xFF262626),
    error = Color(0xFFFF8A75),
    onError = Color(0xFF141414),
)

/** گوشه‌های نرم و منحنی در همه‌جا؛ کارت‌ها بزرگ‌ترین شعاع را دارند. */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private fun appTypography(fontFamily: FontFamily): Typography {
    val base = Typography()
    return Typography(
    displayLarge = base.displayLarge.copy(fontFamily = fontFamily),
    displayMedium = base.displayMedium.copy(fontFamily = fontFamily),
    displaySmall = base.displaySmall.copy(fontFamily = fontFamily),
    headlineLarge = base.headlineLarge.copy(fontFamily = fontFamily),
    headlineSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, lineHeight = 25.sp),
    labelSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, lineHeight = 16.sp),
    headlineMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, lineHeight = 25.sp),
    titleLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, lineHeight = 23.sp),
    titleMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 21.sp),
    titleSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 13.5.sp, lineHeight = 21.sp),
    bodyMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 12.5.sp, lineHeight = 19.sp),
    bodySmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, lineHeight = 19.sp),
    labelMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 18.sp),
    )
}

/**
 * تم برنامه؛ فونت وزیرمتن از ماژول app داده می‌شود (فایل فونت در همین ماژول است)،
 * جهت چیدمان همیشه راست‌به‌چپ است و تم روشن/تیره/سیستم از تنظیمات می‌آید.
 */
@Composable
fun BoxMakingTheme(
    fontFamily: FontFamily = FontFamily.Default,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentColorArgb: Long = DEFAULT_ACCENT_ARGB,
    currencyUnit: CurrencyUnit = CurrencyUnit.TOMAN,
    showAmountInWords: Boolean = true,
    amountWordsUnit: CurrencyUnit = CurrencyUnit.TOMAN,
    workshopName: String = "",
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    WorkshopColors.applyPalette(dark, accentColorArgb)
    // حرکت کاهش‌یافته سیستم: مقیاس انیمیشن صفر یعنی کاربر حرکت را در
    // تنظیمات اندروید خاموش کرده؛ مشخصات حرکت برنامه فوری می‌شوند.
    val context = LocalContext.current
    val reducedMotion = remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
    SideEffect { WorkshopMotion.reducedMotion = reducedMotion }
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalCurrencyUnit provides currencyUnit,
        LocalShowAmountInWords provides showAmountInWords,
        LocalAmountWordsUnit provides amountWordsUnit,
        LocalWorkshopName provides workshopName,
    ) {
        MaterialTheme(
            // رنگ اصلی متریال هم از همان رنگ تأکید انتخابی می‌آید تا
            // کامپوننت‌های پیش‌فرض (اسلایدر و نشانگر و مانندشان) از
            // بقیه برنامه جدا نیفتند.
            colorScheme = (if (dark) DarkColors else LightColors).copy(
                primary = WorkshopColors.Kraft,
                onPrimary = WorkshopColors.OnKraft,
                primaryContainer = WorkshopColors.KraftSoft,
                onPrimaryContainer = WorkshopColors.KraftDeep,
            ),
            shapes = AppShapes,
            typography = appTypography(fontFamily),
        ) {
            // رنگ پیش‌فرض متن و آیکون از پالت جاری؛ بدون این، هر Text
            // بدون رنگ صریح مشکی می‌ماند و در تم تیره دیده نمی‌شد
            // (مثل عنوان حالت خالی فهرست‌ها).
            CompositionLocalProvider(
                LocalContentColor provides WorkshopColors.Ink,
                content = content,
            )
        }
    }
}
