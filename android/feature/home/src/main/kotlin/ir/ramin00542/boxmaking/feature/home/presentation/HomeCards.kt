package ir.ramin00542.boxmaking.feature.home.presentation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.toCompactMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.AmountWordsCaption
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.home.domain.model.HomeSummary

/**
 * کارت قاب‌دار خانه به طرح نمونه مرجع: سطح مات کارت با حاشیه و گردی
 * توکن کارت. کارت خلاصه و تسویه و فاکتور اخیر خانه همین قاب را
 * دارند؛ بخش‌های فرم و جزئیات بقیه برنامه همچنان بدون قاب‌اند.
 */
@Composable
internal fun HomeCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = WorkshopSizes.CardPadding,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(WorkshopSizes.CardRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(WorkshopColors.Surface)
            .border(1.dp, WorkshopColors.Line, shape)
            .then(
                if (onClick != null) {
                    Modifier
                        .semantics { role = Role.Button }
                        .clickable { onClick() }
                } else {
                    Modifier
                },
            ),
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

/**
 * باکس داخلی مبلغ نمونه: برچسب کوچک راست، مبلغ و حروفش زیر آن با
 * لبه چپ ثابت مثل بقیه مقدارهای برنامه. مبلغ بریده نمی‌شود؛ در
 * عرض باریک و فونت بزرگ دوخطی می‌شود و باکس قد می‌کشد.
 */
@Composable
internal fun InnerMoneyBox(
    label: String,
    amountToman: Long,
    valueColor: Color = WorkshopColors.Ink,
    modifier: Modifier = Modifier,
) {
    val unit = LocalCurrencyUnit.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(WorkshopColors.Surface2)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = amountToman.toCompactMoneyText(unit),
            style = MaterialTheme.typography.bodyLarge,
            color = valueColor,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Left,
            modifier = Modifier.fillMaxWidth(),
        )
        AmountWordsCaption(amountToman = amountToman)
    }
}

/** دو باکس داخلی کنار هم نمونه؛ هم‌قد می‌مانند حتی اگر یکی دوخطی شود. */
@Composable
private fun MoneyBoxPair(
    firstLabel: String,
    firstAmountToman: Long,
    firstColor: Color,
    secondLabel: String,
    secondAmountToman: Long,
    secondColor: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(WorkshopSpacing.SmallGap),
    ) {
        InnerMoneyBox(
            label = firstLabel,
            amountToman = firstAmountToman,
            valueColor = firstColor,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
        InnerMoneyBox(
            label = secondLabel,
            amountToman = secondAmountToman,
            valueColor = secondColor,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
    }
}

/** کارت «خلاصه این ماه» نمونه: فروش و سود خالص در دو باکس داخلی. */
@Composable
internal fun MonthSummaryCard(summary: HomeSummary) {
    HomeCard {
        Text(
            text = "خلاصه این ماه",
            style = MaterialTheme.typography.titleLarge,
            color = WorkshopColors.Ink,
        )
        Spacer(modifier = Modifier.height(WorkshopSpacing.SmallGap))
        MoneyBoxPair(
            firstLabel = "فروش",
            firstAmountToman = summary.monthSalesToman,
            firstColor = WorkshopColors.Ink,
            secondLabel = "سود خالص",
            secondAmountToman = summary.monthNetProfitToman,
            secondColor = if (summary.monthNetProfitToman < 0) {
                WorkshopColors.Danger
            } else {
                WorkshopColors.Ok
            },
        )
        if (summary.monthSalesToman > 0 &&
            summary.monthNetProfitToman == summary.monthSalesToman
        ) {
            Spacer(modifier = Modifier.height(WorkshopSpacing.SmallGap))
            Text(
                text = "هزینه‌ای ثبت نشده؛ سود هنوز دقیق نیست.",
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Warn,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

/**
 * کارت «تسویه فاکتورهای صادرشده» نمونه: درصد سمت چپ عنوان، نوار
 * پیشرفت به رنگ تأکید و تسویه‌شده و مانده طلب در دو باکس داخلی.
 */
@Composable
internal fun SettlementCard(summary: HomeSummary) {
    val fraction by animateFloatAsState(
        targetValue = summary.settlementFraction.coerceIn(0f, 1f),
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "homeSettlementFraction",
    )
    HomeCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "تسویه فاکتورهای صادرشده",
                style = MaterialTheme.typography.titleLarge,
                color = WorkshopColors.Ink,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(WorkshopSpacing.SmallGap))
            Text(
                text = summary.settlementPercentLabel,
                style = MaterialTheme.typography.titleLarge,
                color = WorkshopColors.Kraft,
                textAlign = TextAlign.Left,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(WorkshopColors.Line),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(WorkshopColors.Kraft),
            )
        }
        Spacer(modifier = Modifier.height(WorkshopSpacing.ContentGap))
        MoneyBoxPair(
            firstLabel = "تسویه‌شده",
            firstAmountToman = summary.issuedPaidToman,
            firstColor = WorkshopColors.Ok,
            secondLabel = "مانده طلب",
            secondAmountToman = summary.receivableToman,
            secondColor = if (summary.receivableToman > 0) {
                WorkshopColors.Warn
            } else {
                WorkshopColors.Ink
            },
        )
    }
}
