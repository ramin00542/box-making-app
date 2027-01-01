package ir.ramin00542.boxmaking.feature.customers.domain.model

import ir.ramin00542.boxmaking.core.common.normalizePhone
import java.math.BigInteger

/** مدل دامنه مشتری؛ همان فیلدهای نسخه وب. */
data class Customer(
    val id: Long = 0,
    val name: String,
    val brand: String? = null,
    val mobile: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val notes: String? = null,
    val isSample: Boolean = false,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
) {
    /** نام نمایشی: «نام · برند» اگر برند داشته باشد. */
    val displayName: String
        get() = if (brand.isNullOrBlank()) name else "$name · $brand"
}

/**
 * مشتری در فهرست، با شمار قالب‌ها و مانده حسابش برای کارت.
 * [balance] مانده مشتری است: جمع فاکتورهای صادرشده منهای
 * پرداخت‌های غیربستانکاری؛ منفی یعنی مشتری بستانکار است.
 * [openRemaining] نام قدیمی همان مانده برای سازگاری نمایش است و
 * [availableCredit] بستانکاری قابل اعمال اوست.
 */
data class CustomerListItem(
    val customer: Customer,
    val templateCount: Int,
    val openRemaining: Long = 0,
    val balance: Long = openRemaining,
    val availableCredit: Long = 0,
)

/** خلاصه قالب مشتری برای صفحه جزئیات او. */
data class CustomerTemplateSummary(
    val id: Long,
    val code: String,
    val name: String,
    val boxType: String,
    val statusValue: String,
    val dimensionsText: String?,
    val storageLocation: String?,
)

/** خلاصه فاکتور مشتری برای صفحه جزئیات او. */
data class CustomerInvoiceSummary(
    val id: Long,
    val number: String,
    val typeValue: String,
    val statusValue: String,
    val issuedAt: Long,
    val total: Long,
    val paidAmount: Long,
    val itemCount: Int,
    /** جمع پرداخت‌های بستانکاری اعمال‌شده روی همین سند. */
    val creditAppliedAmount: Long = 0,
) {
    val remaining: Long get() = maxOf(0L, saturatingCustomerSubtract(total, paidAmount))

    /** اضافه‌پرداخت همین سند؛ حداقل صفر. */
    val overpaidAmount: Long get() = maxOf(0L, saturatingCustomerSubtract(paidAmount, total))

    /** پرداخت واقعی غیربستانکاری همین سند. */
    val nonCreditPaidAmount: Long
        get() = saturatingCustomerSubtract(paidAmount, creditAppliedAmount)
}

private fun saturatingCustomerSum(values: Iterable<Long>): Long {
    var total = BigInteger.ZERO
    for (value in values) total += BigInteger.valueOf(value)
    return total.coerceIn(
        BigInteger.valueOf(Long.MIN_VALUE),
        BigInteger.valueOf(Long.MAX_VALUE),
    ).toLong()
}

private fun saturatingCustomerSubtract(a: Long, b: Long): Long =
    (BigInteger.valueOf(a) - BigInteger.valueOf(b)).coerceIn(
        BigInteger.valueOf(Long.MIN_VALUE),
        BigInteger.valueOf(Long.MAX_VALUE),
    ).toLong()

private fun List<CustomerInvoiceSummary>.issuedInvoices():
    List<CustomerInvoiceSummary> = filter {
        it.typeValue == "invoice" &&
            it.statusValue in setOf("issued", "partial", "paid")
    }

/**
 * مانده باز بدهی مشتری از خلاصه سندهایش: فقط مانده فاکتور صادرشده
 * یا مانده‌دار؛ پیش‌فاکتور، پیش‌نویس و لغوشده حساب نمی‌شوند. این
 * عدد ناخالص است و بستانکاری از آن کم نشده؛ مانده خالص حساب
 * [customerBalance] است.
 */
fun customerOpenRemaining(invoices: List<CustomerInvoiceSummary>): Long =
    saturatingCustomerSum(
        invoices
            .filter {
                it.typeValue == "invoice" &&
                    (it.statusValue == "issued" || it.statusValue == "partial")
            }
            .map { it.remaining },
    )

