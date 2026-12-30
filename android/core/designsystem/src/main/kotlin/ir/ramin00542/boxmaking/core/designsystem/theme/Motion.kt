package ir.ramin00542.boxmaking.core.designsystem.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/**
 * زبان حرکت برنامه. منحنی دقیق Carbon که کاربر از تست تعاملی انتخاب کرد:
 * cubic-bezier(0.2, 0, 0, 1) — شروع سریع و فرود بسیار نرم، بدون پرش.
 * همه گذار صفحه و برگه و نشان و باز و بسته شدن بخش‌ها از همین توکن
 * می‌خوانند تا نرمی حرکت در کل برنامه یکی باشد. جایی که حس فنری لازم
 * است (بازخورد لمس، نشان انتخاب‌گر) فنر تنظیم‌شده همین‌جا تعریف شده.
 */
object WorkshopMotion {
    /** منحنی دقیق Carbon: cubic-bezier(0.2, 0, 0, 1). */
    val CarbonEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /**
     * حرکت کاهش‌یافته سیستم (مقیاس انیمیشن صفر در تنظیمات اندروید)؛
     * [BoxMakingTheme] آن را می‌خواند و همه مشخصات حرکت این‌جا در آن
     * حالت فوری می‌شوند تا صفحه و جستجو و رقم‌ها بدون حرکت عوض شوند.
     */
    var reducedMotion by mutableStateOf(false)

    private fun <T> spec(durationMillis: Int): FiniteAnimationSpec<T> =
        if (reducedMotion) {
            tween(durationMillis = 0, easing = CarbonEasing)
        } else {
            tween(durationMillis = durationMillis, easing = CarbonEasing)
        }

    /** گذار صفحه و برگه پایینی. */
    fun <T> pageSpec(): FiniteAnimationSpec<T> =
        spec(240)

    /** برگشت صفحه و بستن برگه؛ کمی سریع‌تر از ورود. */
    fun <T> pageExitSpec(): FiniteAnimationSpec<T> =
        spec(220)

    /** جابه‌جایی نشان ناوبری و انتخاب‌گر لغزان. */
    fun <T> indicatorSpec(): FiniteAnimationSpec<T> =
        spec(300)

    /** باز و بسته شدن بخش‌ها و چرخش نشان‌ها. */
    fun <T> sectionSpec(): FiniteAnimationSpec<T> =
        spec(260)

    /** غلتش رقم‌های مبلغ؛ نه آن‌قدر کند که خواندن را عقب بیندازد. */
    fun <T> digitSpec(): FiniteAnimationSpec<T> =
        spec(420)

    /** جا باز کردن ردیف‌های فاکتور هنگام کشیدن. */
    fun <T> reorderSpec(): FiniteAnimationSpec<T> = spec(240)

    /**
     * فنر بازخورد لمس و کلیدها: کمی جهش نرم دارد ولی تکان نمی‌خورد؛
     * فقط روی مقیاس و جابه‌جایی گرافیکی اعمال می‌شود تا لگ نگیرد.
     */
    fun <T> pressSpring(): FiniteAnimationSpec<T> =
        if (reducedMotion) spec(0) else spring(dampingRatio = 0.72f, stiffness = 520f)

    /** فنر نشان انتخاب‌گر تنظیمات؛ فرود نرم با جهش بسیار کم. */
    fun <T> selectorSpring(): FiniteAnimationSpec<T> =
        if (reducedMotion) spec(0) else spring(dampingRatio = 0.82f, stiffness = 420f)
}
