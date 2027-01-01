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
            arrayOf<Any>(INVOICE_NUMBER_COUNTER_KEY, initialInvoiceCounter(existingNumbers)),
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

/**
 * مهاجرت نسخه ۵ به ۶: بخش حساب کارگاه اضافه می‌شود؛ جدول خرج‌ها
 * (`expenses`) و دسته‌های خرج (`expense_categories`) با دسته‌های آماده
 * کارگاه ساخته می‌شوند. اتصال خرج به مشتری و قالب و فاکتور اختیاری و
 * حذف آن‌ها فقط اتصال را جدا می‌کند (SET NULL) و نام snapshot روی خرج
 * می‌ماند. داده موجود دست نمی‌خورد؛ حذف مخرب ممنوع است.
 */
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `expense_categories` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL,
                `isCustom` INTEGER NOT NULL DEFAULT 0,
                `sortOrder` INTEGER NOT NULL DEFAULT 0,
                `createdAt` INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_expense_categories_name` " +
                "ON `expense_categories` (`name`)",
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `expenses` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `title` TEXT NOT NULL,
                `amount` INTEGER NOT NULL,
                `categoryName` TEXT NOT NULL,
                `expenseAt` INTEGER NOT NULL,
                `paymentType` TEXT NOT NULL,
                `checkNumber` TEXT,
                `checkDueAt` INTEGER,
                `customerId` INTEGER,
                `customerName` TEXT,
                `templateId` INTEGER,
                `templateName` TEXT,
                `invoiceId` INTEGER,
                `invoiceNumber` TEXT,
                `receiptPhotoPath` TEXT,
                `notes` TEXT,
                `isRecurring` INTEGER NOT NULL DEFAULT 0,
                `recurringDay` INTEGER,
                `recurringSourceId` INTEGER,
                `recurringMonthKey` TEXT,
                `createdAt` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL,
                FOREIGN KEY(`customerId`) REFERENCES `customers`(`id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL,
                FOREIGN KEY(`templateId`) REFERENCES `cutting_templates`(`id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL,
                FOREIGN KEY(`invoiceId`) REFERENCES `invoices`(`id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_expenses_expenseAt` " +
                "ON `expenses` (`expenseAt`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_expenses_categoryName` " +
                "ON `expenses` (`categoryName`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_expenses_customerId` " +
                "ON `expenses` (`customerId`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_expenses_templateId` " +
                "ON `expenses` (`templateId`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_expenses_invoiceId` " +
                "ON `expenses` (`invoiceId`)",
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS " +
                "`index_expenses_recurringSourceId_recurringMonthKey` " +
                "ON `expenses` (`recurringSourceId`, `recurringMonthKey`)",
        )
        // دسته‌های آماده خرج کارگاه؛ نام‌ها با DEFAULT_EXPENSE_CATEGORIES یکی است.
        val defaultCategories = listOf(
            "مقوا و ورق",
            "چاپ",
            "تیغ و قالب‌سازی",
            "چسب و ملزومات",
            "دستمزد",
            "اجاره",
            "برق و گاز",
            "حمل‌ونقل",
            "تعمیر دستگاه",
            "خرید ابزار",
            "سایر",
        )
        defaultCategories.forEachIndexed { index, name ->
            db.execSQL(
                "INSERT OR IGNORE INTO `expense_categories` " +
                    "(`name`, `isCustom`, `sortOrder`, `createdAt`) VALUES (?, 0, ?, 0)",
                arrayOf<Any>(name, index),
            )
        }
    }
}


/**
 * نسخه ۷: جزئیات تیک‌خورده دسته «تیغ و قالب و زینک» روی خرج.
 * ستون تازه nullable است و دسته قدیمی «تیغ و قالب‌سازی» در جدول
 * دسته‌ها و روی خرج‌های قبلی به نام تازه برمی‌گردد تا خرج قبلی از
 * بین نرود و در فیلتر و سهم دسته‌ها با خرج تازه یک گروه شود.
 */
val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE `expenses` ADD COLUMN `categoryDetail` TEXT",
        )
        db.execSQL(
            "UPDATE OR IGNORE `expense_categories` " +
                "SET `name` = 'تیغ و قالب و زینک' " +
                "WHERE `name` = 'تیغ و قالب‌سازی'",
        )
        // اگر نام تازه از قبل بوده، ردیف قدیمی تکراری حذف می‌شود.
        db.execSQL(
            "DELETE FROM `expense_categories` " +
                "WHERE `name` = 'تیغ و قالب‌سازی'",
        )
        db.execSQL(
            "UPDATE `expenses` SET `categoryName` = 'تیغ و قالب و زینک' " +
                "WHERE `categoryName` = 'تیغ و قالب‌سازی'",
        )
    }
}

