package ir.ramin00542.boxmaking.feature.customers.domain.model

import ir.ramin00542.boxmaking.core.common.normalizePhone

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
 * مانده همان [customerOpenRemaining] است: فقط فاکتور صادرشده یا
 * مانده‌دار بدهی است و پیش‌فاکتور و پیش‌نویس حساب نمی‌شوند.
 */
data class CustomerListItem(
    val customer: Customer,
    val templateCount: Int,
    val openRemaining: Long = 0,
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
) {
    val remaining: Long get() = maxOf(0L, total - paidAmount)
}

/**
 * مانده حساب مشتری از خلاصه سندهایش: فقط فاکتور صادرشده یا مانده‌دار
 * بدهی است؛ پیش‌فاکتور، پیش‌نویس، لغوشده و تسویه‌شده حساب نمی‌شوند.
 */
fun customerOpenRemaining(invoices: List<CustomerInvoiceSummary>): Long =
    invoices
        .filter {
            it.typeValue == "invoice" &&
                (it.statusValue == "issued" || it.statusValue == "partial")
        }
        .sumOf { it.remaining }

/** فاکتورهای مشتری و مانده حسابش (فقط فاکتورهای صادرشده و مانده‌دار). */
data class CustomerInvoices(
    val invoices: List<CustomerInvoiceSummary>,
    val totalRemaining: Long,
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
