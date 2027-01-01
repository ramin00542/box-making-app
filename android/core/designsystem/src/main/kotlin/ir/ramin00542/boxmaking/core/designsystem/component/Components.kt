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
private val persianDateFormat: DateFormat by lazy {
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
private fun Modifier.pressClickable(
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

/**
 * کارت تخت ذغالی نمونه مرجع: شعاع بزرگ، بدون سایه و بدون خط تزئینی،
 * فقط جدایی ملایم از مشکی خالص پس‌زمینه. پدینگ داخلی سخاوتمند است
 * تا محتوا مثل نمونه از لبه کارت فاصله داشته باشد. با [glass] همان
 * کارت سطح شیشه‌ای برجسته می‌گیرد (هایلایت لبه بالا، مرز روشن و سایه
 * نرم) و اندازه و پدینگ و خوانایی متن دست نمی‌خورد؛ برای کارت‌های
 * برجسته مالی است، نه همه کارت‌های فهرست.
 */
@Composable
fun WorkshopCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    glass: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cardShape = RoundedCornerShape(WorkshopSizes.CardRadius)
    // قاب دور بخش حذف شد: کارت غیرقابل‌لمس (خلاصه و بخش صفحه) هیچ
    // پس‌زمینه و حاشیه و گوشه گردی ندارد و محتوا مستقیم روی
    // پس‌زمینه اصلی صفحه است؛ فقط کارت قابل‌لمس فهرست سطح و حاشیه
    // خودش را نگه می‌دارد تا معلوم باشد زده می‌شود.
    val framed = onClick != null
    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(cardShape)
                        .background(WorkshopColors.Surface)
                        .border(
                            1.dp,
                            WorkshopColors.Line,
                            cardShape,
                        )
                } else {
                    Modifier
                },
            )
            .then(
                if (onClick != null) {
                    Modifier.semantics { role = Role.Button }.pressClickable { onClick() }
                } else {
                    Modifier
                },
            ),
    ) {
        Column(
            modifier = Modifier.padding(
                if (framed) WorkshopSizes.CardPadding else 0.dp,
            ),
            content = content,
        )
    }
}

/** فیلد جستجوی پایه با TextFieldState (API جاری Compose)؛ مقدار بیرونی
 * همچنان منبع حقیقت است و هر دو جهت بدون حلقه همگام می‌مانند. */
@Composable
private fun SearchBasicTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onSearch: () -> Unit = {},
) {
    val textState = rememberTextFieldState(value)
    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    LaunchedEffect(value) {
        if (textState.text.toString() != value) {
            textState.setTextAndPlaceCursorAtEnd(value)
        }
    }
    LaunchedEffect(textState) {
        snapshotFlow { textState.text.toString() }.collect { text ->
            if (text != currentValue) currentOnValueChange(text)
        }
    }
    BasicTextField(
        state = textState,
        modifier = modifier.semantics { contentDescription = placeholder },
        lineLimits = TextFieldLineLimits.SingleLine,
        textStyle = fieldTextStyle().copy(color = WorkshopColors.Ink),
        cursorBrush = SolidColor(WorkshopColors.KraftDeep),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = { onSearch() },
    )
}

/** نوار جستجوی قرصی؛ متن با BasicTextField وسط‌چین عمودی است تا در
 * ارتفاع جمع‌وجور از بالا و پایین بریده نشود. */
@Composable
fun PillSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTag: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(WorkshopSizes.SearchHeight)
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.Surface)
            .border(
                1.dp,
                WorkshopColors.Line,
                RoundedCornerShape(50),
            )
            .padding(horizontal = 16.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = WorkshopColors.Muted,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = WorkshopColors.Muted,
                    style = fieldTextStyle(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            SearchBasicTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = placeholder,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (value.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .semantics { role = Role.Button }
                    .clickable { onValueChange("") },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "پاک‌کردن جستجو",
                    tint = WorkshopColors.Muted,
                )
            }
        }
    }
}

/** کد قرصی کوچک روی کارت ذغالی؛ سبز لیمویی روی سطح دوم، بدون حاشیه. */
@Composable
fun CodePill(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.Surface2)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = WorkshopColors.KraftDeep,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** چیپ وضعیت کوچک با نقطه رنگی؛ وضعیت فقط به رنگ وابسته نیست و برچسب دارد. */
@Composable
fun StatusChip(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .padding(horizontal = 11.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(contentColor),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** برچسب اندازه‌گیری کوچک روی سطح دوم کارت، بدون حاشیه خط‌چین. */
@Composable
fun MeasurePill(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.Surface2)
            .padding(horizontal = 13.dp, vertical = 5.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** آواتار دایره‌ای مشتری با حرف اول نام روی سبز لیمویی. */
@Composable
fun CustomerAvatar(name: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(WorkshopColors.AvatarGradient),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.trim().firstOrNull()?.toString() ?: "؟",
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = WorkshopColors.HeaderButtonText,
        )
    }
}

/** حالت خالی تخت ذغالی خیلی گرد، مثل کارت‌های نمونه و بدون تزئین. */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    actionTestTag: String? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = WorkshopSizes.EmptyStateHeight)
            .clip(RoundedCornerShape(WorkshopSizes.CardRadius))
            .background(WorkshopColors.Surface)
            .border(
                1.dp,
                WorkshopColors.Line.copy(alpha = 0.35f),
                RoundedCornerShape(WorkshopSizes.CardRadius),
            )
            .padding(horizontal = 24.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(WorkshopColors.Surface2),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(25.dp),
                    tint = WorkshopColors.KraftDeep,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = WorkshopColors.Ink,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Muted,
                textAlign = TextAlign.Center,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(16.dp))
                PrimaryPillButton(
                    text = actionLabel,
                    onClick = onAction,
                    icon = Icons.Filled.Add,
                    testTag = actionTestTag,
                    modifier = Modifier.width(190.dp),
                )
            }
        }
    }
}

