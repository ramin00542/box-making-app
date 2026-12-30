package ir.ramin00542.boxmaking.core.designsystem.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.MoneyDigitCell
import ir.ramin00542.boxmaking.core.common.moneyDigitCells
import ir.ramin00542.boxmaking.core.common.toDisplayMoneyValue
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion

/**
 * مبلغ با رقم‌های غلتان، الهام از NumberFlow و پیاده‌سازی بومی Compose:
 * وقتی مبلغ عوض می‌شود فقط رقم‌های عوض‌شده عمودی می‌غلتند؛ جداکننده
 * هزارگان و واحد پول ثابت‌اند و چیدمان راست‌چین دست نمی‌خورد. اگر
 * مقدار عوض نشود هیچ انیمیشنی اجرا نمی‌شود. جهت غلتش از بزرگ یا
 * کوچک‌شدن مبلغ می‌آید: بیشتر یعنی غلتش رو به بالا.
 */
@Composable
fun RollingMoneyText(
    amountToman: Long,
    unit: CurrencyUnit,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    color: Color = LocalContentColor.current,
    fontWeight: FontWeight? = null,
) {
    RollingAmountText(
        displayValue = amountToman.toDisplayMoneyValue(unit),
        unitLabel = unit.label,
        contentDescription = amountToman.toMoneyText(unit),
        modifier = modifier,
        style = style,
        color = color,
        fontWeight = fontWeight,
    )
}

/**
 * نسخه‌ای برای جایی که مبلغ از قبل با واحد نمایشی حساب شده است، مثل
 * جمع زنده فرم فاکتور که ورودی‌ها با همان واحد تایپ می‌شوند.
 */
@Composable
fun RollingAmountText(
    displayValue: Long,
    unitLabel: String,
    modifier: Modifier = Modifier,
    contentDescription: String = "${displayValue.toPersianText()} $unitLabel",
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    color: Color = LocalContentColor.current,
    fontWeight: FontWeight? = null,
) {
    var previousValue by remember { mutableLongStateOf(displayValue) }
    val rollingUp = displayValue >= previousValue
    SideEffect { previousValue = displayValue }
    val cells = moneyDigitCells(displayValue)
    // پهنا از sp به dp تبدیل می‌شود تا مقیاس فونت سیستم (fontScale بزرگ)
    // هم حساب شود و رقم در خانه‌اش بریده نشود؛ تبدیل دستی fontSize به
    // dp مقیاس فونت را جا می‌انداخت.
    val density = LocalDensity.current
    val digitWidth = with(density) { (style.fontSize * 0.62f).toDp() }
    Row(
        modifier = modifier.clearAndSetSemantics {
            this.contentDescription = contentDescription
        },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // خانه‌های رقم از چپ به راست ساخته می‌شوند؛ در چیدمان راست‌چین
        // فارسی، ردیف آن‌ها را برعکس می‌چید (۳۷٬۰۰۰٬۰۰۰ به شکل
        // ۰۰۰٬۰۰۰٬۳۷ دیده می‌شد). فقط ردیف رقم‌ها چپ‌چین می‌شود تا
        // ترتیب عدد درست شود و واحد پول در جای راست‌چین خودش بماند.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(verticalAlignment = Alignment.CenterVertically) {
        cells.forEach { cell ->
            when (cell) {
                is MoneyDigitCell.Fixed -> Text(
                    text = cell.text,
                    style = style,
                    color = color,
                    fontWeight = fontWeight,
                    maxLines = 1,
                )
                is MoneyDigitCell.Digit -> Box(
                    modifier = Modifier
                        .width(digitWidth)
                        .clipToBounds(),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        targetState = cell.digit,
                        transitionSpec = {
                            if (rollingUp) {
                                (slideInVertically(WorkshopMotion.digitSpec()) { it } +
                                    fadeIn(WorkshopMotion.digitSpec()))
                                    .togetherWith(
                                        slideOutVertically(WorkshopMotion.digitSpec()) { -it } +
                                            fadeOut(WorkshopMotion.digitSpec()),
                                    )
                            } else {
                                (slideInVertically(WorkshopMotion.digitSpec()) { -it } +
                                    fadeIn(WorkshopMotion.digitSpec()))
                                    .togetherWith(
                                        slideOutVertically(WorkshopMotion.digitSpec()) { it } +
                                            fadeOut(WorkshopMotion.digitSpec()),
                                    )
                            }
                        },
                        label = "moneyDigit-${cell.place}",
                    ) { digit ->
                        Text(
                            text = digit.toString(),
                            style = style,
                            color = color,
                            fontWeight = fontWeight,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
            }
        }
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = unitLabel,
            style = style,
            color = color,
            fontWeight = fontWeight,
            maxLines = 1,
        )
    }
}
