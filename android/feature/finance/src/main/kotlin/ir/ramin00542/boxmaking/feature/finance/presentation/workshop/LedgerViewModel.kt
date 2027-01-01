package ir.ramin00542.boxmaking.feature.finance.presentation.workshop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.feature.finance.domain.model.LedgerCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.LedgerEntryKind
import ir.ramin00542.boxmaking.feature.finance.domain.model.LedgerPersonType
import ir.ramin00542.boxmaking.feature.finance.domain.model.LedgerTotals
import ir.ramin00542.boxmaking.feature.finance.domain.model.PersonLedger
import ir.ramin00542.boxmaking.feature.finance.domain.repository.LedgerRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LedgerUiState(
    val ledgers: List<PersonLedger> = emptyList(),
    val totals: LedgerTotals = LedgerTotals(0, 0, 0),
)

@HiltViewModel
class LedgerViewModel @Inject constructor(
    private val repository: LedgerRepository,
) : ViewModel() {
    val uiState: StateFlow<LedgerUiState> = repository.observeLedgers()
        .map { ledgers ->
            LedgerUiState(ledgers, LedgerCalculator.totals(ledgers))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LedgerUiState())

    fun addManualEntry(
        personType: LedgerPersonType,
        personId: Long?,
        personName: String,
        kind: LedgerEntryKind,
        title: String,
        amountToman: Long,
        note: String,
    ) {
        viewModelScope.launch {
            repository.addManualEntry(
                personType = personType,
                personId = personId,
                personName = personName,
                kind = kind,
                title = title,
                amountToman = amountToman,
                date = System.currentTimeMillis(),
                note = note,
            )
        }
    }

    fun updateManualEntry(
        manualId: Long,
        title: String,
        amountToman: Long,
        note: String,
    ) {
        viewModelScope.launch {
            repository.updateManualEntry(
                manualId = manualId,
                title = title,
                amountToman = amountToman,
                date = System.currentTimeMillis(),
                note = note,
            )
        }
    }

    fun deleteManualEntry(manualId: Long) {
        viewModelScope.launch { repository.deleteManualEntry(manualId) }
    }

    fun settle(ledger: PersonLedger, note: String) {
        if (ledger.balanceToman == 0L) return
        viewModelScope.launch {
            repository.settle(
                personType = ledger.personType,
                personId = ledger.personId,
                personName = ledger.personName,
                date = System.currentTimeMillis(),
                note = note,
            )
        }
    }
}
