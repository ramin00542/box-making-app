package ir.ramin00542.boxmaking.feature.finance.domain.model

import java.math.BigInteger

/**
 * تأمین‌کننده مواد کارگاه. [balanceToman] مانده بدهی کارگاه به اوست:
 * جمع فاکتورهای خرید منهای پرداختی همان فاکتورها و پرداخت‌های جدا؛
 * منفی یعنی کارگاه از او طلب دارد.
 */
data class Supplier(
    val id: Long = 0,
    val name: String,
    val mobile: String = "",
    val businessName: String = "",
    val address: String = "",
    val balanceToman: Long = 0,
)

/**
 * ماده انبار. موجودی و آستانه هشدار عدد صحیح واحد خود ماده‌اند و
 * قیمت‌ها تومان صحیح؛ موجودی هیچ‌وقت منفی نمی‌شود.
 */
data class MaterialStock(
    val id: Long = 0,
    val name: String,
    val unit: String = "عدد",
    val stockQuantity: Long = 0,
    val purchasePriceToman: Long = 0,
    val salePriceToman: Long = 0,
    val lowStockThreshold: Long = 0,
) {
    /** ارزش موجودی انبار به قیمت خرید، اشباع‌شده تا سرریز نکند. */
    val stockValueToman: Long
        get() = saturatingWorkshopMultiply(stockQuantity, purchasePriceToman)

    /** موجودی به آستانه هشدار رسیده یا پایین‌تر است. */
    val isLowStock: Boolean
        get() = stockQuantity <= lowStockThreshold
}

/** ردیف فاکتور خرید؛ [materialId] خالی یعنی ردیف آزاد بدون ماده انبار. */
data class PurchaseItem(
    val id: Long = 0,
    val materialId: Long? = null,
    val description: String,
    val quantity: Long,
    val unitPriceToman: Long,
) {
    /** جمع ردیف، اشباع‌شده تا سرریز مبلغ را برعکس نشان ندهد. */
    val lineTotalToman: Long
        get() = saturatingWorkshopMultiply(quantity, unitPriceToman)
}

/**
 * فاکتور خرید از تأمین‌کننده. [paidAmountToman] پرداختی اولیه همین
 * سند است و پرداخت‌های جدا در مانده تأمین‌کننده حساب می‌شوند.
 */
data class PurchaseInvoice(
    val id: Long = 0,
    val supplierId: Long? = null,
    val supplierName: String = "",
    val number: String = "",
    val date: Long = 0,
    val totalToman: Long = 0,
    val paidAmountToman: Long = 0,
    val items: List<PurchaseItem> = emptyList(),
) {
    /** مانده همین فاکتور؛ اضافه‌پرداخت مانده منفی نمی‌سازد. */
    val remainingToman: Long
        get() = FinanceCalculator.saturatingSubtract(
            totalToman,
            paidAmountToman,
        ).coerceAtLeast(0L)
}

/**
 * برگشت از فروش. برگشت به انبار با [restockQuantity] روی ماده
 * [materialId] است؛ هر دو خالی/صفر یعنی فقط برگشت مبلغ ثبت شده است.
 */
data class SalesReturn(
    val id: Long = 0,
    val invoiceId: Long? = null,
    val invoiceNumber: String = "",
    val customerName: String = "",
    val amountToman: Long = 0,
    val returnedAt: Long = 0,
    val reason: String = "",
    val materialId: Long? = null,
    val restockQuantity: Long = 0,
)

/** ضرب اشباع‌شده دو عدد صحیح بلند؛ نتیجه در بازه Long می‌ماند. */
internal fun saturatingWorkshopMultiply(a: Long, b: Long): Long =
    (BigInteger.valueOf(a) * BigInteger.valueOf(b)).coerceIn(
        BigInteger.valueOf(Long.MIN_VALUE),
        BigInteger.valueOf(Long.MAX_VALUE),
    ).toLong()

/** جمع اشباع‌شده برای افزایش موجودی انبار. */
internal fun saturatingWorkshopAdd(a: Long, b: Long): Long =
    FinanceCalculator.saturatingSum(listOf(a, b))
