package ir.ramin00542.boxmaking.core.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.ramin00542.boxmaking.core.common.INVOICE_NUMBER_COUNTER_BASE
import ir.ramin00542.boxmaking.core.common.INVOICE_NUMBER_COUNTER_KEY
import ir.ramin00542.boxmaking.core.database.BoxMakingDatabase
import ir.ramin00542.boxmaking.core.database.dao.CustomerDao
import ir.ramin00542.boxmaking.core.database.dao.FinanceDao
import ir.ramin00542.boxmaking.core.database.dao.CuttingTemplateDao
import ir.ramin00542.boxmaking.core.database.dao.InvoiceDao
import ir.ramin00542.boxmaking.core.database.migration.MIGRATION_1_2
import ir.ramin00542.boxmaking.core.database.migration.MIGRATION_2_3
import ir.ramin00542.boxmaking.core.database.migration.MIGRATION_3_4
import ir.ramin00542.boxmaking.core.database.entity.DEFAULT_EXPENSE_CATEGORIES
import ir.ramin00542.boxmaking.core.database.migration.MIGRATION_4_5
import ir.ramin00542.boxmaking.core.database.migration.MIGRATION_5_6
import ir.ramin00542.boxmaking.core.database.migration.MIGRATION_6_7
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
            .addMigrations(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6,
                MIGRATION_6_7,
            )
            .addCallback(
                object : RoomDatabase.Callback() {
                    // نصب تازه: شمارنده شماره سند از مقدار پایه شروع می‌شود
                    // تا نخستین شماره پیشنهادی ۱۰۰۱ باشد.
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            "INSERT OR IGNORE INTO `document_counters` " +
                                "(`key`, `value`) VALUES (?, ?)",
                            arrayOf(
                                INVOICE_NUMBER_COUNTER_KEY,
                                INVOICE_NUMBER_COUNTER_BASE,
                            ),
                        )
                        // نصب تازه: دسته‌های آماده خرج کارگاه از اول هست.
                        DEFAULT_EXPENSE_CATEGORIES.forEachIndexed { index, name ->
                            db.execSQL(
                                "INSERT OR IGNORE INTO `expense_categories` " +
                                    "(`name`, `isCustom`, `sortOrder`, `createdAt`) " +
                                    "VALUES (?, 0, ?, 0)",
                                arrayOf(name, index),
                            )
                        }
                    }
                },
            )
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

    @Provides
    fun provideFinanceDao(database: BoxMakingDatabase): FinanceDao =
        database.financeDao()
}
