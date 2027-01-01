package ir.ramin00542.boxmaking.feature.invoices.domain.model

/**
 * پوشه فاکتورها با نام دلخواه کاربر، مثل «مشتری ۱»؛ فاکتورهای آن
 * مشتری داخل پوشه می‌نشینند تا بخش فاکتورها مرتب باشد.
 * [invoiceCount] شمار فاکتورهای داخل پوشه است و هنگام خواندن از
 * دیتابیس پر می‌شود. حذف پوشه فاکتور را حذف نمی‌کند؛ فاکتور بدون
 * پوشه می‌شود.
 */
data class InvoiceFolder(
    val id: Long = 0,
    val name: String,
    val createdAt: Long = 0,
    val invoiceCount: Int = 0,
)

/** انتخاب نمای فهرست فاکتورها: همه، بدون پوشه، یا یک پوشه مشخص. */
sealed interface InvoiceFolderSelection {
    /** همه فاکتورها، با پوشه و بدون پوشه. */
    data object All : InvoiceFolderSelection

    /** فقط فاکتورهایی که داخل هیچ پوشه‌ای نیستند. */
    data object NoFolder : InvoiceFolderSelection

    /** فقط فاکتورهای همین پوشه. */
    data class Folder(val folderId: Long) : InvoiceFolderSelection
}

/**
 * نام پوشه تمیز: فاصله‌های اضافه اول و آخر و میان کلمه‌ها یکی
 * می‌شود تا « مشتری  ۱ » و «مشتری ۱» یک نام شمرده شوند.
 */
fun normalizeInvoiceFolderName(name: String): String =
    name.trim().replace(Regex("\\s+"), " ")

/**
 * خطای نام پوشه تازه یا ویرایش‌شده؛ null یعنی نام درست است.
 * نام خالی و نام تکراری (بدون حساسیت به بزرگی حروف لاتین و
 * فاصله‌های اضافه) خطای روشن فارسی می‌گیرد. هنگام تغییر نام،
 * خود پوشه با [excludeFolderId] از تکراری‌بودن کنار می‌رود.
 */
fun invoiceFolderNameError(
    name: String,
    existing: List<InvoiceFolder>,
    excludeFolderId: Long? = null,
): String? {
    val cleaned = normalizeInvoiceFolderName(name)
    if (cleaned.isEmpty()) return "نام پوشه را وارد کن."
    val duplicate = existing.any { folder ->
        folder.id != excludeFolderId &&
            normalizeInvoiceFolderName(folder.name)
                .equals(cleaned, ignoreCase = true)
    }
    return if (duplicate) {
        "پوشه‌ای با نام «$cleaned» هست؛ نام دیگری انتخاب کن."
    } else {
        null
    }
}

/** فاکتور با انتخاب پوشه نمای فهرست جور است؟ */
fun Invoice.matchesFolderSelection(
    selection: InvoiceFolderSelection,
): Boolean = when (selection) {
    InvoiceFolderSelection.All -> true
    InvoiceFolderSelection.NoFolder -> folderId == null
    is InvoiceFolderSelection.Folder -> folderId == selection.folderId
}

/**
 * اعمال انتخاب پوشه روی فهرست خوانده‌شده، بدون تغییر کوئری
 * دیتابیس؛ با جستجو و فیلترهای موجود ترکیب می‌شود.
 */
fun List<InvoiceListItem>.filterByFolderSelection(
    selection: InvoiceFolderSelection,
): List<InvoiceListItem> =
    if (selection == InvoiceFolderSelection.All) {
        this
    } else {
        filter { it.invoice.matchesFolderSelection(selection) }
    }

/** شمار فاکتورهای بدون پوشه در فهرست خوانده‌شده. */
fun List<InvoiceListItem>.countWithoutFolder(): Int =
    count { it.invoice.folderId == null }
