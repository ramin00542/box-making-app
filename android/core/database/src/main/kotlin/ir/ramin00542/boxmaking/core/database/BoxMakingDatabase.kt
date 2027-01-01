package ir.ramin00542.boxmaking.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import ir.ramin00542.boxmaking.core.database.dao.CustomOptionDao
import ir.ramin00542.boxmaking.core.database.dao.CustomerDao
import ir.ramin00542.boxmaking.core.database.dao.FinanceDao
import ir.ramin00542.boxmaking.core.database.dao.CuttingTemplateDao
import ir.ramin00542.boxmaking.core.database.dao.InvoiceDao
import ir.ramin00542.boxmaking.core.database.dao.InvoiceFolderDao
import ir.ramin00542.boxmaking.core.database.dao.LedgerDao
import ir.ramin00542.boxmaking.core.database.dao.WorkshopDao
import ir.ramin00542.boxmaking.core.database.entity.CustomOptionEntity
import ir.ramin00542.boxmaking.core.database.entity.CustomerEntity
import ir.ramin00542.boxmaking.core.database.entity.CuttingTemplateEntity
import ir.ramin00542.boxmaking.core.database.entity.DocumentCounterEntity
import ir.ramin00542.boxmaking.core.database.entity.ExpenseCategoryEntity
import ir.ramin00542.boxmaking.core.database.entity.ExpenseEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceExtraChargeEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceFolderEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceItemEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoicePaymentEntity
import ir.ramin00542.boxmaking.core.database.entity.LedgerEntryEntity
import ir.ramin00542.boxmaking.core.database.entity.MaterialEntity
import ir.ramin00542.boxmaking.core.database.entity.PurchaseInvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.PurchaseItemEntity
import ir.ramin00542.boxmaking.core.database.entity.SalesReturnEntity
import ir.ramin00542.boxmaking.core.database.entity.SupplierEntity
import ir.ramin00542.boxmaking.core.database.entity.SupplierPaymentEntity

/**
 * دیتابیس محلی برنامه. هر ماژول تازه موجودیت خودش را اینجا اضافه می‌کند و
 * نسخه دیتابیس با مهاجرت مشخص بالا می‌رود؛ داده کاربر روی گوشی است و
 * حذف مخرب (fallbackToDestructiveMigration) ممنوع است.
 */
@Database(
    entities = [
        CuttingTemplateEntity::class,
        CustomerEntity::class,
        InvoiceEntity::class,
        InvoiceItemEntity::class,
        InvoicePaymentEntity::class,
        InvoiceExtraChargeEntity::class,
        DocumentCounterEntity::class,
        ExpenseEntity::class,
        ExpenseCategoryEntity::class,
        CustomOptionEntity::class,
        InvoiceFolderEntity::class,
        SupplierEntity::class,
        MaterialEntity::class,
        PurchaseInvoiceEntity::class,
        PurchaseItemEntity::class,
        SupplierPaymentEntity::class,
        SalesReturnEntity::class,
        LedgerEntryEntity::class,
    ],
    version = 11,
    exportSchema = true,
)
abstract class BoxMakingDatabase : RoomDatabase() {
    abstract fun cuttingTemplateDao(): CuttingTemplateDao
    abstract fun customerDao(): CustomerDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun invoiceFolderDao(): InvoiceFolderDao
    abstract fun financeDao(): FinanceDao
    abstract fun customOptionDao(): CustomOptionDao
    abstract fun workshopDao(): WorkshopDao
    abstract fun ledgerDao(): LedgerDao

    companion object {
        const val NAME = "box-making.db"
    }
}
