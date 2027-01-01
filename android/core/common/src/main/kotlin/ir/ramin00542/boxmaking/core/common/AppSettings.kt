package ir.ramin00542.boxmaking.core.common

import kotlinx.coroutines.flow.StateFlow

/** حالت تم برنامه؛ انتخاب کاربر در تنظیمات ذخیره می‌شود. */
enum class ThemeMode(val value: String, val label: String) {
    SYSTEM("system", "پیروی از سیستم"),
    LIGHT("light", "روشن"),
    DARK("dark", "تیره"),
    ;

    companion object {
        fun fromValue(value: String?): ThemeMode =
            entries.firstOrNull { it.value == value } ?: SYSTEM
    }
}

/**
 * واحد نمایش و ورودی پول. مبلغ ذخیره‌شده در دیتابیس همیشه تومان صحیح است
 * تا داده موجود خراب نشود؛ ریال فقط هنگام نمایش و ورودی تبدیل می‌شود.
 */
enum class CurrencyUnit(val value: String, val label: String) {
    TOMAN("toman", "تومان"),
    RIAL("rial", "ریال"),
    ;

    companion object {
        fun fromValue(value: String?): CurrencyUnit =
            entries.firstOrNull { it.value == value } ?: TOMAN
    }
}

/** نوع تیغه قالب برش بر اساس ضخامت؛ مقدار ذخیره‌شده در دیتابیس [value] است. */
enum class BladeType(val value: String, val label: String, val thicknessMm: Double) {
    PT_1("1pt", "۱ پوینت (۰٫۳۵ میلی‌متر)", 0.35),
    PT_1_5("1.5pt", "۱٫۵ پوینت (۰٫۵۳ میلی‌متر)", 0.53),
    PT_2("2pt", "۲ پوینت (۰٫۷۱ میلی‌متر)", 0.71),
    PT_3("3pt", "۳ پوینت (۱٫۰۵ میلی‌متر)", 1.05),
    PT_4("4pt", "۴ پوینت (۱٫۴۱ میلی‌متر)", 1.41),
    ;

    companion object {
        fun fromValue(value: String?): BladeType? =
            entries.firstOrNull { it.value == value }
    }
}

/** نمای فهرست فاکتورها؛ انتخاب کاربر ماندگار ذخیره می‌شود. */
enum class InvoiceListMode(val value: String) {
    FOLDERS("folders"),
    ALL_CARDS("all_cards"),
    ;

    companion object {
        fun fromValue(value: String?): InvoiceListMode =
            entries.firstOrNull { it.value == value } ?: FOLDERS
    }
}

/** تنظیمات ماندگار برنامه که روی گوشی ذخیره می‌شود. */
data class AppSettings(
    val workshopName: String = "",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    /**
     * رنگ تأکید انتخابی کاربر به صورت ARGB؛ پیش‌فرض لیمویی برنامه
     * است و نسخه خوانای هر تم از آن مشتق می‌شود (AccentColor.kt).
     */
    val accentColorArgb: Long = DEFAULT_ACCENT_ARGB,
    val currencyUnit: CurrencyUnit = CurrencyUnit.TOMAN,
    /**
     * نوشتن مبلغ به حروف زیر مبلغ‌ها (مثل «۵۰ میلیون و ۵۲۰ هزار
     * تومان»)؛ پیش‌فرض روشن است تا کاربر موجود هم آن را ببیند.
     */
    val showAmountInWords: Boolean = true,
    /**
     * واحد حروف مبلغ، جدا از واحد نمایش و ورودی پول؛ پیش‌فرض تومان
     * است حتی اگر واحد پول برنامه ریال باشد.
     */
    val amountWordsUnit: CurrencyUnit = CurrencyUnit.TOMAN,
    val defaultBladeType: BladeType? = null,
    /** توضیحات پیش‌فرضی که در سند تازه از اول نوشته شده است. */
    val defaultInvoiceNotes: String = "",
    val workshopPhone: String = "",
    val workshopAddress: String = "",
    /** نمایش تلفن و نشانی کارگاه در پیش‌نمایش و چاپ فاکتور. */
    val showWorkshopContactOnInvoice: Boolean = true,
    /**
     * هدف سود خالص ماه جاری شمسی، به تومان صحیح ذخیره می‌شود و نمایشش
     * با واحد جاری است. صفر یعنی هدف تنظیم نشده است.
     */
    val monthlyGoalToman: Long = 0,
    /**
     * ارسال متن سند همراه عکس و PDF و فایل اکسل؛ خاموش یعنی فایل تنها
     * ارسال می‌شود و مدل «متن» همیشه متن است. انتخاب کاربر ماندگار است.
     */
    val shareInvoiceTextWithFile: Boolean = false,
    /** متن مهر کارگاه؛ زیر سند فاکتور خروجی می‌آید و خالی یعنی ندارد. */
    val stampText: String = "",
    /** متن امضای صادرکننده؛ زیر سند فاکتور خروجی می‌آید و خالی یعنی ندارد. */
    val signatureText: String = "",
    /**
     * توضیح ثابت زیر همه فاکتورهای خروجی (مثل شرایط پرداخت و تحویل)؛
     * جدا از توضیحات چاپی هر سند است و خالی یعنی ندارد.
     */
    val invoiceFooterText: String = "",
    /**
     * مسیر عکس لوگوی کارگاه در حافظه داخلی برنامه؛ null یعنی لوگو
     * ندارد و سربرگ سند همان حرف اول نام کارگاه را نشان می‌دهد.
     */
    val workshopLogoPath: String? = null,
    /** کلید «پوشه‌ها / همه کارت‌ها» در فهرست فاکتورها. */
    val invoiceListMode: InvoiceListMode = InvoiceListMode.FOLDERS,
)

/**
 * قرارداد خواندن و نوشتن تنظیمات. پیاده‌سازی در ماژول تنظیمات است و
 * بقیه ماژول‌ها فقط همین قرارداد مشترک را می‌بینند.
 */
interface SettingsRepository {
    val settings: StateFlow<AppSettings>
    fun update(transform: (AppSettings) -> AppSettings)
}
