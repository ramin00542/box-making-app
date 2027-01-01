package ir.ramin00542.boxmaking.feature.finance.data.repository

import androidx.room.withTransaction
import ir.ramin00542.boxmaking.core.database.BoxMakingDatabase
import ir.ramin00542.boxmaking.core.database.dao.CustomerDao
import ir.ramin00542.boxmaking.core.database.dao.InvoiceDao
import ir.ramin00542.boxmaking.core.database.dao.LedgerDao
import ir.ramin00542.boxmaking.core.database.dao.WorkshopDao
import ir.ramin00542.boxmaking.core.database.entity.CustomerEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoicePaymentEntity
import ir.ramin00542.boxmaking.core.database.entity.LedgerEntryEntity
import ir.ramin00542.boxmaking.core.database.entity.PurchaseInvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.SalesReturnEntity
import ir.ramin00542.boxmaking.core.database.entity.SupplierEntity
import ir.ramin00542.boxmaking.core.database.entity.SupplierPaymentEntity
import ir.ramin00542.boxmaking.feature.finance.domain.model.LedgerEntryKind
import ir.ramin00542.boxmaking.feature.finance.domain.model.LedgerPersonType
import ir.ramin00542.boxmaking.feature.finance.domain.model.PersonLedger
import ir.ramin00542.boxmaking.feature.finance.domain.repository.LedgerRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * پیاده‌سازی دفتر حساب شخص‌محور با Room. سند خودکار ذخیره نمی‌شود
 * و از فاکتور و خرید و برگشت مشتق می‌شود؛ فقط دریافتی و پرداختی
 * دستی و سند تسویه در `ledger_entries` می‌نشینند و مبلغشان جهت‌دار
 * نسبت به مانده شخص است. تسویه در تراکنش دیتابیس مانده فعلی را از
 * همان سندها حساب می‌کند تا سند معکوس دقیقاً هم‌مبلغ مانده باشد.
 */
