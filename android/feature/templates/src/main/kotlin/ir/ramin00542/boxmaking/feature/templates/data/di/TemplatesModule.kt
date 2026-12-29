package ir.ramin00542.boxmaking.feature.templates.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.ramin00542.boxmaking.feature.templates.data.repository.CuttingTemplateRepositoryImpl
import ir.ramin00542.boxmaking.feature.templates.domain.repository.CuttingTemplateRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TemplatesModule {

    @Binds
    @Singleton
    abstract fun bindCuttingTemplateRepository(
        impl: CuttingTemplateRepositoryImpl,
    ): CuttingTemplateRepository
}
