package ir.ramin00542.boxmaking.feature.invoices.domain.model

/** نوع سند؛ همان مقادیر نسخه وب. */
enum class InvoiceType(val value: String, val label: String) {
    INVOICE("invoice", "فاکتور"),
    PROFORMA("proforma", "پیش‌فاکتور"),
    ;

    companion object {
        fun fromValue(value: String): InvoiceType =
            entries.firstOrNull { it.value == value } ?: INVOICE
    }
}

/** وضعیت سند؛ پرداخت‌شده و مانده دارد همیشه از مبلغ‌ها حساب می‌شود. */
enum class InvoiceStatus(val value: String, val label: String) {
    DRAFT("draft", "پیش‌نویس"),
    ISSUED("issued", "صادرشده"),
    PARTIAL("partial", "مانده دارد"),
    PAID("paid", "پرداخت‌شده"),
    CANCELLED("cancelled", "لغوشده"),
    ;

    companion object {
        fun fromValue(value: String): InvoiceStatus =
            entries.firstOrNull { it.value == value } ?: DRAFT

        /** انتخاب‌های فرم؛ بقیه وضعیت‌ها خودکار از پرداخت درمی‌آیند. */
        val choices: List<InvoiceStatus> = listOf(DRAFT, ISSUED, CANCELLED)
    }
}

/** ردیف کالا یا خدمت فاکتور با اتصال اختیاری به قالب برش. */
data class InvoiceItem(
    val id: Long = 0,
    val templateId: Long? = null,
    val templateCode: String? = null,
    val description: String,
    val quantity: Int,
    val unitPrice: Long,
) {
    val lineTotal: Long
        get() = try {
            Math.multiplyExact(quantity.toLong(), unitPrice)
        } catch (e: ArithmeticException) {
            Long.MAX_VALUE
        }
}

/**
 * مدل دامنه فاکتور و پیش‌فاکتور؛ همان فیلدها و رفتار نسخه وب.
 * مبلغ‌ها تومان صحیح و تاریخ‌ها میلی‌ثانیه epoch هستند.
 */
data class Invoice(
    val id: Long = 0,
    val number: String,
    val type: InvoiceType = InvoiceType.INVOICE,
    val status: InvoiceStatus = InvoiceStatus.ISSUED,
    val issuedAt: Long = 0,
    val dueAt: Long? = null,
    val customerId: Long? = null,
    val customerName: String? = null,
    val customerLabel: String? = null,
    val discount: Long = 0,
    val subtotal: Long = 0,
    val total: Long = 0,
    val paidAmount: Long = 0,
    val notes: String? = null,
    val isSample: Boolean = false,
    val items: List<InvoiceItem> = emptyList(),
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
) {
    val remaining: Long get() = maxOf(0L, total - paidAmount)

    /** نام نمایشی مشتری: ثبت‌شده، وگرنه متن آزاد. */
    val displayCustomer: String
        get() = customerLabel ?: customerName ?: "بدون مشتری"

    /** سررسید گذشته و هنوز مانده دارد؟ */
    fun isOverdue(now: Long): Boolean =
        dueAt != null && remaining > 0 &&
            (status == InvoiceStatus.ISSUED || status == InvoiceStatus.PARTIAL) &&
            dueAt < now
}

/** فاکتور در فهرست با شمار ردیف‌ها. */
data class InvoiceListItem(
    val invoice: Invoice,
    val itemCount: Int,
)

/** گزینه انتخاب مشتری در فرم فاکتور. */
data class InvoiceCustomerOption(
    val id: Long,
    val name: String,
    val brand: String?,
) {
    val label: String get() = if (brand.isNullOrBlank()) name else "$name · $brand"
}

/** گزینه انتخاب قالب در ردیف فاکتور؛ شرح از نام و ابعاد پر می‌شود. */
data class InvoiceTemplateOption(
    val id: Long,
    val code: String,
    val name: String,
    val dimensionsText: String?,
) {
    val label: String get() = "$name ($code)"
    val description: String
        get() = if (dimensionsText.isNullOrBlank()) {
            "$name ($code)"
        } else {
            "$name ($code) — $dimensionsText میلی‌متر"
        }
}

data class InvoiceTotals(
    val subtotal: Long,
    val total: Long,
    val remaining: Long,
)

