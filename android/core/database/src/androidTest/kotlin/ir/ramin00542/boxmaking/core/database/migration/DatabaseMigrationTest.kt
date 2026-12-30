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
 * تست مهاجرت Room با اسکیماهای commit‌شده نسخه‌های ۱ تا ۳.
 *
 * اسکیمای نسخه ۱ از موجودیت کامیت 23d4c83 و نسخه ۲ از موجودیت‌های کامیت
 * 50be7f3 بازسازی شده‌اند و نسخه ۳ همان اسکیمای فعلی برنامه است. داده‌ها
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
