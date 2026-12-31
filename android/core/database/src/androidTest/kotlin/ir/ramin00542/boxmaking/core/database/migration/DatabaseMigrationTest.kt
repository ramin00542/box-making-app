package ir.ramin00542.boxmaking.core.database.migration

import android.database.sqlite.SQLiteConstraintException
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ir.ramin00542.boxmaking.core.database.BoxMakingDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * تست مهاجرت Room با اسکیماهای commit‌شده نسخه‌های ۱ تا ۸.
 *
 * اسکیمای نسخه ۱ از موجودیت کامیت 23d4c83 و نسخه ۲ از موجودیت‌های کامیت
 * 50be7f3 بازسازی شده‌اند، نسخه ۳ اسکیمای تحویل‌شده قبلی است و نسخه ۴
 * درصد اضافه و دفتر پرداخت و شمارنده شماره سند را اضافه می‌کند و نسخه ۵
 * واحد و تخفیف واحد ردیف، هزینه اضافی، مالیات، توضیحات چاپی و ستاره
 * قالب را می‌آورد و نسخه ۶ جدول خرج و دسته خرج حساب کارگاه را اضافه
 * می‌کند و نسخه ۷ جزئیات تیک‌خورده دسته تیغ و قالب و زینک را می‌آورد
 * و نام قدیمی آن دسته را روی خرج قبلی عوض می‌کند و نسخه ۸ قیمت
 * خرید ردیف، هزینه‌های اضافی چندگانه و گزینه‌های سفارشی بدون seed
 * را اضافه می‌کند و هزینه اضافی قدیمی را به جدول تازه می‌برد. داده‌ها
 * واقعی‌نما هستند: متن فارسی، ابعاد اعشاری، مقدارهای null و مانده فاکتور.
 * حذف مخرب ممنوع است؛ این تست‌ها ثابت می‌کنند داده کاربر در هر مسیر
 * مهاجرت می‌ماند و جدول‌ها و ایندکس‌ها و کلیدهای خارجی درست ساخته می‌شوند.
 */
