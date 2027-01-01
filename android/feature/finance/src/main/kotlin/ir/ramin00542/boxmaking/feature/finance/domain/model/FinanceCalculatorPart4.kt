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

/**
 * محاسبه‌های حساب کارگاه، خالص و تست‌پذیر.
 *
 * تصمیم‌های محاسبه:
 * - فروش و سود فقط فاکتور صادرشده است (issued/partial/paid)؛ پیش‌فاکتور،
 *   پیش‌نویس و لغوشده نمی‌آیند. تاریخ فروش همان تاریخ صدور سند است.
 * - دریافتی دوره از دفتر پرداخت همان فاکتورها و با تاریخ پرداخت است و
 *   از فروش و سود جدا دیده می‌شود؛ پرداخت اولیه و قدیمیِ بدون ردیف
 *   دفتر هنگام بازشدن دیتابیس و هنگام ذخیره سند با ردیف تعدیل در
 *   تاریخ صدور به دفتر می‌آید تا مانده و حلقه تسویه و دریافتی دوره
 *   و تقویم همه از یک دفتر بخوانند و چیزی دوباره شمرده نشود.
 *   پرداخت بستانکاری (`credit`) دریافتی واقعی و ردیف تقویم نقدی
 *   نیست، ولی در تسویه و مانده همان فاکتور شمرده می‌شود.
 * - سود خالص دوره = فروش دوره − خرج‌های دوره − هزینه خرید
 *   شناخته‌شده فاکتورهای دوره؛ خرج وصل به فاکتور دارای قیمت خرید
 *   در سود دوره دوباره کم نمی‌شود تا هزینه خرید دوبار نیاید.
 * - سود فاکتور بدون قیمت خرید = جمع کل − خرج وصل‌شده. با قیمت
 *   خرید روی همه یا بخشی از ردیف‌ها، سود کلی = جمع کل − هزینه
 *   خرید شناخته‌شده و خرج وصل‌شده دوباره کم نمی‌شود؛ سود واقعی
 *   ردیف‌های دارای قیمت خرید و کامل یا جزئی‌بودنش جدا داده می‌شود.
 * - سود مشتری و قالب همین قاعده را دارد: هزینه خرید شناخته‌شده
 *   جای خرج وصل به فاکتور یا قالب دارای قیمت خرید می‌نشیند و بقیه
 *   خرج‌های وصل‌شده یک بار شمرده می‌شوند.
 * - مانده مشتری = جمع فاکتورهای صادرشده − پرداخت‌های
 *   غیربستانکاری و بستانکاری قابل اعمال = اضافه‌پرداخت فاکتورهای
 *   صادرشده − بستانکاری اعمال‌شده، حداقل صفر.
 * - درصد سود بر حسب یک‌صدم درصد است و وقتی فروش صفر است null می‌شود.
 * - جمع و تفریق مبلغ‌ها اشباع می‌شود تا سرریز، سود را برعکس نشان ندهد.
 */
/**
 * جمله پاسخ روشن خلاصه دوره. قاعده‌ها به ترتیب و فقط با عددهای
 * خود خلاصه‌اند تا ادعای گمراه‌کننده ساخته نشود:
 * زیان خالص، پوشش کل خرج با سود، بیشتر بودن مانده طلب از خرج،
 * نسبت سود به کل خرج، و حالت بدون فروش و خرج.
 */
fun FinanceCalculator.reportInsight(summary: FinanceSummary): ReportInsight = when {
    summary.sales == 0L && summary.expenses == 0L -> ReportInsight(
        text = "در این دوره فروش و خرجی ثبت نشده است؛ " +
            "با ثبت فاکتور و خرج، گزارش همین‌جا کامل می‌شود.",
        positive = null,
    )
    summary.netProfit < 0L -> ReportInsight(
        text = "این دوره زیان خالص دارد؛ کل خرج‌ها از فروش دوره " +
            "بیشتر شده‌اند و سود خالص منفی است.",
        positive = false,
    )
    summary.expenses > 0L && summary.netProfit >= summary.expenses ->
        ReportInsight(
            text = "سود خالص دوره، کل خرج‌های همین دوره را " +
                "پوشش می‌دهد و از آن بیشتر است.",
            positive = true,
        )
    summary.expenses > 0L && summary.receivable > summary.expenses ->
        ReportInsight(
            text = "کل مانده طلب مشتری‌ها از کل خرج‌های این دوره " +
                "بیشتر است؛ وصول آن‌ها خرج دوره را جبران می‌کند.",
            positive = true,
        )
    summary.expenses > 0L && summary.netProfit > 0L -> {
        val coverage = summary.netProfit.toDouble() /
            summary.expenses.toDouble() * 100.0
        ReportInsight(
            text = "سود خالص دوره معادل " +
                "${formatGoalPercent(coverage)} کل خرج‌های " +
                "همین دوره است.",
            positive = true,
        )
    }
    summary.netProfit == 0L && summary.sales > 0L -> ReportInsight(
        text = "فروش و کل خرج‌های این دوره برابرند و سود خالص " +
            "دوره صفر است.",
        positive = null,
    )
    else -> ReportInsight(
        text = "سود خالص دوره از فروش منهای کل خرج‌های دوره " +
            "حساب شده است.",
        positive = null,
    )
}

