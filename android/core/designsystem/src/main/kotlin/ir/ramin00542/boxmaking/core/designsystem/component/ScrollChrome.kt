package ir.ramin00542.boxmaking.core.designsystem.component

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes

/**
 * وضعیت مشترک جمع‌شدن سربرگ و چیپ و فیلتر هنگام اسکرول همه بخش‌ها.
 *
 * اسکرول رو به پایین (انگشت رو به بالا) بعد از یک آستانه کوتاه سربرگ را
 * جمع می‌کند تا محتوا تمام صفحه را بگیرد و هیچ نوار سیاهی پشت سربرگ
 * نماند؛ اسکرول رو به بالا همان را برمی‌گرداند. جهت با تجمیع حرکت
 * سنجیده می‌شود تا لرزش ریز انگشت سربرگ را تیک‌تیک نکند و با عوض‌شدن
 * جهت، تجمیع از صفر شروع می‌شود.
 */
class ScrollChromeState internal constructor() {
    var visible by mutableStateOf(true)
        private set

    private var accumulated by mutableFloatStateOf(0f)

    /** deltaY منفی یعنی محتوا رو به پایین اسکرول می‌شود. */
    internal fun onScrollDelta(deltaY: Float) {
        if (deltaY == 0f) return
        // تغییر جهت، تجمیع قبلی را پاک می‌کند.
        if ((accumulated > 0f && deltaY < 0f) ||
            (accumulated < 0f && deltaY > 0f)
        ) {
            accumulated = 0f
        }
        accumulated += deltaY
        when {
            accumulated <= -HIDE_THRESHOLD_PX -> {
                visible = false
                accumulated = 0f
            }
            accumulated >= SHOW_THRESHOLD_PX -> {
                visible = true
                accumulated = 0f
            }
        }
    }

    /** بالای صفحه سربرگ همیشه دیده می‌شود. */
    fun show() {
        visible = true
        accumulated = 0f
    }

    private companion object {
        const val HIDE_THRESHOLD_PX = 140f
        const val SHOW_THRESHOLD_PX = 90f
    }
}

@Composable
fun rememberScrollChromeState(): ScrollChromeState =
    remember { ScrollChromeState() }

/**
 * اتصال اسکرول تو‌در‌تو به [ScrollChromeState]؛ روی ریشه صفحه گذاشته
 * می‌شود و حرکت اسکرول داخلی (فهرست تنبل یا ستون اسکرولی فرم و
 * جزئیات) را بدون مصرف‌کردن آن می‌شنود، پس اسکرول خودش دست نمی‌خورد.
 * حرکت افقی (چیپ‌ها و پیجر تب‌ها) نادیده گرفته می‌شود.
 */
fun Modifier.scrollChrome(state: ScrollChromeState): Modifier =
    this.nestedScroll(
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                // فقط حرکت عمودی غالب؛ کشش افقی برگشت و پیجر نباید
                // سربرگ را جمع کند.
                if (kotlin.math.abs(available.y) >
                    kotlin.math.abs(available.x)
                ) {
                    state.onScrollDelta(available.y)
                }
                return Offset.Zero
            }
        },
    )

/**
 * قاب جمع‌شونده سربرگ و بخش اضافه زیر آن (چیپ مانده، فیلترها و مانند
 * آن) با همان منحنی Carbon برنامه. پس‌زمینه‌ای ندارد؛ وقتی جمع است
 * هیچ نوار سیاهی بالای صفحه نمی‌ماند و محتوا جایش را می‌گیرد.
 */
@Composable
fun CollapsibleChrome(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(
            animationSpec = WorkshopMotion.sectionSpec(),
            expandFrom = Alignment.Top,
        ) + fadeIn(animationSpec = WorkshopMotion.sectionSpec()),
        exit = shrinkVertically(
            animationSpec = WorkshopMotion.sectionSpec(),
            shrinkTowards = Alignment.Top,
        ) + fadeOut(animationSpec = WorkshopMotion.sectionSpec()),
        modifier = modifier,
    ) {
        content()
    }
}