/**
 * مهاجرت نسخه ۷ به ۸: قیمت خرید واحد ردیف فاکتور (nullable؛ ردیف
 * قبلی یعنی «ثبت نشده»)، جدول هزینه‌های اضافی چندگانه فاکتور و جدول
 * گزینه‌های سفارشی کاربر اضافه می‌شود.
 *
 * هزینه اضافی قدیمی هر سند با مبلغ غیرصفر به یک ردیف در جدول تازه
 * می‌رود؛ عنوانش همان برچسب قدیمی است و برچسب خالی «هزینه اضافی»
 * می‌شود. ستون‌های قدیمی روی فاکتور برای سازگاری می‌مانند و جمع
 * جدول تازه در آن‌ها نگه داشته می‌شود. جدول گزینه‌های سفارشی هیچ
 * seedی ندارد؛ به‌خصوص برای نوع جعبه هیچ گزینه آماده‌ای ساخته
 * نمی‌شود. داده موجود دست نمی‌خورد؛ حذف مخرب ممنوع است.
 */
val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE `invoice_items` ADD COLUMN `purchaseUnitPrice` INTEGER",
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `invoice_extra_charges` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `invoiceId` INTEGER NOT NULL,
                `title` TEXT NOT NULL,
                `amount` INTEGER NOT NULL,
                `sortOrder` INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(`invoiceId`) REFERENCES `invoices`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_invoice_extra_charges_invoiceId` " +
                "ON `invoice_extra_charges` (`invoiceId`)",
        )
        // هزینه اضافی تک‌ردیفی قدیمی به جدول تازه منتقل می‌شود؛ سند
        // با هزینه صفر ردیفی نمی‌گیرد و برچسب خالی عنوان پیش‌فرض دارد.
        db.execSQL(
            """
            INSERT INTO `invoice_extra_charges`
                (`invoiceId`, `title`, `amount`, `sortOrder`)
            SELECT `id`,
                CASE
                    WHEN `extraFeeLabel` IS NULL
                        OR TRIM(`extraFeeLabel`) = ''
                    THEN 'هزینه اضافی'
                    ELSE TRIM(`extraFeeLabel`)
                END,
                `extraFee`,
                0
            FROM `invoices`
            WHERE `extraFee` != 0
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `custom_options` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `listKey` TEXT NOT NULL,
                `value` TEXT NOT NULL,
                `sortOrder` INTEGER NOT NULL DEFAULT 0,
                `createdAt` INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS " +
                "`index_custom_options_listKey_value` " +
                "ON `custom_options` (`listKey`, `value`)",
        )
    }
}

/**
 * مهاجرت نسخه ۸ به ۹: اندازه گلاسه و مقوای خریداری‌شده، تعداد از هر
 * گلاسه، داشتن سلفون و اندازه‌اش و نوع چاپ به قالب اضافه می‌شود. همه
 * ستون‌های تازه nullable و بدون مقدار پیش‌فرض‌اند؛ قالب قبلی یعنی
 * «ثبت نشده» و داده‌اش (از جمله ضخامت و چاپ و روکش قدیمی) دست
 * نمی‌خورد. لیست سفارشی «نوع چاپ» در همان جدول `custom_options` با
 * کلید `print_type` می‌نشیند و seedی ندارد؛ حذف مخرب ممنوع است.
 */
val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE `cutting_templates` ADD COLUMN `glossLengthMm` REAL",
        )
        db.execSQL(
            "ALTER TABLE `cutting_templates` ADD COLUMN `glossWidthMm` REAL",
        )
        db.execSQL(
            "ALTER TABLE `cutting_templates` ADD COLUMN `perGloss` INTEGER",
        )
        db.execSQL(
            "ALTER TABLE `cutting_templates` ADD COLUMN `hasCellophane` INTEGER",
        )
        db.execSQL(
            "ALTER TABLE `cutting_templates` " +
                "ADD COLUMN `cellophaneLengthMm` REAL",
        )
        db.execSQL(
            "ALTER TABLE `cutting_templates` " +
                "ADD COLUMN `cellophaneWidthMm` REAL",
        )
        db.execSQL(
            "ALTER TABLE `cutting_templates` ADD COLUMN `printType` TEXT",
        )
    }
}

/**
 * مهاجرت نسخه ۹ به ۱۰: پوشه‌بندی فاکتورها. جدول `invoice_folders`
 * با نام یکتا ساخته و ستون nullable `folderId` با کلید خارجی
 * SET NULL به فاکتورها اضافه می‌شود؛ فاکتور قبلی بدون پوشه می‌ماند
 * و حذف پوشه هیچ فاکتوری را حذف نمی‌کند. حذف مخرب ممنوع است.
 */
val MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `invoice_folders` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`name` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)",
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS " +
                "`index_invoice_folders_name` ON `invoice_folders` (`name`)",
        )
        db.execSQL(
            "ALTER TABLE `invoices` ADD COLUMN `folderId` INTEGER " +
                "REFERENCES `invoice_folders`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE SET NULL",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_invoices_folderId` " +
                "ON `invoices` (`folderId`)",
        )
    }
}
