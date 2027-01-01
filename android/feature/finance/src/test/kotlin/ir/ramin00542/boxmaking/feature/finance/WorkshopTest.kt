package ir.ramin00542.boxmaking.feature.finance

import ir.ramin00542.boxmaking.feature.finance.domain.model.MaterialStock
import ir.ramin00542.boxmaking.feature.finance.domain.model.PurchaseInvoice
import ir.ramin00542.boxmaking.feature.finance.domain.model.PurchaseItem
import ir.ramin00542.boxmaking.feature.finance.domain.model.SalesReturn
import ir.ramin00542.boxmaking.feature.finance.domain.model.Supplier
import ir.ramin00542.boxmaking.feature.finance.domain.repository.WorkshopRepository
import ir.ramin00542.boxmaking.feature.finance.presentation.workshop.WorkshopViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** تست دامنه کارگاه و ViewModel آن با مخزن ساختگی. */
@OptIn(ExperimentalCoroutinesApi::class)
class WorkshopTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun purchaseItemLineTotalSaturatesOnOverflow() {
        val item = PurchaseItem(
            description = "مقوا",
            quantity = Long.MAX_VALUE,
            unitPriceToman = 2L,
        )
        assertEquals(Long.MAX_VALUE, item.lineTotalToman)
        assertEquals(
            900_000L,
            PurchaseItem(
                description = "مقوا",
                quantity = 100L,
                unitPriceToman = 9_000L,
            ).lineTotalToman,
        )
    }

    @Test
    fun materialStockValueAndLowStock() {
        val material = MaterialStock(
            name = "مقوا",
            unit = "ورق",
            stockQuantity = 120L,
            purchasePriceToman = 9_000L,
            lowStockThreshold = 20L,
        )
        assertEquals(1_080_000L, material.stockValueToman)
        assertFalse(material.isLowStock)
        assertTrue(material.copy(stockQuantity = 20L).isLowStock)
        assertTrue(material.copy(stockQuantity = 0L).isLowStock)
        // ارزش موجودی با عددهای بزرگ اشباع می‌شود و سرریز نمی‌کند.
        assertEquals(
            Long.MAX_VALUE,
            material.copy(
                stockQuantity = Long.MAX_VALUE,
                purchasePriceToman = Long.MAX_VALUE,
            ).stockValueToman,
        )
    }

    @Test
    fun purchaseRemainingNeverNegative() {
        val purchase = PurchaseInvoice(
            totalToman = 900_000L,
            paidAmountToman = 400_000L,
        )
        assertEquals(500_000L, purchase.remainingToman)
        assertEquals(
            0L,
            purchase.copy(paidAmountToman = 1_000_000L).remainingToman,
        )
    }

    private class FakeWorkshopRepository : WorkshopRepository {
        val suppliers = MutableStateFlow(
            listOf(
                Supplier(id = 1L, name = "مقوا فروش", balanceToman = 300_000L),
                Supplier(id = 2L, name = "چسب فروش", balanceToman = -50_000L),
            ),
        )
        val materials = MutableStateFlow(
            listOf(
                MaterialStock(
                    id = 1L,
                    name = "مقوا",
                    stockQuantity = 10L,
                    lowStockThreshold = 20L,
                ),
                MaterialStock(
                    id = 2L,
                    name = "چسب",
                    stockQuantity = 50L,
                    lowStockThreshold = 5L,
                ),
            ),
        )
        val purchases = MutableStateFlow(
            listOf(PurchaseInvoice(id = 1L, totalToman = 900_000L)),
        )
        val returns = MutableStateFlow(
            listOf(SalesReturn(id = 1L, amountToman = 50_000L)),
        )
        val calls = mutableListOf<String>()

        override fun observeSuppliers(): Flow<List<Supplier>> = suppliers
        override fun observeMaterials(): Flow<List<MaterialStock>> = materials
        override fun observePurchases(): Flow<List<PurchaseInvoice>> =
            purchases

        override fun observeReturns(): Flow<List<SalesReturn>> = returns

        override suspend fun addSupplier(
            name: String,
            mobile: String,
            businessName: String,
            address: String,
        ): Long {
            calls += "addSupplier:$name"
            return if (name.isBlank()) -1L else 3L
        }

        override suspend fun addMaterial(
            name: String,
            unit: String,
            stockQuantity: Long,
            purchasePriceToman: Long,
            salePriceToman: Long,
            lowStockThreshold: Long,
        ): Long {
            calls += "addMaterial:$name:$stockQuantity"
            return 3L
        }

        override suspend fun adjustStock(
            materialId: Long,
            delta: Long,
        ): Boolean {
            calls += "adjustStock:$materialId:$delta"
            return materialId == 1L
        }

        override suspend fun addPurchase(
            supplierId: Long?,
            number: String,
            date: Long,
            paidAmountToman: Long,
            items: List<PurchaseItem>,
        ): Long {
            calls += "addPurchase:$supplierId:$number:${items.size}"
            return 2L
        }

        override suspend fun recordSupplierPayment(
            supplierId: Long,
            amountToman: Long,
        ): Boolean {
            calls += "recordSupplierPayment:$supplierId:$amountToman"
            return amountToman > 0L
        }

        override suspend fun addSalesReturn(
            invoiceId: Long?,
            invoiceNumber: String,
            customerName: String,
            amountToman: Long,
            reason: String,
            materialId: Long?,
            restockQuantity: Long,
        ): Long {
            calls += "addSalesReturn:$invoiceId:$amountToman:$restockQuantity"
            return 2L
        }
    }

    @Test
    fun viewModelCombinesWorkshopState() = runTest {
        val viewModel = WorkshopViewModel(FakeWorkshopRepository())
        val state = viewModel.uiState.first { !it.isLoading }
        assertEquals(2, state.suppliers.size)
        assertEquals(2, state.materials.size)
        assertEquals(1, state.purchases.size)
        assertEquals(1, state.returns.size)
        // فقط مقوا به آستانه هشدار رسیده است.
        assertEquals(listOf("مقوا"), state.lowStockMaterials.map { it.name })
        // طلب از تأمین‌کننده دوم از جمع بدهی کم نمی‌شود.
        assertEquals(300_000L, state.totalSupplierBalanceToman)
    }

    @Test
    fun viewModelActionsDelegateToRepository() = runTest {
        val repository = FakeWorkshopRepository()
        val viewModel = WorkshopViewModel(repository)
        viewModel.addSupplier("تازه", "", "", "")
        viewModel.addMaterial("زینک", "عدد", 4L, 1_000L, 2_000L, 1L)
        viewModel.adjustStock(1L, -3L)
        viewModel.addPurchase(
            supplierId = 1L,
            number = "P-2",
            date = 1_000L,
            paidAmountToman = 0L,
            items = listOf(
                PurchaseItem(
                    materialId = 1L,
                    description = "مقوا",
                    quantity = 10L,
                    unitPriceToman = 9_000L,
                ),
            ),
        )
        viewModel.recordSupplierPayment(1L, 100_000L)
        viewModel.addSalesReturn(
            invoiceId = 1L,
            invoiceNumber = "1001",
            customerName = "مشتری",
            amountToman = 50_000L,
            reason = "خرابی",
            materialId = 1L,
            restockQuantity = 5L,
        )
        assertEquals(
            listOf(
                "addSupplier:تازه",
                "addMaterial:زینک:4",
                "adjustStock:1:-3",
                "addPurchase:1:P-2:1",
                "recordSupplierPayment:1:100000",
                "addSalesReturn:1:50000:5",
            ),
            repository.calls,
        )
        val state = viewModel.uiState.first { it.message != null }
        assertEquals("برگشت از فروش ثبت شد.", state.message)
    }
}
