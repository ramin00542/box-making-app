package ir.ramin00542.boxmaking.feature.finance

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import ir.ramin00542.boxmaking.core.designsystem.theme.BoxMakingTheme
import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceData
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceInvoice
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriod
import ir.ramin00542.boxmaking.feature.finance.presentation.list.FinanceListScreen
import ir.ramin00542.boxmaking.feature.finance.presentation.list.FinanceListTestTags
import ir.ramin00542.boxmaking.feature.finance.presentation.list.FinanceUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import ir.ramin00542.boxmaking.feature.finance.domain.model.categoryShares
import ir.ramin00542.boxmaking.feature.finance.domain.model.customerProfits
import ir.ramin00542.boxmaking.feature.finance.domain.model.invoiceProfits
import ir.ramin00542.boxmaking.feature.finance.domain.model.monthlyGoalProgress
import ir.ramin00542.boxmaking.feature.finance.domain.model.monthlyPoints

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
            comparison = FinanceCalculator.periodComparison(data, range),
            // سود خالص ماه جاری ۷۰۰ هزار از هدف ۱ میلیون است: ۷۰٪.
            monthlyGoal = FinanceCalculator.monthlyGoalProgress(
                data = data,
                goalToman = 1_000_000,
                now = now,
            ),
            categoryShares = FinanceCalculator.categoryShares(data, range),
            monthlyPoints = FinanceCalculator.monthlyPoints(data, now),
            invoiceProfits = FinanceCalculator.invoiceProfits(data),
            customerProfits = FinanceCalculator.customerProfits(data),
            filteredExpenses = data.expenses,
        )
    }

    @Test
    fun financeTabShowsDashboardKpiGoalDonutAndExpense() {
        var addClicked = false
        var openedExpense = 0L
        var selectedPeriod: FinancePeriod? = null
        var savedGoalToman: Long? = null
        val state = sampleState()
        composeRule.setContent {
            BoxMakingTheme {
                FinanceListScreen(
                    uiState = state,
                    searchQuery = "",
                    onSearchQueryChange = {},
                    onAddExpense = { addClicked = true },
                    onOpenExpense = { openedExpense = it },
                    onPeriodChange = { selectedPeriod = it },
                    onMonthlyGoalChange = { savedGoalToman = it },
                )
            }
        }
        composeRule.onNodeWithText("حساب کارگاه").assertIsDisplayed()
        // فیلتر دوره و فیلترها کشویی کوچک کنار هم‌اند؛ دوره از برگه
        // پایینی عوض می‌شود و رفتار قبلی حفظ شده است.
        composeRule.onNodeWithText("دوره: این ماه").assertIsDisplayed()
        composeRule.onNodeWithText("فیلترها").assertIsDisplayed()
        composeRule.onNodeWithText("دوره: این ماه").performClick()
        composeRule.onNodeWithText("امروز").assertIsDisplayed()
        composeRule.onNodeWithText("امروز").performClick()
        assertEquals(FinancePeriod.TODAY, selectedPeriod)

        // خلاصه دوره طبق نمونه: عنوان دوره، کارت جمع‌شونده «نحوه
        // محاسبه» و پنج شاخص به‌صورت فهرست داخل یک کارت با وضعیتشان؛
        // دوره قبل صفر است پس سود و فروش و خرج مبنای مقایسه ندارند و
        // برگشت از فروش و دریافتی هر دو دوره صفر و بدون تغییرند.
        composeRule.onNodeWithTag(FinanceListTestTags.SUMMARY)
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(
            "خلاصه ${state.range.label}",
        ).performScrollTo().assertIsDisplayed()
        // توضیح محاسبه پیش‌فرض جمع است و با لمس سربرگ باز می‌شود.
        composeRule.onNodeWithText(
            "تغییر هر عدد نسبت به",
            substring = true,
        ).assertDoesNotExist()
        composeRule.onNodeWithText("نحوه محاسبه")
            .performScrollTo().performClick()
        composeRule.onNodeWithText(
            "تغییر هر عدد نسبت به",
            substring = true,
        ).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("نحوه محاسبه")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("سود خالص دوره").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("فروش در دوره").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("برگشت از فروش").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("کل خرج‌ها").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("دریافتی ثبت‌شده در دوره").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("بدون مبنای مقایسه").assertCountEquals(3)
        composeRule.onAllNodesWithText("بدون تغییر").assertCountEquals(2)
        // مانده طلب و خرج عمومی از خلاصه حذف نشده‌اند.
        composeRule.onNodeWithTag(FinanceListTestTags.LIST)
            .performScrollToNode(
                hasText("کل مانده طلب مشتری‌ها (همه فاکتورهای صادرشده)"),
            )
        composeRule.onNodeWithText(
            "کل مانده طلب مشتری‌ها (همه فاکتورهای صادرشده)",
        ).assertIsDisplayed()

        // نمودار ماهانه تعاملی در کارت بزرگ خودش می‌ماند.
        composeRule.onNodeWithTag(FinanceListTestTags.LIST)
            .performScrollToNode(
                hasText("نمودار شش ماه اخیر: فروش، خرج‌ها و سود خالص"),
            )
        composeRule.onNodeWithText(
            "نمودار شش ماه اخیر: فروش، خرج‌ها و سود خالص",
        ).assertIsDisplayed()
        // برچسب ماه قدیمی سمت راست و ماه تازه سمت چپ است، زیر ستون
        // خودش؛ برعکس نیست. اول خود برچسب‌ها را به دید بیاور تا
        // مختصاتشان در فهرست تنبل معتبر باشد.
        composeRule.waitForIdle()
        // نام ماه جاری در عنوان «خلاصه …» هم هست؛ برچسب محور نمودار
        // باریک‌ترین گره با همان متن است.
        fun monthLabelBounds(label: String) = composeRule
            .onAllNodesWithText(label)
            .fetchSemanticsNodes()
            .minBy { it.boundsInRoot.width }
            .boundsInRoot
        val oldestBounds = monthLabelBounds(state.monthlyPoints.first().label)
        val newestBounds = monthLabelBounds(state.monthlyPoints.last().label)
        assertTrue(
            "برچسب قدیمی ${state.monthlyPoints.first().label} باید سمت راست " +
                "برچسب تازه ${state.monthlyPoints.last().label} باشد؛ " +
                "oldest=$oldestBounds newest=$newestBounds",
            oldestBounds.center.x > newestBounds.center.x,
        )
        composeRule.onNodeWithText(
            "روی ماه‌ها بکش یا بزن تا مقدار دقیق همان ماه را ببینی؛ برچسب محور به تومان است.",
        ).assertIsDisplayed()
        composeRule.onNodeWithText(
            "ماه ${state.monthlyPoints.last().label}",
        ).assertIsDisplayed()

        // کارت هدف ماهانه با مبنای دقیق سود خالص ماه جاری شمسی، درصد
        // بزرگ و مبلغ باقی‌مانده.
        composeRule.onNodeWithTag(FinanceListTestTags.LIST)
            .performScrollToNode(hasText("هدف سود خالص ماه جاری شمسی"))
        composeRule.onNodeWithText("هدف سود خالص ماه جاری شمسی")
            .assertIsDisplayed()
        composeRule.onNodeWithText("۷۰٫۰٪").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("مانده تا هدف", substring = true)
            .performScrollTo().assertIsDisplayed()
        // ویرایش هدف با دیالوگ مبلغ؛ ذخیره به تومان برمی‌گردد.
        composeRule.onNodeWithText("ویرایش هدف").performScrollTo().performClick()
        composeRule.onNodeWithText("هدف سود خالص ماهانه").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("مبلغ هدف (تومان)")
            .performTextReplacement("2000000")
        composeRule.onNodeWithText("ذخیره هدف").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(2_000_000L, savedGoalToman)

        // دونات سهم دسته‌های خرج با کل خرج دوره.
        composeRule.onNodeWithTag(FinanceListTestTags.LIST)
            .performScrollToNode(
                hasText("سهم دسته‌های خرج از کل خرج‌های", substring = true),
            )
        composeRule.onNodeWithText(
            "سهم دسته‌های خرج از کل خرج‌های",
            substring = true,
        ).assertIsDisplayed()
        composeRule.onNodeWithText("کل خرج‌های دوره").assertIsDisplayed()

        // دکمه بزرگ تمام‌عرض اشتراک‌گذاری گزارش.
        composeRule.onNodeWithTag(FinanceListTestTags.LIST)
            .performScrollToNode(hasText("اشتراک‌گذاری گزارش"))
        composeRule.onNodeWithText("اشتراک‌گذاری گزارش").assertIsDisplayed()

        // کارت خرج تازه: مبلغ بزرگ، ردیف شاخص/مقدار و وضعیت پرداخت.
        composeRule.onNodeWithTag(FinanceListTestTags.LIST)
            .performScrollToNode(hasText("خرید مقوا"))
        composeRule.onNodeWithText("خرید مقوا").assertIsDisplayed()
        composeRule.onNodeWithText("مبلغ خرج").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("پرداخت‌شده").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("روش پرداخت").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("خرید مقوا").performClick()
        assertEquals(1L, openedExpense)

        composeRule.onNodeWithTag(FinanceListTestTags.ADD_BUTTON).performClick()
        assertTrue(addClicked)
        // جستجوی جمع‌شونده مثل بقیه تب‌ها باز می‌شود و عنوان کنار می‌رود.
        // سربرگ با اسکرول جمع شده؛ اول به بالای فهرست برگرد تا برگردد.
        composeRule.onNodeWithTag(FinanceListTestTags.LIST)
            .performScrollToIndex(0)
        composeRule.waitForIdle()
        // برگشت برنامه‌ای به بالا حرکت اسکرول تو‌در‌تو نمی‌سازد؛
        // مثل کاربر فهرست را پایین بکش تا سربرگ جمع‌شده برگردد.
        composeRule.onNodeWithTag(FinanceListTestTags.LIST)
            .performTouchInput { swipeDown() }
        composeRule.waitForIdle()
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
