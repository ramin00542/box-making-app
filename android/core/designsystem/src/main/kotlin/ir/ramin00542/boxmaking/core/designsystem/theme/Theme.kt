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
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.ThemeMode

/**
 * سیستم طراحی «میز برش کارگاه» با پالت «سیاه و طلایی» که کاربر از گالری
 * طراحی انتخاب کرد: زمینه عاجی گرم، سربرگ و ناوبری مشکی عمیق با هاله طلایی،
 * کارت‌های منحنی ۲۸ تا ۳۲، دکمه و جستجوی قرصی، بدون ایموجی.
 *
 * رنگ‌های جاری برنامه. مقدارها state هستند تا با عوض‌شدن تم روشن/تیره
 * همه صفحه‌ها بدون بازسازی دستی دوباره رنگ بگیرند؛ [BoxMakingTheme]
 * قبل از نمایش محتوا پالت درست را اعمال می‌کند.
 */
object WorkshopColors {
    var Bg by mutableStateOf(Color(0xFFF8F4EC))
    var Surface by mutableStateOf(Color(0xFFFFFDF7))
    var Surface2 by mutableStateOf(Color(0xFFF3EBDA))
    var Ink by mutableStateOf(Color(0xFF171410))
    var Muted by mutableStateOf(Color(0xFF6B6252))
    var Line by mutableStateOf(Color(0xFFE3D5B8))
    var Kraft by mutableStateOf(Color(0xFFA67C1A))
    var KraftDeep by mutableStateOf(Color(0xFF7A5A06))
    var KraftSoft by mutableStateOf(Color(0xFFF6EBCB))
    var Danger by mutableStateOf(Color(0xFFA63A2A))
    var Ok by mutableStateOf(Color(0xFF3E6B3A))
    var Warn by mutableStateOf(Color(0xFF8A5A00))
    // پس‌زمینه نرم چیپ‌های وضعیت؛ در تم تیره نسخه تیره همان رنگ‌هاست تا
    // متن روشن چیپ روی پس‌زمینه روشن ثابت نیفتد و خوانا بماند.
    var OkSoft by mutableStateOf(Color(0xFFDFEAD6))
    var WarnSoft by mutableStateOf(Color(0xFFF7E7BE))
    var DangerSoft by mutableStateOf(Color(0xFFF6DCD2))
    var NeutralSoft by mutableStateOf(Color(0xFFECE4D2))
    // متن و آیکون روی گرادیان طلایی؛ در تم تیره گرادیان روشن‌تر است و
    // متن تیره کنتراست بیشتری از سفید دارد.
    var OnKraft by mutableStateOf(Color.White)
    val HeaderText = Color(0xFFF9F1DC)
    val HeaderSub = Color(0xFFDCC99E)
    val HeaderButtonText = Color(0xFF2A2008)

    var KraftGradient by mutableStateOf(
        Brush.linearGradient(listOf(Color(0xFF8F6B10), Color(0xFF7A5A06))),
    )
    val DarkGradient: Brush = Brush.linearGradient(
        listOf(Color(0xFF211D16), Color(0xFF171410), Color(0xFF2A2008)),
    )
    var CardGradient by mutableStateOf(
        Brush.linearGradient(listOf(Color(0xFFFFFDF7), Color(0xFFF6EDD8))),
    )
    val HeaderButtonGradient: Brush =
        Brush.linearGradient(listOf(Color(0xFFF0D98C), Color(0xFFD9B64F)))
    val AvatarGradient: Brush =
        Brush.linearGradient(listOf(Color(0xFFF0D98C), Color(0xFFD9B64F)))
    val DangerGradient: Brush =
        Brush.linearGradient(listOf(Color(0xFFB54434), Color(0xFF8C2E20)))

    private var paletteDark: Boolean? = null

