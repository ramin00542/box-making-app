package ir.ramin00542.boxmaking.feature.finance

import ir.ramin00542.boxmaking.core.database.entity.CustomerEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoicePaymentEntity
import ir.ramin00542.boxmaking.core.database.entity.LedgerEntryEntity
import ir.ramin00542.boxmaking.core.database.entity.PurchaseInvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.SalesReturnEntity
import ir.ramin00542.boxmaking.core.database.entity.SupplierEntity
import ir.ramin00542.boxmaking.core.database.entity.SupplierPaymentEntity
import ir.ramin00542.boxmaking.feature.finance.data.repository.LedgerTimelineBuilder
import ir.ramin00542.boxmaking.feature.finance.domain.model.LedgerCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.LedgerEntryKind
import ir.ramin00542.boxmaking.feature.finance.domain.model.LedgerPersonType
import ir.ramin00542.boxmaking.feature.finance.domain.model.PersonLedger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** تست دفتر حساب شخص‌محور: جهت مانده، جمع‌ها و تسویه. */
class LedgerTest {

    private fun ledger(
        personType: LedgerPersonType,
        balance: Long,
        name: String = "شخص",
    ) = PersonLedger(personType, 1L, name, balance, emptyList())

    @Test
    fun balanceLabel_customerAndSupplierDirections() {
        assertEquals(
            "طلب ما",
            ledger(LedgerPersonType.CUSTOMER, 100L).balanceLabel,
        )
        assertEquals(
            "بدهی ما",
            ledger(LedgerPersonType.CUSTOMER, -100L).balanceLabel,
        )
        assertEquals(
            "تسویه",
            ledger(LedgerPersonType.CUSTOMER, 0L).balanceLabel,
        )
        assertEquals(
            "بدهی ما",
            ledger(LedgerPersonType.SUPPLIER, 100L).balanceLabel,
        )
        assertEquals(
            "طلب ما",
            ledger(LedgerPersonType.SUPPLIER, -100L).balanceLabel,
        )
        assertEquals(
            "تسویه",
            ledger(LedgerPersonType.SUPPLIER, 0L).balanceLabel,
        )
    }

    @Test
    fun totals_receivableAndPayableSeparateAndNetIsDifference() {
        val totals = LedgerCalculator.totals(
            listOf(
                ledger(LedgerPersonType.CUSTOMER, 480_000L),
                ledger(LedgerPersonType.CUSTOMER, -70_000L),
                ledger(LedgerPersonType.SUPPLIER, 330_000L),
                ledger(LedgerPersonType.SUPPLIER, -40_000L),
                ledger(LedgerPersonType.CUSTOMER, 0L),
            ),
        )
        assertEquals(520_000L, totals.totalReceivableToman)
        assertEquals(400_000L, totals.totalPayableToman)
        assertEquals(120_000L, totals.netToman)
        assertEquals(
            0L,
            LedgerCalculator.totals(emptyList()).netToman,
        )
    }

    @Test
    fun signedManualAmount_directionByPersonAndKind() {
        assertEquals(
            -100L,
            LedgerTimelineBuilder.signedManualAmount(
                LedgerPersonType.CUSTOMER,
                LedgerEntryKind.RECEIPT,
                100L,
            ),
        )
        assertEquals(
            100L,
            LedgerTimelineBuilder.signedManualAmount(
                LedgerPersonType.CUSTOMER,
                LedgerEntryKind.PAYMENT,
                100L,
            ),
        )
        assertEquals(
            100L,
            LedgerTimelineBuilder.signedManualAmount(
                LedgerPersonType.SUPPLIER,
                LedgerEntryKind.RECEIPT,
                100L,
            ),
        )
        assertEquals(
            -100L,
            LedgerTimelineBuilder.signedManualAmount(
                LedgerPersonType.SUPPLIER,
                LedgerEntryKind.PAYMENT,
                100L,
            ),
        )
        assertNull(
            LedgerTimelineBuilder.signedManualAmount(
                LedgerPersonType.CUSTOMER,
                LedgerEntryKind.INVOICE,
                100L,
            ),
        )
        assertNull(
            LedgerTimelineBuilder.signedManualAmount(
                LedgerPersonType.CUSTOMER,
                LedgerEntryKind.SETTLEMENT,
                100L,
            ),
        )
    }

