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
import ir.ramin00542.boxmaking.core.common.amountInWords
import ir.ramin00542.boxmaking.core.common.parseMoneyInput
import ir.ramin00542.boxmaking.core.common.toCompactMoneyText
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalAmountWordsUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalShowAmountInWords
import java.util.Date
import kotlinx.coroutines.launch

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
    /** فیلد مبلغ است؛ مبلغ به حروف زیرش نوشته می‌شود (تنظیمات کاربر). */
    isMoney: Boolean = false,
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
        // مبلغ به حروف زیر فیلد مبلغ، با واحدی که کاربر در تنظیمات
        // انتخاب کرده؛ ورودی با واحد جاری خوانده و به تومان برگردانده
        // می‌شود. مبلغ نامعتبر یا خالی حروف ندارد و خطای خودش را دارد.
        val showAmountWords = LocalShowAmountInWords.current
        val inputUnit = LocalCurrencyUnit.current
        val wordsUnit = LocalAmountWordsUnit.current
        val amountToman = if (isMoney && showAmountWords) {
            try {
                parseMoneyInput(value, inputUnit)
            } catch (e: NumberFormatException) {
                null
            }
        } else {
            null
        }
        if (amountToman != null) {
            Text(
                text = amountInWords(amountToman, wordsUnit),
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(
                    start = WorkshopSpacing.FieldLabelStart,
                    top = 4.dp,
                ),
            )
        }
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
internal fun fieldTextStyle(): TextStyle =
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
