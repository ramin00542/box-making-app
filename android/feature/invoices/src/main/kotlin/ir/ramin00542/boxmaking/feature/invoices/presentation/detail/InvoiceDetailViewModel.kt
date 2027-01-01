package ir.ramin00542.boxmaking.feature.invoices.presentation.detail

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.core.common.checkMoneyInput
import ir.ramin00542.boxmaking.core.designsystem.component.deleteWorkshopPhotoFile
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.HandoverStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolder
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ApplyCustomerCreditUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.CreateInvoiceFolderUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.MoveInvoiceToFolderUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveInvoiceFoldersUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.DeleteInvoiceUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.IssueInvoiceUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.MarkInvoicePaidUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveInvoiceCustomerExportInfoUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveInvoiceUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.RecordPaymentResult
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.RecordPaymentUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.RevertInvoiceToProformaUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SetDeliveryStatusUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SetHandoverStatusUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SetInvoiceStatusUseCase
import ir.ramin00542.boxmaking.feature.finance.domain.usecase.ObserveInvoiceProfitUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.ObserveInvoiceLedgerDocumentsUseCase
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.invoiceHasLedgerDocument
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.SetReceiptPhotoPathUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class InvoiceDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeInvoice: ObserveInvoiceUseCase,
    private val observeCustomerExportInfo:
        ObserveInvoiceCustomerExportInfoUseCase,
    private val recordPayment: RecordPaymentUseCase,
    private val applyCustomerCredit: ApplyCustomerCreditUseCase,
    private val markPaid: MarkInvoicePaidUseCase,
    private val setStatus: SetInvoiceStatusUseCase,
    private val issueInvoice: IssueInvoiceUseCase,
    private val revertToProforma: RevertInvoiceToProformaUseCase,
    private val setDeliveryStatus: SetDeliveryStatusUseCase,
    private val setHandoverStatus: SetHandoverStatusUseCase,
    private val setReceiptPhotoPath: SetReceiptPhotoPathUseCase,
    private val deleteInvoice: DeleteInvoiceUseCase,
    observeInvoiceFolders: ObserveInvoiceFoldersUseCase,
    private val moveInvoiceToFolder: MoveInvoiceToFolderUseCase,
    private val createInvoiceFolder: CreateInvoiceFolderUseCase,
    observeInvoiceProfit: ObserveInvoiceProfitUseCase,
    observeLedgerDocuments: ObserveInvoiceLedgerDocumentsUseCase,
    private val settingsRepository: SettingsRepository,
    private val application: Application,
) : ViewModel() {

    val invoiceId: Long = savedStateHandle.get<Long>(ARG_INVOICE_ID) ?: 0L

    /** پوشه‌های فاکتور برای بخش پوشه و برگه انتقال جزئیات. */
    val folders: StateFlow<List<InvoiceFolder>> =
        observeInvoiceFolders().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    /** انتقال همین فاکتور به پوشه یا بیرون آوردن از پوشه. */
    fun onMoveInvoiceToFolder(
        folderId: Long?,
        onResult: (Boolean) -> Unit,
    ) {
        viewModelScope.launch {
            onResult(moveInvoiceToFolder(invoiceId, folderId))
        }
    }

    /** ساخت پوشه تازه از برگه انتقال جزئیات. */
    fun onCreateFolder(name: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            onResult(createInvoiceFolder(name))
        }
    }

    /** تنظیمات کارگاه برای سربرگ پیش‌نمایش فاکتور. */
    val settings: StateFlow<AppSettings> = settingsRepository.settings

    /**
     * نشانی و مانده کل حساب مشتری سند برای پیش‌نمایش و خروجی؛ با عوض
     * شدن مشتری سند دوباره خوانده می‌شود.
     */
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val customerExportInfo: StateFlow<InvoiceCustomerExportInfo> =
        observeInvoice(invoiceId)
            .map { it?.customerId }
            .distinctUntilChanged()
            .flatMapLatest { customerId ->
                observeCustomerExportInfo(customerId)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = InvoiceCustomerExportInfo(),
            )

    private val local = MutableStateFlow(InvoiceDetailUiState(isLoading = false))

    val uiState: StateFlow<InvoiceDetailUiState> = combine(
        observeInvoice(invoiceId),
        observeInvoiceProfit(invoiceId),
        // سند دفتر داشتن فاکتور برای هشدار پیش از حذف؛ حذف را نمی‌بندد.
        observeLedgerDocuments(),
        local,
    ) { invoice, profit, ledgerDocuments, localState ->
        localState.copy(
            isLoading = false,
            invoice = invoice,
            profit = profit,
            hasLedgerDocument = invoiceHasLedgerDocument(
                invoiceId = invoiceId,
                customerName = invoice?.customerLabel
                    ?: invoice?.customerName,
                salesReturnInvoiceIds =
                    ledgerDocuments.salesReturnInvoiceIds,
                manualLedgerPersonNames =
                    ledgerDocuments.manualLedgerPersonNames,
            ),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InvoiceDetailUiState(),
    )

    /** کلید ارسال متن همراه فایل؛ انتخاب کاربر ماندگار ذخیره می‌شود. */
    fun onShareTextWithFileChange(shareText: Boolean) {
        settingsRepository.update {
            it.copy(shareInvoiceTextWithFile = shareText)
        }
    }

    fun onPaymentTextChange(text: String) {
        local.update {
            it.copy(
                paymentText = text,
                paymentError = null,
                paymentDone = false,
                creditDone = false,
            )
        }
    }

    fun onPaymentTypeChange(type: PaymentType) {
        local.update {
            it.copy(
                paymentType = type,
                paymentError = null,
                checkNumberError = null,
                checkDueError = null,
                paymentDone = false,
            )
        }
    }

    fun onCheckNumberChange(text: String) {
        local.update {
            it.copy(checkNumber = text, checkNumberError = null, paymentDone = false)
        }
    }

    fun onCheckDueAtChange(millis: Long?) {
        local.update {
            it.copy(
                checkDueAtMillis = millis,
                checkDueError = null,
                paymentDone = false,
            )
        }
    }

    /**
     * بررسی فیلدهای چک قبل از صدا زدن UseCase تا خطا کنار همان فیلد دیده
     * شود؛ اعتبارسنجی دامنه هم در UseCase دوباره انجام می‌شود.
     */
    private fun validateCheckFields(): Boolean {
        val state = local.value
        if (state.paymentType != PaymentType.CHECK) return true
        val checkNumberError = if (state.checkNumber.isBlank()) {
            "شماره چک را وارد کن."
        } else {
            null
        }
        val checkDueError = if (state.checkDueAtMillis == null) {
            "سررسید چک را از تقویم شمسی انتخاب کن."
        } else {
            null
        }
        if (checkNumberError == null && checkDueError == null) return true
        local.update {
            it.copy(
                checkNumberError = checkNumberError,
                checkDueError = checkDueError,
                paymentDone = false,
            )
        }
        return false
    }

    private fun paymentCheckNumber(): String? =
        local.value.checkNumber.trim().ifBlank { null }
            .takeIf { local.value.paymentType == PaymentType.CHECK }

    private fun paymentCheckDueAt(): Long? =
        local.value.checkDueAtMillis
            .takeIf { local.value.paymentType == PaymentType.CHECK }

    fun onRecordPayment() {
        if (local.value.isBusy) return
        val invoice = uiState.value.invoice ?: return
        if (!validateCheckFields()) return
        val unit = settingsRepository.settings.value.currencyUnit
        // پرداخت بیشتر از مانده مجاز است؛ اضافه‌اش بستانکاری مشتری
        // می‌شود و پیش‌نمایشش در صفحه روشن دیده می‌شود.
        val check = checkMoneyInput(
            raw = local.value.paymentText,
            unit = unit,
            emptyMessage = "مبلغ پرداخت را وارد کن.",
        )
        val amount = check.amountToman
        if (check.error != null) {
            local.update {
                it.copy(
                    paymentError = rialMultipleOfTenError(
                        raw = local.value.paymentText,
                        unit = unit,
                    ) ?: check.error,
                    paymentDone = false,
                )
            }
            return
        }
        local.update { it.copy(isBusy = true, actionError = null) }
        viewModelScope.launch {
            try {
                when (
                    val result = recordPayment(
                        invoice = invoice,
                        amount = amount,
                        type = local.value.paymentType,
                        checkNumber = paymentCheckNumber(),
                        checkDueAt = paymentCheckDueAt(),
                    )
                ) {
                    is RecordPaymentResult.Success -> local.update {
                        it.copy(
                            paymentText = "",
                            checkNumber = "",
                            checkDueAtMillis = null,
                            paymentError = null,
                            checkNumberError = null,
                            checkDueError = null,
                            paymentDone = true,
                            // بعد از هر پرداخت نوع به نقدی برمی‌گردد تا
                            // تسویه بعدی با چک ناقص گیر نکند.
                            paymentType = PaymentType.CASH,
                        )
                    }
                    is RecordPaymentResult.Invalid -> local.update {
                        it.copy(paymentError = result.message, paymentDone = false)
                    }
                }
            } finally {
                local.update { it.copy(isBusy = false) }
            }
        }
    }

    /**
     * اعمال بستانکاری مشتری روی همین فاکتور؛ فقط بعد از تأیید کاربر
     * در رابط صدا زده می‌شود و مبلغش کمینه بستانکاری و مانده است.
     */
    fun onApplyCustomerCredit(amountToman: Long) {
        if (local.value.isBusy) return
        val invoice = uiState.value.invoice ?: return
        local.update {
            it.copy(isBusy = true, actionError = null, creditDone = false)
        }
        viewModelScope.launch {
            try {
                when (
                    val result = applyCustomerCredit(invoice, amountToman)
                ) {
                    is RecordPaymentResult.Success -> local.update {
                        it.copy(
                            paymentError = null,
                            paymentDone = false,
                            creditDone = true,
                        )
                    }
                    is RecordPaymentResult.Invalid -> local.update {
                        it.copy(actionError = result.message)
                    }
                }
            } finally {
                local.update { it.copy(isBusy = false) }
            }
        }
    }

    fun onMarkPaid() {
        if (local.value.isBusy) return
        // تسویه کامل نباید با چک ناقص (مثلاً بعد از پرداخت چکی قبلی که
        // نوع پرداخت روی چک مانده) گیر کند؛ در این حالت تسویه نقدی است.
        // چک کامل با شماره و سررسید همچنان با همان چک تسویه می‌شود.
        if (local.value.paymentType == PaymentType.CHECK &&
            (local.value.checkNumber.isBlank() ||
                local.value.checkDueAtMillis == null)
        ) {
            local.update {
                it.copy(
                    paymentType = PaymentType.CASH,
                    checkNumber = "",
                    checkDueAtMillis = null,
                    checkNumberError = null,
                    checkDueError = null,
                )
            }
        }
        local.update { it.copy(isBusy = true, actionError = null) }
        viewModelScope.launch {
            try {
                when (
                    val result = markPaid(
                        id = invoiceId,
                        type = local.value.paymentType,
                        checkNumber = paymentCheckNumber(),
                        checkDueAt = paymentCheckDueAt(),
                    )
                ) {
                    is RecordPaymentResult.Success -> local.update {
                        it.copy(
                            paymentText = "",
                            checkNumber = "",
                            checkDueAtMillis = null,
                            paymentError = null,
                            checkNumberError = null,
                            checkDueError = null,
                            paymentDone = true,
                            // بعد از هر پرداخت نوع به نقدی برمی‌گردد تا
                            // تسویه بعدی با چک ناقص گیر نکند.
                            paymentType = PaymentType.CASH,
                        )
                    }
                    is RecordPaymentResult.Invalid -> local.update {
                        it.copy(paymentError = result.message, paymentDone = false)
                    }
                }
            } finally {
                local.update { it.copy(isBusy = false) }
            }
        }
    }

    fun onSetStatus(choice: InvoiceStatus) {
        runAction("تغییر وضعیت انجام نشد؛ سند پرداخت‌شده لغو یا پیش‌نویس نمی‌شود تا پرداختش از گزارش مالی حذف نشود.") { setStatus(invoiceId, choice) }
    }

    /** صدور پیش‌فاکتور یا پیش‌نویس و تبدیلش به فاکتور صادرشده. */
    fun onIssueInvoice() {
        runAction("صدور فاکتور انجام نشد.") { issueInvoice(invoiceId) }
    }

    /** برگرداندن فاکتور صادرشده به پیش‌فاکتور پیش‌نویس. */
    fun onRevertToProforma() {
        runAction("برگرداندن به پیش‌فاکتور انجام نشد؛ سند پرداخت‌شده برنمی‌گردد تا پرداختش از گزارش مالی حذف نشود.") {
            revertToProforma(invoiceId)
        }
    }

    fun onSetDeliveryStatus(status: DeliveryStatus) {
        runAction("تغییر وضعیت ارسال انجام نشد؛ سند پیش‌نویس یا لغوشده ارسال‌شده نمی‌شود.") {
            setDeliveryStatus(invoiceId, status)
        }
    }

    fun onSetHandoverStatus(status: HandoverStatus) {
        runAction("تغییر وضعیت تحویل انجام نشد.") {
            setHandoverStatus(invoiceId, status)
        }
    }

    /**
     * ذخیره مسیر عکس رسید؛ فایل قبلی فقط بعد از ذخیره موفق پاک می‌شود و
     * اگر ذخیره نشد، فایل تازه کپی‌شده بی‌مصرف نمی‌ماند.
     */
    fun onReceiptPhotoPathChange(path: String?) {
        if (local.value.isBusy) return
        val previousPath = uiState.value.invoice?.receiptPhotoPath
        local.update { it.copy(isBusy = true, actionError = null) }
        viewModelScope.launch {
            try {
                if (setReceiptPhotoPath(invoiceId, path)) {
                    if (previousPath != null && previousPath != path) {
                        deleteWorkshopPhotoFile(application, previousPath)
                    }
                } else {
                    if (path != null && path != previousPath) {
                        deleteWorkshopPhotoFile(application, path)
                    }
                    local.update {
                        it.copy(actionError = "ذخیره عکس رسید انجام نشد.")
                    }
                }
            } finally {
                local.update { it.copy(isBusy = false) }
            }
        }
    }

    private fun runAction(errorMessage: String, action: suspend () -> Boolean) {
        if (local.value.isBusy) return
        local.update { it.copy(isBusy = true, actionError = null) }
        viewModelScope.launch {
            try {
                if (!action()) {
                    local.update { it.copy(actionError = errorMessage) }
                }
            } finally {
                local.update { it.copy(isBusy = false) }
            }
        }
    }

    fun dismissCreditReversal() {
        local.update { it.copy(pendingCreditReversal = null) }
    }

    fun confirmCreditReversalAndDelete() {
        local.update { it.copy(pendingCreditReversal = null) }
        onDelete(creditReversalConfirmed = true)
    }

    fun onDelete(creditReversalConfirmed: Boolean = false) {
        if (local.value.isBusy) return
        val invoice = uiState.value.invoice ?: return
        local.update { it.copy(isBusy = true) }
        viewModelScope.launch {
            try {
                // حذف سند منبع بستانکاری اول هشدار با مبلغ می‌خواهد؛
                // فقط با تأیید کاربر حذف و برگشت با هم انجام می‌شوند.
                if (!creditReversalConfirmed) {
                    val plan = deleteInvoice.creditReversalPlan(invoice)
                    if (plan.needsConfirmation) {
                        local.update {
                            it.copy(pendingCreditReversal = plan)
                        }
                        return@launch
                    }
                }
                deleteInvoice(invoice, creditReversalConfirmed)
                // عکس رسید سند حذف‌شده هم از فضای خصوصی پاک می‌شود.
                deleteWorkshopPhotoFile(application, invoice.receiptPhotoPath)
                local.update { it.copy(isDeleted = true) }
            } finally {
                local.update { it.copy(isBusy = false) }
            }
        }
    }

    companion object {
        const val ARG_INVOICE_ID = "invoiceId"
    }
}