    @Test
    fun customerLedger_issuedInvoicePaymentsReturnAndManual() {
        val ledgers = LedgerTimelineBuilder.build(
            customers = listOf(
                CustomerEntity(id = 1, name = "مشتری الف"),
                CustomerEntity(id = 2, name = "مشتری بدون سند"),
            ),
            suppliers = emptyList(),
            invoices = listOf(
                InvoiceEntity(
                    id = 10,
                    number = "1001",
                    type = "invoice",
                    status = "partial",
                    issuedAt = 1_000,
                    customerId = 1,
                    customerName = "مشتری الف",
                    total = 1_000_000,
                    createdAt = 1_000,
                ),
                // پیش‌فاکتور و پیش‌نویس و لغوشده سند دفتر نیستند.
                InvoiceEntity(
                    id = 11,
                    number = "1002",
                    type = "proforma",
                    status = "issued",
                    issuedAt = 2_000,
                    customerId = 1,
                    total = 500_000,
                    createdAt = 2_000,
                ),
                InvoiceEntity(
                    id = 12,
                    number = "1003",
                    type = "invoice",
                    status = "cancelled",
                    issuedAt = 3_000,
                    customerId = 1,
                    total = 700_000,
                    createdAt = 3_000,
                ),
            ),
            payments = listOf(
                InvoicePaymentEntity(
                    id = 20,
                    invoiceId = 10,
                    amount = 400_000,
                    type = "cash",
                    paidAt = 4_000,
                ),
                // بستانکاری اعمال‌شده پول تازه نیست و شمرده نمی‌شود.
                InvoicePaymentEntity(
                    id = 21,
                    invoiceId = 10,
                    amount = 100_000,
                    type = "credit",
                    paidAt = 5_000,
                ),
                InvoicePaymentEntity(
                    id = 22,
                    invoiceId = 12,
                    amount = 700_000,
                    type = "cash",
                    paidAt = 6_000,
                ),
            ),
            purchases = emptyList(),
            supplierPayments = emptyList(),
            returns = listOf(
                SalesReturnEntity(
                    id = 30,
                    invoiceId = 10,
                    invoiceNumber = "1001",
                    customerName = "مشتری الف",
                    amount = 50_000,
                    returnedAt = 7_000,
                    reason = "خرابی",
                ),
            ),
            manualEntries = listOf(
                LedgerEntryEntity(
                    id = 40,
                    personType = "customer",
                    personId = 1,
                    personName = "مشتری الف",
                    kind = "receipt",
                    title = "دریافتی دستی",
                    amount = -100_000,
                    date = 8_000,
                ),
                LedgerEntryEntity(
                    id = 41,
                    personType = "customer",
                    personId = 1,
                    personName = "مشتری الف",
                    kind = "payment",
                    title = "پرداختی دستی",
                    amount = 30_000,
                    date = 9_000,
                ),
            ),
        )
        val customer = ledgers.first { it.personId == 1L }
        // ۱٬۰۰۰٬۰۰۰ − ۴۰۰٬۰۰۰ − ۵۰٬۰۰۰ − ۱۰۰٬۰۰۰ + ۳۰٬۰۰۰
        assertEquals(480_000L, customer.balanceToman)
        assertEquals("طلب ما", customer.balanceLabel)
        assertEquals(
            customer.balanceToman,
            customer.entries.sumOf { it.amountToman },
        )
        // خط زمانی تازه‌ترین اول است.
        assertEquals(
            customer.entries.map { it.date }.sortedDescending(),
            customer.entries.map { it.date },
        )
        assertEquals(9_000L, customer.entries.first().date)
        assertTrue(customer.entries.none { it.isSettled })
        assertEquals(
            listOf(40L, 41L),
            customer.entries.mapNotNull { it.manualId }.sorted(),
        )
        // مشتری موجود بدون سند هم در دفتر هست و تسویه نشان ندارد.
        val empty = ledgers.first { it.personId == 2L }
        assertEquals(0L, empty.balanceToman)
        assertTrue(empty.entries.isEmpty())
        assertEquals("تسویه", empty.balanceLabel)
    }