/** وضعیت جمع‌شدن سربرگ صفحه جاری؛ [ScrollChromeContainer] آن را می‌دهد. */
val LocalScrollChromeState = compositionLocalOf<ScrollChromeState?> { null }

/**
 * قاب ریشه صفحه‌های فرم و جزئیات و خانه: اسکرول داخلی را می‌شنود و
 * وضعیتش را به [CollapsibleChrome] سربرگ همان صفحه می‌دهد. پس‌زمینه
 * ندارد و دکمه ذخیره یا شناور اقدام می‌تواند با align روی همین قاب
 * بنشیند، بدون نوار سیاه پشت سربرگ یا دکمه.
 */
@Composable
fun ScrollChromeContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val state = rememberScrollChromeState()
    CompositionLocalProvider(LocalScrollChromeState provides state) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .scrollChrome(state),
            content = content,
        )
    }
}

/**
 * نسخه بدون پارامتر [CollapsibleChrome] برای سربرگ صفحه‌ای که داخل
 * [ScrollChromeContainer] است؛ بیرون آن همیشه دیده می‌شود.
 */
@Composable
fun CollapsibleChrome(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val state = LocalScrollChromeState.current
    CollapsibleChrome(
        visible = state?.visible ?: true,
        modifier = modifier,
        content = content,
    )
}

/**
 * دکمه ذخیره شناور فرم‌ها: فقط خود قرص لیمویی با سایه نرم روی محتوا
 * می‌نشیند و قاب یا نوار سیاه بزرگ پشتش نیست. صفحه باید به اندازه
 * [FloatingSaveBottomPadding] پدینگ پایین اسکرول داشته باشد تا آخرین
 * محتوا زیر دکمه گم نشود. خطای فرم، اگر باشد، در قرص کوچک سطح کارت
 * بالای دکمه دیده می‌شود، نه روی نوار تمام‌عرض.
 */
@Composable
fun FloatingSaveButton(
    text: String,
    state: SaveButtonState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    errorText: String? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!errorText.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(50))
                    .background(WorkshopColors.Surface)
                    .border(1.dp, WorkshopColors.Line, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    text = errorText,
                    color = WorkshopColors.Danger,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        SavePillButton(
            text = text,
            state = state,
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(14.dp, RoundedCornerShape(50), clip = false),
        )
    }
}

/**
 * پدینگ پایین اسکرول فرم‌ها: دکمه ذخیره شناور (۱۲ فاصله پایین و
 * دست‌کم ۵۲ ارتفاع، با متن دوخطی بیشتر) و قرص خطای احتمالی بالای
 * آن و فاصله امن؛ آخرین کارت فرم و دکمه‌های انتخاب عکسش کامل
 * بالای دکمه ذخیره دیده می‌شوند و زیر آن نمی‌افتند.
 */
val FloatingSaveBottomPadding = 148.dp

/** یک اقدام دکمه شناور بازشونده جزئیات. */
data class ExpandableFabAction(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
    val isDanger: Boolean = false,
    val isPrimary: Boolean = false,
)

/**
 * دکمه شناور بازشونده مشترک جزئیات مشتری و فاکتور، سمت چپ پایین صفحه:
 * یک بار زدن همه اقدام‌ها را به صورت قرص‌های نوشته‌دار بالای دکمه باز
 * می‌کند و دوباره زدن (یا برگشت یا زدن هر اقدام) آن را می‌بندد. هیچ
 * اقدامی حذف نمی‌شود؛ فهرست اقدام‌ها اگر بلند باشد خودش اسکرول می‌شود
 * و از صفحه بیرون نمی‌زند. روی محتوا شناور است و قاب سیاه ندارد؛
 * صفحه باید پدینگ پایین کافی داشته باشد تا آخرین محتوا زیر آن نرود.
 * در راست‌چین، سمت چپ فیزیکی یعنی BottomEnd.
 */
