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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ripple
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.PathEffect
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

/** زمینه کرافت گرم با هاله‌های کهربایی ملایم، مثل پس‌زمینه نسخه وب. */
@Composable
fun WorkshopBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    // هاله‌ها با drawWithCache کش می‌شوند و در هر فریم گذار صفحه از نو
    // رسم نمی‌شوند؛ Canvas تمام‌صفحه قبلی یکی از علت‌های گیر انیمیشن بود.
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WorkshopColors.Bg)
            .drawWithCache {
                onDrawBehind {
                    drawCircle(
                        color = Color(0xFFD9B64F).copy(alpha = 0.16f),
                        radius = size.width * 0.55f,
                        center = Offset(size.width * 1.02f, -size.height * 0.06f),
                    )
                    drawCircle(
                        color = Color(0xFFA67C1A).copy(alpha = 0.10f),
                        radius = size.width * 0.45f,
                        center = Offset(-size.width * 0.18f, size.height * 0.38f),
                    )
                    drawCircle(
                        color = Color(0xFF7A5A06).copy(alpha = 0.08f),
                        radius = size.width * 0.6f,
                        center = Offset(size.width * 0.55f, size.height * 1.08f),
                    )
                }
            },
    ) {
        content()
    }
}

/**
 * سربرگ فشرده و بدون کادر هر صفحه؛ کادر بزرگ گرادیانی قبلی حذف شد تا
 * بخش اصلی صفحه بزرگ‌تر شود و هر چهار تب و فرم و جزئیات یکدست باشند.
 * عنوان و زیرعنوان روی پس‌زمینه صفحه می‌نشینند و اقدام اختیاری کنارشان است.
 */
@Composable
fun CurvedHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    action: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(WorkshopSizes.HeaderHeight)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(WorkshopColors.Surface.copy(alpha = 0.88f))
                    .border(1.dp, WorkshopColors.Line, CircleShape)
                    .semantics { role = Role.Button }
                    .clickable { onBack() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "برگرد",
                    tint = WorkshopColors.Ink,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 21.sp,
                    lineHeight = 25.sp,
                ),
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                    ),
                    color = WorkshopColors.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (action != null) {
            Spacer(modifier = Modifier.width(10.dp))
            action()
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

/** دکمه قرصی اصلی با گرادیان کرافت؛ روی سربرگ تیره نسخه روشن آن می‌آید. */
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
            .height(WorkshopSizes.HeaderActionHeight)
            .clip(RoundedCornerShape(50))
            .background(brush)
            .alpha(if (enabled) 1f else 0.55f)
            .semantics { role = Role.Button }
            .pressClickable(enabled = enabled) { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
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

/** دکمه قرصی فرعی روشن با حاشیه کرافت. */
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
            .border(1.5.dp, WorkshopColors.Line, RoundedCornerShape(50))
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
                    tint = WorkshopColors.KraftDeep,
                )
                Spacer(modifier = Modifier.width(7.dp))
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

/** دکمه قرصی خطر با گرادیان قرمز گرم. */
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
            .height(WorkshopSizes.HeaderActionHeight)
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.DangerGradient)
            .alpha(if (enabled) 1f else 0.55f)
            .semantics { role = Role.Button }
            .pressClickable(enabled = enabled) { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(7.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * کارت منحنی سایه‌دار با خط برش خط‌چین بالا؛ شبیه برچسب روی قفسه در نسخه وب.
 */
@Composable
fun WorkshopCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(WorkshopColors.CardGradient)
            .border(1.dp, WorkshopColors.Line.copy(alpha = 0.85f), RoundedCornerShape(28.dp))
            .then(
                if (onClick != null) {
                    Modifier.semantics { role = Role.Button }.pressClickable { onClick() }
                } else {
                    Modifier
                },
            ),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .padding(horizontal = 22.dp),
        ) {
            drawLine(
                color = WorkshopColors.Kraft.copy(alpha = 0.5f),
                start = Offset(0f, 3.dp.toPx()),
                end = Offset(size.width, 3.dp.toPx()),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(
                    floatArrayOf(6.dp.toPx(), 4.dp.toPx()),
                ),
            )
        }
        Column(
            modifier = Modifier.padding(18.dp),
            content = content,
        )
    }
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
            .clip(RoundedCornerShape(24.dp))
            .background(WorkshopColors.Surface.copy(alpha = 0.88f))
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(24.dp))
            .padding(horizontal = 14.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = WorkshopColors.KraftDeep,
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
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = placeholder },
                singleLine = true,
                textStyle = fieldTextStyle().copy(color = WorkshopColors.Ink),
                cursorBrush = SolidColor(WorkshopColors.KraftDeep),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { }),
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

