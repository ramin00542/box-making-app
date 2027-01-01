package ir.ramin00542.boxmaking.feature.templates.presentation.edit

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.core.common.parseOptionalMeasureDouble
import ir.ramin00542.boxmaking.core.common.parseOptionalInt
import ir.ramin00542.boxmaking.core.common.BladeType
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.core.common.parseMoneyInput
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.designsystem.component.deleteWorkshopPhotoFile
import ir.ramin00542.boxmaking.feature.templates.domain.model.BOX_TYPES
import ir.ramin00542.boxmaking.feature.templates.domain.model.CustomerOption
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateStatus
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.GetTemplateUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.ObserveCustomerOptionsUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.SaveTemplateResult
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.SaveTemplateUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal fun Double?.asFieldText(): String = when {
    this == null -> ""
    this % 1.0 == 0.0 -> toLong().toString()
    else -> toString()
}
