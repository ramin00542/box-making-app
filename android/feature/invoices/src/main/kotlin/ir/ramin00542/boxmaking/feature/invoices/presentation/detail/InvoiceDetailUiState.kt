package ir.ramin00542.boxmaking.feature.invoices.presentation.detail

import ir.ramin00542.boxmaking.feature.finance.domain.model.InvoiceProfit
import ir.ramin00542.boxmaking.feature.invoices.domain.model.CreditReversalPlan
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType

/** حالت صفحه جزئیات فاکتور؛ از ViewModel جدا تا فایلش سنگین نشود. */
data class InvoiceDetailUiState(
    val isLoading: Boolean = true,
    val invoice: Invoice? = null,
    val paymentText: String = "",
    val paymentType: PaymentType = PaymentType.CASH,
    val checkNumber: String = "",
    val checkDueAtMillis: Long? = null,
    val paymentError: String? = null,
    val checkNumberError: String? = null,
    val checkDueError: String? = null,
    val paymentDone: Boolean = false,
    /** بستانکاری با تأیید کاربر اعمال شد؛ پیامش جدا از پرداخت عادی است. */
    val creditDone: Boolean = false,
    /** خطای کارهای سند (صدور، برگرداندن، ارسال، عکس) برای نمایش در صفحه. */
    val actionError: String? = null,
    val isDeleted: Boolean = false,
    /** برنامه برگشت بستانکاری حذف منتظر تأیید کاربر. */
    val pendingCreditReversal: CreditReversalPlan? = null,
    /** سود این فاکتور از حساب کارگاه؛ پیش‌فاکتور و لغوشده null است. */
    val profit: InvoiceProfit? = null,
    /**
     * این فاکتور سند دفتر حساب دارد (برگشت از فروش وصل به آن)؛
     * هشدارش در جزئیات و برگه تأیید حذف می‌آید و حذف را نمی‌بندد.
     */
    val hasLedgerDocument: Boolean = false,
    val isBusy: Boolean = false,
)
