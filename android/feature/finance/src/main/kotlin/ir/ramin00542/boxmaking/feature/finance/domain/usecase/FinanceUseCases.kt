package ir.ramin00542.boxmaking.feature.finance.domain.usecase

import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpenseValidator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceData
import ir.ramin00542.boxmaking.feature.finance.domain.model.InvoiceProfit
import ir.ramin00542.boxmaking.feature.finance.domain.repository.FinanceRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ir.ramin00542.boxmaking.feature.finance.domain.model.invoiceProfit

class ObserveFinanceDataUseCase @Inject constructor(
    private val repository: FinanceRepository,
) {
    operator fun invoke(): Flow<FinanceData> = repository.observeData()
}

class ObserveExpenseUseCase @Inject constructor(
    private val repository: FinanceRepository,
) {
    operator fun invoke(id: Long): Flow<Expense?> = repository.observeExpense(id)
}

class GetExpenseUseCase @Inject constructor(
    private val repository: FinanceRepository,
) {
    suspend operator fun invoke(id: Long): Expense? = repository.getExpense(id)
}

sealed interface SaveExpenseResult {
    data class Success(val id: Long) : SaveExpenseResult
    data class Invalid(val fieldErrors: Map<String, String>) : SaveExpenseResult
}

class SaveExpenseUseCase @Inject constructor(
    private val repository: FinanceRepository,
) {
    suspend operator fun invoke(expense: Expense): SaveExpenseResult {
        val errors = ExpenseValidator.validate(expense)
        if (errors.isNotEmpty()) return SaveExpenseResult.Invalid(errors)
        // خطای دیتابیس کرش نمی‌دهد و پیام فارسی فرم می‌شود.
        val id = try {
            // دسته تازه کاربر ماندگار می‌شود تا دفعه بعد در فهرست باشد.
            repository.addCategory(expense.categoryName)
            repository.saveExpense(expense)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            return SaveExpenseResult.Invalid(
                mapOf("form" to "ذخیره خرج انجام نشد؛ دوباره تلاش کن."),
            )
        }
        return if (id == -1L) {
            SaveExpenseResult.Invalid(
                mapOf("form" to "این خرج پیدا نشد؛ شاید حذف شده باشد."),
            )
        } else {
            SaveExpenseResult.Success(id)
        }
    }
}

class DeleteExpenseUseCase @Inject constructor(
    private val repository: FinanceRepository,
) {
    suspend operator fun invoke(expense: Expense) =
        repository.deleteExpense(expense)
}

class AddExpenseCategoryUseCase @Inject constructor(
    private val repository: FinanceRepository,
) {
    suspend operator fun invoke(name: String) = repository.addCategory(name)
}

class CreateRecurringExpenseUseCase @Inject constructor(
    private val repository: FinanceRepository,
) {
    suspend operator fun invoke(definitionId: Long): Boolean =
        repository.createRecurringInstance(
            definitionId = definitionId,
            now = System.currentTimeMillis(),
        )
}

/** سود یک فاکتور برای جزئیات خودش؛ پیش‌فاکتور و لغوشده null است. */
class ObserveInvoiceProfitUseCase @Inject constructor(
    private val repository: FinanceRepository,
) {
    operator fun invoke(invoiceId: Long): Flow<InvoiceProfit?> =
        repository.observeData().map { data ->
            FinanceCalculator.invoiceProfit(data, invoiceId)
        }
}

/** تغییر عکس رسید خرج از صفحه جزئیات؛ بقیه فیلدها دست نمی‌خورند. */
class SetExpenseReceiptPhotoUseCase @Inject constructor(
    private val repository: FinanceRepository,
) {
    suspend operator fun invoke(expenseId: Long, photoPath: String?): Boolean {
        val expense = repository.getExpense(expenseId) ?: return false
        return repository.saveExpense(
            expense.copy(receiptPhotoPath = photoPath),
        ) != -1L
    }
}
