package ir.ramin00542.boxmaking.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ir.ramin00542.boxmaking.core.database.entity.MaterialEntity
import ir.ramin00542.boxmaking.core.database.entity.PurchaseInvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.PurchaseItemEntity
import ir.ramin00542.boxmaking.core.database.entity.SalesReturnEntity
import ir.ramin00542.boxmaking.core.database.entity.SupplierEntity
import ir.ramin00542.boxmaking.core.database.entity.SupplierPaymentEntity
import kotlinx.coroutines.flow.Flow

/**
 * داده بخش کارگاه: تأمین‌کننده، انبار مواد، فاکتور خرید و پرداخت جدا
 * و برگشت از فروش. مانده تأمین‌کننده و قواعد موجودی در ماژول finance
 * است و اینجا فقط خواندن و نوشتن Room انجام می‌شود.
 */
@Dao
interface WorkshopDao {

    @Query("SELECT * FROM suppliers ORDER BY name ASC, id ASC")
    fun observeSuppliers(): Flow<List<SupplierEntity>>

    @Query("SELECT * FROM suppliers WHERE id = :id")
    suspend fun getSupplier(id: Long): SupplierEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSupplier(entity: SupplierEntity): Long

    @Query("SELECT * FROM materials ORDER BY name ASC, id ASC")
    fun observeMaterials(): Flow<List<MaterialEntity>>

    @Query("SELECT * FROM materials WHERE id = :id")
    suspend fun getMaterial(id: Long): MaterialEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMaterial(entity: MaterialEntity): Long

    /** موجودی تازه ماده؛ مقدار نهایی را مخزن با سقف صفر حساب می‌کند. */
    @Query(
        "UPDATE materials SET stockQuantity = :stockQuantity WHERE id = :id",
    )
    suspend fun updateMaterialStock(id: Long, stockQuantity: Long): Int

    /** خرید ماده: موجودی تازه و قیمت خرید به‌روز در یک نوشتن. */
    @Query(
        "UPDATE materials SET stockQuantity = :stockQuantity, " +
            "purchasePrice = :purchasePrice WHERE id = :id",
    )
    suspend fun updateMaterialStockAndPrice(
        id: Long,
        stockQuantity: Long,
        purchasePrice: Long,
    ): Int

    @Query(
        "SELECT * FROM purchase_invoices " +
            "ORDER BY date DESC, createdAt DESC, id DESC",
    )
    fun observePurchases(): Flow<List<PurchaseInvoiceEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPurchase(entity: PurchaseInvoiceEntity): Long

    @Query(
        "SELECT * FROM purchase_items ORDER BY purchaseId ASC, id ASC",
    )
    fun observePurchaseItems(): Flow<List<PurchaseItemEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPurchaseItems(entities: List<PurchaseItemEntity>)

    @Query(
        "SELECT * FROM supplier_payments ORDER BY paidAt ASC, id ASC",
    )
    fun observeSupplierPayments(): Flow<List<SupplierPaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSupplierPayment(entity: SupplierPaymentEntity): Long

    @Query(
        "SELECT * FROM sales_returns " +
            "ORDER BY returnedAt DESC, id DESC",
    )
    fun observeReturns(): Flow<List<SalesReturnEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSalesReturn(entity: SalesReturnEntity): Long

    /** وجود فاکتور فروش برای اتصال برگشت؛ نبودنش اتصال را خالی می‌کند. */
    @Query("SELECT COUNT(*) FROM invoices WHERE id = :id")
    suspend fun invoiceCount(id: Long): Int

    /** همه تأمین‌کننده‌ها برای محاسبه مانده دفتر هنگام تسویه. */
    @Query("SELECT * FROM suppliers ORDER BY name ASC, id ASC")
    suspend fun getSuppliers(): List<SupplierEntity>

    /** همه فاکتورهای خرید برای محاسبه مانده دفتر هنگام تسویه. */
    @Query(
        "SELECT * FROM purchase_invoices " +
            "ORDER BY date DESC, createdAt DESC, id DESC",
    )
    suspend fun getPurchases(): List<PurchaseInvoiceEntity>

    /** همه پرداخت‌های جدا برای محاسبه مانده دفتر هنگام تسویه. */
    @Query("SELECT * FROM supplier_payments ORDER BY paidAt ASC, id ASC")
    suspend fun getSupplierPayments(): List<SupplierPaymentEntity>

    /** همه برگشت‌های فروش برای محاسبه مانده دفتر هنگام تسویه. */
    @Query(
        "SELECT * FROM sales_returns ORDER BY returnedAt DESC, id DESC",
    )
    suspend fun getReturns(): List<SalesReturnEntity>
}
