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

/** خانه مقدار دقیق ماه انتخاب‌شده با راهنمای رنگ و تغییر ماه قبل. */
@Composable
internal fun ChartMetricCell(
    label: String,
    amountToman: Long,
    color: Color,
    changePercent: Double?,
    modifier: Modifier = Modifier,
) {
    val unit = LocalCurrencyUnit.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(WorkshopColors.Surface2)
            .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        // نمایش فشرده سلول نمودار؛ مبلغ دقیق در حباب ماه و
        // توضیح دسترس‌پذیری همین سلول می‌ماند.
        Text(
            text = amountToman.toCompactMoneyText(unit),
            style = MaterialTheme.typography.bodyMedium,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics {
                contentDescription = "$label: " +
                    amountToman.toMoneyText(unit)
            },
        )
        AmountWordsCaption(
            amountToman = amountToman,
            textAlign = androidx.compose.ui.text.style.TextAlign.Right,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = kpiChangeText(changePercent),
            style = MaterialTheme.typography.labelMedium,
            color = when {
                changePercent == null || !changePercent.isFinite() ||
                    changePercent == 0.0 -> WorkshopColors.Muted
                changePercent > 0.0 -> WorkshopColors.Ok
                else -> WorkshopColors.Danger
            },
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
        )
    }
}

@Composable
internal fun LegendDot(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = text, style = MaterialTheme.typography.bodySmall)
    }
}

/**
 * دونات سهم دسته‌های خرج دوره با کل خرج‌های دوره وسط آن؛ برش‌ها همان
 * سهم دسته‌ها از کل خرج‌های دوره‌اند.
 */
@Composable
internal fun CategoryDonutSection(uiState: FinanceUiState) {
    val unit = LocalCurrencyUnit.current
    FinanceSectionCard {
    DonutChartCard(
        title = "سهم دسته‌های خرج از کل خرج‌های ${uiState.range.label}",
        subtitle = "دسته‌ها از بزرگ‌ترین خرج مرتب‌اند؛ مبلغ و سهم " +
            "هر دسته کنار راهنمای رنگی آن است.",
        totalLabel = "کل خرج‌های دوره",
        totalValueLabel = uiState.summary.expenses.toMoneyText(unit),
        totalAmountToman = uiState.summary.expenses,
        slices = uiState.categoryShares.map { share ->
            DonutSlice(
                label = share.categoryName,
                valueToman = share.amount,
            )
        },
    )
    }
}

@Composable
internal fun ProfitHeader(
    title: String,
    subtitle: String,
    profit: Long,
    percentBasisPoints: Long?,
) {
    val unit = LocalCurrencyUnit.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            // نام بلند مشتری یا قالب در عرض ۳۶۰ و فونت بزرگ دوخطی
            // می‌شود و بریده نمی‌شود؛ مبلغ لبه چپ ثابت خودش را دارد.
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
            )
            Text(
                text = subtitle,
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "سود ناخالص",
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodySmall,
            )
            RollingMoneyText(
                amountToman = profit,
                unit = unit,
                style = MaterialTheme.typography.titleMedium,
                color = if (profit < 0) {
                    WorkshopColors.Danger
                } else {
                    WorkshopColors.Ok
                },
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "درصد سود از فروش: " +
                    FinanceCalculator.formatProfitPercent(percentBasisPoints),
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
    // حروف سود ناخالص سربرگ کارت، هم‌لبه چپ مبلغ.
    AmountWordsCaption(amountToman = profit)
    Spacer(modifier = Modifier.height(8.dp))
}

/**
 * وضعیت پرداخت خرج با نقطه و برچسب: نقدی و کارت‌به‌کارت پرداخت‌شده
 * است؛ چک بر اساس سررسیدش پیش‌رو، سررسید امروز یا سررسیدگذشته است.
 */
internal fun expensePaymentStatus(
    expense: Expense,
): Triple<String, Color, Color> {
    if (expense.paymentType != ExpensePaymentType.CHECK) {
        return Triple(
            "پرداخت‌شده",
            WorkshopColors.OkSoft,
            WorkshopColors.Ok,
        )
    }
    val dueAt = expense.checkDueAt
        ?: return Triple("چک ثبت‌شده", WorkshopColors.WarnSoft, WorkshopColors.Warn)
    val todayStart = FinanceCalculator.startOfDayMillis(
        System.currentTimeMillis(),
    )
    val tomorrowStart = FinanceCalculator.customRange(
        todayStart,
        todayStart,
    ).endMillis
    return when {
        dueAt < todayStart -> Triple(
            "چک سررسیدگذشته",
            WorkshopColors.DangerSoft,
            WorkshopColors.Danger,
        )
        dueAt < tomorrowStart -> Triple(
            "چک سررسید امروز",
            WorkshopColors.WarnSoft,
            WorkshopColors.Warn,
        )
        else -> Triple(
            "چک پیش‌رو",
            WorkshopColors.WarnSoft,
            WorkshopColors.Warn,
        )
    }
}

/**
 * کارت خرج داشبوردی: آیکون دسته و عنوان بالا، وضعیت پرداخت با نقطه و
 * برچسب، مبلغ بزرگ و ردیف‌های شاخص/مقدار زیرش.
 */
@Composable
internal fun ExpenseCard(expense: Expense, onClick: () -> Unit) {
    val unit = LocalCurrencyUnit.current
    val (statusText, statusContainer, statusContent) =
        expensePaymentStatus(expense)
    WorkshopCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ExpenseCategoryIcon(categoryName = expense.categoryName, size = 48.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = expense.categoryLabel + " · " +
                        formatPersianDate(expense.expenseAt),
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusChip(
                text = statusText,
                containerColor = statusContainer,
                contentColor = statusContent,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "مبلغ خرج",
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(2.dp))
        RollingMoneyText(
            amountToman = expense.amount,
            unit = unit,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 20.sp,
                lineHeight = 28.sp,
            ),
            color = WorkshopColors.Danger,
            fontWeight = FontWeight.ExtraBold,
        )
        AmountWordsCaption(
            amountToman = expense.amount,
            textAlign = androidx.compose.ui.text.style.TextAlign.Right,
        )
        Spacer(modifier = Modifier.height(8.dp))
        DetailRow(
            label = "دسته خرج",
            value = expense.categoryLabel,
            showDivider = false,
        )
        DetailRow(
            label = "تاریخ خرج",
            value = formatPersianDate(expense.expenseAt),
        )
        DetailRow(label = "روش پرداخت", value = expense.paymentType.label)
        if (expense.paymentType == ExpensePaymentType.CHECK) {
            DetailRow(
                label = "شماره چک",
                value = expense.checkNumber?.toPersianDigits() ?: "—",
            )
            DetailRow(
                label = "سررسید چک",
                value = jalaliDisplayText(expense.checkDueAt),
            )
        }
        expense.linkLabel?.let { label ->
            DetailRow(label = "اتصال", value = label)
        }
        if (expense.isRecurring || expense.receiptPhotoPath != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (expense.isRecurring) {
                    StatusChip(
                        text = "خرج تکرارشونده ماهانه",
                        containerColor = WorkshopColors.WarnSoft,
                        contentColor = WorkshopColors.Warn,
                    )
                }
                if (expense.receiptPhotoPath != null) {
                    StatusChip(
                        text = "عکس رسید دارد",
                        containerColor = WorkshopColors.OkSoft,
                        contentColor = WorkshopColors.Ok,
                    )
                }
            }
        }
    }
}
