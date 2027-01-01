package ir.ramin00542.boxmaking.feature.invoices.domain.model

import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.isMillisDayBefore
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.common.toPersianDigits

/**
 * متن هزینه اضافی قدیمی فرم هنگام بارگذاری سند: وقتی ردیف‌های هزینه
 * چندگانه (یا ردیف ساخته‌شده از هزینه قدیمی) در فرم هست، فیلد قدیمی
 * خالی می‌ماند تا حذف همه ردیف‌ها هزینه را واقعاً حذف کند و مقدار
 * قدیمی از پشت ردیف‌ها برنگردد.
 */
fun invoiceExtraFeeFormText(
    extraFeeToman: Long,
    hasExtraChargeRows: Boolean,
    unit: CurrencyUnit,
): String = if (hasExtraChargeRows || extraFeeToman == 0L) {
    ""
} else {
    extraFeeToman.toMoneyInputText(unit)
}

/**
 * سررسید از روز صدور قبل‌تر است؟ مقایسه روزانه است: سررسید امروز با
 * صدور امروز خطا نیست، هر ساعتی که باشند.
 */
fun isDueDayBeforeIssuedDay(dueAt: Long?, issuedAt: Long): Boolean =
    dueAt != null && isMillisDayBefore(dueAt, issuedAt)

/**
 * خطای سررسیدِ سند موجودی که تاریخ‌هایش دست نخورده‌اند نباید ویرایش
 * را قفل کند؛ مثل پیش‌فاکتوری که با سررسید گذشته صادر شده و تاریخ
 * صدورش امروز شده است. تغییر هرکدام از دو تاریخ یعنی بررسی عادی.
 */
fun isUnchangedLegacyDueDate(
    dueAt: Long?,
    issuedAt: Long,
    existing: Invoice?,
): Boolean = existing != null &&
    dueAt == existing.dueAt &&
    issuedAt == existing.issuedAt &&
    isDueDayBeforeIssuedDay(dueAt, issuedAt)

/**
 * نگاشت خطای اعتبارسنجی ردیف‌ها از ایندکس فهرست فیلترشده (ردیف‌های
 * خالی فرم کنار رفته‌اند) به ایندکس همان ردیف در فرم، تا خطا روی
 * ردیف درست بنشیند و شماره ردیف در پیام هم شماره فرم باشد.
 * [itemFormIndices] و [extraChargeFormIndices] به ترتیب ردیف‌های
 * نگه‌داشته‌شده، ایندکس فرمی هرکدام است.
 */
fun remapInvoiceRowErrors(
    errors: Map<String, String>,
    itemFormIndices: List<Int>,
    extraChargeFormIndices: List<Int>,
): Map<String, String> = errors.mapKeys { (key, message) ->
    remapRowKey(key, "item-", itemFormIndices) ?:
        remapRowKey(key, "extraCharge-", extraChargeFormIndices) ?: key
}.mapValues { (key, message) ->
    val formIndex = when {
        key.startsWith("item-") -> key.removePrefix("item-").toIntOrNull()
        key.startsWith("extraCharge-") ->
            key.removePrefix("extraCharge-").toIntOrNull()
        else -> null
    } ?: return@mapValues message
    // شماره ردیف در پیام اعتبارسنجی فارسی است؛ با شماره فرم جایگزین می‌شود.
    message.replace(
        Regex("""(ردیف|هزینه اضافی) [۰-۹0-9]+"""),
        "$1 ${(formIndex + 1).toString().toPersianDigits()}",
    )
}

private fun remapRowKey(
    key: String,
    prefix: String,
    formIndices: List<Int>,
): String? {
    if (!key.startsWith(prefix)) return null
    val filteredIndex = key.removePrefix(prefix).toIntOrNull() ?: return null
    val formIndex = formIndices.getOrNull(filteredIndex) ?: return null
    return "$prefix$formIndex"
}
