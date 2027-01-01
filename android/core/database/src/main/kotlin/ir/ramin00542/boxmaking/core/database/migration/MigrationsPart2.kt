package ir.ramin00542.boxmaking.core.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * مهاجرت نسخه ۱۰ به ۱۱: بخش کارگاه اضافه می‌شود؛ تأمین‌کننده
 * (`suppliers`)، انبار مواد (`materials`)، فاکتور خرید و ردیف‌هایش
 * (`purchase_invoices` و `purchase_items`)، پرداخت جدا به تأمین‌کننده
 * (`supplier_payments`) و برگشت از فروش (`sales_returns`). سندهای
 * دستی دفتر حساب شخص‌محور (`ledger_entries`: دریافتی و پرداختی دستی
 * و تسویه، با مبلغ جهت‌دار نسبت به مانده شخص) هم در همین نسخه
 * ساخته می‌شود. ستون وضعیت تحویل (`handoverStatus`) هم به
 * فاکتورها اضافه می‌شود و
 * فاکتورهای قبلی «تحویل‌نشده» می‌مانند. حذف تأمین‌کننده و ماده و
 * فاکتور فروش فقط اتصال سندها را جدا می‌کند (SET NULL) و حذف فاکتور
 * خرید ردیف‌هایش را می‌برد (CASCADE). داده موجود دست نمی‌خورد و
 * حذف مخرب ممنوع است.
 */
val MIGRATION_10_11 = object : Migration(10, 11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `suppliers` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL,
                `mobile` TEXT NOT NULL DEFAULT '',
                `businessName` TEXT NOT NULL DEFAULT '',
                `address` TEXT NOT NULL DEFAULT '',
                `createdAt` INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `materials` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL,
                `unit` TEXT NOT NULL DEFAULT 'عدد',
                `stockQuantity` INTEGER NOT NULL DEFAULT 0,
                `purchasePrice` INTEGER NOT NULL DEFAULT 0,
                `salePrice` INTEGER NOT NULL DEFAULT 0,
                `lowStockThreshold` INTEGER NOT NULL DEFAULT 0,
                `createdAt` INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `purchase_invoices` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `supplierId` INTEGER,
                `supplierName` TEXT NOT NULL DEFAULT '',
                `number` TEXT NOT NULL DEFAULT '',
                `date` INTEGER NOT NULL DEFAULT 0,
                `total` INTEGER NOT NULL DEFAULT 0,
                `paidAmount` INTEGER NOT NULL DEFAULT 0,
                `createdAt` INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(`supplierId`) REFERENCES `suppliers`(`id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_purchase_invoices_supplierId` " +
                "ON `purchase_invoices` (`supplierId`)",
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `purchase_items` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `purchaseId` INTEGER NOT NULL,
                `materialId` INTEGER,
                `description` TEXT NOT NULL DEFAULT '',
                `quantity` INTEGER NOT NULL DEFAULT 0,
                `unitPrice` INTEGER NOT NULL DEFAULT 0,
                `lineTotal` INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(`purchaseId`)
                    REFERENCES `purchase_invoices`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(`materialId`) REFERENCES `materials`(`id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_purchase_items_purchaseId` " +
                "ON `purchase_items` (`purchaseId`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_purchase_items_materialId` " +
                "ON `purchase_items` (`materialId`)",
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `supplier_payments` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `supplierId` INTEGER,
                `amount` INTEGER NOT NULL DEFAULT 0,
                `paidAt` INTEGER NOT NULL DEFAULT 0,
                `note` TEXT NOT NULL DEFAULT '',
                FOREIGN KEY(`supplierId`) REFERENCES `suppliers`(`id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_supplier_payments_supplierId` " +
                "ON `supplier_payments` (`supplierId`)",
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `sales_returns` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `invoiceId` INTEGER,
                `invoiceNumber` TEXT NOT NULL DEFAULT '',
                `customerName` TEXT NOT NULL DEFAULT '',
                `amount` INTEGER NOT NULL DEFAULT 0,
                `returnedAt` INTEGER NOT NULL DEFAULT 0,
                `reason` TEXT NOT NULL DEFAULT '',
                `materialId` INTEGER,
                `restockQuantity` INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(`invoiceId`) REFERENCES `invoices`(`id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL,
                FOREIGN KEY(`materialId`) REFERENCES `materials`(`id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_sales_returns_invoiceId` " +
                "ON `sales_returns` (`invoiceId`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_sales_returns_materialId` " +
                "ON `sales_returns` (`materialId`)",
        )
        db.execSQL(
            "ALTER TABLE `invoices` ADD COLUMN `handoverStatus` " +
                "TEXT NOT NULL DEFAULT 'not_sent'",
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `ledger_entries` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `personType` TEXT NOT NULL DEFAULT '',
                `personId` INTEGER,
                `personName` TEXT NOT NULL DEFAULT '',
                `kind` TEXT NOT NULL DEFAULT '',
                `title` TEXT NOT NULL DEFAULT '',
                `amount` INTEGER NOT NULL DEFAULT 0,
                `date` INTEGER NOT NULL DEFAULT 0,
                `note` TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS " +
                "`index_ledger_entries_personType_personId` " +
                "ON `ledger_entries` (`personType`, `personId`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS " +
                "`index_ledger_entries_personType_personName` " +
                "ON `ledger_entries` (`personType`, `personName`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_ledger_entries_date` " +
                "ON `ledger_entries` (`date`)",
        )
    }
}
