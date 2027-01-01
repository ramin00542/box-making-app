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
class DatabaseMigrationTestPart3 {
    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        BoxMakingDatabase::class.java,
    )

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

}
