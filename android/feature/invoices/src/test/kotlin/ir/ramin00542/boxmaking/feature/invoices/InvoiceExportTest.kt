package ir.ramin00542.boxmaking.feature.invoices

import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceShareFormat
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceCsvText
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceDocumentTitle
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceShareFileName
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceShareIncludesText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * خروجی اکسل و نام فایل سند: BOM یونیکد برای فارسی اکسل، ستون‌های ردیف
 * و جمع‌ها با عدد خام، گریز ویرگول و گیومه، توضیحات چاپی هست و یادداشت
 * داخلی هرگز نیست.
 */
class InvoiceExportTest {

    private val proforma = Invoice(
        number = "1001",
        type = InvoiceType.PROFORMA,
        status = InvoiceStatus.ISSUED,
        issuedAt = 1_700_000_000_000,
        customerName = "مشتری نمونه",
        items = listOf(
            InvoiceItem(
                description = "جعبه \"ویژه\", بزرگ",
                quantity = 10,
                unitPrice = 100_000,
                unitDiscountValue = 10_000,
            ),
            InvoiceItem(description = "کارتن", quantity = 2, unitPrice = 50_000),
        ),
        subtotal = 1_000_000,
        discount = 50_000,
        extraFee = 30_000,
        extraFeeLabel = "بسته‌بندی",
        vatEnabled = true,
        vatAmount = 98_000,
        total = 1_078_000,
        paidAmount = 78_000,
        notes = "یادداشت داخلی محرمانه",
        printNotes = "توضیحات چاپی نمونه",
    )

    private val settings = AppSettings(
        workshopName = "کارگاه نمونه",
        workshopPhone = "09121111111",
        workshopAddress = "نشانی نمونه",
        showWorkshopContactOnInvoice = true,
    )

    @Test
    fun csvStartsWithBomAndHasRowsAndTotals() {
        val csv = invoiceCsvText(proforma, settings, CurrencyUnit.TOMAN)
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("سند,پیش‌فاکتور"))
        assertTrue(csv.contains("شماره سند,1001"))
        assertTrue(csv.contains("مشتری,مشتری نمونه"))
        assertTrue(
            csv.contains(
                "ردیف,شرح,تعداد,واحد,قیمت واحد (تومان)," +
                    "تخفیف واحد (تومان),فی پس از تخفیف (تومان),جمع ردیف (تومان)",
            ),
        )
        // شرح دارای گیومه و ویرگول داخل گیومه می‌رود و گیومه‌اش دوتا می‌شود.
        assertTrue(csv.contains("1,\"جعبه \"\"ویژه\"\", بزرگ\",10,عدد,100000,10000,90000,900000"))
        assertTrue(csv.contains("2,کارتن,2,عدد,50000,0,50000,100000"))
        assertTrue(csv.contains("جمع ردیف‌ها,1000000"))
        assertTrue(csv.contains("تخفیف,50000"))
        assertTrue(csv.contains("بسته‌بندی,30000"))
        assertTrue(csv.contains("مالیات بر ارزش افزوده (۱۰٪),98000"))
        assertTrue(csv.contains("جمع کل,1078000"))
        assertTrue(csv.contains("پرداخت‌شده,78000"))
        assertTrue(csv.contains("مانده,1000000"))
        assertTrue(csv.contains("توضیحات,توضیحات چاپی نمونه"))
        assertFalse(csv.contains("یادداشت داخلی محرمانه"))
    }

    @Test
    fun csvHonoursContactToggleAndRialUnit() {
        val csv = invoiceCsvText(
            proforma,
            settings.copy(showWorkshopContactOnInvoice = false),
            CurrencyUnit.RIAL,
        )
        assertTrue(csv.contains("کارگاه,کارگاه نمونه"))
        assertFalse(csv.contains("09121111111"))
        assertFalse(csv.contains("نشانی نمونه"))
        assertTrue(csv.contains("قیمت واحد (ریال)"))
        assertTrue(csv.contains("جمع کل,10780000"))
    }

    @Test
    fun fileNameHasPersianTypeAndNumber() {
        assertEquals(
            "پیش‌فاکتور-1001.pdf",
            invoiceShareFileName(proforma, InvoiceShareFormat.PDF),
        )
        assertEquals(
            "پیش‌فاکتور-1001.png",
            invoiceShareFileName(proforma, InvoiceShareFormat.IMAGE),
        )
        val invoice = proforma.copy(
            type = InvoiceType.INVOICE,
            number = "1405/12",
        )
        assertEquals(
            "فاکتور-1405-12.csv",
            invoiceShareFileName(invoice, InvoiceShareFormat.CSV),
        )
    }

    @Test
    fun documentTitleMarksDraft() {
        assertEquals("پیش‌فاکتور", invoiceDocumentTitle(proforma))
        assertEquals(
            "فاکتور (پیش‌نویس)",
            invoiceDocumentTitle(
                proforma.copy(
                    type = InvoiceType.INVOICE,
                    status = InvoiceStatus.DRAFT,
                ),
            ),
        )
    }

    @Test
    fun `share text toggle controls file formats only`() {
        // مدل متن همیشه متن است.
        assertTrue(
            invoiceShareIncludesText(InvoiceShareFormat.TEXT, false),
        )
        assertTrue(
            invoiceShareIncludesText(InvoiceShareFormat.TEXT, true),
        )
        // کلید خاموش: عکس و PDF و فایل اکسل بدون متن.
        assertFalse(
            invoiceShareIncludesText(InvoiceShareFormat.IMAGE, false),
        )
        assertFalse(
            invoiceShareIncludesText(InvoiceShareFormat.PDF, false),
        )
        assertFalse(
            invoiceShareIncludesText(InvoiceShareFormat.CSV, false),
        )
        // کلید روشن: متن همراه هر سه فایل می‌آید.
        assertTrue(
            invoiceShareIncludesText(InvoiceShareFormat.IMAGE, true),
        )
        assertTrue(
            invoiceShareIncludesText(InvoiceShareFormat.PDF, true),
        )
        assertTrue(
            invoiceShareIncludesText(InvoiceShareFormat.CSV, true),
        )
    }
}
