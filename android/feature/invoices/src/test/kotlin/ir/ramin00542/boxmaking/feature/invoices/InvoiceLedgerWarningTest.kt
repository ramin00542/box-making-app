package ir.ramin00542.boxmaking.feature.invoices

import ir.ramin00542.boxmaking.core.database.dao.LedgerDao
import ir.ramin00542.boxmaking.core.database.dao.WorkshopDao
import ir.ramin00542.boxmaking.core.database.entity.LedgerEntryEntity
import ir.ramin00542.boxmaking.core.database.entity.MaterialEntity
import ir.ramin00542.boxmaking.core.database.entity.PurchaseInvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.PurchaseItemEntity
import ir.ramin00542.boxmaking.core.database.entity.SalesReturnEntity
import ir.ramin00542.boxmaking.core.database.entity.SupplierEntity
import ir.ramin00542.boxmaking.core.database.entity.SupplierPaymentEntity
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.INVOICE_LEDGER_DELETE_WARNING
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveInvoiceLedgerDocumentsUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.invoiceHasLedgerDocument
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InvoiceLedgerWarningTest {

    @Test
    fun `sales return linked to invoice counts as ledger document`() {
        assertTrue(
            invoiceHasLedgerDocument(
                invoiceId = 7L,
                customerName = "مشتری",
                salesReturnInvoiceIds = listOf(null, 3L, 7L),
                manualLedgerPersonNames = emptyList(),
            ),
        )
    }

    @Test
    fun `return of another invoice or detached return does not warn`() {
        assertFalse(
            invoiceHasLedgerDocument(
                invoiceId = 7L,
                customerName = "مشتری",
                salesReturnInvoiceIds = listOf(null, 3L),
                manualLedgerPersonNames = emptyList(),
            ),
        )
        assertFalse(
            invoiceHasLedgerDocument(
                invoiceId = 7L,
                customerName = "مشتری",
                salesReturnInvoiceIds = emptyList(),
                manualLedgerPersonNames = emptyList(),
            ),
        )
    }

    @Test
    fun `manual ledger entry with same person name counts`() {
        assertTrue(
            invoiceHasLedgerDocument(
                invoiceId = 7L,
                customerName = "  علی رضایی ",
                salesReturnInvoiceIds = emptyList(),
                manualLedgerPersonNames = listOf("رضا", "علی رضایی"),
            ),
        )
        assertFalse(
            invoiceHasLedgerDocument(
                invoiceId = 7L,
                customerName = "علی رضایی",
                salesReturnInvoiceIds = emptyList(),
                manualLedgerPersonNames = listOf("رضا"),
            ),
        )
        // مشتری بی‌نام با سند دستی هم‌نام خالی هشدار نمی‌گیرد.
        assertFalse(
            invoiceHasLedgerDocument(
                invoiceId = 7L,
                customerName = " ",
                salesReturnInvoiceIds = emptyList(),
                manualLedgerPersonNames = listOf(""),
            ),
        )
        assertFalse(
            invoiceHasLedgerDocument(
                invoiceId = 7L,
                customerName = null,
                salesReturnInvoiceIds = emptyList(),
                manualLedgerPersonNames = listOf("علی رضایی"),
            ),
        )
    }

    @Test
    fun `warning text says ledger document and balance change in persian`() {
        assertTrue(INVOICE_LEDGER_DELETE_WARNING.contains("سند دفتر حساب دارد"))
        assertTrue(
            INVOICE_LEDGER_DELETE_WARNING
                .contains("مانده دفتر حساب شخص را عوض می‌کند"),
        )
    }

    @Test
    fun `use case reads returns and manual entries from daos`() = runTest {
        val useCase = ObserveInvoiceLedgerDocumentsUseCase(
            workshopDao = FakeWorkshopDao(
                returns = listOf(
                    SalesReturnEntity(id = 1, invoiceId = 9L),
                    SalesReturnEntity(id = 2, invoiceId = null),
                ),
            ),
            ledgerDao = FakeLedgerDao(
                entries = listOf(
                    LedgerEntryEntity(id = 1, personName = "علی رضایی"),
                ),
            ),
        )
        val documents = useCase().first()
        assertEquals(listOf(9L, null), documents.salesReturnInvoiceIds)
        assertEquals(listOf("علی رضایی"), documents.manualLedgerPersonNames)
        assertTrue(
            invoiceHasLedgerDocument(
                invoiceId = 9L,
                customerName = "کس دیگری",
                salesReturnInvoiceIds = documents.salesReturnInvoiceIds,
                manualLedgerPersonNames =
                    documents.manualLedgerPersonNames,
            ),
        )
        assertTrue(
            invoiceHasLedgerDocument(
                invoiceId = 10L,
                customerName = "علی رضایی",
                salesReturnInvoiceIds = documents.salesReturnInvoiceIds,
                manualLedgerPersonNames =
                    documents.manualLedgerPersonNames,
            ),
        )
    }

    /** فقط سندهای دستی را برمی‌گرداند؛ بقیه در این تست صدا زده نمی‌شود. */
    private class FakeLedgerDao(
        private val entries: List<LedgerEntryEntity>,
    ) : LedgerDao {
        override fun observeAll(): Flow<List<LedgerEntryEntity>> =
            flowOf(entries)

        override suspend fun getAll(): List<LedgerEntryEntity> =
            error("unused")

        override suspend fun getById(id: Long): LedgerEntryEntity? =
            error("unused")

        override suspend fun insert(entity: LedgerEntryEntity): Long =
            error("unused")

        override suspend fun updateFields(
            id: Long,
            title: String,
            amount: Long,
            date: Long,
            note: String,
        ): Int = error("unused")

        override suspend fun deleteById(id: Long): Int = error("unused")
    }

    /** فقط برگشت‌های فروش را برمی‌گرداند؛ بقیه در این تست صدا زده نمی‌شود. */
    private class FakeWorkshopDao(
        private val returns: List<SalesReturnEntity>,
    ) : WorkshopDao {
        override fun observeReturns(): Flow<List<SalesReturnEntity>> =
            flowOf(returns)

        override fun observeSuppliers(): Flow<List<SupplierEntity>> =
            error("unused")

        override suspend fun getSupplier(id: Long): SupplierEntity? =
            error("unused")

        override suspend fun insertSupplier(entity: SupplierEntity): Long =
            error("unused")

        override fun observeMaterials(): Flow<List<MaterialEntity>> =
            error("unused")

        override suspend fun getMaterial(id: Long): MaterialEntity? =
            error("unused")

        override suspend fun insertMaterial(entity: MaterialEntity): Long =
            error("unused")

        override suspend fun updateMaterialStock(
            id: Long,
            stockQuantity: Long,
        ): Int = error("unused")

        override suspend fun updateMaterialStockAndPrice(
            id: Long,
            stockQuantity: Long,
            purchasePrice: Long,
        ): Int = error("unused")

        override fun observePurchases(): Flow<List<PurchaseInvoiceEntity>> =
            error("unused")

        override suspend fun insertPurchase(
            entity: PurchaseInvoiceEntity,
        ): Long = error("unused")

        override fun observePurchaseItems(): Flow<List<PurchaseItemEntity>> =
            error("unused")

        override suspend fun insertPurchaseItems(
            entities: List<PurchaseItemEntity>,
        ) = error("unused")

        override fun observeSupplierPayments():
            Flow<List<SupplierPaymentEntity>> = error("unused")

        override suspend fun insertSupplierPayment(
            entity: SupplierPaymentEntity,
        ): Long = error("unused")

        override suspend fun insertSalesReturn(
            entity: SalesReturnEntity,
        ): Long = error("unused")

        override suspend fun invoiceCount(id: Long): Int = error("unused")

        override suspend fun getSuppliers(): List<SupplierEntity> =
            error("unused")

        override suspend fun getPurchases(): List<PurchaseInvoiceEntity> =
            error("unused")

        override suspend fun getSupplierPayments():
            List<SupplierPaymentEntity> = error("unused")

        override suspend fun getReturns(): List<SalesReturnEntity> =
            error("unused")
    }
}
