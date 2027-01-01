package ir.ramin00542.boxmaking.feature.finance.domain.model

import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.JalaliCalendar
import ir.ramin00542.boxmaking.core.common.JalaliDate
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import java.math.BigInteger
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** اعتبارسنجی خرج؛ خطا کنار همان فیلد برمی‌گردد. */
object ExpenseValidator {

    fun validate(expense: Expense): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (expense.title.isBlank()) {
            errors["title"] = "عنوان خرج را وارد کن."
        }
        if (expense.amount <= 0L) {
            errors["amount"] = "مبلغ خرج باید عدد صحیح و بیشتر از صفر باشد."
        }
        if (expense.categoryName.isBlank()) {
            errors["category"] = "دسته خرج را انتخاب کن."
        }
        if (normalizeExpenseCategoryName(expense.categoryName) ==
            BLADE_CATEGORY_NAME && expense.categoryDetail.isNullOrBlank()
        ) {
            errors["categoryDetail"] =
                "در دسته تیغ و قالب و زینک دست‌کم یکی از تیغ، قالب " +
                    "یا زینک را تیک بزن."
        }
        if (expense.expenseAt <= 0L) {
            errors["expenseAt"] = "تاریخ خرج را از تقویم شمسی انتخاب کن."
        }
        if (expense.paymentType == ExpensePaymentType.CHECK) {
            // نمونه ساخته‌شده از خرج تکرارشونده چکی شماره چک تازه‌اش
            // را هنوز ندارد؛ ویرایشش نباید تا ثبت شماره چک قفل شود.
            // شماره را هر وقت چک صادر شد در همان فرم وارد می‌کند و
            // تعریف تکرارشونده و خرج عادی همچنان شماره می‌خواهند.
            val isRecurringInstance = expense.recurringSourceId != null &&
                !expense.isRecurring
            if (expense.checkNumber.isNullOrBlank() && !isRecurringInstance) {
                errors["checkNumber"] = "شماره چک را وارد کن."
            }
            if (expense.checkDueAt == null) {
                errors["checkDueAt"] = "سررسید چک را از تقویم شمسی انتخاب کن."
            }
        }
        if (expense.isRecurring && expense.recurringSourceId != null) {
            errors["recurringDay"] = "این خرج نمونه تکرارشونده است و خودش تعریف تکرارشونده نمی‌شود."
        } else if (expense.isRecurring) {
            if (expense.recurringDay == null || expense.recurringDay !in 1..31) {
                errors["recurringDay"] = "روز سررسید باید عددی بین ۱ تا ۳۱ باشد."
            }
        }
        return errors
    }
}
