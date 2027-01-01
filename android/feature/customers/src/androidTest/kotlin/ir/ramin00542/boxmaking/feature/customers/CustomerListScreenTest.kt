package ir.ramin00542.boxmaking.feature.customers

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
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
                        hasAnyData = true,
                        customers = listOf(
                            CustomerListItem(
                                customer = Customer(
                                    id = 1,
                                    name = "فروشگاه نمونه",
                                    brand = "برند نمونه",
                                    mobile = "09123456789",
                                ),
                                templateCount = 3,
                                openRemaining = 6_000_000,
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
        // ردیف «همه مشتری‌ها» با شمار کل و کارت فشرده نمونه: نام و
        // وضعیت نقطه‌ای، خط برند و موبایل و شمار قالب و باکس مانده.
        composeRule.onNodeWithText("همه مشتری‌ها").assertIsDisplayed()
        composeRule.onNodeWithText("۱ مشتری").assertIsDisplayed()
        composeRule.onNodeWithText(
            "برند: برند نمونه · موبایل: ۰۹۱۲۳۴۵۶۷۸۹ · ۳ قالب",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("مانده دارد").assertIsDisplayed()
        // دکمه‌های قرصی ویرایش و حذف هم‌ردیف پایین کارت‌اند.
        composeRule.onNodeWithContentDescription("ویرایش مشتری")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("حذف مشتری")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(CustomerListTestTags.SEARCH_FIELD).assertIsDisplayed()
        composeRule.onNodeWithTag(CustomerListTestTags.ADD_BUTTON).performClick()
        assertTrue(addClicked)
        composeRule.onNodeWithText("مانده حساب").performScrollTo().assertIsDisplayed()
        // جستجو بسته است؛ با زدن ذره‌بین باز می‌شود، متن راهنما کامل
        // می‌آید و عنوان سربرگ از پشت کادر دیده نمی‌شود.
        composeRule.onNodeWithTag(CustomerListTestTags.SEARCH_FIELD).performClick()
        composeRule.onNodeWithText("جستجو با نام، برند یا موبایل").assertIsDisplayed()
        composeRule.onNodeWithText("مشتری‌ها").assertDoesNotExist()
        // دکمه بستن واضح جستجوی خالی را می‌بندد و عنوان برمی‌گردد.
        composeRule.onNodeWithContentDescription("بستن جستجو").performClick()
        composeRule.onNodeWithText("جستجو با نام، برند یا موبایل").assertDoesNotExist()
        composeRule.onNodeWithText("مشتری‌ها").assertIsDisplayed()
    }

    @Test
    fun searchClearsThenClosesAndDoesNotStayOpenAcrossTabs() {
        var query by mutableStateOf("")
        var isActiveTab by mutableStateOf(true)
        composeRule.setContent {
            BoxMakingTheme {
                CustomerListScreen(
                    isActiveTab = isActiveTab,
                    uiState = CustomerListUiState(
                        isLoading = false,
                        hasAnyData = true,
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
                    searchQuery = query,
                    onSearchQueryChange = { query = it },
                    onAddCustomer = {},
                    onOpenCustomer = {},
                )
            }
        }
        composeRule.onNodeWithTag(CustomerListTestTags.SEARCH_FIELD).performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("فروشگاه")
        // با متن، ضربدر اول متن را پاک می‌کند و بعد دکمه بستن می‌شود.
        composeRule.onNodeWithContentDescription("پاک‌کردن جستجو").performClick()
        composeRule.onNodeWithText("جستجو با نام، برند یا موبایل").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("بستن جستجو").performClick()
        composeRule.onNodeWithText("جستجو با نام، برند یا موبایل").assertDoesNotExist()

        // جستجوی خالی با رفتن به تب دیگر و برگشتن باز نمی‌ماند.
        composeRule.onNodeWithTag(CustomerListTestTags.SEARCH_FIELD).performClick()
        composeRule.onNodeWithText("جستجو با نام، برند یا موبایل").assertIsDisplayed()
        composeRule.runOnIdle { isActiveTab = false }
        composeRule.runOnIdle { isActiveTab = true }
        composeRule.onNodeWithText("جستجو با نام، برند یا موبایل").assertDoesNotExist()
        composeRule.onNodeWithText("مشتری‌ها").assertIsDisplayed()
    }

    @Test
    fun editAndDeleteButtonsWorkWithBalanceWarning() {
        var editedId: Long? = null
        var deletedId: Long? = null
        composeRule.setContent {
            BoxMakingTheme {
                CustomerListScreen(
                    uiState = CustomerListUiState(
                        isLoading = false,
                        hasAnyData = true,
                        customers = listOf(
                            CustomerListItem(
                                customer = Customer(
                                    id = 7,
                                    name = "مشتری بدهکار",
                                    brand = "برند بدهکار",
                                    mobile = "09123456789",
                                ),
                                templateCount = 1,
                                openRemaining = 6_000_000,
                                availableCredit = 2_000_000,
                            ),
                        ),
                    ),
                    searchQuery = "",
                    onSearchQueryChange = {},
                    onAddCustomer = {},
                    onOpenCustomer = {},
                    onEditCustomer = { editedId = it },
                    onDeleteCustomer = { deletedId = it.id },
                )
            }
        }
        // باکس بستانکاری قابل اعمال فقط وقتی هست دیده می‌شود.
        composeRule.onNodeWithText("بستانکاری قابل اعمال")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("ویرایش مشتری")
            .performScrollTo().performClick()
        assertTrue(editedId == 7L)
        // حذف با مانده و بستانکاری هشدار و تأیید دوم می‌خواهد.
        composeRule.onNodeWithContentDescription("حذف مشتری")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("حذف «مشتری بدهکار»؟").assertIsDisplayed()
        composeRule.onNodeWithText("حذف کن").performClick()
        composeRule.onNodeWithText("با وجود مانده حذف کن").assertIsDisplayed()
        assertTrue(deletedId == null)
        composeRule.onNodeWithText("با وجود مانده حذف کن").performClick()
        assertTrue(deletedId == 7L)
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
