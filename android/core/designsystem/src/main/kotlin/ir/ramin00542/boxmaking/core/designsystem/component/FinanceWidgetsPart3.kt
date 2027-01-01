package ir.ramin00542.boxmaking.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import kotlin.math.roundToInt

/**
 * کارت جدول شاخص‌های مالی نمونه مرجع: ردیف‌های شاخص و مقدار و تغییر
 * و وضعیت روی کارت شیشه‌ای برجسته خیلی گرد، با خط مویی بین ردیف‌ها. مبلغ
 * با رقم غلتان و واحد جاری کاربر می‌آید، تغییر درصدی فارسی با علامت
 * و رنگ سبز و قرمز است و وقتی مبنای مقایسه نیست خط تیره دارد.
 * مثبت یا منفی بودن وضعیت را بخش مالی تعیین می‌کند، چون برای خرج
 * افزایش عدد خوب نیست ولی برای سود خوب است.
 */
@Composable
fun KpiTableCard(
    title: String,
    subtitle: String,
    metrics: List<KpiMetric>,
    modifier: Modifier = Modifier,
    insightText: String? = null,
    insightPositive: Boolean? = null,
) {
    val unit = LocalCurrencyUnit.current
    // کارت برجسته شاخص‌ها سطح شیشه‌ای دارد.
    WorkshopCard(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (subtitle.isNotBlank()) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!insightText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            val insightColor = when (insightPositive) {
                true -> WorkshopColors.Ok
                false -> WorkshopColors.Danger
                null -> WorkshopColors.Muted
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(WorkshopColors.Surface2)
                    .padding(horizontal = 14.dp, vertical = 11.dp),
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
        }
        Spacer(modifier = Modifier.height(18.dp))
        if (metrics.isEmpty()) {
            Text(
                text = "شاخصی برای این دوره نیست.",
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Muted,
            )
            return@WorkshopCard
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KpiHeaderCell(text = "شاخص", modifier = Modifier.weight(0.8f))
            KpiHeaderCell(text = "مقدار", modifier = Modifier.weight(1.85f))
            KpiHeaderCell(text = "تغییر", modifier = Modifier.weight(0.6f))
            KpiHeaderCell(text = "وضعیت", modifier = Modifier.weight(0.65f))
        }
        metrics.forEach { metric ->
            Spacer(modifier = Modifier.height(10.dp))
            DashedDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = metric.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopColors.Muted,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(0.8f)
                        .padding(end = 6.dp),
                )
                Box(modifier = Modifier.weight(1.85f)) {
                    RollingMoneyText(
                        amountToman = metric.valueToman,
                        unit = unit,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp,
                        ),
                        color = WorkshopColors.Ink,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                val change = metric.changePercent
                Text(
                    text = kpiChangeText(change),
                    style = MaterialTheme.typography.labelMedium,
                    color = when {
                        change == null || !change.isFinite() || change == 0.0 ->
                            WorkshopColors.Muted
                        change > 0.0 -> WorkshopColors.Ok
                        else -> WorkshopColors.Danger
                    },
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    modifier = Modifier.weight(0.6f),
                )
                Row(
                    modifier = Modifier.weight(0.65f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val statusColor = when (metric.statusPositive) {
                        true -> WorkshopColors.Ok
                        false -> WorkshopColors.Danger
                        null -> WorkshopColors.Muted
                    }
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(statusColor),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = metric.statusLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.5.sp,
                        ),
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** سرستون کوچک و کم‌رنگ جدول شاخص‌ها. */
@Composable
internal fun KpiHeaderCell(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
        color = WorkshopColors.Muted,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        modifier = modifier,
    )
}

/**
 * کارت پیشرفت هدف شیشه‌ای برجسته نمونه مرجع: درصد بزرگ، نوار بخش‌بخش ریز حدود
 * چهل خانه سبز و خاکستری با حرکت Carbon، مانده و پیام و دکمه کوچک
 * ویرایش هدف. [percent] کسر صفر تا یک است (مقدار بزرگ‌تر از یک
 * درصد صفر تا صد حساب می‌شود) و برچسب آماده‌اش جدا می‌آید تا
 * قالب‌بندی عدد دست بخش مالی بماند.
 */
@Composable
fun GoalProgressCard(
    title: String,
    percent: Float,
    percentLabel: String,
    remainingLabel: String,
    message: String,
    onEditGoal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fraction = goalFraction(percent)
    // کارت برجسته هدف سطح شیشه‌ای دارد.
    WorkshopCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(WorkshopColors.Surface2)
                    .semantics {
                        role = Role.Button
                        contentDescription = "ویرایش هدف"
                    }
                    .clickable { onEditGoal() }
                    .padding(horizontal = 15.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "ویرایش هدف",
                    style = MaterialTheme.typography.labelMedium,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = percentLabel,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 36.sp,
                    lineHeight = 44.sp,
                ),
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
            )
            if (remainingLabel.isNotBlank()) {
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = remainingLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopColors.Muted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(bottom = 7.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        SegmentedProgressBar(
            fraction = fraction,
            segments = 40,
            filledColor = WorkshopColors.Kraft,
            contentDescription = "پیشرفت هدف $percentLabel",
        )
        if (message.isNotBlank()) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Muted,
            )
        }
    }
}

/** یک برش دونات؛ مبلغ تومان ذخیره‌شده و سهمش از جمع برش‌ها حساب می‌شود. */
data class DonutSlice(
    val label: String,
    val valueToman: Long,
)