/**
 * بخش فرم به زبان نمونه: کارت تخت ذغالی خیلی گرد و عنوان کوچک با
 * نقطه سبز کنارش، به جای قرص گرادیانی قبلی. فرم‌ها و دیالوگ‌ها از
 * همین مؤلفه‌ها یکدست می‌شوند.
 */
@Composable
fun FormSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    // بخش فرم قاب ندارد: نه پس‌زمینه، نه حاشیه، نه گوشه گرد دور
    // کل بخش؛ عنوان و فیلدها مستقیم روی پس‌زمینه اصلی صفحه‌اند و
    // فقط خود فیلدها سطح داخلی خودشان را دارند.
    Box(modifier = modifier.fillMaxWidth()) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(
                    start = WorkshopSpacing.FieldLabelStart,
                ),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(WorkshopColors.Kraft),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content,
            )
        }
    }
}

/** ورودی فرم با برچسب و خطای فارسی کنار همان فیلد. */
@Composable
fun WorkshopTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    helper: String? = null,
    placeholder: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1,
    enabled: Boolean = true,
    isError: Boolean = error != null,
    imeAction: ImeAction = if (singleLine) ImeAction.Next else ImeAction.Default,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    autoCorrectEnabled: Boolean = true,
) {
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
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = label }
                .then(
                    if (singleLine) {
                        Modifier.height(WorkshopSizes.FieldHeight)
                    } else {
                        Modifier.heightIn(min = WorkshopSizes.FieldHeight)
                    },
                ),
            placeholder = placeholder?.let {
                {
                    Text(
                        text = it,
                        style = fieldTextStyle(),
                        color = WorkshopColors.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
            enabled = enabled,
            isError = isError,
            // متن راهنما و خطا بیرون فیلد و زیر آن رندر می‌شود؛ اگر داخل
            // supportingText خود OutlinedTextField باشد، ارتفاع ثابت فیلد
            // شامل آن می‌شود و کادر ورودی فشرده و متن بریده می‌شود.
            textStyle = fieldTextStyle(),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction,
                capitalization = capitalization,
                autoCorrectEnabled = autoCorrectEnabled,
            ),
            singleLine = singleLine,
            minLines = minLines,
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                // فیلد نمونه روی کارت ذغالی یک پله روشن‌تر است و حاشیه
                // پررنگ ندارد؛ فوکوس با خط سبز مشخص می‌شود.
                focusedContainerColor = WorkshopColors.Surface2,
                unfocusedContainerColor = WorkshopColors.Surface2,
                errorContainerColor = WorkshopColors.Surface2,
                disabledContainerColor = WorkshopColors.Surface,
                focusedTextColor = WorkshopColors.Ink,
                unfocusedTextColor = WorkshopColors.Ink,
                errorTextColor = WorkshopColors.Ink,
                disabledTextColor = WorkshopColors.Muted,
                cursorColor = WorkshopColors.KraftDeep,
                errorCursorColor = WorkshopColors.Danger,
                focusedBorderColor = WorkshopColors.Kraft,
                unfocusedBorderColor = Color.Transparent,
                errorBorderColor = WorkshopColors.Danger,
                disabledBorderColor = WorkshopColors.Line,
            ),
        )
        // جای ثابت یک خط برای راهنما/خطا تا فرم با آمدن خطا نپرد و
        // فیلدهای کنار هم هم‌ارتفاع بمانند.
        // رزرو زیر فیلد فقط وقتی راهنما یا خطا هست؛ وگرنه فضای
        // خالی ثابت فرم را بی‌دلیل بلند نمی‌کند.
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
}

/**
 * سبک متن داخل فیلدها: بدون padding اضافه فونت و با برش متقارن ارتفاع خط
 * تا متن تایپ‌شده و placeholder وزیرمتن در ارتفاع ثابت فیلد از بالا و
 * پایین بریده نشوند و وسط‌چین عمودی دیده شوند.
 */
@Composable
private fun fieldTextStyle(): TextStyle =
    MaterialTheme.typography.bodyLarge.copy(
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        lineHeightStyle = LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Center,
            trim = LineHeightStyle.Trim.Both,
        ),
    )


/** دسته کشیدن یکدست همه برگه‌های انتخاب؛ روی سطح مات برگه خوانا است. */
@Composable
fun WorkshopSheetDragHandle() {
    Box(
        modifier = Modifier
            .padding(top = 12.dp, bottom = 4.dp)
            .size(width = 44.dp, height = 5.dp)
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.Muted.copy(alpha = 0.55f)),
    )
}

/**
 * انتخاب از فهرست با برگه پایینی گرد و نرم هم‌سبک برنامه؛ منوی پیش‌فرض
 * متریال دیگر استفاده نمی‌شود. گزینه انتخاب‌شده نشان و تیک دارد و برگه
 * با انیمیشن خود BottomSheet باز و بسته می‌شود.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkshopDropdown(
    label: String,
    selectedText: String,
    options: List<String>,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    helper: String? = null,
    selectedIndex: Int? = null,
) {
    var sheetOpen by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val chevronRotation by animateFloatAsState(
        targetValue = if (sheetOpen) 180f else 0f,
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "dropdownChevron",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            error != null -> WorkshopColors.Danger
            sheetOpen -> WorkshopColors.Kraft
            else -> Color.Transparent
        },
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "dropdownBorder",
    )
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
                .border(1.dp, borderColor, RoundedCornerShape(20.dp))
                .semantics {
                    role = Role.Button
                    contentDescription = "$label: $selectedText"
                }
                .pressClickable {
                    focusManager.clearFocus()
                    sheetOpen = true
                }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = selectedText,
                style = MaterialTheme.typography.bodyLarge,
                color = WorkshopColors.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = "انتخاب $label",
                tint = WorkshopColors.Muted,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(chevronRotation),
            )
        }
        // رزرو زیر فیلد فقط وقتی راهنما یا خطا هست؛ وگرنه فضای
        // خالی ثابت فرم را بی‌دلیل بلند نمی‌کند.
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
        // ظرف برگه کاملاً مات است تا محتوای صفحه پشت آن دیده نشود و
        // عنوان و گزینه‌ها با صفحه پشت قاطی نشوند؛ شیشه ملایم روی
        // کارت‌ها می‌ماند، نه روی ظرف برگه انتخاب.
        val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ModalBottomSheet(
            onDismissRequest = { sheetOpen = false },
            sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
            shape = sheetShape,
            containerColor = WorkshopColors.SheetSurface,
            scrimColor = Color.Black.copy(alpha = 0.62f),
            dragHandle = { WorkshopSheetDragHandle() },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(modifier = Modifier.height(14.dp))
                LazyColumn(
                    modifier = Modifier.heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    itemsIndexed(options, key = { index, option -> "$index-$option" }) { index, option ->
                        val selected = if (selectedIndex != null) {
                            index == selectedIndex
                        } else {
                            option == selectedText
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (selected) {
                                        WorkshopColors.KraftSoft
                                    } else {
                                        WorkshopColors.Surface2
                                    },
                                )
                                .semantics {
                                    role = Role.Button
                                    this.selected = selected
                                }
                                .pressClickable {
                                    onSelectIndex(index)
                                    sheetOpen = false
                                }
                                .padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (selected) {
                                    FontWeight.ExtraBold
                                } else {
                                    FontWeight.Medium
                                },
                                color = WorkshopColors.Ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(WorkshopColors.KraftGradient),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "انتخاب‌شده",
                                        tint = WorkshopColors.OnKraft,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** ردیف جزئیات جدولی نمونه؛ برچسب کم‌رنگ و مقدار پررنگ با خط مویی. */
