package ir.ramin00542.boxmaking.feature.invoices.domain.model

import ir.ramin00542.boxmaking.core.common.initialInvoiceCounter
import ir.ramin00542.boxmaking.core.common.nextInvoiceNumberFromCounter
import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import java.math.BigInteger

/**
 * ساخت [CustomerCreditSummary] از سندها و دفتر پرداخت. فقط فاکتور
 * صادرشده (issued/partial/paid) همان مشتری شمرده می‌شود؛ پیش‌فاکتور،
 * پیش‌نویس، لغوشده و سند مشتری دیگر هیچ اثری ندارند. [payments]
 * باید دفتر پرداخت همان سندها باشد؛ پرداخت سند خارج از این مجموعه
 * نادیده گرفته می‌شود. همه جمع‌ها اشباع می‌شوند.
 */
fun customerCreditSummary(
    customerId: Long?,
    invoices: List<Invoice>,
    payments: List<InvoicePayment>,
): CustomerCreditSummary {
    if (customerId == null) return CustomerCreditSummary()
    val issued = invoices.filter { invoice ->
        invoice.customerId == customerId &&
            invoice.type == InvoiceType.INVOICE &&
            invoice.status in setOf(
                InvoiceStatus.ISSUED,
                InvoiceStatus.PARTIAL,
                InvoiceStatus.PAID,
            )
    }
    val issuedIds = issued.mapTo(HashSet()) { it.id }
    val ownPayments = payments.filter { it.invoiceId in issuedIds }
    val issuedTotal = saturatingMoneySum(issued.map { it.total })
    val nonCreditPaid = saturatingMoneySum(
        ownPayments.filter { it.type != PaymentType.CREDIT }.map { it.amount },
    )
    val creditApplied = saturatingMoneySum(
        ownPayments.filter { it.type == PaymentType.CREDIT }.map { it.amount },
    )
    val overpaid = saturatingMoneySum(issued.map { it.overpaidAmount })
    return CustomerCreditSummary(
        customerId = customerId,
        issuedTotal = issuedTotal,
        nonCreditPaidAmount = nonCreditPaid,
        creditAppliedAmount = creditApplied,
        overpaidAmount = overpaid,
        availableCredit = maxOf(
            0L,
            saturatingMoneySubtract(overpaid, creditApplied),
        ),
        balance = saturatingMoneySubtract(issuedTotal, nonCreditPaid),
    )
}

/** حالت یک مرحله سند در کارت بازشونده فهرست فاکتور. */
enum class InvoiceStageState { DONE, CURRENT, TODO }

/** یک مرحله سند: ثبت، ارسال، پرداخت جزئی و تسویه. */
data class InvoiceStage(
    val label: String,
    val state: InvoiceStageState,
)

/**
 * مراحل سند از وضعیت و ارسال و مبلغ‌های خودش درمی‌آید و داده تازه‌ای
 * ذخیره نمی‌شود: ثبت یعنی سند از پیش‌نویس بیرون آمده، ارسال از وضعیت
 * ارسال، پرداخت جزئی یعنی پرداختی بیشتر از صفر و تسویه یعنی مانده
 * صفر روی سند صادرشده. اولین مرحله انجام‌نشده «مرحله فعلی» است؛
 * سند لغوشده مرحله فعلی ندارد و فقط ثبتش انجام‌شده می‌ماند.
 * جمع کل صفرِ سند صادرشده تسویه‌شده حساب می‌شود، ولی پیش‌فاکتور و
 * پیش‌نویس با پرداخت صفر تسویه نمی‌شوند.
 */
fun invoiceStages(invoice: Invoice): List<InvoiceStage> {
    val cancelled = invoice.status == InvoiceStatus.CANCELLED
    val registered = invoice.status != InvoiceStatus.DRAFT
    val sent = !cancelled && invoice.deliveryStatus == DeliveryStatus.SENT
    val partialPaid = !cancelled && invoice.paidAmount > 0L
    val settled = !cancelled &&
        invoice.type == InvoiceType.INVOICE &&
        invoice.status != InvoiceStatus.DRAFT &&
        invoice.remaining == 0L
    val doneFlags = listOf(registered, sent, partialPaid, settled)
    val labels = listOf("ثبت", "ارسال", "پرداخت جزئی", "تسویه")
    val currentIndex = if (cancelled) {
        -1
    } else {
        doneFlags.indexOfFirst { !it }
    }
    return labels.mapIndexed { index, label ->
        InvoiceStage(
            label = label,
            state = when {
                doneFlags[index] -> InvoiceStageState.DONE
                index == currentIndex -> InvoiceStageState.CURRENT
                else -> InvoiceStageState.TODO
            },
        )
    }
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
    val mobile: String? = null,
    val address: String? = null,
) {
    val label: String get() = if (brand.isNullOrBlank()) name else "$name · $brand"
}

