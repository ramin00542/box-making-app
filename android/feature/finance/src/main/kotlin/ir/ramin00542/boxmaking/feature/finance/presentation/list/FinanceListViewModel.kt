package ir.ramin00542.boxmaking.feature.finance.presentation.list

import ir.ramin00542.boxmaking.feature.finance.domain.model.previousRange

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import ir.ramin00542.boxmaking.feature.finance.domain.model.CategoryShare
import ir.ramin00542.boxmaking.feature.finance.domain.model.CustomerProfit
import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpensePaymentType
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceData
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriod
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriodComparison
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriodRange
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceSummary
import ir.ramin00542.boxmaking.feature.finance.domain.model.InvoiceProfit
import ir.ramin00542.boxmaking.feature.finance.domain.model.MonthlyFinancePoint
import ir.ramin00542.boxmaking.feature.finance.domain.model.MonthlyGoalProgress
import ir.ramin00542.boxmaking.feature.finance.domain.model.OutstandingInvoice
import ir.ramin00542.boxmaking.feature.finance.domain.model.RecurringExpenseDue
import ir.ramin00542.boxmaking.feature.finance.domain.model.TemplateProfit
import ir.ramin00542.boxmaking.feature.finance.domain.model.UpcomingCheck
import ir.ramin00542.boxmaking.feature.finance.domain.model.UpcomingPayment
import ir.ramin00542.boxmaking.feature.finance.domain.usecase.CreateRecurringExpenseUseCase
import ir.ramin00542.boxmaking.feature.finance.domain.usecase.ObserveFinanceDataUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ir.ramin00542.boxmaking.feature.finance.domain.model.categoryShares
import ir.ramin00542.boxmaking.feature.finance.domain.model.customerProfits
import ir.ramin00542.boxmaking.feature.finance.domain.model.goalProgress
import ir.ramin00542.boxmaking.feature.finance.domain.model.invoiceProfits
import ir.ramin00542.boxmaking.feature.finance.domain.model.monthlyGoalProgress
import ir.ramin00542.boxmaking.feature.finance.domain.model.monthlyPoints
import ir.ramin00542.boxmaking.feature.finance.domain.model.outstandingInvoices
import ir.ramin00542.boxmaking.feature.finance.domain.model.recurringDues
import ir.ramin00542.boxmaking.feature.finance.domain.model.templateProfits
import ir.ramin00542.boxmaking.feature.finance.domain.model.upcomingChecks
import ir.ramin00542.boxmaking.feature.finance.domain.model.upcomingPayments

/** فیلترهای فهرست خرج‌ها؛ خالی یعنی همه. */
data class FinanceFilters(
    val categoryName: String? = null,
    val paymentType: ExpensePaymentType? = null,
    val customerId: Long? = null,
    val fromMillis: Long? = null,
    val toMillis: Long? = null,
) {
    val isActive: Boolean
        get() = categoryName != null || paymentType != null ||
            customerId != null || fromMillis != null || toMillis != null
}

data class FinanceUiState(
    val isLoading: Boolean = true,
    val data: FinanceData = FinanceData(),
    val period: FinancePeriod = FinancePeriod.MONTH,
    val range: FinancePeriodRange = FinanceCalculator.periodRange(
        FinancePeriod.MONTH,
        System.currentTimeMillis(),
    ),
    val summary: FinanceSummary = FinanceSummary(),
    /** مقایسه چهار عدد اصلی با دوره قبل هم‌طول، برای کارت KPI. */
    val comparison: FinancePeriodComparison = FinancePeriodComparison(
        previousRange = FinanceCalculator.previousRange(range),
        previousSummary = FinanceSummary(),
        netProfitChangePercent = null,
        salesChangePercent = null,
        expensesChangePercent = null,
        receivedChangePercent = null,
    ),
    /** پیشرفت هدف سود خالص ماه جاری شمسی؛ هدف صفر یعنی تنظیم‌نشده. */
    val monthlyGoal: MonthlyGoalProgress =
        FinanceCalculator.goalProgress(goalToman = 0L, achievedToman = 0L),
    val categoryShares: List<CategoryShare> = emptyList(),
    val monthlyPoints: List<MonthlyFinancePoint> = emptyList(),
    val invoiceProfits: List<InvoiceProfit> = emptyList(),
    val customerProfits: List<CustomerProfit> = emptyList(),
    val templateProfits: List<TemplateProfit> = emptyList(),
    val upcomingChecks: List<UpcomingCheck> = emptyList(),
    /** چک‌ها و خرج‌های تکرارشونده پیش‌رو در یک فهرست با روز مانده. */
    val upcomingPayments: List<UpcomingPayment> = emptyList(),
    /** ماه شمسی گزارش انتخاب‌شده با چرخ ماه؛ null یعنی دوره عادی. */
    val reportYear: Int? = null,
    val reportMonth: Int? = null,
    /** بازه دلخواه انتخاب‌شده؛ برای برگشت فیلدهای تاریخ بعد از مرگ پروسه. */
    val customFrom: Long? = null,
    val customTo: Long? = null,
    val outstanding: List<OutstandingInvoice> = emptyList(),
    val recurringDues: List<RecurringExpenseDue> = emptyList(),
    val filteredExpenses: List<Expense> = emptyList(),
    val filters: FinanceFilters = FinanceFilters(),
    val message: String? = null,
) {
    val hasAnyData: Boolean
        get() = data.expenses.isNotEmpty() ||
            data.invoices.any { it.isIssuedSale }
}

