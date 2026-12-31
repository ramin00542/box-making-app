package ir.ramin00542.boxmaking.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.feature.home.domain.model.HomeSummary
import ir.ramin00542.boxmaking.feature.home.domain.usecase.ObserveHomeSummaryUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeHomeSummary: ObserveHomeSummaryUseCase,
) : ViewModel() {

    /** null یعنی هنوز در حال خواندن از دیتابیس است. */
    val summary: StateFlow<HomeSummary?> = observeHomeSummary()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )
}
