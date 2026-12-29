package ir.ramin00542.boxmaking.feature.invoices.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.ramin00542.boxmaking.feature.invoices.data.repository.InvoiceRepositoryImpl
import ir.ramin00542.boxmaking.feature.invoices.domain.repository.InvoiceRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class InvoicesModule {

    @Binds
    @Singleton
    abstract fun bindInvoiceRepository(
        impl: InvoiceRepositoryImpl,
    ): InvoiceRepository
}
