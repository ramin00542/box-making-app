package ir.ramin00542.boxmaking.core.designsystem.component

import android.icu.text.DateFormat
import android.icu.util.ULocale
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ripple
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.core.common.toCompactMoneyText
import java.util.Date
import kotlinx.coroutines.launch

/** نمایش تاریخ شمسی از میلی‌ثانیه epoch، مثل `faDate` نسخه وب. */
internal val persianDateFormat: DateFormat by lazy {
    DateFormat.getDateInstance(
        DateFormat.MEDIUM,
        ULocale("fa_IR@calendar=persian"),
    )
}

fun formatPersianDate(millis: Long?): String {
    if (millis == null) return "—"
    // DateFormat نخ‌امن نیست؛ نمونه مشترک با قفل استفاده می‌شود.
    return synchronized(persianDateFormat) {
        persianDateFormat.format(Date(millis))
    }
}

/** پس‌زمینه کاملاً ساده و بدون تزئین؛ در تم تیره مشکی خالص مثل عکس مرجع. */
@Composable
fun WorkshopBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WorkshopColors.Bg),
    ) {
        content()
    }
}

/**
 * سربرگ مینیمال نمونه مرجع: عنوان کوچک وسط صفحه، زیرعنوان کم‌رنگ
 * کوچک زیر آن و اقدام‌ها به صورت آیکون خطی در دایره ذغالی دو طرف.
 * بدون کادر و بدون عنوان درشت؛ در فهرست‌ها دایره جستجو جای اقدام
 * سمت چپ می‌نشیند و با بازشدن، عنوان با همان انیمیشن قبلی از پشت
 * کادر مات جستجو خارج می‌شود.
 */
@Composable
fun CurvedHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    action: @Composable (() -> Unit)? = null,
    /**
     * قرص شیشه‌ای هم‌شکل سربرگ فهرست‌ها؛ فرم و جزئیات و تنظیمات با
     * همین قرص و همان حاشیه فهرست شروع می‌شوند تا جای محتوا نپرد.
     */
    pill: Boolean = false,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = WorkshopSizes.HeaderHeight)
            // سربرگ تخت روی پس‌زمینه است؛ قرص براق کروم حذف شد تا
            // مثل عکس مرجع فقط عنوان و دو دایره کوچک دیده شود.
            .then(if (pill) Modifier.padding(horizontal = 4.dp) else Modifier),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                // جای آیکون‌های دو طرف خالی می‌ماند تا عنوان دقیقاً
                // وسط بماند و زیر دکمه برگشت یا اقدام نرود.
                .padding(horizontal = 64.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                ),
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp,
                    ),
                    color = WorkshopColors.Muted,
                    // زیرعنوان بلند تا دو خط می‌آید و در ارتفاع ثابت
                    // سربرگ جا می‌شود؛ بریده و ناقص دیده نمی‌شود.
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (onBack != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(48.dp)
                    .clip(CircleShape)
                    .semantics { role = Role.Button }
                    .clickable { onBack() },
                contentAlignment = Alignment.Center,
            ) {
                // دایره شیشه‌ای کوچک‌تر از هدف لمسی ۴۸ است؛ آیکون خطی
                // مینیمال نمونه روی سطح تقریباً مات با مرز روشن.
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(WorkshopColors.Surface2),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "برگرد",
                        tint = WorkshopColors.Ink,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
        if (action != null) {
            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                action()
            }
        }
    }
}

/**
 * بازخورد لمس نرم: هنگام فشار، عنصر کمی کوچک می‌شود و با فنر برمی‌گردد؛
 * فقط مقیاس گرافیکی است و چیدمان و بازترکیب صفحه را سنگین نمی‌کند.
 */
internal fun Modifier.pressClickable(
    enabled: Boolean = true,
    onClick: () -> Unit,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = WorkshopMotion.pressSpring(),
        label = "pressScale",
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = ripple(),
            enabled = enabled,
            onClick = onClick,
        )
}

/**
 * دکمه بزرگ سبز نمونه مرجع؛ ارتفاع بیشتر و تمام‌عرض‌پذیر است تا در
 * پایین فرم و کارت مثل نمونه یک دکمه اصلی پهن باشد. روی سربرگ تیره
 * نسخه لیمویی روشن آن می‌آید.
 */
@Composable
fun PrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onDarkHeader: Boolean = false,
    icon: ImageVector? = null,
    testTag: String? = null,
) {
    val brush = if (onDarkHeader) {
        WorkshopColors.HeaderButtonGradient
    } else {
        WorkshopColors.KraftGradient
    }
    val contentColor = if (onDarkHeader) {
        WorkshopColors.HeaderButtonText
    } else {
        WorkshopColors.OnKraft
    }
    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .height(WorkshopSizes.PrimaryButtonHeight)
            .clip(RoundedCornerShape(50))
            .background(brush)
            .alpha(if (enabled) 1f else 0.55f)
            .semantics { role = Role.Button }
            .pressClickable(enabled = enabled) { onClick() }
            .padding(horizontal = 22.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * دکمه قرصی فرعی ذغالی؛ همان فیلتر کشویی کوچک نمونه است: تخت، بدون
 * حاشیه پررنگ، آیکون خطی کوچک و متن جمع‌وجور.
 */
@Composable
fun GhostPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    Box(
        modifier = modifier
            .height(WorkshopSizes.HeaderActionHeight)
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.Surface)
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(50))
            .alpha(if (enabled) 1f else 0.55f)
            .semantics { role = Role.Button }
            .pressClickable(enabled = enabled) { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = WorkshopColors.Muted,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * دکمه خطر تخت ذغالی با متن و آیکون قرمز معنایی؛ نمونه مرجع دکمه
 * قرمز پررنگ ندارد و هم‌ارتفاع دکمه اصلی است تا در ردیف اقدام‌ها
 * کنار آن ناهم‌اندازه نشود.
 */
@Composable
fun DangerPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    Box(
        modifier = modifier
            .height(WorkshopSizes.PrimaryButtonHeight)
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.Surface)
            .border(
                1.dp,
                WorkshopColors.Danger.copy(alpha = 0.35f),
                RoundedCornerShape(50),
            )
            .alpha(if (enabled) 1f else 0.55f)
            .semantics { role = Role.Button }
            .pressClickable(enabled = enabled) { onClick() }
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = WorkshopColors.Danger,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(modifier = Modifier.width(7.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = WorkshopColors.Danger,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
