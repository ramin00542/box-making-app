package ir.ramin00542.boxmaking.core.designsystem.component

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.JALALI_WEEKDAY_NAMES
import ir.ramin00542.boxmaking.core.common.JalaliCalendar
import ir.ramin00542.boxmaking.core.common.JalaliDate
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** تبدیل میلی‌ثانیه epoch به تاریخ شمسی با منطقه زمانی گوشی. */
fun millisToJalali(millis: Long): JalaliDate {
    val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
    return JalaliCalendar.fromGregorian(date.year, date.monthValue, date.dayOfMonth)
}

/** تبدیل تاریخ شمسی به میلی‌ثانیه آغاز همان روز در منطقه زمانی گوشی. */
fun jalaliToMillis(date: JalaliDate): Long {
    val (year, month, day) = JalaliCalendar.toGregorian(date)
    return LocalDate.of(year, month, day)
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()
}

/** نمایش تاریخ شمسی مثل «۸ دی ۱۴۰۵». */
fun jalaliDisplayText(millis: Long?): String {
    if (millis == null) return "انتخاب تاریخ"
    val date = millisToJalali(millis)
    return "${date.day} ${date.monthName} ${date.year}".toPersianDigits()
}

/**
 * فیلد تاریخ با انتخاب‌گر تقویم شمسی؛ نوشتن دستی تاریخ دیگر لازم نیست
 * چون رقم‌ها و جداکننده در فیلد راست‌چین قاطی می‌شدند. با زدن فیلد،
 * برگه تقویم ماه جاری باز می‌شود و روز انتخاب می‌شود؛ با زدن روی
 * «ماه سال» بالای تقویم، چرخ انتخاب سال و ماه و روز باز می‌شود تا
 * رفتن به سال‌های قبل با یک چرخاندن انجام شود، نه ده‌ها بار «ماه قبل».
 * این مؤلفه مشترک همه انتخاب‌گرهای تاریخ برنامه است.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkshopDateField(
    label: String,
    millis: Long?,
    onSelect: (Long?) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    helper: String? = null,
    allowClear: Boolean = false,
) {
    var sheetOpen by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = WorkshopColors.Muted,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(
                start = WorkshopSpacing.FieldLabelStart,
                bottom = 7.dp,
            ),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(WorkshopSizes.FieldHeight)
                .clip(RoundedCornerShape(20.dp))
                .background(WorkshopColors.Surface2)
                .border(
                    1.dp,
                    if (error != null) {
                        WorkshopColors.Danger
                    } else {
                        Color.Transparent
                    },
                    RoundedCornerShape(20.dp),
                )
                .semantics {
                    role = Role.Button
                    contentDescription = "$label: ${jalaliDisplayText(millis)}"
                }
                .clickable {
                    focusManager.clearFocus()
                    sheetOpen = true
                }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = jalaliDisplayText(millis),
                style = MaterialTheme.typography.bodyLarge,
                color = if (millis == null) WorkshopColors.Muted else WorkshopColors.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Filled.DateRange,
                contentDescription = "انتخاب $label",
                tint = WorkshopColors.Muted,
            )
        }
        if (error != null || helper != null) Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 20.dp)
                .padding(
                    start = WorkshopSpacing.FieldLabelStart,
                    top = 4.dp,
                ),
        ) {
            when {
                error != null -> Text(
                    text = error,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopColors.Danger,
                )
                helper != null -> Text(
                    text = helper,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopColors.Muted,
                )
            }
        }
    }

    if (sheetOpen) {
        // ظرف برگه تقویم کاملاً مات است تا صفحه پشت آن دیده نشود.
        val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ModalBottomSheet(
            onDismissRequest = { sheetOpen = false },
            sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
            shape = sheetShape,
            containerColor = WorkshopColors.SheetSurface,
            scrimColor = Color.Black.copy(alpha = 0.62f),
            dragHandle = { WorkshopSheetDragHandle() },
        ) {
            JalaliCalendarSheet(
                title = label,
                selectedMillis = millis,
                allowClear = allowClear,
                onSelect = { selected ->
                    onSelect(selected)
                    sheetOpen = false
                },
            )
        }
    }
}

@Composable
private fun JalaliCalendarSheet(
    title: String,
    selectedMillis: Long?,
    allowClear: Boolean,
    onSelect: (Long?) -> Unit,
) {
    val today = remember { millisToJalali(System.currentTimeMillis()) }
    val initial = remember(selectedMillis) {
        selectedMillis?.let { millisToJalali(it) } ?: today
    }
    var viewYear by remember { mutableIntStateOf(initial.year) }
    var viewMonth by remember { mutableIntStateOf(initial.month) }
    val selected = selectedMillis?.let { millisToJalali(it) }
    // حالت چرخ انتخاب: پیش‌نویس تاریخ روی چرخ‌ها تا تأیید نهایی.
    var wheelOpen by remember { mutableStateOf(false) }
    var wheelDate by remember { mutableStateOf(initial) }
    var wheelsScrolling by remember { mutableStateOf(false) }
    val headerDate = if (wheelOpen) {
        wheelDate
    } else {
        JalaliDate(viewYear, viewMonth, 1)
    }
    val chevronRotation by animateFloatAsState(
        targetValue = if (wheelOpen) 180f else 0f,
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "dateWheelChevron",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = WorkshopMotion.sectionSpec())
            .padding(horizontal = 12.dp)
            .padding(bottom = 28.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GhostPillButton(
                text = "ماه قبل",
                onClick = {
                    if (wheelOpen) {
                        wheelDate = shiftJalaliMonthClamped(wheelDate, -1)
                    } else {
                        val (year, month) =
                            JalaliCalendar.shiftMonth(viewYear, viewMonth, -1)
                        viewYear = year
                        viewMonth = month
                    }
                },
            )
            // عنوان ماه و سال دکمه است: با زدن رویش چرخ انتخاب باز و
            // بسته می‌شود تا رسیدن به سال‌های قبل سریع باشد.
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .padding(horizontal = 8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(WorkshopColors.Surface2)
                    .semantics {
                        role = Role.Button
                        contentDescription = if (wheelOpen) {
                            "بستن چرخ انتخاب سال و ماه و روز"
                        } else {
                            "بازکردن چرخ انتخاب سال و ماه و روز"
                        }
                    }
                    .clickable {
                        if (wheelOpen) {
                            viewYear = wheelDate.year
                            viewMonth = wheelDate.month
                            wheelOpen = false
                        } else {
                            // چرخ از همان ماه در حال نمایش شروع می‌شود؛
                            // روز انتخاب فعلی یا امروز، اصلاح‌شده.
                            wheelDate = clampJalaliDate(
                                year = viewYear,
                                month = viewMonth,
                                day = selected?.day ?: today.day,
                            )
                            wheelOpen = true
                        }
                    }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "${headerDate.monthName} ${headerDate.year}"
                        .toPersianDigits(),
                    style = MaterialTheme.typography.titleMedium,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = WorkshopColors.Muted,
                    modifier = Modifier.rotate(chevronRotation),
                )
            }
            GhostPillButton(
                text = "ماه بعد",
                onClick = {
                    if (wheelOpen) {
                        wheelDate = shiftJalaliMonthClamped(wheelDate, 1)
                    } else {
                        val (year, month) =
                            JalaliCalendar.shiftMonth(viewYear, viewMonth, 1)
                        viewYear = year
                        viewMonth = month
                    }
                },
            )
        }
        if (!wheelOpen) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "برای رفتن به سال‌های قبل روی ماه و سال بزن تا چرخ انتخاب باز شود.",
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        if (wheelOpen) {
            JalaliDateWheel(
                date = wheelDate,
                onDateChange = { wheelDate = it },
                onScrollingChange = { wheelsScrolling = it },
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GhostPillButton(
                    text = "نمایش تقویم",
                    onClick = {
                        viewYear = wheelDate.year
                        viewMonth = wheelDate.month
                        wheelOpen = false
                    },
                    modifier = Modifier.weight(1f),
                )
                // تأیید تا وقتی چرخ می‌چرخد خاموش است تا تاریخ نیمه‌راه
                // چرخاندن ذخیره نشود؛ اول چرخ می‌ایستد، بعد تأیید.
                PrimaryPillButton(
                    text = "تأیید ${wheelDate.day} ${wheelDate.monthName} " +
                        "${wheelDate.year}".toPersianDigits(),
                    enabled = !wheelsScrolling,
                    onClick = { onSelect(jalaliToMillis(wheelDate)) },
                    modifier = Modifier.weight(1.4f),
                )
            }
        } else {
            JalaliMonthGrid(
                viewYear = viewYear,
                viewMonth = viewMonth,
                selected = selected,
                today = today,
                onSelectDay = { date -> onSelect(jalaliToMillis(date)) },
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        // انتخاب سریع؛ در راست‌چین دیروز سمت راست و فردا سمت چپ است تا
        // ترتیب زمانی از راست به چپ خوانده شود.
        val todayLocal = remember { LocalDate.now() }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            QuickDateChip(
                text = "دیروز",
                emphasized = false,
                onClick = {
                    onSelect(jalaliToMillis(todayLocal.minusDays(1).toJalali()))
                },
                modifier = Modifier.weight(1f),
            )
            QuickDateChip(
                text = "امروز",
                emphasized = true,
                onClick = { onSelect(jalaliToMillis(today)) },
                modifier = Modifier.weight(1f),
            )
            QuickDateChip(
                text = "فردا",
                emphasized = false,
                onClick = {
                    onSelect(jalaliToMillis(todayLocal.plusDays(1).toJalali()))
                },
                modifier = Modifier.weight(1f),
            )
        }
        if (allowClear) {
            Spacer(modifier = Modifier.height(10.dp))
            GhostPillButton(
                text = "پاک‌کردن",
                onClick = { onSelect(null) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** شبکه روزهای ماه؛ همان تقویم قبلی، جدا شده تا چرخ کنارش بنشیند. */
