package ir.ramin00542.boxmaking.feature.finance.domain.model

/** نوع شخص دفتر حساب: مشتری یا تأمین‌کننده. */
enum class LedgerPersonType { CUSTOMER, SUPPLIER }

/**
 * نوع سند دفتر حساب. [INVOICE] فاکتور فروش صادرشده، [PURCHASE]
 * فاکتور خرید، [RECEIPT] دریافتی، [PAYMENT] پرداختی، [SETTLEMENT]
 * سند تسویه و [RETURN] برگشت از فروش است. دریافتی و پرداختی هم
 * سند خودکار دارند (پرداخت فاکتور فروش و خرید) و هم دستی.
 */
enum class LedgerEntryKind {
    INVOICE,
    PURCHASE,
    RECEIPT,
    PAYMENT,
    SETTLEMENT,
    RETURN,
}

/**
 * یک سند خط زمانی دفتر حساب شخص.
 *
 * [amountToman] جهت‌دار است و تغییر مانده شخص را نشان می‌دهد، با
 * همان قرارداد [PersonLedger.balanceToman]: برای مشتری مثبت یعنی
 * طلب ما بیشتر شده (فاکتور، پرداختی دستی) و منفی یعنی کمتر شده
 * (دریافتی، برگشت)؛ برای تأمین‌کننده مثبت یعنی بدهی ما بیشتر شده
 * (خرید، دریافتی دستی) و منفی یعنی کمتر شده (پرداختی). پس جمع
 * [amountToman] اسناد هر شخص دقیقاً مانده اوست و سند تسویه همیشه
 * معکوس مانده پیش از خودش است.
 *
 * [manualId] شناسه ردیف جدول سندهای دستی است و فقط برای دریافتی و
 * پرداختی دستی و تسویه پر می‌شود؛ سند خودکار null دارد و ویرایش و
 * حذف دستی ندارد. [isSettled] وقتی true است که مانده شخص صفر و
 * سندی داشته باشد؛ یعنی همه اسناد او تسویه‌شده‌اند. [date]
 * میلی‌ثانیه epoch است.
 */
data class LedgerEntry(
    val id: String,
    val personType: LedgerPersonType,
    val personId: Long?,
    val personName: String,
    val kind: LedgerEntryKind,
    val title: String,
    val amountToman: Long,
    val date: Long,
    val note: String = "",
    val manualId: Long? = null,
    val isSettled: Boolean = false,
)

/**
 * دفتر حساب یک شخص با خط زمانی تازه‌ترین اول.
 *
 * [balanceToman] برای مشتری مثبت یعنی طلب ما از او و منفی یعنی
 * بدهی ما به او (بستانکاری مشتری)؛ برای تأمین‌کننده مثبت یعنی
 * بدهی ما به او و منفی یعنی طلب ما از او. [personId] خالی یعنی
 * شخص فقط با نام snapshot سندها شناخته می‌شود.
 */
data class PersonLedger(
    val personType: LedgerPersonType,
    val personId: Long?,
    val personName: String,
    val balanceToman: Long,
    val entries: List<LedgerEntry>,
) {
    /** برچسب جهت مانده: «طلب ما» یا «بدهی ما» یا «تسویه». */
    val balanceLabel: String
        get() = when {
            balanceToman == 0L -> "تسویه"
            personType == LedgerPersonType.CUSTOMER ->
                if (balanceToman > 0L) "طلب ما" else "بدهی ما"
            else -> if (balanceToman > 0L) "بدهی ما" else "طلب ما"
        }
}

/**
 * جمع دفتر همه اشخاص: [totalReceivableToman] جمع طلب‌های ما از
 * مشتری‌ها و تأمین‌کننده‌ها، [totalPayableToman] جمع بدهی‌های ما
 * به آن‌ها و [netToman] مانده خالص یعنی طلب منهای بدهی؛ هر سه
 * نامنفی‌اند جز خالص که می‌تواند منفی شود.
 */
data class LedgerTotals(
    val totalReceivableToman: Long,
    val totalPayableToman: Long,
    val netToman: Long,
)

/** محاسبه‌های دفتر حساب؛ جمع‌ها اشباع می‌شوند تا سرریز نکنند. */
object LedgerCalculator {

    /**
     * جمع طلب‌ها و بدهی‌ها جدا از هم: مانده مثبت مشتری و مانده
     * منفی تأمین‌کننده طلب ماست و برعکسش بدهی ما؛ مانده صفر هیچ
     * اثری ندارد. مانده خالص = طلب − بدهی.
     */
    fun totals(ledgers: List<PersonLedger>): LedgerTotals {
        val receivable = FinanceCalculator.saturatingSum(
            ledgers.map { ledger ->
                when (ledger.personType) {
                    LedgerPersonType.CUSTOMER ->
                        ledger.balanceToman.coerceAtLeast(0L)
                    LedgerPersonType.SUPPLIER ->
                        FinanceCalculator.saturatingSubtract(
                            0L,
                            ledger.balanceToman,
                        ).coerceAtLeast(0L)
                }
            },
        )
        val payable = FinanceCalculator.saturatingSum(
            ledgers.map { ledger ->
                when (ledger.personType) {
                    LedgerPersonType.CUSTOMER ->
                        FinanceCalculator.saturatingSubtract(
                            0L,
                            ledger.balanceToman,
                        ).coerceAtLeast(0L)
                    LedgerPersonType.SUPPLIER ->
                        ledger.balanceToman.coerceAtLeast(0L)
                }
            },
        )
        return LedgerTotals(
            totalReceivableToman = receivable,
            totalPayableToman = payable,
            netToman = FinanceCalculator.saturatingSubtract(
                receivable,
                payable,
            ),
        )
    }
}