/**
 * پیشرفت هدف از روی سود خالص تحقق‌یافته؛ تقسیم بر صفر ندارد چون
 * هدف صفر یا منفی یعنی تنظیم‌نشده و درصد و نوارش صفر است.
 */
fun FinanceCalculator.goalProgress(goalToman: Long, achievedToman: Long): MonthlyGoalProgress {
    val goal = goalToman.coerceAtLeast(0L)
    if (goal == 0L) {
        return MonthlyGoalProgress(
            goalToman = 0L,
            currentMonthNetProfitToman = achievedToman,
            fraction = 0f,
            percent = 0.0,
            remainingToman = 0L,
        )
    }
    val ratio = achievedToman.toDouble() / goal.toDouble()
    return MonthlyGoalProgress(
        goalToman = goal,
        currentMonthNetProfitToman = achievedToman,
        fraction = ratio.coerceIn(0.0, 1.0).toFloat(),
        percent = ratio * 100.0,
        remainingToman =
            saturatingSubtract(goal, achievedToman).coerceAtLeast(0L),
    )
}

/** پیشرفت هدف ماهانه با مبنای سود خالص ماه جاری شمسی. */
fun FinanceCalculator.monthlyGoalProgress(
    data: FinanceData,
    goalToman: Long,
    now: Long,
    zone: ZoneId = ZoneId.systemDefault(),
): MonthlyGoalProgress {
    val currentMonth = periodRange(FinancePeriod.MONTH, now, zone)
    val netProfit = summary(data, currentMonth).netProfit
    return goalProgress(goalToman, netProfit)
}

/** نمایش درصد پیشرفت هدف با یک رقم اعشار فارسی، مثل «۶۵٫۰٪». */
fun FinanceCalculator.formatGoalPercent(percent: Double): String {
    if (!percent.isFinite()) return "—"
    // منفیِ صفر بعد از گرد کردن «-۰٫۰٪» دیده نمی‌شود.
    val capped = cappedPercentForDisplay(percent)
    val safe = if (capped == 0.0) 0.0 else capped
    return "%.1f٪".format(java.util.Locale.ROOT, safe)
        .replace('.', '٫')
        .toPersianDigits()
}

/**
 * دریافتی واقعی یک فاکتور از دفتر پرداخت، بدون بستانکاری. اگر
 * برای سند هیچ ردیف دفتری در داده نیست (داده قدیمیِ پیش از
 * تطبیق دفتر) پرداخت‌شده روی خود سند مبناست تا دریافتی گم نشود.
 */
internal fun FinanceCalculator.receivedForInvoice(
    data: FinanceData,
    invoice: FinanceInvoice,
): Long {
    val payments = data.payments.filter { it.invoiceId == invoice.id }
    if (payments.isEmpty()) return invoice.paidAmount
    return saturatingSum(
        payments.filter { it.countsAsReceived }.map { it.amount },
    )
}

