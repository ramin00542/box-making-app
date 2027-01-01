package ir.ramin00542.boxmaking.feature.invoices.data.repository

import android.database.sqlite.SQLiteConstraintException
import androidx.room.withTransaction
import ir.ramin00542.boxmaking.core.database.BoxMakingDatabase
import ir.ramin00542.boxmaking.core.database.dao.InvoiceFolderDao
import ir.ramin00542.boxmaking.core.database.entity.InvoiceFolderEntity
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolder
import ir.ramin00542.boxmaking.feature.invoices.domain.model.invoiceFolderNameError
import ir.ramin00542.boxmaking.feature.invoices.domain.model.normalizeInvoiceFolderName
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * پوشه‌بندی فاکتورها در دیتابیس محلی: ساخت و تغییر نام و حذف پوشه
 * و انتقال فاکتور. نام خالی یا تکراری خطای روشن فارسی می‌گیرد و
 * چیزی نوشته نمی‌شود؛ حذف پوشه فقط اتصال فاکتورها را قطع می‌کند
 * (کلید خارجی SET NULL) و هیچ فاکتوری حذف نمی‌شود.
 */
class InvoiceFolderWriter(
    private val database: BoxMakingDatabase,
    private val folderDao: InvoiceFolderDao,
) {

    /** همه پوشه‌ها با شمار فاکتور هر پوشه، به ترتیب ساخت. */
    fun observeFolders(): Flow<List<InvoiceFolder>> =
        folderDao.observeAllWithCount().map { rows ->
            rows.map { row ->
                InvoiceFolder(
                    id = row.folder.id,
                    name = row.folder.name,
                    createdAt = row.folder.createdAt,
                    invoiceCount = row.invoiceCount,
                )
            }
        }

    /** ساخت پوشه؛ null یعنی ساخته شد، متن یعنی خطای فارسی. */
    suspend fun createFolder(name: String): String? =
        database.withTransaction {
            val error = invoiceFolderNameError(name, currentFolders())
            if (error != null) return@withTransaction error
            try {
                folderDao.insert(
                    InvoiceFolderEntity(
                        name = normalizeInvoiceFolderName(name),
                        createdAt = System.currentTimeMillis(),
                    ),
                )
                null
            } catch (e: SQLiteConstraintException) {
                duplicateError(name)
            }
        }

    /** تغییر نام پوشه؛ null یعنی انجام شد، متن یعنی خطای فارسی. */
    suspend fun renameFolder(id: Long, name: String): String? =
        database.withTransaction {
            val folder = folderDao.getById(id)
                ?: return@withTransaction "این پوشه پیدا نشد."
            val error = invoiceFolderNameError(
                name,
                currentFolders(),
                excludeFolderId = id,
            )
            if (error != null) return@withTransaction error
            try {
                folderDao.update(
                    folder.copy(name = normalizeInvoiceFolderName(name)),
                )
                null
            } catch (e: SQLiteConstraintException) {
                duplicateError(name)
            }
        }

    /**
     * حذف پوشه؛ فاکتورهای داخلش می‌مانند و بدون پوشه می‌شوند.
     * false یعنی پوشه پیدا نشد.
     */
    suspend fun deleteFolder(id: Long): Boolean {
        val folder = folderDao.getById(id) ?: return false
        return folderDao.delete(folder) > 0
    }

    /**
     * انتقال فاکتور به پوشه یا بیرون آوردن با [folderId] خالی.
     * پوشه ناموجود false می‌دهد تا فاکتور به پوشه خیالی وصل نشود.
     */
    suspend fun moveInvoice(invoiceId: Long, folderId: Long?): Boolean =
        database.withTransaction {
            if (folderId != null && folderDao.getById(folderId) == null) {
                return@withTransaction false
            }
            folderDao.moveInvoice(invoiceId, folderId) > 0
        }

    private suspend fun currentFolders(): List<InvoiceFolder> =
        folderDao.getAll().map { entity ->
            InvoiceFolder(
                id = entity.id,
                name = entity.name,
                createdAt = entity.createdAt,
            )
        }

    private fun duplicateError(name: String): String =
        "پوشه‌ای با نام «${normalizeInvoiceFolderName(name)}» هست؛ " +
            "نام دیگری انتخاب کن."
}
