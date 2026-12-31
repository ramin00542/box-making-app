package ir.ramin00542.boxmaking.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.JALALI_MONTH_NAMES
import ir.ramin00542.boxmaking.core.common.JalaliCalendar
import ir.ramin00542.boxmaking.core.common.JalaliDate
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import kotlin.math.abs
import kotlinx.coroutines.launch

/**
 * اصلاح تاریخ نامعتبر چرخ انتخاب: ماه به ۱ تا ۱۲ و روز به روزهای واقعی
 * همان ماه محدود می‌شود؛ مثلاً ۳۰ اسفند سال غیرکبیسه به ۲۹ اسفند
 * برمی‌گردد و ۳۱ مهر به ۳۰ مهر. خروجی همیشه تاریخ معتبر است.
 */
internal fun clampJalaliDate(year: Int, month: Int, day: Int): JalaliDate {
    val safeMonth = month.coerceIn(1, 12)
    val safeDay = day.coerceIn(1, JalaliCalendar.daysInMonth(year, safeMonth))
    return JalaliDate(year, safeMonth, safeDay)
}

/** جابه‌جایی ماه با اصلاح روز؛ ۳۱ شهریور با یک ماه جلو ۳۰ مهر می‌شود. */
internal fun shiftJalaliMonthClamped(date: JalaliDate, delta: Int): JalaliDate {
    val (year, month) = JalaliCalendar.shiftMonth(date.year, date.month, delta)
    return clampJalaliDate(year, month, date.day)
}

/**
 * بازه سال چرخ انتخاب: ۱۲۰ سال گذشته تا ۳۰ سال آینده نسبت به امروز؛
 * اگر تاریخ لنگر (انتخاب فعلی یا ماه در حال نمایش) بیرون بازه باشد،
 * بازه تا همان سال کش می‌آید تا مقدار فعلی همیشه روی چرخ باشد.
 */
internal fun jalaliWheelYearRange(todayYear: Int, anchorYear: Int): IntRange =
    minOf(todayYear - 120, anchorYear)..maxOf(todayYear + 30, anchorYear)

/**
 * بازه سال هر چرخ فقط یک بار هنگام ساخته‌شدن حساب می‌شود تا با
 * چرخاندن سال، شاخص ردیف‌ها جابه‌جا نشود و چرخ نپرد؛ لنگر همان
 * سال آغازین است و بازه ۱۲۰ سال گذشته تا ۳۰ سال آینده را می‌پوشاند.
 */
@Composable
private fun rememberWheelYearRange(anchorYear: Int): IntRange = remember {
    jalaliWheelYearRange(
        todayYear = millisToJalali(System.currentTimeMillis()).year,
        anchorYear = anchorYear,
    )
}

/**
 * سه چرخ غلتان روز و ماه و سال مثل رمز گاوصندوق؛ در راست‌چین روز سمت
 * راست، ماه وسط و سال سمت چپ است، همان ترتیب نوشتن تاریخ فارسی.
 * هر تغییر ماه یا سال، روز نامعتبر را همان لحظه اصلاح می‌کند.
 * مقدار فقط وقتی چرخ ایستاد گزارش می‌شود و [onScrollingChange] تا
 * ایستادن چرخ true است تا دکمه تأیید تاریخ نیمه‌راه را ذخیره نکند.
 */
