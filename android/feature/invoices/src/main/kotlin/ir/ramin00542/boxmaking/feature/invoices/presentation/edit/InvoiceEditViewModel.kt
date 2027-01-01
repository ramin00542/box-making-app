package ir.ramin00542.boxmaking.feature.invoices.presentation.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.app.Application
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import ir.ramin00542.boxmaking.core.common.parseMoneyInput
import ir.ramin00542.boxmaking.core.common.parseOptionalLong
import ir.ramin00542.boxmaking.core.common.toDisplayMoneyValue
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.deleteWorkshopPhotoFile
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceExtraCharge
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DEFAULT_VAT_BASIS_POINTS
import ir.ramin00542.boxmaking.feature.invoices.domain.model.MAX_SURCHARGE_BASIS_POINTS
import ir.ramin00542.boxmaking.feature.invoices.domain.model.MAX_VAT_BASIS_POINTS
import ir.ramin00542.boxmaking.feature.invoices.domain.model.UnitDiscountMode
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.AddQuickCustomerUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.model.computeTotals
import ir.ramin00542.boxmaking.feature.invoices.domain.model.deriveStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.invoiceExtraFeeFormText
import ir.ramin00542.boxmaking.feature.invoices.domain.model.isDueDayBeforeIssuedDay
import ir.ramin00542.boxmaking.feature.invoices.domain.model.isUnchangedLegacyDueDate
import ir.ramin00542.boxmaking.feature.invoices.domain.model.remapInvoiceRowErrors
import ir.ramin00542.boxmaking.feature.invoices.domain.model.parseSurchargePercentText
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.GetInvoiceUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveInvoiceCustomerExportInfoUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveInvoiceCustomerOptionsUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveInvoiceTemplateOptionsUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SaveInvoiceResult
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SaveInvoiceUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SuggestNextInvoiceNumberUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** یک ردیف فرم فاکتور؛ ورودی‌ها متن‌اند تا رقم فارسی ساده باشد. */
data class InvoiceItemRowState(
    val rowId: Long = nextInvoiceRowId(),
    val templateId: Long? = null,
    val description: String = "",
    val quantity: String = "",
    val unitPrice: String = "",
    /** واحد اندازه‌گیری ردیف؛ متن سفارشی هم می‌شود. */
    val unit: String = "عدد",
    val unitDiscountMode: UnitDiscountMode = UnitDiscountMode.AMOUNT,
    /** تخفیف واحد: مبلغ با واحد نمایشی یا درصد اعشاری مثل «۱۰». */
    val unitDiscountText: String = "",
    /** قیمت خرید هر واحد با واحد نمایشی؛ خالی یعنی ثبت نشده و سود نامشخص است. */
    val purchaseUnitPrice: String = "",
)

/** یک ردیف هزینه اضافی فرم فاکتور؛ عنوان و مبلغ با واحد نمایشی. */
data class InvoiceExtraChargeRowState(
    val rowId: Long = nextInvoiceRowId(),
    val id: Long = 0,
    val title: String = "",
    val amount: String = "",
)

internal val invoiceRowIdCounter = java.util.concurrent.atomic.AtomicLong(0)

internal fun nextInvoiceRowId(): Long = invoiceRowIdCounter.incrementAndGet()

internal fun safeLong(raw: String): Long = try {
    parseOptionalLong(raw) ?: 0
} catch (e: NumberFormatException) {
    0
}

