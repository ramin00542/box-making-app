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
            // انتخاب‌نشده (مثل سلفون قالب‌های قبلی با selectedIndex
            // منفی) هیچ نشانی ندارد؛ قبلاً نشان بیرون قاب می‌نشست و
            // یک لبه باریک رنگ تأکید از راست قاب دیده می‌شد.
            val hasSelection = selectedIndex in options.indices
            val physicalIndex = if (hasSelection) {
                (options.size - 1) - selectedIndex
            } else {
                0
            }
            val indicatorOffset by animateDpAsState(
                targetValue = (itemWidth + gap) * physicalIndex,
                animationSpec = WorkshopMotion.selectorSpring(),
                label = "segmentedIndicator",
            )
            if (hasSelection) {
                Box(
                    modifier = Modifier
                        .align(AbsoluteAlignment.TopLeft)
                        // فنر هنگام لغزش کمی جلو می‌زند؛ نشان در هر
                        // لحظه کامل داخل قاب می‌ماند و از لبه بیرون
                        // نمی‌زند.
                        .absoluteOffset(
                            x = indicatorOffset.coerceIn(
                                0.dp,
                                maxWidth - itemWidth,
                            ),
                        )
                        .width(itemWidth)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(50))
                        .background(WorkshopColors.KraftGradient),
                )
            }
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