/**
 * مانده مشتری: جمع فاکتورهای صادرشده منهای پرداخت‌های
 * غیربستانکاری همان‌ها. منفی یعنی مشتری بستانکار است. پرداخت
 * بستانکاری پول تازه نیست و در این تفریق نمی‌آید؛ اثرش در مانده
 * فاکتوری که رویش اعمال شده هست.
 */
fun customerBalance(invoices: List<CustomerInvoiceSummary>): Long {
    val issued = invoices.issuedInvoices()
    val issuedTotal = saturatingCustomerSum(issued.map { it.total })
    val nonCreditPaid = saturatingCustomerSum(
        issued.map { it.nonCreditPaidAmount },
    )
    return saturatingCustomerSubtract(issuedTotal, nonCreditPaid)
}

/**
 * بستانکاری قابل اعمال مشتری: جمع اضافه‌پرداخت فاکتورهای
 * صادرشده‌اش منهای بستانکاری اعمال‌شده روی سندهایش، حداقل صفر.
 * کاملاً مشتق‌شده است؛ حذف یا ویرایش فاکتور و پرداخت آن را از نو
 * می‌سازد و عدد کهنه‌ای ذخیره نشده است.
 */
fun customerAvailableCredit(invoices: List<CustomerInvoiceSummary>): Long {
    val issued = invoices.issuedInvoices()
    val overpaid = saturatingCustomerSum(issued.map { it.overpaidAmount })
    val applied = saturatingCustomerSum(issued.map { it.creditAppliedAmount })
    return maxOf(0L, saturatingCustomerSubtract(overpaid, applied))
}

/**
 * فاکتورهای مشتری و مانده حسابش. [totalRemaining] نام قدیمی همان
 * [balance] است؛ منفی یعنی بستانکاری و [availableCredit] بخش قابل
 * اعمال آن روی فاکتور تازه است.
 */
data class CustomerInvoices(
    val invoices: List<CustomerInvoiceSummary>,
    val totalRemaining: Long,
    val balance: Long = totalRemaining,
    val availableCredit: Long = 0,
)

/**
 * اعتبارسنجی مشتری؛ همان قواعد نسخه وب با پیام فارسی کنار هر فیلد.
 * شماره‌ها قبل از بررسی نرمال می‌شوند تا رقم فارسی و ‎+98‎ پذیرفته شود.
 */
object CustomerValidator {

    private val mobilePattern = Regex("^09\\d{9}$")
    private val phonePattern = Regex("^0\\d{7,10}$")

    /** نسخه تمیزشده مشتری برای ذخیره: فاصله‌ها بریده و شماره‌ها نرمال. */
    fun cleaned(customer: Customer): Customer = customer.copy(
        name = customer.name.trim(),
        brand = customer.brand?.trim()?.ifBlank { null },
        mobile = customer.mobile?.trim()?.ifBlank { null }?.let { normalizePhone(it) },
        phone = customer.phone?.trim()?.ifBlank { null }?.let { normalizePhone(it) },
        address = customer.address?.trim()?.ifBlank { null },
        notes = customer.notes?.trim()?.ifBlank { null },
    )

    fun validate(customer: Customer): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        when {
            customer.name.isBlank() -> errors["name"] = "نام مشتری را وارد کن."
            customer.name.length > 120 -> errors["name"] = "نام مشتری خیلی بلند است."
        }
        if (customer.mobile != null && !mobilePattern.matches(customer.mobile)) {
            errors["mobile"] = "موبایل باید ۱۱ رقم و با ۰۹ شروع شود."
        }
        if (customer.phone != null && !phonePattern.matches(customer.phone)) {
            errors["phone"] = "تلفن ثابت را با کد شهر وارد کن؛ فقط رقم."
        }
        return errors
    }
}

private val CUSTOMER_WHITESPACE_REGEX = Regex("\\s+")

/**
 * نرمال‌سازی متن مشتری برای جستجو و تشخیص تکراری: «ي/ك» عربی با
 * «ی/ک» فارسی یکی می‌شود، رقم فارسی و عربی لاتین می‌شود و فاصله و
 * نیم‌فاصله تفاوتی ندارند. داده ذخیره‌شده دست نمی‌خورد.
 */
