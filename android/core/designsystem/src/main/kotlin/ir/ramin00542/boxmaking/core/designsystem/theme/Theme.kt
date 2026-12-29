package ir.ramin00542.boxmaking.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * هویت ظاهری «میز برش کارگاه» که کاربر پسندیده: گرافیت گرم و کهربایی کرافت،
 * فرم‌های منحنی با گوشه‌های نرم بزرگ، بدون ایموجی و با آیکون Material.
 * فونت وزیرمتن در قدم بعدی به‌صورت فایل داخل برنامه اضافه می‌شود؛ فعلاً فونت
 * سیستم استفاده می‌شود تا این قدم بدون فایل باینری اضافه ساخته شود.
 */
private val Graphite = Color(0xFF2B2622)
private val GraphiteSoft = Color(0xFF4A423A)
private val KraftAmber = Color(0xFFD98E32)
private val KraftAmberDark = Color(0xFFB96F1B)
private val PaperWarm = Color(0xFFFAF5EE)
private val CardWarm = Color(0xFFFFFCF7)
private val InkWarm = Color(0xFF241E19)

private val LightColors = lightColorScheme(
    primary = KraftAmberDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF7E3C8),
    onPrimaryContainer = Graphite,
    secondary = GraphiteSoft,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE4D8),
    onSecondaryContainer = Graphite,
    background = PaperWarm,
    onBackground = InkWarm,
    surface = CardWarm,
    onSurface = InkWarm,
    surfaceVariant = Color(0xFFF1E8DB),
    onSurfaceVariant = GraphiteSoft,
    outline = Color(0xFFCBBBA6),
    error = Color(0xFFB3261E),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = KraftAmber,
    onPrimary = Graphite,
    primaryContainer = Color(0xFF5C3D17),
    onPrimaryContainer = Color(0xFFF7E3C8),
    secondary = Color(0xFFD8C9B4),
    onSecondary = Graphite,
    secondaryContainer = GraphiteSoft,
    onSecondaryContainer = Color(0xFFEDE4D8),
    background = Color(0xFF171310),
    onBackground = Color(0xFFF3EAE0),
    surface = Color(0xFF221C17),
    onSurface = Color(0xFFF3EAE0),
    surfaceVariant = Color(0xFF332A22),
    onSurfaceVariant = Color(0xFFD8C9B4),
    outline = Color(0xFF6B5B4A),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
)

/** گوشه‌های نرم و منحنی در همه‌جا؛ کارت‌ها بزرگ‌ترین شعاع را دارند. */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 36.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 30.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 26.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 16.sp,
        lineHeight = 26.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 14.sp,
        lineHeight = 23.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 22.sp,
    ),
)

@Composable
fun BoxMakingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // برنامه فارسی و راست‌چین است؛ جهت چیدمان همیشه راست‌به‌چپ می‌ماند.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            shapes = AppShapes,
            typography = AppTypography,
            content = content,
        )
    }
}
