package ir.ramin00542.boxmaking.core.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * مهاجرت نسخه ۱ به ۲: جدول مشتری، فاکتور و ردیف فاکتور اضافه می‌شود.
 * ستون `customerId` از نسخه ۱ روی قالب بود، پس جدول قالب دست نمی‌خورد و
 * قالب‌های ثبت‌شده کاربر سر جایشان می‌مانند. حذف مخرب ممنوع است.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `customers` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL,
                `brand` TEXT,
                `mobile` TEXT,
                `phone` TEXT,
                `address` TEXT,
                `notes` TEXT,
                `isSample` INTEGER NOT NULL,
                `createdAt` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `invoices` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `number` TEXT NOT NULL,
                `type` TEXT NOT NULL,
                `status` TEXT NOT NULL,
                `issuedAt` INTEGER NOT NULL,
                `dueAt` INTEGER,
                `customerId` INTEGER,
                `customerName` TEXT,
                `discount` INTEGER NOT NULL,
                `subtotal` INTEGER NOT NULL,
                `total` INTEGER NOT NULL,
                `paidAmount` INTEGER NOT NULL,
                `notes` TEXT,
                `isSample` INTEGER NOT NULL,
                `createdAt` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL,
                FOREIGN KEY(`customerId`) REFERENCES `customers`(`id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_invoices_number` ON `invoices` (`number`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_invoices_customerId` ON `invoices` (`customerId`)",
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `invoice_items` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `invoiceId` INTEGER NOT NULL,
                `templateId` INTEGER,
                `description` TEXT NOT NULL,
                `quantity` INTEGER NOT NULL,
                `unitPrice` INTEGER NOT NULL,
                `lineTotal` INTEGER NOT NULL,
                `sortOrder` INTEGER NOT NULL,
                FOREIGN KEY(`invoiceId`) REFERENCES `invoices`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(`templateId`) REFERENCES `cutting_templates`(`id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_invoice_items_invoiceId` " +
                "ON `invoice_items` (`invoiceId`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_invoice_items_templateId` " +
                "ON `invoice_items` (`templateId`)",
        )
    }
}

/**
 * مهاجرت نسخه ۲ به ۳: ستون نوع تیغه به قالب اضافه می‌شود. ستون تازه
 * nullable است و داده قالب‌های موجود دست نمی‌خورد؛ حذف مخرب ممنوع است.
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE `cutting_templates` ADD COLUMN `bladeType` TEXT",
        )
    }
}