    /** اعمال پالت روشن یا تیره؛ هویت سیاه و طلایی در هر دو می‌ماند. */
    fun applyPalette(dark: Boolean) {
        // فقط هنگام تغییر تم؛ وگرنه گرادیان تازه در هر بازترکیب خواننده‌ها
        // را دوباره باطل می‌کند و حرکت تیک‌تیک می‌شود.
        if (paletteDark == dark) return
        paletteDark = dark
        if (dark) {
            Bg = Color(0xFF0D0C0A)
            Surface = Color(0xFF1B1915)
            Surface2 = Color(0xFF26221B)
            Ink = Color(0xFFF5EDD8)
            Muted = Color(0xFFC9BBA0)
            Line = Color(0xFF4A3F28)
            Kraft = Color(0xFFD9B64F)
            KraftDeep = Color(0xFFEBCB7A)
            KraftSoft = Color(0xFF332A16)
            Danger = Color(0xFFE89A86)
            Ok = Color(0xFFA8C69A)
            Warn = Color(0xFFD9B64F)
            OkSoft = Color(0xFF27351F)
            WarnSoft = Color(0xFF3D2F12)
            DangerSoft = Color(0xFF43261E)
            NeutralSoft = Color(0xFF2B261D)
            OnKraft = Color(0xFF171410)
            KraftGradient = Brush.linearGradient(
                listOf(Color(0xFFE3C56A), Color(0xFFC9A227)),
            )
            CardGradient = Brush.linearGradient(
                listOf(Color(0xFF171410), Color(0xFF1B1915)),
            )
        } else {
            Bg = Color(0xFFF8F4EC)
            Surface = Color(0xFFFFFDF7)
            Surface2 = Color(0xFFF3EBDA)
            Ink = Color(0xFF171410)
            Muted = Color(0xFF6B6252)
            Line = Color(0xFFE3D5B8)
            Kraft = Color(0xFFA67C1A)
            KraftDeep = Color(0xFF7A5A06)
            KraftSoft = Color(0xFFF6EBCB)
            Danger = Color(0xFFA63A2A)
            Ok = Color(0xFF3E6B3A)
            Warn = Color(0xFF8A5A00)
            OkSoft = Color(0xFFDFEAD6)
            WarnSoft = Color(0xFFF7E7BE)
            DangerSoft = Color(0xFFF6DCD2)
            NeutralSoft = Color(0xFFECE4D2)
            OnKraft = Color.White
            KraftGradient = Brush.linearGradient(
                listOf(Color(0xFF8F6B10), Color(0xFF7A5A06)),
            )
            CardGradient = Brush.linearGradient(
                listOf(Color(0xFFFFFDF7), Color(0xFFF6EDD8)),
            )
        }
    }
}

/** واحد پول انتخابی کاربر برای نمایش مبلغ‌ها در همه صفحه‌ها. */
val LocalCurrencyUnit = staticCompositionLocalOf { CurrencyUnit.TOMAN }

/** نام کارگاه از تنظیمات، برای سربرگ فاکتور و صفحه تنظیمات. */
val LocalWorkshopName = staticCompositionLocalOf { "" }

/**
 * اندازه‌های ثابت چیدمان؛ همه بخش‌ها از همین توکن‌ها می‌خوانند تا سربرگ،
 * جستجو، دکمه اقدام و ناوبری در هر سه بخش دقیقاً هم‌اندازه بمانند و متن
 * بلندتر هیچ کادری را بزرگ نکند.
 */
object WorkshopSizes {
    val ScreenPadding = 12.dp
    val HeaderHeight = 56.dp
    val HeaderVerticalPadding = 4.dp
    val HeaderActionWidth = 136.dp
    // دکمه‌های قرصی هدف لمسی ۴۸ دارند؛ سربرگ فشرده دست نمی‌خورد چون
    // این دکمه‌ها دیگر داخل سربرگ نیستند.
    val HeaderActionHeight = 48.dp
    val SearchHeight = 50.dp
    val SectionGap = 8.dp
    val CardGap = 10.dp
    val EmptyStateHeight = 224.dp
    val BottomNavHeight = 58.dp
    val BottomNavHorizontalPadding = 10.dp
    val BottomNavBottomPadding = 6.dp
    val FieldHeight = 60.dp

    /** پدینگ پایین فهرست تب‌ها؛ دکمه + شناور روی آخرین کارت نمی‌نشیند. */
    val ListBottomPadding = 76.dp
}

// رنگ‌های ثابت روشن؛ از WorkshopColors خوانده نمی‌شود چون آن پالت جاری
// (ممکن است تیره) را نگه می‌دارد و مقدار اشتباه در اسکیم روشن قفل می‌شد.
private val LightColors = lightColorScheme(
    primary = Color(0xFF7A5A06),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF6EBCB),
    onPrimaryContainer = Color(0xFF2A2008),
    secondary = Color(0xFF6B6252),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF0E6CE),
    onSecondaryContainer = Color(0xFF171410),
    background = Color(0xFFF8F4EC),
    onBackground = Color(0xFF171410),
    surface = Color(0xFFFFFDF7),
    onSurface = Color(0xFF171410),
    surfaceVariant = Color(0xFFF3EBDA),
    onSurfaceVariant = Color(0xFF6B6252),
    outline = Color(0xFFE3D5B8),
    error = Color(0xFFA63A2A),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFEBCB7A),
    onPrimary = Color(0xFF171410),
    primaryContainer = Color(0xFF332A16),
    onPrimaryContainer = Color(0xFFF0D98C),
    secondary = Color(0xFFC9BBA0),
    onSecondary = Color(0xFF1B1915),
    secondaryContainer = Color(0xFF26221B),
    onSecondaryContainer = Color(0xFFF5EDD8),
    background = Color(0xFF0D0C0A),
    onBackground = Color(0xFFF5EDD8),
    surface = Color(0xFF1B1915),
    onSurface = Color(0xFFF5EDD8),
    surfaceVariant = Color(0xFF26221B),
    onSurfaceVariant = Color(0xFFC9BBA0),
    outline = Color(0xFF4A3F28),
    error = Color(0xFFE89A86),
    onError = Color(0xFF171410),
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
 * تم برنامه؛ فونت وزیرمتن از ماژول app داده می‌شود (فایل فونت آنجاست)،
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
