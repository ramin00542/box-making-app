package ir.ramin00542.boxmaking.feature.customers.domain.repository

import ir.ramin00542.boxmaking.feature.customers.domain.model.Customer
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerInvoices
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerListItem
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerTemplateSummary
import kotlinx.coroutines.flow.Flow

/** قرارداد دسترسی به مشتری‌ها (Repository Pattern). */
interface CustomerRepository {

    fun observeCustomers(query: String): Flow<List<CustomerListItem>>

    fun observeCustomer(id: Long): Flow<Customer?>

    suspend fun getCustomer(id: Long): Customer?

    /** همه مشتری‌ها برای بررسی تکراری پیش از ذخیره. */
    suspend fun getAllCustomers(): List<Customer>

    /** قالب‌های این مشتری برای صفحه جزئیات. */
    fun observeTemplates(customerId: Long): Flow<List<CustomerTemplateSummary>>

    /** فاکتورهای این مشتری و مانده حسابش. */
    fun observeInvoices(customerId: Long): Flow<CustomerInvoices>

    /** null یعنی رکورد هنگام ویرایش حذف شده بود و چیزی ذخیره نشد. */
    suspend fun saveCustomer(customer: Customer): Customer?

    /** حذف مشتری قالب و فاکتورهایش را حذف نمی‌کند؛ فقط اتصالشان جدا می‌شود. */
    suspend fun deleteCustomer(customer: Customer)
}
