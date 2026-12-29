package ir.ramin00542.boxmaking.feature.settings

import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.core.common.ThemeMode
import ir.ramin00542.boxmaking.feature.settings.presentation.SettingsViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Assert.assertEquals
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
}
