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
import ir.ramin00542.boxmaking.feature.finance.domain.model.monthWheelIndex
import ir.ramin00542.boxmaking.feature.finance.domain.model.monthWheelOptions
import ir.ramin00542.boxmaking.feature.finance.domain.model.monthWheelOptionsForSelection

/**
 * چرخ ماه شمسی گزارش: ماه‌ها در یک ردیف افقی قوسی حرکت می‌کنند، ماه
 * انتخاب‌شده بزرگ‌تر و سبز و ماه‌های کناری کم‌رنگ‌تر و پایین‌ترند.
 * اسکرول افقی فقط روی خود چرخ مصرف می‌شود تا اسکرول عمودی فهرست و
 * کشیدن بین تب‌ها دست نخورد؛ دکمه‌های ماه قبل و بعد هم هدف لمسی
 * ۴۸ دارند. انتخاب ماه بازه گزارش را همان ماه شمسی می‌کند.
 */
@Composable
internal fun JalaliMonthWheel(
    selectedYear: Int,
    selectedMonth: Int,
    onSelectMonth: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = remember {
        FinanceCalculator.millisToJalali(System.currentTimeMillis())
    }
    // اگر ماه انتخابی با دکمه‌های ماه قبل و بعد از بازه ۳۶ ماهه دور
    // ماه جاری بیرون رفته باشد، چرخ دور همان ماه ساخته می‌شود تا
    // برچسب و جای انتخاب اشتباه نشود.
    val options = remember(
        today.year,
        today.month,
        selectedYear,
        selectedMonth,
    ) {
        FinanceCalculator.monthWheelOptionsForSelection(
            todayYear = today.year,
            todayMonth = today.month,
            selectedYear = selectedYear,
            selectedMonth = selectedMonth,
            radius = 36,
        )
    }
    val selectedIndex = FinanceCalculator.monthWheelIndex(
        options,
        selectedYear,
        selectedMonth,
    ).coerceAtLeast(0)
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (selectedIndex - 2).coerceAtLeast(0),
    )
    LaunchedEffect(selectedIndex) {
        listState.animateScrollToItem(
            (selectedIndex - 2).coerceAtLeast(0),
        )
    }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GhostPillButton(
                text = "ماه قبل",
                onClick = {
                    val (year, month) = JalaliCalendar.shiftMonth(
                        selectedYear,
                        selectedMonth,
                        -1,
                    )
                    onSelectMonth(year, month)
                },
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                // برچسب از خود ماه انتخابی است، نه از جای آن در چرخ.
                text = FinanceCalculator.monthWheelOptions(
                    selectedYear,
                    selectedMonth,
                    radius = 0,
                ).firstOrNull()?.label ?: "",
                modifier = Modifier.weight(1f),
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.width(8.dp))
            GhostPillButton(
                text = "ماه بعد",
                onClick = {
                    val (year, month) = JalaliCalendar.shiftMonth(
                        selectedYear,
                        selectedMonth,
                        1,
                    )
                    onSelectMonth(year, month)
                },
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .semantics {
                    contentDescription = "چرخ ماه شمسی گزارش"
                },
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(options, key = { "${it.year}-${it.month}" }) { option ->
                val index = FinanceCalculator.monthWheelIndex(
                    options,
                    option.year,
                    option.month,
                )
                val distance = abs(index - selectedIndex)
                val selected = distance == 0
                val targetScale = when (distance) {
                    0 -> 1f
                    1 -> 0.92f
                    else -> 0.84f
                }
                val itemScale by animateFloatAsState(
                    targetValue = targetScale,
                    animationSpec = WorkshopMotion.sectionSpec(),
                    label = "monthWheelScale",
                )
                val itemAlpha by animateFloatAsState(
                    targetValue = when (distance) {
                        0 -> 1f
                        1 -> 0.82f
                        else -> 0.58f
                    },
                    animationSpec = WorkshopMotion.sectionSpec(),
                    label = "monthWheelAlpha",
                )
                val itemOffset by animateDpAsState(
                    targetValue = when (distance) {
                        0 -> 0.dp
                        1 -> 5.dp
                        else -> 10.dp
                    },
                    animationSpec = WorkshopMotion.sectionSpec(),
                    label = "monthWheelArc",
                )
                val background by animateColorAsState(
                    targetValue = if (selected) {
                        WorkshopColors.Kraft
                    } else {
                        WorkshopColors.Surface2
                    },
                    animationSpec = WorkshopMotion.sectionSpec(),
                    label = "monthWheelBackground",
                )
                Column(
                    modifier = Modifier
                        .width(76.dp)
                        .heightIn(min = 64.dp)
                        .padding(top = itemOffset)
                        .scale(itemScale)
                        .alpha(itemAlpha)
                        .clip(RoundedCornerShape(22.dp))
                        .background(background)
                        .border(
                            1.dp,
                            if (selected) {
                                WorkshopColors.KraftDeep
                            } else {
                                WorkshopColors.GlassBorder
                            },
                            RoundedCornerShape(22.dp),
                        )
                        .semantics {
                            role = Role.Button
                            this.selected = selected
                            contentDescription =
                                "ماه گزارش ${option.label}"
                        }
                        .clickable {
                            onSelectMonth(option.year, option.month)
                        }
                        .padding(horizontal = 8.dp, vertical = 9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = option.label.substringBeforeLast(' '),
                        color = if (selected) {
                            WorkshopColors.OnKraft
                        } else {
                            WorkshopColors.Ink
                        },
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = option.year.toString().toPersianDigits(),
                        color = if (selected) {
                            WorkshopColors.OnKraft
                        } else {
                            WorkshopColors.Muted
                        },
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