@HiltViewModel
class FinanceListViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    observeData: ObserveFinanceDataUseCase,
    private val createRecurring: CreateRecurringExpenseUseCase,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private data class Controls(
        val query: String = "",
        val period: FinancePeriod = FinancePeriod.MONTH,
        val customFrom: Long? = null,
        val customTo: Long? = null,
        val filters: FinanceFilters = FinanceFilters(),
        val message: String? = null,
        val reportYear: Int? = null,
        val reportMonth: Int? = null,
    )

    // جستجو و دوره و فیلترها در SavedStateHandle می‌مانند تا مرگ
    // پروسه در پس‌زمینه آن‌ها را بی‌صدا پاک نکند.
    private val controls = MutableStateFlow(
        Controls(
            query = savedStateHandle.get<String>(KEY_QUERY).orEmpty(),
            period = FinancePeriod.entries.firstOrNull {
                it.name == savedStateHandle.get<String>(KEY_PERIOD)
            } ?: FinancePeriod.MONTH,
            customFrom = savedStateHandle.get<Long>(KEY_CUSTOM_FROM),
            customTo = savedStateHandle.get<Long>(KEY_CUSTOM_TO),
            filters = FinanceFilters(
                categoryName = savedStateHandle.get<String>(KEY_FILTER_CATEGORY),
                paymentType = ExpensePaymentType.entries.firstOrNull {
                    it.name == savedStateHandle.get<String>(KEY_FILTER_PAYMENT)
                },
                customerId = savedStateHandle.get<Long>(KEY_FILTER_CUSTOMER),
                fromMillis = savedStateHandle.get<Long>(KEY_FILTER_FROM),
                toMillis = savedStateHandle.get<Long>(KEY_FILTER_TO),
            ),
            reportYear = savedStateHandle.get<Int>(KEY_REPORT_YEAR),
            reportMonth = savedStateHandle.get<Int>(KEY_REPORT_MONTH),
        ),
    )

    private fun persistControls() {
        val control = controls.value
        savedStateHandle[KEY_QUERY] = control.query
        savedStateHandle[KEY_PERIOD] = control.period.name
        savedStateHandle[KEY_CUSTOM_FROM] = control.customFrom
        savedStateHandle[KEY_CUSTOM_TO] = control.customTo
        savedStateHandle[KEY_FILTER_CATEGORY] = control.filters.categoryName
        savedStateHandle[KEY_FILTER_PAYMENT] = control.filters.paymentType?.name
        savedStateHandle[KEY_FILTER_CUSTOMER] = control.filters.customerId
        savedStateHandle[KEY_FILTER_FROM] = control.filters.fromMillis
        savedStateHandle[KEY_FILTER_TO] = control.filters.toMillis
        savedStateHandle[KEY_REPORT_YEAR] = control.reportYear
        savedStateHandle[KEY_REPORT_MONTH] = control.reportMonth
    }

    private fun updateControls(transform: (Controls) -> Controls) {
        controls.update(transform)
        persistControls()
    }
    val searchQuery: StateFlow<String> = controls
        .map { it.query }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    val uiState: StateFlow<FinanceUiState> = combine(
        observeData(),
        controls,
        settingsRepository.settings,
    ) { data, control, settings ->
        val now = System.currentTimeMillis()
        val range = if (control.reportYear != null && control.reportMonth != null) {
            FinanceCalculator.monthRange(control.reportYear, control.reportMonth)
        } else if (control.period == FinancePeriod.CUSTOM &&
            control.customFrom != null && control.customTo != null
        ) {
            FinanceCalculator.customRange(control.customFrom, control.customTo)
        } else if (control.period == FinancePeriod.CUSTOM) {
            FinanceCalculator.periodRange(FinancePeriod.MONTH, now)
                .copy(label = "بازه دلخواه")
        } else {
            FinanceCalculator.periodRange(control.period, now)
        }
        FinanceUiState(
            isLoading = false,
            data = data,
            period = control.period,
            range = range,
            summary = FinanceCalculator.summary(data, range),
            comparison = FinanceCalculator.periodComparison(data, range, now),
            monthlyGoal = FinanceCalculator.monthlyGoalProgress(
                data = data,
                goalToman = settings.monthlyGoalToman,
                now = now,
            ),
            categoryShares = FinanceCalculator.categoryShares(data, range),
            monthlyPoints = FinanceCalculator.monthlyPoints(data, now),
            invoiceProfits = FinanceCalculator.invoiceProfits(data),
            customerProfits = FinanceCalculator.customerProfits(data),
            templateProfits = FinanceCalculator.templateProfits(data),
            upcomingChecks = FinanceCalculator.upcomingChecks(data, now),
            upcomingPayments = FinanceCalculator.upcomingPayments(data, now),
            reportYear = control.reportYear,
            reportMonth = control.reportMonth,
            customFrom = control.customFrom,
            customTo = control.customTo,
            outstanding = FinanceCalculator.outstandingInvoices(data),
            recurringDues = FinanceCalculator.recurringDues(data, now),
            filteredExpenses = filterExpenses(data.expenses, control),
            filters = control.filters,
            message = control.message,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FinanceUiState(),
    )

    private fun filterExpenses(
        expenses: List<Expense>,
        control: Controls,
    ): List<Expense> {
        val query = control.query.trim()
        val digits = normalizeNumberText(query).filter { it.isDigit() }
        val filters = control.filters
        val from = filters.fromMillis?.let {
            FinanceCalculator.startOfDayMillis(it)
        }
        val toExclusive = filters.toMillis?.let {
            FinanceCalculator.customRange(it, it).endMillis
        }
        return expenses.filter { expense ->
            (filters.categoryName == null ||
                expense.categoryName == filters.categoryName) &&
                (filters.paymentType == null ||
                    expense.paymentType == filters.paymentType) &&
                (filters.customerId == null ||
                    expense.customerId == filters.customerId) &&
                (from == null || expense.expenseAt >= from) &&
                (toExclusive == null || expense.expenseAt < toExclusive) &&
                (query.isBlank() ||
                    expense.title.contains(query, ignoreCase = true) ||
                    expense.categoryLabel.contains(query, ignoreCase = true) ||
                    expense.customerName?.contains(query, ignoreCase = true) == true ||
                    expense.templateName?.contains(query, ignoreCase = true) == true ||
                    expense.notes?.contains(query, ignoreCase = true) == true ||
                    (digits.isNotEmpty() && (
                        expense.invoiceNumber?.contains(digits) == true ||
                            expense.checkNumber?.contains(digits) == true
                        )))
        }
    }

    fun onSearchQueryChange(query: String) =
        updateControls { it.copy(query = query) }

    fun onPeriodChange(period: FinancePeriod) = updateControls {
        it.copy(
            period = period,
            message = null,
            reportYear = null,
            reportMonth = null,
        )
    }

    /** انتخاب ماه گزارش با چرخ ماه؛ بازه دقیق همان ماه شمسی می‌شود. */
    fun onReportMonthChange(year: Int, month: Int) = updateControls {
        it.copy(
            period = FinancePeriod.CUSTOM,
            reportYear = year,
            reportMonth = month.coerceIn(1, 12),
            message = null,
        )
    }

    fun onCustomFromChange(millis: Long?) = updateControls {
        it.copy(
            customFrom = millis,
            period = FinancePeriod.CUSTOM,
            reportYear = null,
            reportMonth = null,
        )
    }

    fun onCustomToChange(millis: Long?) = updateControls {
        it.copy(
            customTo = millis,
            period = FinancePeriod.CUSTOM,
            reportYear = null,
            reportMonth = null,
        )
    }

    fun onFiltersChange(filters: FinanceFilters) =
        updateControls { it.copy(filters = filters) }

    fun clearFilters() = updateControls { it.copy(filters = FinanceFilters()) }

    fun onCreateRecurring(definitionId: Long) {
        viewModelScope.launch {
            val created = try {
                createRecurring(definitionId)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                controls.update {
                    it.copy(message = "ثبت خرج این ماه انجام نشد؛ دوباره تلاش کن.")
                }
                return@launch
            }
            controls.update {
                it.copy(
                    message = if (created) {
                        "خرج این ماه ثبت شد."
                    } else {
                        "خرج این ماه قبلاً ثبت شده بود."
                    },
                )
            }
        }
    }

    fun clearMessage() = controls.update { it.copy(message = null) }

    /**
     * ذخیره هدف سود خالص ماهانه به تومان در تنظیمات ماندگار؛ صفر یعنی
     * هدف تنظیم نشده است و کارت هدف دعوت به تنظیم نشان می‌دهد.
     */
    fun onMonthlyGoalChange(goalToman: Long) {
        settingsRepository.update {
            it.copy(monthlyGoalToman = goalToman.coerceAtLeast(0L))
        }
    }

    private companion object {
        const val KEY_QUERY = "finance_list_query"
        const val KEY_PERIOD = "finance_list_period"
        const val KEY_CUSTOM_FROM = "finance_list_custom_from"
        const val KEY_CUSTOM_TO = "finance_list_custom_to"
        const val KEY_FILTER_CATEGORY = "finance_list_filter_category"
        const val KEY_FILTER_PAYMENT = "finance_list_filter_payment"
        const val KEY_FILTER_CUSTOMER = "finance_list_filter_customer"
        const val KEY_FILTER_FROM = "finance_list_filter_from"
        const val KEY_FILTER_TO = "finance_list_filter_to"
        const val KEY_REPORT_YEAR = "finance_list_report_year"
        const val KEY_REPORT_MONTH = "finance_list_report_month"
    }
}
