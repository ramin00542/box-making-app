package ir.ramin00542.boxmaking.feature.invoices.domain.model

import ir.ramin00542.boxmaking.core.common.initialInvoiceCounter
import ir.ramin00542.boxmaking.core.common.nextInvoiceNumberFromCounter
import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import java.math.BigInteger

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

/**
 * نوع پرداخت ثبت‌شده در دفتر پرداخت سند. [ADJUSTMENT] پرداخت تازه‌ای
 * نیست که کاربر انتخاب کند؛ ردیف تطبیق دفتر است: پرداخت اولیه یا
 * قدیمیِ بدون ردیف دفتر و اصلاح «پرداخت‌شده تا حالا» در فرم با همین
 * نوع در دفتر می‌نشیند تا جمع دفتر همیشه با پرداخت‌شده سند یکی باشد
 * و هیچ پرداختی بیرون دفتر نماند. مبلغ ردیف تعدیل می‌تواند منفی
 * باشد (کم‌کردن پرداخت‌شده) و در دریافتی دوره همان‌طور کم می‌شود.
 *
 * [CREDIT] اعمال بستانکاری مشتری روی یک فاکتور است، نه دریافت تازه
 * پول: در تسویه همان فاکتور شمرده می‌شود، ولی در دریافتی واقعی و
 * گزارش نقدی شمرده نمی‌شود. پرداخت عادی بیشتر از مانده مجاز است و
 * اضافه‌اش بستانکاری مشتق‌شده مشتری می‌شود؛ اعمال آن فقط با
 * `applyCustomerCredit` و تأیید کاربر در رابط انجام می‌شود.
 */
enum class PaymentType(val value: String, val label: String) {
    CASH("cash", "نقدی"),
    TRANSFER("transfer", "کارت‌به‌کارت یا حواله"),
    CHECK("check", "چک"),
    CREDIT("credit", "بستانکاری"),
    ADJUSTMENT("adjustment", "تعدیل پرداخت"),
    ;

    /** دریافت واقعی پول است؟ بستانکاری پول تازه‌ای وارد کارگاه نمی‌کند. */
    val countsAsReceived: Boolean get() = this != CREDIT

    companion object {
        fun fromValue(value: String?): PaymentType? =
            entries.firstOrNull { it.value == value }

        /**
         * نوع‌هایی که کاربر هنگام ثبت پرداخت عادی تازه انتخاب می‌کند.
         * بستانکاری در این فهرست نیست؛ فقط با اعمال بستانکاری ثبت می‌شود.
         */
        val selectable: List<PaymentType> = listOf(CASH, TRANSFER, CHECK)
    }
}

/** وضعیت ارسال سفارش سند. */
enum class DeliveryStatus(val value: String, val label: String) {
    NOT_SENT("not_sent", "ارسال نشده"),
    SENT("sent", "ارسال شده"),
    ;

    companion object {
        fun fromValue(value: String?): DeliveryStatus =
            entries.firstOrNull { it.value == value } ?: NOT_SENT
    }
}

/**
 * وضعیت تحویل سند به مشتری، جدا از وضعیت ارسال سفارش
 * ([DeliveryStatus]): سند یا هنوز تحویل نشده، یا ارسال شده، یا حضوری
 * تحویل داده شده است. مقدار ذخیره‌شده در دیتابیس [value] است.
 */
enum class HandoverStatus(val value: String, val label: String) {
    NOT_SENT("not_sent", "ارسال نشده"),
    SENT("sent", "ارسال شده"),
    IN_PERSON("in_person", "حضوری"),
    ;

    companion object {
        fun fromValue(value: String?): HandoverStatus =
            entries.firstOrNull { it.value == value } ?: NOT_SENT
    }
}

/** حالت تخفیف واحد هر ردیف: مبلغ ثابت یا درصد از فی. */
enum class UnitDiscountMode(val value: String, val label: String) {
    AMOUNT("amount", "مبلغ"),
    PERCENT("percent", "درصد"),
    ;

    companion object {
        fun fromValue(value: String?): UnitDiscountMode =
            entries.firstOrNull { it.value == value } ?: AMOUNT
    }
}

/** واحدهای اندازه‌گیری آماده ردیف فاکتور؛ متن سفارشی هم مجاز است. */
val INVOICE_ITEM_UNITS: List<String> = listOf(
    "عدد", "کارتن", "بسته", "برگ", "رول", "ست", "کیلوگرم",
)

