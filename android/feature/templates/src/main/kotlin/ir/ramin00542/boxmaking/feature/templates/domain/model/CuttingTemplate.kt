package ir.ramin00542.boxmaking.feature.templates.domain.model

import ir.ramin00542.boxmaking.core.common.BladeType

/** وضعیت قالب؛ همان مقادیر نسخه وب تا داده‌ها بین دو نسخه قابل انتقال بمانند. */
enum class TemplateStatus(val value: String, val label: String) {
    ACTIVE("active", "فعال"),
    REPAIR("repair", "در تعمیر"),
    ARCHIVED("archived", "بایگانی"),
    LOST("lost", "گم‌شده"),
    ;

    companion object {
        fun fromValue(value: String): TemplateStatus =
            entries.firstOrNull { it.value == value } ?: ACTIVE
    }
}

/** نوع‌های جعبه؛ همان فهرست نسخه وب (`BOX_TYPES`). */
val BOX_TYPES: List<String> = listOf(
    "درب‌دار",
    "کشویی",
    "کیبوردی",
    "ته‌چسبی",
    "پنجره‌دار",
    "دسته‌دار",
    "سایر",
)

/**
 * مدل دامنه قالب برش. فیلدها از `docs/DATA-MODEL.md` و مدل نسخه وب آمده‌اند.
 * اندازه‌ها میلی‌متر، هزینه ساخت تومان و تاریخ‌ها میلی‌ثانیه epoch هستند.
 */
data class CuttingTemplate(
    val id: Long = 0,
    val code: String,
    val name: String,
    val customerName: String? = null,
    val customerId: Long? = null,
    /** نام نمایشی مشتری ثبت‌شده («نام · برند») برای کارت؛ از اتصال خوانده می‌شود. */
    val customerLabel: String? = null,
    val boxType: String,
    /** نوع تیغه قالب برش؛ null یعنی ثبت نشده. */
    val bladeType: BladeType? = null,
    val status: TemplateStatus = TemplateStatus.ACTIVE,
    val lengthMm: Double? = null,
    val widthMm: Double? = null,
    val heightMm: Double? = null,
    val sheetWidthMm: Double? = null,
    val sheetHeightMm: Double? = null,
    val perSheet: Int? = null,
    val material: String? = null,
    /** ضخامت قدیمی؛ از فرم حذف شده ولی داده قالب‌های قبلی حفظ می‌شود. */
    val thicknessMm: Double? = null,
    /** چاپ و روکش قدیمی؛ از فرم حذف شده ولی داده قبلی حفظ می‌شود. */
    val printCoating: String? = null,
    /** اندازه گلاسه و مقوای خریداری‌شده (میلی‌متر). */
    val glossLengthMm: Double? = null,
    val glossWidthMm: Double? = null,
    /** از هر گلاسه چند عدد درمی‌آید. */
    val perGloss: Int? = null,
    /** سلفون دارد یا نه؛ null یعنی هنوز انتخاب نشده. */
    val hasCellophane: Boolean? = null,
    /** اندازه سلفون (میلی‌متر)؛ فقط وقتی سلفون دارد. */
    val cellophaneLengthMm: Double? = null,
    val cellophaneWidthMm: Double? = null,
    /** نوع چاپ از لیست سفارشی کاربر؛ null یعنی ثبت نشده. */
    val printType: String? = null,
    val storageLocation: String? = null,
    val madeAt: Long? = null,
    val maker: String? = null,
    val madeCost: Long? = null,
    val usageCount: Int = 0,
    val lastUsedAt: Long? = null,
    val notes: String? = null,
    val tags: String? = null,
    /** مسیر عکس قالب؛ null یعنی عکس ندارد. */
    val photoPath: String? = null,
    /** قالب ستاره‌دار کاربر برای دسترسی سریع و فیلتر «فقط ستاره‌دارها». */
    val isStarred: Boolean = false,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
) {
    /** متن ابعاد برای کارت فهرست، مثل «۲۰۰×۱۵۰×۸۰». */
    val dimensionsText: String?
        get() {
            val parts = listOfNotNull(lengthMm, widthMm, heightMm)
            if (parts.isEmpty()) return null
            val persian = "۰۱۲۳۴۵۶۷۸۹"
            return parts.joinToString("×") { value ->
                val text = if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
                text.map { ch -> if (ch.isDigit()) persian[ch - '0'] else if (ch == '.') '٫' else ch }
                    .joinToString("")
            }
        }
}

/** گزینه انتخاب مشتری ثبت‌شده در فرم قالب. */
data class CustomerOption(
    val id: Long,
    val name: String,
    val brand: String?,
) {
    val label: String get() = if (brand.isNullOrBlank()) name else "$name · $brand"
}
