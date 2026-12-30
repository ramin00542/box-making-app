package ir.ramin00542.boxmaking.feature.finance

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import ir.ramin00542.boxmaking.core.designsystem.theme.BoxMakingTheme
import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceData
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceInvoice
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriod
import ir.ramin00542.boxmaking.feature.finance.presentation.list.FinanceListScreen
import ir.ramin00542.boxmaking.feature.finance.presentation.list.FinanceListTestTags
import ir.ramin00542.boxmaking.feature.finance.presentation.list.FinanceUiState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FinanceListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleState(): FinanceUiState {
        val now = System.currentTimeMillis()
        val data = FinanceData(
            expenses = listOf(
                Expense(
                    id = 1,
                    title = "خرید مقوا",
                    amount = 300_000,
                    categoryName = "مقوا و ورق",
                    expenseAt = now,
                    invoiceId = 1,
                    invoiceNumber = "1001",
                ),
            ),
            invoices = listOf(
                FinanceInvoice(
                    id = 1,
                    number = "1001",
                    type = "invoice",
                    status = "partial",
                    issuedAt = now,
                    dueAt = null,
                    customerId = 7,
                    customerName = "مشتری الف",
                    total = 1_000_000,
                    paidAmount = 400_000,
                ),
            ),
        )
        val range = FinanceCalculator.periodRange(FinancePeriod.MONTH, now)
        return FinanceUiState(
            isLoading = false,
            data = data,
            range = range,
            summary = FinanceCalculator.summary(data, range),
            categoryShares = FinanceCalculator.categoryShares(data, range),
            monthlyPoints = FinanceCalculator.monthlyPoints(data, now),
            invoiceProfits = FinanceCalculator.invoiceProfits(data),
            customerProfits = FinanceCalculator.customerProfits(data),
            filteredExpenses = data.expenses,
        )
    }

    @Test
    fun financeTabShowsSummaryProfitAndExpense() {
        var addClicked = false
        var openedExpense = 0L
        val state = sampleState()
        composeRule.setContent {
            BoxMakingTheme {
                FinanceListScreen(
                    uiState = state,
                    searchQuery = "",
                    onSearchQueryChange = {},
                    onAddExpense = { addClicked = true },
                    onOpenExpense = { openedExpense = it },
                )
            }
        }
        composeRule.onNodeWithText("حساب کارگاه").assertIsDisplayed()
        // چیپ فیلترها اول ردیف دوره‌هاست و سمت راست دیده می‌شود.
        val filtersLeft = composeRule.onNodeWithText("فیلترها")
            .fetchSemanticsNode().boundsInRoot.left
        val todayLeft = composeRule.onNodeWithText("امروز")
            .fetchSemanticsNode().boundsInRoot.left
        assertTrue(filtersLeft > todayLeft)
        composeRule.onNodeWithTag(FinanceListTestTags.SUMMARY).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("سود خالص دوره").assertIsDisplayed()
        composeRule.onNodeWithText("دریافتی ثبت‌شده در دوره").assertIsDisplayed()
        composeRule.onNodeWithText(
            "نمودار شش ماه اخیر: فروش، خرج‌ها و سود خالص",
        ).performScrollTo().assertIsDisplayed()
        // برچسب ماه قدیمی سمت راست و ماه تازه سمت چپ است، زیر ستون
        // خودش؛ برعکس نیست.
        val oldestLeft = composeRule
            .onNodeWithText(state.monthlyPoints.first().label)
            .fetchSemanticsNode().boundsInRoot.left
        val newestLeft = composeRule
            .onNodeWithText(state.monthlyPoints.last().label)
            .fetchSemanticsNode().boundsInRoot.left
        assertTrue(oldestLeft > newestLeft)
        // نمودار تعاملی است و ماه جاری پیش‌فرض انتخاب و جزئیاتش دیده می‌شود.
        composeRule.onNodeWithText(
            "روی ماه‌ها بکش یا بزن تا فروش و خرج و سود همان ماه را ببینی.",
        ).assertIsDisplayed()
        composeRule.onNodeWithText(
            "ماه ${state.monthlyPoints.last().label}",
        ).assertIsDisplayed()
        composeRule.onNodeWithText(
            "سهم دسته‌های خرج از کل خرج‌های",
            substring = true,
        ).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(FinanceListTestTags.ADD_BUTTON).performClick()
        assertTrue(addClicked)
        // جستجوی جمع‌شونده مثل بقیه تب‌ها باز می‌شود و عنوان کنار می‌رود.
        composeRule.onNodeWithTag(FinanceListTestTags.SEARCH_FIELD).performClick()
        composeRule.onNodeWithText(
            "جستجو در عنوان، دسته خرج، مشتری و شماره چک",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("حساب کارگاه").assertDoesNotExist()
    }

    @Test
    fun emptyStateShowsCenterAddButton() {
        var addClicked = false
        composeRule.setContent {
            BoxMakingTheme {
                FinanceListScreen(
                    uiState = FinanceUiState(isLoading = false),
                    searchQuery = "",
                    onSearchQueryChange = {},
                    onAddExpense = { addClicked = true },
                    onOpenExpense = {},
                )
            }
        }
        composeRule.onNodeWithTag(FinanceListTestTags.EMPTY).assertIsDisplayed()
        composeRule.onNodeWithText("هنوز خرجی ثبت نشده است").assertIsDisplayed()
        composeRule.onNodeWithTag(FinanceListTestTags.ADD_BUTTON).performClick()
        assertTrue(addClicked)
    }
}
