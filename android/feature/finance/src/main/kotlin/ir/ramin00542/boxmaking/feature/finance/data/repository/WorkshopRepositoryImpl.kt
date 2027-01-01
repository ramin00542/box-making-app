package ir.ramin00542.boxmaking.feature.finance.data.repository

import androidx.room.withTransaction
import ir.ramin00542.boxmaking.core.database.BoxMakingDatabase
import ir.ramin00542.boxmaking.core.database.dao.WorkshopDao
import ir.ramin00542.boxmaking.core.database.entity.MaterialEntity
import ir.ramin00542.boxmaking.core.database.entity.PurchaseInvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.PurchaseItemEntity
import ir.ramin00542.boxmaking.core.database.entity.SalesReturnEntity
import ir.ramin00542.boxmaking.core.database.entity.SupplierEntity
import ir.ramin00542.boxmaking.core.database.entity.SupplierPaymentEntity
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.MaterialStock
import ir.ramin00542.boxmaking.feature.finance.domain.model.PurchaseInvoice
import ir.ramin00542.boxmaking.feature.finance.domain.model.PurchaseItem
import ir.ramin00542.boxmaking.feature.finance.domain.model.SalesReturn
import ir.ramin00542.boxmaking.feature.finance.domain.model.Supplier
import ir.ramin00542.boxmaking.feature.finance.domain.model.saturatingWorkshopAdd
import ir.ramin00542.boxmaking.feature.finance.domain.repository.WorkshopRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/**
 * پیاده‌سازی داده کارگاه با Room. خرید و برگشت و تغییر موجودی در
 * تراکنش دیتابیس‌اند تا سند و موجودی انبار از هم جدا نیفتند و مرگ
 * پروسه وسط کار، موجودی را بدون سند یا سند را بدون موجودی نگذارد.
 */
