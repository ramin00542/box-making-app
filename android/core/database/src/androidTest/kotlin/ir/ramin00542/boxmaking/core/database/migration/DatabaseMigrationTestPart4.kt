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
 * تست مهاجرت ۹ به ۱۰: پوشه‌بندی فاکتورها. فاکتور موجود می‌ماند و
 * بدون پوشه است، پوشه ساخته و فاکتور به آن وصل می‌شود و حذف پوشه
 * فاکتور را حذف نمی‌کند و فقط `folderId` را خالی می‌کند.
 */
@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTestPart4 {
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

    private companion object {
        const val TEST_DB = "migration-test.db"
    }

    @Test
    fun migrate9To10_keepsInvoiceAndFolderDeleteOnlyDisconnects() {
        helper.createDatabase(TEST_DB, 9).apply {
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
                    "'مشتری نمونه', 0, 500000, 500000, 0, 0, 3000, 3000), " +
                    "(2, '1002', 'invoice', 'issued', 4000, 1, " +
                    "'مشتری نمونه', 0, 200000, 200000, 0, 0, 4000, 4000)",
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(
            TEST_DB,
            10,
            true,
            MIGRATION_9_10,
        )

        // فاکتورهای قبلی مانده‌اند و بدون پوشه‌اند؛ پوشه‌ای نیست.
        assertEquals(2, count(db, "invoices"))
        assertEquals(0, count(db, "invoice_folders"))
        assertNull(
            singleLongOrNull(db, "SELECT folderId FROM invoices WHERE id = 1"),
        )
        assertEquals(
            500_000L,
            singleLong(db, "SELECT total FROM invoices WHERE id = 1"),
        )
        // ایندکس پوشه روی فاکتور و نام یکتای پوشه ساخته شده است.
        assertEquals(
            1L,
            singleLong(
                db,
                "SELECT COUNT(*) FROM sqlite_master WHERE type = 'index' " +
                    "AND name = 'index_invoices_folderId'",
            ),
        )
        assertEquals(
            1L,
            singleLong(
                db,
                "SELECT COUNT(*) FROM sqlite_master WHERE type = 'index' " +
                    "AND name = 'index_invoice_folders_name'",
            ),
        )

        // پوشه ساخته می‌شود و فاکتور اول به آن وصل می‌شود.
        db.execSQL("PRAGMA foreign_keys = ON")
        db.execSQL(
            "INSERT INTO invoice_folders (id, name, createdAt) " +
                "VALUES (1, 'مشتری ۱', 5000)",
        )
        db.execSQL("UPDATE invoices SET folderId = 1 WHERE id = 1")
        assertEquals(
            1L,
            singleLong(db, "SELECT folderId FROM invoices WHERE id = 1"),
        )
        assertEquals(
            1L,
            singleLong(
                db,
                "SELECT COUNT(*) FROM invoices WHERE folderId = 1",
            ),
        )

        // حذف پوشه فاکتور را حذف نمی‌کند؛ فقط اتصالش قطع می‌شود.
        db.execSQL("DELETE FROM invoice_folders WHERE id = 1")
        assertEquals(0, count(db, "invoice_folders"))
        assertEquals(2, count(db, "invoices"))
        assertNull(
            singleLongOrNull(db, "SELECT folderId FROM invoices WHERE id = 1"),
        )
    }
}