@Composable
fun JalaliDateWheel(
    date: JalaliDate,
    onDateChange: (JalaliDate) -> Unit,
    onScrollingChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val yearRange = rememberWheelYearRange(date.year)
    val daysInMonth = JalaliCalendar.daysInMonth(date.year, date.month)
    var dayScrolling by remember { mutableStateOf(false) }
    var monthScrolling by remember { mutableStateOf(false) }
    var yearScrolling by remember { mutableStateOf(false) }
    LaunchedEffect(dayScrolling, monthScrolling, yearScrolling) {
        onScrollingChange(dayScrolling || monthScrolling || yearScrolling)
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        JalaliWheelColumn(
            label = "روز",
            items = remember(daysInMonth) {
                (1..daysInMonth).map { it.toString().toPersianDigits() }
            },
            selectedIndex = date.day - 1,
            onSelectedIndexChange = { index ->
                onDateChange(clampJalaliDate(date.year, date.month, index + 1))
            },
            onScrollingChange = { dayScrolling = it },
            modifier = Modifier.weight(0.85f),
        )
        JalaliWheelColumn(
            label = "ماه",
            items = JALALI_MONTH_NAMES,
            selectedIndex = date.month - 1,
            onSelectedIndexChange = { index ->
                onDateChange(clampJalaliDate(date.year, index + 1, date.day))
            },
            onScrollingChange = { monthScrolling = it },
            modifier = Modifier.weight(1.35f),
        )
        JalaliWheelColumn(
            label = "سال",
            items = remember(yearRange) {
                yearRange.map { it.toString().toPersianDigits() }
            },
            selectedIndex = date.year - yearRange.first,
            onSelectedIndexChange = { index ->
                onDateChange(
                    clampJalaliDate(yearRange.first + index, date.month, date.day),
                )
            },
            onScrollingChange = { yearScrolling = it },
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * دو چرخ غلتان ماه و سال برای انتخاب یک ماه شمسی کامل؛ در راست‌چین
 * ماه سمت راست و سال سمت چپ است. رفتن به سال‌های قبل با یک چرخاندن
 * سال انجام می‌شود، نه ده‌ها بار «ماه قبل». مقدار فقط وقتی چرخ
 * ایستاد گزارش می‌شود.
 */
@Composable
fun JalaliYearMonthWheel(
    year: Int,
    month: Int,
    onYearMonthChange: (year: Int, month: Int) -> Unit,
    onScrollingChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val yearRange = rememberWheelYearRange(year)
    val safeMonth = month.coerceIn(1, 12)
    var monthScrolling by remember { mutableStateOf(false) }
    var yearScrolling by remember { mutableStateOf(false) }
    LaunchedEffect(monthScrolling, yearScrolling) {
        onScrollingChange(monthScrolling || yearScrolling)
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        JalaliWheelColumn(
            label = "ماه",
            items = JALALI_MONTH_NAMES,
            selectedIndex = safeMonth - 1,
            onSelectedIndexChange = { index ->
                onYearMonthChange(year, index + 1)
            },
            onScrollingChange = { monthScrolling = it },
            modifier = Modifier.weight(1.35f),
        )
        JalaliWheelColumn(
            label = "سال",
            items = remember(yearRange) {
                yearRange.map { it.toString().toPersianDigits() }
            },
            selectedIndex = year - yearRange.first,
            onSelectedIndexChange = { index ->
                onYearMonthChange(yearRange.first + index, safeMonth)
            },
            onScrollingChange = { yearScrolling = it },
            modifier = Modifier.weight(1f),
        )
    }
}

private val WheelItemHeight = 48.dp
private const val WHEEL_VISIBLE_ITEMS = 5

/**
 * یک چرخ غلتان: فهرست عمودی با چفت‌شدن (snap) روی ردیف وسط، نوار
 * انتخاب لیمویی کم‌رنگ وسط چرخ و محو و چرخش ملایم ردیف‌های کناری تا
 * حس استوانه گاوصندوق بدهد. مقدار فقط وقتی چرخ ایستاد گزارش می‌شود
 * تا ردشدن از ماه‌های کوتاه وسط چرخاندن، روز را بی‌جهت کم نکند.
 * زدن روی هر ردیف همان را به وسط می‌آورد؛ ارتفاع لمس هر ردیف ۴۸ است.
 */
@Composable
private fun JalaliWheelColumn(
    label: String,
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    onScrollingChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val safeSelected = selectedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = safeSelected,
    )
    val scope = rememberCoroutineScope()
    val currentOnSelected by rememberUpdatedState(onSelectedIndexChange)
    val currentOnScrolling by rememberUpdatedState(onScrollingChange)
    val currentSelected by rememberUpdatedState(safeSelected)
    // ردیفی که مرکزش به مرکز چرخ نزدیک‌تر است، مقدار فعلی چرخ است.
    val centerIndex by remember {
        derivedStateOf {
            val layout = listState.layoutInfo
            val viewportCenter =
                (layout.viewportStartOffset + layout.viewportEndOffset) / 2
            layout.visibleItemsInfo.minByOrNull { item ->
                abs(item.offset + item.size / 2 - viewportCenter)
            }?.index ?: currentSelected
        }
    }
    // گزارش مقدار فقط بعد از چرخاندن کاربر و ایستادن چرخ؛ در شروع کار
    // و همگام‌سازی برنامه‌ای مقداری گزارش نمی‌شود تا تاریخ نپرد و
    // مقدار تکراری هم حلقه به‌روزرسانی نمی‌سازد.
    var lastReported by remember { mutableIntStateOf(safeSelected) }
    var wasScrolling by remember { mutableStateOf(false) }
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }.collect { scrolling ->
            currentOnScrolling(scrolling)
            if (scrolling) {
                wasScrolling = true
            } else if (wasScrolling) {
                wasScrolling = false
                if (centerIndex != lastReported) {
                    lastReported = centerIndex
                    currentOnSelected(centerIndex)
                }
            }
        }
    }
    // همگام‌سازی از بیرون (اصلاح روز، ماه قبل و بعد): اگر مقدار عوض شده
    // و چرخ نمی‌چرخد، ردیف تازه به وسط می‌آید.
    LaunchedEffect(safeSelected, items.size) {
        if (!listState.isScrollInProgress && centerIndex != safeSelected) {
            lastReported = safeSelected
            listState.animateScrollToItem(safeSelected)
        } else if (centerIndex == safeSelected) {
            lastReported = safeSelected
        }
    }
    val itemHeightPx = with(LocalDensity.current) { WheelItemHeight.toPx() }

    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = WorkshopColors.Muted,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(WheelItemHeight * WHEEL_VISIBLE_ITEMS)
                .clip(RoundedCornerShape(20.dp))
                .background(WorkshopColors.Surface2)
                .semantics {
                    contentDescription =
                        "$label: ${items.getOrElse(safeSelected) { "" }}"
                },
        ) {
            // نوار انتخاب وسط چرخ، زیر ردیف‌ها.
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp)
                    .height(WheelItemHeight)
                    .clip(RoundedCornerShape(14.dp))
                    .background(WorkshopColors.KraftSoft)
                    .border(
                        1.dp,
                        WorkshopColors.Kraft.copy(alpha = 0.45f),
                        RoundedCornerShape(14.dp),
                    ),
            )
            LazyColumn(
                state = listState,
                flingBehavior = rememberSnapFlingBehavior(listState),
                contentPadding = PaddingValues(
                    vertical = WheelItemHeight * (WHEEL_VISIBLE_ITEMS / 2),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(count = items.size, key = { index -> index }) { index ->
                    val itemInfo = listState.layoutInfo.visibleItemsInfo
                        .firstOrNull { it.index == index }
                    val viewportCenter = (
                        listState.layoutInfo.viewportStartOffset +
                            listState.layoutInfo.viewportEndOffset
                        ) / 2
                    val distanceItems = if (itemInfo == null || itemHeightPx == 0f) {
                        2f
                    } else {
                        abs(itemInfo.offset + itemInfo.size / 2 - viewportCenter) /
                            itemHeightPx
                    }
                    val isCenter = index == centerIndex
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(WheelItemHeight)
                            .graphicsLayer {
                                alpha = 1f - 0.32f * distanceItems.coerceAtMost(2f)
                                val scale = 1f - 0.07f * distanceItems.coerceAtMost(2f)
                                scaleX = scale
                                scaleY = scale
                                rotationX = (
                                    if (itemInfo != null &&
                                        itemInfo.offset + itemInfo.size / 2 <
                                        viewportCenter
                                    ) {
                                        16f
                                    } else {
                                        -16f
                                    }
                                    ) * distanceItems.coerceAtMost(2f)
                                cameraDistance = 12f * density
                            }
                            .semantics {
                                role = Role.Button
                                selected = isCenter
                                contentDescription = "$label ${items[index]}"
                            }
                            .clickable {
                                scope.launch {
                                    listState.animateScrollToItem(index)
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = items[index],
                            style = if (isCenter) {
                                MaterialTheme.typography.titleMedium
                            } else {
                                MaterialTheme.typography.bodyLarge
                            },
                            color = if (isCenter) {
                                WorkshopColors.Ink
                            } else {
                                WorkshopColors.Muted
                            },
                            fontWeight = if (isCenter) {
                                FontWeight.ExtraBold
                            } else {
                                FontWeight.Medium
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }
                }
            }
        }
    }
}
