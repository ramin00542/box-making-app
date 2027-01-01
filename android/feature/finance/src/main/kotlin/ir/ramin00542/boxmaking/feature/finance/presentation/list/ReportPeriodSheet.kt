package ir.ramin00542.boxmaking.feature.finance.presentation.list

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.JalaliCalendar
import ir.ramin00542.boxmaking.core.common.JalaliDate
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.JalaliDateWheel
import ir.ramin00542.boxmaking.core.designsystem.component.JalaliYearMonthWheel
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSheetDragHandle
import ir.ramin00542.boxmaking.core.designsystem.component.jalaliToMillis
import ir.ramin00542.boxmaking.core.designsystem.component.millisToJalali
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import ir.ramin00542.boxmaking.feature.finance.domain.model.FinancePeriod

/**
 * برگه پایینی دوره گزارش حساب کارگاه، هم‌سبک چرخ تاریخ تازه:
 * گزینه‌های سریع امروز و این هفته و این ماه و بازه دلخواه با نشان
 * انتخاب روشن، ماه مشخص با چرخ غلتان ماه و سال و دکمه‌های ماه قبل
 * و بعد، و بازه دلخواه با از/تا و چرخ روز و ماه و سال. انتخاب فعلی
 * بالای برگه نوشته شده و همان برچسب دکمه دوره است. گزینه سریع با
 * یک لمس اعمال می‌شود؛ ماه و بازه پیش‌نویس‌اند و با تأیید اعمال
 * می‌شوند تا چرخاندن وسط راه گزارش را عوض نکند.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportPeriodSheet(
    period: FinancePeriod,
    reportYear: Int?,
    reportMonth: Int?,
    customFrom: Long?,
    customTo: Long?,
    onDismiss: () -> Unit,
    onSelectPeriod: (FinancePeriod) -> Unit,
    onSelectMonth: (Int, Int) -> Unit,
    onSelectCustom: (Long, Long) -> Unit,
) {
    val today = remember { millisToJalali(System.currentTimeMillis()) }
    // پیش‌نویس ماه مشخص از انتخاب فعلی یا ماه جاری شروع می‌شود.
    var draftYear by remember {
        mutableIntStateOf(reportYear ?: today.year)
    }
    var draftMonth by remember {
        mutableIntStateOf(reportMonth ?: today.month)
    }
    var monthScrolling by remember { mutableStateOf(false) }
    // بازه دلخواه اگر انتخاب فعلی باشد باز دیده می‌شود تا ویرایشش
    // یک لمس بیشتر نخواهد؛ وگرنه با زدن گزینه‌اش باز می‌شود.
    var customExpanded by remember {
        mutableStateOf(period == FinancePeriod.CUSTOM && reportYear == null)
    }
    var customFromDate by remember {
        mutableStateOf(
            customFrom?.let { millisToJalali(it) }
                ?: JalaliDate(today.year, today.month, 1),
        )
    }
    var customToDate by remember {
        mutableStateOf(customTo?.let { millisToJalali(it) } ?: today)
    }
    var editingTo by remember { mutableStateOf(false) }
    var customScrolling by remember { mutableStateOf(false) }
    val currentLabel = reportPeriodButtonLabel(
        period = period,
        reportYear = reportYear,
        reportMonth = reportMonth,
        customFrom = customFrom,
        customTo = customTo,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = WorkshopColors.SheetSurface,
        scrimColor = Color.Black.copy(alpha = 0.62f),
        dragHandle = { WorkshopSheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 760.dp)
                .verticalScroll(rememberScrollState())
                .animateContentSize(animationSpec = WorkshopMotion.sectionSpec())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "دوره گزارش",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = WorkshopColors.Ink,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = WorkshopColors.KraftDeep,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = "انتخاب فعلی: $currentLabel",
                    color = WorkshopColors.KraftDeep,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // گزینه‌های سریع؛ انتخاب‌شده پس‌زمینه و حاشیه و تیک دارد.
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PeriodQuickCard(
                    label = FinancePeriod.TODAY.label,
                    detail = reportDayLabel(today),
                    isSelected = isReportQuickPeriodSelected(
                        FinancePeriod.TODAY, period, reportYear,
                    ),
                    onClick = { onSelectPeriod(FinancePeriod.TODAY) },
                    modifier = Modifier.weight(1f),
                )
                PeriodQuickCard(
                    label = FinancePeriod.WEEK.label,
                    detail = "از شنبه تا جمعه",
                    isSelected = isReportQuickPeriodSelected(
                        FinancePeriod.WEEK, period, reportYear,
                    ),
                    onClick = { onSelectPeriod(FinancePeriod.WEEK) },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PeriodQuickCard(
                    label = FinancePeriod.MONTH.label,
                    detail = reportMonthLabel(today.year, today.month),
                    isSelected = isReportQuickPeriodSelected(
                        FinancePeriod.MONTH, period, reportYear,
                    ),
                    onClick = { onSelectPeriod(FinancePeriod.MONTH) },
                    modifier = Modifier.weight(1f),
                )
                PeriodQuickCard(
                    label = FinancePeriod.CUSTOM.label,
                    detail = if (customFrom != null && customTo != null) {
                        reportCustomRangeLabel(customFrom, customTo)
                    } else {
                        "از یک روز تا یک روز"
                    },
                    isSelected = isReportQuickPeriodSelected(
                        FinancePeriod.CUSTOM, period, reportYear,
                    ),
                    // بازه دلخواه اول باز می‌شود تا از/تا با چرخ
                    // انتخاب و بعد تأیید شود؛ لمس تنها اعمالش نمی‌کند.
                    onClick = { customExpanded = true },
                    modifier = Modifier.weight(1f),
                )
            }

            if (customExpanded) {
                CustomRangePanel(
                    fromDate = customFromDate,
                    toDate = customToDate,
                    editingTo = editingTo,
                    scrolling = customScrolling,
                    onEditingToChange = { editingTo = it },
                    onFromDateChange = { customFromDate = it },
                    onToDateChange = { customToDate = it },
                    onScrollingChange = { customScrolling = it },
                    onConfirm = {
                        val (from, to) = normalizedReportCustomRange(
                            jalaliToMillis(customFromDate),
                            jalaliToMillis(customToDate),
                        )
                        onSelectCustom(from, to)
                    },
                )
            }

            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "ماه مشخص",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = WorkshopColors.Ink,
                    modifier = Modifier.weight(1f),
                )
                if (reportYear != null) {
                    SelectedBadge()
                }
            }
            Text(
                text = "با چرخ ماه و سال به هر سالی برو؛ گزارش دقیقاً " +
                    "همان ماه شمسی می‌شود.",
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodySmall,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GhostPillButton(
                    text = "ماه قبل",
                    onClick = {
                        val (year, month) = JalaliCalendar.shiftMonth(
                            draftYear, draftMonth, -1,
                        )
                        draftYear = year
                        draftMonth = month
                    },
                )
                Text(
                    text = reportMonthLabel(draftYear, draftMonth),
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                GhostPillButton(
                    text = "ماه بعد",
                    onClick = {
                        val (year, month) = JalaliCalendar.shiftMonth(
                            draftYear, draftMonth, 1,
                        )
                        draftYear = year
                        draftMonth = month
                    },
                )
            }
            JalaliYearMonthWheel(
                year = draftYear,
                month = draftMonth,
                onYearMonthChange = { year, month ->
                    draftYear = year
                    draftMonth = month
                },
                onScrollingChange = { monthScrolling = it },
            )
            PrimaryPillButton(
                text = "نمایش گزارش " +
                    reportMonthLabel(draftYear, draftMonth),
                // تا چرخ می‌چرخد تأیید خاموش است تا ماه نیمه‌راه
                // چرخاندن اعمال نشود.
                enabled = !monthScrolling,
                onClick = { onSelectMonth(draftYear, draftMonth) },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

/** کارت گزینه سریع دوره؛ انتخاب‌شده تیک و حاشیه سبز دارد. */
@Composable
private fun PeriodQuickCard(
    label: String,
    detail: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isSelected) {
                    WorkshopColors.KraftSoft
                } else {
                    WorkshopColors.Surface2
                },
            )
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) {
                    WorkshopColors.Kraft
                } else {
                    WorkshopColors.Line
                },
                shape = RoundedCornerShape(20.dp),
            )
            .semantics {
                role = Role.Button
                this.selected = isSelected
                contentDescription = "دوره گزارش: $label" +
                    if (isSelected) "، انتخاب‌شده" else ""
            }
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.ExtraBold,
                color = WorkshopColors.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (isSelected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "انتخاب‌شده",
                    tint = WorkshopColors.KraftDeep,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Text(
            text = detail,
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** نشان کوچک «انتخاب فعلی» کنار عنوان بخش ماه مشخص. */
@Composable
private fun SelectedBadge() {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.KraftSoft)
            .border(1.dp, WorkshopColors.Kraft, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = WorkshopColors.KraftDeep,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.size(4.dp))
        Text(
            text = "انتخاب فعلی",
            color = WorkshopColors.KraftDeep,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

/**
 * پنل بازه دلخواه: از و تا هرکدام کارت خودش را دارد و چرخ روز و
 * ماه و سال تاریخِ در حال ویرایش را عوض می‌کند؛ تأیید هر دو سر
 * بازه را با هم اعمال می‌کند.
 */
@Composable
private fun CustomRangePanel(
    fromDate: JalaliDate,
    toDate: JalaliDate,
    editingTo: Boolean,
    scrolling: Boolean,
    onEditingToChange: (Boolean) -> Unit,
    onFromDateChange: (JalaliDate) -> Unit,
    onToDateChange: (JalaliDate) -> Unit,
    onScrollingChange: (Boolean) -> Unit,
    onConfirm: () -> Unit,
) {
    val fromMillis = jalaliToMillis(fromDate)
    val toMillis = jalaliToMillis(toDate)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PeriodQuickCard(
                label = "از",
                detail = reportDayLabel(fromDate),
                isSelected = !editingTo,
                onClick = { onEditingToChange(false) },
                modifier = Modifier.weight(1f),
            )
            PeriodQuickCard(
                label = "تا",
                detail = reportDayLabel(toDate),
                isSelected = editingTo,
                onClick = { onEditingToChange(true) },
                modifier = Modifier.weight(1f),
            )
        }
        // با عوض‌شدن سرِ در حال ویرایش چرخ از نو روی همان تاریخ
        // ساخته می‌شود تا جای ردیف‌ها از تاریخ قبلی نماند.
        key(editingTo) {
            JalaliDateWheel(
                date = if (editingTo) toDate else fromDate,
                onDateChange = { date ->
                    if (editingTo) onToDateChange(date) else onFromDateChange(date)
                },
                onScrollingChange = onScrollingChange,
            )
        }
        if (fromMillis > toMillis) {
            Text(
                text = "«از» بعد از «تا»ست؛ هنگام تأیید جابه‌جا " +
                    "می‌شود تا بازه درست خوانده شود.",
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        PrimaryPillButton(
            text = "نمایش بازه " +
                reportCustomRangeLabel(fromMillis, toMillis),
            enabled = !scrolling,
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
