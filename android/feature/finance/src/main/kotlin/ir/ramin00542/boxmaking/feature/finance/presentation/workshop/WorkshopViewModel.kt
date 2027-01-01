package ir.ramin00542.boxmaking.feature.finance.presentation.workshop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.MaterialStock
import ir.ramin00542.boxmaking.feature.finance.domain.model.PurchaseInvoice
import ir.ramin00542.boxmaking.feature.finance.domain.model.PurchaseItem
import ir.ramin00542.boxmaking.feature.finance.domain.model.SalesReturn
import ir.ramin00542.boxmaking.feature.finance.domain.model.Supplier
import ir.ramin00542.boxmaking.feature.finance.domain.repository.WorkshopRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** وضعیت بخش کارگاه: تأمین‌کننده، انبار، خریدها و برگشت‌ها. */
data class WorkshopUiState(
    val isLoading: Boolean = true,
    val suppliers: List<Supplier> = emptyList(),
    val materials: List<MaterialStock> = emptyList(),
    val purchases: List<PurchaseInvoice> = emptyList(),
    val returns: List<SalesReturn> = emptyList(),
    val message: String? = null,
) {
    /** مواد رسیده به آستانه هشدار، برای نشان هشدار انبار. */
    val lowStockMaterials: List<MaterialStock>
        get() = materials.filter { it.isLowStock }

    /** جمع مانده بدهی به تأمین‌کننده‌ها؛ طلب از آن‌ها منفی نمی‌شود. */
    val totalSupplierBalanceToman: Long
        get() = FinanceCalculator.saturatingSum(
            suppliers.map { it.balanceToman.coerceAtLeast(0L) },
        )
}

@HiltViewModel
class WorkshopViewModel @Inject constructor(
    private val repository: WorkshopRepository,
) : ViewModel() {

    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<WorkshopUiState> = combine(
        repository.observeSuppliers(),
        repository.observeMaterials(),
        repository.observePurchases(),
        repository.observeReturns(),
        message,
    ) { suppliers, materials, purchases, returns, currentMessage ->
        WorkshopUiState(
            isLoading = false,
            suppliers = suppliers,
            materials = materials,
            purchases = purchases,
            returns = returns,
            message = currentMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WorkshopUiState(),
    )

    fun addSupplier(
        name: String,
        mobile: String,
        businessName: String,
        address: String,
    ) = launchAction(
        failure = "ثبت تأمین‌کننده انجام نشد؛ دوباره تلاش کن.",
    ) {
        val id = repository.addSupplier(name, mobile, businessName, address)
        if (id < 0L) "نام تأمین‌کننده را بنویس." else "تأمین‌کننده ثبت شد."
    }

    fun addMaterial(
        name: String,
        unit: String,
        stockQuantity: Long,
        purchasePriceToman: Long,
        salePriceToman: Long,
        lowStockThreshold: Long,
    ) = launchAction(failure = "ثبت ماده انجام نشد؛ دوباره تلاش کن.") {
        val id = repository.addMaterial(
            name,
            unit,
            stockQuantity,
            purchasePriceToman,
            salePriceToman,
            lowStockThreshold,
        )
        if (id < 0L) "نام ماده را بنویس." else "ماده به انبار اضافه شد."
    }

    fun adjustStock(materialId: Long, delta: Long) = launchAction(
        failure = "تغییر موجودی انجام نشد؛ دوباره تلاش کن.",
    ) {
        if (repository.adjustStock(materialId, delta)) {
            "موجودی انبار به‌روز شد."
        } else {
            "ماده پیدا نشد."
        }
    }

    fun addPurchase(
        supplierId: Long?,
        number: String,
        date: Long,
        paidAmountToman: Long,
        items: List<PurchaseItem>,
    ) = launchAction(failure = "ثبت خرید انجام نشد؛ دوباره تلاش کن.") {
        repository.addPurchase(supplierId, number, date, paidAmountToman, items)
        "فاکتور خرید ثبت شد."
    }

    fun recordSupplierPayment(supplierId: Long, amountToman: Long) =
        launchAction(failure = "ثبت پرداخت انجام نشد؛ دوباره تلاش کن.") {
            if (repository.recordSupplierPayment(supplierId, amountToman)) {
                "پرداخت به تأمین‌کننده ثبت شد."
            } else {
                "پرداخت ثبت نشد؛ مبلغ یا تأمین‌کننده درست نیست."
            }
        }

    fun addSalesReturn(
        invoiceId: Long?,
        invoiceNumber: String,
        customerName: String,
        amountToman: Long,
        reason: String,
        materialId: Long?,
        restockQuantity: Long,
    ) = launchAction(failure = "ثبت برگشت انجام نشد؛ دوباره تلاش کن.") {
        repository.addSalesReturn(
            invoiceId,
            invoiceNumber,
            customerName,
            amountToman,
            reason,
            materialId,
            restockQuantity,
        )
        "برگشت از فروش ثبت شد."
    }

    fun clearMessage() = message.update { null }

    private fun launchAction(
        failure: String,
        action: suspend () -> String,
    ) {
        viewModelScope.launch {
            message.value = try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                failure
            }
        }
    }
}
