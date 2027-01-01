package ir.ramin00542.boxmaking.feature.invoices

import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.checkMoneyInput
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType
import ir.ramin00542.boxmaking.feature.invoices.presentation.detail.nearestValidRialAmounts
import ir.ramin00542.boxmaking.feature.invoices.presentation.detail.overpaymentExcessToman
import ir.ramin00542.boxmaking.feature.invoices.presentation.detail.paymentButtonState
import ir.ramin00542.boxmaking.feature.invoices.presentation.detail.rialMultipleOfTenError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PaymentRecordStateTest {

    @Test
    fun `overpayment excess is payment minus remaining at least zero`() {
        // کمتر از مانده و دقیقاً مانده اضافه‌ای ندارد.
        assertEquals(0L, overpaymentExcessToman(400_000L, 1_000_000L))
        assertEquals(0L, overpaymentExcessToman(1_000_000L, 1_000_000L))
        assertEquals(0L, overpaymentExcessToman(0L, 1_000_000L))
        // بیشتر از مانده: دقیقاً همان اضافه بستانکاری مشتری می‌شود.
        assertEquals(250_000L, overpaymentExcessToman(1_250_000L, 1_000_000L))
        // مانده صفر یعنی همه پرداخت اضافه است.
        assertEquals(500_000L, overpaymentExcessToman(500_000L, 0L))
    }

    @Test
    fun `nearest valid rial amounts are the multiples of ten around`() {
        assertEquals(
            14_310_000_000L to 14_310_000_010L,
            nearestValidRialAmounts(14_310_000_001L),
        )
        assertEquals(0L to 10L, nearestValidRialAmounts(1L))
        assertEquals(100L to 100L, nearestValidRialAmounts(100L))
    }

    @Test
    fun `rial error names nearest valid amounts in persian`() {
        val error = rialMultipleOfTenError(
            raw = "14310000001",
            unit = CurrencyUnit.RIAL,
        )!!
        assertTrue(error.contains("مضرب ۱۰"))
        assertTrue(error.contains("۱۴٬۳۱۰٬۰۰۰٬۰۰۰"))
        assertTrue(error.contains("۱۴٬۳۱۰٬۰۰۰٬۰۱۰"))
        // مبلغ درست، تومان، خالی و صفر پیام مضرب نمی‌گیرند.
        assertNull(
            rialMultipleOfTenError("14310000010", CurrencyUnit.RIAL),
        )
        assertNull(rialMultipleOfTenError("14310000001", CurrencyUnit.TOMAN))
        assertNull(rialMultipleOfTenError("", CurrencyUnit.RIAL))
        assertNull(rialMultipleOfTenError("0", CurrencyUnit.RIAL))
        // کمتر از ۱۰ فقط پیشنهاد ۱۰ ریال دارد، نه صفر.
        val small = rialMultipleOfTenError("۵", CurrencyUnit.RIAL)!!
        assertTrue(small.contains("۱۰ ریال"))
        assertFalse(small.contains("۰ یا"))
    }

    @Test
    fun `overpayment keeps record button enabled`() {
        // مبلغ عکس کاربر: اضافه‌پرداخت ریالی معتبر.
        val check = checkMoneyInput(
            raw = "143100000100",
            unit = CurrencyUnit.RIAL,
            allowEmpty = true,
        )
        val state = paymentButtonState(
            check = check,
            remainingToman = 1_000_000L,
            isBusy = false,
            paymentType = PaymentType.CASH,
            checkNumber = "",
            checkDueAtMillis = null,
        )
        assertTrue(state.enabled)
        assertNull(state.disabledReason)
        assertTrue(state.isOverpayment)
        // ذخیره تومان صحیح است.
        assertEquals(14_310_000_010L, check.amountToman)
    }

    @Test
    fun `invalid empty busy and incomplete check give clear reason`() {
        val invalid = checkMoneyInput(
            raw = "14310000001",
            unit = CurrencyUnit.RIAL,
            allowEmpty = true,
        )
        val invalidState = paymentButtonState(
            check = invalid,
            remainingToman = 1_000L,
            isBusy = false,
            paymentType = PaymentType.CASH,
            checkNumber = "",
            checkDueAtMillis = null,
            amountError = rialMultipleOfTenError(
                "14310000001",
                CurrencyUnit.RIAL,
            ),
        )
        assertFalse(invalidState.enabled)
        assertTrue(invalidState.disabledReason!!.contains("۱۴٬۳۱۰٬۰۰۰٬۰۱۰"))

        val emptyState = paymentButtonState(
            check = checkMoneyInput("", CurrencyUnit.RIAL, allowEmpty = true),
            remainingToman = 1_000L,
            isBusy = false,
            paymentType = PaymentType.CASH,
            checkNumber = "",
            checkDueAtMillis = null,
        )
        assertFalse(emptyState.enabled)
        assertTrue(emptyState.disabledReason!!.contains("مبلغ پرداخت"))

        val valid = checkMoneyInput("10000", CurrencyUnit.RIAL)
        val busyState = paymentButtonState(
            check = valid,
            remainingToman = 1_000L,
            isBusy = true,
            paymentType = PaymentType.CASH,
            checkNumber = "",
            checkDueAtMillis = null,
        )
        assertFalse(busyState.enabled)
        assertTrue(busyState.disabledReason!!.isNotBlank())

        val checkState = paymentButtonState(
            check = valid,
            remainingToman = 1_000L,
            isBusy = false,
            paymentType = PaymentType.CHECK,
            checkNumber = "",
            checkDueAtMillis = null,
        )
        assertFalse(checkState.enabled)
        assertTrue(checkState.disabledReason!!.contains("شماره چک"))
    }
}
