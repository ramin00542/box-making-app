package ir.ramin00542.boxmaking.feature.invoices

import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.InvoiceShareFormat
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceCsvText
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceDocumentTitle
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceShareFileName
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.CUSTOMER_TOTAL_REMAINING_LABEL
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.INVOICE_DOCUMENT_FOOTER
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceMoneyNumberText
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceShareIncludesText
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceTableRows
import ir.ramin00542.boxmaking.feature.invoices.presentation.share.invoiceTotalsRows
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
        assertTrue(csv.contains("مانده همین سند,1000000"))
        assertTrue(csv.contains("توضیحات,توضیحات چاپی نمونه"))
        assertFalse(csv.contains("یادداشت داخلی محرمانه"))
    }

    @Test
    fun tableRowsMatchSampleColumnsAndMath() {
        val rows = invoiceTableRows(proforma)
        assertEquals(2, rows.size)
        // ردیف اول: ۱۰ × ۱۰۰٬۰۰۰ − تخفیف ردیف ۱۰۰٬۰۰۰ = ۹۰۰٬۰۰۰.
        assertEquals(1, rows[0].number)
        assertEquals(100_000L, rows[0].unitPriceToman)
        assertEquals(10, rows[0].quantity)
        assertEquals("عدد", rows[0].unit)
        assertEquals(100_000L, rows[0].discountToman)
        assertEquals(900_000L, rows[0].lineTotalToman)
        assertEquals(
            rows[0].quantity * rows[0].unitPriceToman -
                rows[0].discountToman,
            rows[0].lineTotalToman,
        )
        // ردیف بدون تخفیف، تخفیف صفر دارد و در جدول خط تیره می‌شود.
        assertEquals(0L, rows[1].discountToman)
        assertEquals(100_000L, rows[1].lineTotalToman)
        // عدد جدول فارسی و گروه‌بندی‌شده و با واحد انتخابی است.
        assertEquals(
            "۹۲۵٬۰۰۰٬۰۰۰",
            invoiceMoneyNumberText(92_500_000, CurrencyUnit.RIAL),
        )
    }

    @Test
    fun totalsRowsFollowCalculationOrderAndEmphasizeTotal() {
        val rows = invoiceTotalsRows(
            proforma.copy(
                surchargeBasisPoints = 1_000,
                surchargeAmount = 100_000,
            ),
        )
        assertEquals(
            listOf(
                "جمع اقلام",
                "درصد اضافه (۱۰٪)",
                "تخفیف",
                "بسته‌بندی",
                "مالیات بر ارزش افزوده (۱۰٪)",
                "مبلغ کل",
                "پرداخت‌شده",
                "مانده همین سند",
            ),
            rows.map { it.label },
        )
        assertEquals(1_000_000L, rows.first().amountToman)
        val total = rows.first { it.label == "مبلغ کل" }
        assertEquals(1_078_000L, total.amountToman)
        assertTrue(total.emphasized)
        assertTrue(rows.last().emphasized)
        // ردیف اختیاری صفر نمی‌آید.
        val plain = invoiceTotalsRows(
            proforma.copy(
                discount = 0,
                extraFee = 0,
                vatEnabled = false,
                vatAmount = 0,
                paidAmount = 0,
            ),
        )
        assertEquals(
            listOf("جمع اقلام", "مبلغ کل", "مانده همین سند"),
            plain.map { it.label },
        )
    }

    @Test
    fun csvHasCustomerAddressAndTotalBalanceWithoutInternalNotes() {
        val csv = invoiceCsvText(
            proforma,
            settings,
            CurrencyUnit.TOMAN,
            InvoiceCustomerExportInfo(
                address = "نشانی مشتری نمونه",
                totalRemainingToman = 551_608_000,
            ),
        )
        assertTrue(csv.contains("نشانی مشتری,نشانی مشتری نمونه"))
        assertTrue(
            csv.contains(
                "$CUSTOMER_TOTAL_REMAINING_LABEL,551608000",
            ),
        )
        // مانده کل مشتری با مانده همین سند یکی نیست و هر دو جدا هستند.
        assertTrue(csv.contains("مانده همین سند,1000000"))
        assertFalse(csv.contains("یادداشت داخلی محرمانه"))
        // پانویس سند متن خود برنامه است و نام سایت دیگری ندارد.
        assertTrue(INVOICE_DOCUMENT_FOOTER.contains("صادرکننده"))
        assertFalse(INVOICE_DOCUMENT_FOOTER.contains("کسب"))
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

    @Test
    fun `csv formula-like text is neutralized for excel`() {
        val invoice = proforma.copy(
            customerName = "=2+2",
            items = listOf(
                InvoiceItem(
                    description = "@SUM(A1:A2)",
                    quantity = 1,
                    unitPrice = 1000,
                ),
                InvoiceItem(
                    description = "-2+3",
                    quantity = 1,
                    unitPrice = 1000,
                ),
                InvoiceItem(
                    description = "+cmd",
                    quantity = 1,
                    unitPrice = 1000,
                ),
            ),
            printNotes = " =HYPERLINK(\"x\")",
        )
        val csv = invoiceCsvText(invoice, settings, CurrencyUnit.TOMAN)
        assertTrue(csv.contains("مشتری,'=2+2"))
        assertTrue(csv.contains("'@SUM(A1:A2)"))
        assertTrue(csv.contains("'-2+3"))
        assertTrue(csv.contains("'+cmd"))
        assertFalse(csv.contains(",=2+2"))
        assertFalse(csv.contains(",@SUM"))
        // مبلغ عددی خالص دست نمی‌خورد و قابل جمع‌زدن می‌ماند.
        assertTrue(csv.contains(",1000,"))
    }
}