data class InvoiceEditUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val invoiceId: Long = 0,
    val number: String = "",
    val type: InvoiceType = InvoiceType.INVOICE,
    val statusChoice: InvoiceStatus = InvoiceStatus.ISSUED,
    val customerId: Long? = null,
    val customerName: String = "",
    val issuedAtMillis: Long = System.currentTimeMillis(),
    val dueAtMillis: Long? = null,
    val currencyUnit: CurrencyUnit = CurrencyUnit.TOMAN,
    val rows: List<InvoiceItemRowState> = listOf(InvoiceItemRowState()),
    val discount: String = "",
    /** درصد اضافه به متن فارسی/اعشاری، مثل «۷٫۵»؛ خالی یعنی صفر. */
    val surchargePercentText: String = "",
    val deliveryStatus: DeliveryStatus = DeliveryStatus.NOT_SENT,
    /** مسیر فایل خصوصی عکس رسید؛ null یعنی عکس ندارد. */
    val receiptPhotoPath: String? = null,
    val paidAmount: String = "",
    /** یادداشت داخلی؛ در چاپ و پیش‌نمایش دیده نمی‌شود. */
    val notes: String = "",
    /** توضیحات چاپی سند. */
    val printNotes: String = "",
    /** هزینه اضافی (بسته‌بندی/ارسال) با واحد نمایشی فرم. */
    val extraFee: String = "",
    val extraFeeLabel: String = "",
    /** هزینه‌های اضافی چندگانه فرم؛ سند قدیمی تک‌هزینه‌ای یک ردیف می‌شود. */
    val extraCharges: List<InvoiceExtraChargeRowState> = emptyList(),
    val vatEnabled: Boolean = false,
    /** درصد مالیات به متن فارسی/اعشاری؛ پیش‌فرض «۱۰». */
    val vatPercentText: String = "۱۰",
    val fieldErrors: Map<String, String> = emptyMap(),
    /** برنامه برگشت بستانکاری منتظر تأیید کاربر؛ null یعنی هشداری نیست. */
    val pendingCreditReversal:
        ir.ramin00542.boxmaking.feature.invoices.domain.model
            .CreditReversalPlan? = null,
    val notFound: Boolean = false,
    val isDirty: Boolean = false,
) {
    val isNew: Boolean get() = invoiceId == 0L

    /**
     * مبلغ متن فرم (واحد نمایشی) به تومان ذخیره‌شده برای جمع زنده.
     * مبلغ ریالی غیرمضرب ۱۰ هنگام تایپ بریده می‌شود و خطای دقیقش
     * هنگام ذخیره می‌آید؛ جمع زنده همیشه روی تومان حساب می‌شود تا
     * گردکردن درصدها با مبلغ ذخیره‌شده یکی باشد و اختلاف چند ریالی
     * بین جمع زنده و ذخیره پیش نیاید.
     */
    private fun displayToToman(raw: String): Long {
        val value = safeLong(raw)
        return if (currencyUnit == CurrencyUnit.RIAL) value / 10 else value
    }

    /** ردیف‌های فرم به مدل دامنه با تومان ذخیره‌شده، برای جمع زنده. */
    private val tomanItems: List<InvoiceItem>
        get() = rows.mapNotNull { row ->
            val quantity = safeLong(row.quantity)
            val price = displayToToman(row.unitPrice)
            if (quantity <= 0 || quantity > Int.MAX_VALUE || price < 0) {
                null
            } else {
                InvoiceItem(
                    templateId = row.templateId,
                    description = row.description,
                    quantity = quantity.toInt(),
                    unitPrice = price,
                    unit = row.unit.ifBlank { "عدد" },
                    unitDiscountMode = row.unitDiscountMode,
                    unitDiscountValue = when (row.unitDiscountMode) {
                        UnitDiscountMode.AMOUNT ->
                            displayToToman(row.unitDiscountText)
                                .coerceAtLeast(0)
                        UnitDiscountMode.PERCENT ->
                            (parseSurchargePercentText(row.unitDiscountText) ?: 0)
                                .coerceAtLeast(0).toLong()
                    },
                    purchaseUnitPrice = if (row.purchaseUnitPrice.isBlank()) {
                        null
                    } else {
                        displayToToman(row.purchaseUnitPrice)
                            .coerceAtLeast(0)
                    },
                )
            }
        }

    /** درصد اضافه خوانده‌شده؛ متن خالی صفر و متن نامعتبر null است. */
    val surchargeBasisPoints: Int?
        get() = if (surchargePercentText.isBlank()) {
            0
        } else {
            parseSurchargePercentText(surchargePercentText)
        }

    /** درصد مالیات خوانده‌شده؛ متن خالی پیش‌فرض و متن نامعتبر null است. */
    val vatBasisPoints: Int?
        get() = if (vatPercentText.isBlank()) {
            DEFAULT_VAT_BASIS_POINTS
        } else {
            parseSurchargePercentText(vatPercentText)
        }

    // ترتیب محاسبه همان دامنه است: جمع ردیف‌ها، درصد اضافه، تخفیف کل،
    // هزینه اضافی، مالیات روی مبنای پس از تخفیف و هزینه اضافی، جمع کل.
    // محاسبه روی تومان ذخیره‌شده انجام و نتیجه با واحد نمایشی نشان
    // داده می‌شود؛ در حالت ریال درصدها روی مبلغ ریالی گرد نمی‌شوند
    // تا جمع زنده دقیقاً همان جمع ذخیره‌شده باشد.
    /** ردیف‌های هزینه اضافی فرم به مدل دامنه با تومان ذخیره‌شده. */
    val tomanExtraCharges: List<InvoiceExtraCharge>
        get() = extraCharges.mapIndexed { index, row ->
            InvoiceExtraCharge(
                id = row.id,
                title = row.title.trim(),
                amount = displayToToman(row.amount).coerceAtLeast(0),
                sortOrder = index,
            )
        }

    private val liveTotals
        get() = computeTotals(
            items = tomanItems,
            discount = displayToToman(discount).coerceAtLeast(0),
            paidAmount = displayToToman(paidAmount).coerceAtLeast(0),
            surchargeBasisPoints = surchargeBasisPoints ?: 0,
            extraFee = displayToToman(extraFee).coerceAtLeast(0),
            vatEnabled = vatEnabled,
            vatBasisPoints = vatBasisPoints ?: DEFAULT_VAT_BASIS_POINTS,
            extraCharges = tomanExtraCharges,
        )

    /** سود شناخته‌شده ردیف‌ها با واحد نمایشی؛ بدون قیمت خرید null است. */
    val knownItemProfit: Long?
        get() {
            val priced = tomanItems.filter { it.hasPurchaseUnitPrice }
            if (priced.isEmpty()) return null
            return priced.sumOf { it.lineProfit ?: 0L }.toDisplay()
        }

    /** همه ردیف‌های معتبر فرم قیمت خرید دارند و سود، سود واقعی است؟ */
    val itemProfitIsComplete: Boolean
        get() = tomanItems.isNotEmpty() &&
            tomanItems.all { it.hasPurchaseUnitPrice }

    /** شمار ردیف‌های دارای قیمت خرید برای توضیح سود ناقص. */
    val pricedItemCount: Int
        get() = tomanItems.count { it.hasPurchaseUnitPrice }

    /** اضافه‌پرداخت فرم با واحد نمایشی؛ بستانکاری مشتری می‌شود. */
    val overpaidAmount: Long
        get() {
            val paid = displayToToman(paidAmount).coerceAtLeast(0)
            return maxOf(0L, paid - liveTotals.total).toDisplay()
        }

    private fun Long.toDisplay(): Long = toDisplayMoneyValue(currencyUnit)

    /** جمع زنده ردیف‌ها پس از تخفیف واحد هر ردیف، با واحد نمایشی. */
    val subtotal: Long get() = liveTotals.subtotal.toDisplay()
    /** مبلغ درصد اضافه با واحد نمایشی فرم، برای نمایش زنده کنار درصد. */
    val surchargeAmount: Long get() = liveTotals.surchargeAmount.toDisplay()
    /** تخفیف با واحد نمایشی فرم، برای نمایش در ترتیب محاسبه. */
    val discountAmount: Long
        get() = displayToToman(discount).coerceAtLeast(0).toDisplay()
    val extraFeeAmount: Long get() = liveTotals.extraFee.toDisplay()
    val vatAmount: Long get() = liveTotals.vatAmount.toDisplay()
    val total: Long get() = liveTotals.total.toDisplay()
    val remaining: Long get() = liveTotals.remaining.toDisplay()
}