@Composable
fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    // خط جداکننده بالای ردیف است تا زیر ردیف آخر گروه خط نماند؛
    // ردیف اول هر گروه آن را خاموش می‌کند.
    showDivider: Boolean = true,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (showDivider) DashedDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                // برچسب وزن می‌گیرد تا مبلغ فشرده و بریده نشود.
                modifier = Modifier.weight(1f, fill = false),
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** ردیف جزئیات با مقدار کامپوزبل، برای مبلغ غلتان کنار برچسب. */
@Composable
fun DetailRow(
    label: String,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
    value: @Composable () -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (showDivider) DashedDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Spacer(modifier = Modifier.width(16.dp))
            value()
        }
    }
}

/**
 * خط جداکننده مویی و ساده جدول‌های نمونه. نام تاریخی آن مانده تا
 * فراخوانی‌های موجود نشکنند، ولی دیگر خط‌چین نیست.
 */
@Composable
fun DashedDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(WorkshopColors.Line.copy(alpha = 0.55f)),
    )
}

/**
 * چیپ خلاصه بالای فهرست‌ها؛ نسخه تأکیدی آن قرص سبز نمونه با متن
 * مشکی است و نسخه عادی ذغالی تخت، هر دو بدون حاشیه پررنگ.
 */
@Composable
fun SummaryChip(
    text: String,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (emphasized) WorkshopColors.Kraft else WorkshopColors.Surface,
            )
            .then(
                if (emphasized) {
                    Modifier
                } else {
                    // حاشیه کامل بدون آلفا تا روی سفید تم روشن دیده شود.
                    Modifier.border(1.dp, WorkshopColors.Line, RoundedCornerShape(50))
                },
            )
            .padding(horizontal = 16.dp, vertical = 9.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (emphasized) WorkshopColors.OnKraft else WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** عنوان کوچک بخش داخل صفحه، مثل عنوان‌های مینیمال نمونه. */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = WorkshopColors.Ink,
        fontWeight = FontWeight.ExtraBold,
        modifier = modifier,
    )
}

/**
 * برگه تأیید طرح کاربر: برگه پایین تیره و گرد، عنوان و متن راست‌چین و
 * دو دکمه کپسولی هم‌عرض پایین. در حذف، «نه، نگه دار» لیمویی و «حذف کن»
 * قرمز تیره است؛ در تأیید خنثی دکمه تأیید لیمویی و بستن ذغالی می‌شود.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissText: String = "نه، نگه دار",
    /** اقدام تأییدی حذف قرمز تیره است؛ تأیید خنثی لیمویی می‌شود. */
    confirmIsDanger: Boolean = true,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = WorkshopColors.SheetSurface,
        contentColor = WorkshopColors.Ink,
        scrimColor = Color.Black.copy(alpha = 0.62f),
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 24.dp, bottom = 28.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Muted,
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (confirmIsDanger) {
                    PrimaryPillButton(
                        text = dismissText,
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(WorkshopSizes.PrimaryButtonHeight)
                            .clip(RoundedCornerShape(50))
                            .background(WorkshopColors.DangerSoft)
                            .semantics { role = Role.Button }
                            .pressClickable { onConfirm() }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = confirmText,
                            style = MaterialTheme.typography.labelLarge,
                            color = WorkshopColors.Danger,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                } else {
                    PrimaryPillButton(
                        text = confirmText,
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                    )
                    GhostPillButton(
                        text = dismissText,
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(WorkshopSizes.PrimaryButtonHeight),
                    )
                }
            }
        }
    }
}

/** درون‌یابی خطی ساده برای رسم مورف آیکون‌ها. */
private fun morphLerp(from: Float, to: Float, progress: Float): Float =
    from + (to - from) * progress

/**
 * مورف دستی ذره‌بین به ضربدر بستن، با رسم برداری و پیشرفت انیمیشن
 * بازشدن جستجو: حلقه ذره‌بین کوچک و محو می‌شود، دسته‌اش به یک قطر
 * ضربدر تبدیل می‌شود و قطر دوم از مرکز رشد می‌کند. بدون کتابخانه تازه
 * و فقط با رسم روی Canvas، پس لگ ندارد. پیشرفت صفر ذره‌بین و یک
 * ضربدر کامل است و منحنی حرکت همان Carbon بخش‌هاست.
 */
