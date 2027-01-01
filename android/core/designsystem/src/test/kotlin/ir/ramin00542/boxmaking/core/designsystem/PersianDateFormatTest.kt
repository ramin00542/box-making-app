package ir.ramin00542.boxmaking.core.designsystem

import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

/** قالب تاریخ شمسی روی JVM هم کار می‌کند و به android.icu وابسته نیست. */
class PersianDateFormatTest {

    @Test
    fun `تاریخ شمسی با روز و ماه و سال فارسی نوشته می شود`() {
        val original = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tehran"))
            // ظهر ۳۱ دسامبر ۲۰۲۶ تهران برابر ۱۰ دی ۱۴۰۵ است.
            assertEquals("۱۰ دی ۱۴۰۵", formatPersianDate(1_798_705_800_000))
            assertEquals("—", formatPersianDate(null))
        } finally {
            TimeZone.setDefault(original)
        }
    }
}
