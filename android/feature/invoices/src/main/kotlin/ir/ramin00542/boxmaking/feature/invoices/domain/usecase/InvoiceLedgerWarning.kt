package ir.ramin00542.boxmaking.feature.invoices.domain.usecase

import ir.ramin00542.boxmaking.core.database.dao.LedgerDao
import ir.ramin00542.boxmaking.core.database.dao.WorkshopDao
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * متن هشدار حذف فاکتوری که سند دفتر حساب دارد؛ در جزئیات فاکتور و
 * برگه تأیید حذف هر دو همین متن می‌آید تا پیش از حذف روشن باشد.
 */
const val INVOICE_LEDGER_DELETE_WARNING: String =
    "هشدار: این فاکتور سند دفتر حساب دارد و حذفش مانده دفتر حساب " +
        "شخص را عوض می‌کند."

/**
 * آیا این فاکتور سند دفتر حساب دارد؟ سند دفتر یعنی برگشت از فروش
 * وصل به همین فاکتور در جدول `sales_returns`، یا سند دستی دفتر
 * (`ledger_entries`) با `personName` برابر نام مشتری فاکتور.
 * هشدار فقط اطلاع‌رسانی است و حذف را نمی‌بندد.
 */
fun invoiceHasLedgerDocument(
    invoiceId: Long,
    customerName: String?,
    salesReturnInvoiceIds: Collection<Long?>,
    manualLedgerPersonNames: Collection<String>,
): Boolean {
    if (invoiceId != 0L && salesReturnInvoiceIds.any { it == invoiceId }) {
        return true
    }
    val name = customerName?.trim().orEmpty()
    return name.isNotEmpty() &&
        manualLedgerPersonNames.any { it.trim() == name }
}

/** سندهای دفتر برای هشدار حذف: برگشت‌های فروش و سندهای دستی. */
data class InvoiceLedgerDocuments(
    val salesReturnInvoiceIds: List<Long?> = emptyList(),
    val manualLedgerPersonNames: List<String> = emptyList(),
)

/**
 * مشاهده زنده سندهای دفتر از برگشت‌های فروش
 * ([WorkshopDao.observeReturns]) و سندهای دستی دفتر
 * ([LedgerDao.observeAll])؛ با ثبت یا جداشدن هر سند، هشدار جزئیات
 * و برگه حذف همان لحظه به‌روز می‌شود.
 */
class ObserveInvoiceLedgerDocumentsUseCase @Inject constructor(
    private val workshopDao: WorkshopDao,
    private val ledgerDao: LedgerDao,
) {
    operator fun invoke(): Flow<InvoiceLedgerDocuments> = combine(
        workshopDao.observeReturns(),
        ledgerDao.observeAll(),
    ) { returns, entries ->
        InvoiceLedgerDocuments(
            salesReturnInvoiceIds = returns.map { it.invoiceId },
            manualLedgerPersonNames = entries.map { it.personName },
        )
    }
}
