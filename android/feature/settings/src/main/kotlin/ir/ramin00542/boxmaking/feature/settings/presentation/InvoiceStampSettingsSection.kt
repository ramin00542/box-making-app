package ir.ramin00542.boxmaking.feature.settings.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopPhotoField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField

/**
 * بخش مهر و امضا و توضیح ثابت فاکتور در تنظیمات و پروفایل: سه متن
 * ثابت که زیر همه سندهای خروجی (متن اشتراک، عکس و PDF) می‌آید و
 * لوگوی کارگاه که در سربرگ سند دیده می‌شود. هر تغییر همان لحظه در
 * تنظیمات ذخیره می‌شود؛ فیلد خالی یعنی آن بخش روی سند نمی‌آید.
 * عکس لوگو با همان انتخاب‌گر عکس برنامه از گالری یا فایل گرفته و در
 * حافظه داخلی برنامه کپی می‌شود و حذف و جایگزینی‌اش فایل قبلی را هم
 * پاک می‌کند، چون تغییر تنظیمات قطعی و فوری است.
 */
@Composable
internal fun InvoiceStampSettingsSection(
    settings: AppSettings,
    onStampTextChange: (String) -> Unit,
    onSignatureTextChange: (String) -> Unit,
    onInvoiceFooterTextChange: (String) -> Unit,
    onWorkshopLogoPathChange: (String?) -> Unit,
) {
    // بدون کلید، مثل بقیه فیلدهای تنظیمات: اگر با هر حرف از تنظیمات
    // بازسازی شود نشانگر می‌پرد؛ مقدار اولیه از تنظیمات ذخیره‌شده است
    // و ماندگارند تا مرگ پروسه متن نیمه‌کاره را برگرداند.
    var stampText by rememberSaveable { mutableStateOf(settings.stampText) }
    var signatureText by rememberSaveable {
        mutableStateOf(settings.signatureText)
    }
    var invoiceFooterText by rememberSaveable {
        mutableStateOf(settings.invoiceFooterText)
    }
    FormSection(title = "مهر و امضا و توضیح ثابت فاکتور") {
        WorkshopTextField(
            label = "متن مهر",
            value = stampText,
            placeholder = "مثل نام کارگاه و شماره تماس…",
            helper = "زیر فاکتور خروجی با عنوان «مهر» می‌آید؛ خالی یعنی ندارد",
            singleLine = false,
            minLines = 2,
            onValueChange = { value ->
                stampText = value
                onStampTextChange(value)
            },
        )
        WorkshopTextField(
            label = "متن امضا",
            value = signatureText,
            placeholder = "مثل نام صادرکننده…",
            helper = "زیر فاکتور خروجی با عنوان «امضا» می‌آید؛ خالی یعنی ندارد",
            singleLine = false,
            minLines = 2,
            onValueChange = { value ->
                signatureText = value
                onSignatureTextChange(value)
            },
        )
        WorkshopTextField(
            label = "توضیح ثابت زیر فاکتور",
            value = invoiceFooterText,
            placeholder = "مثل شرایط پرداخت و تحویل…",
            helper = "زیر همه فاکتورهای خروجی می‌آید؛ جدا از توضیحات " +
                "چاپی هر سند است و خالی یعنی ندارد",
            singleLine = false,
            minLines = 3,
            onValueChange = { value ->
                invoiceFooterText = value
                onInvoiceFooterTextChange(value)
            },
        )
        WorkshopPhotoField(
            label = "لوگوی کارگاه",
            photoPath = settings.workshopLogoPath,
            directoryName = "workshop-logo",
            helper = "لوگو از گالری یا فایل انتخاب می‌شود و داخل برنامه " +
                "نگه داشته می‌شود؛ در سربرگ سند فاکتور دیده می‌شود و " +
                "حداکثر ۱۰ مگابایت است.",
            onPhotoPathChange = onWorkshopLogoPathChange,
        )
    }
}
