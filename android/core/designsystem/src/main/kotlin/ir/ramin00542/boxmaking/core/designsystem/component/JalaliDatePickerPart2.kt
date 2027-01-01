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

/** شبکه روزهای ماه؛ همان تقویم قبلی، جدا شده تا چرخ کنارش بنشیند. */
@Composable
internal fun JalaliMonthGrid(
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
internal fun LocalDate.toJalali(): JalaliDate =
    JalaliCalendar.fromGregorian(year, monthValue, dayOfMonth)

/** چیپ انتخاب سریع تاریخ؛ «امروز» با سبز لیمویی برجسته است. */
@Composable
internal fun QuickDateChip(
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