@Composable
fun ExpandableActionFab(
    actions: List<ExpandableFabAction>,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }
    BackHandler(enabled = expanded) { expanded = false }
    if (actions.isEmpty()) return
    Box(modifier = modifier.fillMaxSize()) {
        if (expanded) {
            // لمس بیرون اقدام‌ها فقط آن‌ها را می‌بندد و به محتوا نمی‌رسد
            // تا کلیک اتفاقی روی کارت زیر آن ثبت نشود. پوشش شفاف است و
            // نوار یا پرده سیاه روی صفحه نمی‌اندازد.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .semantics {
                        role = Role.Button
                        this.contentDescription = "بستن اقدام‌ها"
                    }
                    .clickable { expanded = false },
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    start = WorkshopSizes.ScreenPadding,
                    end = WorkshopSizes.ScreenPadding,
                    bottom = 14.dp,
                ),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(
                    animationSpec = WorkshopMotion.sectionSpec(),
                    expandFrom = Alignment.Bottom,
                ) + fadeIn(animationSpec = WorkshopMotion.sectionSpec()),
                exit = shrinkVertically(
                    animationSpec = WorkshopMotion.sectionSpec(),
                    shrinkTowards = Alignment.Bottom,
                ) + fadeOut(animationSpec = WorkshopMotion.sectionSpec()),
            ) {
                Column(
                    modifier = Modifier
                        .heightIn(max = 430.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    actions.forEach { action ->
                        ExpandableFabActionPill(
                            action = action,
                            onClick = {
                                expanded = false
                                action.onClick()
                            },
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(14.dp, CircleShape, clip = false)
                    .clip(CircleShape)
                    .background(WorkshopColors.KraftGradient)
                    .border(0.75.dp, WorkshopColors.GlassBorder, CircleShape)
                    .semantics {
                        role = Role.Button
                        this.contentDescription = contentDescription
                        stateDescription =
                            if (expanded) "اقدام‌ها باز است" else "اقدام‌ها بسته است"
                    }
                    .clickable(enabled = enabled) { expanded = !expanded },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (expanded) {
                        Icons.Filled.Close
                    } else {
                        Icons.Filled.Add
                    },
                    contentDescription = null,
                    tint = WorkshopColors.OnKraft,
                    modifier = Modifier
                        .size(28.dp)
                        .rotate(if (expanded) 90f else 0f),
                )
            }
        }
    }
}

@Composable
private fun ExpandableFabActionPill(
    action: ExpandableFabAction,
    onClick: () -> Unit,
) {
    val container = when {
        action.isPrimary -> WorkshopColors.Kraft
        action.isDanger -> WorkshopColors.DangerSoft
        else -> WorkshopColors.Surface
    }
    val content = when {
        action.isPrimary -> WorkshopColors.OnKraft
        action.isDanger -> WorkshopColors.Danger
        else -> WorkshopColors.Ink
    }
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .widthIn(min = 168.dp)
            .shadow(10.dp, RoundedCornerShape(50), clip = false)
            .clip(RoundedCornerShape(50))
            .background(container)
            .border(
                1.dp,
                if (action.isPrimary) Color.Transparent else WorkshopColors.Line,
                RoundedCornerShape(50),
            )
            .semantics {
                role = Role.Button
                contentDescription = action.label
            }
            .clickable(enabled = action.enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Icon(
            imageVector = action.icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(21.dp),
        )
        Text(
            text = action.label,
            style = MaterialTheme.typography.labelLarge,
            color = content,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.width(2.dp))
    }
}

/**
 * دکمه آیکونی کوچک کارت‌های فهرست با هدف لمسی ۴۸؛ برای ویرایش و حذف
 * کارت مشتری و مانند آن تا در همه فهرست‌ها یکدست باشد.
 */
@Composable
fun WorkshopCardIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = WorkshopColors.Muted,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = description
            }
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** فاصله امن پایین محتوا زیر دکمه شناور بازشونده. */
val ExpandableFabBottomPadding = 92.dp
