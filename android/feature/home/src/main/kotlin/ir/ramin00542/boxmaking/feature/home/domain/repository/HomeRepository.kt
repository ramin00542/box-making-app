package ir.ramin00542.boxmaking.feature.home.domain.repository

import ir.ramin00542.boxmaking.feature.home.domain.model.HomeSummary
import kotlinx.coroutines.flow.Flow

/** قرارداد داده خانه؛ از داده موجود حساب کارگاه می‌خواند. */
interface HomeRepository {
    fun observeSummary(): Flow<HomeSummary>
}
