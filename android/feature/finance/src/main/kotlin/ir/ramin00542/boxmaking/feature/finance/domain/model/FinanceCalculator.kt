package ir.ramin00542.boxmaking.feature.finance.domain.model

import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.JalaliCalendar
import ir.ramin00542.boxmaking.core.common.JalaliDate
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import java.math.BigInteger
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** بازه گزارش: از [startMillis] شامل تا [endMillis] ناشامل. */
data class FinancePeriodRange(
    val label: String,
    val startMillis: Long,
    val endMillis: Long,
) {
    operator fun contains(millis: Long): Boolean =
        millis in startMillis until endMillis
}

/** انتخاب بازه گزارش حساب کارگاه. */
enum class FinancePeriod(val label: String) {
    TODAY("امروز"),
    WEEK("این هفته"),
    MONTH("این ماه"),
    CUSTOM("بازه دلخواه"),
}

/**
 * خلاصه دوره: فروش، دریافتی، خرج، سود خالص و مانده طلب.
 * [sales] فروش خالص دوره است، یعنی فروش فاکتورهای صادرشده منهای
 * [returnsToman] برگشت‌های همان دوره؛ سود خالص هم از همین فروش
 * خالص حساب می‌شود.
 */
data class FinanceSummary(
    val sales: Long = 0,
    /** جمع برگشت از فروش دوره؛ از فروش و سود خالص دوره کم شده است. */
    val returnsToman: Long = 0,
    val received: Long = 0,
    val expenses: Long = 0,
    val generalExpenses: Long = 0,
    val netProfit: Long = 0,
    val receivable: Long = 0,
    /** جمع کل همه فاکتورهای صادرشده؛ مبنای حلقه درصد تسویه طلب‌ها. */
    val issuedTotal: Long = 0,
    /** پرداختی همه فاکتورهای صادرشده، سقف هر فاکتور جمع کل خودش. */
    val issuedPaid: Long = 0,
    val profitPercentBasisPoints: Long? = null,
    /**
     * هزینه خرید شناخته‌شده ردیف‌های فاکتورهای صادرشده دوره؛ در سود
     * خالص دوره به‌جای خرج وصل‌شده همان فاکتورها می‌نشیند تا هزینه
     * خرید دوبار شمرده نشود.
     */
    val purchaseCost: Long = 0,
    /** خرج‌های دوره وصل به فاکتور دارای قیمت خرید که در سود دوره دوباره نیامده‌اند. */
    val purchaseLinkedExpenses: Long = 0,
    /** مالیات دوره؛ در جمع فاکتور و مانده هست، در فروش و سود نیست. */
    val vatAmount: Long = 0,
    /** هزینه اضافی دوره؛ در جمع فاکتور و مانده هست، در سود نیست. */
    val extraFees: Long = 0,
)

/**
 * مقایسه دوره انتخابی با دوره قبل هم‌طول که بلافاصله قبل از آن است.
 * درصد تغییر null یعنی مبنای دوره قبل صفر بوده و درصد معنا ندارد
 * (نمایشش خط تیره است)؛ هر دو صفر یعنی صفر درصد.
 */
data class FinancePeriodComparison(
    val previousRange: FinancePeriodRange,
    val previousSummary: FinanceSummary,
    val netProfitChangePercent: Double?,
    val salesChangePercent: Double?,
    val expensesChangePercent: Double?,
    val receivedChangePercent: Double?,
    /** تغییر برگشت از فروش دوره نسبت به دوره قبل؛ افزایشش خوب نیست. */
    val returnsChangePercent: Double? = null,
)

/**
 * پیشرفت هدف ماهانه؛ مبنا سود خالص ماه جاری شمسی است و هدف به تومان
 * ذخیره می‌شود. [goalToman] صفر یعنی هدف تنظیم نشده است.
 */
data class MonthlyGoalProgress(
    val goalToman: Long,
    val currentMonthNetProfitToman: Long,
    /** نسبت پیشرفت برای نوار، همیشه بین صفر و یک. */
    val fraction: Float,
    /** درصد واقعی پیشرفت؛ می‌تواند از ۱۰۰ بیشتر یا هنگام زیان منفی باشد. */
    val percent: Double,
    /** مبلغ مانده تا هدف، به تومان و هیچ‌وقت منفی نیست. */
    val remainingToman: Long,
) {
    val isSet: Boolean get() = goalToman > 0L
    val isReached: Boolean get() = isSet && remainingToman == 0L
}

/** مبنای هزینه‌ای که سود فاکتور با آن حساب شده است. */
enum class InvoiceProfitBasis {
    /** هیچ ردیفی قیمت خرید ندارد؛ سود = جمع کل − خرج وصل‌شده. */
    LINKED_EXPENSES,

    /** همه ردیف‌ها قیمت خرید دارند؛ سود = جمع کل − هزینه خرید. */
    PURCHASE_PRICES,