@Composable
private fun MorphSearchCloseIcon(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(24.dp)) {
        val p = progress.coerceIn(0f, 1f)
        val scale = size.width / 24f
        fun point(x: Float, y: Float) = Offset(x * scale, y * scale)
        val stroke = 2.3.dp.toPx()
        if (p < 1f) {
            drawCircle(
                color = color.copy(alpha = 1f - p),
                radius = 7f * (1f - 0.45f * p) * scale,
                center = point(
                    morphLerp(10.5f, 12f, p),
                    morphLerp(10.5f, 12f, p),
                ),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        // دسته ذره‌بین به قطر اول ضربدر تبدیل می‌شود.
        drawLine(
            color = color,
            start = point(morphLerp(15.8f, 6.5f, p), morphLerp(15.8f, 6.5f, p)),
            end = point(morphLerp(20.5f, 17.5f, p), morphLerp(20.5f, 17.5f, p)),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        if (p > 0f) {
            drawLine(
                color = color.copy(alpha = p),
                start = point(morphLerp(12f, 6.5f, p), morphLerp(12f, 17.5f, p)),
                end = point(morphLerp(12f, 17.5f, p), morphLerp(12f, 6.5f, p)),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
    }
}

/**
 * مورف دستی آیکون ذخیره به تیک موفقیت: پیکان رو به پایین و سینی ذخیره
 * محو می‌شوند و سر پیکان به تیک تبدیل می‌شود. پیشرفت صفر ذخیره و یک
 * تیک کامل است؛ رسم برداری روی Canvas و بدون کتابخانه تازه.
 */
@Composable
private fun MorphSaveCheckIcon(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(22.dp)) {
        val p = progress.coerceIn(0f, 1f)
        val scale = size.width / 24f
        fun point(x: Float, y: Float) = Offset(x * scale, y * scale)
        val stroke = 2.3.dp.toPx()
        if (p < 1f) {
            val fading = color.copy(alpha = 1f - p)
            // سینی ذخیره و بدنه پیکان.
            drawLine(fading, point(5f, 19f), point(19f, 19f), stroke, StrokeCap.Round)
            drawLine(fading, point(5f, 16.5f), point(5f, 19f), stroke, StrokeCap.Round)
            drawLine(fading, point(19f, 16.5f), point(19f, 19f), stroke, StrokeCap.Round)
            drawLine(fading, point(12f, 4.5f), point(12f, 14.5f), stroke, StrokeCap.Round)
        }
        // سر پیکان به تیک تبدیل می‌شود.
        val middle = point(morphLerp(12f, 10f, p), morphLerp(14.5f, 18f, p))
        drawLine(
            color = color,
            start = point(morphLerp(7.5f, 5f, p), morphLerp(10f, 13f, p)),
            end = middle,
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = middle,
            end = point(morphLerp(16.5f, 19f, p), morphLerp(10f, 6f, p)),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

/**
 * جستجوی بسته‌شونده با حالت کنترل‌شده از اسکلت فهرست: وقتی استفاده
 * نمی‌شود فقط دکمه ذره‌بین است و با زدن رویش با منحنی Carbon تا عرض
 * کامل باز می‌شود و فوکوس می‌گیرد. ذره‌بین حین بازشدن نرم به ضربدر
 * بستن مورف می‌شود و همان دکمه بستن است: وقتی متن دارد اول متن را
 * پاک می‌کند و وقتی متن خالی است جستجو را می‌بندد تا کاربر گیر نکند.
 * سطحش شیشه‌ای تقریباً مات است تا عنوان سربرگ از پشت آن خوانده نشود. متن
 * راهنما و تایپ‌شده وسط‌چین عمودی است و بریده نمی‌شود.
 */
@Composable
fun CollapsibleSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null,
) {
    var focusWanted by remember { mutableStateOf(false) }
    // فیلد هنگام ساخته‌شدن اول رویداد «فوکوس ندارد» می‌گیرد؛ اگر همان‌جا
    // بسته شود، جستجو اصلاً باز نمی‌شود. فقط بعد از گرفتن فوکوس و از
    // دست دادنش، آن هم با متن خالی، بسته می‌شود.
    var wasFocused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    fun closeSearch() {
        // جستجوی فقط‌فاصله فیلتر نیست؛ مثل خالی بسته می‌شود و فاصله‌اش
        // هم پاک می‌شود تا برگشت و بستن در آن گیر نکنند.
        if (value.isNotBlank()) return
        if (value.isNotEmpty()) onValueChange("")
        wasFocused = false
        focusWanted = false
        focusManager.clearFocus()
        onExpandedChange(false)
    }

    LaunchedEffect(expanded, focusWanted) {
        if (expanded && focusWanted) {
            focusRequester.requestFocus()
            focusWanted = false
        }
        if (!expanded) {
            wasFocused = false
            focusWanted = false
        }
    }

    // پیشرفت مورف ذره‌بین به ضربدر، هم‌گام با بازشدن عرض کادر.
    val morphProgress by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "searchIconMorph",
    )

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val targetWidth = if (expanded) maxWidth else WorkshopSizes.SearchHeight
        val animatedWidth by animateDpAsState(
            targetValue = targetWidth,
            animationSpec = WorkshopMotion.sectionSpec(),
            label = "searchExpand",
        )
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(animatedWidth)
                .height(WorkshopSizes.SearchHeight)
                // تخت و مات مثل عکس مرجع؛ بدون برق کروم و عنوان از
                // پشت آن خوانده نمی‌شود.
                .clip(RoundedCornerShape(50))
                .background(WorkshopColors.Surface2)
                .border(1.dp, WorkshopColors.Line, RoundedCornerShape(50))
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
                .then(
                    if (!expanded) {
                        Modifier
                            .semantics {
                                role = Role.Button
                                contentDescription = "جستجو"
                            }
                            .clickable {
                                focusWanted = true
                                onExpandedChange(true)
                            }
                    } else {
                        Modifier
                    },
                )
                // پدینگ ثابت و کم تا آیکون بسته در دایره فشرده نشود و
                // هنگام بازشدن چیدمان نپرد؛ هدف لمسی دکمه ۴۸ است.
                .padding(horizontal = 1.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .then(
                        if (expanded) {
                            Modifier
                                .semantics {
                                    role = Role.Button
                                    contentDescription = if (value.isNotBlank()) {
                                        "پاک‌کردن جستجو"
                                    } else {
                                        "بستن جستجو"
                                    }
                                }
                                .clickable {
                                    if (value.isNotBlank()) {
                                        onValueChange("")
                                    } else {
                                        closeSearch()
                                    }
                                }
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                MorphSearchCloseIcon(
                    progress = morphProgress,
                    color = if (expanded) {
                        WorkshopColors.Muted
                    } else {
                        WorkshopColors.Ink
                    },
                )
            }
            if (expanded) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = WorkshopColors.Muted,
                            style = fieldTextStyle(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    SearchBasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        placeholder = placeholder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .onFocusChanged { state ->
                                if (state.isFocused) {
                                    wasFocused = true
                                } else if (wasFocused && value.isBlank()) {
                                    closeSearch()
                                }
                            },
                        onSearch = {
                            if (value.isBlank()) {
                                closeSearch()
                            } else {
                                // با متن، جستجو باز می‌ماند تا فیلتر فعال
                                // پنهان نشود؛ فقط صفحه‌کلید کنار می‌رود.
                                focusManager.clearFocus()
                            }
                        },
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
            }
        }
    }
}

/**
 * دکمه افزودن شناور پایین صفحه: فقط علامت +، بدون نوشته؛ دایره سبز لیمویی
 * بالای ناوبری پایین. توضیح دسترس‌پذیری نام کامل اقدام را دارد.
 */
@Composable
fun FloatingAddButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null,
) {
    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .size(52.dp)
            .clip(CircleShape)
            .background(WorkshopColors.KraftGradient)
            .semantics {
                role = Role.Button
                this.contentDescription = contentDescription
            }
            .pressClickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = null,
            tint = WorkshopColors.OnKraft,
            modifier = Modifier.size(28.dp),
        )
    }
}

/**
 * کشیدن از هر جای صفحه به راست برای برگشت در جزئیات و فرم‌ها؛ کشش
 * افقی غالب صفحه را همراهش می‌کشد و از آستانه که رد شود برگشت
 * اجرا می‌شود و اگر کامل کشیده نشود صفحه با فنر سر جایش برمی‌گردد.
 * اسکرول عمودی و کشیدن عمودی ردیف‌های فاکتور دست نمی‌خورند، چون این
 * ژست فقط افقی است و حرکت عمودی اسکرول می‌ماند. برگشت از راه مسیر سیستم
 * می‌رود تا هشدار تغییرات ذخیره‌نشده فرم حفظ شود.
 */
@Composable
fun SwipeBackContainer(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val currentOnBack by rememberUpdatedState(onBack)
    // جای شروع انگشت آستانه برگشت را تعیین می‌کند: لبه چپ کشش کوتاه
    // و وسط صفحه کشش بلند می‌خواهد تا چیپ افقی و اسلایدر مبلغ با
    // برگشت قاطی نشوند (SwipeBackPolicy).
    val dragStartXPx = remember { mutableStateOf(0f) }
    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                // detectHorizontalDragGestures فقط وقتی حرکت افقی از
                // آستانه لمس رد شود ژست را می‌گیرد؛ حرکت عمودی اسکرول
                // صفحه و کشیدن عمودی ردیف‌ها سر جایشان می‌مانند.
                detectHorizontalDragGestures(
                    onDragStart = { start -> dragStartXPx.value = start.x },
                    onHorizontalDrag = { change, dragAmount ->
                        // کنترلی که خودش کشش را مصرف کرده (اسلایدر یا
                        // ردیف افقی) برگشت را هم فعال نمی‌کند.
                        if (!change.isConsumed &&
                            (dragAmount > 0f || offset.value > 0f)
                        ) {
                            change.consume()
                            scope.launch {
                                offset.snapTo(
                                    (offset.value + dragAmount).coerceAtLeast(0f),
                                )
                            }
                        }
                    },
                    onDragEnd = {
                        // PointerInputScope خودش Density است.
                        val offsetDp = offset.value.toDp().value
                        val startXDp = dragStartXPx.value.toDp().value
                        if (swipeBackShouldTrigger(offsetDp, startXDp)) {
                            currentOnBack()
                        }
                        scope.launch {
                            offset.animateTo(0f, WorkshopMotion.selectorSpring())
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            offset.animateTo(0f, WorkshopMotion.selectorSpring())
                        }
                    },
                )
            }
            .graphicsLayer { translationX = offset.value },
    ) {
        content()
    }
}

