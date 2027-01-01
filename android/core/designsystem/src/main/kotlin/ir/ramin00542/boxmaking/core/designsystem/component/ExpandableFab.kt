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
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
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
            // وقتی اقدام‌ها باز است پس‌زمینه تیره می‌شود و همه لمس‌ها
            // را می‌گیرد: اسکرول صفحه زیرین قفل است و کلیک اتفاقی روی
            // کارت زیر آن ثبت نمی‌شود. لمس بیرون اقدام‌ها آن‌ها را
            // می‌بندد و با بستن، اسکرول برمی‌گردد.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .semantics {
                        role = Role.Button
                        this.contentDescription = "بستن اقدام‌ها"
                    }
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            var downPosition: Offset? = null
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                event.changes.forEach { change ->
                                    if (change.changedToDown()) {
                                        downPosition = change.position
                                    }
                                    if (change.changedToUp()) {
                                        val down = downPosition
                                        // یک ضربه روی بخش خالی شناور را
                                        // می‌بندد؛ کشیدن روی پس‌زمینه فقط
                                        // اسکرول زیرین را قفل نگه می‌دارد.
                                        if (down != null &&
                                            (change.position - down).getDistance() <=
                                            viewConfiguration.touchSlop
                                        ) {
                                            expanded = false
                                        }
                                        downPosition = null
                                    }
                                    change.consume()
                                }
                            }
                        }
                    },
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
            verticalArrangement = Arrangement.spacedBy(8.dp),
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
                    verticalArrangement = Arrangement.spacedBy(8.dp),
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
            .heightIn(min = 44.dp)
            .widthIn(min = 132.dp)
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
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Icon(
            imageVector = action.icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = action.label,
            style = MaterialTheme.typography.labelMedium,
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