/** کد تیره قرصی روی کارت، مثل کد قالب و شماره فاکتور در نسخه وب. */
@Composable
fun CodePill(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF171410))
            .border(1.dp, WorkshopColors.Kraft.copy(alpha = 0.55f), RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFFF0D98C),
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** چیپ وضعیت با نقطه رنگی، مثل نشان وضعیت نسخه وب. */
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
            .padding(horizontal = 13.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(contentColor),
        )
        Spacer(modifier = Modifier.width(7.dp))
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

/** برچسب اندازه‌گیری خط‌چین ابعاد و شمارها روی کارت. */
@Composable
fun MeasurePill(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.KraftSoft)
            .border(
                1.5.dp,
                WorkshopColors.Kraft.copy(alpha = 0.55f),
                RoundedCornerShape(50),
            )
            .padding(horizontal = 15.dp, vertical = 5.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = WorkshopColors.KraftDeep,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** آواتار مشتری با حرف اول نام و گرادیان کرافت روشن نسخه وب. */
@Composable
fun CustomerAvatar(name: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(58.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(WorkshopColors.AvatarGradient),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.trim().firstOrNull()?.toString() ?: "؟",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = WorkshopColors.HeaderButtonText,
        )
    }
}

/** حالت خالی با حاشیه خط‌چین کرافت، مثل نسخه وب. */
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
            .clip(RoundedCornerShape(32.dp))
            .background(WorkshopColors.CardGradient)
            .border(
                2.dp,
                WorkshopColors.Kraft.copy(alpha = 0.45f),
                RoundedCornerShape(32.dp),
            )
            .padding(horizontal = 24.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = WorkshopColors.Kraft,
            )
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

/** بخش فرم با عنوان قرصی گرادیانی، مثل fieldset و legend نسخه وب. */
@Composable
fun FormSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(WorkshopColors.Surface)
            .border(1.dp, WorkshopColors.Line.copy(alpha = 0.85f), RoundedCornerShape(28.dp)),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(WorkshopColors.KraftGradient)
                    .padding(horizontal = 16.dp, vertical = 5.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = WorkshopColors.OnKraft,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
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
            style = MaterialTheme.typography.labelLarge,
            color = WorkshopColors.Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 8.dp, bottom = 5.dp),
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
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = WorkshopColors.Surface,
                unfocusedContainerColor = WorkshopColors.Surface,
                errorContainerColor = WorkshopColors.Surface,
                disabledContainerColor = WorkshopColors.Surface2,
                focusedTextColor = WorkshopColors.Ink,
                unfocusedTextColor = WorkshopColors.Ink,
                errorTextColor = WorkshopColors.Ink,
                disabledTextColor = WorkshopColors.Muted,
                cursorColor = WorkshopColors.KraftDeep,
                errorCursorColor = WorkshopColors.Danger,
                focusedBorderColor = WorkshopColors.Kraft,
                unfocusedBorderColor = WorkshopColors.Line,
                errorBorderColor = WorkshopColors.Danger,
                disabledBorderColor = WorkshopColors.Line,
            ),
        )
        // جای ثابت یک خط برای راهنما/خطا تا فرم با آمدن خطا نپرد و
        // فیلدهای کنار هم هم‌ارتفاع بمانند.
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
            else -> WorkshopColors.Line
        },
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "dropdownBorder",
    )
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = WorkshopColors.Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 8.dp, bottom = 5.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(WorkshopSizes.FieldHeight)
                .clip(RoundedCornerShape(20.dp))
                .background(WorkshopColors.Surface)
                .border(1.5.dp, borderColor, RoundedCornerShape(20.dp))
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
                tint = WorkshopColors.KraftDeep,
                modifier = Modifier.rotate(chevronRotation),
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
        ModalBottomSheet(
            onDismissRequest = { sheetOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = WorkshopColors.Surface,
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge,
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
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    if (selected) {
                                        WorkshopColors.KraftSoft
                                    } else {
                                        WorkshopColors.Surface2
                                    },
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) {
                                        WorkshopColors.Kraft
                                    } else {
                                        WorkshopColors.Line
                                    },
                                    shape = RoundedCornerShape(22.dp),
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

/** ردیف جزئیات با خط جداکننده خط‌چین، مثل پنل جزئیات نسخه وب. */
@Composable
fun DetailRow(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Muted,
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
        DashedDivider()
    }
}

