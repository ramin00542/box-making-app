package ir.ramin00542.boxmaking.feature.invoices

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.component.DetailRow
import ir.ramin00542.boxmaking.core.designsystem.theme.BoxMakingTheme
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolder
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceItem
import ir.ramin00542.boxmaking.feature.invoices.presentation.detail.InvoiceDetailItemsSection
import ir.ramin00542.boxmaking.feature.invoices.presentation.KpiRow
import ir.ramin00542.boxmaking.feature.invoices.presentation.detail.InvoiceDetailFolderSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * تراز چپ مقدارها: برچسب کوتاه و بلند نباید جای مقدار را عوض کند؛
 * همه مقدارها به یک لبه چپ ثابت می‌چسبند. مبلغ به حروف زیر مبلغ
 * اصلی و بخش پوشه جزئیات هم همین‌جا سنجیده می‌شود.
 */
class DetailRowAlignmentTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun valuesShareOneLeftEdgeRegardlessOfLabelLength() {
        composeRule.setContent {
            BoxMakingTheme {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    KpiRow(label = "سررسید", value = "ثبت نشده")
                    KpiRow(
                        label = "بستانکاری قابل اعمال مشتری",
                        value = "۱۰ دی ۱۴۰۵",
                    )
                    DetailRow(label = "مانده", value = "۰ ریال")
                    DetailRow(
                        label = "اضافه‌پرداخت این سند",
                        value = "۱٬۲۴۵٬۰۰۰٬۰۰۰ ریال",
                    )
                }
            }
        }
        val lefts = listOf(
            "ثبت نشده",
            "۱۰ دی ۱۴۰۵",
            "۰ ریال",
            "۱٬۲۴۵٬۰۰۰٬۰۰۰ ریال",
        ).map { text ->
            composeRule.onNodeWithText(text)
                .fetchSemanticsNode().boundsInRoot.left
        }
        lefts.forEach { left ->
            assertEquals(lefts.first(), left, 1f)
        }
    }

    @Test
    fun amountWordsShowUnderMainAmount() {
        composeRule.setContent {
            BoxMakingTheme {
                KpiRow(
                    label = "جمع کل",
                    value = "۵۰٬۵۲۰٬۰۰۰ تومان",
                    amountToman = 50_520_000,
                )
            }
        }
        composeRule.onNodeWithText("۵۰ میلیون و ۵۲۰ هزار تومان")
            .assertIsDisplayed()
    }

    @Test
    fun itemRowUnitAndPurchasePricesShowWords() {
        // عکس کاربر: فی ۷۰۰٬۰۰۰ ریال و قیمت خرید واحد ۵۰۰٬۰۰۰ ریال
        // حروف نداشتند، ولی جمع ردیف و سودها داشتند.
        composeRule.setContent {
            BoxMakingTheme {
                Column(modifier = Modifier.fillMaxWidth()) {
                    InvoiceDetailItemsSection(
                        invoice = Invoice(
                            id = 1,
                            number = "1001",
                            items = listOf(
                                InvoiceItem(
                                    description = "جعبه نمونه",
                                    quantity = 10,
                                    unitPrice = 70_000,
                                    purchaseUnitPrice = 50_000,
                                ),
                            ),
                        ),
                    )
                }
            }
        }
        composeRule.onNodeWithText("فی").assertIsDisplayed()
        composeRule.onNodeWithText("۷۰ هزار تومان").assertIsDisplayed()
        composeRule.onNodeWithText("قیمت خرید واحد (داخلی)")
            .assertIsDisplayed()
        composeRule.onNodeWithText("۵۰ هزار تومان").assertIsDisplayed()
        // جمع ردیف و سودها مثل قبل حروف دارند.
        composeRule.onNodeWithText("۷۰۰ هزار تومان").assertIsDisplayed()
        composeRule.onNodeWithText("۲۰ هزار تومان").assertIsDisplayed()
        composeRule.onNodeWithText("۲۰۰ هزار تومان").assertIsDisplayed()
    }

    @Test
    fun detailFolderSectionShowsFolderAndMoveAction() {
        var moveClicked = false
        composeRule.setContent {
            BoxMakingTheme {
                InvoiceDetailFolderSection(
                    invoice = Invoice(
                        id = 1,
                        number = "1003",
                        customerName = "مشتری نمونه",
                        folderId = null,
                    ),
                    folders = listOf(
                        InvoiceFolder(id = 7, name = "مشتری ۱"),
                    ),
                    isBusy = false,
                    onMoveClick = { moveClicked = true },
                )
            }
        }
        composeRule.onNodeWithText("بدون پوشه").assertIsDisplayed()
        composeRule.onNodeWithText("انتقال به پوشه").performClick()
        assertTrue(moveClicked)
    }
}
