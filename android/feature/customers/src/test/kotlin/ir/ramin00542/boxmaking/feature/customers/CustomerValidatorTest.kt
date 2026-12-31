package ir.ramin00542.boxmaking.feature.customers

import ir.ramin00542.boxmaking.feature.customers.domain.model.Customer
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerInvoiceSummary
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerInvoices
import ir.ramin00542.boxmaking.feature.customers.domain.model.customerOpenRemaining
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerListItem
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerTemplateSummary
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerValidator
import ir.ramin00542.boxmaking.feature.customers.domain.repository.CustomerRepository
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.SaveCustomerResult
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.SaveCustomerUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeCustomerRepository : CustomerRepository {
    var saved: Customer? = null
    override fun observeCustomers(query: String): Flow<List<CustomerListItem>> =
        flowOf(emptyList())
    override fun observeCustomer(id: Long): Flow<Customer?> = flowOf(null)
    override suspend fun getCustomer(id: Long): Customer? = null
    override suspend fun getAllCustomers(): List<Customer> = emptyList()
    override fun observeTemplates(customerId: Long):
        Flow<List<CustomerTemplateSummary>> = flowOf(emptyList())
    override fun observeInvoices(customerId: Long): Flow<CustomerInvoices> =
        flowOf(CustomerInvoices(emptyList(), 0))
    override suspend fun saveCustomer(customer: Customer): Customer? {
        saved = customer.copy(id = 7)
        return saved!!
    }
    override suspend fun deleteCustomer(customer: Customer) = Unit
}

class CustomerValidatorTest {

    @Test
    fun `persian mobile with country code is normalized and accepted`() = runTest {
        val repository = FakeCustomerRepository()
        val result = SaveCustomerUseCase(repository)(
            Customer(name = " فروشگاه نمونه ", mobile = "+98 ۹۱۲ ۳۴۵ ۶۷۸۹"),
        )
        assertTrue(result is SaveCustomerResult.Success)
        assertEquals("فروشگاه نمونه", repository.saved?.name)
        assertEquals("09123456789", repository.saved?.mobile)
    }

    @Test
    fun `invalid mobile and blank name report persian field errors`() {
        val cleaned = CustomerValidator.cleaned(
            Customer(name = "", mobile = "08123456789", phone = "123"),
        )
        val errors = CustomerValidator.validate(cleaned)
        assertEquals(setOf("name", "mobile", "phone"), errors.keys)
    }

    @Test
    fun `valid landline with area code passes`() {
        val cleaned = CustomerValidator.cleaned(
            Customer(name = "مشتری", phone = "۰۲۱-۱۲۳۴۵۶۷۸"),
        )
        assertEquals("02112345678", cleaned.phone)
        assertTrue(CustomerValidator.validate(cleaned).isEmpty())
    }

    @Test
    fun `customer balance counts only issued invoices not proformas`() {
        fun summary(type: String, status: String, total: Long, paid: Long) =
            CustomerInvoiceSummary(
                id = 1,
                number = "1001",
                typeValue = type,
                statusValue = status,
                issuedAt = 1,
                total = total,
                paidAmount = paid,
                itemCount = 1,
            )
        val invoices = listOf(
            summary("invoice", "issued", 1_000_000, 0),
            summary("invoice", "partial", 500_000, 200_000),
            // پیش‌فاکتور بدهی نیست، حتی اگر وضعیتش صادرشده باشد.
            summary("proforma", "issued", 800_000, 0),
            summary("proforma", "partial", 300_000, 100_000),
            summary("invoice", "draft", 400_000, 0),
            summary("invoice", "paid", 600_000, 600_000),
            summary("invoice", "cancelled", 700_000, 0),
        )
        assertEquals(1_300_000L, customerOpenRemaining(invoices))
        assertEquals(0L, customerOpenRemaining(emptyList()))
    }
}