/**
 * اسکلت مشترک صفحه‌های فهرست هر سه بخش: سربرگ فشرده بدون کادر، جستجوی
 * بسته‌شونده و بخش اضافه زیر آن. دکمه اقدام نوشته‌دار سربرگ حذف شده؛
 * وقتی داده هست دکمه + شناور پایین صفحه می‌آید و وقتی داده نیست دکمه
 * افزودن وسط حالت خالی است (خود صفحه‌ها آن را در EmptyState می‌گذارند).
 *
 * حالت باز جستجو همین‌جا نگه داشته می‌شود تا با عنوان سربرگ هماهنگ
 * حرکت کند: بازشدن جستجو عنوان و زیرعنوان را با منحنی Carbon به چپ
 * می‌راند و محو می‌کند و کادر مات جستجو جایشان را می‌گیرد؛ بسته‌شدن،
 * عنوان را از چپ و از پشت کادر جستجو به جلو برمی‌گرداند. جستجوی خالی
 * با لمس بیرون، دکمه جستجوی صفحه‌کلید، برگشت و رفتن به تب دیگر بسته
 * می‌شود و هر تب هنگام ورود با جستجوی بسته شروع می‌شود، مگر اینکه
 * خودش متن جستجو داشته باشد.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkshopListScaffold(
    title: String,
    subtitle: String,
    actionLabel: String,
    actionIcon: ImageVector,
    onAction: () -> Unit,
    searchValue: String,
    onSearchValueChange: (String) -> Unit,
    searchPlaceholder: String,
    modifier: Modifier = Modifier,
    isActiveTab: Boolean = true,
    hasData: Boolean = false,
    actionTestTag: String? = null,
    searchTestTag: String? = null,
    // پروفایل سمت راست سربرگ (در راست‌چین CenterStart) و جستجو سمت
    // چپ می‌ماند؛ تنظیمات داخل پروفایل است و تب جدا ندارد.
    onOpenProfile: (() -> Unit)? = null,
    // وضعیت جمع‌شدن سربرگ و چیپ و فیلتر با اسکرول؛ صفحه می‌تواند
    // نمونه خودش را بدهد تا بالای فهرست را هم به آن وصل کند.
    scrollChromeState: ScrollChromeState? = null,
    extra: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    // حالت باز جستجو ماندگار است تا مرگ پروسه آن را بی‌صدا نبندد؛
    // متن جستجو خودش در ViewModel با SavedStateHandle نگه داشته می‌شود.
    var searchExpanded by rememberSaveable {
        mutableStateOf(searchValue.isNotBlank())
    }
    var wasActiveTab by rememberSaveable { mutableStateOf(isActiveTab) }
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val ownChromeState = rememberScrollChromeState()
    val chromeState = scrollChromeState ?: ownChromeState

    fun closeSearchIfEmpty() {
        // فقط‌فاصله هم خالی است و هنگام بستن پاک می‌شود.
        if (searchValue.isBlank()) {
            if (searchValue.isNotEmpty()) onSearchValueChange("")
            focusManager.clearFocus()
            searchExpanded = false
        }
    }

    // متن جستجو یعنی فیلتر فعال؛ کادرش باید باز دیده شود تا پنهان نماند.
    LaunchedEffect(searchValue) {
        if (searchValue.isNotBlank()) searchExpanded = true
    }

    // حالت باز جستجو بین تب‌ها نمی‌ماند: تب خالی هنگام خروج و ورود
    // بسته است؛ فقط تبی که خودش متن دارد با کادر باز دیده می‌شود.
    // برگشت از مرگ پروسه روی همان تب فعال استثناست و حالت باز
    // برگردانده‌شده را نمی‌بندد.
    LaunchedEffect(isActiveTab) {
        // ورود به تب با سربرگ دیده‌شده شروع می‌شود.
        if (isActiveTab) chromeState.show()
        if (!isActiveTab) {
            focusManager.clearFocus()
            if (searchValue.isBlank()) searchExpanded = false
        } else if (!wasActiveTab) {
            searchExpanded = searchValue.isNotBlank()
        }
        wasActiveTab = isActiveTab
    }

    // برگشت با جستجوی باز و خالی اول جستجو را می‌بندد. وقتی صفحه‌کلید
    // باز است برگشت را خود صفحه‌کلید می‌گیرد و فقط خودش بسته می‌شود؛
    // آن بسته‌شدن هم اینجا دیده و به بسته‌شدن جستجو تبدیل می‌شود.
    BackHandler(enabled = isActiveTab && searchExpanded && searchValue.isBlank()) {
        closeSearchIfEmpty()
    }
    val imeVisible = WindowInsets.isImeVisible
    var imeWasVisible by remember { mutableStateOf(false) }
    LaunchedEffect(imeVisible, searchExpanded, searchValue) {
        when {
            !searchExpanded -> imeWasVisible = false
            imeVisible -> imeWasVisible = true
            imeWasVisible -> {
                imeWasVisible = false
                if (searchValue.isBlank()) {
                    closeSearchIfEmpty()
                } else {
                    focusManager.clearFocus()
                }
            }
        }
    }

    // پیشرفت بازشدن جستجو؛ عنوان با همین پیشرفت به چپ می‌رود و محو
    // می‌شود و عرض کادر جستجو هم با همان مشخصات حرکت می‌کند.
    val searchProgress by animateFloatAsState(
        targetValue = if (searchExpanded) 1f else 0f,
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "searchHeaderProgress",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .scrollChrome(chromeState)
            // لمس بیرون جستجو فقط مشاهده می‌شود و مصرف نمی‌شود تا کلیک
            // کارت‌ها و فیلترها و اسکرول دست نخورند؛ جستجوی خالی با آن
            // بسته می‌شود و با متن فقط فوکوس و صفحه‌کلید کنار می‌روند.
            .pointerInput(searchExpanded, searchValue.isBlank(), isActiveTab) {
                if (!searchExpanded || !isActiveTab) return@pointerInput
                // کادر باز جستجو داخل قرص سربرگ است؛ لمس هر جای دیگر،
                // از جمله روی خود قرص سربرگ بیرون کادر، جستجوی خالی را
                // می‌بندد و با متن فقط فوکوس را کنار می‌زند.
                val searchLeftPx = with(density) {
                    (WorkshopSizes.ScreenPadding + 4.dp).toPx()
                }
                val searchTopPx = with(density) {
                    (WorkshopSizes.HeaderVerticalPadding +
                        (WorkshopSizes.HeaderHeight -
                            WorkshopSizes.SearchHeight) / 2).toPx()
                }
                val searchBottomPx = searchTopPx +
                    with(density) { WorkshopSizes.SearchHeight.toPx() }
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val down = event.changes.firstOrNull { it.changedToDown() }
                            ?: continue
                        val insideSearch =
                            down.position.x >= searchLeftPx &&
                                down.position.x <= size.width - searchLeftPx &&
                                down.position.y >= searchTopPx &&
                                down.position.y <= searchBottomPx
                        if (!insideSearch) {
                            if (searchValue.isBlank()) {
                                closeSearchIfEmpty()
                            } else {
                                focusManager.clearFocus()
                            }
                        }
                    }
                }
            },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
          CollapsibleChrome(
            visible = chromeState.visible || searchExpanded ||
                searchValue.isNotBlank(),
          ) {
            Column {
            // عنوان و زیرعنوان و دایره جستجو در یک قرص شیشه‌ای ملایم
            // در یک ردیف‌اند تا سربرگ بلند نشود و فهرست بالاتر بیاید.
            // ارتفاع و رفتار جستجو همان قبلی است: با بازشدن جستجو عنوان
            // به چپ و بیرون قرص می‌رود و محو می‌شود و کادر شیشه‌ای
            // تقریباً مات جستجو روی آن تا عرض کامل باز می‌شود؛ هیچ متنی
            // از پشت آن خوانده نمی‌شود. برش عنوان را خود شکل قرص انجام
            // می‌دهد تا سایه نرم آن بریده نشود.
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    // ارتفاع ثابت سربرگ: با رفتن عنوان هنگام بازشدن
                    // جستجو، ردیف به ارتفاع کادر جستجو (۵۰) نمی‌افتد و
                    // صفحه ۶dp نمی‌پرد.
                    .heightIn(
                        min = WorkshopSizes.HeaderHeight +
                            WorkshopSizes.HeaderVerticalPadding * 2,
                    )
                    .padding(
                        horizontal = WorkshopSizes.ScreenPadding,
                        vertical = WorkshopSizes.HeaderVerticalPadding,
                    )
                    // سربرگ تخت روی پس‌زمینه، بدون قرص کروم.
                    .padding(horizontal = 0.dp),
            ) {
                val headerTravelPx = with(density) { (maxWidth * 0.9f).toPx() }
                if (!searchExpanded || searchProgress < 0.99f) {
                    CurvedHeader(
                        title = title,
                        subtitle = subtitle,
                        modifier = Modifier
                            .graphicsLayer {
                                translationX = -searchProgress * headerTravelPx
                                alpha = 1f - searchProgress
                            },
                    )
                }
                if (onOpenProfile != null && searchProgress < 0.99f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(48.dp)
                            .graphicsLayer { alpha = 1f - searchProgress }
                            .clip(CircleShape)
                            .semantics {
                                role = Role.Button
                                contentDescription = "پروفایل و تنظیمات"
                            }
                            .clickable(enabled = !searchExpanded) {
                                onOpenProfile()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(WorkshopColors.Surface2),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = WorkshopColors.KraftDeep,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
                CollapsibleSearchField(
                    value = searchValue,
                    onValueChange = onSearchValueChange,
                    placeholder = searchPlaceholder,
                    expanded = searchExpanded,
                    onExpandedChange = { expanded ->
                        if (expanded) {
                            searchExpanded = true
                        } else {
                            closeSearchIfEmpty()
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .zIndex(1f),
                    testTag = searchTestTag,
                )
            }
            if (extra != null) {
                Spacer(modifier = Modifier.height(WorkshopSizes.SectionGap))
                Column(
                    modifier = Modifier.padding(
                        horizontal = WorkshopSizes.ScreenPadding,
                    ),
                    content = extra,
                )
            }
            }
          }
            Spacer(modifier = Modifier.height(WorkshopSizes.SectionGap))
            content()
        }
        if (hasData) {
            FloatingAddButton(
                contentDescription = actionLabel,
                onClick = onAction,
                testTag = actionTestTag,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = WorkshopSizes.ScreenPadding,
                        // بالای منوی شناور پایین تب‌ها، نه روی آن؛
                        // محتوا پشت منو می‌رود و پدینگ اسکرول فهرست
                        // آخرین کارت را بالای هر دو نگه می‌دارد.
                        bottom = WorkshopSizes.BottomNavHeight +
                            WorkshopSizes.BottomNavBottomPadding + 10.dp,
                    ),
            )
        }
    }
}

/** یک گزینه ناوبری پایین شناور. */
data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
)