/** ردیف جزئیات با مقدار کامپوزبل، برای مبلغ غلتان کنار برچسب. */
@Composable
fun DetailRow(
    label: String,
    modifier: Modifier = Modifier,
    value: @Composable () -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Muted,
            )
            Spacer(modifier = Modifier.width(16.dp))
            value()
        }
        DashedDivider()
    }
}

/** خط جداکننده خط‌چین کرافت. */
@Composable
fun DashedDivider(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp),
    ) {
        drawLine(
            color = WorkshopColors.Line,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(5.dp.toPx(), 4.dp.toPx()),
            ),
        )
    }
}

/** چیپ خلاصه بالای فهرست فاکتورها؛ نسخه تیره برای مانده کل است. */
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
                if (emphasized) WorkshopColors.DarkGradient else WorkshopColors.CardGradient,
            )
            .border(
                1.dp,
                WorkshopColors.Line,
                RoundedCornerShape(50),
            )
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (emphasized) Color(0xFFF0D98C) else WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** عنوان بخش داخل صفحه، مثل «قالب‌های این مشتری». */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = WorkshopColors.Ink,
        fontWeight = FontWeight.ExtraBold,
        modifier = modifier.padding(horizontal = 6.dp),
    )
}

/** گفت‌وگوی تأیید حذف با گوشه‌های منحنی. */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = WorkshopColors.Surface,
        titleContentColor = WorkshopColors.Ink,
        textContentColor = WorkshopColors.Muted,
        title = {
            Text(
                text = title,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
            )
        },
        text = { Text(text = message, color = WorkshopColors.Muted) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = confirmText, color = WorkshopColors.Danger)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "نه، نگه دار", color = WorkshopColors.KraftDeep)
            }
        },
    )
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
 * پس‌زمینه‌اش کاملاً مات است تا عنوان سربرگ از پشت آن دیده نشود. متن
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
        if (value.isNotEmpty()) return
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
                .clip(RoundedCornerShape(24.dp))
                .background(WorkshopColors.Surface)
                .border(1.dp, WorkshopColors.Line, RoundedCornerShape(24.dp))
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
                    .size(48.dp)
                    .clip(CircleShape)
                    .then(
                        if (expanded) {
                            Modifier
                                .background(WorkshopColors.Surface2)
                                .semantics {
                                    role = Role.Button
                                    contentDescription = if (value.isNotEmpty()) {
                                        "پاک‌کردن جستجو"
                                    } else {
                                        "بستن جستجو"
                                    }
                                }
                                .clickable {
                                    if (value.isNotEmpty()) {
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
                        WorkshopColors.KraftDeep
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
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = placeholder }
                            .focusRequester(focusRequester)
                            .onFocusChanged { state ->
                                if (state.isFocused) {
                                    wasFocused = true
                                } else if (wasFocused && value.isEmpty()) {
                                    closeSearch()
                                }
                            },
                        singleLine = true,
                        textStyle = fieldTextStyle().copy(color = WorkshopColors.Ink),
                        cursorBrush = SolidColor(WorkshopColors.KraftDeep),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                if (value.isEmpty()) {
                                    closeSearch()
                                } else {
                                    // با متن، جستجو باز می‌ماند تا فیلتر فعال
                                    // پنهان نشود؛ فقط صفحه‌کلید کنار می‌رود.
                                    focusManager.clearFocus()
                                }
                            },
                        ),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
            }
        }
    }
}

