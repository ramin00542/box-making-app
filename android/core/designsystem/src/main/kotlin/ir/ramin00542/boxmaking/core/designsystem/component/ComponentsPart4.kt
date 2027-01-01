package ir.ramin00542.boxmaking.core.designsystem.component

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
    // حالت فشرده کادر بالای فهرست: بدون برچسب جدا و با ارتفاع
    // چیپ؛ برچسب در توضیح دسترسی و عنوان برگه انتخاب می‌ماند.
    compact: Boolean = false,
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
        if (!compact) Text(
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
                .height(
                    if (compact) {
                        WorkshopSizes.CompactChipHeight
                    } else {
                        WorkshopSizes.FieldHeight
                    },
                )
                .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
                .background(WorkshopColors.Surface2)
                .border(
                    1.dp,
                    borderColor,
                    RoundedCornerShape(if (compact) 14.dp else 20.dp),
                )
                .semantics {
                    role = Role.Button
                    contentDescription = "$label: $selectedText"
                }
                .pressClickable {
                    focusManager.clearFocus()
                    sheetOpen = true
                }
                .padding(horizontal = if (compact) 10.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = selectedText,
                style = if (compact) {
                    MaterialTheme.typography.labelLarge
                } else {
                    MaterialTheme.typography.bodyLarge
                },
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
    amountToman: Long? = null,
    // خط جداکننده بالای ردیف است تا زیر ردیف آخر گروه خط نماند؛
    // ردیف اول هر گروه آن را خاموش می‌کند.
    showDivider: Boolean = true,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (showDivider) DashedDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
                textAlign = TextAlign.Right,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                // برچسب وزن پر می‌گیرد؛ وزن بدون پرکردن فضای خالی
                // متغیر در سمت چپ می‌گذاشت و مقدار هر ردیف یک جای
                // متفاوت می‌نشست. با وزن پر، لبه چپ مقدار ثابت است.
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1.2f)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.Bold,
                    // لبه چپ ثابت در همه ردیف‌ها؛ تراز فیزیکی تا متن
                    // لاتین و فارسی هر دو به یک لبه بچسبند و وسط نمانند.
                    textAlign = TextAlign.Left,
                    modifier = Modifier.fillMaxWidth(),
                )
                AmountWordsCaption(amountToman)
            }
        }
    }
}

/** ردیف جزئیات با مقدار کامپوزبل، برای مبلغ غلتان کنار برچسب. */
@Composable
fun DetailRow(
    label: String,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
    amountToman: Long? = null,
    value: @Composable () -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (showDivider) DashedDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
                textAlign = TextAlign.Right,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1.2f),
                horizontalAlignment = Alignment.End,
            ) {
                value()
                AmountWordsCaption(amountToman)
            }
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
    // نسخه فشرده خط خلاصه بالای فهرست؛ چیپ لمسی نیست.
    dense: Boolean = false,
) {
    Box(
        modifier = modifier
            .then(
                if (dense) {
                    Modifier.heightIn(
                        min = WorkshopSizes.CompactSummaryChipHeight,
                    )
                } else {
                    Modifier
                },
            )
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
            .padding(
                horizontal = if (dense) 12.dp else 16.dp,
                vertical = if (dense) 6.dp else 9.dp,
            ),
        contentAlignment = Alignment.Center,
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