/**
 * اطلاعات مشتری برای خروجی سند: نشانی و مانده کل حساب او.
 * مانده از فاکتورهای صادرشده و پرداخت‌های غیربستانکاری درمی‌آید
 * و منفی یعنی بستانکاری؛ پیش‌فاکتور و پیش‌نویس و لغوشده در آن
 * نیست و با مانده همین سند یکی نیست. null یعنی مشتری ثبت‌شده‌ای
 * وصل نیست یا داده‌ای نیست.
 */
data class InvoiceCustomerExportInfo(
    val address: String? = null,
    /**
     * مانده کل حساب مشتری به تومان؛ منفی یعنی بستانکاری. همان
     * [balanceToman] است و نام قدیمی برای سازگاری خروجی مانده است.
     */
    val totalRemainingToman: Long? = null,
    /** مانده مشتری؛ منفی یعنی بستانکاری (نگاه کنید به [CustomerCreditSummary]). */
    val balanceToman: Long? = null,
    /** بستانکاری قابل اعمال مشتری به تومان؛ حداقل صفر. */
    val availableCreditToman: Long? = null,
)

/** گزینه انتخاب قالب در ردیف فاکتور؛ شرح از نام و ابعاد پر می‌شود. */
data class InvoiceTemplateOption(
    val id: Long,
    val code: String,
    val name: String,
    val dimensionsText: String?,
    val isStarred: Boolean = false,
) {
    val label: String get() = "$name ($code)"
    val description: String
        get() = if (dimensionsText.isNullOrBlank()) {
            "$name ($code)"
        } else {
            "$name ($code) — $dimensionsText میلی‌متر"
        }
}

/** بیشترین درصد اضافه مجاز: ۱۰۰۰ درصد. */
const val MAX_SURCHARGE_BASIS_POINTS: Int = 100_000

/** درصد پیش‌فرض مالیات بر ارزش افزوده: ۱۰ درصد. */
const val DEFAULT_VAT_BASIS_POINTS: Int = 1_000

/** بیشترین درصد مالیات مجاز: ۱۰۰ درصد. */
const val MAX_VAT_BASIS_POINTS: Int = 10_000

data class InvoiceTotals(
    val subtotal: Long,
    val surchargeAmount: Long,
    val total: Long,
    val remaining: Long,
    /** هزینه اضافی (بسته‌بندی/ارسال) که در جمع کل آمده است. */
    val extraFee: Long = 0,
    /** مبنای مالیات: جمع پس از درصد اضافه و تخفیف کل، به‌علاوه هزینه اضافی. */
    val vatBase: Long = 0,
    /** مبلغ مالیات بر ارزش افزوده؛ خاموش یعنی صفر. */
    val vatAmount: Long = 0,
    /** مبلغ‌ها از سقف Long گذشته‌اند و اعتبارسنجی باید خطا بدهد. */
    val overflow: Boolean = false,
)

/**
 * همه جمع‌ها فقط اینجا و از ردیف‌ها حساب می‌شوند.
 *
 * ترتیب محاسبه شفاف و ثابت است:
 * ۱) جمع ردیف‌ها (هر ردیف: تعداد × (فی − تخفیف واحد))؛
 * ۲) درصد اضافه روی جمع ردیف‌ها؛
 * ۳) کم‌کردن تخفیف کل؛
 * ۴) افزودن هزینه‌های اضافی (بسته‌بندی/ارسال)؛ اگر فهرست چندگانه
 *    داده شده باشد جمع همان‌هاست و هزینه اضافی قدیمی نادیده گرفته
 *    می‌شود، وگرنه همان هزینه اضافی قدیمی تک‌ردیفی است؛
 * ۵) مالیات بر ارزش افزوده روی (جمع پس از تخفیف + هزینه اضافی)؛
 * ۶) جمع کل = مبنای مالیات + مبلغ مالیات.
 * مبلغ درصد اضافه و مالیات به تومان صحیح گرد می‌شوند (نیم به بالا).
 * محاسبه با BigInteger انجام می‌شود تا سرریز نکند؛ مبلغ بزرگ‌تر از سقف
 * Long روی سقف می‌ایستد و [InvoiceTotals.overflow] روشن می‌شود تا
 * اعتبارسنجی خطای روشن بدهد. درصد منفی یا بزرگ‌تر از سقف در محاسبه
 * بریده می‌شود و خطایش را اعتبارسنجی می‌دهد.
 */
