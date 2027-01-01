package ir.ramin00542.boxmaking.feature.finance.domain.repository

import ir.ramin00542.boxmaking.feature.finance.domain.model.MaterialStock
import ir.ramin00542.boxmaking.feature.finance.domain.model.PurchaseInvoice
import ir.ramin00542.boxmaking.feature.finance.domain.model.PurchaseItem
import ir.ramin00542.boxmaking.feature.finance.domain.model.SalesReturn
import ir.ramin00542.boxmaking.feature.finance.domain.model.Supplier
import kotlinx.coroutines.flow.Flow

/**
 * قرارداد داده بخش کارگاه؛ پیاده‌سازی در لایه data با Room است.
 * مانده تأمین‌کننده = جمع خریدها − پرداختی فاکتورهای خرید −
 * پرداخت‌های جدا. موجودی انبار هیچ‌وقت منفی نمی‌شود.
 */
interface WorkshopRepository {

    /** تأمین‌کننده‌ها با مانده حساب‌شده از دفتر خرید و پرداخت. */
    fun observeSuppliers(): Flow<List<Supplier>>

    fun observeMaterials(): Flow<List<MaterialStock>>

    /** فاکتورهای خرید با ردیف‌هایشان، تازه‌ترین اول. */
    fun observePurchases(): Flow<List<PurchaseInvoice>>

    fun observeReturns(): Flow<List<SalesReturn>>

    /** تأمین‌کننده تازه؛ شناسه برمی‌گردد و ‎-۱ یعنی نام خالی است. */
    suspend fun addSupplier(
        name: String,
        mobile: String,
        businessName: String,
        address: String,
    ): Long

    /** ماده تازه انبار؛ شناسه برمی‌گردد و ‎-۱ یعنی نام خالی است. */
    suspend fun addMaterial(
        name: String,
        unit: String,
        stockQuantity: Long,
        purchasePriceToman: Long,
        salePriceToman: Long,
        lowStockThreshold: Long,
    ): Long

    /**
     * تغییر موجودی ماده به اندازه [delta] (مثبت ورود، منفی مصرف)؛
     * موجودی از صفر پایین‌تر نمی‌رود. false یعنی ماده پیدا نشد.
     */
    suspend fun adjustStock(materialId: Long, delta: Long): Boolean

    /**
     * ثبت فاکتور خرید در یک تراکنش: جمع از ردیف‌ها حساب می‌شود و
     * ردیف دارای ماده موجودی انبار را زیاد و قیمت خرید ماده را
     * به‌روز می‌کند. شناسه فاکتور برمی‌گردد.
     */
    suspend fun addPurchase(
        supplierId: Long?,
        number: String,
        date: Long,
        paidAmountToman: Long,
        items: List<PurchaseItem>,
    ): Long

    /**
     * پرداخت جدا به تأمین‌کننده؛ false یعنی تأمین‌کننده پیدا نشد یا
     * مبلغ مثبت نیست.
     */
    suspend fun recordSupplierPayment(
        supplierId: Long,
        amountToman: Long,
    ): Boolean

    /**
     * ثبت برگشت از فروش؛ برگشت به انبار موجودی ماده را زیاد می‌کند.
     * شناسه برگشت برمی‌گردد.
     */
    suspend fun addSalesReturn(
        invoiceId: Long?,
        invoiceNumber: String,
        customerName: String,
        amountToman: Long,
        reason: String,
        materialId: Long?,
        restockQuantity: Long,
    ): Long
}
