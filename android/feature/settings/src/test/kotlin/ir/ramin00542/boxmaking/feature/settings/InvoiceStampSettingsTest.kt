package ir.ramin00542.boxmaking.feature.settings

import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.feature.settings.presentation.SettingsViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * مهر و امضا و توضیح ثابت و لوگوی کارگاه در تنظیمات: پیش‌فرض خالی و
 * هر تغییر در وضعیت تنظیمات دیده می‌شود؛ مسیر خالی لوگو یعنی ندارد.
 */
class InvoiceStampSettingsTest {

    private class FakeSettingsRepository : SettingsRepository {
        private val state = MutableStateFlow(AppSettings())
        override val settings: StateFlow<AppSettings> = state
        override fun update(transform: (AppSettings) -> AppSettings) {
            state.value = transform(state.value)
        }
    }

    @Test
    fun `مهر و امضا و توضیح ثابت و لوگو ذخیره می شود`() {
        val viewModel = SettingsViewModel(FakeSettingsRepository())

        // پیش‌فرض هر چهار فیلد خالی است.
        assertEquals("", viewModel.settings.value.stampText)
        assertEquals("", viewModel.settings.value.signatureText)
        assertEquals("", viewModel.settings.value.invoiceFooterText)
        assertEquals(null, viewModel.settings.value.workshopLogoPath)

        viewModel.setStampText("کارگاه جعبه‌سازی نمونه")
        viewModel.setSignatureText("مدیر کارگاه")
        viewModel.setInvoiceFooterText("پرداخت هنگام تحویل است.")
        viewModel.setWorkshopLogoPath("/data/workshop-logo/logo.png")

        val settings = viewModel.settings.value
        assertEquals("کارگاه جعبه‌سازی نمونه", settings.stampText)
        assertEquals("مدیر کارگاه", settings.signatureText)
        assertEquals(
            "پرداخت هنگام تحویل است.",
            settings.invoiceFooterText,
        )
        assertEquals(
            "/data/workshop-logo/logo.png",
            settings.workshopLogoPath,
        )

        // حذف لوگو و مسیر خالی هر دو یعنی لوگو ندارد.
        viewModel.setWorkshopLogoPath(null)
        assertEquals(null, viewModel.settings.value.workshopLogoPath)
        viewModel.setWorkshopLogoPath("   ")
        assertEquals(null, viewModel.settings.value.workshopLogoPath)
    }
}
