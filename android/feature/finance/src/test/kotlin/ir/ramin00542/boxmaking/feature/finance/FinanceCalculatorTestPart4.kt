package ir.ramin00542.boxmaking.feature.finance

import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.JalaliDate
import ir.ramin00542.boxmaking.feature.finance.domain.model.BLADE_CATEGORY_NAME
import ir.ramin00542.boxmaking.feature.finance.domain.model.BLADE_CATEGORY_OPTIONS
import ir.ramin00542.boxmaking.feature.finance.domain.model.LEGACY_BLADE_CATEGORY_NAME
import ir.ramin00542.boxmaking.feature.finance.domain.model.buildBladeCategoryDetail
import ir.ramin00542.boxmaking.feature.finance.domain.model.normalizeExpenseCategoryName
import ir.ramin00542.boxmaking.feature.finance.domain.model.parseBladeCategoryDetail
import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpensePaymentType
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpenseValidator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalendarEntryKind
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceData
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceInvoice
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceInvoiceItem
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceLinkOption
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePayment
import ir.ramin00542.boxmaking.feature.finance.domain.model.InvoiceProfitBasis
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriod
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriodRange
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceSummary
import ir.ramin00542.boxmaking.feature.finance.domain.model.UpcomingPaymentKind
import ir.ramin00542.boxmaking.feature.finance.presentation.edit.ExpenseEditUiState
import ir.ramin00542.boxmaking.feature.finance.presentation.edit.decodeExpenseDraft
import ir.ramin00542.boxmaking.feature.finance.presentation.edit.encodeExpenseDraft
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ir.ramin00542.boxmaking.feature.finance.domain.model.frequentExpenseCategories
import ir.ramin00542.boxmaking.feature.finance.domain.model.monthWheelIndex
import ir.ramin00542.boxmaking.feature.finance.domain.model.monthWheelOptions
import ir.ramin00542.boxmaking.feature.finance.domain.model.monthWheelOptionsForSelection
import ir.ramin00542.boxmaking.feature.finance.domain.model.monthlyPoints
import ir.ramin00542.boxmaking.feature.finance.domain.model.recurringInstanceForCurrentMonth

class FinanceCalculatorTestPart4 {
    private val zone: ZoneId = ZoneId.of("Asia/Tehran")

    private fun jalali(year: Int, month: Int, day: Int): Long =
        FinanceCalculator.jalaliToMillis(JalaliDate(year, month, day), zone)

    private fun invoice(
        id: Long = 1,
        total: Long = 1_000_000,
        paid: Long = 400_000,
        type: String = "invoice",
        status: String = "partial",
        issuedAt: Long = jalali(1405, 10, 5),
        customerId: Long? = 7,
        customerName: String? = "مشتری الف",
    ) = FinanceInvoice(
        id = id,
        number = (1000 + id).toString(),
        type = type,
        status = status,
        issuedAt = issuedAt,
        dueAt = null,
        customerId = customerId,
        customerName = customerName,
        total = total,
        paidAmount = paid,
    )

    private fun expense(
        id: Long = 1,
        amount: Long = 300_000,
        at: Long = jalali(1405, 10, 6),
        category: String = "مقوا و ورق",
        invoiceId: Long? = null,
        customerId: Long? = null,
        templateId: Long? = null,
        isRecurring: Boolean = false,
        recurringDay: Int? = null,
    ) = Expense(
        id = id,
        title = "خرج $id",
        amount = amount,
        categoryName = category,
        expenseAt = at,
        invoiceId = invoiceId,
        invoiceNumber = invoiceId?.let { (1000 + it).toString() },
        customerId = customerId,
        customerName = customerId?.let { "مشتری الف" },
        templateId = templateId,
        templateName = templateId?.let { "قالب $it" },
        isRecurring = isRecurring,
        recurringDay = recurringDay,
    )