    @Test
    fun supplierLedger_purchasePaymentsAndManual() {
        val ledgers = LedgerTimelineBuilder.build(
            customers = emptyList(),
            suppliers = listOf(SupplierEntity(id = 1, name = "مقوا فروش")),
            invoices = emptyList(),
            payments = emptyList(),
            purchases = listOf(
                PurchaseInvoiceEntity(
                    id = 10,
                    supplierId = 1,
                    supplierName = "مقوا فروش",
                    number = "P-1",
                    date = 1_000,
                    total = 900_000,
                    paidAmount = 400_000,
                    createdAt = 1_000,
                ),
            ),
            supplierPayments = listOf(
                SupplierPaymentEntity(
                    id = 20,
                    supplierId = 1,
                    amount = 200_000,
                    paidAt = 2_000,
                ),
                // پرداخت جدای بدون تأمین‌کننده نام ندارد و شمرده نمی‌شود.
                SupplierPaymentEntity(
                    id = 21,
                    supplierId = null,
                    amount = 999_000,
                    paidAt = 3_000,
                ),
            ),
            returns = emptyList(),
            manualEntries = listOf(
                LedgerEntryEntity(
                    id = 30,
                    personType = "supplier",
                    personId = 1,
                    personName = "مقوا فروش",
                    kind = "receipt",
                    title = "دریافتی دستی",
                    amount = 50_000,
                    date = 4_000,
                ),
                LedgerEntryEntity(
                    id = 31,
                    personType = "supplier",
                    personId = 1,
                    personName = "مقوا فروش",
                    kind = "payment",
                    title = "پرداختی دستی",
                    amount = -20_000,
                    date = 5_000,
                ),
            ),
        )
        val supplier = ledgers.single()
        // ۹۰۰٬۰۰۰ − ۴۰۰٬۰۰۰ − ۲۰۰٬۰۰۰ + ۵۰٬۰۰۰ − ۲۰٬۰۰۰
        assertEquals(330_000L, supplier.balanceToman)
        assertEquals("بدهی ما", supplier.balanceLabel)
        assertEquals(
            supplier.balanceToman,
            supplier.entries.sumOf { it.amountToman },
        )
        assertEquals(
            LedgerEntryKind.PURCHASE,
            supplier.entries.last().kind,
        )
    }