    /**
     * بخشی از ردیف‌ها قیمت خرید دارند؛ سود شناخته‌شده ردیف‌ها جدا
     * داده می‌شود و سود کلی با هزینه خرید شناخته‌شده حساب شده و
     * کامل نیست.
     */
    PARTIAL_PURCHASE_PRICES,
}

/**
 * سود یک فاکتور صادرشده. [expenses] خرج‌های وصل به همان فاکتور و
 * [purchaseCost] هزینه خرید شناخته‌شده ردیف‌هاست. وقتی ردیفی قیمت
 * خرید دارد خرج وصل‌شده در [profit] دوباره کم نمی‌شود، چون همان
 * هزینه خرید است که حالا روی ردیف ثبت شده؛ [purchaseItemProfit]
 * سود واقعی ردیف‌های دارای قیمت خرید است و [profitBasis] کامل یا
 * جزئی‌بودن آن را روشن می‌کند. [received] دریافتی واقعی
 * غیربستانکاری است و [remaining] بستانکاری اعمال‌شده را هم در
 * تسویه شمرده است.
 */
data class InvoiceProfit(
    val invoiceId: Long,
    val number: String,
    val customerName: String,
    val sales: Long,
    val expenses: Long,
    val profit: Long,
    val profitPercentBasisPoints: Long?,
    val received: Long,
    val remaining: Long,
    val issuedAt: Long,
    val purchaseCost: Long = 0,
    val purchaseItemProfit: Long? = null,
    val purchasePricedItemCount: Int = 0,
    val itemCount: Int = 0,
    val profitBasis: InvoiceProfitBasis = InvoiceProfitBasis.LINKED_EXPENSES,
    /** جمع کل سند با مالیات و هزینه اضافی؛ مبنای مانده مشتری. */
    val total: Long = 0,
    /** مالیات جدا شده از سود این فاکتور. */
    val vatAmount: Long = 0,
    /** هزینه اضافی جدا شده از سود این فاکتور. */
    val extraFee: Long = 0,
) {
    val hasAnyPurchasePrice: Boolean get() = purchasePricedItemCount > 0
    val hasCompletePurchasePrices: Boolean
        get() = itemCount > 0 && purchasePricedItemCount == itemCount
}

/** سود مشتری از فاکتورهای صادرشده و خرج‌های وصل به او یا فاکتورهایش. */
data class CustomerProfit(
    val key: String,
    val label: String,
    val sales: Long,
    val expenses: Long,
    val profit: Long,
    val profitPercentBasisPoints: Long?,
    val received: Long,
    val invoiceCount: Int,
    /** هزینه خرید شناخته‌شده ردیف‌های فاکتورهای این مشتری. */
    val purchaseCost: Long = 0,
    /** سود واقعی ردیف‌های دارای قیمت خرید؛ هیچ ردیفی ندارد یعنی null. */
    val purchaseItemProfit: Long? = null,
    val purchasePricedItemCount: Int = 0,
    val itemCount: Int = 0,
) {
    val hasAnyPurchasePrice: Boolean get() = purchasePricedItemCount > 0
    val hasCompletePurchasePrices: Boolean
        get() = itemCount > 0 && purchasePricedItemCount == itemCount
}

/**
 * سود قالب؛ فروشش جمع ردیف‌های فاکتور وصل به قالب است و خرجش فقط
 * خرج مستقیم وصل به قالب، تا خرج یک فاکتور بین چند قالب دوبار شمرده نشود.
 */
data class TemplateProfit(
    val templateId: Long,
    val label: String,
    val sales: Long,
    val expenses: Long,
    val profit: Long,
    val profitPercentBasisPoints: Long?,
    /** هزینه خرید شناخته‌شده ردیف‌های وصل به این قالب. */
    val purchaseCost: Long = 0,
    /** سود واقعی ردیف‌های دارای قیمت خرید؛ هیچ ردیفی ندارد یعنی null. */
    val purchaseItemProfit: Long? = null,
    val purchasePricedItemCount: Int = 0,
    val itemCount: Int = 0,
) {
    val hasAnyPurchasePrice: Boolean get() = purchasePricedItemCount > 0
    val hasCompletePurchasePrices: Boolean
        get() = itemCount > 0 && purchasePricedItemCount == itemCount
}

/**
 * مانده و بستانکاری مشتق‌شده یک مشتری در گزارش حساب کارگاه؛ مانده
 * منفی یعنی بستانکاری و بستانکاری قابل اعمال حداقل صفر است.
 */
data class FinanceCustomerCredit(
    val customerId: Long,
    val issuedTotal: Long = 0,
    val nonCreditPaidAmount: Long = 0,
    val creditAppliedAmount: Long = 0,
    val overpaidAmount: Long = 0,
    val availableCredit: Long = 0,
    val balance: Long = 0,
)

