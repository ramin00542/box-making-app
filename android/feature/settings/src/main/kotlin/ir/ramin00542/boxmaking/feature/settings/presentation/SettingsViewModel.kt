package ir.ramin00542.boxmaking.feature.settings.presentation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.BladeType
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.core.common.ThemeMode
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings

    fun setWorkshopName(name: String) =
        settingsRepository.update { it.copy(workshopName = name) }

    fun setThemeMode(mode: ThemeMode) =
        settingsRepository.update { it.copy(themeMode = mode) }

    fun setCurrencyUnit(unit: CurrencyUnit) =
        settingsRepository.update { it.copy(currencyUnit = unit) }

    fun setDefaultBladeType(blade: BladeType?) =
        settingsRepository.update { it.copy(defaultBladeType = blade) }
}