/** جمع اشباع‌شده مبلغ‌ها؛ سرریز Long علامت مبلغ را برعکس نمی‌کند. */
internal fun saturatingMoneySum(values: Iterable<Long>): Long {
    var total = BigInteger.ZERO
    for (value in values) total += BigInteger.valueOf(value)
    return total.coerceIn(
        BigInteger.valueOf(Long.MIN_VALUE),
        BigInteger.valueOf(Long.MAX_VALUE),
    ).toLong()
}

/** تفریق اشباع‌شده مبلغ‌ها. */
internal fun saturatingMoneySubtract(a: Long, b: Long): Long =
    (BigInteger.valueOf(a) - BigInteger.valueOf(b)).coerceIn(
        BigInteger.valueOf(Long.MIN_VALUE),
        BigInteger.valueOf(Long.MAX_VALUE),
    ).toLong()

/** ضرب اشباع‌شده مبلغ در تعداد. */
internal fun saturatingMoneyMultiply(amount: Long, quantity: Int): Long =
    (BigInteger.valueOf(amount) * BigInteger.valueOf(quantity.toLong()))
        .coerceIn(
            BigInteger.valueOf(Long.MIN_VALUE),
            BigInteger.valueOf(Long.MAX_VALUE),
        ).toLong()

/**
 * ردیف کالا یا خدمت فاکتور با اتصال اختیاری به قالب برش.
 *
 * تخفیف واحد: در حالت مبلغ، [unitDiscountValue] تومان از فی کم
 * می‌شود. در حالت درصد، واحد یک‌صدم درصد است (۱۰ درصد یعنی 1000)
 * و گردکردن روی جمع ردیف است، نه روی قیمت واحد: اول تعداد × فی،
 * بعد درصد همان جمع با گرد کردن نیم به بالا کم می‌شود. فرمول ردیف:
 * (تعداد × فی) − تخفیف ردیف.
 *
 * [storedLineTotal] جمع ذخیره‌شده ردیف فاکتور موجود است؛ فاکتور
 * قبلی با قانون تازه بی‌صدا عوض نمی‌شود و جمع ذخیره‌شده‌اش در
 * جزئیات و خروجی می‌ماند. سند تازه و ویرایش‌شده از فرم بدون آن
 * ساخته می‌شود و با قانون تازه حساب و ذخیره می‌شود.
 */
