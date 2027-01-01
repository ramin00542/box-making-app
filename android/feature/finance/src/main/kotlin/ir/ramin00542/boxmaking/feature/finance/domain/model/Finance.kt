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

/** نام تازه دسته تیک‌دار خرج؛ هر کدام از تیغ و قالب و زینک جدا تیک می‌خورد. */
const val BLADE_CATEGORY_NAME = "تیغ و قالب و زینک"

/** نام قدیمی همان دسته؛ خرج قبلی با این نام به نام تازه برمی‌گردد. */
const val LEGACY_BLADE_CATEGORY_NAME = "تیغ و قالب‌سازی"

/** گزینه‌های تیک‌خورده دسته تیغ و قالب و زینک، به ترتیب نمایش. */
val BLADE_CATEGORY_OPTIONS: List<String> = listOf("تیغ", "قالب", "زینک")

/**
 * برچسب «سایر» فقط برای خواندن و حفظ خرج قدیمی است؛ در انتخاب‌گر
 * تازه گزینه‌ای برای انتخاب آن نیست و فقط تیغ و قالب و زینک
 * تیک می‌خورند.
 */
const val BLADE_CATEGORY_OTHER = "سایر"

/** نام قدیمی دسته به نام تازه؛ بقیه نام‌ها همان‌طور که هستند. */
fun normalizeExpenseCategoryName(name: String): String =
    if (name.trim() == LEGACY_BLADE_CATEGORY_NAME) {
        BLADE_CATEGORY_NAME
    } else {
        name.trim()
    }

/**
 * ساخت متن جزئیات دسته از تیک‌ها: تیغ و قالب و زینک به ترتیب
 * ثابت، مثل «تیغ، زینک». «سایر» قدیمی اگر از خرج قبلی آمده باشد
 * با متنش حفظ می‌شود تا ویرایش، داده قبلی را گم نکند.
 * هیچ تیکی یعنی null تا خرج بدون جزئیات ذخیره شود.
 */
fun buildBladeCategoryDetail(
    selected: Set<String>,
    otherText: String,
): String? {
    val parts = BLADE_CATEGORY_OPTIONS.filter { it in selected }
        .toMutableList()
    if (BLADE_CATEGORY_OTHER in selected) {
        val cleanOther = otherText.trim()
        parts += if (cleanOther.isBlank()) {
            BLADE_CATEGORY_OTHER
        } else {
            "$BLADE_CATEGORY_OTHER: $cleanOther"
        }
    }
    return parts.joinToString("، ").ifBlank { null }
}

/**
 * خواندن جزئیات ذخیره‌شده دسته برای فرم ویرایش؛ «سایر» و متن
 * ناشناخته قدیمی با همان متن برمی‌گردد تا در نمایش و ویرایش حفظ
 * شود، ولی گزینه تازه‌ای برای انتخاب «سایر» ساخته نمی‌شود.
 */
fun parseBladeCategoryDetail(
    detail: String?,
): Pair<Set<String>, String> {
    if (detail.isNullOrBlank()) return emptySet<String>() to ""
    val selected = mutableSetOf<String>()
    var otherText = ""
    detail.split("،", ",").map { it.trim() }
        .filter { it.isNotBlank() }
        .forEach { part ->
            when {
                part in BLADE_CATEGORY_OPTIONS -> selected += part
                part == BLADE_CATEGORY_OTHER ->
                    selected += BLADE_CATEGORY_OTHER
                part.startsWith("$BLADE_CATEGORY_OTHER:") -> {
                    selected += BLADE_CATEGORY_OTHER
                    otherText = part.removePrefix("$BLADE_CATEGORY_OTHER:")
                        .trim()
                }
                else -> {
                    selected += BLADE_CATEGORY_OTHER
                    otherText = if (otherText.isBlank()) {
                        part
                    } else {
                        "$otherText، $part"
                    }
                }
            }
        }
    return selected to otherText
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
    /** جزئیات تیک‌خورده دسته تیغ و قالب و زینک؛ بقیه دسته‌ها null. */
    val categoryDetail: String? = null,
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

    /**
     * برچسب دسته برای کارت و جزئیات و فیلتر: نام دسته با جزئیات
     * تیک‌خورده‌اش، مثل «تیغ و قالب و زینک · تیغ، زینک». گروه‌بندی
     * سهم دسته‌ها با خود [categoryName] است، نه این برچسب.
     */
    val categoryLabel: String
        get() = if (categoryDetail.isNullOrBlank()) {
            categoryName
        } else {
            "$categoryName · $categoryDetail"
        }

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
    /** مالیات بر ارزش افزوده سند؛ در جمع و مانده هست، در سود نیست. */
    val vatAmount: Long = 0,
    /** هزینه اضافی سند؛ در جمع و مانده هست، در سود نیست. */
    val extraFee: Long = 0,
) {
    /**
     * فروش جعبه سند: جمع کل منهای مالیات و هزینه اضافی. سود فقط از
     * همین فروش و قیمت خرید و خرج وصل‌شده حساب می‌شود؛ مالیات و
     * هزینه اضافی عبوری‌اند و در سود نمی‌آیند، ولی در جمع فاکتور و
     * مانده مشتری می‌مانند.
     */
    val boxSales: Long
        get() = FinanceCalculator.saturatingSubtract(
            FinanceCalculator.saturatingSubtract(total, vatAmount),
            extraFee,
        )
    /**
     * فاکتور صادرشده در سود و فروش می‌آید؛ پیش‌فاکتور، پیش‌نویس و
     * لغوشده نمی‌آیند.
     */
    val isIssuedSale: Boolean
        get() = type == "invoice" &&
            status in setOf("issued", "partial", "paid")

    val remaining: Long get() = maxOf(0L, total - paidAmount)

    /** اضافه‌پرداخت سند؛ روی فاکتور صادرشده بستانکاری مشتری می‌سازد. */
    val overpaidAmount: Long get() = maxOf(0L, paidAmount - total)
}