class WorkshopRepositoryImpl @Inject constructor(
    private val dao: WorkshopDao,
    private val database: BoxMakingDatabase,
) : WorkshopRepository {

    override fun observeSuppliers(): Flow<List<Supplier>> = combine(
        dao.observeSuppliers(),
        dao.observePurchases(),
        dao.observeSupplierPayments(),
    ) { suppliers, purchases, payments ->
        // مانده هر تأمین‌کننده از دفتر: جمع خریدها منهای پرداختی
        // فاکتورهای خرید و پرداخت‌های جدا، همه اشباع‌شده.
        val purchaseTotals = purchases
            .filter { it.supplierId != null }
            .groupBy { it.supplierId }
        val paymentTotals = payments
            .filter { it.supplierId != null }
            .groupBy { it.supplierId }
        suppliers.map { supplier ->
            val own = purchaseTotals[supplier.id].orEmpty()
            val bought = FinanceCalculator.saturatingSum(
                own.map { it.total },
            )
            val paidOnInvoices = FinanceCalculator.saturatingSum(
                own.map { it.paidAmount },
            )
            val paidSeparately = FinanceCalculator.saturatingSum(
                paymentTotals[supplier.id].orEmpty().map { it.amount },
            )
            Supplier(
                id = supplier.id,
                name = supplier.name,
                mobile = supplier.mobile,
                businessName = supplier.businessName,
                address = supplier.address,
                balanceToman = FinanceCalculator.saturatingSubtract(
                    FinanceCalculator.saturatingSubtract(
                        bought,
                        paidOnInvoices,
                    ),
                    paidSeparately,
                ),
            )
        }
    }

    override fun observeMaterials(): Flow<List<MaterialStock>> =
        dao.observeMaterials().map { materials ->
            materials.map { material ->
                MaterialStock(
                    id = material.id,
                    name = material.name,
                    unit = material.unit,
                    stockQuantity = material.stockQuantity,
                    purchasePriceToman = material.purchasePrice,
                    salePriceToman = material.salePrice,
                    lowStockThreshold = material.lowStockThreshold,
                )
            }
        }

    override fun observePurchases(): Flow<List<PurchaseInvoice>> = combine(
        dao.observePurchases(),
        dao.observePurchaseItems(),
    ) { purchases, items ->
        val itemsByPurchase = items.groupBy { it.purchaseId }
        purchases.map { purchase ->
            PurchaseInvoice(
                id = purchase.id,
                supplierId = purchase.supplierId,
                supplierName = purchase.supplierName,
                number = purchase.number,
                date = purchase.date,
                totalToman = purchase.total,
                paidAmountToman = purchase.paidAmount,
                items = itemsByPurchase[purchase.id].orEmpty().map { item ->
                    PurchaseItem(
                        id = item.id,
                        materialId = item.materialId,
                        description = item.description,
                        quantity = item.quantity,
                        unitPriceToman = item.unitPrice,
                    )
                },
            )
        }
    }

    override fun observeReturns(): Flow<List<SalesReturn>> =
        dao.observeReturns().map { returns ->
            returns.map { salesReturn ->
                SalesReturn(
                    id = salesReturn.id,
                    invoiceId = salesReturn.invoiceId,
                    invoiceNumber = salesReturn.invoiceNumber,
                    customerName = salesReturn.customerName,
                    amountToman = salesReturn.amount,
                    returnedAt = salesReturn.returnedAt,
                    reason = salesReturn.reason,
                    materialId = salesReturn.materialId,
                    restockQuantity = salesReturn.restockQuantity,
                )
            }
        }

    override suspend fun addSupplier(
        name: String,
        mobile: String,
        businessName: String,
        address: String,
    ): Long {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return -1L
        return dao.insertSupplier(
            SupplierEntity(
                name = cleanName,
                mobile = mobile.trim(),
                businessName = businessName.trim(),
                address = address.trim(),
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun addMaterial(
        name: String,
        unit: String,
        stockQuantity: Long,
        purchasePriceToman: Long,
        salePriceToman: Long,
        lowStockThreshold: Long,
    ): Long {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return -1L
        return dao.insertMaterial(
            MaterialEntity(
                name = cleanName,
                unit = unit.trim().ifEmpty { "عدد" },
                stockQuantity = stockQuantity.coerceAtLeast(0L),
                purchasePrice = purchasePriceToman.coerceAtLeast(0L),
                salePrice = salePriceToman.coerceAtLeast(0L),
                lowStockThreshold = lowStockThreshold.coerceAtLeast(0L),
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun adjustStock(materialId: Long, delta: Long): Boolean =
        database.withTransaction {
            val material = dao.getMaterial(materialId) ?: return@withTransaction false
            // مصرف بیشتر از موجودی، موجودی را منفی نمی‌کند و روی صفر می‌ایستد.
            val next = saturatingWorkshopAdd(material.stockQuantity, delta)
                .coerceAtLeast(0L)
            dao.updateMaterialStock(materialId, next) > 0
        }

    override suspend fun addPurchase(
        supplierId: Long?,
        number: String,
        date: Long,
        paidAmountToman: Long,
        items: List<PurchaseItem>,
    ): Long = database.withTransaction {
        // تأمین‌کننده حذف‌شده یا ناموجود سند را بی‌اتصال می‌گذارد،
        // نه اینکه ثبت خرید را با خطای کلید خارجی خراب کند.
        val supplier = supplierId?.let { dao.getSupplier(it) }
        val cleanItems = items.map { item ->
            item.copy(
                description = item.description.trim(),
                quantity = item.quantity.coerceAtLeast(0L),
                unitPriceToman = item.unitPriceToman.coerceAtLeast(0L),
            )
        }
        val total = FinanceCalculator.saturatingSum(
            cleanItems.map { it.lineTotalToman },
        )
        val purchaseId = dao.insertPurchase(
            PurchaseInvoiceEntity(
                supplierId = supplier?.id,
                supplierName = supplier?.name.orEmpty(),
                number = number.trim(),
                date = if (date > 0L) date else System.currentTimeMillis(),
                total = total,
                paidAmount = paidAmountToman.coerceAtLeast(0L),
                createdAt = System.currentTimeMillis(),
            ),
        )
        val itemEntities = cleanItems.map { item ->
            // ماده حذف‌شده ردیف را آزاد می‌کند و شرحش snapshot می‌ماند.
            val material = item.materialId?.let { dao.getMaterial(it) }
            if (material != null && item.quantity > 0L) {
                dao.updateMaterialStockAndPrice(
                    id = material.id,
                    stockQuantity = saturatingWorkshopAdd(
                        material.stockQuantity,
                        item.quantity,
                    ).coerceAtLeast(0L),
                    purchasePrice = item.unitPriceToman,
                )
            }
            PurchaseItemEntity(
                purchaseId = purchaseId,
                materialId = material?.id,
                description = item.description.ifEmpty {
                    material?.name.orEmpty()
                },
                quantity = item.quantity,
                unitPrice = item.unitPriceToman,
                lineTotal = item.lineTotalToman,
            )
        }
        if (itemEntities.isNotEmpty()) dao.insertPurchaseItems(itemEntities)
        purchaseId
    }

    override suspend fun recordSupplierPayment(
        supplierId: Long,
        amountToman: Long,
    ): Boolean {
        if (amountToman <= 0L) return false
        if (dao.getSupplier(supplierId) == null) return false
        dao.insertSupplierPayment(
            SupplierPaymentEntity(
                supplierId = supplierId,
                amount = amountToman,
                paidAt = System.currentTimeMillis(),
            ),
        )
        return true
    }

    override suspend fun addSalesReturn(
        invoiceId: Long?,
        invoiceNumber: String,
        customerName: String,
        amountToman: Long,
        reason: String,
        materialId: Long?,
        restockQuantity: Long,
    ): Long = database.withTransaction {
        // فاکتور یا ماده حذف‌شده برگشت را بی‌اتصال می‌گذارد و شماره
        // و نام snapshot می‌ماند؛ برگشت به انبار فقط روی ماده موجود است.
        val linkedInvoiceId = invoiceId?.takeIf { dao.invoiceCount(it) > 0 }
        val material = materialId?.let { dao.getMaterial(it) }
        val cleanRestock = restockQuantity.coerceAtLeast(0L)
        val returnId = dao.insertSalesReturn(
            SalesReturnEntity(
                invoiceId = linkedInvoiceId,
                invoiceNumber = invoiceNumber.trim(),
                customerName = customerName.trim(),
                amount = amountToman.coerceAtLeast(0L),
                returnedAt = System.currentTimeMillis(),
                reason = reason.trim(),
                materialId = material?.id,
                restockQuantity = if (material == null) 0L else cleanRestock,
            ),
        )
        if (material != null && cleanRestock > 0L) {
            dao.updateMaterialStock(
                id = material.id,
                stockQuantity = saturatingWorkshopAdd(
                    material.stockQuantity,
                    cleanRestock,
                ).coerceAtLeast(0L),
            )
        }
        returnId
    }
}
