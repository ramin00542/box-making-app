package ir.ramin00542.boxmaking

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * تست دود ماژول اصلی: بسته برنامه روی دستگاه درست نصب و شناخته
 * می‌شود. نبود هیچ تست ابزاری در این ماژول اجرای connected را با
 * کرش فرایند خالی قرمز می‌کرد.
 */
@RunWith(AndroidJUnit4::class)
class AppSmokeTest {

    @Test
    fun packageNameIsBoxMaking() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("ir.ramin00542.boxmaking", context.packageName)
    }
}
