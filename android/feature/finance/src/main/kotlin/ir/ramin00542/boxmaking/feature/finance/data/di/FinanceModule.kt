package ir.ramin00542.boxmaking.feature.finance.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.ramin00542.boxmaking.feature.finance.data.repository.FinanceRepositoryImpl
import ir.ramin00542.boxmaking.feature.finance.domain.repository.FinanceRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FinanceModule {

    @Binds
    @Singleton
    abstract fun bindFinanceRepository(
        impl: FinanceRepositoryImpl,
    ): FinanceRepository
}