    @Test
    fun frequentExpenseCategories_frequentThenRecentThenFill() {
        val categoryNames = listOf(
            "مقوا و ورق", "اجاره", "حمل‌ونقل", "چسب و جوهر",
            "برق و آب", "تعمیرات", "متفرقه", "اجاره", "",
        )
        val expenses = listOf(
            expense(id = 1, at = jalali(1405, 10, 3), category = "مقوا و ورق"),
            expense(id = 2, at = jalali(1405, 10, 5), category = "مقوا و ورق"),
            expense(id = 3, at = jalali(1405, 10, 9), category = "مقوا و ورق"),
            expense(id = 4, at = jalali(1405, 10, 4), category = "اجاره"),
            expense(id = 5, at = jalali(1405, 10, 8), category = "اجاره"),
            expense(id = 6, at = jalali(1405, 10, 6), category = "حمل‌ونقل"),
            expense(id = 7, at = jalali(1405, 10, 9), category = "حمل‌ونقل"),
            expense(id = 8, at = jalali(1405, 10, 10), category = "چسب و جوهر"),
            expense(id = 9, at = jalali(1405, 10, 7), category = "برق و آب"),
            // دسته حذف‌شده و خالی، هرچقدر پرتکرار و تازه، نمی‌آیند.
            expense(id = 10, at = jalali(1405, 10, 10), category = "حذف‌شده"),
            expense(id = 11, at = jalali(1405, 10, 10), category = "حذف‌شده"),
            expense(id = 12, at = jalali(1405, 10, 10), category = "حذف‌شده"),
            expense(id = 13, at = jalali(1405, 10, 10), category = " "),
        )
        // پرتکرارها: مقوا (۳)، حمل (۲ و تازه‌تر از اجاره)، اجاره (۲)،
        // چسب (۱ و تازه‌تر از برق)؛ بعد اخیر برق و پرکردن با تعمیرات.
        assertEquals(
            listOf(
                "مقوا و ورق", "حمل‌ونقل", "اجاره",
                "چسب و جوهر", "برق و آب", "تعمیرات",
            ),
            FinanceCalculator.frequentExpenseCategories(
                expenses, categoryNames,
            ),
        )
        assertEquals(
            listOf("مقوا و ورق", "حمل‌ونقل", "اجاره"),
            FinanceCalculator.frequentExpenseCategories(
                expenses, categoryNames, limit = 3,
            ),
        )
        assertTrue(
            FinanceCalculator.frequentExpenseCategories(
                expenses, categoryNames, limit = 0,
            ).isEmpty(),
        )
    }

    @Test
    fun frequentExpenseCategories_noExpensesUsesFirstCategories() {
        val categoryNames = listOf(
            "مقوا و ورق", "", "اجاره", "مقوا و ورق",
            "حمل‌ونقل", "چسب و جوهر", "برق و آب", "تعمیرات", "متفرقه",
        )
        assertEquals(
            listOf(
                "مقوا و ورق", "اجاره", "حمل‌ونقل",
                "چسب و جوهر", "برق و آب", "تعمیرات",
            ),
            FinanceCalculator.frequentExpenseCategories(
                emptyList(), categoryNames,
            ),
        )
    }

    @Test
    fun monthWheel_optionsCrossYearAndIndex() {
        val options = FinanceCalculator.monthWheelOptions(1405, 7)
        // شعاع پیش‌فرض ۲۴ ماه: ۴۹ گزینه و ماه مرکزی وسط چرخ است.
        assertEquals(49, options.size)
        assertEquals("مهر ۱۴۰۵", options[24].label)
        assertEquals(24, FinanceCalculator.monthWheelIndex(options, 1405, 7))
        assertEquals("مهر ۱۴۰۳", options.first().label)
        assertEquals("مهر ۱۴۰۷", options.last().label)

        val crossing = FinanceCalculator.monthWheelOptions(
            1405, 12, radius = 2,
        )
        assertEquals(
            listOf(
                "دی ۱۴۰۵", "بهمن ۱۴۰۵", "اسفند ۱۴۰۵",
                "فروردین ۱۴۰۶", "اردیبهشت ۱۴۰۶",
            ),
            crossing.map { it.label },
        )
        assertEquals(3, FinanceCalculator.monthWheelIndex(crossing, 1406, 1))
        assertEquals(0, FinanceCalculator.monthWheelIndex(crossing, 1405, 10))
        // ماه بیرون چرخ جای ندارد.
        assertEquals(-1, FinanceCalculator.monthWheelIndex(crossing, 1407, 1))

        val single = FinanceCalculator.monthWheelOptions(1405, 7, radius = 0)
        assertEquals(1, single.size)
        assertEquals("مهر ۱۴۰۵", single[0].label)
    }

