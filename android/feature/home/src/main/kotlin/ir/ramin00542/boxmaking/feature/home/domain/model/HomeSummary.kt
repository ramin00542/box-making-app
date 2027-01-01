package ir.ramin00542.boxmaking.feature.home.domain.model

import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceData
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceInvoice
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriod

/** یک فاکتور اخیر روی خانه؛ فقط داده واقعی موجود، بدون نمونه ساختگی. */
data class HomeRecentInvoice(
    val id: Long,
    val number: String,
    val customerName: String,
    val totalToman: Long,
    val remainingToman: Long,
    val statusLabel: String,
    val issuedAt: Long,
    val isDraft: Boolean = false,
)

/**
 * خلاصه واقعی خانه از داده حساب کارگاه: مانده طلب همه فاکتورهای
 * صادرشده، فروش و سود خالص ماه جاری شمسی، حلقه تسویه و فاکتورهای
 * اخیر. موجودی مواد در برنامه نیست و اینجا عدد ساختگی نمی‌آید.
 */
data class HomeSummary(
    val receivableToman: Long = 0,
    val issuedPaidToman: Long = 0,
    val hasSettlementBasis: Boolean = false,
    val monthSalesToman: Long = 0,
    val monthNetProfitToman: Long = 0,
    val settlementFraction: Float = 0f,
    val settlementPercentLabel: String = "—",
    val recentInvoices: List<HomeRecentInvoice> = emptyList(),
    val hasAnyData: Boolean = false,
)

object HomeSummaryCalculator {

    fun from(data: FinanceData, now: Long): HomeSummary {
        val month = FinanceCalculator.summary(
            data = data,
            range = FinanceCalculator.periodRange(FinancePeriod.MONTH, now),
        )
        val recent = data.invoices
            .filter { it.type == "invoice" && it.status != "cancelled" }
            .sortedWith(
                compareByDescending<FinanceInvoice> {
                    it.issuedAt
                }.thenByDescending { it.id },
            )
            .take(4)
            .map { invoice ->
                HomeRecentInvoice(
                    id = invoice.id,
                    number = invoice.number,
                    customerName = invoice.customerName
                        ?.takeIf { it.isNotBlank() } ?: "بدون مشتری",
                    totalToman = invoice.total,
                    remainingToman = invoice.remaining,
                    statusLabel = when {
                        invoice.status == "draft" -> "پیش‌نویس"
                        // جمع صفر هم تسویه‌شده است، نه مانده‌دار.
                        invoice.remaining == 0L -> "تسویه شده"
                        invoice.paidAmount > 0L -> "پرداخت جزئی"
                        else -> "مانده‌دار"
                    },
                    isDraft = invoice.status == "draft",
                    issuedAt = invoice.issuedAt,
                )
            }
        return HomeSummary(
            receivableToman = month.receivable,
            issuedPaidToman = month.issuedPaid,
            hasSettlementBasis = month.issuedTotal > 0L,
            monthSalesToman = month.sales,
            monthNetProfitToman = month.netProfit,
            settlementFraction = FinanceCalculator.settlementFraction(
                paidToman = month.issuedPaid,
                totalToman = month.issuedTotal,
            ),
            settlementPercentLabel = FinanceCalculator.formatProfitPercent(
                FinanceCalculator.settlementPercentBasisPoints(
                    paidToman = month.issuedPaid,
                    totalToman = month.issuedTotal,
                ),
            ),
            recentInvoices = recent,
            hasAnyData = data.invoices.isNotEmpty() ||
                data.expenses.isNotEmpty(),
        )
    }
}
