package ir.ramin00542.boxmaking.feature.finance.data.repository

import ir.ramin00542.boxmaking.core.database.entity.CustomerEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.InvoicePaymentEntity
import ir.ramin00542.boxmaking.core.database.entity.LedgerEntryEntity
import ir.ramin00542.boxmaking.core.database.entity.PurchaseInvoiceEntity
import ir.ramin00542.boxmaking.core.database.entity.SalesReturnEntity
import ir.ramin00542.boxmaking.core.database.entity.SupplierEntity
import ir.ramin00542.boxmaking.core.database.entity.SupplierPaymentEntity
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.LedgerEntry
import ir.ramin00542.boxmaking.feature.finance.domain.model.LedgerEntryKind
import ir.ramin00542.boxmaking.feature.finance.domain.model.LedgerPersonType
import ir.ramin00542.boxmaking.feature.finance.domain.model.PersonLedger
import java.math.BigInteger
import java.util.Locale

/**
 * ساخت دفتر حساب اشخاص از سندهای واقعی. مانده هر شخص جمع جهت‌دار
 * اسناد خط زمانی اوست:
 *
 * - مشتری: فاکتور صادرشده (issued/partial/paid) بدهکار با جمع کل،
 *   پرداخت‌های دفتر فاکتور بستانکار، برگشت از فروش بستانکار،
 *   دریافتی دستی بستانکار، پرداختی دستی بدهکار و سند تسویه معکوس
 *   مانده. مانده مثبت یعنی طلب ما. پرداخت نوع بستانکاری
 *   (`credit`) پول تازه نیست و اعمال اضافه‌پرداخت قبلی روی فاکتور
 *   است، پس در دفتر نمی‌آید تا دوبار شمرده نشود؛ همان قاعده
 *   بستانکاری مشتری. پیش‌فاکتور و پیش‌نویس و لغوشده و پرداخت‌های
 *   آن‌ها سند دفتر نیستند.
 * - تأمین‌کننده: فاکتور خرید بدهی ما، پرداختی همان فاکتور و پرداخت
 *   جدا و پرداختی دستی کم‌کننده، دریافتی دستی افزاینده و تسویه
 *   معکوس. مانده مثبت یعنی بدهی ما. پرداخت جدای بدون تأمین‌کننده
 *   (پس از حذف او) نام snapshot ندارد و مثل مانده تأمین‌کننده در
 *   بخش کارگاه شمرده نمی‌شود.
 *
 * اشخاص از مشتری‌ها و تأمین‌کننده‌های موجود (حتی بدون سند) و
 * نام‌های snapshot سندهای بی‌اتصال ساخته می‌شوند؛ شخص snapshot با
 * مشتری هم‌نام موجود یکی نمی‌شود چون ممکن است دو نفر باشند.
 */
internal object LedgerTimelineBuilder {

    /** نام شخص سندی که نه اتصال دارد نه نام snapshot. */
    const val UNNAMED_PERSON = "بدون نام"

    private data class PersonKey(
        val personType: LedgerPersonType,
        val personId: Long?,
        val nameKey: String,
    )

    private class PersonAcc(
        val personType: LedgerPersonType,
        val personId: Long?,
        var personName: String,
    ) {
        val entries = mutableListOf<LedgerEntry>()
    }

    /** نرمال‌سازی نام برای یکی‌کردن snapshotهای یک شخص. */
    fun normalizePersonName(raw: String): String = raw
        .trim()
        .lowercase(Locale.ROOT)
        .replace('ي', 'ی')
        .replace('ك', 'ک')
        .replace(Regex("\\s+"), " ")

    /**
     * مبلغ جهت‌دار سند دستی از مبلغ مثبت آن؛ فقط دریافتی و پرداختی.
     * null یعنی نوع سند دستی نیست.
     */
    fun signedManualAmount(
        personType: LedgerPersonType,
        kind: LedgerEntryKind,
        amountToman: Long,
    ): Long? = when (kind) {
        LedgerEntryKind.RECEIPT -> when (personType) {
            LedgerPersonType.CUSTOMER -> negate(amountToman)
            LedgerPersonType.SUPPLIER -> amountToman
        }
        LedgerEntryKind.PAYMENT -> when (personType) {
            LedgerPersonType.CUSTOMER -> amountToman
            LedgerPersonType.SUPPLIER -> negate(amountToman)
        }
        else -> null
    }

    /** مبلغ جهت‌دار سند تسویه؛ مانده صفر تسویه ندارد و null است. */
    fun settlementAmount(balanceToman: Long): Long? =
        if (balanceToman == 0L) null else negate(balanceToman)

