package ir.ramin00542.boxmaking.feature.settings.data

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.BladeType
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.InvoiceListMode
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.core.common.ThemeMode
import ir.ramin00542.boxmaking.core.common.DEFAULT_ACCENT_ARGB
import ir.ramin00542.boxmaking.core.common.normalizeAccentArgb
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ذخیره تنظیمات در SharedPreferences گوشی؛ هر تغییر همان لحظه ذخیره و
 * در [settings] منتشر می‌شود تا تم و واحد پول همه صفحه‌ها عوض شود.
 */
@Singleton
class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext context: Context,
) : SettingsRepository {

    private val preferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(read())
    override val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun read(): AppSettings = AppSettings(
        workshopName = preferences.getString(KEY_WORKSHOP_NAME, "").orEmpty(),
        themeMode = ThemeMode.fromValue(preferences.getString(KEY_THEME, null)),
        // رنگ تأکید ذخیره‌شده؛ نبودنش یعنی لیمویی پیش‌فرض و آلفایش
        // همیشه کامل می‌شود تا مقدار قدیمی یا خراب رنگ شفاف نسازد.
        accentColorArgb = normalizeAccentArgb(
            preferences.getLong(KEY_ACCENT_COLOR, DEFAULT_ACCENT_ARGB),
        ),
        currencyUnit = CurrencyUnit.fromValue(
            preferences.getString(KEY_CURRENCY, null),
        ),
        // نبودن کلید یعنی کاربر موجود: حروف مبلغ روشن و با تومان.
        showAmountInWords =
            preferences.getBoolean(KEY_SHOW_AMOUNT_IN_WORDS, true),
        amountWordsUnit = CurrencyUnit.fromValue(
            preferences.getString(KEY_AMOUNT_WORDS_UNIT, null),
        ),
        defaultBladeType = BladeType.fromValue(
            preferences.getString(KEY_DEFAULT_BLADE, null),
        ),
        defaultInvoiceNotes =
            preferences.getString(KEY_DEFAULT_INVOICE_NOTES, "").orEmpty(),
        workshopPhone = preferences.getString(KEY_WORKSHOP_PHONE, "").orEmpty(),
        workshopAddress =
            preferences.getString(KEY_WORKSHOP_ADDRESS, "").orEmpty(),
        showWorkshopContactOnInvoice =
            preferences.getBoolean(KEY_SHOW_WORKSHOP_CONTACT, true),
        // هدف منفی معنا ندارد؛ مقدار خراب یا قدیمی صفر (تنظیم‌نشده) می‌شود.
        monthlyGoalToman =
            preferences.getLong(KEY_MONTHLY_GOAL, 0L).coerceAtLeast(0L),
        shareInvoiceTextWithFile =
            preferences.getBoolean(KEY_SHARE_TEXT_WITH_FILE, false),
        stampText = preferences.getString(KEY_STAMP_TEXT, "").orEmpty(),
        signatureText =
            preferences.getString(KEY_SIGNATURE_TEXT, "").orEmpty(),
        invoiceFooterText =
            preferences.getString(KEY_INVOICE_FOOTER_TEXT, "").orEmpty(),
        // مسیر خالی یعنی لوگو ندارد؛ مقدار خراب قدیمی لوگوی خالی نمی‌سازد.
        workshopLogoPath = preferences.getString(KEY_WORKSHOP_LOGO_PATH, null)
            ?.takeIf { it.isNotBlank() },
        invoiceListMode = InvoiceListMode.fromValue(
            preferences.getString(KEY_INVOICE_LIST_MODE, null),
        ),
    )

    override fun update(transform: (AppSettings) -> AppSettings) {
        _settings.update { current ->
            val next = transform(current)
            preferences.edit()
                .putString(KEY_WORKSHOP_NAME, next.workshopName)
                .putString(KEY_THEME, next.themeMode.value)
                .putLong(KEY_ACCENT_COLOR, normalizeAccentArgb(next.accentColorArgb))
                .putString(KEY_CURRENCY, next.currencyUnit.value)
                .putBoolean(KEY_SHOW_AMOUNT_IN_WORDS, next.showAmountInWords)
                .putString(KEY_AMOUNT_WORDS_UNIT, next.amountWordsUnit.value)
                .putString(KEY_DEFAULT_BLADE, next.defaultBladeType?.value)
                .putString(KEY_DEFAULT_INVOICE_NOTES, next.defaultInvoiceNotes)
                .putString(KEY_WORKSHOP_PHONE, next.workshopPhone)
                .putString(KEY_WORKSHOP_ADDRESS, next.workshopAddress)
                .putBoolean(
                    KEY_SHOW_WORKSHOP_CONTACT,
                    next.showWorkshopContactOnInvoice,
                )
                .putLong(KEY_MONTHLY_GOAL, next.monthlyGoalToman.coerceAtLeast(0L))
                .putBoolean(
                    KEY_SHARE_TEXT_WITH_FILE,
                    next.shareInvoiceTextWithFile,
                )
                .putString(KEY_STAMP_TEXT, next.stampText)
                .putString(KEY_SIGNATURE_TEXT, next.signatureText)
                .putString(KEY_INVOICE_FOOTER_TEXT, next.invoiceFooterText)
                .putString(
                    KEY_WORKSHOP_LOGO_PATH,
                    next.workshopLogoPath?.takeIf { it.isNotBlank() },
                )
                .putString(KEY_INVOICE_LIST_MODE, next.invoiceListMode.value)
                .apply()
            next
        }
    }

    private companion object {
        const val PREFERENCES_NAME = "box-making-settings"
        const val KEY_WORKSHOP_NAME = "workshop_name"
        const val KEY_THEME = "theme_mode"
        const val KEY_ACCENT_COLOR = "accent_color_argb"
        const val KEY_CURRENCY = "currency_unit"
        const val KEY_SHOW_AMOUNT_IN_WORDS = "show_amount_in_words"
        const val KEY_AMOUNT_WORDS_UNIT = "amount_words_unit"
        const val KEY_DEFAULT_BLADE = "default_blade_type"
        const val KEY_DEFAULT_INVOICE_NOTES = "default_invoice_notes"
        const val KEY_WORKSHOP_PHONE = "workshop_phone"
        const val KEY_WORKSHOP_ADDRESS = "workshop_address"
        const val KEY_SHOW_WORKSHOP_CONTACT = "show_workshop_contact_on_invoice"
        const val KEY_MONTHLY_GOAL = "monthly_goal_toman"
        const val KEY_SHARE_TEXT_WITH_FILE = "share_invoice_text_with_file"
        const val KEY_STAMP_TEXT = "stamp_text"
        const val KEY_SIGNATURE_TEXT = "signature_text"
        const val KEY_INVOICE_FOOTER_TEXT = "invoice_footer_text"
        const val KEY_WORKSHOP_LOGO_PATH = "workshop_logo_path"
        const val KEY_INVOICE_LIST_MODE = "invoice_list_mode"
    }
}

@Module
@InstallIn(SingletonComponent::class)
object SettingsModule {

    @Provides
    @Singleton
    fun provideSettingsRepository(
        impl: SettingsRepositoryImpl,
    ): SettingsRepository = impl
}
