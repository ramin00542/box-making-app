package ir.ramin00542.boxmaking.core.designsystem.theme

import android.content.Context
import android.graphics.Typeface
import ir.ramin00542.boxmaking.core.designsystem.R

/**
 * فونت وزیرمتن برنامه برای رسم روی Canvas (عکس و PDF سند)؛ فایل‌های فونت
 * در همین ماژول‌اند تا هم رابط Compose و هم خروجی سند از یک فونت استفاده
 * کنند. اگر فونت خوانده نشد، فونت پیش‌فرض سیستم برمی‌گردد تا ساخت فایل
 * به‌خاطر فونت متوقف نشود.
 */
object WorkshopTypeface {

    fun regular(context: Context): Typeface =
        load(context, R.font.vazirmatn_regular)

    fun medium(context: Context): Typeface =
        load(context, R.font.vazirmatn_medium)

    fun bold(context: Context): Typeface =
        load(context, R.font.vazirmatn_bold)

    fun extraBold(context: Context): Typeface =
        load(context, R.font.vazirmatn_extrabold)

    private fun load(context: Context, fontRes: Int): Typeface =
        try {
            context.resources.getFont(fontRes) ?: Typeface.DEFAULT
        } catch (e: Exception) {
            Typeface.DEFAULT
        }
}