    /**
     * پیدا کردن دفتر شخص برای تسویه: اول با شناسه، وگرنه با نام
     * نرمال‌شده؛ نام هم‌نام چند شخص فقط وقتی یکی است پذیرفته
     * می‌شود تا تسویه روی شخص اشتباه ننشیند.
     */
    fun findLedger(
        ledgers: List<PersonLedger>,
        personType: LedgerPersonType,
        personId: Long?,
        personName: String,
    ): PersonLedger? {
        if (personId != null) {
            return ledgers.firstOrNull {
                it.personType == personType && it.personId == personId
            }
        }
        val nameKey = normalizePersonName(personName)
        if (nameKey.isEmpty()) return null
        val matches = ledgers.filter {
            it.personType == personType &&
                normalizePersonName(it.personName) == nameKey
        }
        return matches.singleOrNull()
            ?: matches.firstOrNull { it.personId == null }
    }

    fun build(
        customers: List<CustomerEntity>,
        suppliers: List<SupplierEntity>,
        invoices: List<InvoiceEntity>,
        payments: List<InvoicePaymentEntity>,
        purchases: List<PurchaseInvoiceEntity>,
        supplierPayments: List<SupplierPaymentEntity>,
        returns: List<SalesReturnEntity>,
        manualEntries: List<LedgerEntryEntity>,
    ): List<PersonLedger> {
        val persons = LinkedHashMap<PersonKey, PersonAcc>()

        fun person(
            personType: LedgerPersonType,
            personId: Long?,
            personName: String,
        ): PersonAcc {
            val cleanName = personName.trim()
            val key = if (personId != null) {
                PersonKey(personType, personId, "")
            } else {
                PersonKey(
                    personType,
                    null,
                    normalizePersonName(
                        cleanName.ifEmpty { UNNAMED_PERSON },
                    ),
                )
            }
            val acc = persons.getOrPut(key) {
                PersonAcc(
                    personType = personType,
                    personId = personId,
                    personName = cleanName.ifEmpty { UNNAMED_PERSON },
                )
            }
            if (acc.personName == UNNAMED_PERSON && cleanName.isNotEmpty()) {
                acc.personName = cleanName
            }
            return acc
        }

        fun add(
            acc: PersonAcc,
            id: String,
            kind: LedgerEntryKind,
            title: String,
            amountToman: Long,
            date: Long,
            note: String = "",
            manualId: Long? = null,
        ) {
            acc.entries += LedgerEntry(
                id = id,
                personType = acc.personType,
                personId = acc.personId,
                personName = acc.personName,
                kind = kind,
                title = title,
                amountToman = amountToman,
                date = date,
                note = note,
                manualId = manualId,
            )
        }

        // اشخاص موجود از اول هستند، حتی اگر هنوز سندی ندارند؛ نام
        // فعلی آن‌ها بر نام snapshot سندها مقدم است.
        customers.forEach {
            person(LedgerPersonType.CUSTOMER, it.id, it.name)
        }
        suppliers.forEach {
            person(LedgerPersonType.SUPPLIER, it.id, it.name)
        }

        val issuedInvoices = invoices.filter { invoice ->
            invoice.type == "invoice" &&
                invoice.status in setOf("issued", "partial", "paid")
        }
        val issuedById = issuedInvoices.associateBy { it.id }
        val invoiceById = invoices.associateBy { it.id }

        issuedInvoices.forEach { invoice ->
            val acc = person(
                LedgerPersonType.CUSTOMER,
                invoice.customerId,
                invoice.customerName.orEmpty(),
            )
            add(
                acc = acc,
                id = "invoice-${invoice.id}",
                kind = LedgerEntryKind.INVOICE,
                title = "فاکتور ${invoice.number.trim()}".trim(),
                amountToman = invoice.total,
                date = if (invoice.issuedAt > 0L) {
                    invoice.issuedAt
                } else {
                    invoice.createdAt
                },
            )
        }
        payments.forEach { payment ->
            val invoice = issuedById[payment.invoiceId] ?: return@forEach
            // بستانکاری اعمال‌شده پول تازه نیست؛ در دفتر نمی‌آید.
            if (payment.type == "credit") return@forEach
            val acc = person(
                LedgerPersonType.CUSTOMER,
                invoice.customerId,
                invoice.customerName.orEmpty(),
            )
            val number = invoice.number.trim()
            add(
                acc = acc,
                id = "invoice-payment-${payment.id}",
                kind = LedgerEntryKind.RECEIPT,
                title = if (payment.type == "adjustment") {
                    "تعدیل پرداخت فاکتور $number".trim()
                } else {
                    "دریافت بابت فاکتور $number".trim()
                },
                amountToman = negate(payment.amount),
                date = payment.paidAt,
            )
        }
        returns.forEach { salesReturn ->
            val invoice = salesReturn.invoiceId?.let { invoiceById[it] }
            val acc = person(
                LedgerPersonType.CUSTOMER,
                invoice?.customerId,
                invoice?.customerName
                    ?: salesReturn.customerName,
            )
            val number = salesReturn.invoiceNumber.trim()
            add(
                acc = acc,
                id = "sales-return-${salesReturn.id}",
                kind = LedgerEntryKind.RETURN,
                title = if (number.isEmpty()) {
                    "برگشت از فروش"
                } else {
                    "برگشت از فروش فاکتور $number"
                },
                amountToman = negate(salesReturn.amount),
                date = salesReturn.returnedAt,
                note = salesReturn.reason,
            )
        }
        purchases.forEach { purchase ->
            val acc = person(
                LedgerPersonType.SUPPLIER,
                purchase.supplierId,
                purchase.supplierName,
            )
            val number = purchase.number.trim()
            val date = if (purchase.date > 0L) {
                purchase.date
            } else {
                purchase.createdAt
            }
            add(
                acc = acc,
                id = "purchase-${purchase.id}",
                kind = LedgerEntryKind.PURCHASE,
                title = if (number.isEmpty()) {
                    "خرید"
                } else {
                    "فاکتور خرید $number"
                },
                amountToman = purchase.total,
                date = date,
            )
            if (purchase.paidAmount != 0L) {
                add(
                    acc = acc,
                    id = "purchase-payment-${purchase.id}",
                    kind = LedgerEntryKind.PAYMENT,
                    title = if (number.isEmpty()) {
                        "پرداخت بابت خرید"
                    } else {
                        "پرداخت بابت فاکتور خرید $number"
                    },
                    amountToman = negate(purchase.paidAmount),
                    date = date,
                )
            }
        }
        supplierPayments.forEach { payment ->
            val supplierId = payment.supplierId ?: return@forEach
            val acc = person(
                LedgerPersonType.SUPPLIER,
                supplierId,
                "",
            )
            add(
                acc = acc,
                id = "supplier-payment-${payment.id}",
                kind = LedgerEntryKind.PAYMENT,
                title = "پرداخت به تأمین‌کننده",
                amountToman = negate(payment.amount),
                date = payment.paidAt,
                note = payment.note,
            )
        }
        manualEntries.forEach { entry ->
            val personType = when (entry.personType) {
                "customer" -> LedgerPersonType.CUSTOMER
                "supplier" -> LedgerPersonType.SUPPLIER
                else -> return@forEach
            }
            val kind = when (entry.kind) {
                "receipt" -> LedgerEntryKind.RECEIPT
                "payment" -> LedgerEntryKind.PAYMENT
                "settlement" -> LedgerEntryKind.SETTLEMENT
                else -> return@forEach
            }
            val acc = person(personType, entry.personId, entry.personName)
            add(
                acc = acc,
                id = "manual-${entry.id}",
                kind = kind,
                title = entry.title.trim().ifEmpty {
                    defaultManualTitle(kind)
                },
                amountToman = entry.amount,
                date = entry.date,
                note = entry.note,
                manualId = entry.id,
            )
        }

        return persons.values
            .map { acc ->
                val balance = FinanceCalculator.saturatingSum(
                    acc.entries.map { it.amountToman },
                )
                val settled = balance == 0L && acc.entries.isNotEmpty()
                PersonLedger(
                    personType = acc.personType,
                    personId = acc.personId,
                    personName = acc.personName,
                    balanceToman = balance,
                    entries = acc.entries
                        .map {
                            it.copy(
                                personName = acc.personName,
                                isSettled = settled,
                            )
                        }
                        .sortedWith(
                            compareByDescending<LedgerEntry> { it.date }
                                .thenByDescending { it.manualId ?: -1L }
                                .thenByDescending { it.id },
                        ),
                )
            }
            .sortedWith(
                compareByDescending<PersonLedger> {
                    BigInteger.valueOf(it.balanceToman).abs()
                }.thenBy { it.personType.ordinal }
                    .thenBy { it.personName },
            )
    }

    /** عنوان پیش‌فرض سند دستی بدون عنوان. */
    fun defaultManualTitle(kind: LedgerEntryKind): String = when (kind) {
        LedgerEntryKind.RECEIPT -> "دریافتی"
        LedgerEntryKind.PAYMENT -> "پرداختی"
        LedgerEntryKind.SETTLEMENT -> "تسویه حساب"
        else -> "سند دستی"
    }

    private fun negate(amount: Long): Long =
        FinanceCalculator.saturatingSubtract(0L, amount)
}
