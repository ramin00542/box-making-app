package ir.ramin00542.boxmaking.core.designsystem

import ir.ramin00542.boxmaking.core.designsystem.component.WORKSHOP_PHOTO_MAX_BYTES
import ir.ramin00542.boxmaking.core.designsystem.component.photoExtension
import org.junit.Assert.assertEquals
import org.junit.Test

class PhotoPickerTest {

    @Test
    fun `پسوند عکس از نوع فایل درست انتخاب می‌شود`() {
        assertEquals("jpg", photoExtension("image/jpeg"))
        assertEquals("png", photoExtension("image/png"))
        assertEquals("webp", photoExtension("image/webp"))
        assertEquals("heic", photoExtension("image/heic"))
        assertEquals("img", photoExtension(null))
        assertEquals("img", photoExtension("application/octet-stream"))
    }

    @Test
    fun `سقف حجم عکس ده مگابایت است`() {
        assertEquals(10L * 1024L * 1024L, WORKSHOP_PHOTO_MAX_BYTES)
    }
}
