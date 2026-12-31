package ir.ramin00542.boxmaking.feature.home.domain.usecase

import ir.ramin00542.boxmaking.feature.home.domain.model.HomeSummary
import ir.ramin00542.boxmaking.feature.home.domain.repository.HomeRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveHomeSummaryUseCase @Inject constructor(
    private val repository: HomeRepository,
) {
    operator fun invoke(): Flow<HomeSummary> = repository.observeSummary()
}
