package ir.ramin00542.boxmaking.feature.finance.presentation.list

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.JALALI_WEEKDAY_NAMES
import ir.ramin00542.boxmaking.core.common.JalaliCalendar
import ir.ramin00542.boxmaking.core.common.checkMoneyInput
import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.common.toCompactMoneyText
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.AmountChipsRow
import ir.ramin00542.boxmaking.core.designsystem.component.AmountWordsCaption
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSheetDragHandle
import ir.ramin00542.boxmaking.core.designsystem.component.AmountSlider
import ir.ramin00542.boxmaking.core.designsystem.component.DashedDivider
import ir.ramin00542.boxmaking.core.designsystem.component.DetailRow
import ir.ramin00542.boxmaking.core.designsystem.component.DonutChartCard
import ir.ramin00542.boxmaking.core.designsystem.component.DonutSlice
import ir.ramin00542.boxmaking.core.designsystem.component.EmptyState
import ir.ramin00542.boxmaking.core.designsystem.component.ExpenseCategoryIcon
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.GoalProgressCard
import ir.ramin00542.boxmaking.core.designsystem.component.KpiMetric
import ir.ramin00542.boxmaking.core.designsystem.component.KpiTableCard
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.SectionTitle
import ir.ramin00542.boxmaking.core.designsystem.component.StatusChip
import ir.ramin00542.boxmaking.core.designsystem.component.compactAxisMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.kpiChangeText
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopListScaffold
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.component.expenseAmountChips
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.component.jalaliDisplayText
import ir.ramin00542.boxmaking.core.designsystem.component.SettlementRingCard
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.finance.domain.model.Expense
import ir.ramin00542.boxmaking.feature.finance.domain.model.ExpensePaymentType
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalculator
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriod
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalendarDay
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalendarEntry
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinanceCalendarEntryKind
import ir.ramin00542.boxmaking.feature.finance.domain.model.MonthlyFinancePoint
import ir.ramin00542.boxmaking.feature.finance.domain.model.UpcomingPayment
import ir.ramin00542.boxmaking.feature.finance.domain.model.UpcomingPaymentKind
import kotlin.math.abs
import kotlin.math.max
import ir.ramin00542.boxmaking.feature.finance.domain.model.calendarMonth

/**
 * تقویم شمسی حرکت‌های حساب کارگاه: هر روز نشانه خرج و دریافتی و
 * سررسید چک دارد و با لمس روز، جمع و فهرست همان روز زیر تقویم
 * دیده می‌شود. ماه تقویم با چرخ ماه همان ماه گزارش است.
 */
