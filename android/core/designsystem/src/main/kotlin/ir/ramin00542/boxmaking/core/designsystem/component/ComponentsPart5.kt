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
    /** مبلغ اصلی متن تأیید؛ حروفش زیر متن می‌آید، با همان تنظیمات. */
    amountToman: Long? = null,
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
            if (amountToman != null) {
                Spacer(modifier = Modifier.height(6.dp))
                AmountWordsCaption(
                    amountToman = amountToman,
                    textAlign = TextAlign.Right,
                )
            }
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
internal fun morphLerp(from: Float, to: Float, progress: Float): Float =
    from + (to - from) * progress

/**
 * مورف دستی ذره‌بین به ضربدر بستن، با رسم برداری و پیشرفت انیمیشن
 * بازشدن جستجو: حلقه ذره‌بین کوچک و محو می‌شود، دسته‌اش به یک قطر
 * ضربدر تبدیل می‌شود و قطر دوم از مرکز رشد می‌کند. بدون کتابخانه تازه
 * و فقط با رسم روی Canvas، پس لگ ندارد. پیشرفت صفر ذره‌بین و یک
 * ضربدر کامل است و منحنی حرکت همان Carbon بخش‌هاست.
 */
@Composable
internal fun MorphSearchCloseIcon(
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
internal fun MorphSaveCheckIcon(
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
