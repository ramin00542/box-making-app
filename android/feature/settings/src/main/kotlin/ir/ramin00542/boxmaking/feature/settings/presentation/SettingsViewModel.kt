package ir.ramin00542.boxmaking.feature.settings.presentation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.BladeType
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.core.common.ThemeMode
import ir.ramin00542.boxmaking.core.common.normalizeAccentArgb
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

    fun setAccentColor(argb: Long) =
        settingsRepository.update {
            it.copy(accentColorArgb = normalizeAccentArgb(argb))
        }

    fun setCurrencyUnit(unit: CurrencyUnit) =
        settingsRepository.update { it.copy(currencyUnit = unit) }

    fun setShowAmountInWords(show: Boolean) =
        settingsRepository.update { it.copy(showAmountInWords = show) }

    fun setAmountWordsUnit(unit: CurrencyUnit) =
        settingsRepository.update { it.copy(amountWordsUnit = unit) }

    fun setDefaultBladeType(blade: BladeType?) =
        settingsRepository.update { it.copy(defaultBladeType = blade) }

    fun setDefaultInvoiceNotes(notes: String) =
        settingsRepository.update { it.copy(defaultInvoiceNotes = notes) }

    fun setWorkshopPhone(phone: String) =
        settingsRepository.update { it.copy(workshopPhone = phone) }

    fun setWorkshopAddress(address: String) =
        settingsRepository.update { it.copy(workshopAddress = address) }

    fun setShowWorkshopContactOnInvoice(show: Boolean) =
        settingsRepository.update { it.copy(showWorkshopContactOnInvoice = show) }

    fun setMonthlyGoal(goalToman: Long) =
        settingsRepository.update { it.copy(monthlyGoalToman = goalToman) }

    fun setStampText(text: String) =
        settingsRepository.update { it.copy(stampText = text) }

    fun setSignatureText(text: String) =
        settingsRepository.update { it.copy(signatureText = text) }

    fun setInvoiceFooterText(text: String) =
        settingsRepository.update { it.copy(invoiceFooterText = text) }

    fun setWorkshopLogoPath(path: String?) =
        settingsRepository.update {
            it.copy(workshopLogoPath = path?.takeIf { p -> p.isNotBlank() })
        }
}