/**
 * ردیف فاکتور برای سود قالب و سود خرید؛ فروش قالب جمع ردیف‌های وصل
 * به آن است. [netUnitPrice] قیمت واحد پس از تخفیف واحد و
 * [purchaseUnitPrice] قیمت خرید داخلی است؛ null یعنی ثبت نشده و در
 * خروجی مشتری نمی‌آید.
 */
data class FinanceInvoiceItem(
    val invoiceId: Long,
    val templateId: Long?,
    val lineTotal: Long,
    val quantity: Int = 0,
    val netUnitPrice: Long = 0,
    val purchaseUnitPrice: Long? = null,
) {
    val hasPurchaseUnitPrice: Boolean get() = purchaseUnitPrice != null

    /** سود هر واحد: قیمت پس از تخفیف منهای قیمت خرید؛ بدون خرید null. */
    val unitProfit: Long?
        get() = purchaseUnitPrice?.let { purchase ->
            FinanceCalculator.saturatingSubtract(netUnitPrice, purchase)
        }

    /** سود کل ردیف با اشباع سرریز؛ بدون قیمت خرید null. */
    val lineProfit: Long?
        get() = purchaseLineCost?.let { cost ->
            // سود کل ردیف از جمع ذخیره‌شده ردیف می‌آید تا گردکردن
            // تخفیف درصدی روی جمع ردیف و فاکتور قدیمی دقیق بماند.
            FinanceCalculator.saturatingSubtract(lineTotal, cost)
        }

    /** هزینه خرید کل ردیف با اشباع سرریز؛ بدون قیمت خرید null. */
    val purchaseLineCost: Long?
        get() = purchaseUnitPrice?.let { purchase ->
            FinanceCalculator.saturatingMultiply(purchase, quantity)
        }
}

/**
 * پرداخت دفتر فاکتور برای دریافتی واقعی و چک‌های پیش‌رو. نوع
 * `credit` اعمال بستانکاری است: در تسویه فاکتور شمرده می‌شود ولی
 * دریافتی واقعی و گزارش نقدی نیست.
 */
data class FinancePayment(
    val invoiceId: Long,
    val amount: Long,
    val type: String,
    val checkNumber: String?,
    val checkDueAt: Long?,
    val paidAt: Long,
) {
    val isCredit: Boolean get() = type == "credit"

    /** دریافت واقعی پول است؟ بستانکاری پول تازه‌ای وارد نمی‌کند. */
    val countsAsReceived: Boolean get() = !isCredit
}

/** همه داده لازم گزارش حساب کارگاه در یک عکس لحظه‌ای. */
data class FinanceData(
    val expenses: List<Expense> = emptyList(),
    val categories: List<ExpenseCategory> = emptyList(),
    val invoices: List<FinanceInvoice> = emptyList(),
    val items: List<FinanceInvoiceItem> = emptyList(),
    val payments: List<FinancePayment> = emptyList(),
    /**
     * برگشت‌های از فروش؛ جدول sales_returns. مدل [SalesReturn]
     * همان مدل بخش کارگاه است و مبلغش amountToman و تاریخ
     * برگشتش returnedAt است؛ برگشت هر دوره از فروش و سود خالص
     * همان دوره کم می‌شود، نه دوره صدور فاکتور اصلی.
     */
    val returns: List<SalesReturn> = emptyList(),
    val customerOptions: List<FinanceLinkOption> = emptyList(),
    val templateOptions: List<FinanceLinkOption> = emptyList(),
    val invoiceOptions: List<FinanceLinkOption> = emptyList(),
)
