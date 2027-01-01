package ir.ramin00542.boxmaking.feature.finance

import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpenseValidator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ir.ramin00542.boxmaking.feature.finance.domain.model.formatGoalPercent
import ir.ramin00542.boxmaking.feature.finance.domain.model.recurringDues

class SmallFixes0123Test {

    private fun expense(
        id: Long,
        isRecurring: Boolean,
        recurringSourceId: Long? = null,
    ) = Expense(
        id = id,
        title = "اجاره",
        amount = 100_000,
        categoryName = "اجاره",
        expenseAt = 1_700_000_000_000,
        isRecurring = isRecurring,
        recurringDay = if (isRecurring) 1 else null,
        recurringSourceId = recurringSourceId,
        recurringMonthKey = if (recurringSourceId != null) "1405-10" else null,
    )

    @Test
    fun recurringInstanceCannotBecomeDefinition() {
        val instanceAsDefinition = expense(
            id = 2,
            isRecurring = true,
            recurringSourceId = 1,
        )
        val errors = ExpenseValidator.validate(instanceAsDefinition)
        assertTrue(errors.containsKey("recurringDay"))
        // نمونه عادی و تعریف عادی خطای تکرار ندارند.
        assertTrue(
            ExpenseValidator.validate(
                expense(2, isRecurring = false, recurringSourceId = 1),
            ).isEmpty(),
        )
        assertTrue(
            ExpenseValidator.validate(
                expense(1, isRecurring = true),
            ).isEmpty(),
        )
        // تعریف خراب قدیمی هم در سررسیدهای تکرارشونده نمی‌آید.
        val dues = FinanceCalculator.recurringDues(
            FinanceData(expenses = listOf(instanceAsDefinition)),
            now = 1_700_000_000_000,
        )
        assertTrue(dues.isEmpty())
    }

    @Test
    fun percentBelowHundredDoesNotDisplayAsHundred() {
        assertEquals("۹۹٫۹٪", FinanceCalculator.formatGoalPercent(99.96))
        assertEquals("۱۰۰٫۰٪", FinanceCalculator.formatGoalPercent(100.0))
        assertEquals("۱۲۰٫۰٪", FinanceCalculator.formatGoalPercent(120.0))
        assertEquals("۹۹٫۹٪", FinanceCalculator.formatProfitPercent(9_996))
        assertEquals("۱۰۰٫۰٪", FinanceCalculator.formatProfitPercent(10_000))
    }
}
