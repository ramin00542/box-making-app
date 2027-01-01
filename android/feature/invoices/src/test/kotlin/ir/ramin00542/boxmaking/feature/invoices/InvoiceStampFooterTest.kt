package ir.ramin00542.boxmaking.feature.invoices

import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceItem
import ir.ramin00542.boxmaking.feature.invoices.presentation.preview.invoiceShareText
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.INVOICE_DOCUMENT_FOOTER
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceCsvText
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceStampSignatureFooter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * مهر و امضا و توضیح ثابت زیر سند خروجی: ترتیب و عنوان‌ها از یک
 * فهرست مشترک، متن خالی بخش نمی‌سازد و متن اشتراک و فایل اکسل هر سه
 * را زیر سند و پیش از پانویس برنامه می‌آورند.
 */
class InvoiceStampFooterTest {

    private val invoice = Invoice(
        number = "1001",
        customerName = "مشتری نمونه",
        issuedAt = 1_700_000_000_000,
        items = listOf(
            InvoiceItem(
                description = "جعبه نمونه",
                quantity = 1,
                unitPrice = 100_000,
            ),
        ),
        subtotal = 100_000,
        total = 100_000,
    )

    private val settings = AppSettings(
        workshopName = "کارگاه نمونه",
        stampText = "کارگاه جعبه‌سازی نمونه",
        signatureText = "مدیر کارگاه",
        invoiceFooterText = "پرداخت هنگام تحویل است.",
        workshopLogoPath = "/data/workshop-logo/logo.png",
    )

    @Test
    fun `ترتیب بخش های ثابت توضیح ثابت مهر و امضاست`() {
        val entries = invoiceStampSignatureFooter(settings)
        assertEquals(
            listOf("توضیح ثابت", "مهر", "امضا"),
            entries.map { it.label },
        )
        assertEquals(
            listOf(
                "پرداخت هنگام تحویل است.",
                "کارگاه جعبه‌سازی نمونه",
                "مدیر کارگاه",
            ),
            entries.map { it.text },
        )
    }

    @Test
    fun `متن خالی یا فقط فاصله بخش ثابت نمی سازد`() {
        assertTrue(invoiceStampSignatureFooter(AppSettings()).isEmpty())
        val onlyStamp = invoiceStampSignatureFooter(
            AppSettings(stampText = "  مهر نمونه  ", signatureText = "   "),
        )
        assertEquals(1, onlyStamp.size)
        assertEquals("مهر", onlyStamp.first().label)
        // فاصله‌های دو سر متن تنظیم‌شده در خروجی نمی‌آید.
        assertEquals("مهر نمونه", onlyStamp.first().text)
    }

    @Test
    fun `متن اشتراک توضیح ثابت و مهر و امضا را زیر سند می آورد`() {
        val text = invoiceShareText(invoice, settings, CurrencyUnit.TOMAN)
        assertTrue(text.contains("توضیح ثابت: پرداخت هنگام تحویل است."))
        assertTrue(text.contains("مهر: کارگاه جعبه‌سازی نمونه"))
        assertTrue(text.contains("امضا: مدیر کارگاه"))
        // هر سه پیش از پانویس خود برنامه و به همان ترتیب‌اند.
        assertTrue(
            text.indexOf("توضیح ثابت:") < text.indexOf("مهر:"),
        )
        assertTrue(text.indexOf("مهر:") < text.indexOf("امضا:"))
        assertTrue(
            text.indexOf("امضا:") <
                text.indexOf(INVOICE_DOCUMENT_FOOTER),
        )
        // بدون تنظیم، متن اشتراک بخش ثابت تازه‌ای ندارد.
        val plain = invoiceShareText(
            invoice,
            AppSettings(workshopName = "کارگاه نمونه"),
            CurrencyUnit.TOMAN,
        )
        assertFalse(plain.contains("توضیح ثابت:"))
        assertFalse(plain.contains("مهر:"))
        assertFalse(plain.contains("امضا:"))
    }

    @Test
    fun `فایل اکسل توضیح ثابت و مهر و امضا را زیر سند می آورد`() {
        val csv = invoiceCsvText(invoice, settings, CurrencyUnit.TOMAN)
        assertTrue(csv.contains("توضیح ثابت,پرداخت هنگام تحویل است."))
        assertTrue(csv.contains("مهر,کارگاه جعبه‌سازی نمونه"))
        assertTrue(csv.contains("امضا,مدیر کارگاه"))
    }

    @Test
    fun `پیش فرض تنظیمات مهر و امضا و توضیح و لوگو خالی است`() {
        val defaults = AppSettings()
        assertEquals("", defaults.stampText)
        assertEquals("", defaults.signatureText)
        assertEquals("", defaults.invoiceFooterText)
        assertEquals(null, defaults.workshopLogoPath)
    }
}