fun computeTotals(
    items: List<InvoiceItem>,
    discount: Long,
    paidAmount: Long,
    surchargeBasisPoints: Int = 0,
    extraFee: Long = 0,
    vatEnabled: Boolean = false,
    vatBasisPoints: Int = DEFAULT_VAT_BASIS_POINTS,
    extraCharges: List<InvoiceExtraCharge> = emptyList(),
): InvoiceTotals {
    val max = BigInteger.valueOf(Long.MAX_VALUE)
    var subtotal = BigInteger.ZERO
    for (item in items) {
        // جمع ردیف‌ها از جمع هر ردیف است؛ تخفیف درصدی روی جمع ردیف
        // گرد شده و ردیف ذخیره‌شده فاکتور قبلی همان جمع خودش را دارد.
        subtotal += BigInteger.valueOf(item.lineTotal)
    }
    val basisPoints = surchargeBasisPoints.coerceIn(0, MAX_SURCHARGE_BASIS_POINTS)
    val surchargeBase = if (subtotal.signum() < 0) BigInteger.ZERO else subtotal
    // گرد کردن نیم به بالا به تومان صحیح: (جمع × درصد + نیم مخرج) ÷ مخرج.
    val surcharge = (surchargeBase * BigInteger.valueOf(basisPoints.toLong()) +
        BigInteger.valueOf(5_000)) / BigInteger.valueOf(10_000)
    // هزینه اضافی مؤثر: فهرست چندگانه بر مقدار قدیمی مقدم است.
    val fee = if (extraCharges.isEmpty()) {
        BigInteger.valueOf(extraFee.coerceAtLeast(0))
    } else {
        var chargeSum = BigInteger.ZERO
        for (charge in extraCharges) {
            chargeSum += BigInteger.valueOf(charge.amount)
        }
        chargeSum.coerceAtLeast(BigInteger.ZERO)
    }
    // مبنای مالیات منفی نمی‌شود؛ تخفیف بزرگ‌تر از مبنا خطای اعتبارسنجی است.
    val vatBase = (subtotal + surcharge - BigInteger.valueOf(discount) + fee)
        .coerceAtLeast(BigInteger.ZERO)
    val vat = if (vatEnabled) {
        val vatBp = vatBasisPoints.coerceIn(0, MAX_VAT_BASIS_POINTS)
        (vatBase * BigInteger.valueOf(vatBp.toLong()) +
            BigInteger.valueOf(5_000)) / BigInteger.valueOf(10_000)
    } else {
        BigInteger.ZERO
    }
    val total = vatBase + vat
    val remaining = total - BigInteger.valueOf(paidAmount)
    val overflow = subtotal > max || surcharge > max || fee > max ||
        vatBase > max || vat > max || total > max
    return InvoiceTotals(
        subtotal = subtotal.coerceIn(BigInteger.valueOf(Long.MIN_VALUE), max).toLong(),
        surchargeAmount = surcharge.coerceAtMost(max).toLong(),
        total = total.coerceIn(BigInteger.ZERO, max).toLong(),
        remaining = remaining.coerceIn(BigInteger.ZERO, max).toLong(),
        extraFee = fee.coerceAtMost(max).toLong(),
        vatBase = vatBase.coerceAtMost(max).toLong(),
        vatAmount = vat.coerceAtMost(max).toLong(),
        overflow = overflow,
    )
}

/**
 * درصد اضافه از متن فرم (مثل «۷٫۵» یا "7.5") به یک‌صدم درصد؛ متن خالی یا
 * نامعتبر null است. درصد منفی یا خیلی بزرگ همان‌طور برگردانده می‌شود تا
 * اعتبارسنجی پیام روشن بدهد.
 */
