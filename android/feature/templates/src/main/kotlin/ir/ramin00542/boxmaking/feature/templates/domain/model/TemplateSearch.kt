package ir.ramin00542.boxmaking.feature.templates.domain.model

import java.util.Locale

private val TEMPLATE_WHITESPACE_REGEX = Regex("\\s+")

/**
 * نرمال‌سازی متن جستجوی قالب برای فارسی روزمره کارگاه: «ي/ك» عربی با
 * «ی/ک» فارسی یکی می‌شود، رقم فارسی و عربی به لاتین برمی‌گردد تا کد
 * قالب با رقم فارسی پیدا شود، جداکننده اعشاری فارسی نقطه می‌شود و
 * فاصله و نیم‌فاصله تفاوتی ندارند. داده ذخیره‌شده دست نمی‌خورد؛ فقط
 * دو طرف مقایسه جستجو نرمال می‌شوند.
 */
fun normalizeTemplateSearchText(raw: String): String {
    val persianDigits = "۰۱۲۳۴۵۶۷۸۹"
    val arabicDigits = "٠١٢٣٤٥٦٧٨٩"
    val builder = StringBuilder(raw.length)
    for (ch in raw.trim().lowercase(Locale.ROOT)) {
        when {
            ch in persianDigits -> builder.append(persianDigits.indexOf(ch))
            ch in arabicDigits -> builder.append(arabicDigits.indexOf(ch))
            ch == 'ي' || ch == 'ى' || ch == 'ئ' -> builder.append('ی')
            ch == 'ك' -> builder.append('ک')
            ch == 'ة' -> builder.append('ه')
            ch == 'ؤ' -> builder.append('و')
            ch == 'إ' || ch == 'أ' || ch == 'آ' || ch == 'ٱ' ->
                builder.append('ا')
            ch == '٫' -> builder.append('.')
            ch == '٬' || ch == ',' -> Unit
            // نیم‌فاصله و فاصله یکی‌اند: «درب‌دار» با «درب دار» پیدا می‌شود.
            ch == '\u200C' || ch.isWhitespace() -> builder.append(' ')
            // کشیدگی و اعراب عربی در نام‌ها جستجو را خراب نمی‌کند.
            ch == 'ـ' || ch in '\u064B'..'\u0652' || ch == '\u0670' -> Unit
            ch == '×' || ch == '*' -> builder.append('x')
            else -> builder.append(ch)
        }
    }
    return builder.toString().replace(TEMPLATE_WHITESPACE_REGEX, " ").trim()
}

/** متن عدد اندازه برای جستجو، بدون صفر اضافی انتهای اعشار. */
private fun Double.searchText(): String =
    if (this % 1.0 == 0.0) {
        toLong().toString()
    } else {
        toString().trimEnd('0').trimEnd('.')
    }

/**
 * تطبیق جستجوی قالب روی کد، نام، مشتری و برندش، موبایل مشتری، نوع،
 * ابعاد (تکی و ترکیبی و اعشاری)، محل، برچسب، جنس و سازنده. هر واژه
 * جستجو باید جایی پیدا شود تا جستجوی چندواژه‌ای دقیق‌تر شود.
 */
fun templateMatchesSearch(
    template: CuttingTemplate,
    query: String,
    customerMobile: String? = null,
): Boolean {
    val normalizedQuery = normalizeTemplateSearchText(query)
    if (normalizedQuery.isBlank()) return true

    val dimensions = listOfNotNull(
        template.lengthMm,
        template.widthMm,
        template.heightMm,
    )
    val fields = listOfNotNull(
        template.code,
        template.name,
        template.customerName,
        template.customerLabel,
        customerMobile,
        template.boxType,
        template.status.label,
        template.bladeType?.label,
        template.storageLocation,
        template.tags,
        template.material,
        template.printCoating,
        template.printType,
        template.maker,
        template.perSheet?.toString(),
        template.usageCount.toString(),
        dimensions.joinToString("x") { it.searchText() }
            .takeIf { dimensions.isNotEmpty() },
        listOfNotNull(template.sheetWidthMm, template.sheetHeightMm)
            .joinToString("x") { it.searchText() }
            .takeIf { it.isNotBlank() },
    ) + dimensions.map { it.searchText() } +
        listOfNotNull(template.thicknessMm).map { it.searchText() }

    val normalizedFields = fields.map { normalizeTemplateSearchText(it) }
    return normalizedQuery.split(' ').all { token ->
        normalizedFields.any { field -> token in field } ||
            // «12.50» همان بعد ۱۲٫۵ است، هرچند متن ذخیره‌شده صفر آخر ندارد.
            token.toDoubleOrNull()?.let { number ->
                dimensions.any { it == number } ||
                    template.thicknessMm == number
            } == true
    }
}
