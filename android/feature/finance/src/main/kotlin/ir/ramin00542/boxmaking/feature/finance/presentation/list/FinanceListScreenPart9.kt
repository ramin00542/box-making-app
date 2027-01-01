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
import ir.ramin00542.boxmaking.core.designsystem.component.workshopGlass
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

@Composable
internal fun CalendarEntryRow(
    entry: FinanceCalendarEntry,
    unit: CurrencyUnit,
    onOpenExpense: (Long) -> Unit,
    onOpenInvoice: (Long) -> Unit,
) {
    val (label, color) = when (entry.kind) {
        FinanceCalendarEntryKind.EXPENSE -> "خرج" to WorkshopColors.Danger
        FinanceCalendarEntryKind.RECEIVED -> "دریافتی" to WorkshopColors.Ok
        FinanceCalendarEntryKind.CHECK_INCOMING ->
            "سررسید چک دریافتی" to WorkshopColors.Warn
        FinanceCalendarEntryKind.CHECK_OUTGOING ->
            "سررسید چک پرداختی" to WorkshopColors.Warn
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(WorkshopColors.Surface2)
            .border(1.dp, WorkshopColors.Line.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
            .semantics {
                role = Role.Button
                contentDescription = "$label: ${entry.title}"
            }
            .clickable {
                when {
                    entry.expenseId != null -> onOpenExpense(entry.expenseId)
                    entry.invoiceId != null -> onOpenInvoice(entry.invoiceId)
                }
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 32.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = label + (entry.checkNumber?.let {
                        " · شماره چک ${it.toPersianDigits()}"
                    } ?: ""),
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            RollingMoneyText(
                amountToman = entry.amountToman,
                unit = unit,
                color = color,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        // حروف مبلغ ردیف تقویم، هم‌لبه چپ مبلغ.
        AmountWordsCaption(amountToman = entry.amountToman)
    }
}

/**
 * کارت پرداخت‌های پیش‌رو: چک دریافتی و پرداختی و خرج تکرارشونده
 * سررسیدگذشته و ۳۰ روز آینده در یک فهرست تاریخ‌دار با مبلغ و روز
 * مانده؛ ثبت خرج تکرارشونده این ماه از همین کارت انجام می‌شود.
 */
@Composable
internal fun UpcomingPaymentsSection(
    payments: List<UpcomingPayment>,
    onCreateRecurring: (Long) -> Unit,
) {
    val unit = LocalCurrencyUnit.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(text = "پرداخت‌های پیش‌رو")
        Text(
            text = "چک‌ها و خرج‌های تکرارشونده سررسیدگذشته و " +
                "۳۰ روز آینده، به ترتیب سررسید.",
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
        WorkshopCard(glass = true) {
            payments.forEachIndexed { index, payment ->
                if (index > 0) {
                    Spacer(modifier = Modifier.height(12.dp))
                    DashedDivider()
                    Spacer(modifier = Modifier.height(12.dp))
                }
                UpcomingPaymentRow(
                    payment = payment,
                    unit = unit,
                    onCreateRecurring = onCreateRecurring,
                )
            }
        }
    }
}

@Composable
internal fun UpcomingPaymentRow(
    payment: UpcomingPayment,
    unit: CurrencyUnit,
    onCreateRecurring: (Long) -> Unit,
) {
    val kindLabel = when (payment.kind) {
        UpcomingPaymentKind.CHECK_INCOMING -> "چک دریافتی"
        UpcomingPaymentKind.CHECK_OUTGOING -> "چک پرداختی"
        UpcomingPaymentKind.RECURRING_EXPENSE -> "خرج تکرارشونده"
    }
    val daysLabel = when {
        payment.daysRemaining < 0 ->
            "${-payment.daysRemaining} روز از سررسید گذشته است"
        payment.daysRemaining == 0 -> "سررسید امروز است"
        payment.daysRemaining == 1 -> "۱ روز مانده است"
        else -> "${payment.daysRemaining} روز مانده است"
    }.toPersianDigits()
    val amountColor = if (payment.isOutgoing) {
        WorkshopColors.Danger
    } else {
        WorkshopColors.Ok
    }
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = payment.title,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "سررسید ${jalaliDisplayText(payment.dueAtMillis)}" +
                        (payment.checkNumber?.let {
                            " · شماره چک ${it.toPersianDigits()}"
                        } ?: ""),
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            RollingMoneyText(
                amountToman = payment.amountToman,
                unit = unit,
                color = amountColor,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleMedium,
            )
        }
        AmountWordsCaption(amountToman = payment.amountToman)
        Spacer(modifier = Modifier.height(9.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusChip(
                text = kindLabel,
                containerColor = if (payment.isOutgoing) {
                    WorkshopColors.DangerSoft
                } else {
                    WorkshopColors.OkSoft
                },
                contentColor = amountColor,
            )
            StatusChip(
                text = daysLabel,
                containerColor = if (payment.isOverdue) {
                    WorkshopColors.DangerSoft
                } else {
                    WorkshopColors.WarnSoft
                },
                contentColor = if (payment.isOverdue) {
                    WorkshopColors.Danger
                } else {
                    WorkshopColors.Warn
                },
            )
        }
        if (payment.kind == UpcomingPaymentKind.RECURRING_EXPENSE) {
            Spacer(modifier = Modifier.height(10.dp))
            if (payment.recurringCreatedThisMonth) {
                StatusChip(
                    text = "خرج این ماه ثبت شد",
                    containerColor = WorkshopColors.OkSoft,
                    contentColor = WorkshopColors.Ok,
                )
            } else if (payment.recurringDefinitionId != null) {
                PrimaryPillButton(
                    text = "ثبت خرج این ماه",
                    icon = Icons.Filled.Refresh,
                    onClick = {
                        onCreateRecurring(payment.recurringDefinitionId)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
