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
import ir.ramin00542.boxmaking.core.database.dao.CustomOptionDao
import ir.ramin00542.boxmaking.core.database.dao.CustomerDao
import ir.ramin00542.boxmaking.core.database.dao.FinanceDao
import ir.ramin00542.boxmaking.core.database.dao.CuttingTemplateDao
import ir.ramin00542.boxmaking.core.database.dao.InvoiceDao
import ir.ramin00542.boxmaking.core.database.dao.InvoiceFolderDao
import ir.ramin00542.boxmaking.core.database.dao.LedgerDao
import ir.ramin00542.boxmaking.core.database.dao.WorkshopDao
import ir.ramin00542.boxmaking.core.database.migration.MIGRATION_1_2
import ir.ramin00542.boxmaking.core.database.migration.MIGRATION_2_3
import ir.ramin00542.boxmaking.core.database.migration.MIGRATION_3_4
import ir.ramin00542.boxmaking.core.database.entity.DEFAULT_EXPENSE_CATEGORIES
import ir.ramin00542.boxmaking.core.database.migration.MIGRATION_4_5
import ir.ramin00542.boxmaking.core.database.migration.MIGRATION_5_6
import ir.ramin00542.boxmaking.core.database.migration.MIGRATION_6_7
import ir.ramin00542.boxmaking.core.database.migration.MIGRATION_7_8
import ir.ramin00542.boxmaking.core.database.migration.MIGRATION_8_9
import ir.ramin00542.boxmaking.core.database.migration.MIGRATION_9_10
import ir.ramin00542.boxmaking.core.database.migration.MIGRATION_10_11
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
                MIGRATION_7_8,
                MIGRATION_8_9,
                MIGRATION_9_10,
                MIGRATION_10_11,
            )
            .addCallback(
                object : RoomDatabase.Callback() {
                    // نصب تازه: شمارنده شماره سند از مقدار پایه شروع می‌شود
                    // تا نخستین شماره پیشنهادی ۱۰۰۱ باشد.
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            "INSERT OR IGNORE INTO `document_counters` " +
                                "(`key`, `value`) VALUES (?, ?)",
                            arrayOf<Any>(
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
                                arrayOf<Any>(name, index),
                            )
                        }
                    }

                    /**
                     * تطبیق امن دفتر پرداخت در هر بازشدن دیتابیس، بدون
                     * تغییر اسکیما و بدون دست‌کاری مبلغ و مانده سندها:
                     * هر سندی که «پرداخت‌شده»اش با جمع دفترش یکی نیست
                     * (پرداخت اولیه یا قدیمیِ بدون ردیف دفتر) فقط به
                     * اندازه اختلاف، یک ردیف «تعدیل پرداخت» در تاریخ
                     * صدور می‌گیرد. اجرای دوباره‌اش هیچ ردیفی نمی‌سازد
                     * چون اختلاف صفر شده است، پس پرداخت دوباره شمرده
                     * نمی‌شود و مانده و حلقه تسویه و دریافتی دوره و
                     * تقویم از این پس همه از همان دفتر می‌خوانند.
                     */
                    override fun onOpen(db: SupportSQLiteDatabase) {
                        val tablesReady = db.query(
                            "SELECT COUNT(*) FROM sqlite_master " +
                                "WHERE type = 'table' AND name IN " +
                                "('invoices', 'invoice_payments')",
                        ).use { cursor ->
                            cursor.moveToFirst() && cursor.getInt(0) == 2
                        }
                        if (!tablesReady) return
                        db.execSQL(
                            """
                            INSERT INTO `invoice_payments`
                                (`invoiceId`, `amount`, `type`,
                                 `checkNumber`, `checkDueAt`,
                                 `paidAt`, `createdAt`)
                            SELECT i.`id`,
                                i.`paidAmount` - IFNULL((
                                    SELECT SUM(p.`amount`)
                                    FROM `invoice_payments` p
                                    WHERE p.`invoiceId` = i.`id`
                                ), 0),
                                'adjustment', NULL, NULL,
                                CASE WHEN i.`issuedAt` > 0
                                    THEN i.`issuedAt`
                                    ELSE i.`createdAt` END,
                                CAST(strftime('%s', 'now') AS INTEGER) * 1000
                            FROM `invoices` i
                            WHERE i.`paidAmount` != IFNULL((
                                SELECT SUM(p.`amount`)
                                FROM `invoice_payments` p
                                WHERE p.`invoiceId` = i.`id`
                            ), 0)
                            """.trimIndent(),
                        )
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
    fun provideInvoiceFolderDao(
        database: BoxMakingDatabase,
    ): InvoiceFolderDao = database.invoiceFolderDao()

    @Provides
    fun provideFinanceDao(database: BoxMakingDatabase): FinanceDao =
        database.financeDao()

    @Provides
    fun provideCustomOptionDao(database: BoxMakingDatabase): CustomOptionDao =
        database.customOptionDao()

    @Provides
    fun provideWorkshopDao(database: BoxMakingDatabase): WorkshopDao =
        database.workshopDao()

    @Provides
    fun provideLedgerDao(database: BoxMakingDatabase): LedgerDao =
        database.ledgerDao()
}
