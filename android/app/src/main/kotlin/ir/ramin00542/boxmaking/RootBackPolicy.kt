package ir.ramin00542.boxmaking

/** تصمیم برگشت در تب‌های اصلی. */
enum class RootBackAction {
    GO_TO_FIRST_TAB,
    WARN_EXIT,
    EXIT,
}

/** مهلت برگشت دوم برای خروج، میلی‌ثانیه. */
const val ROOT_BACK_EXIT_WINDOW_MS: Long = 2_000L

/**
 * برگشت در تب اصلی: از تب دیگر اول به تب اول، در تب اول اول هشدار و
 * برگشت دومِ سریع خروج. هشدار کهنه‌شده خروج نمی‌دهد. زمان‌سنج در
 * MainActivity با تعویض تب یا رفتن به صفحه دیگر ریست می‌شود تا
 * برگشتِ بعد از جابه‌جایی، خروج بی‌هشدار ندهد.
 */
fun rootBackAction(
    currentPage: Int,
    lastRootBackAt: Long,
    now: Long,
): RootBackAction = when {
    currentPage != 0 -> RootBackAction.GO_TO_FIRST_TAB
    lastRootBackAt > 0 && now - lastRootBackAt < ROOT_BACK_EXIT_WINDOW_MS ->
        RootBackAction.EXIT
    else -> RootBackAction.WARN_EXIT
}