@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        BoxMakingDatabase::class.java,
    )

    @Test
    fun migrate1To2_preservesTemplatesAndCreatesNewTables() {
        helper.createDatabase(TEST_DB, 1).apply {
            insertTemplateV1(this)
            insertMinimalTemplateV1(this)
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 2, true, MIGRATION_1_2)

        assertEquals(2, count(db, "cutting_templates"))
        db.query(
            "SELECT code, name, customerName, customerId, lengthMm, widthMm, perSheet, notes " +
                "FROM cutting_templates WHERE id = 1",
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("D-101", cursor.getString(0))
            assertEquals("قالب جعبه پستی", cursor.getString(1))
            assertEquals("برند نمونه", cursor.getString(2))
            assertTrue(cursor.isNull(3))
            assertEquals(320.5, cursor.getDouble(4), 0.0)
            assertEquals(210.25, cursor.getDouble(5), 0.0)
            assertEquals(4, cursor.getInt(6))
            assertEquals("تیغ تازه", cursor.getString(7))
        }
        db.query(
            "SELECT customerName, lengthMm, material, madeAt FROM cutting_templates WHERE id = 2",
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertTrue(cursor.isNull(0))
            assertTrue(cursor.isNull(1))
            assertTrue(cursor.isNull(2))
            assertTrue(cursor.isNull(3))
        }

        // جدول‌های تازه نسخه ۲ ساخته شده‌اند و خالی‌اند.
        assertEquals(0, count(db, "customers"))
        assertEquals(0, count(db, "invoices"))
        assertEquals(0, count(db, "invoice_items"))

        // ایندکس‌های نسخه ۲ هست و ایندکس یکتای کد قالب کار می‌کند.
        assertTrue(indexExists(db, "index_cutting_templates_code"))
        assertTrue(indexExists(db, "index_invoices_number"))
        assertTrue(indexExists(db, "index_invoices_customerId"))
        assertTrue(indexExists(db, "index_invoice_items_invoiceId"))
        assertTrue(indexExists(db, "index_invoice_items_templateId"))
        try {
            db.execSQL(
                "INSERT INTO cutting_templates (code, name, boxType, status, usageCount, createdAt, updatedAt) " +
                    "VALUES ('D-101', 'قالب تکراری', 'mailer', 'active', 0, 1, 1)",
            )
            fail("کد تکراری قالب باید با ایندکس یکتا رد شود")
        } catch (expected: SQLiteConstraintException) {
            // رفتار درست ایندکس یکتا.
        }
    }

    @Test
    fun migrate2To3_preservesCustomerInvoiceItemsAndBalance() {
        helper.createDatabase(TEST_DB, 2).apply {
            insertTemplateV1(this)
            execSQL(
                "INSERT INTO customers (id, name, brand, mobile, phone, address, notes, isSample, createdAt, updatedAt) " +
                    "VALUES (1, 'مشتری نمونه', 'برند نمونه', '09120000000', NULL, 'تهران، بازار', NULL, 0, 1000, 2000)",
            )
            execSQL("UPDATE cutting_templates SET customerId = 1 WHERE id = 1")
            execSQL(
                "INSERT INTO invoices (id, number, type, status, issuedAt, dueAt, customerId, customerName, " +
                    "discount, subtotal, total, paidAmount, notes, isSample, createdAt, updatedAt) " +
                    "VALUES (1, '1001', 'invoice', 'partial', 3000, 4000, 1, 'مشتری نمونه', " +
                    "0, 1500000, 1500000, 500000, NULL, 0, 3000, 3000)",
            )
            execSQL(
                "INSERT INTO invoice_items (id, invoiceId, templateId, description, quantity, unitPrice, lineTotal, sortOrder) " +
                    "VALUES (1, 1, 1, 'جعبه پستی', 100, 15000, 1500000, 0)",
            )
            execSQL(
                "INSERT INTO invoice_items (id, invoiceId, templateId, description, quantity, unitPrice, lineTotal, sortOrder) " +
                    "VALUES (2, 1, NULL, 'هزینه ارسال', 1, 0, 0, 1)",
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 3, true, MIGRATION_2_3)

        // قالب و مشتری و فاکتور و ردیف‌ها مانده‌اند و ستون تازه null است.
        db.query("SELECT code, customerId, bladeType FROM cutting_templates WHERE id = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("D-101", cursor.getString(0))
            assertEquals(1L, cursor.getLong(1))
            assertTrue(cursor.isNull(2))
        }
        assertEquals("مشتری نمونه", singleString(db, "SELECT name FROM customers WHERE id = 1"))
        assertEquals(1_000_000L, singleLong(db, "SELECT total - paidAmount FROM invoices WHERE id = 1"))
        assertEquals(2, count(db, "invoice_items"))
        assertEquals(1_500_000L, singleLong(db, "SELECT SUM(lineTotal) FROM invoice_items WHERE invoiceId = 1"))

        // رفتار کلید خارجی: حذف مشتری سند را نمی‌برد و فقط اتصال جدا می‌شود.
        // Room در برنامه کلید خارجی را فعال می‌کند؛ در تست هم همان را روشن کن.
        db.execSQL("PRAGMA foreign_keys = ON")
        db.execSQL("DELETE FROM customers WHERE id = 1")
        assertNull(singleLongOrNull(db, "SELECT customerId FROM invoices WHERE id = 1"))
        assertEquals(1, count(db, "invoices"))

        // حذف قالب فقط اتصال ردیف را جدا می‌کند.
        db.execSQL("DELETE FROM cutting_templates WHERE id = 1")
        assertNull(singleLongOrNull(db, "SELECT templateId FROM invoice_items WHERE id = 1"))
        assertEquals(2, count(db, "invoice_items"))

        // حذف فاکتور ردیف‌هایش را CASCADE می‌برد.
        db.execSQL("DELETE FROM invoices WHERE id = 1")
        assertEquals(0, count(db, "invoice_items"))
    }

    @Test
    fun migrate1To3_preservesTemplates() {
        helper.createDatabase(TEST_DB, 1).apply {
            insertTemplateV1(this)
            insertMinimalTemplateV1(this)
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 3, true, MIGRATION_1_2, MIGRATION_2_3)

        assertEquals(2, count(db, "cutting_templates"))
        assertEquals(0, count(db, "customers"))
        assertEquals(0, count(db, "invoices"))
        db.query("SELECT name, heightMm, bladeType FROM cutting_templates WHERE id = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("قالب جعبه پستی", cursor.getString(0))
            assertEquals(90.0, cursor.getDouble(1), 0.0)
            assertTrue(cursor.isNull(2))
        }
        assertTrue(indexExists(db, "index_cutting_templates_code"))
        assertTrue(indexExists(db, "index_invoices_number"))
    }

    @Test
    fun migrate3To4_preservesDataDefaultsAndSeedsCounter() {
        helper.createDatabase(TEST_DB, 3).apply {
            insertTemplateV1(this)
            execSQL("UPDATE cutting_templates SET bladeType = '2pt', customerId = 1 WHERE id = 1")
            execSQL(
                "INSERT INTO customers (id, name, brand, mobile, phone, address, notes, isSample, createdAt, updatedAt) " +
                    "VALUES (1, 'مشتری نمونه', 'برند نمونه', '09120000000', NULL, 'تهران، بازار', NULL, 0, 1000, 2000)",
            )
            // فاکتور مانده‌دار، پیش‌فاکتور و فاکتور با شماره پیشونددار؛
            // بزرگ‌ترین شماره عددی ۱۰۱۰ است و شمارنده باید از آن شروع شود.
            execSQL(
                "INSERT INTO invoices (id, number, type, status, issuedAt, dueAt, customerId, customerName, " +
                    "discount, subtotal, total, paidAmount, notes, isSample, createdAt, updatedAt) " +
                    "VALUES (1, '1001', 'invoice', 'partial', 3000, 4000, 1, 'مشتری نمونه', " +
                    "0, 1500000, 1500000, 500000, NULL, 0, 3000, 3000)",
            )
            execSQL(
                "INSERT INTO invoices (id, number, type, status, issuedAt, dueAt, customerId, customerName, " +
                    "discount, subtotal, total, paidAmount, notes, isSample, createdAt, updatedAt) " +
                    "VALUES (2, '1007', 'proforma', 'issued', 3000, NULL, 1, 'مشتری نمونه', " +
                    "0, 800000, 800000, 0, NULL, 0, 3000, 3000)",
            )
            execSQL(
                "INSERT INTO invoices (id, number, type, status, issuedAt, dueAt, customerId, customerName, " +
                    "discount, subtotal, total, paidAmount, notes, isSample, createdAt, updatedAt) " +
                    "VALUES (3, 'INV-1010', 'invoice', 'paid', 3000, NULL, NULL, NULL, " +
                    "0, 200000, 200000, 200000, NULL, 0, 3000, 3000)",
            )
            execSQL(
                "INSERT INTO invoice_items (id, invoiceId, templateId, description, quantity, unitPrice, lineTotal, sortOrder) " +
                    "VALUES (1, 1, 1, 'جعبه پستی', 100, 15000, 1500000, 0)",
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 4, true, MIGRATION_3_4)

        // داده قبلی مانده و ستون‌های تازه پیش‌فرض امن گرفته‌اند.
        db.query(
            "SELECT bladeType, photoPath FROM cutting_templates WHERE id = 1",
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("2pt", cursor.getString(0))
            assertTrue(cursor.isNull(1))
        }
        db.query(
            "SELECT surchargeBasisPoints, surchargeAmount, deliveryStatus, receiptPhotoPath, " +
                "issuedConfirmedAt, lastPaymentType, lastPaymentAmount, lastPaymentAt, " +
                "lastPaymentCheckNumber, lastPaymentCheckDueAt, total - paidAmount " +
                "FROM invoices WHERE id = 1",
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(0, cursor.getInt(0))
            assertEquals(0L, cursor.getLong(1))
            assertEquals("not_sent", cursor.getString(2))
            assertTrue(cursor.isNull(3))
            assertTrue(cursor.isNull(4))
            assertTrue(cursor.isNull(5))
            assertTrue(cursor.isNull(6))
            assertTrue(cursor.isNull(7))
            assertTrue(cursor.isNull(8))
            assertTrue(cursor.isNull(9))
            assertEquals(1_000_000L, cursor.getLong(10))
        }
        assertEquals(3, count(db, "invoices"))
        assertEquals(1, count(db, "invoice_items"))

        // مانده باز فقط فاکتور است؛ پیش‌فاکتور ۸۰۰ هزار تومانی شمرده نمی‌شود.
        assertEquals(
            1_000_000L,
            singleLong(
                db,
                "SELECT IFNULL(SUM(total - paidAmount), 0) FROM invoices " +
                    "WHERE type = 'invoice' AND status IN ('issued', 'partial')",
            ),
        )

        // شمارنده از بزرگ‌ترین شماره عددی موجود پر شده تا شماره حذف‌شده
        // دوباره استفاده نشود؛ جدول پرداخت خالی و ایندکسش ساخته شده است.
        assertEquals(
            1010L,
            singleLong(
                db,
                "SELECT `value` FROM document_counters WHERE `key` = 'invoice_number'",
            ),
        )
        assertEquals(0, count(db, "invoice_payments"))
        assertTrue(indexExists(db, "index_invoice_payments_invoiceId"))

        // دفتر پرداخت: ثبت چک و حذف CASCADE با حذف فاکتور.
        db.execSQL("PRAGMA foreign_keys = ON")
        db.execSQL(
            "INSERT INTO invoice_payments (invoiceId, amount, type, checkNumber, checkDueAt, paidAt, createdAt) " +
                "VALUES (1, 500000, 'check', '12345', 9000, 5000, 5000)",
        )
        assertEquals(1, count(db, "invoice_payments"))
        db.execSQL("DELETE FROM invoices WHERE id = 1")
        assertEquals(0, count(db, "invoice_payments"))
        assertEquals(0, count(db, "invoice_items"))
        // حذف سند شمارنده را عقب نمی‌برد.
        assertEquals(
            1010L,
            singleLong(
                db,
                "SELECT `value` FROM document_counters WHERE `key` = 'invoice_number'",
            ),
        )
    }

    @Test
    fun migrate3To4_withoutInvoices_counterStartsAtBase() {
        helper.createDatabase(TEST_DB, 3).apply {
            insertTemplateV1(this)
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 4, true, MIGRATION_3_4)

        assertEquals(1, count(db, "cutting_templates"))
        assertEquals(
            1000L,
            singleLong(
                db,
                "SELECT `value` FROM document_counters WHERE `key` = 'invoice_number'",
            ),
        )
    }

    @Test
    fun migrate1To4_preservesTemplates() {
        helper.createDatabase(TEST_DB, 1).apply {
            insertTemplateV1(this)
            insertMinimalTemplateV1(this)
            close()
        }

        val db = helper.runMigrationsAndValidate(
            TEST_DB,
            4,
            true,
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
        )

        assertEquals(2, count(db, "cutting_templates"))
        assertEquals(0, count(db, "invoices"))
        assertEquals(0, count(db, "invoice_payments"))
        assertEquals(
            1000L,
            singleLong(
                db,
                "SELECT `value` FROM document_counters WHERE `key` = 'invoice_number'",
            ),
        )
        db.query("SELECT name, bladeType, photoPath FROM cutting_templates WHERE id = 1")
            .use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("قالب جعبه پستی", cursor.getString(0))
                assertTrue(cursor.isNull(1))
                assertTrue(cursor.isNull(2))
            }
    }

    @Test
    fun migrate4To5_preservesDataAndDefaults() {
        helper.createDatabase(TEST_DB, 4).apply {
            insertTemplateV1(this)
            execSQL(
                "UPDATE cutting_templates SET bladeType = '2pt', " +
                    "photoPath = 'templates/d101.jpg' WHERE id = 1",
            )
            execSQL(
                "INSERT INTO customers (id, name, brand, mobile, phone, address, notes, isSample, createdAt, updatedAt) " +
                    "VALUES (1, 'مشتری نمونه', 'برند نمونه', '09120000000', NULL, NULL, NULL, 0, 1000, 2000)",
            )
            execSQL(
                "INSERT INTO invoices (id, number, type, status, issuedAt, dueAt, customerId, customerName, " +
                    "discount, subtotal, total, paidAmount, notes, isSample, createdAt, updatedAt, " +
                    "surchargeBasisPoints, surchargeAmount, deliveryStatus) " +
                    "VALUES (1, '1001', 'invoice', 'partial', 3000, 4000, 1, 'مشتری نمونه', " +
                    "0, 1500000, 1500000, 500000, 'یادداشت داخلی', 0, 3000, 3000, 0, 0, 'sent')",
            )
            execSQL(
                "INSERT INTO invoice_items (id, invoiceId, templateId, description, quantity, unitPrice, lineTotal, sortOrder) " +
                    "VALUES (1, 1, 1, 'جعبه پستی', 100, 15000, 1500000, 0)",
            )
            execSQL(
                "INSERT INTO invoice_payments (invoiceId, amount, type, checkNumber, checkDueAt, paidAt, createdAt) " +
                    "VALUES (1, 500000, 'cash', NULL, NULL, 5000, 5000)",
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 5, true, MIGRATION_4_5)

        // قالب مانده و ستاره‌اش خاموش است.
        db.query(
            "SELECT code, bladeType, photoPath, isStarred FROM cutting_templates WHERE id = 1",
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("D-101", cursor.getString(0))
            assertEquals("2pt", cursor.getString(1))
            assertEquals("templates/d101.jpg", cursor.getString(2))
            assertEquals(0, cursor.getInt(3))
        }
        // سند و مانده و یادداشت داخلی مانده‌اند؛ ستون‌های تازه پیش‌فرض امن دارند:
        // هزینه اضافی صفر، مالیات خاموش با درصد ۱۰ و توضیحات چاپی خالی.
        db.query(
            "SELECT notes, extraFee, extraFeeLabel, vatEnabled, vatBasisPoints, " +
                "vatAmount, printNotes, total - paidAmount FROM invoices WHERE id = 1",
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("یادداشت داخلی", cursor.getString(0))
            assertEquals(0L, cursor.getLong(1))
            assertTrue(cursor.isNull(2))
            assertEquals(0, cursor.getInt(3))
            assertEquals(1000, cursor.getInt(4))
            assertEquals(0L, cursor.getLong(5))
            assertTrue(cursor.isNull(6))
            assertEquals(1_000_000L, cursor.getLong(7))
        }
        // ردیف مانده و واحدش «عدد» و تخفیف واحدش صفر است.
        db.query(
            "SELECT description, quantity, unit, unitDiscountMode, unitDiscountValue, lineTotal " +
                "FROM invoice_items WHERE id = 1",
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("جعبه پستی", cursor.getString(0))
            assertEquals(100, cursor.getInt(1))
            assertEquals("عدد", cursor.getString(2))
            assertEquals("amount", cursor.getString(3))
            assertEquals(0L, cursor.getLong(4))
            assertEquals(1_500_000L, cursor.getLong(5))
        }
        assertEquals(1, count(db, "invoice_payments"))
        assertEquals(1, count(db, "customers"))
    }

    @Test
    fun migrate1To5_preservesTemplates() {
        helper.createDatabase(TEST_DB, 1).apply {
            insertTemplateV1(this)
            insertMinimalTemplateV1(this)
            close()
        }

        val db = helper.runMigrationsAndValidate(
            TEST_DB,
            5,
            true,
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
        )

        assertEquals(2, count(db, "cutting_templates"))
        assertEquals(0, count(db, "invoices"))
        assertEquals(0, count(db, "invoice_items"))
        db.query("SELECT name, isStarred FROM cutting_templates WHERE id = 1")
            .use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("قالب جعبه پستی", cursor.getString(0))
                assertEquals(0, cursor.getInt(1))
            }
    }

    @Test
    fun migrate5To6_preservesDataCreatesExpensesAndSeedsCategories() {
        helper.createDatabase(TEST_DB, 5).apply {
            insertTemplateV1(this)
            execSQL(
                "INSERT INTO customers (id, name, brand, mobile, phone, address, notes, isSample, createdAt, updatedAt) " +
                    "VALUES (1, 'مشتری نمونه', 'برند نمونه', '09120000000', NULL, NULL, NULL, 0, 1000, 2000)",
            )
            execSQL(
                "INSERT INTO invoices (id, number, type, status, issuedAt, dueAt, customerId, customerName, " +
                    "discount, subtotal, total, paidAmount, notes, isSample, createdAt, updatedAt, " +
                    "surchargeBasisPoints, surchargeAmount, deliveryStatus, extraFee, vatEnabled, " +
                    "vatBasisPoints, vatAmount) " +
                    "VALUES (1, '1001', 'invoice', 'partial', 3000, 4000, 1, 'مشتری نمونه', " +
                    "0, 1500000, 1500000, 500000, NULL, 0, 3000, 3000, 0, 0, 'sent', 0, 0, 1000, 0)",
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 6, true, MIGRATION_5_6)

        // داده قبلی مانده و جدول‌های حساب کارگاه ساخته شده‌اند.
        assertEquals(1, count(db, "cutting_templates"))
        assertEquals(1, count(db, "customers"))
        assertEquals(
            1_000_000L,
            singleLong(db, "SELECT total - paidAmount FROM invoices WHERE id = 1"),
        )
        assertEquals(0, count(db, "expenses"))
        assertEquals(11, count(db, "expense_categories"))
        assertEquals(
            "مقوا و ورق",
            singleString(
                db,
                "SELECT name FROM expense_categories ORDER BY sortOrder ASC LIMIT 1",
            ),
        )
        assertTrue(indexExists(db, "index_expenses_expenseAt"))
        assertTrue(indexExists(db, "index_expenses_invoiceId"))
        assertTrue(
            indexExists(db, "index_expenses_recurringSourceId_recurringMonthKey"),
        )
        assertTrue(indexExists(db, "index_expense_categories_name"))

        // خرج وصل به مشتری و قالب و فاکتور ثبت می‌شود و حذف آن‌ها خرج را
        // نمی‌برد، فقط اتصال جدا می‌شود و نام snapshot می‌ماند.
        db.execSQL("PRAGMA foreign_keys = ON")
        db.execSQL(
            "INSERT INTO expenses (id, title, amount, categoryName, expenseAt, paymentType, " +
                "customerId, customerName, templateId, templateName, invoiceId, invoiceNumber, " +
                "isRecurring, recurringDay, createdAt, updatedAt) " +
                "VALUES (1, 'خرید مقوا', 300000, 'مقوا و ورق', 5000, 'cash', " +
                "1, 'مشتری نمونه', 1, 'قالب جعبه پستی (D-101)', 1, '1001', 0, NULL, 5000, 5000)",
        )
        db.execSQL("DELETE FROM customers WHERE id = 1")
        db.execSQL("DELETE FROM cutting_templates WHERE id = 1")
        db.execSQL("DELETE FROM invoices WHERE id = 1")
        assertEquals(1, count(db, "expenses"))
        db.query(
            "SELECT customerId, customerName, templateId, templateName, " +
                "invoiceId, invoiceNumber, amount FROM expenses WHERE id = 1",
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertTrue(cursor.isNull(0))
            assertEquals("مشتری نمونه", cursor.getString(1))
            assertTrue(cursor.isNull(2))
            assertEquals("قالب جعبه پستی (D-101)", cursor.getString(3))
            assertTrue(cursor.isNull(4))
            assertEquals("1001", cursor.getString(5))
            assertEquals(300_000L, cursor.getLong(6))
        }

        // نمونه ماهانه خرج تکرارشونده برای یک ماه دوبار ساخته نمی‌شود.
        db.execSQL(
            "INSERT INTO expenses (title, amount, categoryName, expenseAt, paymentType, " +
                "isRecurring, recurringSourceId, recurringMonthKey, createdAt, updatedAt) " +
                "VALUES ('اجاره', 2000000, 'اجاره', 6000, 'cash', 0, 99, '1405-10', 6000, 6000)",
        )
        try {
            db.execSQL(
                "INSERT INTO expenses (title, amount, categoryName, expenseAt, paymentType, " +
                    "isRecurring, recurringSourceId, recurringMonthKey, createdAt, updatedAt) " +
                    "VALUES ('اجاره', 2000000, 'اجاره', 6000, 'cash', 0, 99, '1405-10', 6000, 6000)",
            )
            fail("خرج تکرارشونده یک ماه نباید دوبار ساخته شود")
        } catch (expected: SQLiteConstraintException) {
            // رفتار درست ایندکس یکتا.
        }
    }

    @Test
    fun migrate1To6_preservesTemplates() {
        helper.createDatabase(TEST_DB, 1).apply {
            insertTemplateV1(this)
            insertMinimalTemplateV1(this)
            close()
        }

        val db = helper.runMigrationsAndValidate(
            TEST_DB,
            6,
            true,
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
        )

        assertEquals(2, count(db, "cutting_templates"))
        assertEquals(0, count(db, "expenses"))
        assertEquals(11, count(db, "expense_categories"))
        db.query("SELECT name, isStarred FROM cutting_templates WHERE id = 1")
            .use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("قالب جعبه پستی", cursor.getString(0))
                assertEquals(0, cursor.getInt(1))
            }
    }

    @Test
    fun migrate6To7_renamesBladeCategoryAndKeepsExpenses() {
        helper.createDatabase(TEST_DB, 6).apply {
            execSQL(
                "INSERT INTO expense_categories (id, name, isCustom, sortOrder, createdAt) " +
                    "VALUES (1, 'تیغ و قالب‌سازی', 0, 2, 0), " +
                    "(2, 'مقوا و ورق', 0, 0, 0)",
            )
            execSQL(
                "INSERT INTO expenses (id, title, amount, categoryName, expenseAt, paymentType, " +
                    "isRecurring, createdAt, updatedAt) VALUES " +
                    "(1, 'تیغ تازه', 400000, 'تیغ و قالب‌سازی', 5000, 'cash', 0, 5000, 5000), " +
                    "(2, 'خرید مقوا', 300000, 'مقوا و ورق', 6000, 'cash', 0, 6000, 6000)",
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 7, true, MIGRATION_6_7)

        // خرج قبلی مانده، نام دسته‌اش تازه شده و جزئیاتش خالی است.
        assertEquals(2, count(db, "expenses"))
        assertEquals(
            "تیغ و قالب و زینک",
            singleString(db, "SELECT categoryName FROM expenses WHERE id = 1"),
        )
        db.query("SELECT categoryDetail FROM expenses WHERE id = 1")
            .use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertTrue(cursor.isNull(0))
            }
        assertEquals(
            1L,
            singleLong(
                db,
                "SELECT COUNT(*) FROM expense_categories " +
                    "WHERE name = 'تیغ و قالب و زینک'",
            ),
        )
        assertEquals(
            0L,
            singleLong(
                db,
                "SELECT COUNT(*) FROM expense_categories " +
                    "WHERE name = 'تیغ و قالب‌سازی'",
            ),
        )
        // جزئیات تیک‌خورده روی خرج تازه ذخیره می‌شود.
        db.execSQL(
            "UPDATE expenses SET categoryDetail = 'تیغ، زینک' WHERE id = 1",
        )
        assertEquals(
            "تیغ، زینک",
            singleString(db, "SELECT categoryDetail FROM expenses WHERE id = 1"),
        )
    }

    @Test
    fun migrate1To7_preservesTemplatesAndSeedsNewCategoryName() {
        helper.createDatabase(TEST_DB, 1).apply {
            insertTemplateV1(this)
            insertMinimalTemplateV1(this)
            close()
        }

        val db = helper.runMigrationsAndValidate(
            TEST_DB,
            7,
            true,
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
            MIGRATION_6_7,
        )

        assertEquals(2, count(db, "cutting_templates"))
        assertEquals(11, count(db, "expense_categories"))
        assertEquals(
            1L,
            singleLong(
                db,
                "SELECT COUNT(*) FROM expense_categories " +
                    "WHERE name = 'تیغ و قالب و زینک'",
            ),
        )
    }


    @Test
    fun migrate7To8_movesLegacyExtraFeeAndKeepsItemsAndPayments() {
        helper.createDatabase(TEST_DB, 7).apply {
            execSQL(
                "INSERT INTO customers (id, name, brand, mobile, phone, address, notes, isSample, createdAt, updatedAt) " +
                    "VALUES (1, 'مشتری نمونه', 'برند نمونه', '09120000000', NULL, NULL, NULL, 0, 1000, 2000)",
            )
            // سند با هزینه اضافی قدیمی و برچسب، سند با هزینه بدون
            // برچسب و سند بدون هزینه اضافی.
            execSQL(
                "INSERT INTO invoices (id, number, type, status, issuedAt, customerId, customerName, " +
                    "discount, subtotal, total, paidAmount, isSample, createdAt, updatedAt, " +
                    "extraFee, extraFeeLabel) VALUES " +
                    "(1, '1001', 'invoice', 'partial', 3000, 1, 'مشتری نمونه', " +
                    "0, 1500000, 1550000, 500000, 0, 3000, 3000, 50000, 'بسته‌بندی'), " +
                    "(2, '1002', 'invoice', 'issued', 4000, 1, 'مشتری نمونه', " +
                    "0, 200000, 207000, 0, 0, 4000, 4000, 7000, NULL), " +
                    "(3, '1003', 'invoice', 'issued', 5000, 1, 'مشتری نمونه', " +
                    "0, 100000, 100000, 0, 0, 5000, 5000, 0, 'ارسال')",
            )
            execSQL(
                "INSERT INTO invoice_items (id, invoiceId, templateId, description, quantity, " +
                    "unitPrice, lineTotal, sortOrder) VALUES " +
                    "(1, 1, NULL, 'جعبه پستی', 100, 15000, 1500000, 0)",
            )
            execSQL(
                "INSERT INTO invoice_payments (id, invoiceId, amount, type, checkNumber, " +
                    "checkDueAt, paidAt, createdAt) VALUES " +
                    "(1, 1, 500000, 'cash', NULL, NULL, 6000, 6000)",
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 8, true, MIGRATION_7_8)

        // داده قبلی مانده و قیمت خرید ردیف قبلی «ثبت نشده» است.
        assertEquals(3, count(db, "invoices"))
        assertEquals(1, count(db, "invoice_items"))
        assertEquals(1, count(db, "invoice_payments"))
        db.query(
            "SELECT description, purchaseUnitPrice FROM invoice_items WHERE id = 1",
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("جعبه پستی", cursor.getString(0))
            assertTrue(cursor.isNull(1))
        }
        assertEquals(
            1_050_000L,
            singleLong(db, "SELECT total - paidAmount FROM invoices WHERE id = 1"),
        )

        // هزینه اضافی قدیمی غیرصفر به جدول تازه رفته؛ هزینه صفر
        // ردیفی ندارد و برچسب خالی عنوان پیش‌فرض گرفته است.
        assertEquals(2, count(db, "invoice_extra_charges"))
        db.query(
            "SELECT invoiceId, title, amount, sortOrder FROM invoice_extra_charges " +
                "ORDER BY invoiceId ASC",
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(1L, cursor.getLong(0))
            assertEquals("بسته‌بندی", cursor.getString(1))
            assertEquals(50_000L, cursor.getLong(2))
            assertEquals(0, cursor.getInt(3))
            assertTrue(cursor.moveToNext())
            assertEquals(2L, cursor.getLong(0))
            assertEquals("هزینه اضافی", cursor.getString(1))
            assertEquals(7_000L, cursor.getLong(2))
        }
        assertTrue(indexExists(db, "index_invoice_extra_charges_invoiceId"))

        // گزینه سفارشی هیچ seedی ندارد، به‌خصوص برای نوع جعبه.
        assertEquals(0, count(db, "custom_options"))
        assertTrue(indexExists(db, "index_custom_options_listKey_value"))
        db.execSQL(
            "INSERT INTO custom_options (listKey, value, sortOrder, createdAt) " +
                "VALUES ('box_type', 'جعبه پستی', 0, 7000)",
        )
        // همان مقدار در فهرست دیگر مجاز است ولی در همان فهرست نه.
        db.execSQL(
            "INSERT INTO custom_options (listKey, value, sortOrder, createdAt) " +
                "VALUES ('material', 'جعبه پستی', 0, 7000)",
        )
        try {
            db.execSQL(
                "INSERT INTO custom_options (listKey, value, sortOrder, createdAt) " +
                    "VALUES ('box_type', 'جعبه پستی', 1, 8000)",
            )
            fail("گزینه تکراری یک فهرست باید با ایندکس یکتا رد شود")
        } catch (expected: SQLiteConstraintException) {
            // رفتار درست ایندکس یکتا.
        }

        // قیمت خرید تازه ذخیره می‌شود و حذف فاکتور هزینه و پرداخت و
        // ردیفش را CASCADE می‌برد.
        db.execSQL(
            "UPDATE invoice_items SET purchaseUnitPrice = 9000 WHERE id = 1",
        )
        assertEquals(
            9_000L,
            singleLong(
                db,
                "SELECT purchaseUnitPrice FROM invoice_items WHERE id = 1",
            ),
        )
        db.execSQL("PRAGMA foreign_keys = ON")
        db.execSQL("DELETE FROM invoices WHERE id = 1")
        assertEquals(0, count(db, "invoice_items"))
        assertEquals(0, count(db, "invoice_payments"))
        assertEquals(
            1L,
            singleLong(
                db,
                "SELECT COUNT(*) FROM invoice_extra_charges WHERE invoiceId = 2",
            ),
        )
    }

    @Test
    fun migrate1To8_preservesTemplatesAndCreatesNewTables() {
        helper.createDatabase(TEST_DB, 1).apply {
            insertTemplateV1(this)
            insertMinimalTemplateV1(this)
            close()
        }

        val db = helper.runMigrationsAndValidate(
            TEST_DB,
            8,
            true,
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
            MIGRATION_6_7,
            MIGRATION_7_8,
        )

        assertEquals(2, count(db, "cutting_templates"))
        assertEquals(0, count(db, "invoices"))
        assertEquals(0, count(db, "invoice_extra_charges"))
        assertEquals(0, count(db, "custom_options"))
        assertEquals(11, count(db, "expense_categories"))
        assertEquals(
            1000L,
            singleLong(
                db,
                "SELECT `value` FROM document_counters WHERE `key` = 'invoice_number'",
            ),
        )
        db.query("SELECT name, isStarred FROM cutting_templates WHERE id = 1")
            .use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("قالب جعبه پستی", cursor.getString(0))
                assertEquals(0, cursor.getInt(1))
            }
    }

    @Test
    fun migrate8To9_preservesTemplateAndAddsGlossCellophanePrintType() {
        helper.createDatabase(TEST_DB, 8).apply {
            insertTemplateV1(this)
            insertMinimalTemplateV1(this)
            execSQL(
                "UPDATE cutting_templates SET bladeType = '2pt', " +
                    "photoPath = 'templates/d101.jpg', isStarred = 1 " +
                    "WHERE id = 1",
            )
            execSQL(
                "INSERT INTO custom_options (listKey, value, sortOrder, createdAt) " +
                    "VALUES ('box_type', 'کشویی', 0, 7000)",
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 9, true, MIGRATION_8_9)

        // قالب قبلی با همه داده‌اش مانده؛ از جمله ضخامت و چاپ و روکش
        // قدیمی و عکس و ستاره. ستون‌های تازه «ثبت نشده» (null) هستند.
        assertEquals(2, count(db, "cutting_templates"))
        db.query(
            "SELECT code, name, material, thicknessMm, printCoating, " +
                "bladeType, photoPath, isStarred, glossLengthMm, " +
                "glossWidthMm, perGloss, hasCellophane, " +
                "cellophaneLengthMm, cellophaneWidthMm, printType " +
                "FROM cutting_templates WHERE id = 1",
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("D-101", cursor.getString(0))
            assertEquals("قالب جعبه پستی", cursor.getString(1))
            assertEquals("مقوای سه‌لا", cursor.getString(2))
            assertEquals(1.5, cursor.getDouble(3), 0.0)
            assertTrue(cursor.isNull(4))
            assertEquals("2pt", cursor.getString(5))
            assertEquals("templates/d101.jpg", cursor.getString(6))
            assertEquals(1, cursor.getInt(7))
            for (index in 8..14) {
                assertTrue("ستون تازه $index باید null باشد", cursor.isNull(index))
            }
        }
        // گزینه سفارشی قبلی مانده و لیست نوع چاپ seedی ندارد.
        assertEquals(1, count(db, "custom_options"))
        assertEquals(
            0L,
            singleLong(
                db,
                "SELECT COUNT(*) FROM custom_options " +
                    "WHERE listKey = 'print_type'",
            ),
        )

        // مقدارهای تازه ذخیره و خوانده می‌شوند؛ سلفون دارد با ابعادش.
        db.execSQL(
            "UPDATE cutting_templates SET glossLengthMm = 700.0, " +
                "glossWidthMm = 500.0, perGloss = 6, hasCellophane = 1, " +
                "cellophaneLengthMm = 720.0, cellophaneWidthMm = 520.0, " +
                "printType = 'افست' WHERE id = 1",
        )
        db.execSQL(
            "UPDATE cutting_templates SET hasCellophane = 0 WHERE id = 2",
        )
        db.query(
            "SELECT glossLengthMm, glossWidthMm, perGloss, hasCellophane, " +
                "cellophaneLengthMm, cellophaneWidthMm, printType " +
                "FROM cutting_templates WHERE id = 1",
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(700.0, cursor.getDouble(0), 0.0)
            assertEquals(500.0, cursor.getDouble(1), 0.0)
            assertEquals(6, cursor.getInt(2))
            assertEquals(1, cursor.getInt(3))
            assertEquals(720.0, cursor.getDouble(4), 0.0)
            assertEquals(520.0, cursor.getDouble(5), 0.0)
            assertEquals("افست", cursor.getString(6))
        }
        assertEquals(
            0L,
            singleLong(
                db,
                "SELECT hasCellophane FROM cutting_templates WHERE id = 2",
            ),
        )
        // گزینه نوع چاپ در همان جدول با کلید خودش می‌نشیند.
        db.execSQL(
            "INSERT INTO custom_options (listKey, value, sortOrder, createdAt) " +
                "VALUES ('print_type', 'افست', 0, 8000)",
        )
        assertEquals(2, count(db, "custom_options"))
    }

    @Test
    fun migrate1To9_preservesTemplates() {
        helper.createDatabase(TEST_DB, 1).apply {
            insertTemplateV1(this)
            insertMinimalTemplateV1(this)
            close()
        }

        val db = helper.runMigrationsAndValidate(
            TEST_DB,
            9,
            true,
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
            MIGRATION_6_7,
            MIGRATION_7_8,
            MIGRATION_8_9,
        )

        assertEquals(2, count(db, "cutting_templates"))
        assertEquals(0, count(db, "custom_options"))
        assertEquals(11, count(db, "expense_categories"))
        db.query(
            "SELECT name, thicknessMm, glossLengthMm, hasCellophane, " +
                "printType FROM cutting_templates WHERE id = 1",
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("قالب جعبه پستی", cursor.getString(0))
            assertEquals(1.5, cursor.getDouble(1), 0.0)
            assertTrue(cursor.isNull(2))
            assertTrue(cursor.isNull(3))
            assertTrue(cursor.isNull(4))
        }
    }

    private fun insertTemplateV1(db: SupportSQLiteDatabase) {
        db.execSQL(
            "INSERT INTO cutting_templates (id, code, name, customerName, customerId, boxType, status, " +
                "lengthMm, widthMm, heightMm, sheetWidthMm, sheetHeightMm, perSheet, material, thicknessMm, " +
                "printCoating, storageLocation, madeAt, maker, madeCost, usageCount, lastUsedAt, notes, tags, " +
                "createdAt, updatedAt) VALUES (1, 'D-101', 'قالب جعبه پستی', 'برند نمونه', NULL, 'mailer', " +
                "'active', 320.5, 210.25, 90.0, 700.0, 1000.0, 4, 'مقوای سه‌لا', 1.5, NULL, 'قفسه ۲', " +
                "1500, 'کارگاه', 250000, 3, 2500, 'تیغ تازه', NULL, 1000, 2000)",
        )
    }

    private fun insertMinimalTemplateV1(db: SupportSQLiteDatabase) {
        db.execSQL(
            "INSERT INTO cutting_templates (id, code, name, customerName, customerId, boxType, status, " +
                "usageCount, createdAt, updatedAt) VALUES (2, 'D-102', 'قالب ساده', NULL, NULL, 'other', " +
                "'active', 0, 1000, 1000)",
        )
    }

    private fun count(db: SupportSQLiteDatabase, table: String): Int =
        singleLong(db, "SELECT COUNT(*) FROM $table").toInt()

    private fun indexExists(db: SupportSQLiteDatabase, name: String): Boolean =
        singleLong(
            db,
            "SELECT COUNT(*) FROM sqlite_master WHERE type = 'index' AND name = '$name'",
        ) == 1L

    private fun singleString(db: SupportSQLiteDatabase, sql: String): String? =
        db.query(sql).use { cursor ->
            assertTrue(cursor.moveToFirst())
            if (cursor.isNull(0)) null else cursor.getString(0)
        }

    private fun singleLong(db: SupportSQLiteDatabase, sql: String): Long =
        db.query(sql).use { cursor ->
            assertTrue(cursor.moveToFirst())
            cursor.getLong(0)
        }

    private fun singleLongOrNull(db: SupportSQLiteDatabase, sql: String): Long? =
        db.query(sql).use { cursor ->
            assertTrue(cursor.moveToFirst())
            if (cursor.isNull(0)) null else cursor.getLong(0)
        }

    private companion object {
        const val TEST_DB = "migration-test.db"
    }
}