fun FinanceCalculator.invoiceProfits(data: FinanceData): List<InvoiceProfit> {
    val expensesByInvoice = data.expenses
        .filter { it.invoiceId != null }
        .groupBy { it.invoiceId!! }
    val itemsByInvoice = data.items.groupBy { it.invoiceId }
    return data.invoices.filter { it.isIssuedSale }.map { invoice ->
        val expenses = saturatingSum(
            expensesByInvoice[invoice.id].orEmpty().map { it.amount },
        )
        val items = itemsByInvoice[invoice.id].orEmpty()
        val pricedItems = items.filter { it.hasPurchaseUnitPrice }
        val purchaseCost = saturatingSum(
            pricedItems.mapNotNull { it.purchaseLineCost },
        )
        val purchaseItemProfit = if (pricedItems.isEmpty()) {
            null
        } else {
            saturatingSum(pricedItems.mapNotNull { it.lineProfit })
        }
        val basis = when {
            pricedItems.isEmpty() -> InvoiceProfitBasis.LINKED_EXPENSES
            pricedItems.size == items.size ->
                InvoiceProfitBasis.PURCHASE_PRICES
            else -> InvoiceProfitBasis.PARTIAL_PURCHASE_PRICES
        }
        // سود فاکتور فقط از فروش جعبه است؛ مالیات و هزینه اضافی در
        // جمع و مانده می‌مانند ولی در سود نمی‌آیند. با قیمت خرید،
        // هزینه خرید روی ردیف‌ها ثبت شده و خرج وصل‌شده همان هزینه
        // است و دوباره کم نمی‌شود؛ بدون قیمت خرید، فروش جعبه منهای
        // خرج وصل‌شده است.
        val profit = if (pricedItems.isEmpty()) {
            saturatingSubtract(invoice.boxSales, expenses)
        } else {
            saturatingSubtract(invoice.boxSales, purchaseCost)
        }
        InvoiceProfit(
            invoiceId = invoice.id,
            number = invoice.number,
            customerName = invoice.customerName?.takeIf { it.isNotBlank() }
                ?: "بدون مشتری",
            sales = invoice.boxSales,
            expenses = expenses,
            profit = profit,
            profitPercentBasisPoints =
                profitPercentBasisPoints(profit, invoice.boxSales),
            received = receivedForInvoice(data, invoice),
            remaining = invoice.remaining,
            issuedAt = invoice.issuedAt,
            purchaseCost = purchaseCost,
            purchaseItemProfit = purchaseItemProfit,
            purchasePricedItemCount = pricedItems.size,
            itemCount = items.size,
            profitBasis = basis,
            total = invoice.total,
            vatAmount = invoice.vatAmount,
            extraFee = invoice.extraFee,
        )
    }.sortedWith(
        compareByDescending<InvoiceProfit> { it.profit }
            .thenByDescending { it.issuedAt },
    )
}

/** سود یک فاکتور برای جزئیات خودش؛ پیش‌فاکتور و لغوشده null است. */
fun FinanceCalculator.invoiceProfit(data: FinanceData, invoiceId: Long): InvoiceProfit? =
    invoiceProfits(data).firstOrNull { it.invoiceId == invoiceId }

fun FinanceCalculator.customerProfits(data: FinanceData): List<CustomerProfit> {
    val issued = data.invoices.filter { it.isIssuedSale }
    val invoiceCustomer = issued.associate { it.id to it.customerId }
    val groups = issued.groupBy { invoice ->
        invoice.customerId?.let { "id:$it" }
            ?: "name:${invoice.customerName?.trim().orEmpty()}"
    }
    val itemsByInvoice = data.items.groupBy { it.invoiceId }
    return groups.map { (key, invoices) ->
        val customerId = invoices.first().customerId
        val invoiceIds = invoices.mapTo(HashSet()) { it.id }
        // خرج وصل به مشتری یا فاکتورهایش فقط یک بار شمرده می‌شود.
        val linkedExpenses = data.expenses.filter { expense ->
            (customerId != null && expense.customerId == customerId) ||
                expense.invoiceId in invoiceIds ||
                (customerId == null &&
                    expense.invoiceId != null &&
                    invoiceCustomer[expense.invoiceId] == null &&
                    expense.invoiceId in invoiceIds)
        }
        val expenses = saturatingSum(linkedExpenses.map { it.amount })
        val items = invoices.flatMap { itemsByInvoice[it.id].orEmpty() }
        val pricedItems = items.filter { it.hasPurchaseUnitPrice }
        val pricedInvoiceIds = pricedItems.mapTo(HashSet()) { it.invoiceId }
        val purchaseCost = saturatingSum(
            pricedItems.mapNotNull { it.purchaseLineCost },
        )
        val purchaseItemProfit = if (pricedItems.isEmpty()) {
            null
        } else {
            saturatingSum(pricedItems.mapNotNull { it.lineProfit })
        }
        // خرج وصل به فاکتور دارای قیمت خرید در سود مشتری دوباره
        // کم نمی‌شود؛ خرج مشتری و خرج فاکتور بدون قیمت خرید
        // همان یک بار می‌آید و هزینه خرید شناخته‌شده جایش را
        // برای فاکتورهای قیمت‌دار می‌گیرد.
        val expensesInProfit = saturatingSum(
            linkedExpenses
                .filter { it.invoiceId !in pricedInvoiceIds }
                .map { it.amount },
        )
        val sales = saturatingSum(invoices.map { it.boxSales })
        val profit = saturatingSubtract(
            saturatingSubtract(sales, expensesInProfit),
            purchaseCost,
        )
        CustomerProfit(
            key = key,
            label = invoices.first().customerName?.takeIf { it.isNotBlank() }
                ?: "بدون مشتری",
            sales = sales,
            expenses = expenses,
            profit = profit,
            profitPercentBasisPoints = profitPercentBasisPoints(profit, sales),
            received = saturatingSum(
                invoices.map { receivedForInvoice(data, it) },
            ),
            invoiceCount = invoices.size,
            purchaseCost = purchaseCost,
            purchaseItemProfit = purchaseItemProfit,
            purchasePricedItemCount = pricedItems.size,
            itemCount = items.size,
        )
    }.sortedByDescending { it.profit }
}

