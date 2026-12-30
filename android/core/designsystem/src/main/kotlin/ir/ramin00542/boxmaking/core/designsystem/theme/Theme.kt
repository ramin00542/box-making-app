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
    // Kraft نام تاریخی توکن رنگ اصلی است؛ از نسخه 0.9.3 مقدارش سبز است:
    // در تم تیره سبز لیمویی روشن با متن مشکی و در تم روشن سبز تیره‌تر
    // با متن سفید تا کنتراست AA در هر دو حفظ شود.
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

    // سطح شیشه‌ای ملایم نسخه 0.10.3 برای سربرگ و ناوبری و برگه انتخاب
    // و کارت برجسته: تقریباً مات است (آلفای بالا) تا متن اصلی و فرعی
    // روی رنگ مرکب آن با پس‌زمینه در هر دو تم کنتراست AA داشته باشند و
    // عنوان پشت جستجو خوانده نشود. حس شیشه از گرادیان عمودی ملایم
    // GlassHighlight در لبه بالا به GlassSurface و مرز روشن و سایه نرم
    // کم می‌آید؛ تاری (blur) ندارد تا لگ و سنگینی نیاورد.
    var GlassSurface by mutableStateOf(Color(0xFFF7F8FA))
    /** سطح کاملاً مات برگه‌های انتخاب و منوهای کشویی؛ محتوای پشت برگه هرگز دیده نمی‌شود. */
    var SheetSurface by mutableStateOf(Color(0xFFFFFFFF))
    var GlassBorder by mutableStateOf(Color(0xE6C9D2DE))
    var GlassHighlight by mutableStateOf(Color(0xFFFFFFFF))
    val HeaderText = Color(0xFFF5F5F0)
    val HeaderSub = Color(0xFFC9D6B8)
    val HeaderButtonText = Color(0xFF0A0F02)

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

    private var paletteDark: Boolean? = null

    /** اعمال پالت روشن یا تیره؛ هویت مشکی و سبز لیمویی در هر دو می‌ماند. */
    fun applyPalette(dark: Boolean) {
        // فقط هنگام تغییر تم؛ وگرنه براش تازه در هر بازترکیب خواننده‌ها
        // را دوباره باطل می‌کند و حرکت تیک‌تیک می‌شود.
        if (paletteDark == dark) return
        paletteDark = dark
        if (dark) {
            // مثل عکس مرجع: پس‌زمینه کاملاً مشکی و ساده، کارت ذغالی
            // گرد، سبز لیمویی برای دکمه و چیپ انتخاب‌شده و تب فعال
            // با متن مشکی روی آن.
            Bg = Color(0xFF000000)
            Surface = Color(0xFF141414)
            Surface2 = Color(0xFF1E1E1E)
            Ink = Color(0xFFF5F5F0)
            Muted = Color(0xFFA8A8A0)
            Line = Color(0xFF2E2E2E)
            Kraft = Color(0xFFC8F542)
            KraftDeep = Color(0xFFD9FF6A)
            KraftSoft = Color(0xFF26330F)
            Danger = Color(0xFFFF8A75)
            Ok = Color(0xFF34D399)
            Warn = Color(0xFFFFB020)
            OkSoft = Color(0xFF0C2B21)
            WarnSoft = Color(0xFF3A2A08)
            DangerSoft = Color(0xFF3D1D16)
            NeutralSoft = Color(0xFF262626)
            OnKraft = Color(0xFF0A0F02)
            // شیشه روی مشکی خالص: ذغالی کمی روشن‌تر از کارت با هایلایت
            // لبه بالا و مرز سفید کم‌آلفا؛ آلفای بالا خوانایی متن روشن
            // و خاکستری را روی آن حفظ می‌کند.
            GlassSurface = Color(0xFF1D1D1D)
            SheetSurface = Color(0xFF1A1A1A)
            GlassBorder = Color(0x59FFFFFF)
            GlassHighlight = Color(0xFF2B2B2B)
            KraftGradient = Brush.linearGradient(
                listOf(Color(0xFFC8F542), Color(0xFFC8F542)),
            )
            DarkGradient = Brush.linearGradient(
                listOf(Color(0xFF1E1E1E), Color(0xFF1E1E1E)),
            )
            CardGradient = Brush.linearGradient(
                listOf(Color(0xFF141414), Color(0xFF141414)),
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
            Kraft = Color(0xFF4D7C0F)
            KraftDeep = Color(0xFF3F6212)
            KraftSoft = Color(0xFFE9F5C8)
            Danger = Color(0xFFB42318)
            Ok = Color(0xFF047857)
            Warn = Color(0xFF92400E)
            OkSoft = Color(0xFFD1FAE5)
            WarnSoft = Color(0xFFFEF3C7)
            DangerSoft = Color(0xFFFEE4E2)
            NeutralSoft = Color(0xFFF3F4F6)
            OnKraft = Color.White
            // شیشه روی سفید: سفید تقریباً مات با ته‌رنگ خاکستری خیلی
            // روشن و مرز خاکستری روشن؛ سبز در سطح شیشه نمی‌آید و متن
            // مشکی و خاکستری روی آن خوانا می‌ماند.
            GlassSurface = Color(0xFFF7F8FA)
            SheetSurface = Color(0xFFFFFFFF)
            GlassBorder = Color(0xE6C9D2DE)
            GlassHighlight = Color(0xFFFFFFFF)
            KraftGradient = Brush.linearGradient(
                listOf(Color(0xFF4D7C0F), Color(0xFF4D7C0F)),
            )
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
        HeaderButtonGradient = Brush.linearGradient(
            listOf(Color(0xFFC8F542), Color(0xFFC8F542)),
        )
        AvatarGradient = Brush.linearGradient(
            listOf(Color(0xFFC8F542), Color(0xFFC8F542)),
        )
    }
}

/** واحد پول انتخابی کاربر برای نمایش مبلغ‌ها در همه صفحه‌ها. */
val LocalCurrencyUnit = staticCompositionLocalOf { CurrencyUnit.TOMAN }

/** نام کارگاه از تنظیمات، برای سربرگ فاکتور و صفحه تنظیمات. */
val LocalWorkshopName = staticCompositionLocalOf { "" }


/**
 * سیستم فاصله ثابت نسخه 0.10.6: یک حاشیه کناری صفحه و یک فاصله کارت
 * در همه پنج تب و فرم‌ها و جزئیات. فاصله‌های داخل کارت و چیپ و ردیف
 * هم از همین پلکان می‌خوانند تا فاصله سلیقه‌ای تازه ساخته نشود.
 */
object WorkshopSpacing {
    /** حاشیه کناری همه صفحه‌ها و فهرست‌ها و فرم‌ها. */
    val ScreenHorizontal: Dp = 20.dp

    /** فاصله بین کارت‌های یک فهرست یا بخش‌های یک فرم و جزئیات. */
    val CardGap: Dp = 16.dp

    /** پدینگ داخلی کارت‌ها. */
    val CardPadding: Dp = 22.dp

    /** فاصله محتوای داخل کارت و ردیف‌های هم‌خانواده. */
    val ContentGap: Dp = 12.dp

    /** فاصله ریز برچسب و چیپ و نقطه وضعیت. */
    val SmallGap: Dp = 8.dp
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
    val HeaderHeight = 56.dp
    val HeaderVerticalPadding = 4.dp
    val HeaderActionWidth = 136.dp
    // دکمه‌های فرعی و فیلتر قرصی هدف لمسی ۴۸ دارند؛ دکمه اصلی نمونه
    // بزرگ‌تر است و توکن جدا دارد.
    val HeaderActionHeight = 48.dp

    /** ارتفاع دکمه اصلی و ذخیره؛ دکمه بزرگ سبز نمونه، تمام‌عرض‌پذیر. */
    val PrimaryButtonHeight = 58.dp
    val SearchHeight = 50.dp
    val SectionGap = 14.dp
    val CardGap: Dp = WorkshopSpacing.CardGap

    /** شعاع کارت‌های تخت ذغالی نمونه؛ خیلی گرد و بدون سایه سنگین. */
    val CardRadius = 28.dp

    /** پدینگ داخلی کارت‌ها؛ فاصله سخاوتمند نمونه. */
    val CardPadding: Dp = WorkshopSpacing.CardPadding
    val EmptyStateHeight = 224.dp
    val BottomNavHeight = 58.dp
    val BottomNavHorizontalPadding = 16.dp
    val BottomNavBottomPadding = 12.dp
    val FieldHeight = 60.dp

    /** پدینگ پایین فهرست تب‌ها؛ دکمه + شناور روی آخرین کارت نمی‌نشیند. */
    val ListBottomPadding = 88.dp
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
    onPrimary = Color(0xFF0A0F02),
    primaryContainer = Color(0xFF26330F),
    onPrimaryContainer = Color(0xFFD9FF6A),
    secondary = Color(0xFFA8A8A0),
    onSecondary = Color(0xFF141414),
    secondaryContainer = Color(0xFF1E1E1E),
    onSecondaryContainer = Color(0xFFF5F5F0),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF5F5F0),
    surface = Color(0xFF141414),
    onSurface = Color(0xFFF5F5F0),
    surfaceVariant = Color(0xFF1E1E1E),
    onSurfaceVariant = Color(0xFFA8A8A0),
    outline = Color(0xFF2E2E2E),
    error = Color(0xFFFF8A75),
    onError = Color(0xFF141414),
)

/** گوشه‌های نرم و منحنی در همه‌جا؛ کارت‌ها بزرگ‌ترین شعاع را دارند. */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

private fun appTypography(fontFamily: FontFamily): Typography {
    val base = Typography()
    return Typography(
    displayLarge = base.displayLarge.copy(fontFamily = fontFamily),
    displayMedium = base.displayMedium.copy(fontFamily = fontFamily),
    displaySmall = base.displaySmall.copy(fontFamily = fontFamily),
    headlineLarge = base.headlineLarge.copy(fontFamily = fontFamily),
    headlineSmall = base.headlineSmall.copy(fontFamily = fontFamily),
    labelSmall = base.labelSmall.copy(fontFamily = fontFamily),
    headlineMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, lineHeight = 38.sp),
    titleLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 21.sp, lineHeight = 32.sp),
    titleMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 27.sp),
    titleSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 24.sp),
    bodyLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 27.sp),
    bodyMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 23.sp),
    bodySmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 12.5.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 22.sp),
    labelMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, lineHeight = 19.sp),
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
    currencyUnit: CurrencyUnit = CurrencyUnit.TOMAN,
    workshopName: String = "",
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    WorkshopColors.applyPalette(dark)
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
        LocalWorkshopName provides workshopName,
    ) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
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
