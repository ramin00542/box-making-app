package ir.ramin00542.boxmaking.core.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import ir.ramin00542.boxmaking.core.common.INVOICE_NUMBER_COUNTER_KEY
import ir.ramin00542.boxmaking.core.common.initialInvoiceCounter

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

/**
 * مهاجرت نسخه ۳ به ۴: درصد اضافه، وضعیت ارسال، عکس رسید، تأیید صدور و
 * آخرین پرداخت به فاکتور و عکس به قالب اضافه می‌شود؛ دفتر پرداخت
 * (`invoice_payments`) و شمارنده شماره سند (`document_counters`) ساخته
 * می‌شوند. شمارنده از بزرگ‌ترین شماره عددی موجود پر می‌شود تا شماره
 * سند حذف‌شده دوباره استفاده نشود. داده موجود دست نمی‌خورد و ستون‌های
 * تازه مقدار پیش‌فرض امن دارند؛ حذف مخرب ممنوع است.
 */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE `invoices` ADD COLUMN `surchargeBasisPoints` " +
                "INTEGER NOT NULL DEFAULT 0",
        )
        db.execSQL(
            "ALTER TABLE `invoices` ADD COLUMN `surchargeAmount` " +
                "INTEGER NOT NULL DEFAULT 0",
        )
        db.execSQL(
            "ALTER TABLE `invoices` ADD COLUMN `deliveryStatus` " +
                "TEXT NOT NULL DEFAULT 'not_sent'",
        )
        db.execSQL("ALTER TABLE `invoices` ADD COLUMN `receiptPhotoPath` TEXT")
        db.execSQL("ALTER TABLE `invoices` ADD COLUMN `issuedConfirmedAt` INTEGER")
        db.execSQL("ALTER TABLE `invoices` ADD COLUMN `lastPaymentType` TEXT")
        db.execSQL("ALTER TABLE `invoices` ADD COLUMN `lastPaymentAmount` INTEGER")
        db.execSQL("ALTER TABLE `invoices` ADD COLUMN `lastPaymentAt` INTEGER")
        db.execSQL("ALTER TABLE `invoices` ADD COLUMN `lastPaymentCheckNumber` TEXT")
        db.execSQL("ALTER TABLE `invoices` ADD COLUMN `lastPaymentCheckDueAt` INTEGER")
        db.execSQL("ALTER TABLE `cutting_templates` ADD COLUMN `photoPath` TEXT")
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `invoice_payments` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `invoiceId` INTEGER NOT NULL,
                `amount` INTEGER NOT NULL,
                `type` TEXT NOT NULL,
                `checkNumber` TEXT,
                `checkDueAt` INTEGER,
                `paidAt` INTEGER NOT NULL,
                `createdAt` INTEGER NOT NULL,
                FOREIGN KEY(`invoiceId`) REFERENCES `invoices`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_invoice_payments_invoiceId` " +
                "ON `invoice_payments` (`invoiceId`)",
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `document_counters` (
                `key` TEXT NOT NULL,
                `value` INTEGER NOT NULL,
                PRIMARY KEY(`key`)
            )
            """.trimIndent(),
        )
        // شمارنده از بزرگ‌ترین شماره عددی موجود شروع می‌شود؛ اگر سندی نیست
        // مقدار پایه ۱۰۰۰ است تا نخستین شماره پیشنهادی ۱۰۰۱ باشد.
        val existingNumbers = mutableListOf<String>()
        db.query("SELECT `number` FROM `invoices`").use { cursor ->
            while (cursor.moveToNext()) {
                cursor.getString(0)?.let { existingNumbers += it }
            }
        }
        db.execSQL(
            "INSERT OR IGNORE INTO `document_counters` (`key`, `value`) VALUES (?, ?)",
            arrayOf(INVOICE_NUMBER_COUNTER_KEY, initialInvoiceCounter(existingNumbers)),
        )
    }
}

/**
 * مهاجرت نسخه ۴ به ۵: واحد و تخفیف واحد ردیف فاکتور، هزینه اضافی و
 * مالیات بر ارزش افزوده و توضیحات چاپی فاکتور و ستاره قالب اضافه
 * می‌شود. ستون‌های تازه پیش‌فرض امن دارند (واحد «عدد»، تخفیف واحد صفر،
 * هزینه اضافی صفر، مالیات خاموش با درصد ۱۰، ستاره خاموش) تا سندها و
 * قالب‌های موجود دست‌نخورده بمانند؛ حذف مخرب ممنوع است.
 */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE `invoice_items` ADD COLUMN `unit` " +
                "TEXT NOT NULL DEFAULT 'عدد'",
        )
        db.execSQL(
            "ALTER TABLE `invoice_items` ADD COLUMN `unitDiscountMode` " +
                "TEXT NOT NULL DEFAULT 'amount'",
        )
        db.execSQL(
            "ALTER TABLE `invoice_items` ADD COLUMN `unitDiscountValue` " +
                "INTEGER NOT NULL DEFAULT 0",
        )
        db.execSQL(
            "ALTER TABLE `invoices` ADD COLUMN `extraFee` " +
                "INTEGER NOT NULL DEFAULT 0",
        )
        db.execSQL("ALTER TABLE `invoices` ADD COLUMN `extraFeeLabel` TEXT")
        db.execSQL(
            "ALTER TABLE `invoices` ADD COLUMN `vatEnabled` " +
                "INTEGER NOT NULL DEFAULT 0",
        )
        db.execSQL(
            "ALTER TABLE `invoices` ADD COLUMN `vatBasisPoints` " +
                "INTEGER NOT NULL DEFAULT 1000",
        )
        db.execSQL(
            "ALTER TABLE `invoices` ADD COLUMN `vatAmount` " +
                "INTEGER NOT NULL DEFAULT 0",
        )
        db.execSQL("ALTER TABLE `invoices` ADD COLUMN `printNotes` TEXT")
        db.execSQL(
            "ALTER TABLE `cutting_templates` ADD COLUMN `isStarred` " +
                "INTEGER NOT NULL DEFAULT 0",
        )
    }
}