/** همه جمع‌ها فقط اینجا و از ردیف‌ها حساب می‌شوند؛ مثل نسخه وب. */
fun computeTotals(
    items: List<InvoiceItem>,
    discount: Long,
    paidAmount: Long,
): InvoiceTotals {
    val subtotal = items.sumOf { it.lineTotal }
    val total = maxOf(0L, subtotal - discount)
    return InvoiceTotals(
        subtotal = subtotal,
        total = total,
        remaining = maxOf(0L, total - paidAmount),
    )
}

/** وضعیت نهایی از انتخاب کاربر و مبلغ‌ها؛ پیش‌نویس و لغوشده دست‌نخورده می‌مانند. */
fun deriveStatus(choice: InvoiceStatus, total: Long, paidAmount: Long): InvoiceStatus =
    when {
        choice == InvoiceStatus.DRAFT || choice == InvoiceStatus.CANCELLED -> choice
        // سند با جمع صفر (ردیف رایگان یا تخفیف کامل) هم تسویه است.
        paidAmount >= total -> InvoiceStatus.PAID
        paidAmount > 0 -> InvoiceStatus.PARTIAL
        else -> InvoiceStatus.ISSUED
    }

/** شماره پیشنهادی بعدی: بزرگ‌ترین شماره عددی موجود + یک، از ۱۰۰۱ شروع می‌شود. */
fun nextInvoiceNumber(existingNumbers: List<String>): String {
    var max = 1000L
    val trailing = Regex("(\\d+)\\s*$")
    for (number in existingNumbers) {
        val match = trailing.find(number) ?: continue
        val value = match.groupValues[1].toLongOrNull() ?: continue
        if (value > max) max = value
    }
    return (max + 1).toString()
}

/**
 * اعتبارسنجی فاکتور؛ همان قواعد نسخه وب با پیام فارسی کنار هر فیلد.
 * جمع‌ها و وضعیت قبل از ذخیره در UseCase از ردیف‌ها حساب می‌شوند.
 */
object InvoiceValidator {

    fun validate(invoice: Invoice): Map<String, String> {
        val errors = mutableMapOf<String, String>()

        when {
            invoice.number.isBlank() -> errors["number"] = "شماره فاکتور را وارد کن."
            invoice.number.length > 40 -> errors["number"] = "شماره فاکتور خیلی بلند است."
        }
        if (invoice.issuedAt <= 0L) errors["issuedAt"] = "تاریخ صدور را وارد کن."
        if (invoice.dueAt != null && invoice.dueAt < invoice.issuedAt) {
            errors["dueAt"] = "سررسید نمی‌تواند قبل از تاریخ صدور باشد."
        }
        if (invoice.discount < 0) errors["discount"] = "تخفیف نمی‌تواند منفی باشد."
        if (invoice.paidAmount < 0) {
            errors["paidAmount"] = "پرداخت‌شده نمی‌تواند منفی باشد."
        }

        invoice.items.forEachIndexed { index, item ->
            when {
                item.description.isBlank() ->
                    errors["item-$index"] = "شرح ردیف ${index + 1} را وارد کن."
                item.quantity <= 0 ->
                    errors["item-$index"] =
                        "تعداد ردیف ${index + 1} باید عدد صحیح بزرگ‌تر از صفر باشد."
                item.unitPrice < 0 ->
                    errors["item-$index"] =
                        "قیمت واحد ردیف ${index + 1} باید عدد صحیح تومان و نامنفی باشد."
            }
        }
        if (invoice.items.isEmpty()) {
            errors["items"] = "دست‌کم یک ردیف کالا یا خدمت لازم است."
        }

        val totals = computeTotals(invoice.items, invoice.discount, invoice.paidAmount)
        if ("discount" !in errors && invoice.discount > totals.subtotal) {
            errors["discount"] = "تخفیف نمی‌تواند از جمع ردیف‌ها بیشتر باشد."
        }
        if ("paidAmount" !in errors && invoice.paidAmount > totals.total) {
            errors["paidAmount"] = "پرداخت‌شده نمی‌تواند از جمع کل بیشتر باشد."
        }
        return errors
    }

    /** بررسی مبلغ یک پرداخت تازه نسبت به مانده؛ خطا یا null. */
    fun validatePayment(amount: Long?, remaining: Long): String? = when {
        amount == null || amount <= 0 ->
            "مبلغ پرداخت باید عدد صحیح تومان و بزرگ‌تر از صفر باشد."
        amount > remaining -> "مبلغ پرداخت از مانده فاکتور بیشتر است."
        else -> null
    }
}
