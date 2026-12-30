package ir.ramin00542.boxmaking.feature.finance.domain.model

/** روش پرداخت خرج؛ همان مقادیر دفتر پرداخت فاکتور. */
enum class ExpensePaymentType(val value: String, val label: String) {
    CASH("cash", "نقدی"),
    TRANSFER("transfer", "کارت‌به‌کارت یا حواله"),
    CHECK("check", "چک"),
    ;

    companion object {
        fun fromValue(value: String?): ExpensePaymentType =
            entries.firstOrNull { it.value == value } ?: CASH
    }
}

/**
 * یک خرج کارگاه؛ مبلغ تومان صحیح و تاریخ‌ها میلی‌ثانیه epoch.
 * اتصال‌ها اختیاری‌اند و نام snapshot می‌ماند تا با حذف مشتری، قالب یا
 * فاکتور، خرج و گزارشش از بین نرود.
 */
data class Expense(
    val id: Long = 0,
    val title: String,
    val amount: Long,
    val categoryName: String,
    val expenseAt: Long,
    val paymentType: ExpensePaymentType = ExpensePaymentType.CASH,
    val checkNumber: String? = null,
    val checkDueAt: Long? = null,
    val customerId: Long? = null,
    val customerName: String? = null,
    val templateId: Long? = null,
    val templateName: String? = null,
    val invoiceId: Long? = null,
    val invoiceNumber: String? = null,
    val receiptPhotoPath: String? = null,
    val notes: String? = null,
    val isRecurring: Boolean = false,
    val recurringDay: Int? = null,
    val recurringSourceId: Long? = null,
    val recurringMonthKey: String? = null,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
) {
    /** خرج عمومی کارگاه است و به هیچ سفارش یا مشتری یا قالبی وصل نیست؟ */
    val isGeneral: Boolean
        get() = customerId == null && templateId == null && invoiceId == null &&
            customerName.isNullOrBlank() && templateName.isNullOrBlank() &&
            invoiceNumber.isNullOrBlank()

    /** برچسب اتصال‌ها برای کارت و جزئیات، با نام هر اتصال. */
    val linkLabel: String?
        get() = listOfNotNull(
            invoiceNumber?.let { "فاکتور: $it" },
            customerName?.takeIf { it.isNotBlank() }?.let { "مشتری: $it" },
            templateName?.takeIf { it.isNotBlank() }
                ?.let { "قالب برش: $it" },
        ).joinToString(" · ").ifBlank { null }
}

/** دسته خرج؛ آماده یا ساخته کاربر. */
data class ExpenseCategory(
    val id: Long = 0,
    val name: String,
    val isCustom: Boolean = false,
)

/** گزینه انتخاب اتصال خرج (مشتری، قالب یا فاکتور) با جستجو. */
data class FinanceLinkOption(
    val id: Long,
    val label: String,
    val subLabel: String = "",
    val snapshotName: String = label,
)

/** فاکتور از نگاه حساب کارگاه؛ فقط فیلدهای لازم گزارش سود. */
data class FinanceInvoice(
    val id: Long,
    val number: String,
    val type: String,
    val status: String,
    val issuedAt: Long,
    val dueAt: Long?,
    val customerId: Long?,
    val customerName: String?,
    val total: Long,
    val paidAmount: Long,
) {
    /**
     * فاکتور صادرشده در سود و فروش می‌آید؛ پیش‌فاکتور، پیش‌نویس و
     * لغوشده نمی‌آیند.
     */
    val isIssuedSale: Boolean
        get() = type == "invoice" &&
            status in setOf("issued", "partial", "paid")

    val remaining: Long get() = maxOf(0L, total - paidAmount)
}

/** ردیف فاکتور برای سود قالب؛ فروش قالب جمع ردیف‌های وصل به آن است. */
data class FinanceInvoiceItem(
    val invoiceId: Long,
    val templateId: Long?,
    val lineTotal: Long,
)

/** پرداخت دفتر فاکتور برای دریافتی واقعی و چک‌های پیش‌رو. */
data class FinancePayment(
    val invoiceId: Long,
    val amount: Long,
    val type: String,
    val checkNumber: String?,
    val checkDueAt: Long?,
    val paidAt: Long,
)

/** همه داده لازم گزارش حساب کارگاه در یک عکس لحظه‌ای. */
data class FinanceData(
    val expenses: List<Expense> = emptyList(),
    val categories: List<ExpenseCategory> = emptyList(),
    val invoices: List<FinanceInvoice> = emptyList(),
    val items: List<FinanceInvoiceItem> = emptyList(),
    val payments: List<FinancePayment> = emptyList(),
    val customerOptions: List<FinanceLinkOption> = emptyList(),
    val templateOptions: List<FinanceLinkOption> = emptyList(),
    val invoiceOptions: List<FinanceLinkOption> = emptyList(),
)
