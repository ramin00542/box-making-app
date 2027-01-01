package ir.ramin00542.boxmaking.feature.templates.presentation.edit

/**
 * نام مشتری برای ذخیره قالب. وقتی مشتری ثبت‌شده برداشته می‌شود،
 * snapshot نام او که از قالب موجود در فرم آمده نباید متن آزاد شود؛
 * فقط متنی که کاربر خودش تازه نوشته می‌ماند. با مشتری ثبت‌شده هم
 * نام را Repository از خود مشتری snapshot می‌کند و متن فرم مبنا نیست.
 */
fun templateCustomerNameForSave(
    formCustomerName: String,
    formCustomerId: Long?,
    existingCustomerName: String?,
    existingCustomerId: Long?,
): String? {
    val trimmed = formCustomerName.trim().ifBlank { null }
    if (formCustomerId != null) return trimmed
    if (existingCustomerId != null && trimmed == existingCustomerName) {
        return null
    }
    return trimmed
}
