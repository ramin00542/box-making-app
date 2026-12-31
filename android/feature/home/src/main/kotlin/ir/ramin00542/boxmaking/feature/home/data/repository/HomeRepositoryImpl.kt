package ir.ramin00542.boxmaking.feature.home.data.repository

import ir.ramin00542.boxmaking.feature.finance.domain.repository.FinanceRepository
import ir.ramin00542.boxmaking.feature.home.domain.model.HomeSummary
import ir.ramin00542.boxmaking.feature.home.domain.model.HomeSummaryCalculator
import ir.ramin00542.boxmaking.feature.home.domain.repository.HomeRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class HomeRepositoryImpl @Inject constructor(
    private val financeRepository: FinanceRepository,
) : HomeRepository {

    override fun observeSummary(): Flow<HomeSummary> =
        financeRepository.observeData().map { data ->
            HomeSummaryCalculator.from(data, System.currentTimeMillis())
        }
}
