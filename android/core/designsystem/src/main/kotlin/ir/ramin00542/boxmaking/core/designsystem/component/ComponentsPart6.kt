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