@Composable
internal fun FinanceCalendarSection(
    uiState: FinanceUiState,
    onReportMonthChange: (Int, Int) -> Unit,
    onOpenExpense: (Long) -> Unit,
    onOpenInvoice: (Long) -> Unit,
) {
    val unit = LocalCurrencyUnit.current
    val today = remember {
        FinanceCalculator.millisToJalali(System.currentTimeMillis())
    }
    var year by remember(uiState.reportYear) {
        mutableStateOf(uiState.reportYear ?: today.year)
    }
    var month by remember(uiState.reportMonth) {
        mutableStateOf(uiState.reportMonth ?: today.month)
    }
    var selectedDay by rememberSaveable(year, month) {
        mutableStateOf(
            if (year == today.year && month == today.month) today.day else 1,
        )
    }
    val days = remember(uiState.data, year, month) {
        FinanceCalculator.calendarMonth(uiState.data, year, month)
    }
    val selected = days.firstOrNull { it.date.day == selectedDay }
        ?: days.firstOrNull()
    FinanceSectionCard {
        SectionTitle(text = "تقویم حرکت‌های حساب کارگاه")
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "نقطه قرمز خرج، نقطه سبز دریافتی و نقطه نارنجی " +
                "سررسید چک است؛ روز را لمس کن تا جمع و فهرست همان " +
                "روز دیده شود. ماه انتخابی، ماه گزارش هم هست.",
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(modifier = Modifier.height(12.dp))
        JalaliMonthWheel(
            selectedYear = year,
            selectedMonth = month,
            onSelectMonth = { selectedYear, selectedMonth ->
                year = selectedYear
                month = selectedMonth
                selectedDay = if (
                    selectedYear == today.year && selectedMonth == today.month
                ) {
                    today.day
                } else {
                    1
                }
                onReportMonthChange(selectedYear, selectedMonth)
            },
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            JALALI_WEEKDAY_NAMES.forEach { name ->
                Text(
                    text = name,
                    modifier = Modifier.weight(1f),
                    color = WorkshopColors.Muted,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        val firstWeekday = JalaliCalendar.firstWeekdayOfMonth(year, month)
        val cells: List<FinanceCalendarDay?> =
            List(firstWeekday) { null } + days
        cells.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                week.forEach { day ->
                    if (day == null) {
                        Spacer(modifier = Modifier.weight(1f).height(56.dp))
                    } else {
                        CalendarDayCell(
                            day = day,
                            selected = day.date.day == selectedDay,
                            isToday = day.date == today,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedDay = day.date.day },
                        )
                    }
                }
                repeat(7 - week.size) {
                    Spacer(modifier = Modifier.weight(1f).height(56.dp))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
        if (selected != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${selected.date.day} ${selected.date.monthName} " +
                    "${selected.date.year}".toPersianDigits(),
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalendarTotalChip(
                    label = "خرج روز",
                    amountToman = selected.expenseTotalToman,
                    color = WorkshopColors.Danger,
                    modifier = Modifier.weight(1f),
                )
                CalendarTotalChip(
                    label = "دریافتی روز",
                    amountToman = selected.receivedTotalToman,
                    color = WorkshopColors.Ok,
                    modifier = Modifier.weight(1f),
                )
            }
            if (selected.checkIncomingTotalToman > 0 ||
                selected.checkOutgoingTotalToman > 0
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CalendarTotalChip(
                        label = "چک دریافتی سررسید",
                        amountToman = selected.checkIncomingTotalToman,
                        color = WorkshopColors.Warn,
                        modifier = Modifier.weight(1f),
                    )
                    CalendarTotalChip(
                        label = "چک پرداختی سررسید",
                        amountToman = selected.checkOutgoingTotalToman,
                        color = WorkshopColors.Warn,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            if (selected.entries.isEmpty()) {
                Text(
                    text = "در این روز خرج، دریافتی یا سررسید چکی نیست.",
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                selected.entries.forEach { entry ->
                    CalendarEntryRow(
                        entry = entry,
                        unit = unit,
                        onOpenExpense = onOpenExpense,
                        onOpenInvoice = onOpenInvoice,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
internal fun CalendarDayCell(
    day: FinanceCalendarDay,
    selected: Boolean,
    isToday: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val background by animateColorAsState(
        targetValue = when {
            selected -> WorkshopColors.Kraft
            day.hasActivity -> WorkshopColors.Surface2
            else -> WorkshopColors.Surface
        },
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "calendarDayBackground",
    )
    val description = buildString {
        append("${day.date.day} ${day.date.monthName}")
        if (day.expenseTotalToman > 0) append("، خرج دارد")
        if (day.receivedTotalToman > 0) append("، دریافتی دارد")
        if (day.checkIncomingTotalToman > 0 ||
            day.checkOutgoingTotalToman > 0
        ) {
            append("، سررسید چک دارد")
        }
        if (!day.hasActivity) append("، بدون حرکت")
    }.toPersianDigits()
    Column(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(background)
            .border(
                width = if (isToday) 2.dp else 1.dp,
                color = when {
                    selected -> WorkshopColors.KraftDeep
                    isToday -> WorkshopColors.KraftDeep
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(16.dp),
            )
            .semantics {
                role = Role.Button
                this.selected = selected
                contentDescription = description
            }
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = day.date.day.toString().toPersianDigits(),
            color = if (selected) {
                WorkshopColors.OnKraft
            } else {
                WorkshopColors.Ink
            },
            fontWeight = if (selected || isToday) {
                FontWeight.ExtraBold
            } else {
                FontWeight.Bold
            },
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.height(7.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (day.expenseTotalToman > 0) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(WorkshopColors.Danger),
                )
            }
            if (day.receivedTotalToman > 0) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(WorkshopColors.Ok),
                )
            }
            if (day.checkIncomingTotalToman > 0 ||
                day.checkOutgoingTotalToman > 0
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(WorkshopColors.Warn),
                )
            }
        }
    }
}

@Composable
internal fun CalendarTotalChip(
    label: String,
    amountToman: Long,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val unit = LocalCurrencyUnit.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(WorkshopColors.Surface2)
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        RollingMoneyText(
            amountToman = amountToman,
            unit = unit,
            color = color,
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.bodyMedium,
        )
        AmountWordsCaption(
            amountToman = amountToman,
            textAlign = androidx.compose.ui.text.style.TextAlign.Right,
        )
    }
}
