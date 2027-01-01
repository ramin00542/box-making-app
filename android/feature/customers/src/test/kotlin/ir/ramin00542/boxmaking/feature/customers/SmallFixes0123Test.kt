package ir.ramin00542.boxmaking.feature.customers

import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.feature.customers.domain.model.Customer
import ir.ramin00542.boxmaking.feature.customers.domain.model.customerMatchesSearch
import ir.ramin00542.boxmaking.feature.customers.presentation.customerDeleteMessage
import ir.ramin00542.boxmaking.feature.customers.presentation.customerNeedsSecondDeleteConfirm
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmallFixes0123Test {

    @Test
    fun shortDigitSearchWorksOnTextFields() {
        val customer = Customer(
            name = "شیرینی‌سرای ۲۴",
            brand = "برند ۷",
            mobile = "09123456789",
            address = "خیابان ۱۲",
        )
        assertTrue(customerMatchesSearch(customer, "۲۴"))
        assertTrue(customerMatchesSearch(customer, "7"))
        assertTrue(customerMatchesSearch(customer, "۱۲"))
        assertFalse(customerMatchesSearch(customer, "۹۹"))
        // جستجوی شماره با دست‌کم سه رقم مثل قبل روی موبایل کار می‌کند.
        assertTrue(customerMatchesSearch(customer, "۹۱۲"))
    }

    @Test
    fun deleteMessageShowsBalanceAndCreditWithSecondConfirm() {
        val message = customerDeleteMessage(
            balanceToman = 250_000,
            availableCreditToman = 40_000,
            unit = CurrencyUnit.TOMAN,
        )
        assertTrue(message.contains("مانده حساب مشتری"))
        assertTrue(message.contains("بستانکاری قابل اعمال"))
        assertTrue(message.contains("تأیید دوم"))
        assertTrue(customerNeedsSecondDeleteConfirm(250_000, 0))
        assertTrue(customerNeedsSecondDeleteConfirm(-10_000, 0))
        assertTrue(customerNeedsSecondDeleteConfirm(0, 40_000))
        assertFalse(customerNeedsSecondDeleteConfirm(0, 0))
        val settled = customerDeleteMessage(0, 0, CurrencyUnit.TOMAN)
        assertTrue(settled.contains("مانده‌ای ندارد"))
        assertFalse(settled.contains("تأیید دوم"))
    }
}
