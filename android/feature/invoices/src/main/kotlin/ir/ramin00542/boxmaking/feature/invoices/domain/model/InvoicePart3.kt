package ir.ramin00542.boxmaking.feature.invoices.domain.model

import ir.ramin00542.boxmaking.core.common.initialInvoiceCounter
import ir.ramin00542.boxmaking.core.common.nextInvoiceNumberFromCounter
import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import java.math.BigInteger

/**
 * اعتبارسنجی فاکتور؛ همان قواعد نسخه وب با پیام فارسی کنار هر فیلد.
 * جمع‌ها و وضعیت قبل از ذخیره در UseCase از ردیف‌ها حساب می‌شوند.
 */
object InvoiceValidator {

    fun validate(invoice: Invoice): Map<String, String> {
        val errors = mutableMapOf<String, String>()

        when {
            invoice.number.isBlank() -> errors["number"] = "شماره فاکتور را وارد کن."
            invoice.number.length > 40 -> errors["number"] = "شماره فاکتور خیلی بلند است."
        }
        if (invoice.issuedAt <= 0L) errors["issuedAt"] = "تاریخ صدور را وارد کن."
        if (isDueDayBeforeIssuedDay(invoice.dueAt, invoice.issuedAt)) {
            errors["dueAt"] = "سررسید نمی‌تواند قبل از تاریخ صدور باشد."
        }
        if (invoice.discount < 0) errors["discount"] = "تخفیف نمی‌تواند منفی باشد."
        // وقتی فهرست هزینه‌های اضافی هست همان‌ها مبنایند و مقدار
        // قدیمی فقط جمع سازگاری است؛ منفی‌بودن ردیف‌ها جدا بررسی می‌شود.
        if (invoice.extraCharges.isEmpty() && invoice.extraFee < 0) {
            errors["extraFee"] = "هزینه اضافی نمی‌تواند منفی باشد."
        }
        invoice.extraCharges.forEachIndexed { index, charge ->
            when {
                charge.title.isBlank() ->
                    errors["extraCharge-$index"] =
                        "عنوان هزینه اضافی ${index + 1} را وارد کن."
                charge.amount < 0 ->
                    errors["extraCharge-$index"] =
                        "مبلغ هزینه اضافی ${index + 1} نمی‌تواند منفی باشد."
            }
        }
        when {
            invoice.vatBasisPoints < 0 ->
                errors["vat"] = "درصد مالیات نمی‌تواند منفی باشد."
            invoice.vatBasisPoints > MAX_VAT_BASIS_POINTS ->
                errors["vat"] = "درصد مالیات نمی‌تواند از ۱۰۰ درصد بیشتر باشد."
        }
        if (invoice.paidAmount < 0) {
            errors["paidAmount"] = "پرداخت‌شده نمی‌تواند منفی باشد."
        }
        when {
            invoice.surchargeBasisPoints < 0 ->
                errors["surcharge"] = "درصد اضافه نمی‌تواند منفی باشد."
            invoice.surchargeBasisPoints > MAX_SURCHARGE_BASIS_POINTS ->
                errors["surcharge"] =
                    "درصد اضافه بیش از حد بزرگ است (حداکثر ۱۰۰۰ درصد)."
        }

        invoice.items.forEachIndexed { index, item ->
            when {
                item.description.isBlank() ->
                    errors["item-$index"] = "شرح ردیف ${index + 1} را وارد کن."
                item.quantity <= 0 ->
                    errors["item-$index"] =
                        "تعداد ردیف ${index + 1} باید عدد صحیح بزرگ‌تر از صفر باشد."
                item.unitPrice < 0 ->
                    errors["item-$index"] =
                        "قیمت واحد ردیف ${index + 1} باید عدد صحیح تومان و نامنفی باشد."
                item.unit.isBlank() ->
                    errors["item-$index"] = "واحد ردیف ${index + 1} را وارد کن."
                item.unitDiscountValue < 0 ->
                    errors["item-$index"] =
                        "تخفیف واحد ردیف ${index + 1} نمی‌تواند منفی باشد."
                item.unitDiscountMode == UnitDiscountMode.PERCENT &&
                    item.unitDiscountValue > 10_000 ->
                    errors["item-$index"] =
                        "درصد تخفیف واحد ردیف ${index + 1} نمی‌تواند از ۱۰۰ بیشتر باشد."
                item.unitDiscountMode == UnitDiscountMode.AMOUNT &&
                    item.unitDiscountValue > item.unitPrice ->
                    errors["item-$index"] =
                        "تخفیف واحد ردیف ${index + 1} نمی‌تواند از قیمت واحد بیشتر باشد."
                item.purchaseUnitPrice != null && item.purchaseUnitPrice < 0 ->
                    errors["item-$index"] =
                        "قیمت خرید ردیف ${index + 1} نمی‌تواند منفی باشد."
            }
        }
        if (invoice.items.isEmpty()) {
            errors["items"] = "دست‌کم یک ردیف کالا یا خدمت لازم است."
        }

        val totals = computeTotals(
            invoice.items,
            invoice.discount,
            invoice.paidAmount,
            invoice.surchargeBasisPoints,
            invoice.extraFee,
            invoice.vatEnabled,
            invoice.vatBasisPoints,
            invoice.extraCharges,
        )
        if (totals.overflow) {
            errors["form"] =
                "مبلغ‌ها بیش از حد بزرگ‌اند و جمع فاکتور قابل محاسبه نیست."
        }
        // تخفیف بعد از درصد اضافه و پیش از هزینه اضافی کم می‌شود، پس
        // سقفش جمع ردیف‌ها و درصد اضافه و هزینه اضافی با هم است تا مبنای
        // مالیات منفی نشود. مقایسه بدون جمع‌کردن تا سقف تخفیف سرریز نکند.
        if (!totals.overflow && "discount" !in errors &&
            invoice.discount - totals.surchargeAmount - totals.extraFee >
            totals.subtotal
        ) {
            errors["discount"] =
                "تخفیف نمی‌تواند از جمع ردیف‌ها، درصد اضافه و هزینه اضافی بیشتر باشد."
        }
        // پرداخت‌شده بیشتر از جمع کل خطا نیست: سند تسویه است و
        // اضافه‌اش بستانکاری مشتق‌شده مشتری می‌شود.
        return errors
    }

