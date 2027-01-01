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
            state = chromeState,
            forceVisible = searchExpanded ||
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
            // فاصله‌ای از سربرگ جمع‌شده نمی‌ماند؛ محتوای هر تب
            // پدینگ بالای خودش را دارد.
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