data class InvoiceItem(
    val id: Long = 0,
    val templateId: Long? = null,
    val templateCode: String? = null,
    val description: String,
    val quantity: Int,
    val unitPrice: Long,
    val unit: String = "عدد",
    val unitDiscountMode: UnitDiscountMode = UnitDiscountMode.AMOUNT,
    val unitDiscountValue: Long = 0,
    /**
     * قیمت خرید هر واحد به تومان برای سود داخلی کارگاه؛ null یعنی
     * ثبت نشده و نباید در خروجی مشتری دیده شود. صفر یعنی خرید رایگان
     * یا هزینه خرید صفرِ ثبت‌شده، نه «نامشخص».
     */
    val purchaseUnitPrice: Long? = null,
    /** جمع ذخیره‌شده ردیف موجود؛ null یعنی محاسبه تازه. */
    val storedLineTotal: Long? = null,
) {
    /** جمع ردیف پیش از تخفیف: تعداد × فی، با اشباع سرریز. */
    val grossLineTotal: Long
        get() = saturatingMoneyMultiply(
            unitPrice.coerceAtLeast(0),
            quantity.coerceAtLeast(0),
        )

    /**
     * تخفیف کل ردیف به تومان. حالت مبلغ: تخفیف واحد × تعداد.
     * حالت درصد: درصد جمع ردیف با گرد کردن نیم به بالا روی همان
     * جمع، نه روی فی. ردیف ذخیره‌شده تخفیفش از جمع ذخیره‌شده
     * درمی‌آید تا خروجی فاکتور قبلی با جمعش بخواند.
     */
    val lineDiscountAmount: Long
        get() {
            storedLineTotal?.let { stored ->
                return maxOf(
                    0L,
                    saturatingMoneySubtract(grossLineTotal, stored),
                )
            }
            return when (unitDiscountMode) {
                UnitDiscountMode.AMOUNT -> saturatingMoneyMultiply(
                    unitDiscountValue.coerceIn(
                        0,
                        unitPrice.coerceAtLeast(0),
                    ),
                    quantity.coerceAtLeast(0),
                )
                UnitDiscountMode.PERCENT -> {
                    val basisPoints =
                        unitDiscountValue.coerceIn(0, 10_000)
                    if (grossLineTotal <= 0 || basisPoints == 0L) {
                        0
                    } else {
                        ((BigInteger.valueOf(grossLineTotal) *
                            BigInteger.valueOf(basisPoints) +
                            BigInteger.valueOf(5_000)) /
                            BigInteger.valueOf(10_000))
                            .coerceAtMost(
                                BigInteger.valueOf(Long.MAX_VALUE),
                            )
                            .toLong()
                    }
                }
            }
        }

    /**
     * تخفیف هر واحد به تومان برای نمایش؛ در حالت درصد از تخفیف
     * ردیف تقسیم بر تعداد گرد می‌شود و مبنای جمع ردیف نیست.
     */
    val unitDiscountAmount: Long
        get() = when (unitDiscountMode) {
            UnitDiscountMode.AMOUNT ->
                unitDiscountValue.coerceIn(0, unitPrice.coerceAtLeast(0))
            UnitDiscountMode.PERCENT ->
                if (quantity > 0) {
                    (lineDiscountAmount + quantity / 2) / quantity
                } else {
                    0
                }
        }

    /** فی پس از تخفیف واحد برای نمایش؛ منفی نمی‌شود. */
    val netUnitPrice: Long get() = maxOf(0L, unitPrice - unitDiscountAmount)

    /** جمع ردیف: ذخیره‌شده قبلی، وگرنه جمع منهای تخفیف ردیف. */
    val lineTotal: Long
        get() = storedLineTotal ?: maxOf(
            0L,
            saturatingMoneySubtract(grossLineTotal, lineDiscountAmount),
        )

    /** قیمت خرید این ردیف ثبت شده است؟ */
    val hasPurchaseUnitPrice: Boolean get() = purchaseUnitPrice != null

    /**
     * سود هر واحد به تومان برای نمایش: فی پس از تخفیف منهای قیمت
     * خرید. قیمت خرید ثبت‌نشده null می‌دهد و سود منفی همان منفی
     * می‌ماند؛ سود دقیق کل ردیف [lineProfit] است.
     */
    val unitProfit: Long?
        get() = purchaseUnitPrice?.let {
            saturatingMoneySubtract(netUnitPrice, it)
        }

    /** سود کل ردیف: جمع ردیف منهای هزینه خرید کل؛ بدون خرید null. */
    val lineProfit: Long?
        get() = purchaseLineCost?.let { cost ->
            saturatingMoneySubtract(lineTotal, cost)
        }

    /** هزینه خرید کل ردیف: قیمت خرید واحد × تعداد، با اشباع سرریز. */
    val purchaseLineCost: Long?
        get() = purchaseUnitPrice?.let {
            saturatingMoneyMultiply(it, quantity)
        }
}

/**
 * یک هزینه اضافی فاکتور، مثل بسته‌بندی یا ارسال؛ مبلغ تومان صحیح.
 * چند هزینه اضافی می‌تواند روی یک سند باشد و ترتیب نمایششان
 * [sortOrder] است. فیلدهای قدیمی `extraFee` و `extraFeeLabel` روی
 * [Invoice] برای سازگاری می‌مانند، ولی وقتی این فهرست خالی نیست
 * محاسبه جمع فقط از همین ردیف‌هاست.
 */
data class InvoiceExtraCharge(
    val id: Long = 0,
    val title: String,
    val amount: Long,
    val sortOrder: Int = 0,
)

/**
 * جمع هزینه‌های اضافی مؤثر سند: اگر فهرست تازه خالی نیست جمع همان
 * ردیف‌ها (با اشباع سرریز)، وگرنه [legacyExtraFee] قدیمی. این قاعده
 * تنها جای تصمیم بین قالب تازه و قدیمی است تا جمع کل و ذخیره و
 * نمایش از هم جدا نشوند.
 */
fun extraChargesTotal(
    extraCharges: List<InvoiceExtraCharge>,
    legacyExtraFee: Long = 0,
): Long = if (extraCharges.isEmpty()) {
    legacyExtraFee
} else {
    saturatingMoneySum(extraCharges.map { it.amount })
}

/**
 * خلاصه سود خرید ردیف‌های یک فاکتور برای نمایش داخلی. سود و هزینه
 * شناخته‌شده فقط ردیف‌های دارای قیمت خرید را می‌شمارد؛ [isComplete]
 * یعنی همه ردیف‌ها قیمت خرید دارند و عدد، سود واقعی همه ردیف‌هاست.
 * وقتی هیچ ردیفی قیمت خرید ندارد [knownItemProfit] null است تا با
 * سود صفرِ واقعی اشتباه نشود.
 */