/** سهم یک دسته از خرج دوره. */
data class CategoryShare(
    val categoryName: String,
    val amount: Long,
    val percentBasisPoints: Long?,
)

/** یک ماه نمودار فروش و خرج و سود. */
data class MonthlyFinancePoint(
    val label: String,
    val sales: Long,
    val expenses: Long,
    val profit: Long,
    /** برچسب مبنای مقایسه؛ ماه جاری با همان روزهای ماه قبل سنجیده می‌شود. */
    val comparisonLabel: String = "",
    val comparisonSales: Long = 0,
    val comparisonExpenses: Long = 0,
    val comparisonProfit: Long = 0,
)

/**
 * مقیاس محور مبلغ نمودار ماهانه. سقف هر طرف خط صفر به عدد گرد بعدی
 * رسیده است و [tickValuesToman] از بالا به پایین مرتب است و صفر را
 * همیشه دارد؛ مقیاس هر دو طرف یکی است تا بلندی ستون‌ها گمراه نکند.
 */
data class ChartAxisScale(
    val maxPositiveToman: Long,
    val maxNegativeToman: Long,
    val tickValuesToman: List<Long>,
)

/**
 * جمله پاسخ روشن کارت KPI؛ فقط از عددهای همان خلاصه ساخته می‌شود و
 * [positive] جهت معنایی جمله است (null یعنی خنثی).
 */
data class ReportInsight(
    val text: String,
    val positive: Boolean?,
)

/** چک پیش‌رو؛ دریافتی از مشتری یا پرداختی خرج کارگاه. */
data class UpcomingCheck(
    val title: String,
    val amount: Long,
    val dueAt: Long,
    val isOutgoing: Boolean,
    val checkNumber: String?,
)

/** فاکتور صادرشده مانده‌دار. */
data class OutstandingInvoice(
    val invoiceId: Long,
    val number: String,
    val customerName: String,
    val remaining: Long,
    val dueAt: Long?,
)

/** خرج تکرارشونده و سررسید بعدی و وضعیت ثبت این ماهش. */
data class RecurringExpenseDue(
    val definition: Expense,
    val nextDueAt: Long,
    val createdThisMonth: Boolean,
    val overdueThisMonth: Boolean,
)

/** نوع ردیف تقویم مالی یک روز. */
enum class FinanceCalendarEntryKind {
    EXPENSE,
    RECEIVED,
    CHECK_INCOMING,
    CHECK_OUTGOING,
}

/**
 * یک ردیف تقویم مالی؛ مبلغ تومان و زمان همان رویداد است: خرج با تاریخ
 * خرج، دریافتی با تاریخ پرداخت دفتر و چک‌ها با سررسیدشان می‌آیند.
 */
data class FinanceCalendarEntry(
    val kind: FinanceCalendarEntryKind,
    val title: String,
    val amountToman: Long,
    val atMillis: Long,
    val expenseId: Long? = null,
    val invoiceId: Long? = null,
    val checkNumber: String? = null,
)

/** یک روز ماه شمسی در تقویم مالی با جمع هر نوع و ردیف‌های همان روز. */
data class FinanceCalendarDay(
    val date: JalaliDate,
    val startMillis: Long,
    val expenseTotalToman: Long,
    val receivedTotalToman: Long,
    val checkIncomingTotalToman: Long,
    val checkOutgoingTotalToman: Long,
    val entries: List<FinanceCalendarEntry>,
) {
    val hasActivity: Boolean
        get() = entries.isNotEmpty() || expenseTotalToman != 0L ||
            receivedTotalToman != 0L || checkIncomingTotalToman != 0L ||
            checkOutgoingTotalToman != 0L
}

/** نوع پرداخت پیش‌رو؛ چک دریافتی، چک پرداختی یا خرج تکرارشونده. */
enum class UpcomingPaymentKind {
    CHECK_INCOMING,
    CHECK_OUTGOING,
    RECURRING_EXPENSE,
}

/**
 * یک پرداخت یا دریافت پیش‌رو؛ [daysRemaining] روز تقویمی تا سررسید است
 * (امروز صفر و دیروز منفی) و برای خرج تکرارشونده،
 * [recurringCreatedThisMonth] می‌گوید نمونه این ماهش ثبت شده و سررسید
 * نشان‌داده‌شده مال ماه بعد است.
 */
data class UpcomingPayment(
    val kind: UpcomingPaymentKind,
    val title: String,
    val amountToman: Long,
    val dueAtMillis: Long,
    val daysRemaining: Int,
    val isOutgoing: Boolean,
    val checkNumber: String? = null,
    val recurringDefinitionId: Long? = null,
    val recurringCreatedThisMonth: Boolean = false,
) {
    val isOverdue: Boolean get() = daysRemaining < 0
}

/** یک گزینه چرخ انتخاب ماه شمسی، مثل «مهر ۱۴۰۵». */
data class JalaliMonthOption(
    val year: Int,
    val month: Int,
    val label: String,
)
