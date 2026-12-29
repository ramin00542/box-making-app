package ir.ramin00542.boxmaking.feature.customers.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.ramin00542.boxmaking.feature.customers.data.repository.CustomerRepositoryImpl
import ir.ramin00542.boxmaking.feature.customers.domain.repository.CustomerRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CustomersModule {

    @Binds
    @Singleton
    abstract fun bindCustomerRepository(
        impl: CustomerRepositoryImpl,
    ): CustomerRepository
}