fun parseSurchargePercentText(raw: String): Int? {
    val normalized = normalizeNumberText(raw)
    if (normalized.isEmpty()) return null
    val percent = normalized.toDoubleOrNull() ?: return null
    if (!percent.isFinite()) return null
    return Math.round(percent * 100.0).coerceIn(
        Int.MIN_VALUE.toLong(),
        Int.MAX_VALUE.toLong(),
    ).toInt()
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

/**
 * درصد پرداخت‌شده صحیح برای نمایش کارت و جزئیات، با گردکردن نیم به
 * بالا روی عددهای صحیح تا خطای شناور درصد را یک واحد کم نشان ندهد
 * (مثل ۲۹٪ که ۲۸ دیده می‌شد). تا وقتی مانده هست درصد از ۹۹ بیشتر
 * نمی‌شود و تسویه کامل دقیقاً ۱۰۰ است؛ جمع کل صفر یا پرداخت صفر،
 * صفر درصد است.
 */
fun paidPercentInt(paidAmount: Long, total: Long): Int {
    if (total <= 0L || paidAmount <= 0L) return 0
    if (paidAmount >= total) return 100
    val percent = (BigInteger.valueOf(paidAmount) *
        BigInteger.valueOf(100) +
        BigInteger.valueOf(total) / BigInteger.TWO) /
        BigInteger.valueOf(total)
    return percent.toInt().coerceIn(0, 99)
}

/** سند می‌تواند پرداخت تازه بگیرد؟ فقط فاکتور صادرشده، نه پیش‌فاکتور و پیش‌نویس و لغوشده. */
fun Invoice.canAcceptPayment(): Boolean =
    type == InvoiceType.INVOICE &&
        (status == InvoiceStatus.ISSUED ||
            status == InvoiceStatus.PARTIAL ||
            status == InvoiceStatus.PAID)

/**
 * ردیف‌های دفتری لازم هنگام ذخیره فرم تا جمع دفتر پرداخت همیشه با
 * «پرداخت‌شده تا حالا» یکی شود و هیچ پرداختی بیرون دفتر نماند:
 * - شکاف قدیمی ([existingPaidAmount] منهای جمع دفتر) با ردیف تعدیل
 *   در تاریخ صدور سند پر می‌شود؛ این همان پرداخت اولیه یا قدیمیِ
 *   بدون ردیف است و دوباره شمرده نمی‌شود چون فقط اختلافش می‌آید.
 * - تغییر تازه کاربر نسبت به پرداخت قبلی، برای سند تازه پرداخت
 *   اولیه نقدی در تاریخ صدور و برای سند موجود ردیف امروز است؛
 *   افزایش نقدی و کاهش تعدیل منفی است تا دریافتی دوره اصلاح شود.
 * - کاهش «پرداخت‌شده» روی سندی که بستانکاری رویش اعمال شده، اول
 *   همان بستانکاری را با ردیف بستانکاری منفی برمی‌گرداند تا
 *   بستانکاری قابل اعمال مشتری برگردد و دریافتی نقدی دست نخورد؛
 *   کاهش بیشتر از بستانکاری اعمال‌شده تعدیل منفی می‌شود.
 * داده موجود دست نمی‌خورد: پرداخت قبلی و مانده همان می‌مانند و فقط
 * ردیف‌های گمشده به دفتر اضافه می‌شوند.
 */
fun paymentLedgerAdjustments(
    isNew: Boolean,
    existingPaidAmount: Long,
    ledgerSum: Long,
    newPaidAmount: Long,
    issuedAt: Long,
    now: Long,
    existingCreditAmount: Long = 0,
): List<InvoicePayment> {
    val rows = mutableListOf<InvoicePayment>()
    if (!isNew) {
        val legacyGap = existingPaidAmount - ledgerSum
        if (legacyGap != 0L) {
            rows += InvoicePayment(
                amount = legacyGap,
                type = PaymentType.ADJUSTMENT,
                paidAt = if (issuedAt > 0L) issuedAt else now,
                createdAt = now,
            )
        }
    }
    val userChange = if (isNew) {
        newPaidAmount
    } else {
        newPaidAmount - existingPaidAmount
    }
    if (userChange > 0L) {
        rows += InvoicePayment(
            amount = userChange,
            type = PaymentType.CASH,
            paidAt = if (isNew && issuedAt > 0L) issuedAt else now,
            createdAt = now,
        )
    } else if (userChange < 0L) {
        // برگشت بستانکاری اعمال‌شده پیش از تعدیل نقدی؛ هر دو ردیف
        // منفی‌اند و جمعشان دقیقاً همان کاهش پرداخت‌شده است.
        val creditReversal = minOf(-userChange, existingCreditAmount.coerceAtLeast(0L))
        if (creditReversal > 0L) {
            rows += InvoicePayment(
                amount = -creditReversal,
                type = PaymentType.CREDIT,
                paidAt = now,
                createdAt = now,
            )
        }
        val adjustment = userChange + creditReversal
        if (adjustment != 0L) {
            rows += InvoicePayment(
                amount = adjustment,
                type = PaymentType.ADJUSTMENT,
                paidAt = now,
                createdAt = now,
            )
        }
    }
    return rows
}

/**
 * خطای ترکیب ناسازگار نوع و وضعیت و ارسال و پرداخت هنگام ذخیره فرم.
 * پرداخت فقط روی فاکتور صادرشده معنا دارد؛ پیش‌فاکتور و پیش‌نویس و
 * لغوشده پرداخت تازه نمی‌گیرند و سند پرداخت‌شده با تبدیل یا لغو از
 * گزارش مالی بیرون نمی‌رود. ارسال‌شده هم روی پیش‌نویس و لغوشده
 * نمی‌نشیند. داده موجودِ ناسازگار خودکار حذف یا عوض نمی‌شود: اگر
 * سند از قبل همین ترکیب را داشته و پرداختش بیشتر نشده باشد، ویرایش
 * بقیه فیلدها و کم‌کردن پرداخت مجاز است تا کاربر خودش اصلاحش کند؛
 * فقط اقدام تازه‌ای که ناسازگاری را می‌سازد یا بدتر می‌کند بسته است.
 */
fun invoiceCombinationErrors(
    type: InvoiceType,
    statusChoice: InvoiceStatus,
    deliveryStatus: DeliveryStatus,
    paidAmount: Long,
    existing: Invoice?,
): Map<String, String> {
    val errors = mutableMapOf<String, String>()
    val eligibleForPayment = type == InvoiceType.INVOICE &&
        statusChoice == InvoiceStatus.ISSUED
    if (paidAmount > 0L && !eligibleForPayment) {
        val legacyUnchangedOrReduced = existing != null &&
            (existing.type != InvoiceType.INVOICE ||
                existing.status == InvoiceStatus.DRAFT ||
                existing.status == InvoiceStatus.CANCELLED) &&
            paidAmount <= existing.paidAmount
        if (!legacyUnchangedOrReduced) {
            errors["paidAmount"] =
                "برای پیش‌فاکتور، پیش‌نویس یا سند لغوشده پرداخت ثبت " +
                    "نمی‌شود؛ اول سند را به فاکتور صادرشده تبدیل کن. " +
                    "سند پرداخت‌شده هم تا پرداختش هست به پیش‌فاکتور، " +
                    "پیش‌نویس یا لغوشده برنمی‌گردد تا پرداختش از " +
                    "گزارش مالی حذف نشود."
        }
    }
    if (deliveryStatus == DeliveryStatus.SENT &&
        (statusChoice == InvoiceStatus.DRAFT ||
            statusChoice == InvoiceStatus.CANCELLED)
    ) {
        val legacySent = existing != null &&
            existing.deliveryStatus == DeliveryStatus.SENT &&
            (existing.status == InvoiceStatus.DRAFT ||
                existing.status == InvoiceStatus.CANCELLED)
        if (!legacySent) {
            errors["deliveryStatus"] =
                "سند پیش‌نویس یا لغوشده ارسال‌شده نمی‌شود؛ اول سند " +
                    "را صادر کن یا وضعیت ارسال را «ارسال نشده» بگذار."
        }
    }
    return errors
}

/**
 * شماره پیشنهادی بعدی از شماره‌های موجود؛ فقط برای ساخت شمارنده آغازین.
 * شماره واقعی بعدی از شمارنده ماندگار می‌آید تا شماره سند حذف‌شده دوباره
 * استفاده نشود.
 */
fun nextInvoiceNumber(existingNumbers: List<String>): String =
    nextInvoiceNumberFromCounter(initialInvoiceCounter(existingNumbers))
