package ir.ramin00542.boxmaking.feature.customers

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import ir.ramin00542.boxmaking.core.designsystem.theme.BoxMakingTheme
import ir.ramin00542.boxmaking.feature.customers.domain.model.Customer
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerListItem
import ir.ramin00542.boxmaking.feature.customers.presentation.list.CustomerListScreen
import ir.ramin00542.boxmaking.feature.customers.presentation.list.CustomerListTestTags
import ir.ramin00542.boxmaking.feature.customers.presentation.list.CustomerListUiState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CustomerListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun listShowsCustomerAndAddButtonWorks() {
        var addClicked = false
        composeRule.setContent {
            BoxMakingTheme {
                CustomerListScreen(
                    uiState = CustomerListUiState(
                        isLoading = false,
                        customers = listOf(
                            CustomerListItem(
                                customer = Customer(
                                    id = 1,
                                    name = "فروشگاه نمونه",
                                    brand = "برند نمونه",
                                    mobile = "09123456789",
                                ),
                                templateCount = 3,
                            ),
                        ),
                    ),
                    searchQuery = "",
                    onSearchQueryChange = {},
                    onAddCustomer = { addClicked = true },
                    onOpenCustomer = {},
                )
            }
        }
        composeRule.onNodeWithText("مشتری‌ها").assertIsDisplayed()
        composeRule.onNodeWithText("فروشگاه نمونه").assertIsDisplayed()
        composeRule.onNodeWithTag(CustomerListTestTags.SEARCH_FIELD).assertIsDisplayed()
        composeRule.onNodeWithTag(CustomerListTestTags.ADD_BUTTON).performClick()
        assertTrue(addClicked)
        // جستجو بسته است؛ با زدن ذره‌بین باز می‌شود و متن راهنما کامل می‌آید.
        composeRule.onNodeWithTag(CustomerListTestTags.SEARCH_FIELD).performClick()
        composeRule.onNodeWithText("جستجو با نام، برند یا موبایل").assertIsDisplayed()
    }

    @Test
    fun emptyStateShowsCenterAddButton() {
        var addClicked = false
        composeRule.setContent {
            BoxMakingTheme {
                CustomerListScreen(
                    uiState = CustomerListUiState(isLoading = false, customers = emptyList()),
                    searchQuery = "",
                    onSearchQueryChange = {},
                    onAddCustomer = { addClicked = true },
                    onOpenCustomer = {},
                )
            }
        }
        composeRule.onNodeWithText("هنوز مشتری‌ای ثبت نشده").assertIsDisplayed()
        composeRule.onNodeWithTag(CustomerListTestTags.ADD_BUTTON).performClick()
        assertTrue(addClicked)
    }
}
