package ir.ramin00542.boxmaking.feature.customers

import ir.ramin00542.boxmaking.feature.customers.domain.model.Customer
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerInvoices
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerListItem
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerTemplateSummary
import ir.ramin00542.boxmaking.feature.customers.domain.model.customerMatchesSearch
import ir.ramin00542.boxmaking.feature.customers.domain.model.findDuplicateCustomers
import ir.ramin00542.boxmaking.feature.customers.domain.repository.CustomerRepository
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.SaveCustomerResult
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.SaveCustomerUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class DuplicateFakeCustomerRepository(
    private val existing: List<Customer>,
) : CustomerRepository {
    var saved: Customer? = null
    var failure: Exception? = null

    override fun observeCustomers(query: String): Flow<List<CustomerListItem>> =
        flowOf(emptyList())
    override fun observeCustomer(id: Long): Flow<Customer?> = flowOf(null)
    override suspend fun getCustomer(id: Long): Customer? =
        existing.firstOrNull { it.id == id }
    override suspend fun getAllCustomers(): List<Customer> {
        failure?.let { throw it }
        return existing
    }
    override fun observeTemplates(customerId: Long):
        Flow<List<CustomerTemplateSummary>> = flowOf(emptyList())
    override fun observeInvoices(customerId: Long): Flow<CustomerInvoices> =
        flowOf(CustomerInvoices(emptyList(), 0))
    override suspend fun saveCustomer(customer: Customer): Customer? {
        failure?.let { throw it }
        saved = customer.copy(id = if (customer.id == 0L) 99 else customer.id)
        return saved
    }
    override suspend fun deleteCustomer(customer: Customer) = Unit
}

class CustomerDuplicateTest {

    private val existing = Customer(
        id = 1,
        name = "علی یکتا",
        brand = "برند نمونه",
        mobile = "09123456789",
    )

    @Test
    fun `display name keeps name and brand`() {
        assertEquals("علی یکتا · برند نمونه", existing.displayName)
        assertEquals("علی یکتا", existing.copy(brand = null).displayName)
    }

    @Test
    fun `duplicate is found by normalized name brand and mobile`() {
        val byNameAndBrand = Customer(
            name = "علي يکتا",
            brand = "برند نمونه",
        )
        val byMobile = Customer(
            name = "شخص دیگر",
            mobile = "+98 ۹۱۲ ۳۴۵ ۶۷۸۹",
        )
        assertEquals(
            listOf(existing),
            findDuplicateCustomers(byNameAndBrand, listOf(existing)),
        )
        assertEquals(
            listOf(existing),
            findDuplicateCustomers(byMobile, listOf(existing)),
        )
    }

    @Test
    fun `same name with another brand is not a duplicate`() {
        val otherBranch = Customer(
            name = "علی یکتا",
            brand = "برند دیگری",
            mobile = "09120000000",
        )
        assertTrue(findDuplicateCustomers(otherBranch, listOf(existing)).isEmpty())
        // ویرایش خود مشتری هم تکراری خودش حساب نمی‌شود.
        assertTrue(findDuplicateCustomers(existing, listOf(existing)).isEmpty())
    }

    @Test
    fun `save warns before duplicate and saves after confirmation`() = runTest {
        val repository = DuplicateFakeCustomerRepository(listOf(existing))
        val useCase = SaveCustomerUseCase(repository)
        val candidate = Customer(
            name = "علی یکتا",
            brand = "برند نمونه",
            mobile = "09123456789",
        )

        val warned = useCase(candidate)
        assertTrue(warned is SaveCustomerResult.Duplicate)
        assertNull(repository.saved)

        val saved = useCase(candidate, allowDuplicate = true)
        assertTrue(saved is SaveCustomerResult.Success)
        assertEquals(99L, repository.saved?.id)
    }

    @Test
    fun `database failure is a result not a crash`() = runTest {
        val repository = DuplicateFakeCustomerRepository(emptyList()).apply {
            failure = IllegalStateException("disk full")
        }
        val result = SaveCustomerUseCase(repository)(Customer(name = "مشتری"))
        assertTrue(result is SaveCustomerResult.Failure)
    }

    @Test
    fun `customer search normalizes arabic letters and persian digits`() {
        assertTrue(customerMatchesSearch(existing, "علي"))
        assertTrue(customerMatchesSearch(existing, "۰۹۱۲"))
        assertTrue(customerMatchesSearch(existing, "برند"))
    }

}
