package ir.ramin00542.boxmaking.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * سیستم طراحی «میز برش کارگاه»؛ دقیقاً همان توکن‌های نسخه وب (`globals.css`)
 * که کاربر پسندیده بود: زمینه کرافت گرم، سربرگ گرافیت تیره با هاله کهربایی،
 * کارت‌های منحنی ۲۸ تا ۳۲، دکمه و جستجوی قرصی، بدون ایموجی.
 */
object WorkshopColors {
    val Bg = Color(0xFFF5EFE3)
    val Surface = Color(0xFFFFFDF8)
    val Surface2 = Color(0xFFFAF3E6)
    val Ink = Color(0xFF2A2118)
    val Muted = Color(0xFF756552)
    val Line = Color(0xFFE6D9C2)
    val Kraft = Color(0xFFB57E35)
    val KraftDeep = Color(0xFF7D531F)
    val KraftSoft = Color(0xFFF6E8CF)
    val Danger = Color(0xFFA83A28)
    val Ok = Color(0xFF3F6D43)
    val Warn = Color(0xFF8F620D)
    val HeaderText = Color(0xFFF7EFE0)
    val HeaderSub = Color(0xFFDCCDB2)
    val HeaderButtonText = Color(0xFF4A351C)

    val KraftGradient: Brush = Brush.linearGradient(listOf(Color(0xFF96682A), Color(0xFF7D531F)))
    val DarkGradient: Brush = Brush.linearGradient(
        listOf(Color(0xFF3A2D1E), Color(0xFF2A2118), Color(0xFF4A351C)),
    )
    val CardGradient: Brush = Brush.linearGradient(listOf(Color(0xFFFFFDF8), Color(0xFFFAF1DE)))
    val HeaderButtonGradient: Brush = Brush.linearGradient(listOf(Color(0xFFF3DFBA), Color(0xFFE3C07E)))
    val AvatarGradient: Brush = Brush.linearGradient(listOf(Color(0xFFF3DFBA), Color(0xFFE0BA76)))
    val DangerGradient: Brush = Brush.linearGradient(listOf(Color(0xFFC04A33), Color(0xFF93301F)))
}

/**
 * اندازه‌های ثابت چیدمان؛ همه بخش‌ها از همین توکن‌ها می‌خوانند تا سربرگ،
 * جستجو، دکمه اقدام و ناوبری در هر سه بخش دقیقاً هم‌اندازه بمانند و متن
 * بلندتر هیچ کادری را بزرگ نکند.
 */
object WorkshopSizes {
    val ScreenPadding = 16.dp
    val HeaderHeight = 128.dp
    val HeaderActionWidth = 164.dp
    val HeaderActionHeight = 56.dp
    val SearchHeight = 72.dp
    val SectionGap = 14.dp
    val CardGap = 14.dp
    val EmptyStateHeight = 224.dp
    val BottomNavHeight = 84.dp
    val FieldHeight = 60.dp
}

private val LightColors = lightColorScheme(
    primary = WorkshopColors.KraftDeep,
    onPrimary = Color.White,
    primaryContainer = WorkshopColors.KraftSoft,
    onPrimaryContainer = WorkshopColors.HeaderButtonText,
    secondary = WorkshopColors.Muted,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEFE6D4),
    onSecondaryContainer = WorkshopColors.Ink,
    background = WorkshopColors.Bg,
    onBackground = WorkshopColors.Ink,
    surface = WorkshopColors.Surface,
    onSurface = WorkshopColors.Ink,
    surfaceVariant = WorkshopColors.Surface2,
    onSurfaceVariant = WorkshopColors.Muted,
    outline = WorkshopColors.Line,
    error = WorkshopColors.Danger,
    onError = Color.White,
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
 * تم برنامه؛ فونت وزیرمتن از ماژول app داده می‌شود (فایل فونت آنجاست)
 * و جهت چیدمان همیشه راست‌به‌چپ است.
 */
@Composable
fun BoxMakingTheme(
    fontFamily: FontFamily = FontFamily.Default,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = LightColors,
            shapes = AppShapes,
            typography = appTypography(fontFamily),
            content = content,
        )
    }
}
