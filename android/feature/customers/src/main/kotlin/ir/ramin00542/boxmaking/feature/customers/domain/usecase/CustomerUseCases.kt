package ir.ramin00542.boxmaking.feature.customers.domain.usecase

import ir.ramin00542.boxmaking.feature.customers.domain.model.Customer
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerInvoices
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerListItem
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerTemplateSummary
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerValidator
import ir.ramin00542.boxmaking.feature.customers.domain.model.findDuplicateCustomers
import ir.ramin00542.boxmaking.feature.customers.domain.repository.CustomerRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

class ObserveCustomersUseCase @Inject constructor(
    private val repository: CustomerRepository,
) {
    operator fun invoke(query: String): Flow<List<CustomerListItem>> =
        repository.observeCustomers(query.trim())
}

class ObserveCustomerUseCase @Inject constructor(
    private val repository: CustomerRepository,
) {
    operator fun invoke(id: Long): Flow<Customer?> = repository.observeCustomer(id)
}

class GetCustomerUseCase @Inject constructor(
    private val repository: CustomerRepository,
) {
    suspend operator fun invoke(id: Long): Customer? = repository.getCustomer(id)
}

class ObserveCustomerTemplatesUseCase @Inject constructor(
    private val repository: CustomerRepository,
) {
    operator fun invoke(customerId: Long): Flow<List<CustomerTemplateSummary>> =
        repository.observeTemplates(customerId)
}

class ObserveCustomerInvoicesUseCase @Inject constructor(
    private val repository: CustomerRepository,
) {
    operator fun invoke(customerId: Long): Flow<CustomerInvoices> =
        repository.observeInvoices(customerId)
}

/** نتیجه ذخیره مشتری: موفق، خطای فیلد، تکراریِ نیازمند تأیید، یا خطای دیتابیس. */
sealed interface SaveCustomerResult {
    data class Success(val customer: Customer) : SaveCustomerResult
    data class Invalid(val fieldErrors: Map<String, String>) : SaveCustomerResult

    /** مشتری مشابه هست؛ ذخیره فقط با تأیید صریح کاربر ادامه پیدا می‌کند. */
    data class Duplicate(val existing: List<Customer>) : SaveCustomerResult
    data class Failure(val message: String) : SaveCustomerResult
}

/** نتیجه حذف مشتری با پیام کاربر هنگام خطای دیتابیس. */
sealed interface DeleteCustomerResult {
    data object Success : DeleteCustomerResult
    data class Failure(val message: String) : DeleteCustomerResult
}

class SaveCustomerUseCase @Inject constructor(
    private val repository: CustomerRepository,
) {
    /**
     * ذخیره مشتری. اگر مشتری مشابهی (نام و برند یا موبایل نرمال‌شده)
     * هست و [allowDuplicate] داده نشده، چیزی ذخیره نمی‌شود و نتیجه
     * [SaveCustomerResult.Duplicate] برمی‌گردد تا کاربر تصمیم بگیرد؛
     * داده موجود هیچ‌وقت خودکار ادغام یا عوض نمی‌شود.
     */
    suspend operator fun invoke(
        customer: Customer,
        allowDuplicate: Boolean = false,
    ): SaveCustomerResult {
        val cleaned = CustomerValidator.cleaned(customer)
        val errors = CustomerValidator.validate(cleaned)
        if (errors.isNotEmpty()) return SaveCustomerResult.Invalid(errors)
        if (!allowDuplicate) {
            val duplicates = try {
                findDuplicateCustomers(cleaned, repository.getAllCustomers())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                return SaveCustomerResult.Failure(
                    "خواندن مشتری‌ها انجام نشد؛ دوباره تلاش کن.",
                )
            }
            if (duplicates.isNotEmpty()) {
                return SaveCustomerResult.Duplicate(duplicates)
            }
        }
        val saved = try {
            repository.saveCustomer(cleaned)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return SaveCustomerResult.Failure(
                "ذخیره مشتری انجام نشد؛ حافظه گوشی را بررسی کن و دوباره تلاش کن.",
            )
        }
        return if (saved == null) {
            SaveCustomerResult.Invalid(
                mapOf("form" to "این مشتری حذف شده و ذخیره انجام نشد."),
            )
        } else {
            SaveCustomerResult.Success(saved)
        }
    }
}

class DeleteCustomerUseCase @Inject constructor(
    private val repository: CustomerRepository,
) {
    suspend operator fun invoke(
        customer: Customer,
    ): DeleteCustomerResult = try {
        repository.deleteCustomer(customer)
        DeleteCustomerResult.Success
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        DeleteCustomerResult.Failure(
            "حذف مشتری انجام نشد؛ مشتری و اتصال‌هایش سر جایشان ماندند.",
        )
    }
}
