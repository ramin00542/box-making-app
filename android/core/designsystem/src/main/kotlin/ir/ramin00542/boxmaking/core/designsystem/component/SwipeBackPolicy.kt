package ir.ramin00542.boxmaking.core.designsystem.component

/**
 * آستانه کشیدن برای برگشت بر حسب جای شروع انگشت: شروع از لبه چپ
 * برگشت عمدی است و کشش کوتاه‌تری می‌خواهد؛ شروع از وسط صفحه روی
 * چیپ افقی یا اسلایدر مبلغ ممکن است کشیدن خود آن کنترل باشد، پس
 * برگشت از وسط کشش بلندتری می‌خواهد تا با آن‌ها قاطی نشود.
 */
fun swipeBackThresholdDp(startXDp: Float): Float =
    if (startXDp <= 32f) 64f else 160f

/** آیا کشش فعلی از آستانه برگشت رد شده است؟ */
fun swipeBackShouldTrigger(offsetDp: Float, startXDp: Float): Boolean =
    offsetDp >= swipeBackThresholdDp(startXDp)