class LedgerRepositoryImpl @Inject constructor(
    private val customerDao: CustomerDao,
    private val invoiceDao: InvoiceDao,
    private val workshopDao: WorkshopDao,
    private val ledgerDao: LedgerDao,
    private val database: BoxMakingDatabase,
) : LedgerRepository {

    override fun observeLedgers(): Flow<List<PersonLedger>> {
        val sales = combine(
            customerDao.observeOptions(),
            invoiceDao.observeAllInvoices(),
            invoiceDao.observeAllPayments(),
            workshopDao.observeReturns(),
        ) { customers, invoices, payments, returns ->
            SalesSnapshot(customers, invoices, payments, returns)
        }
        val workshop = combine(
            workshopDao.observeSuppliers(),
            workshopDao.observePurchases(),
            workshopDao.observeSupplierPayments(),
            ledgerDao.observeAll(),
        ) { suppliers, purchases, supplierPayments, manual ->
            WorkshopSnapshot(suppliers, purchases, supplierPayments, manual)
        }
        return combine(sales, workshop) { sale, work ->
            LedgerTimelineBuilder.build(
                customers = sale.customers,
                suppliers = work.suppliers,
                invoices = sale.invoices,
                payments = sale.payments,
                purchases = work.purchases,
                supplierPayments = work.supplierPayments,
                returns = sale.returns,
                manualEntries = work.manualEntries,
            )
        }
    }

    override suspend fun addManualEntry(
        personType: LedgerPersonType,
        personId: Long?,
        personName: String,
        kind: LedgerEntryKind,
        title: String,
        amountToman: Long,
        date: Long,
        note: String,
    ): Long {
        val signed = LedgerTimelineBuilder.signedManualAmount(
            personType,
            kind,
            amountToman,
        ) ?: return -1L
        if (amountToman <= 0L) return -1L
        val person = resolvePerson(personType, personId, personName)
            ?: return -1L
        return ledgerDao.insert(
            LedgerEntryEntity(
                personType = personTypeValue(personType),
                personId = person.first,
                personName = person.second,
                kind = kindValue(kind),
                title = title.trim().ifEmpty {
                    LedgerTimelineBuilder.defaultManualTitle(kind)
                },
                amount = signed,
                date = if (date > 0L) date else System.currentTimeMillis(),
                note = note.trim(),
            ),
        )
    }

    override suspend fun updateManualEntry(
        manualId: Long,
        title: String,
        amountToman: Long,
        date: Long,
        note: String,
    ): Boolean {
        if (amountToman <= 0L) return false
        val existing = ledgerDao.getById(manualId) ?: return false
        val personType = personTypeOf(existing.personType) ?: return false
        val kind = kindOf(existing.kind) ?: return false
        // سند تسویه ویرایش نمی‌شود تا مانده صفرش به هم نخورد.
        val signed = LedgerTimelineBuilder.signedManualAmount(
            personType,
            kind,
            amountToman,
        ) ?: return false
        return ledgerDao.updateFields(
            id = manualId,
            title = title.trim().ifEmpty {
                LedgerTimelineBuilder.defaultManualTitle(kind)
            },
            amount = signed,
            date = if (date > 0L) date else existing.date,
            note = note.trim(),
        ) > 0
    }

    override suspend fun deleteManualEntry(manualId: Long): Boolean =
        ledgerDao.deleteById(manualId) > 0

    override suspend fun settle(
        personType: LedgerPersonType,
        personId: Long?,
        personName: String,
        date: Long,
        note: String,
    ): Boolean = database.withTransaction {
        val ledgers = LedgerTimelineBuilder.build(
            customers = customerDao.getAll(),
            suppliers = workshopDao.getSuppliers(),
            invoices = invoiceDao.getAllInvoices(),
            payments = invoiceDao.getAllPayments(),
            purchases = workshopDao.getPurchases(),
            supplierPayments = workshopDao.getSupplierPayments(),
            returns = workshopDao.getReturns(),
            manualEntries = ledgerDao.getAll(),
        )
        val ledger = LedgerTimelineBuilder.findLedger(
            ledgers,
            personType,
            personId,
            personName,
        ) ?: return@withTransaction false
        val amount = LedgerTimelineBuilder.settlementAmount(
            ledger.balanceToman,
        ) ?: return@withTransaction false
        ledgerDao.insert(
            LedgerEntryEntity(
                personType = personTypeValue(personType),
                personId = ledger.personId,
                personName = ledger.personName,
                kind = kindValue(LedgerEntryKind.SETTLEMENT),
                title = LedgerTimelineBuilder.defaultManualTitle(
                    LedgerEntryKind.SETTLEMENT,
                ),
                amount = amount,
                date = if (date > 0L) date else System.currentTimeMillis(),
                note = note.trim(),
            ),
        )
        true
    }

    /**
     * شخص سند دستی: شناسه موجود نام فعلی خودش را می‌گیرد؛ شناسه
     * ناموجود با نام داده‌شده شخص snapshot می‌شود و بدون نام
     * معتبر نیست.
     */
    private suspend fun resolvePerson(
        personType: LedgerPersonType,
        personId: Long?,
        personName: String,
    ): Pair<Long?, String>? {
        val cleanName = personName.trim()
        if (personId != null) {
            val existingName = when (personType) {
                LedgerPersonType.CUSTOMER ->
                    customerDao.getById(personId)?.name
                LedgerPersonType.SUPPLIER ->
                    workshopDao.getSupplier(personId)?.name
            }
            if (existingName != null) return personId to existingName
            if (cleanName.isEmpty()) return null
            return null to cleanName
        }
        if (cleanName.isEmpty()) return null
        return null to cleanName
    }

    private fun personTypeValue(personType: LedgerPersonType): String =
        when (personType) {
            LedgerPersonType.CUSTOMER -> "customer"
            LedgerPersonType.SUPPLIER -> "supplier"
        }

    private fun personTypeOf(value: String): LedgerPersonType? =
        when (value) {
            "customer" -> LedgerPersonType.CUSTOMER
            "supplier" -> LedgerPersonType.SUPPLIER
            else -> null
        }

    private fun kindValue(kind: LedgerEntryKind): String = when (kind) {
        LedgerEntryKind.RECEIPT -> "receipt"
        LedgerEntryKind.PAYMENT -> "payment"
        LedgerEntryKind.SETTLEMENT -> "settlement"
        else -> ""
    }

    private fun kindOf(value: String): LedgerEntryKind? = when (value) {
        "receipt" -> LedgerEntryKind.RECEIPT
        "payment" -> LedgerEntryKind.PAYMENT
        "settlement" -> LedgerEntryKind.SETTLEMENT
        else -> null
    }

    private data class SalesSnapshot(
        val customers: List<CustomerEntity>,
        val invoices: List<InvoiceEntity>,
        val payments: List<InvoicePaymentEntity>,
        val returns: List<SalesReturnEntity>,
    )

    private data class WorkshopSnapshot(
        val suppliers: List<SupplierEntity>,
        val purchases: List<PurchaseInvoiceEntity>,
        val supplierPayments: List<SupplierPaymentEntity>,
        val manualEntries: List<LedgerEntryEntity>,
    )
}
