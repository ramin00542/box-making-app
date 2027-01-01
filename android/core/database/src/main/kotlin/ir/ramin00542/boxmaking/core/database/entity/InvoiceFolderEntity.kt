package ir.ramin00542.boxmaking.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * پوشه فاکتورها با نام دلخواه کاربر، مثل «مشتری ۱». فاکتور با
 * `folderId` به پوشه وصل می‌شود و حذف پوشه فاکتور را حذف نمی‌کند؛
 * فقط اتصالش جدا می‌شود (SET NULL روی جدول فاکتورها). نام پوشه
 * یکتاست تا دو پوشه هم‌نام کنار هم نیاید.
 */
@Entity(
    tableName = "invoice_folders",
    indices = [Index(value = ["name"], unique = true)],
)
data class InvoiceFolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = 0,
)