data class InvoicePurchaseProfitSummary(
    val knownPurchaseCost: Long = 0,
    val knownItemProfit: Long? = null,
    val pricedItemCount: Int = 0,
    val itemCount: Int = 0,
) {
    val hasAnyPurchasePrice: Boolean get() = pricedItemCount > 0
    val isComplete: Boolean get() = itemCount > 0 && pricedItemCount == itemCount
    val isPartial: Boolean get() = hasAnyPurchasePrice && !isComplete
}

/**
 * یک پرداخت ثبت‌شده برای سند؛ دفتر پرداخت کامل. برای چک شماره و سررسید
 * هم نگه داشته می‌شود. مبلغ تومان صحیح و تاریخ‌ها میلی‌ثانیه epoch هستند.
 */
data class InvoicePayment(
    val id: Long = 0,
    val invoiceId: Long = 0,
    val amount: Long,
    val type: PaymentType = PaymentType.CASH,
    val checkNumber: String? = null,
    val checkDueAt: Long? = null,
    val paidAt: Long = 0,
    val createdAt: Long = 0,
)

/**
 * مدل دامنه فاکتور و پیش‌فاکتور؛ همان فیلدها و رفتار نسخه وب.
 * مبلغ‌ها تومان صحیح و تاریخ‌ها میلی‌ثانیه epoch هستند.
 *
 * درصد اضافه با [surchargeBasisPoints] نگه داشته می‌شود: واحد یک‌صدم درصد
 * است تا درصد اعشاری دقیق بماند؛ ۷٫۵ درصد یعنی 750. مبلغش
 * [surchargeAmount] از جمع ردیف‌ها حساب می‌شود.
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
    /** درصد اضافه بر حسب یک‌صدم درصد؛ ۷٫۵ درصد یعنی 750. */
    val surchargeBasisPoints: Int = 0,
    /** مبلغ درصد اضافه به تومان صحیح. */
    val surchargeAmount: Long = 0,
    val deliveryStatus: DeliveryStatus = DeliveryStatus.NOT_SENT,
    /** وضعیت تحویل سند به مشتری؛ پیش‌فرض هنوز تحویل نشده است. */
    val handoverStatus: HandoverStatus = HandoverStatus.NOT_SENT,
    /** مسیر عکس رسید؛ null یعنی عکس ندارد. */
    val receiptPhotoPath: String? = null,
    /** زمان تأیید صدور؛ برای پیش‌فاکتور و پیش‌نویس null است. */
    val issuedConfirmedAt: Long? = null,
    /** دفتر پرداخت سند؛ در فهرست خالی است و در جزئیات پر می‌شود. */
    val payments: List<InvoicePayment> = emptyList(),
    /** آخرین پرداخت برای نمایش سریع، حتی وقتی دفتر پرداخت خوانده نشده. */
    val lastPaymentType: PaymentType? = null,
    val lastPaymentAmount: Long? = null,
    val lastPaymentAt: Long? = null,
    val lastPaymentCheckNumber: String? = null,
    val lastPaymentCheckDueAt: Long? = null,
    /** هزینه اضافی جدا (مثل بسته‌بندی یا ارسال) به تومان صحیح. */
    val extraFee: Long = 0,
    /** عنوان هزینه اضافی؛ خالی یعنی همان «هزینه اضافی». */
    val extraFeeLabel: String? = null,
    /** مالیات بر ارزش افزوده روشن است؟ پیش‌فرض خاموش. */
    val vatEnabled: Boolean = false,
    /** درصد مالیات بر حسب یک‌صدم درصد؛ ۱۰ درصد یعنی 1000. */
    val vatBasisPoints: Int = DEFAULT_VAT_BASIS_POINTS,
    /** مبلغ مالیات به تومان صحیح؛ از مبنای پس از تخفیف و هزینه اضافی. */
    val vatAmount: Long = 0,
    /** توضیحات چاپی سند؛ در پیش‌نمایش و چاپ دیده می‌شود. */
    val printNotes: String? = null,
    /**
     * هزینه‌های اضافی چندگانه سند. خالی یعنی سند قدیمی یا بدون هزینه
     * اضافی تازه و در آن حالت [extraFee] قدیمی مبنای محاسبه است.
     * Repository هنگام خواندن این فهرست را پر و [extraFee] را جمع
     * همین فهرست می‌کند.
     */
    val extraCharges: List<InvoiceExtraCharge> = emptyList(),
    /** پوشه فاکتور؛ null یعنی بدون پوشه. */
    val folderId: Long? = null,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
) {
    val remaining: Long get() = maxOf(0L, saturatingMoneySubtract(total, paidAmount))

    /**
     * اضافه‌پرداخت همین سند: پرداخت‌شده منهای جمع کل، حداقل صفر.
     * روی فاکتور صادرشده مشتری‌دار همین اضافه، بستانکاری مشتق‌شده
     * مشتری را می‌سازد؛ پرداخت بستانکاریِ اعمال‌شده روی سندهای دیگر
     * از آن کم می‌شود (نگاه کنید به [customerCreditSummary]).
     */
    val overpaidAmount: Long
        get() = maxOf(0L, saturatingMoneySubtract(paidAmount, total))

    val isOverpaid: Boolean get() = overpaidAmount > 0L

    /** هزینه اضافی مؤثر: جمع [extraCharges] اگر خالی نیست، وگرنه [extraFee]. */
    val effectiveExtraFee: Long get() = extraChargesTotal(extraCharges, extraFee)

    /** سود خرید ردیف‌ها؛ فقط داخلی است و در خروجی مشتری نمی‌آید. */
    val purchaseProfitSummary: InvoicePurchaseProfitSummary
        get() {
            val priced = items.filter { it.hasPurchaseUnitPrice }
            return InvoicePurchaseProfitSummary(
                knownPurchaseCost = saturatingMoneySum(
                    priced.mapNotNull { it.purchaseLineCost },
                ),
                knownItemProfit = if (priced.isEmpty()) {
                    null
                } else {
                    saturatingMoneySum(priced.mapNotNull { it.lineProfit })
                },
                pricedItemCount = priced.size,
                itemCount = items.size,
            )
        }

    /** درصد اضافه به صورت عدد درصدی، مثل 7.5 برای نمایش در فرم. */
    val surchargePercent: Double get() = surchargeBasisPoints / 100.0

    /** درصد مالیات به صورت عدد درصدی، مثل 10.0 برای نمایش در فرم. */
    val vatPercent: Double get() = vatBasisPoints / 100.0

    /** آخرین پرداخت از دفتر پرداخت؛ اگر دفتر خوانده نشده باشد null است. */
    val lastPayment: InvoicePayment?
        get() = payments.maxWithOrNull(
            compareBy<InvoicePayment> { it.paidAt }.thenBy { it.id },
        )

    /** نام نمایشی مشتری: ثبت‌شده، وگرنه متن آزاد. */
    val displayCustomer: String
        get() = customerLabel ?: customerName ?: "بدون مشتری"

    /** سررسید گذشته و هنوز مانده دارد؟ در خود روز سررسید گذشته نیست. */
    fun isOverdue(now: Long): Boolean =
        dueAt != null && remaining > 0 &&
            (status == InvoiceStatus.ISSUED || status == InvoiceStatus.PARTIAL) &&
            ir.ramin00542.boxmaking.core.common.isMillisDayBefore(dueAt, now)
}

