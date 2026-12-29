package ir.ramin00542.boxmaking.core.database.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.ramin00542.boxmaking.core.database.BoxMakingDatabase
import ir.ramin00542.boxmaking.core.database.dao.CuttingTemplateDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BoxMakingDatabase =
        Room.databaseBuilder(
            context,
            BoxMakingDatabase::class.java,
            BoxMakingDatabase.NAME,
        ).build()

    @Provides
    fun provideCuttingTemplateDao(database: BoxMakingDatabase): CuttingTemplateDao =
        database.cuttingTemplateDao()
}
