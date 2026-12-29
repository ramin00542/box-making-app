package ir.ramin00542.boxmaking.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
 * سیستم طراحی «میز برش کارگاه»؛ دقیقاً همان توکن‌های نسخه وب (`globals.css`)
 * که کاربر پسندیده بود: زمینه کرافت گرم، سربرگ گرافیت تیره با هاله کهربایی،
 * کارت‌های منحنی ۲۸ تا ۳۲، دکمه و جستجوی قرصی، بدون ایموجی.
 *
 * رنگ‌های جاری برنامه. مقدارها state هستند تا با عوض‌شدن تم روشن/تیره
 * همه صفحه‌ها بدون بازسازی دستی دوباره رنگ بگیرند؛ [BoxMakingTheme]
 * قبل از نمایش محتوا پالت درست را اعمال می‌کند.
 */
object WorkshopColors {
    var Bg by mutableStateOf(Color(0xFFF5EFE3))
    var Surface by mutableStateOf(Color(0xFFFFFDF8))
    var Surface2 by mutableStateOf(Color(0xFFFAF3E6))
    var Ink by mutableStateOf(Color(0xFF2A2118))
    var Muted by mutableStateOf(Color(0xFF756552))
    var Line by mutableStateOf(Color(0xFFE6D9C2))
    var Kraft by mutableStateOf(Color(0xFFB57E35))
    var KraftDeep by mutableStateOf(Color(0xFF7D531F))
    var KraftSoft by mutableStateOf(Color(0xFFF6E8CF))
    var Danger by mutableStateOf(Color(0xFFA83A28))
    var Ok by mutableStateOf(Color(0xFF3F6D43))
    var Warn by mutableStateOf(Color(0xFF8F620D))
    // پس‌زمینه نرم چیپ‌های وضعیت؛ در تم تیره نسخه تیره همان رنگ‌هاست تا
    // متن روشن چیپ روی پس‌زمینه روشن ثابت نیفتد و خوانا بماند.
    var OkSoft by mutableStateOf(Color(0xFFE0EDD8))
    var WarnSoft by mutableStateOf(Color(0xFFF7E8C3))
    var DangerSoft by mutableStateOf(Color(0xFFF6DCD4))
    var NeutralSoft by mutableStateOf(Color(0xFFE9E2D4))
    // متن و آیکون روی گرادیان کرافت؛ در تم تیره گرادیان روشن‌تر است و
    // متن تیره کنتراست بیشتری از سفید دارد.
    var OnKraft by mutableStateOf(Color.White)
    val HeaderText = Color(0xFFF7EFE0)
    val HeaderSub = Color(0xFFDCCDB2)
    val HeaderButtonText = Color(0xFF4A351C)

    var KraftGradient by mutableStateOf(
        Brush.linearGradient(listOf(Color(0xFF96682A), Color(0xFF7D531F))),
    )
    val DarkGradient: Brush = Brush.linearGradient(
        listOf(Color(0xFF3A2D1E), Color(0xFF2A2118), Color(0xFF4A351C)),
    )
    var CardGradient by mutableStateOf(
        Brush.linearGradient(listOf(Color(0xFFFFFDF8), Color(0xFFFAF1DE))),
    )
    val HeaderButtonGradient: Brush =
        Brush.linearGradient(listOf(Color(0xFFF3DFBA), Color(0xFFE3C07E)))
    val AvatarGradient: Brush =
        Brush.linearGradient(listOf(Color(0xFFF3DFBA), Color(0xFFE0BA76)))
    val DangerGradient: Brush =
        Brush.linearGradient(listOf(Color(0xFFC04A33), Color(0xFF93301F)))

    private var paletteDark: Boolean? = null