    @Test
    fun settlement_reverseAmountZeroesBalanceAndMarksSettled() {
        assertNull(LedgerTimelineBuilder.settlementAmount(0L))
        assertEquals(
            -480_000L,
            LedgerTimelineBuilder.settlementAmount(480_000L),
        )
        assertEquals(
            70_000L,
            LedgerTimelineBuilder.settlementAmount(-70_000L),
        )

        val base = LedgerTimelineBuilder.build(
            customers = listOf(CustomerEntity(id = 1, name = "مشتری")),
            suppliers = emptyList(),
            invoices = listOf(
                InvoiceEntity(
                    id = 10,
                    number = "1001",
                    type = "invoice",
                    status = "issued",
                    issuedAt = 1_000,
                    customerId = 1,
                    total = 480_000,
                    createdAt = 1_000,
                ),
            ),
            payments = emptyList(),
            purchases = emptyList(),
            supplierPayments = emptyList(),
            returns = emptyList(),
            manualEntries = emptyList(),
        ).single()
        val settlement = LedgerTimelineBuilder.settlementAmount(
            base.balanceToman,
        )!!
        val settled = LedgerTimelineBuilder.build(
            customers = listOf(CustomerEntity(id = 1, name = "مشتری")),
            suppliers = emptyList(),
            invoices = listOf(
                InvoiceEntity(
                    id = 10,
                    number = "1001",
                    type = "invoice",
                    status = "issued",
                    issuedAt = 1_000,
                    customerId = 1,
                    total = 480_000,
                    createdAt = 1_000,
                ),
            ),
            payments = emptyList(),
            purchases = emptyList(),
            supplierPayments = emptyList(),
            returns = emptyList(),
            manualEntries = listOf(
                LedgerEntryEntity(
                    id = 99,
                    personType = "customer",
                    personId = 1,
                    personName = "مشتری",
                    kind = "settlement",
                    title = "تسویه حساب",
                    amount = settlement,
                    date = 2_000,
                ),
            ),
        ).single()
        assertEquals(0L, settled.balanceToman)
        assertEquals("تسویه", settled.balanceLabel)
        assertTrue(settled.entries.all { it.isSettled })
        assertEquals(
            LedgerEntryKind.SETTLEMENT,
            settled.entries.first().kind,
        )
        assertEquals(99L, settled.entries.first().manualId)
        // مانده صفر تسویه دوباره ندارد.
        assertNull(
            LedgerTimelineBuilder.settlementAmount(settled.balanceToman),
        )
    }

    @Test
    fun snapshotPersons_fromUnlinkedDocuments() {
        val ledgers = LedgerTimelineBuilder.build(
            customers = emptyList(),
            suppliers = emptyList(),
            invoices = listOf(
                InvoiceEntity(
                    id = 10,
                    number = "1001",
                    type = "invoice",
                    status = "paid",
                    issuedAt = 1_000,
                    customerId = null,
                    customerName = "مشتری قدیمی",
                    total = 200_000,
                    createdAt = 1_000,
                ),
            ),
            payments = listOf(
                InvoicePaymentEntity(
                    id = 20,
                    invoiceId = 10,
                    amount = 250_000,
                    type = "transfer",
                    paidAt = 2_000,
                ),
            ),
            purchases = listOf(
                PurchaseInvoiceEntity(
                    id = 30,
                    supplierId = null,
                    supplierName = "تأمین‌کننده قدیمی",
                    number = "",
                    date = 3_000,
                    total = 100_000,
                    paidAmount = 150_000,
                    createdAt = 3_000,
                ),
            ),
            supplierPayments = emptyList(),
            returns = listOf(
                SalesReturnEntity(
                    id = 40,
                    invoiceId = null,
                    invoiceNumber = "999",
                    customerName = "مشتری قدیمی",
                    amount = 10_000,
                    returnedAt = 4_000,
                ),
            ),
            manualEntries = emptyList(),
        )
        val customer = ledgers.first {
            it.personType == LedgerPersonType.CUSTOMER
        }
        assertNull(customer.personId)
        assertEquals("مشتری قدیمی", customer.personName)
        // اضافه‌پرداخت و برگشت: مانده منفی یعنی بدهی ما به مشتری.
        assertEquals(-60_000L, customer.balanceToman)
        assertEquals("بدهی ما", customer.balanceLabel)

        val supplier = ledgers.first {
            it.personType == LedgerPersonType.SUPPLIER
        }
        assertNull(supplier.personId)
        // اضافه‌پرداخت خرید: مانده منفی یعنی طلب ما از تأمین‌کننده.
        assertEquals(-50_000L, supplier.balanceToman)
        assertEquals("طلب ما", supplier.balanceLabel)

        // پیدا کردن شخص snapshot با نام، با نرمال‌سازی ي/ك عربی.
        val found = LedgerTimelineBuilder.findLedger(
            ledgers,
            LedgerPersonType.CUSTOMER,
            null,
            "مشتري قديمي",
        )
        assertEquals(customer, found)
        assertFalse(
            LedgerTimelineBuilder.findLedger(
                ledgers,
                LedgerPersonType.CUSTOMER,
                123L,
                "مشتری قدیمی",
            ) != null,
        )
    }
}
