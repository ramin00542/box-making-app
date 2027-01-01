package ir.ramin00542.boxmaking.feature.invoices

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import ir.ramin00542.boxmaking.core.common.InvoiceListMode
import ir.ramin00542.boxmaking.core.designsystem.theme.BoxMakingTheme
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolder
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolderSelection
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.presentation.list.InvoiceListScreen
import ir.ramin00542.boxmaking.feature.invoices.presentation.list.InvoiceListRedesignTags
import ir.ramin00542.boxmaking.feature.invoices.presentation.list.InvoiceListTestTags
import ir.ramin00542.boxmaking.feature.invoices.presentation.list.InvoiceListUiState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class InvoiceListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun listShowsInvoiceAndAddButtonWorks() {
        var addClicked = false
        composeRule.setContent {
            BoxMakingTheme {
                InvoiceListScreen(
                    uiState = InvoiceListUiState(
                        isLoading = false,
                        hasAnyData = true,
                        invoices = listOf(
                            InvoiceListItem(
                                invoice = Invoice(
                                    id = 1,
                                    number = "1001",
                                    status = InvoiceStatus.PARTIAL,
                                    issuedAt = 1_700_000_000_000,
                                    customerName = "فروشگاه نمونه",
                                    total = 9_000_000,
                                    paidAmount = 3_000_000,
                                ),
                                itemCount = 2,
                            ),
                        ),
                        openRemaining = 6_000_000,
                        listMode = InvoiceListMode.ALL_CARDS,
                    ),
                    searchQuery = "",
                    statusFilter = null,
                    typeFilter = null,
                    onSearchQueryChange = {},
                    onStatusFilterChange = {},
                    onTypeFilterChange = {},
                    onAddInvoice = { addClicked = true },
                    onOpenInvoice = {},
                )
            }
        }
        composeRule.onNodeWithText("فاکتورها").assertIsDisplayed()
        // کارت تازه: شماره و مشتری بزرگ و شاخص‌های KPI جدا هستند.
        composeRule.onNodeWithText("فاکتور ۱۰۰۱").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("فروشگاه نمونه").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(InvoiceListTestTags.SEARCH_FIELD).assertIsDisplayed()
        composeRule.onNodeWithTag(InvoiceListTestTags.ADD_BUTTON).performClick()
        assertTrue(addClicked)
        composeRule.onNodeWithText("جمع کل").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("مانده").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("۳۳٪ پرداخت‌شده").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun foldersModeShowsFolderCardsAndTapOpensOnlyThatFolder() {
        var selection: InvoiceFolderSelection = InvoiceFolderSelection.All
        var mode: InvoiceListMode? = null
        composeRule.setContent {
            BoxMakingTheme {
                InvoiceListScreen(
                    uiState = InvoiceListUiState(
                        isLoading = false,
                        hasAnyData = true,
                        invoices = emptyList(),
                        openRemaining = 6_000_000,
                        folders = listOf(
                            InvoiceFolder(
                                id = 7,
                                name = "اودانا",
                                invoiceCount = 2,
                            ),
                        ),
                        totalInvoiceCount = 3,
                        noFolderInvoiceCount = 1,
                        listMode = InvoiceListMode.FOLDERS,
                        folderRemaining = mapOf(7L to 6_000_000L),
                        noFolderRemaining = 0,
                    ),
                    searchQuery = "",
                    statusFilter = null,
                    typeFilter = null,
                    onSearchQueryChange = {},
                    onStatusFilterChange = {},
                    onTypeFilterChange = {},
                    onFolderSelectionChange = { selection = it },
                    onListModeChange = { mode = it },
                    onAddInvoice = {},
                    onOpenInvoice = {},
                )
            }
        }
        composeRule.onNodeWithTag(InvoiceListRedesignTags.MODE_FOLDERS)
            .assertIsDisplayed()
        composeRule.onNodeWithTag(InvoiceListRedesignTags.MODE_ALL_CARDS)
            .assertIsDisplayed()
        composeRule.onNodeWithText("اودانا").performScrollTo()
            .assertIsDisplayed().performClick()
        assertTrue(selection == InvoiceFolderSelection.Folder(7))
        composeRule.onNodeWithTag(InvoiceListRedesignTags.MODE_ALL_CARDS)
            .performClick()
        assertTrue(mode == InvoiceListMode.ALL_CARDS)
    }
}