/**
 * دکمه افزودن شناور پایین صفحه: فقط علامت +، بدون نوشته؛ دایره طلایی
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
            .size(60.dp)
            .shadow(10.dp, CircleShape)
            .clip(CircleShape)
            .background(WorkshopColors.KraftGradient)
            .border(1.dp, WorkshopColors.Kraft.copy(alpha = 0.6f), CircleShape)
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
            modifier = Modifier.size(30.dp),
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
    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                val thresholdPx = 96.dp.toPx()
                // detectHorizontalDragGestures فقط وقتی حرکت افقی از
                // آستانه لمس رد شود ژست را می‌گیرد؛ حرکت عمودی اسکرول
                // صفحه و کشیدن عمودی ردیف‌ها سر جایشان می‌مانند.
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, dragAmount ->
                        if (dragAmount > 0f || offset.value > 0f) {
                            change.consume()
                            scope.launch {
                                offset.snapTo(
                                    (offset.value + dragAmount).coerceAtLeast(0f),
                                )
                            }
                        }
                    },
                    onDragEnd = {
                        if (offset.value >= thresholdPx) {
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
    extra: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    var searchExpanded by remember { mutableStateOf(searchValue.isNotEmpty()) }
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current

    fun closeSearchIfEmpty() {
        if (searchValue.isEmpty()) {
            focusManager.clearFocus()
            searchExpanded = false
        }
    }

    // متن جستجو یعنی فیلتر فعال؛ کادرش باید باز دیده شود تا پنهان نماند.
    LaunchedEffect(searchValue) {
        if (searchValue.isNotEmpty()) searchExpanded = true
    }

    // حالت باز جستجو بین تب‌ها نمی‌ماند: تب خالی هنگام خروج و ورود
    // بسته است؛ فقط تبی که خودش متن دارد با کادر باز دیده می‌شود.
    LaunchedEffect(isActiveTab) {
        if (!isActiveTab) {
            focusManager.clearFocus()
            if (searchValue.isEmpty()) searchExpanded = false
        } else if (searchValue.isEmpty()) {
            searchExpanded = false
        } else {
            searchExpanded = true
        }
    }

    // برگشت با جستجوی باز و خالی اول جستجو را می‌بندد. وقتی صفحه‌کلید
    // باز است برگشت را خود صفحه‌کلید می‌گیرد و فقط خودش بسته می‌شود؛
    // آن بسته‌شدن هم اینجا دیده و به بسته‌شدن جستجو تبدیل می‌شود.
    BackHandler(enabled = isActiveTab && searchExpanded && searchValue.isEmpty()) {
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
                if (searchValue.isEmpty()) {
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
            // لمس بیرون جستجو فقط مشاهده می‌شود و مصرف نمی‌شود تا کلیک
            // کارت‌ها و فیلترها و اسکرول دست نخورند؛ جستجوی خالی با آن
            // بسته می‌شود و با متن فقط فوکوس و صفحه‌کلید کنار می‌روند.
            .pointerInput(searchExpanded, searchValue.isEmpty(), isActiveTab) {
                if (!searchExpanded || !isActiveTab) return@pointerInput
                val headerBottomPx = with(density) {
                    (WorkshopSizes.HeaderHeight +
                        WorkshopSizes.HeaderVerticalPadding * 2).toPx()
                }
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val down = event.changes.firstOrNull { it.changedToDown() }
                            ?: continue
                        if (down.position.y > headerBottomPx) {
                            if (searchValue.isEmpty()) {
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
            // عنوان و زیرعنوان و دایره جستجو در یک ردیف‌اند تا سربرگ
            // بلند نشود و فهرست بالاتر بیاید. با بازشدن جستجو عنوان به
            // چپ و بیرون کادر می‌رود و محو می‌شود و کادر مات جستجو روی
            // آن تا عرض کامل باز می‌شود؛ هیچ متنی از پشت آن دیده نمی‌شود.
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    // ارتفاع ثابت سربرگ: با رفتن عنوان هنگام بازشدن
                    // جستجو، ردیف به ارتفاع کادر جستجو (۵۰) نمی‌افتد و
                    // صفحه ۶dp نمی‌پرد.
                    .height(
                        WorkshopSizes.HeaderHeight +
                            WorkshopSizes.HeaderVerticalPadding * 2,
                    )
                    .clipToBounds()
                    .padding(
                        horizontal = WorkshopSizes.ScreenPadding,
                        vertical = WorkshopSizes.HeaderVerticalPadding,
                    ),
            ) {
                val headerTravelPx = with(density) { (maxWidth * 0.9f).toPx() }
                if (!searchExpanded || searchProgress < 0.99f) {
                    CurvedHeader(
                        title = title,
                        subtitle = subtitle,
                        modifier = Modifier
                            .padding(end = 62.dp)
                            .graphicsLayer {
                                translationX = -searchProgress * headerTravelPx
                                alpha = 1f - searchProgress
                            },
                    )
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
                    .padding(end = 16.dp, bottom = 8.dp),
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
 * ناوبری پایین شناور و قرصی با نشان فعال بزرگ که با انیمیشن فنری بین
 * گزینه‌ها می‌لغزد؛ الهام از نرمی و نشان روشن ناوبری Carbon، با رنگ و
 * هویت کرافت و گرافیت کارگاه. در راست‌چین اولین گزینه سمت راست است،
 * پس جای نشان از راست حساب می‌شود.
 */