/**
 * ناوبری پایین شناور شیشه‌ای: در تم تیره قرص شیشه‌ای ذغالی روی مشکی
 * خالص و در تم روشن قرص شیشه‌ای سفید با مرز خاکستری روشن و سایه نرم؛
 * آیکون خطی و برچسب کوچک خوانا و تب فعال سبز با قرص نرم سبز و نقطه
 * زیر آن است. رنگ آیکون و برچسب و قرص تب فعال با موقعیت پیوسته
 * pager تدریجی عوض می‌شود تا حین کشیدن انگشت با صفحه هم‌گام باشد.
 * در راست‌چین اولین گزینه سمت راست است.
 */
@Composable
fun FloatingBottomNav(
    items: List<BottomNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    // موقعیت پیوسته pager تب‌ها (مثلاً ۱٫۴ یعنی بین تب دوم و سوم)؛
    // رنگ تب فعال مستقیم و بدون انیمیشن جدا از همین موقعیت می‌آید تا
    // حین کشیدن انگشت و حین انیمیشن کلیک دقیقاً با صفحه هم‌گام باشد.
    pagerPosition: Float = selectedIndex.toFloat(),
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(WorkshopSizes.BottomNavHeight)
            .workshopGlass(RoundedCornerShape(30.dp), prominent = true),
        shape = RoundedCornerShape(30.dp),
        // سطح شیشه‌ای مودیفایر دیده می‌شود؛ رنگ خود Surface شفاف است.
        color = Color.Transparent,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                // نزدیکی این تب به موقعیت پیوسته pager: سبز شدن آیکون
                // و برچسب و نقطه زیر آن تدریجی و هم‌گام با صفحه است.
                val closeness =
                    (1f - kotlin.math.abs(pagerPosition - index)).coerceIn(0f, 1f)
                // تب فعال مربع گرد لیمویی پر با متن مشکی مثل عکس
                // مرجع؛ گذار رنگ با موقعیت pager تدریجی است.
                val contentColor = androidx.compose.ui.graphics.lerp(
                    WorkshopColors.Muted,
                    WorkshopColors.OnKraft,
                    closeness,
                )
                Box(
                    modifier = Modifier
                        // تب فعال مثل طرح کاربر پهن‌تر است و آیکون و
                        // برچسبش کنار هم در قرص لیمویی می‌نشینند.
                        .weight(1f + 0.85f * closeness)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            WorkshopColors.Kraft.copy(alpha = closeness),
                        )
                        .semantics {
                            role = Role.Tab
                            this.selected = selected
                        }
                        .pressClickable { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = item.label,
                                fontSize = 13.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = contentColor,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.label,
                                fontSize = 10.sp,
                                lineHeight = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = contentColor,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** حالت دکمه ذخیره فرم‌ها. */
enum class SaveButtonState { IDLE, SAVING, SUCCESS }

/**
 * دکمه ذخیره فرم‌ها با ریزتعامل سه‌حالته: آماده، در حال ذخیره با
 * چرخانک و موفقیت کوتاه با تیک فنری. در حالت ذخیره و موفقیت کلیک
 * بسته است تا دوبار کلیک رکورد تکراری نسازد. ارتفاع فقط حداقل است
 * تا متن بلند، مثل ذخیره خرج با مبلغ، با فونت بزرگ دوخطی شود و
 * بریده نشود.
 */
@Composable
fun SavePillButton(
    text: String,
    state: SaveButtonState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val busy = state != SaveButtonState.IDLE
    // پیشرفت مورف آیکون ذخیره به تیک موفقیت با منحنی Carbon.
    val morphProgress by animateFloatAsState(
        targetValue = if (state == SaveButtonState.SUCCESS) 1f else 0f,
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "saveIconMorph",
    )
    Box(
        modifier = modifier
            .heightIn(min = WorkshopSizes.PrimaryButtonHeight)
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.KraftGradient)
            .alpha(if (enabled || busy) 1f else 0.55f)
            .semantics { role = Role.Button }
            .pressClickable(enabled = enabled && !busy) { onClick() }
            .padding(horizontal = 22.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = state,
            transitionSpec = {
                (fadeIn(WorkshopMotion.sectionSpec()) +
                    scaleIn(WorkshopMotion.pressSpring(), initialScale = 0.85f))
                    .togetherWith(fadeOut(WorkshopMotion.sectionSpec()))
            },
            label = "saveButtonState",
        ) { current ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                when (current) {
                    SaveButtonState.SAVING -> CircularProgressIndicator(
                        color = WorkshopColors.OnKraft,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp),
                    )
                    // آماده و موفقیت یک آیکون‌اند که نرم مورف می‌شود؛
                    // توضیح دسترس‌پذیری از متن دکمه می‌آید.
                    else -> MorphSaveCheckIcon(
                        progress = morphProgress,
                        color = WorkshopColors.OnKraft,
                    )
                }
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = when (current) {
                        SaveButtonState.IDLE -> text
                        SaveButtonState.SAVING -> "در حال ذخیره…"
                        SaveButtonState.SUCCESS -> "ذخیره شد"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = WorkshopColors.OnKraft,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/**
 * انتخاب‌گر لغزان تنظیمات، مثل انتخاب تومان/ریال و تم در تست تعاملی:
 * نشان سبز با فنر تنظیم‌شده بین گزینه‌ها می‌لغزد و متن گزینه انتخاب‌شده
 * تدریجی عوض می‌شود. در راست‌چین گزینه اول سمت راست است، پس جای نشان
 * فیزیکی از لبه چپ حساب می‌شود تا آینه‌شدن خودکار آن را برعکس نکند.
 */
@Composable
fun WorkshopSegmentedSelector(
    label: String,
    options: List<String>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
    helper: String? = null,
    enabled: Boolean = true,
) {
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
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clip(RoundedCornerShape(50))
                .background(WorkshopColors.Surface2)
                .alpha(if (enabled) 1f else 0.55f)
                .padding(5.dp),
        ) {
            val gap = 4.dp
            val itemWidth = (maxWidth - gap * (options.size - 1)) / options.size
            val physicalIndex = (options.size - 1) - selectedIndex
            val indicatorOffset by animateDpAsState(
                targetValue = (itemWidth + gap) * physicalIndex,
                animationSpec = WorkshopMotion.selectorSpring(),
                label = "segmentedIndicator",
            )
            Box(
                modifier = Modifier
                    .align(AbsoluteAlignment.TopLeft)
                    .absoluteOffset(x = indicatorOffset)
                    .width(itemWidth)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(50))
                    .background(WorkshopColors.KraftGradient),
            )
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                options.forEachIndexed { index, option ->
                    val selected = index == selectedIndex
                    val textColor by animateColorAsState(
                        targetValue = if (selected) {
                            WorkshopColors.OnKraft
                        } else {
                            WorkshopColors.Muted
                        },
                        animationSpec = WorkshopMotion.sectionSpec(),
                        label = "segmentedText-$index",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(50))
                            .semantics {
                                role = Role.Tab
                                this.selected = selected
                                contentDescription = "$label: $option"
                            }
                            .pressClickable(enabled = enabled) {
                            onSelectIndex(index)
                        },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = option,
                            // گزینه بلند (مثل کارت‌به‌کارت یا حواله)
                            // با فونت کوچک‌تر کامل جا می‌شود و بریده
                            // نمی‌شود.
                            style = if (option.length > 12) {
                                MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 11.sp,
                                )
                            } else {
                                MaterialTheme.typography.labelLarge
                            },
                            color = textColor,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        if (helper != null) {
            Text(
                text = helper,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
                modifier = Modifier.padding(
                    start = WorkshopSpacing.FieldLabelStart,
                    top = 4.dp,
                ),
            )
        }
    }
}

/** چیپ مانده با رقم‌های غلتان؛ نسخه تأکیدی قرص سبز نمونه است. */
@Composable
fun SummaryMoneyChip(
    label: String,
    amountToman: Long,
    unit: CurrencyUnit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    // نمایش فشرده میلیون/میلیارد برای چیپ خلاصه؛ مبلغ دقیق در
    // جزئیات و توضیح دسترس‌پذیری می‌ماند.
    compact: Boolean = false,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (emphasized) WorkshopColors.Kraft else WorkshopColors.Surface,
            )
            .then(
                if (emphasized) {
                    Modifier
                } else {
                    Modifier.border(1.dp, WorkshopColors.Line, RoundedCornerShape(50))
                },
            )
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val contentColor = if (emphasized) WorkshopColors.OnKraft else WorkshopColors.Ink
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.width(7.dp))
        if (compact) {
            Text(
                text = amountToman.toCompactMoneyText(unit),
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
            )
        } else {
            RollingMoneyText(
                amountToman = amountToman,
                unit = unit,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}