    @Test
    fun `blade category detail builds parses and validates`() {
        // انتخاب‌گر تازه فقط تیغ و قالب و زینک دارد، بدون «سایر».
        assertEquals(
            listOf("تیغ", "قالب", "زینک"),
            BLADE_CATEGORY_OPTIONS,
        )
        assertEquals(
            "تیغ، زینک",
            buildBladeCategoryDetail(setOf("زینک", "تیغ"), ""),
        )
        // «سایر» قدیمی در ویرایش حفظ می‌شود تا متن قبلی گم نشود.
        assertEquals(
            "قالب، سایر: برش لیزری",
            buildBladeCategoryDetail(
                setOf("سایر", "قالب"),
                "برش لیزری",
            ),
        )
        assertNull(buildBladeCategoryDetail(emptySet(), ""))
        val (selected, other) =
            parseBladeCategoryDetail("تیغ، سایر: برش لیزری")
        assertEquals(setOf("تیغ", "سایر"), selected)
        assertEquals("برش لیزری", other)
        // نام قدیمی دسته به نام تازه برمی‌گردد و برچسب جزئیات دارد.
        assertEquals(
            BLADE_CATEGORY_NAME,
            normalizeExpenseCategoryName(LEGACY_BLADE_CATEGORY_NAME),
        )
        val expense = Expense(
            title = "تیغ تازه",
            amount = 400_000,
            categoryName = BLADE_CATEGORY_NAME,
            categoryDetail = "تیغ، زینک",
            expenseAt = 1_000,
        )
        assertEquals(
            "تیغ و قالب و زینک · تیغ، زینک",
            expense.categoryLabel,
        )
        // بدون تیک، خرج این دسته ذخیره نمی‌شود.
        val errors = ExpenseValidator.validate(
            expense.copy(categoryDetail = null),
        )
        assertTrue(errors.containsKey("categoryDetail"))
        assertFalse(
            ExpenseValidator.validate(expense)
                .containsKey("categoryDetail"),
        )
        // پیام اعتبارسنجی دیگر «سایر» را گزینه نمی‌داند.
        assertFalse(
            errors.getValue("categoryDetail").contains("سایر"),
        )
        // خرج قدیمی با «سایر» در نمایش و ویرایش سالم می‌ماند.
        val legacy = expense.copy(
            categoryDetail = "قالب، سایر: برش لیزری",
        )
        assertEquals(
            "تیغ و قالب و زینک · قالب، سایر: برش لیزری",
            legacy.categoryLabel,
        )
        assertFalse(
            ExpenseValidator.validate(legacy)
                .containsKey("categoryDetail"),
        )
    }

    @Test
    fun `درصد تسویه طلب‌ها مبنای دقیق و مرز درست دارد`() {
        // نصف جمع کل صادرشده تسویه شده است.
        assertEquals(
            5_000L,
            FinanceCalculator.settlementPercentBasisPoints(500L, 1_000L),
        )
        assertEquals(
            0.5f,
            FinanceCalculator.settlementFraction(500L, 1_000L),
            0.0001f,
        )
        // طلب صفر روی فروش واقعی یعنی تسویه کامل.
        assertEquals(
            10_000L,
            FinanceCalculator.settlementPercentBasisPoints(1_000L, 1_000L),
        )
        assertEquals(
            1f,
            FinanceCalculator.settlementFraction(1_000L, 1_000L),
            0.0001f,
        )
        // فروش صفر درصد ندارد و حلقه خالی است، نه صد درصد.
        assertNull(FinanceCalculator.settlementPercentBasisPoints(0L, 0L))
        assertEquals(
            0f,
            FinanceCalculator.settlementFraction(0L, 0L),
            0.0001f,
        )
        // پرداخت اضافه به صد درصد سقف می‌خورد و منفی صفر است.
        assertEquals(
            10_000L,
            FinanceCalculator.settlementPercentBasisPoints(2_000L, 1_000L),
        )
        assertEquals(
            0L,
            FinanceCalculator.settlementPercentBasisPoints(-5L, 1_000L),
        )
        assertEquals(
            "۵۰٫۰٪",
            FinanceCalculator.formatProfitPercent(
                FinanceCalculator.settlementPercentBasisPoints(500L, 1_000L),
            ),
        )
        assertEquals(
            "—",
            FinanceCalculator.formatProfitPercent(
                FinanceCalculator.settlementPercentBasisPoints(0L, 0L),
            ),
        )
    }

    @Test
    fun `حلقه تسویه با مانده صد درصد دیده نمی‌شود`() {
        // ۹۹٫۹۹٪ واقعی با مانده غیرصفر نباید ۱۰۰٫۰٪ دیده شود.
        val basisPoints = FinanceCalculator
            .settlementPercentBasisPoints(9_999L, 10_000L)
        assertEquals("۹۹٫۹٪", FinanceCalculator.formatProfitPercent(basisPoints))
        assertEquals(
            "۱۰۰٫۰٪",
            FinanceCalculator.formatProfitPercent(
                FinanceCalculator.settlementPercentBasisPoints(10_000L, 10_000L),
            ),
        )
    }