@Composable
private fun JalaliMonthGrid(
    viewYear: Int,
    viewMonth: Int,
    selected: JalaliDate?,
    today: JalaliDate,
    onSelectDay: (JalaliDate) -> Unit,
) {
    val daysInMonth = JalaliCalendar.daysInMonth(viewYear, viewMonth)
    val firstWeekday = JalaliCalendar.firstWeekdayOfMonth(viewYear, viewMonth)
    val cells = firstWeekday + daysInMonth
    val rows = (cells + 6) / 7
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            JALALI_WEEKDAY_NAMES.forEach { name ->
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelMedium,
                    color = WorkshopColors.Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        for (row in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (column in 0..6) {
                    val day = row * 7 + column - firstWeekday + 1
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (day in 1..daysInMonth) {
                            val date = JalaliDate(viewYear, viewMonth, day)
                            val isSelected = date == selected
                            val isToday = date == today
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(CircleShape)
                                    .then(
                                        if (isSelected) {
                                            Modifier.background(
                                                WorkshopColors.KraftGradient,
                                            )
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .border(
                                        width = if (isToday && !isSelected) 1.5.dp else 0.dp,
                                        color = if (isToday && !isSelected) {
                                            WorkshopColors.Kraft
                                        } else {
                                            Color.Transparent
                                        },
                                        shape = CircleShape,
                                    )
                                    .semantics {
                                        role = Role.Button
                                        this.selected = isSelected
                                        contentDescription =
                                            "$day ${date.monthName} $viewYear"
                                                .toPersianDigits()
                                    }
                                    .clickable { onSelectDay(date) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = day.toString().toPersianDigits(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected || isToday) {
                                        FontWeight.ExtraBold
                                    } else {
                                        FontWeight.Medium
                                    },
                                    color = if (isSelected) {
                                        WorkshopColors.OnKraft
                                    } else {
                                        WorkshopColors.Ink
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** تبدیل تاریخ میلادی به شمسی برای چیپ‌های انتخاب سریع. */
private fun LocalDate.toJalali(): JalaliDate =
    JalaliCalendar.fromGregorian(year, monthValue, dayOfMonth)

/** چیپ انتخاب سریع تاریخ؛ «امروز» با سبز لیمویی برجسته است. */
@Composable
private fun QuickDateChip(
    text: String,
    emphasized: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .then(
                if (emphasized) {
                    Modifier.background(WorkshopColors.KraftGradient)
                } else {
                    Modifier.background(WorkshopColors.Surface2)
                },
            )
            .semantics {
                role = Role.Button
                contentDescription = text
            }
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (emphasized) WorkshopColors.OnKraft else WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
