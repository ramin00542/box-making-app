package ir.ramin00542.boxmaking.core.database.migration

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ir.ramin00542.boxmaking.core.database.BoxMakingDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * تست مهاجرت ۱۰ به ۱۱: بخش کارگاه (تأمین‌کننده، انبار، خرید، پرداخت
 * جدا و برگشت از فروش)، سندهای دستی دفتر حساب شخص‌محور
 * (`ledger_entries`) و وضعیت تحویل فاکتور. فاکتور موجود می‌ماند و
 * «تحویل‌نشده» است؛ حذف تأمین‌کننده و ماده و فاکتور فروش فقط اتصال
 * سندها را جدا می‌کند و حذف فاکتور خرید ردیف‌هایش را می‌برد.
 */
@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTestPart5 {
    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        BoxMakingDatabase::class.java,
    )

    private fun count(db: SupportSQLiteDatabase, table: String): Int =
        singleLong(db, "SELECT COUNT(*) FROM $table").toInt()

    private fun singleLong(db: SupportSQLiteDatabase, sql: String): Long =
        db.query(sql).use { cursor ->
            assertTrue(cursor.moveToFirst())
            cursor.getLong(0)
        }

    private fun singleLongOrNull(
        db: SupportSQLiteDatabase,
        sql: String,
    ): Long? = db.query(sql).use { cursor ->
        assertTrue(cursor.moveToFirst())
        if (cursor.isNull(0)) null else cursor.getLong(0)
    }

    private fun singleText(db: SupportSQLiteDatabase, sql: String): String =
        db.query(sql).use { cursor ->
            assertTrue(cursor.moveToFirst())
            cursor.getString(0)
        }

    private companion object {
        const val TEST_DB = "migration-test.db"
    }

    @Test
    fun migrate10To11_keepsInvoiceAndWorkshopForeignKeysBehave() {
        helper.createDatabase(TEST_DB, 10).apply {
            execSQL(
                "INSERT INTO customers (id, name, brand, mobile, phone, " +
                    "address, notes, isSample, createdAt, updatedAt) VALUES " +
                    "(1, 'مشتری نمونه', NULL, '09120000000', NULL, NULL, " +
                    "NULL, 0, 1000, 2000)",
            )
            execSQL(
                "INSERT INTO invoices (id, number, type, status, issuedAt, " +
                    "customerId, customerName, discount, subtotal, total, " +
                    "paidAmount, isSample, createdAt, updatedAt) VALUES " +
                    "(1, '1001', 'invoice', 'issued', 3000, 1, " +
                    "'مشتری نمونه', 0, 500000, 500000, 0, 0, 3000, 3000)",
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(
            TEST_DB,
            11,
            true,
            MIGRATION_10_11,
        )

        // فاکتور قبلی مانده و تحویل‌نشده است؛ جدول‌های کارگاه خالی‌اند.
        assertEquals(1, count(db, "invoices"))
        assertEquals(
            "not_sent",
            singleText(
                db,
                "SELECT handoverStatus FROM invoices WHERE id = 1",
            ),
        )
        assertEquals(
            500_000L,
            singleLong(db, "SELECT total FROM invoices WHERE id = 1"),
        )
        assertEquals(0, count(db, "suppliers"))
        assertEquals(0, count(db, "materials"))
        assertEquals(0, count(db, "purchase_invoices"))
        assertEquals(0, count(db, "purchase_items"))
        assertEquals(0, count(db, "supplier_payments"))
        assertEquals(0, count(db, "sales_returns"))
        assertEquals(0, count(db, "ledger_entries"))

        // سند دستی دفتر با شخص snapshot و مبلغ جهت‌دار ساخته می‌شود؛
        // دریافتی دستی مشتری مانده طلب را کم می‌کند و منفی است.
        db.execSQL(
            "INSERT INTO ledger_entries (id, personType, personId, " +
                "personName, kind, title, amount, date, note) VALUES " +
                "(1, 'customer', NULL, 'مشتری نمونه', 'receipt', " +
                "'دریافتی', -100000, 8000, '')",
        )
        db.execSQL(
            "INSERT INTO ledger_entries (id, personType, personId, " +
                "personName, kind, title, amount, date, note) VALUES " +
                "(2, 'supplier', NULL, 'مقوا فروش', 'settlement', " +
                "'تسویه حساب', -400000, 9000, 'تسویه کامل')",
        )
        assertEquals(2, count(db, "ledger_entries"))
        assertEquals(
            -100_000L,
            singleLong(
                db,
                "SELECT amount FROM ledger_entries WHERE id = 1",
            ),
        )
        assertNull(
            singleLongOrNull(
                db,
                "SELECT personId FROM ledger_entries WHERE id = 2",
            ),
        )
        assertEquals(
            "settlement",
            singleText(
                db,
                "SELECT kind FROM ledger_entries WHERE id = 2",
            ),
        )

        // سندهای کارگاه با اتصال کامل ساخته می‌شوند.
        db.execSQL("PRAGMA foreign_keys = ON")
        db.execSQL(
            "INSERT INTO suppliers (id, name, mobile, businessName, " +
                "address, createdAt) VALUES (1, 'مقوا فروش', " +
                "'09120000001', 'بازرگانی نمونه', 'بازار', 4000)",
        )
        db.execSQL(
            "INSERT INTO materials (id, name, unit, stockQuantity, " +
                "purchasePrice, salePrice, lowStockThreshold, createdAt) " +
                "VALUES (1, 'مقوای ۳۰۰ گرم', 'ورق', 120, 9000, 12000, " +
                "20, 4000)",
        )
        db.execSQL(
            "INSERT INTO purchase_invoices (id, supplierId, " +
                "supplierName, number, date, total, paidAmount, " +
                "createdAt) VALUES (1, 1, 'مقوا فروش', 'P-1', 5000, " +
                "900000, 400000, 5000)",
        )
        db.execSQL(
            "INSERT INTO purchase_items (id, purchaseId, materialId, " +
                "description, quantity, unitPrice, lineTotal) VALUES " +
                "(1, 1, 1, 'مقوای ۳۰۰ گرم', 100, 9000, 900000)",
        )
        db.execSQL(
            "INSERT INTO supplier_payments (id, supplierId, amount, " +
                "paidAt, note) VALUES (1, 1, 200000, 6000, '')",
        )
        db.execSQL(
            "INSERT INTO sales_returns (id, invoiceId, invoiceNumber, " +
                "customerName, amount, returnedAt, reason, materialId, " +
                "restockQuantity) VALUES (1, 1, '1001', 'مشتری نمونه', " +
                "50000, 7000, 'خرابی', 1, 5)",
        )

        // حذف ماده فقط اتصال ردیف خرید و برگشت را جدا می‌کند.
        db.execSQL("DELETE FROM materials WHERE id = 1")
        assertEquals(1, count(db, "purchase_items"))
        assertEquals(1, count(db, "sales_returns"))
        assertNull(
            singleLongOrNull(
                db,
                "SELECT materialId FROM purchase_items WHERE id = 1",
            ),
        )
        assertNull(
            singleLongOrNull(
                db,
                "SELECT materialId FROM sales_returns WHERE id = 1",
            ),
        )

        // حذف تأمین‌کننده سند خرید و پرداخت را حذف نمی‌کند.
        db.execSQL("DELETE FROM suppliers WHERE id = 1")
        assertEquals(1, count(db, "purchase_invoices"))
        assertEquals(1, count(db, "supplier_payments"))
        assertNull(
            singleLongOrNull(
                db,
                "SELECT supplierId FROM purchase_invoices WHERE id = 1",
            ),
        )
        assertNull(
            singleLongOrNull(
                db,
                "SELECT supplierId FROM supplier_payments WHERE id = 1",
            ),
        )
        assertEquals(
            "مقوا فروش",
            singleText(
                db,
                "SELECT supplierName FROM purchase_invoices WHERE id = 1",
            ),
        )

        // حذف فاکتور فروش برگشت را حذف نمی‌کند؛ فقط اتصالش قطع می‌شود.
        db.execSQL("DELETE FROM invoices WHERE id = 1")
        assertEquals(1, count(db, "sales_returns"))
        assertNull(
            singleLongOrNull(
                db,
                "SELECT invoiceId FROM sales_returns WHERE id = 1",
            ),
        )

        // حذف فاکتور خرید ردیف‌هایش را با خودش می‌برد (CASCADE).
        db.execSQL("DELETE FROM purchase_invoices WHERE id = 1")
        assertEquals(0, count(db, "purchase_invoices"))
        assertEquals(0, count(db, "purchase_items"))
    }
}
