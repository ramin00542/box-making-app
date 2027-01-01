package ir.ramin00542.boxmaking.feature.customers.presentation

import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.toMoneyText

/** مشتری مانده یا بستانکاری دارد و حذفش تأیید دوم می‌خواهد؟ */
fun customerNeedsSecondDeleteConfirm(
    balanceToman: Long,
    availableCreditToman: Long,
): Boolean = balanceToman != 0L || availableCreditToman > 0L

/**
 * پیام گفت‌وگوی حذف مشتری با مانده و بستانکاری روشن. حذف بسته نیست؛
 * قالب و فاکتور حذف نمی‌شوند و فقط اتصالشان جدا می‌شود، ولی با مانده
 * یا بستانکاری هشدار روشن و تأیید دوم لازم است تا حساب بی‌صدا گم نشود.
 */
fun customerDeleteMessage(
    balanceToman: Long,
    availableCreditToman: Long,
    unit: CurrencyUnit,
    secondConfirm: Boolean = false,
): String {
    val account = when {
        balanceToman > 0L ->
            "مانده حساب مشتری ${balanceToman.toMoneyText(unit)} است."
        balanceToman < 0L ->
            "بستانکاری حساب مشتری ${(-balanceToman).toMoneyText(unit)} است."
        else -> "مشتری مانده‌ای ندارد."
    }
    val credit = if (availableCreditToman > 0L) {
        " بستانکاری قابل اعمال او ${availableCreditToman.toMoneyText(unit)} است."
    } else {
        ""
    }
    val warning = if (
        customerNeedsSecondDeleteConfirm(balanceToman, availableCreditToman)
    ) {
        if (secondConfirm) {
            " هشدار: با حذف مشتری اتصال فاکتورهایش جدا می‌شود و این " +
                "مانده یا بستانکاری دیگر در حساب مشتری دیده نمی‌شود. " +
                "اگر مطمئنی، دوباره تأیید کن."
        } else {
            " هشدار: این مشتری مانده یا بستانکاری دارد و حذفش تأیید دوم می‌خواهد."
        }
    } else {
        ""
    }
    return "این مشتری حذف می‌شود؛ قالب‌ها و فاکتورهایش حذف نمی‌شوند و " +
        "فقط اتصالشان جدا می‌شود. $account$credit$warning"
}