fun normalizeCustomerText(raw: String): String {
    val persianDigits = "۰۱۲۳۴۵۶۷۸۹"
    val arabicDigits = "٠١٢٣٤٥٦٧٨٩"
    val builder = StringBuilder(raw.length)
    for (ch in raw.trim().lowercase(java.util.Locale.ROOT)) {
        when {
            ch in persianDigits -> builder.append(persianDigits.indexOf(ch))
            ch in arabicDigits -> builder.append(arabicDigits.indexOf(ch))
            ch == 'ي' || ch == 'ى' || ch == 'ئ' -> builder.append('ی')
            ch == 'ك' -> builder.append('ک')
            ch == 'ة' -> builder.append('ه')
            ch == 'ؤ' -> builder.append('و')
            ch == 'إ' || ch == 'أ' || ch == 'آ' || ch == 'ٱ' ->
                builder.append('ا')
            ch == '\u200C' || ch.isWhitespace() -> builder.append(' ')
            ch == 'ـ' || ch in '\u064B'..'\u0652' || ch == '\u0670' -> Unit
            else -> builder.append(ch)
        }
    }
    return builder.toString().replace(CUSTOMER_WHITESPACE_REGEX, " ").trim()
}

/** تطبیق جستجوی مشتری روی نام، برند، نشانی و شماره‌ها با نرمال‌سازی فارسی. */
fun customerMatchesSearch(customer: Customer, query: String): Boolean {
    val normalizedQuery = normalizeCustomerText(query)
    if (normalizedQuery.isBlank()) return true
    val fields = listOfNotNull(
        customer.name,
        customer.brand,
        customer.address,
        customer.mobile?.let { normalizePhone(it) },
        customer.phone?.let { normalizePhone(it) },
        customer.notes,
    ).map { normalizeCustomerText(it) }
    // شماره با +98 یا رقم فارسی هم همان موبایل ذخیره‌شده را پیدا می‌کند.
    val queryDigits = normalizePhone(query).filter { it.isDigit() }
    val isPhoneQuery = query.any { it.isDigit() } && query.none { it.isLetter() }
    if (isPhoneQuery && queryDigits.length >= 3) {
        return fields.any { queryDigits in it }
    }
    if (isPhoneQuery) {
        // جستجوی ۱ یا ۲ رقمی روی فیلدهای متنی کار می‌کند، نه شماره‌ها.
        val textFields = listOfNotNull(
            customer.name, customer.brand, customer.address, customer.notes,
        ).map { normalizeCustomerText(it) }
        return textFields.any { queryDigits in it }
    }
    return normalizedQuery.split(' ').all { token ->
        fields.any { field -> token in field }
    }
}

/**
 * مشتری‌های مشابه موجود برای هشدار پیش از ذخیره: موبایل نرمال‌شده
 * یکسان، یا نام و برند نرمال‌شده هر دو یکسان. هم‌نام با برند دیگر
 * شعبه جدا حساب می‌شود و هشدار نمی‌گیرد. مشتری نمونه و خود رکورد
 * در حال ویرایش تکراری حساب نمی‌شوند.
 */
fun findDuplicateCustomers(
    candidate: Customer,
    existing: List<Customer>,
): List<Customer> {
    val cleaned = CustomerValidator.cleaned(candidate)
    val candidateName = normalizeCustomerText(cleaned.name)
    val candidateBrand = normalizeCustomerText(cleaned.brand.orEmpty())
    val candidateMobile = cleaned.mobile?.let { normalizePhone(it) }
        ?.takeIf { it.isNotBlank() }
    return existing.filter { other ->
        if (other.id == cleaned.id || other.isSample) {
            false
        } else {
            val sameMobile = candidateMobile != null &&
                other.mobile?.let { normalizePhone(it) } == candidateMobile
            val sameNameAndBrand =
                normalizeCustomerText(other.name) == candidateName &&
                    normalizeCustomerText(other.brand.orEmpty()) ==
                    candidateBrand
            sameMobile || sameNameAndBrand
        }
    }
}