fun FinanceCalculator.templateProfits(data: FinanceData): List<TemplateProfit> {
    val issuedIds = data.invoices.filter { it.isIssuedSale }
        .mapTo(HashSet()) { it.id }
    val itemsByTemplate = data.items
        .filter { it.templateId != null && it.invoiceId in issuedIds }
        .groupBy { it.templateId!! }
    val expensesByTemplate = data.expenses
        .filter { it.templateId != null }
        .groupBy { it.templateId!! }
    val templateIds = itemsByTemplate.keys + expensesByTemplate.keys
    val labels = data.templateOptions.associate { it.id to it.label }
    return templateIds.map { templateId ->
        val items = itemsByTemplate[templateId].orEmpty()
        val sales = saturatingSum(items.map { it.lineTotal })
        val expenses = saturatingSum(
            expensesByTemplate[templateId].orEmpty().map { it.amount },
        )
        val pricedItems = items.filter { it.hasPurchaseUnitPrice }
        val purchaseCost = saturatingSum(
            pricedItems.mapNotNull { it.purchaseLineCost },
        )
        val purchaseItemProfit = if (pricedItems.isEmpty()) {
            null
        } else {
            saturatingSum(pricedItems.mapNotNull { it.lineProfit })
        }
        // با قیمت خرید روی ردیف‌های قالب، خرج مستقیم قالب همان
        // هزینه خرید است و در سود قالب دوباره کم نمی‌شود.
        val profit = if (pricedItems.isEmpty()) {
            saturatingSubtract(sales, expenses)
        } else {
            saturatingSubtract(sales, purchaseCost)
        }
        TemplateProfit(
            templateId = templateId,
            label = labels[templateId]
                ?: expensesByTemplate[templateId]?.firstOrNull()?.templateName
                ?: "قالب برش حذف‌شده",
            sales = sales,
            expenses = expenses,
            profit = profit,
            profitPercentBasisPoints = profitPercentBasisPoints(profit, sales),
            purchaseCost = purchaseCost,
            purchaseItemProfit = purchaseItemProfit,
            purchasePricedItemCount = pricedItems.size,
            itemCount = items.size,
        )
    }.sortedByDescending { it.profit }
}

fun FinanceCalculator.categoryShares(
    data: FinanceData,
    range: FinancePeriodRange,
): List<CategoryShare> {
    val periodExpenses = data.expenses.filter { it.expenseAt in range }
    val total = saturatingSum(periodExpenses.map { it.amount })
    return periodExpenses.groupBy { it.categoryName }
        .map { (name, expenses) ->
            val amount = saturatingSum(expenses.map { it.amount })
            CategoryShare(
                categoryName = name,
                amount = amount,
                percentBasisPoints = profitPercentBasisPoints(amount, total),
            )
        }
        .sortedByDescending { it.amount }
}

/** نمودار چند ماه شمسی اخیر تا ماه جاری، از قدیمی به تازه. */
fun FinanceCalculator.monthlyPoints(
    data: FinanceData,
    now: Long,
    months: Int = 6,
    zone: ZoneId = ZoneId.systemDefault(),
): List<MonthlyFinancePoint> {
    val current = millisToJalali(now, zone)
    return (months - 1 downTo 0).mapIndexed { index, back ->
        val (year, month) = JalaliCalendar.shiftMonth(
            current.year,
            current.month,
            -back,
        )
        val range = monthRange(year, month, zone)
        val summary = summary(data, range)
        val comparisonRange = previousRange(range, now, zone)
        val comparison = summary(data, comparisonRange)
        MonthlyFinancePoint(
            // سال روی ماه اول نمودار و هر فروردین می‌آید تا وقتی
            // نمودار از مرز سال رد می‌شود، ماه‌ها بی‌سال نمانند.
            label = if (index == 0 || month == 1) {
                "${JalaliDate(year, month, 1).monthName} $year"
                    .toPersianDigits()
            } else {
                JalaliDate(year, month, 1).monthName
            },
            sales = summary.sales,
            expenses = summary.expenses,
            profit = summary.netProfit,
            comparisonLabel = comparisonRange.label,
            comparisonSales = comparison.sales,
            comparisonExpenses = comparison.expenses,
            comparisonProfit = comparison.netProfit,
        )
    }
}

// ---------- پیش‌روها ----------
