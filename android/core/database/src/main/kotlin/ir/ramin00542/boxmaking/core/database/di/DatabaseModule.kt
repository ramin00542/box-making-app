package ir.ramin00542.boxmaking.core.database.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.ramin00542.boxmaking.core.database.BoxMakingDatabase
import ir.ramin00542.boxmaking.core.database.dao.CustomerDao
import ir.ramin00542.boxmaking.core.database.dao.CuttingTemplateDao
import ir.ramin00542.boxmaking.core.database.dao.InvoiceDao
import ir.ramin00542.boxmaking.core.database.migration.MIGRATION_1_2
import ir.ramin00542.boxmaking.core.database.migration.MIGRATION_2_3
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
        )
            // مهاجرت واقعی تا داده قالب‌های نسخه ۱ کاربر پاک نشود.
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()

    @Provides
    fun provideCuttingTemplateDao(database: BoxMakingDatabase): CuttingTemplateDao =
        database.cuttingTemplateDao()

    @Provides
    fun provideCustomerDao(database: BoxMakingDatabase): CustomerDao =
        database.customerDao()

    @Provides
    fun provideInvoiceDao(database: BoxMakingDatabase): InvoiceDao =
        database.invoiceDao()
}
