package ir.ramin00542.boxmaking.feature.invoices

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.BoxMakingTheme
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceItem
import ir.ramin00542.boxmaking.feature.invoices.presentation.preview.InvoicePreviewDialog
import ir.ramin00542.boxmaking.feature.invoices.presentation.preview.invoiceShareText
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * پیش‌نمایش و متن اشتراک‌گذاری: نام کارگاه همیشه، تلفن و نشانی فقط با
 * کلید نمایش تماس، توضیحات چاپی هست و یادداشت داخلی هرگز نیست.
 */
class InvoicePreviewTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val invoice = Invoice(
        number = "1001",
        issuedAt = 1_700_000_000_000,
        customerName = "مشتری نمونه",
        items = listOf(
            InvoiceItem(description = "جعبه", quantity = 10, unitPrice = 100_000),
        ),
        subtotal = 1_000_000,
        total = 1_000_000,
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
    fun previewShowsWorkshopAndPrintNotesNotInternalNotes() {
        composeRule.setContent {
            BoxMakingTheme {
                InvoicePreviewDialog(
                    invoice = invoice,
                    settings = settings,
                    currencyUnit = CurrencyUnit.TOMAN,
                    onDismiss = {},
                    customerInfo = InvoiceCustomerExportInfo(
                        address = "نشانی مشتری نمونه",
                        totalRemainingToman = 2_000_000,
                    ),
                )
            }
        }
        composeRule.onNodeWithText("کارگاه نمونه").assertIsDisplayed()
        composeRule.onNodeWithText("نشانی: نشانی مشتری نمونه")
            .assertIsDisplayed()
        // جدول اقلام ستونی مدل نمونه است.
        composeRule.onNodeWithText("اقلام").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("فی (تومان)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("مقدار").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("قیمت کل (تومان)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("تلفن: ۰۹۱۲۱۱۱۱۱۱۱").assertIsDisplayed()
        composeRule.onNodeWithText("نشانی: نشانی نمونه").assertIsDisplayed()
        composeRule.onNodeWithText("توضیحات چاپی نمونه")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("یادداشت داخلی محرمانه").assertDoesNotExist()
        composeRule.onNodeWithText(
            "مانده کل حساب مشتری (همه فاکتورهای صادرشده)",
        ).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun shareButtonOpensFormatSheetWithAllFormats() {
        composeRule.setContent {
            BoxMakingTheme {
                InvoicePreviewDialog(
                    invoice = invoice,
                    settings = settings,
                    currencyUnit = CurrencyUnit.TOMAN,
                    onDismiss = {},
                )
            }
        }
        composeRule.onNodeWithText("اشتراک‌گذاری").performClick()
        composeRule.onNodeWithText("مدل ارسال فاکتور").assertIsDisplayed()
        // نشان و برچسب بعضی مدل‌ها هم‌نام‌اند؛ دست‌کم یکی از هر کدام هست.
        assertTrue(composeRule.onAllNodesWithText("متن").fetchSemanticsNodes().isNotEmpty())
        composeRule.onNodeWithText("عکس (PNG)").performScrollTo().assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("PDF").fetchSemanticsNodes().isNotEmpty())
        composeRule.onNodeWithText("فایل اکسل (CSV)").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun shareTextHonoursContactToggleAndHidesInternalNotes() {
        val withContact = invoiceShareText(invoice, settings, CurrencyUnit.TOMAN)
        assertTrue(withContact.contains("کارگاه نمونه"))
        assertTrue(withContact.contains("تلفن: ۰۹۱۲۱۱۱۱۱۱۱"))
        assertTrue(withContact.contains("نشانی: نشانی نمونه"))
        assertTrue(withContact.contains("توضیحات: توضیحات چاپی نمونه"))
        assertFalse(withContact.contains("یادداشت داخلی محرمانه"))

        val withoutContact = invoiceShareText(
            invoice,
            settings.copy(showWorkshopContactOnInvoice = false),
            CurrencyUnit.TOMAN,
        )
        assertTrue(withoutContact.contains("کارگاه نمونه"))
        assertFalse(withoutContact.contains("۰۹۱۲۱۱۱۱۱۱۱"))
        assertFalse(withoutContact.contains("نشانی نمونه"))
    }
}