/**
 * حساب بستانکاری و مانده یک مشتری، کاملاً مشتق‌شده از فاکتورهای
 * صادرشده و دفتر پرداختشان؛ هیچ مانده ذخیره‌شده‌ای نیست تا حذف یا
 * ویرایش فاکتور و پرداخت، عدد کهنه جا نگذارد.
 *
 * - [overpaidAmount] جمع اضافه‌پرداخت فاکتورهای صادرشده مشتری است.
 * - [creditAppliedAmount] جمع پرداخت‌های نوع بستانکاری همان مشتری است.
 * - [availableCredit] بستانکاری قابل اعمال است: اضافه‌پرداخت منهای
 *   بستانکاری اعمال‌شده، حداقل صفر.
 * - [balance] مانده مشتری است: جمع فاکتورهای صادرشده منهای
 *   پرداخت‌های غیربستانکاری؛ منفی یعنی مشتری بستانکار است. پرداخت
 *   بستانکاری در این تفریق نمی‌آید، چون پول تازه‌ای نیست و اثرش در
 *   مانده همان فاکتوری که رویش اعمال شده دیده می‌شود.
 */
data class CustomerCreditSummary(
    val customerId: Long? = null,
    val issuedTotal: Long = 0,
    val nonCreditPaidAmount: Long = 0,
    val creditAppliedAmount: Long = 0,
    val overpaidAmount: Long = 0,
    val availableCredit: Long = 0,
    val balance: Long = 0,
) {
    /** مشتری بستانکار است و مانده‌اش منفی است؟ */
    val hasCreditBalance: Boolean get() = balance < 0L

    /** بستانکاری قابل اعمال روی فاکتور تازه دارد؟ */
    val hasAvailableCredit: Boolean get() = availableCredit > 0L
}
