package ir.ramin00542.boxmaking.feature.finance.presentation.list

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.component.AmountWordsCaption
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.kpiChangeText
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing

/**
 * کارت مات فشرده صفحه حساب کارگاه طبق نمونه مرجع: سطح ذغالی و حاشیه
 * خاکستری و گوشه گرد توکن کارت، بدون شیشه و برق و نوار سیاه. بخش‌های
 * غیرقابل‌لمس این صفحه داخل همین کارت می‌نشینند تا همه یک سبک داشته
 * باشند؛ کارت‌های قابل‌لمس فهرست سطح خودشان را از قبل دارند.
 */
@Composable
internal fun FinanceSectionCard(
    modifier: Modifier = Modifier,
    verticalPadding: Dp = WorkshopSpacing.CardGap,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(WorkshopSizes.CardRadius))
            .background(WorkshopColors.Surface)
            .border(
                width = 1.dp,
                color = WorkshopColors.Line,
                shape = RoundedCornerShape(WorkshopSizes.CardRadius),
            )
            .padding(
                horizontal = WorkshopSpacing.CardPadding,
                vertical = verticalPadding,
            ),
        content = content,
    )
}

/**
 * کارت جمع‌شونده «نحوه محاسبه» مثل details نمونه: پیش‌فرض بسته است و
 * با لمس سربرگ، توضیح مبنای مقایسه و محاسبه با حرکت Carbon باز و
 * بسته می‌شود. سربرگ هدف لمسی ۴۴dp دارد و متن توضیح کامل و چندخطی
 * است؛ هیچ متنی در حالت بسته حذف نمی‌شود، فقط زیر سربرگ جمع است.
 */
@Composable
internal fun FinanceCalculationDetails(text: String) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "calculationDetailsChevron",
    )
    FinanceSectionCard(verticalPadding = 4.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = WorkshopSizes.CompactChipHeight)
                .semantics {
                    role = Role.Button
                    contentDescription = if (expanded) {
                        "نحوه محاسبه، باز است؛ برای بستن لمس کن"
                    } else {
                        "نحوه محاسبه، بسته است؛ برای بازکردن لمس کن"
                    }
                }
                .clickable { expanded = !expanded }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "نحوه محاسبه",
                style = MaterialTheme.typography.bodyLarge,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(WorkshopSpacing.SmallGap))
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = WorkshopColors.Muted,
                modifier = Modifier
                    .size(22.dp)
                    .rotate(chevronRotation),
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(
                animationSpec = WorkshopMotion.sectionSpec(),
            ) + fadeIn(animationSpec = WorkshopMotion.sectionSpec()),
            exit = shrinkVertically(
                animationSpec = WorkshopMotion.sectionSpec(),
            ) + fadeOut(animationSpec = WorkshopMotion.sectionSpec()),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
                modifier = Modifier.padding(
                    bottom = WorkshopSpacing.SmallGap,
                ),
            )
        }
    }
}

/** یک شاخص خلاصه دوره؛ مبلغ تومان ذخیره‌شده و تغییر نسبت به دوره قبل. */
internal data class FinanceAccountMetric(
    val label: String,
    val valueToman: Long,
    val changePercent: Double?,
    val statusLabel: String,
    val statusPositive: Boolean?,
    val amountColor: Color,
)

/**
 * شاخص‌های دوره به‌صورت فهرست داخل یک کارت با جداکننده خطی بین
 * ردیف‌ها، مثل نمونه مرجع؛ جمله بینش گزارش هم زیر فهرست و داخل
 * باکس داخلی همان کارت می‌ماند تا دیده شود و گم نشود.
 */
@Composable
internal fun FinanceMetricListCard(
    metrics: List<FinanceAccountMetric>,
    insightText: String,
    insightPositive: Boolean?,
) {
    FinanceSectionCard(verticalPadding = WorkshopSpacing.SmallGap) {
        if (metrics.isEmpty()) {
            Text(
                text = "شاخصی برای این دوره نیست.",
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Muted,
                modifier = Modifier.padding(
                    vertical = WorkshopSpacing.SmallGap,
                ),
            )
        }
        metrics.forEachIndexed { index, metric ->
            if (index > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(WorkshopColors.Line),
                )
            }
            FinanceMetricRow(metric = metric)
        }
        if (insightText.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(WorkshopColors.Line),
            )
            Spacer(modifier = Modifier.height(WorkshopSpacing.SmallGap))
            val insightColor = when (insightPositive) {
                true -> WorkshopColors.Ok
                false -> WorkshopColors.Danger
                null -> WorkshopColors.Muted
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(WorkshopColors.Surface2)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(insightColor),
                )
                Spacer(modifier = Modifier.width(9.dp))
                Text(
                    text = insightText,
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

/**
 * یک شاخص: برچسب راست، مبلغ و مبلغ به حروف چپ با لبه چپ ثابت در همه
 * ردیف‌ها، و زیرشان خط تغییر و مبنای مقایسه با نقطه وضعیت. برچسب و
 * وضعیت چندخطی می‌شوند و بریده نمی‌شوند؛ در عرض ۳۶۰ و فونت بزرگ
 * سهم ستون مبلغ بیشتر و اندازه مبلغ کوچک‌تر می‌شود تا مبلغ کامل جا
 * شود و چیزی روی هم نیفتد.
 */
@Composable
private fun FinanceMetricRow(metric: FinanceAccountMetric) {
    val unit = LocalCurrencyUnit.current
    val fontScale = LocalDensity.current.fontScale
    val statusColor = when (metric.statusPositive) {
        true -> WorkshopColors.Ok
        false -> WorkshopColors.Danger
        null -> WorkshopColors.Muted
    }
    val change = metric.changePercent
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = WorkshopSpacing.SmallGap),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val largeFont = fontScale >= 1.2f
            val amountStyle = when {
                largeFont || maxWidth < 340.dp ->
                    MaterialTheme.typography.bodyMedium
                else -> MaterialTheme.typography.titleMedium
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    WorkshopSpacing.CardGap,
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = metric.label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = WorkshopColors.Muted,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.weight(
                        if (largeFont) 0.8f else 1f,
                    ),
                )
                Column(
                    modifier = Modifier.weight(
                        if (largeFont) 1.6f else 1.3f,
                    ),
                    horizontalAlignment = Alignment.End,
                ) {
                    RollingMoneyText(
                        amountToman = metric.valueToman,
                        unit = unit,
                        style = amountStyle,
                        color = metric.amountColor,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    // مبلغ به حروف زیر مبلغ و هم‌لبه چپ آن، با همان
                    // تنظیم روشن/خاموش و واحد حروف تنظیمات.
                    AmountWordsCaption(amountToman = metric.valueToman)
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "تغییر:",
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
            )
            Text(
                text = kpiChangeText(change),
                style = MaterialTheme.typography.bodySmall,
                color = when {
                    change == null || !change.isFinite() ||
                        change == 0.0 -> WorkshopColors.Muted
                    change > 0.0 -> WorkshopColors.Ok
                    else -> WorkshopColors.Danger
                },
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
            )
            Text(
                text = "·",
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(statusColor),
            )
            Text(
                text = metric.statusLabel,
                style = MaterialTheme.typography.bodySmall,
                color = statusColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