@Composable
fun FloatingBottomNav(
    items: List<BottomNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    // موقعیت پیوسته pager تب‌ها (مثلاً ۱٫۴ یعنی بین تب دوم و سوم)؛ نشان
    // مستقیم و بدون انیمیشن جدا از همین موقعیت می‌آید تا حین کشیدن
    // انگشت و حین انیمیشن کلیک دقیقاً با صفحه هم‌گام باشد و نپرد.
    pagerPosition: Float = selectedIndex.toFloat(),
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(WorkshopSizes.BottomNavHeight),
        shape = RoundedCornerShape(26.dp),
        color = Color(0xFF100E0B).copy(alpha = 0.97f),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
        ) {
            val gap = 4.dp
            val itemWidth = (maxWidth - gap * (items.size - 1)) / items.size
            // ردیف در راست‌چین از راست چیده می‌شود: گزینه اول سمت راست و
            // گزینه آخر سمت چپ است. جای نشان فیزیکی از لبه چپ حساب و با
            // absoluteOffset اعمال می‌شود تا آینه‌شدن خودکار offset در
            // راست‌چین آن را دوباره برعکس نکند.
            val physicalPosition = (items.size - 1) - pagerPosition
            val indicatorOffset = (itemWidth + gap) * physicalPosition
            Box(
                modifier = Modifier
                    .align(AbsoluteAlignment.TopLeft)
                    .absoluteOffset(x = indicatorOffset)
                    .width(itemWidth)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(WorkshopColors.KraftGradient),
            )
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    // نزدیکی این تب به موقعیت پیوسته pager: رنگ و اندازه
                    // آیکون تدریجی و هم‌گام با حرکت صفحه عوض می‌شوند.
                    val closeness =
                        (1f - kotlin.math.abs(pagerPosition - index)).coerceIn(0f, 1f)
                    val contentColor = androidx.compose.ui.graphics.lerp(
                        Color(0xFFD8C9A8),
                        WorkshopColors.OnKraft,
                        closeness,
                    )
                    val iconScale = 1f + 0.14f * closeness
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(20.dp))
                            .semantics {
                                role = Role.Tab
                                this.selected = selected
                            }
                            .pressClickable { onSelect(index) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier
                                // با پنج تب آیکون و برچسب کمی کوچک‌تر
                                // می‌شوند تا ناوبری شلوغ و ریز نشود.
                                .size(if (items.size > 4) 19.dp else 20.dp)
                                .scale(iconScale),
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = item.label,
                            // برچسب انتخاب‌شده بزرگ نمی‌شود تا «حساب
                            // کارگاه» در پنج تب بریده نشود؛ فقط رنگ و
                            // وزن و آیکون وضعیت را نشان می‌دهند.
                            fontSize = if (items.size > 4) 9.5.sp else 11.sp,
                            lineHeight = 14.sp,
                            fontWeight = if (selected) {
                                FontWeight.ExtraBold
                            } else {
                                FontWeight.Medium
                            },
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

/** حالت دکمه ذخیره فرم‌ها. */
enum class SaveButtonState { IDLE, SAVING, SUCCESS }

/**
 * دکمه ذخیره فرم‌ها با ریزتعامل سه‌حالته: آماده، در حال ذخیره با
 * چرخانک و موفقیت کوتاه با تیک فنری. در حالت ذخیره و موفقیت کلیک
 * بسته است تا دوبار کلیک رکورد تکراری نسازد.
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
            .height(WorkshopSizes.HeaderActionHeight)
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.KraftGradient)
            .alpha(if (enabled || busy) 1f else 0.55f)
            .semantics { role = Role.Button }
            .pressClickable(enabled = enabled && !busy) { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * انتخاب‌گر لغزان تنظیمات، مثل انتخاب تومان/ریال و تم در تست تعاملی:
 * نشان طلایی با فنر تنظیم‌شده بین گزینه‌ها می‌لغزد و متن گزینه انتخاب‌شده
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
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = WorkshopColors.Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 8.dp, bottom = 5.dp),
        )
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(50))
                .background(WorkshopColors.Surface2)
                .border(1.dp, WorkshopColors.Line, RoundedCornerShape(50))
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
                            .pressClickable { onSelectIndex(index) },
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
                modifier = Modifier.padding(start = 8.dp, top = 4.dp),
            )
        }
    }
}

/** چیپ مانده با رقم‌های غلتان؛ برچسب و مبلغ کنار هم در یک قرص. */
@Composable
fun SummaryMoneyChip(
    label: String,
    amountToman: Long,
    unit: CurrencyUnit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (emphasized) WorkshopColors.DarkGradient else WorkshopColors.CardGradient,
            )
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(50))
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val contentColor = if (emphasized) Color(0xFFF0D98C) else WorkshopColors.Ink
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.width(7.dp))
        RollingMoneyText(
            amountToman = amountToman,
            unit = unit,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}