    @Test
    fun `چرخ ماه بیرون بازه ماه انتخابی را دارد و برچسب درست است`() {
        val options = FinanceCalculator.monthWheelOptionsForSelection(
            todayYear = 1405,
            todayMonth = 10,
            selectedYear = 1402,
            selectedMonth = 3,
            radius = 36,
        )
        val index = FinanceCalculator.monthWheelIndex(options, 1402, 3)
        assertTrue(index >= 0)
        assertEquals("خرداد ۱۴۰۲", options[index].label)
        // داخل بازه همان چرخ دور ماه جاری می‌ماند.
        val inside = FinanceCalculator.monthWheelOptionsForSelection(
            todayYear = 1405,
            todayMonth = 10,
            selectedYear = 1405,
            selectedMonth = 9,
            radius = 36,
        )
        assertEquals(
            FinanceCalculator.monthWheelOptions(1405, 10, radius = 36),
            inside,
        )
    }

    @Test
    fun `برچسب نمودار ماهانه سال دارد`() {
        // شش ماه تا فروردین ۱۴۰۶ از مرز سال رد می‌شود.
        val points = FinanceCalculator.monthlyPoints(
            FinanceData(),
            jalali(1406, 1, 15),
            months = 6,
            zone = zone,
        )
        assertEquals("آبان ۱۴۰۵", points.first().label)
        assertEquals("فروردین ۱۴۰۶", points.last().label)
        assertEquals("آذر", points[1].label)
    }

    @Test
    fun `نمونه تکرارشونده چکی بدون شماره چک ویرایش‌پذیر است`() {
        val definition = expense(
            id = 5,
            amount = 2_000_000,
            at = jalali(1405, 9, 1),
            category = "اجاره",
            isRecurring = true,
            recurringDay = 1,
        ).copy(
            paymentType = ExpensePaymentType.CHECK,
            checkNumber = "123",
            checkDueAt = jalali(1405, 9, 1),
        )
        val now = jalali(1405, 10, 10)
        val instance = FinanceCalculator.recurringInstanceForCurrentMonth(
            FinanceData(expenses = listOf(definition)),
            definition,
            now,
            zone,
        )!!
        assertEquals(ExpensePaymentType.CHECK, instance.paymentType)
        assertNull(instance.checkNumber)
        // ویرایش نمونه بدون شماره چک خطا نمی‌دهد.
        assertFalse(
            ExpenseValidator.validate(instance.copy(title = "اجاره تازه"))
                .containsKey("checkNumber"),
        )
        // خرج عادی و تعریف تکرارشونده همچنان شماره چک می‌خواهند.
        assertTrue(
            ExpenseValidator.validate(
                instance.copy(recurringSourceId = null),
            ).containsKey("checkNumber"),
        )
        assertTrue(
            ExpenseValidator.validate(
                definition.copy(checkNumber = null),
            ).containsKey("checkNumber"),
        )
    }

    @Test
    fun `پیش‌نویس فرم خرج سالم برمی‌گردد`() {
        val state = ExpenseEditUiState(
            expenseId = 4,
            title = "اجاره: کارگاه",
            amountText = "2000000",
            categoryName = "اجاره",
            bladeSelected = setOf("تیغ", "زینک"),
            bladeOtherText = "برش",
            expenseAtMillis = 123_456,
            paymentType = ExpensePaymentType.CHECK,
            checkNumber = "999",
            checkDueAtMillis = 234_567,
            customerId = 3,
            customerName = "مشتری الف",
            notes = "یادداشت\nخط دوم",
            isRecurring = true,
            recurringDayText = "1",
        )
        val restored = decodeExpenseDraft(
            encodeExpenseDraft(state),
            ExpenseEditUiState(expenseId = 4),
        )!!
        assertEquals(state.title, restored.title)
        assertEquals(state.amountText, restored.amountText)
        assertEquals(state.bladeSelected, restored.bladeSelected)
        assertEquals(state.paymentType, restored.paymentType)
        assertEquals(state.checkNumber, restored.checkNumber)
        assertEquals(state.customerId, restored.customerId)
        assertEquals(state.notes, restored.notes)
        assertEquals(state.isRecurring, restored.isRecurring)
        assertNull(decodeExpenseDraft("خراب", ExpenseEditUiState()))
    }

}
