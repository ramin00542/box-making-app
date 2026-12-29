package ir.ramin00542.boxmaking.feature.customers.domain.usecase

import ir.ramin00542.boxmaking.feature.customers.domain.model.Customer
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerInvoices
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerListItem
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerTemplateSummary
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerValidator
import ir.ramin00542.boxmaking.feature.customers.domain.repository.CustomerRepository
import javax.inject.Inject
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

/** نتیجه ذخیره مشتری: یا موفق است یا خطای فیلدها را برمی‌گرداند. */
sealed interface SaveCustomerResult {
    data class Success(val customer: Customer) : SaveCustomerResult
    data class Invalid(val fieldErrors: Map<String, String>) : SaveCustomerResult
}

class SaveCustomerUseCase @Inject constructor(
    private val repository: CustomerRepository,
) {
    suspend operator fun invoke(customer: Customer): SaveCustomerResult {
        val cleaned = CustomerValidator.cleaned(customer)
        val errors = CustomerValidator.validate(cleaned)
        if (errors.isNotEmpty()) return SaveCustomerResult.Invalid(errors)
        val saved = repository.saveCustomer(cleaned)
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
    suspend operator fun invoke(customer: Customer) = repository.deleteCustomer(customer)
}