    /**
     * بررسی مبلغ یک پرداخت عادی تازه؛ خطا یا null. پرداخت بیشتر از
     * [remaining] مجاز است و اضافه‌اش بستانکاری مشتری می‌شود، پس
     * مانده سقف پرداخت نیست و فقط برای سازگاری امضا مانده است.
     */
    fun validatePayment(amount: Long?, remaining: Long): String? = when {
        amount == null || amount <= 0 ->
            "مبلغ پرداخت باید عدد صحیح تومان و بزرگ‌تر از صفر باشد."
        else -> null
    }

    /**
     * بررسی اعمال بستانکاری: مبلغ باید مثبت، حداکثر بستانکاری قابل
     * اعمال مشتری و حداکثر مانده همین فاکتور باشد؛ خطا یا null.
     * بررسی نهایی و اتمیک در Repository و داخل تراکنش انجام می‌شود.
     */
    fun validateCreditApplication(
        amount: Long?,
        availableCredit: Long,
        remaining: Long,
    ): String? = when {
        amount == null || amount <= 0 ->
            "مبلغ بستانکاری باید عدد صحیح تومان و بزرگ‌تر از صفر باشد."
        availableCredit <= 0 ->
            "این مشتری بستانکاری قابل اعمال ندارد."
        amount > availableCredit ->
            "مبلغ بستانکاری از بستانکاری قابل اعمال مشتری بیشتر است."
        remaining <= 0 ->
            "این فاکتور مانده‌ای ندارد و بستانکاری رویش اعمال نمی‌شود."
        amount > remaining ->
            "مبلغ بستانکاری از مانده فاکتور بیشتر است."
        else -> null
    }

    /** بررسی جزئیات نوع پرداخت؛ چک بدون شماره یا سررسید خطا می‌دهد. */
    fun validatePaymentDetails(
        type: PaymentType,
        checkNumber: String?,
        checkDueAt: Long?,
    ): String? = when {
        type == PaymentType.CREDIT ->
            "بستانکاری پرداخت عادی نیست و فقط با اعمال بستانکاری ثبت می‌شود."
        type == PaymentType.ADJUSTMENT ->
            "تعدیل پرداخت را کاربر مستقیم ثبت نمی‌کند."
        type != PaymentType.CHECK -> null
        checkNumber.isNullOrBlank() -> "شماره چک را وارد کن."
        checkDueAt == null -> "سررسید چک را وارد کن."
        else -> null
    }

    /** بررسی کامل پرداخت تازه: مبلغ، مانده و جزئیات چک؛ خطا یا null. */
    fun validatePayment(
        amount: Long?,
        remaining: Long,
        type: PaymentType,
        checkNumber: String?,
        checkDueAt: Long?,
    ): String? = validatePayment(amount, remaining)
        ?: validatePaymentDetails(type, checkNumber, checkDueAt)
}
