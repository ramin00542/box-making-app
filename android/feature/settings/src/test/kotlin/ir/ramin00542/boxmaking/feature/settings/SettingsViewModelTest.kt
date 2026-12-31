package ir.ramin00542.boxmaking.feature.settings

import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.DEFAULT_ACCENT_ARGB
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.core.common.ThemeMode
import ir.ramin00542.boxmaking.feature.settings.presentation.SettingsViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsViewModelTest {

    private class FakeSettingsRepository : SettingsRepository {
        private val state = MutableStateFlow(AppSettings())
        override val settings: StateFlow<AppSettings> = state
        override fun update(transform: (AppSettings) -> AppSettings) {
            state.value = transform(state.value)
        }
    }

    @Test
    fun `تغییر تم و واحد پول و نام کارگاه در وضعیت دیده می‌شود`() {
        val viewModel = SettingsViewModel(FakeSettingsRepository())

        viewModel.setThemeMode(ThemeMode.DARK)
        viewModel.setCurrencyUnit(CurrencyUnit.RIAL)
        viewModel.setWorkshopName("کارگاه نمونه")

        val settings = viewModel.settings.value
        assertEquals(ThemeMode.DARK, settings.themeMode)
        assertEquals(CurrencyUnit.RIAL, settings.currencyUnit)
        assertEquals("کارگاه نمونه", settings.workshopName)
    }

    @Test
    fun `رنگ تأکید انتخابی ذخیره می‌شود و پیش‌فرض لیمویی است`() {
        val viewModel = SettingsViewModel(FakeSettingsRepository())

        assertEquals(DEFAULT_ACCENT_ARGB, viewModel.settings.value.accentColorArgb)

        viewModel.setAccentColor(0xFF38BDF8L)
        assertEquals(0xFF38BDF8L, viewModel.settings.value.accentColorArgb)

        // آلفای ناقص رنگ دلخواه کامل می‌شود تا رنگ شفاف ذخیره نشود.
        viewModel.setAccentColor(0x00F472B6L)
        assertEquals(0xFFF472B6L, viewModel.settings.value.accentColorArgb)
    }

    @Test
    fun `توضیحات پیش‌فرض و تماس کارگاه و کلید نمایش روی فاکتور ذخیره می‌شود`() {
        val viewModel = SettingsViewModel(FakeSettingsRepository())

        // پیش‌فرض: تماس کارگاه روی فاکتور نشان داده می‌شود.
        assertTrue(viewModel.settings.value.showWorkshopContactOnInvoice)
        assertEquals("", viewModel.settings.value.defaultInvoiceNotes)

        viewModel.setDefaultInvoiceNotes("پرداخت نقدی هنگام تحویل")
        viewModel.setWorkshopPhone("۰۲۱۱۲۳۴۵۶۷۸")
        viewModel.setWorkshopAddress("تهران، خیابان نمونه، پلاک ۱")
        viewModel.setShowWorkshopContactOnInvoice(false)

        val settings = viewModel.settings.value
        assertEquals("پرداخت نقدی هنگام تحویل", settings.defaultInvoiceNotes)
        assertEquals("۰۲۱۱۲۳۴۵۶۷۸", settings.workshopPhone)
        assertEquals("تهران، خیابان نمونه، پلاک ۱", settings.workshopAddress)
        assertFalse(settings.showWorkshopContactOnInvoice)
    }
}
