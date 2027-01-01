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
import androidx.compose.foundation.layout.imePadding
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
import ir.ramin00542.boxmaking.feature.finance.domain.model.formatGoalPercent
import ir.ramin00542.boxmaking.feature.finance.domain.model.goalProgress

/**
 * دو عددی که در جدول KPI نیستند ولی نباید گم شوند: مانده طلب همه
 * فاکتورهای صادرشده و سهم خرج عمومی از کل خرج‌های دوره، با همان
 * برچسب دقیق دامنه و توضیح مبنای محاسبه.
 */
@Composable
internal fun SummaryExtraCard(uiState: FinanceUiState) {
    val summary = uiState.summary
    val unit = LocalCurrencyUnit.current
    FinanceSectionCard {
        DetailRow(
            label = "کل مانده طلب مشتری‌ها (همه فاکتورهای صادرشده)",
            showDivider = false,
            amountToman = summary.receivable,
        ) {
            RollingMoneyText(
                amountToman = summary.receivable,
                unit = unit,
                color = WorkshopColors.Danger,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        DetailRow(label = "از کل خرج‌ها، خرج عمومی کارگاه",
            amountToman = summary.generalExpenses,
        ) {
            RollingMoneyText(
                amountToman = summary.generalExpenses,
                unit = unit,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "فروش و سود فقط از فاکتورهای صادرشده حساب می‌شود؛ " +
                "پیش‌فاکتور، پیش‌نویس و فاکتور لغوشده در آن نیست. " +
                "دریافتی دوره از دفتر پرداخت است و در سود حساب نمی‌شود.",
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

/**
 * کارت هدف ماهانه؛ مبنا دقیقاً سود خالص ماه جاری شمسی است و برچسبش
 * همین را می‌گوید. هدف تنظیم‌نشده کارت را دعوت به تنظیم می‌کند.
 */
@Composable
internal fun MonthlyGoalSection(
    uiState: FinanceUiState,
    onEditGoal: () -> Unit,
) {
    val goal = uiState.monthlyGoal
    val unit = LocalCurrencyUnit.current
    val achievedText = goal.currentMonthNetProfitToman.toMoneyText(unit)
    if (!goal.isSet) {
        FinanceSectionCard {
        GoalProgressCard(
            title = "هدف سود خالص ماه جاری شمسی",
            percent = 0f,
            percentLabel = "—",
            remainingLabel = "هدفی برای این ماه تنظیم نشده است",
            message = "سود خالص ماه جاری شمسی تا امروز $achievedText است؛ " +
                "برای همین ماه هدف بگذار تا پیشرفتت را با نوار و درصد ببینی.",
            onEditGoal = onEditGoal,
            messageAmountToman = goal.currentMonthNetProfitToman,
        )
        }
        return
    }
    FinanceSectionCard {
    GoalProgressCard(
        title = "هدف سود خالص ماه جاری شمسی",
        percent = goal.fraction,
        percentLabel = FinanceCalculator.formatGoalPercent(goal.percent),
        remainingLabel = if (goal.isReached) {
            "هدف این ماه کامل شد؛ هدف: ${goal.goalToman.toMoneyText(unit)}"
        } else {
            "مانده تا هدف: ${goal.remainingToman.toMoneyText(unit)} " +
                "از هدف ${goal.goalToman.toMoneyText(unit)}"
        },
        message = when {
            goal.isReached ->
                "آفرین! سود خالص ماه جاری شمسی تا امروز $achievedText " +
                    "است و به هدف رسید."
            goal.currentMonthNetProfitToman < 0 ->
                "سود خالص ماه جاری شمسی تا امروز $achievedText است؛ " +
                    "اول باید زیان این ماه جبران شود تا به هدف نزدیک شوی."
            goal.percent >= 75.0 ->
                "سود خالص ماه جاری شمسی تا امروز $achievedText است؛ " +
                    "نزدیک هدفی، ادامه بده."
            else ->
                "سود خالص ماه جاری شمسی تا امروز $achievedText است."
        },
        onEditGoal = onEditGoal,
        remainingAmountToman = if (goal.isReached) {
            goal.goalToman
        } else {
            goal.remainingToman
        },
        messageAmountToman = goal.currentMonthNetProfitToman,
    )
    }
}

/**
 * دیالوگ ویرایش هدف ماهانه؛ مبلغ با واحد جاری وارد و نمایش داده
 * می‌شود و تومان صحیح ذخیره می‌شود. خالی یا صفر یعنی حذف هدف.
 */
@Composable
internal fun MonthlyGoalDialog(
    currentGoalToman: Long,
    currentMonthNetProfitToman: Long,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit,
) {
    val unit = LocalCurrencyUnit.current
    var goalText by remember(currentGoalToman, unit) {
        mutableStateOf(
            if (currentGoalToman > 0) {
                currentGoalToman.toMoneyInputText(unit)
            } else {
                ""
            },
        )
    }
    var error by remember { mutableStateOf<String?>(null) }
    Dialog(onDismissRequest = onDismiss) {
        // WorkshopCard بی‌قاب است؛ دیالوگ سطح و حاشیه و پدینگ خودش
        // را می‌گیرد تا روی پس‌زمینه شناور و بی‌مرز دیده نشود.
        Surface(
            shape = RoundedCornerShape(WorkshopSizes.CardRadius),
            color = WorkshopColors.Surface,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                WorkshopColors.Line,
            ),
        ) {
        // با فونت بزرگ و کیبورد باز دیالوگ اسکرول می‌شود تا فیلد و
        // اسلایدر و دکمه ذخیره روی هم نیفتند و از صفحه بیرون نزنند.
        Column(
            modifier = Modifier
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
        ) {
            Text(
                text = "هدف سود خالص ماهانه",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = WorkshopColors.Ink,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "مبنای هدف، سود خالص ماه جاری شمسی است. مبلغ را " +
                    "به ${unit.label} وارد کن؛ ذخیره همیشه تومان صحیح " +
                    "است. خالی یا صفر یعنی هدف تنظیم نشده است.",
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(modifier = Modifier.height(16.dp))
            // بررسی زنده مبلغ هدف: خالی یا صفر یعنی هدف تنظیم نشده؛
            // مبلغ منفی و سرریز و ریالی غیرمضرب ۱۰ همان لحظه خطا
            // می‌گیرد و اسلایدر و درصد روی عدد نامعتبر نمی‌نشینند.
            val goalIsUnset = normalizeNumberText(goalText)
                .trimStart('0').isEmpty()
            val goalCheck = if (goalIsUnset) {
                null
            } else {
                checkMoneyInput(raw = goalText, unit = unit)
            }
            WorkshopTextField(
                label = "مبلغ هدف (${unit.label})",
                isMoney = true,
                value = goalText,
                error = goalCheck?.error ?: error,
                helper = "مثلاً هدف سود خالص همین ماه شمسی را بنویس.",
                placeholder = "۰",
                keyboardType = KeyboardType.Number,
                onValueChange = { value ->
                    goalText = value
                    error = null
                },
            )
            AmountChipsRow(
                options = expenseAmountChips(emptyList()),
                unit = unit,
                onPick = { amountToman ->
                    goalText = amountToman.toMoneyInputText(unit)
                    error = null
                },
            )
            val sliderGoalToman = goalCheck?.amountToman ?: 0L
            val sliderMaxToman = maxOf(
                if (currentGoalToman > Long.MAX_VALUE / 2) currentGoalToman else currentGoalToman * 2,
                sliderGoalToman,
                currentMonthNetProfitToman.coerceAtLeast(0L),
                50_000_000L,
            )
            AmountSlider(
                label = "اسلایدر مبلغ هدف",
                amountToman = sliderGoalToman,
                maxToman = sliderMaxToman,
                unit = unit,
                helper = "با اسلایدر، درصد پیشرفت و مانده تا هدف " +
                    "همان لحظه دیده می‌شود؛ مبلغ دقیق را هم می‌توانی " +
                    "در فیلد بالا بنویسی.",
                onAmountChange = { amountToman ->
                    goalText = if (amountToman == 0L) {
                        ""
                    } else {
                        amountToman.toMoneyInputText(unit)
                    }
                    error = null
                },
            )
            val preview = FinanceCalculator.goalProgress(
                goalToman = sliderGoalToman,
                achievedToman = currentMonthNetProfitToman,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "پیشرفت با این هدف",
                        color = WorkshopColors.Muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = if (preview.isSet) {
                            FinanceCalculator.formatGoalPercent(preview.percent)
                        } else {
                            "—"
                        },
                        color = WorkshopColors.KraftDeep,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "مانده تا هدف",
                        color = WorkshopColors.Muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    if (preview.isSet) {
                        RollingMoneyText(
                            amountToman = preview.remainingToman,
                            unit = unit,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        AmountWordsCaption(
                            amountToman = preview.remainingToman,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Right,
                        )
                    } else {
                        Text(
                            text = "هدفی انتخاب نشده است",
                            color = WorkshopColors.Muted,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            PrimaryPillButton(
                text = "ذخیره هدف",
                enabled = goalCheck?.error == null,
                onClick = {
                    when {
                        goalIsUnset -> onSave(0L)
                        goalCheck?.error != null ->
                            error = goalCheck.error
                        else -> onSave(goalCheck?.amountToman ?: 0L)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(WorkshopSizes.PrimaryButtonHeight),
            )
            Spacer(modifier = Modifier.height(10.dp))
            GhostPillButton(
                text = "انصراف",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        }
    }
}