    /** اعمال پالت روشن یا تیره؛ هویت کرافت و گرافیت در هر دو می‌ماند. */
    fun applyPalette(dark: Boolean) {
        // فقط هنگام تغییر تم؛ وگرنه گرادیان تازه در هر بازترکیب خواننده‌ها
        // را دوباره باطل می‌کند و حرکت تیک‌تیک می‌شود.
        if (paletteDark == dark) return
        paletteDark = dark
        if (dark) {
            Bg = Color(0xFF17120D)
            Surface = Color(0xFF241C14)
            Surface2 = Color(0xFF2E2418)
            Ink = Color(0xFFF3E9D7)
            Muted = Color(0xFFC4B096)
            Line = Color(0xFF4A3A28)
            Kraft = Color(0xFFD29A4A)
            KraftDeep = Color(0xFFE3B96F)
            KraftSoft = Color(0xFF3D2E1B)
            Danger = Color(0xFFE08A76)
            Ok = Color(0xFF9CC49A)
            Warn = Color(0xFFE3C07E)
            OkSoft = Color(0xFF2C3D2A)
            WarnSoft = Color(0xFF45351A)
            DangerSoft = Color(0xFF472A22)
            NeutralSoft = Color(0xFF352B20)
            OnKraft = Color(0xFF2A2118)
            KraftGradient = Brush.linearGradient(
                listOf(Color(0xFFB57E35), Color(0xFF96682A)),
            )
            CardGradient = Brush.linearGradient(
                listOf(Color(0xFF2A2118), Color(0xFF241C14)),
            )
        } else {
            Bg = Color(0xFFF5EFE3)
            Surface = Color(0xFFFFFDF8)
            Surface2 = Color(0xFFFAF3E6)
            Ink = Color(0xFF2A2118)
            Muted = Color(0xFF756552)
            Line = Color(0xFFE6D9C2)
            Kraft = Color(0xFFB57E35)
            KraftDeep = Color(0xFF7D531F)
            KraftSoft = Color(0xFFF6E8CF)
            Danger = Color(0xFFA83A28)
            Ok = Color(0xFF3F6D43)
            Warn = Color(0xFF8F620D)
            OkSoft = Color(0xFFE0EDD8)
            WarnSoft = Color(0xFFF7E8C3)
            DangerSoft = Color(0xFFF6DCD4)
            NeutralSoft = Color(0xFFE9E2D4)
            OnKraft = Color.White
            KraftGradient = Brush.linearGradient(
                listOf(Color(0xFF96682A), Color(0xFF7D531F)),
            )
            CardGradient = Brush.linearGradient(
                listOf(Color(0xFFFFFDF8), Color(0xFFFAF1DE)),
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
    val ScreenPadding = 16.dp
    val HeaderHeight = 128.dp
    val HeaderActionWidth = 132.dp
    val HeaderActionHeight = 56.dp
    val SearchHeight = 72.dp
    val SectionGap = 14.dp
    val CardGap = 14.dp
    val EmptyStateHeight = 224.dp
    val BottomNavHeight = 84.dp
    val FieldHeight = 60.dp
}

// رنگ‌های ثابت روشن؛ از WorkshopColors خوانده نمی‌شود چون آن پالت جاری
// (ممکن است تیره) را نگه می‌دارد و مقدار اشتباه در اسکیم روشن قفل می‌شد.
private val LightColors = lightColorScheme(
    primary = Color(0xFF7D531F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF6E8CF),
    onPrimaryContainer = Color(0xFF4A351C),
    secondary = Color(0xFF756552),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEFE6D4),
    onSecondaryContainer = Color(0xFF2A2118),
    background = Color(0xFFF5EFE3),
    onBackground = Color(0xFF2A2118),
    surface = Color(0xFFFFFDF8),
    onSurface = Color(0xFF2A2118),
    surfaceVariant = Color(0xFFFAF3E6),
    onSurfaceVariant = Color(0xFF756552),
    outline = Color(0xFFE6D9C2),
    error = Color(0xFFA83A28),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE3B96F),
    onPrimary = Color(0xFF2A2118),
    primaryContainer = Color(0xFF3D2E1B),
    onPrimaryContainer = Color(0xFFF3DFBA),
    secondary = Color(0xFFC4B096),
    onSecondary = Color(0xFF241C14),
    secondaryContainer = Color(0xFF2E2418),
    onSecondaryContainer = Color(0xFFF3E9D7),
    background = Color(0xFF17120D),
    onBackground = Color(0xFFF3E9D7),
    surface = Color(0xFF241C14),
    onSurface = Color(0xFFF3E9D7),
    surfaceVariant = Color(0xFF2E2418),
    onSurfaceVariant = Color(0xFFC4B096),
    outline = Color(0xFF4A3A28),
    error = Color(0xFFE08A76),
    onError = Color(0xFF2A2118),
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
