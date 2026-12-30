package ir.ramin00542.boxmaking.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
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
 * برگه تقویم ماه جاری باز می‌شود و روز انتخاب می‌شود.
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
            modifier = Modifier.padding(start = 6.dp, bottom = 7.dp),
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 20.dp)
                .padding(start = 8.dp, top = 4.dp),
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
        // ظرف برگه تقویم شیشه‌ای برجسته است و رنگ ظرف شفاف می‌ماند تا
        // گرادیان هایلایت لبه بالا و مرز روشن آن دیده شود؛ آلفای بالای
        // شیشه خوانایی روزها را در هر دو تم حفظ می‌کند.
        val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ModalBottomSheet(
            onDismissRequest = { sheetOpen = false },
            modifier = Modifier.workshopGlass(sheetShape, prominent = true),
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = sheetShape,
            containerColor = Color.Transparent,
            scrimColor = Color.Black.copy(alpha = 0.62f),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 4.dp)
                        .size(width = 44.dp, height = 5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(WorkshopColors.Line),
                )
            },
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
    val daysInMonth = JalaliCalendar.daysInMonth(viewYear, viewMonth)
    val firstWeekday = JalaliCalendar.firstWeekdayOfMonth(viewYear, viewMonth)
    val cells = firstWeekday + daysInMonth
    val rows = (cells + 6) / 7

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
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
                    val (year, month) = JalaliCalendar.shiftMonth(viewYear, viewMonth, -1)
                    viewYear = year
                    viewMonth = month
                },
            )
            Text(
                text = "${JalaliDate(viewYear, viewMonth, 1).monthName} $viewYear"
                    .toPersianDigits(),
                style = MaterialTheme.typography.titleMedium,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            GhostPillButton(
                text = "ماه بعد",
                onClick = {
                    val (year, month) = JalaliCalendar.shiftMonth(viewYear, viewMonth, 1)
                    viewYear = year
                    viewMonth = month
                },
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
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
                            .aspectRatio(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (day in 1..daysInMonth) {
                            val date = JalaliDate(viewYear, viewMonth, day)
                            val isSelected = date == selected
                            val isToday = date == today
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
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
                                    .clickable { onSelect(jalaliToMillis(date)) },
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
            .height(44.dp)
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
