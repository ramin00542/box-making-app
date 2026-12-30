package ir.ramin00542.boxmaking.core.designsystem.theme

import androidx.compose.animation.core.CubicBezierEasing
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

    /** گذار صفحه و برگه پایینی. */
    fun <T> pageSpec(): FiniteAnimationSpec<T> =
        tween(durationMillis = 300, easing = CarbonEasing)

    /** برگشت صفحه و بستن برگه؛ کمی سریع‌تر از ورود. */
    fun <T> pageExitSpec(): FiniteAnimationSpec<T> =
        tween(durationMillis = 280, easing = CarbonEasing)

    /** جابه‌جایی نشان ناوبری و انتخاب‌گر لغزان. */
    fun <T> indicatorSpec(): FiniteAnimationSpec<T> =
        tween(durationMillis = 340, easing = CarbonEasing)

    /** باز و بسته شدن بخش‌ها و چرخش نشان‌ها. */
    fun <T> sectionSpec(): FiniteAnimationSpec<T> =
        tween(durationMillis = 260, easing = CarbonEasing)

    /** غلتش رقم‌های مبلغ؛ نه آن‌قدر کند که خواندن را عقب بیندازد. */
    fun <T> digitSpec(): FiniteAnimationSpec<T> =
        tween(durationMillis = 420, easing = CarbonEasing)

    /** جا باز کردن ردیف‌های فاکتور هنگام کشیدن. */
    fun <T> reorderSpec(): FiniteAnimationSpec<T> =
        tween(durationMillis = 240, easing = CarbonEasing)

    /**
     * فنر بازخورد لمس و کلیدها: کمی جهش نرم دارد ولی تکان نمی‌خورد؛
     * فقط روی مقیاس و جابه‌جایی گرافیکی اعمال می‌شود تا لگ نگیرد.
     */
    fun <T> pressSpring(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.72f, stiffness = 520f)

    /** فنر نشان انتخاب‌گر تنظیمات؛ فرود نرم با جهش بسیار کم. */
    fun <T> selectorSpring(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.82f, stiffness = 420f)
}
