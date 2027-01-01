package ir.ramin00542.boxmaking.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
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
import ir.ramin00542.boxmaking.core.common.toDisplayMoneyValue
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
        // ستون‌های سربرگ و همه ردیف‌ها یک وزن و فاصله ثابت دارند تا
        // لبه هر ستون در همه ردیف‌ها یکی باشد. وضعیت آن‌قدر پهن است که
        // «بدون مبنای مقایسه» در عرض پایه ۳۹۰ کامل و دوخطی دیده شود و
        // مبلغ با لبه چپ ثابت می‌نشیند؛ اندازه مبلغ از پهن‌ترین عدد
        // جدول انتخاب می‌شود تا کامل جا شود و همه ردیف‌ها یکدست بمانند.
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val columnGap = 8.dp
            val valueColumnWidthDp = (
                (maxWidth - columnGap * 3).value *
                    KPI_VALUE_WEIGHT / KPI_TOTAL_WEIGHT
                )
            val amountStyle = when (
                kpiAmountFontSizeSp(
                    displayValues = metrics.map {
                        it.valueToman.toDisplayMoneyValue(unit)
                    },
                    unit = unit,
                    columnWidthDp = valueColumnWidthDp,
                    fontScale = LocalDensity.current.fontScale,
                )
            ) {
                14 -> MaterialTheme.typography.bodyLarge
                13 -> MaterialTheme.typography.bodyMedium
                12 -> MaterialTheme.typography.bodySmall
                else -> MaterialTheme.typography.labelSmall
            }
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(columnGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KpiHeaderCell(
                        text = "شاخص",
                        modifier = Modifier.weight(KPI_LABEL_WEIGHT),
                    )
                    KpiHeaderCell(
                        text = "مقدار",
                        textAlign = TextAlign.Left,
                        modifier = Modifier.weight(KPI_VALUE_WEIGHT),
                    )
                    KpiHeaderCell(
                        text = "تغییر",
                        modifier = Modifier.weight(KPI_CHANGE_WEIGHT),
                    )
                    KpiHeaderCell(
                        text = "وضعیت",
                        modifier = Modifier.weight(KPI_STATUS_WEIGHT),
                    )
                }
                metrics.forEach { metric ->
                    Spacer(modifier = Modifier.height(8.dp))
                    DashedDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .padding(vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(
                            columnGap,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = metric.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = WorkshopColors.Muted,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Start,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(KPI_LABEL_WEIGHT),
                        )
                        Column(
                            modifier = Modifier.weight(KPI_VALUE_WEIGHT),
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment =
                                    AbsoluteAlignment.CenterLeft,
                            ) {
                                RollingMoneyText(
                                    amountToman = metric.valueToman,
                                    unit = unit,
                                    style = amountStyle,
                                    color = WorkshopColors.Ink,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                            AmountWordsCaption(metric.valueToman)
                        }
                        val change = metric.changePercent
                        Text(
                            text = kpiChangeText(change),
                            style = MaterialTheme.typography.labelMedium,
                            color = when {
                                change == null || !change.isFinite() ||
                                    change == 0.0 -> WorkshopColors.Muted
                                change > 0.0 -> WorkshopColors.Ok
                                else -> WorkshopColors.Danger
                            },
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Start,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(KPI_CHANGE_WEIGHT),
                        )
                        Row(
                            modifier = Modifier.weight(KPI_STATUS_WEIGHT),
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
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = metric.statusLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = statusColor,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Start,
                                // در عرض معمول دو خط است؛ خط سوم فقط
                                // گوشی خیلی باریک است تا متن بریده نشود.
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

// وزن ثابت ستون‌های جدول KPI؛ سربرگ و ردیف‌ها هر دو از همین‌ها
// می‌خوانند تا هیچ ردیفی از ستونش بیرون نزند یا جابه‌جا نشود.
private const val KPI_LABEL_WEIGHT = 1.18f
private const val KPI_VALUE_WEIGHT = 1.88f
private const val KPI_CHANGE_WEIGHT = 0.65f
private const val KPI_STATUS_WEIGHT = 1.08f
private const val KPI_TOTAL_WEIGHT =
    KPI_LABEL_WEIGHT + KPI_VALUE_WEIGHT + KPI_CHANGE_WEIGHT +
        KPI_STATUS_WEIGHT

/** سرستون کوچک و کم‌رنگ جدول شاخص‌ها، هم‌تراز ستون خودش. */
@Composable
internal fun KpiHeaderCell(
    text: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = WorkshopColors.Muted,
        fontWeight = FontWeight.Bold,
        textAlign = textAlign,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/**
 * اندازه متن مبلغ جدول KPI از توکن‌های تایپوگرافی (۱۴ متن اصلی،
 * ۱۳ و ۱۲ فرعی): بزرگ‌ترین اندازه‌ای که پهن‌ترین مبلغ جدول با واحدش
 * کامل در ستون مقدار جا شود. پهنای هر رقم در مبلغ غلتان ۰٫۶۲ اندازه
 * فونت است و جداکننده و واحد و علامت منفی هم حساب می‌شوند. ۱۱ فقط
 * گوشی خیلی باریک با مبلغ خیلی بزرگ است تا مبلغ بریده نشود.
 */
internal fun kpiAmountFontSizeSp(
    displayValues: List<Long>,
    unit: CurrencyUnit,
    columnWidthDp: Float,
    fontScale: Float = 1f,
): Int {
    val unitWidthFactor = when (unit) {
        CurrencyUnit.TOMAN -> 2.3f
        CurrencyUnit.RIAL -> 1.63f
    }
    fun estimatedWidthDp(fontSizeSp: Int): Float =
        displayValues.maxOfOrNull { value ->
            val digits = value.toString().removePrefix("-").length
            val separators = (digits - 1) / 3
            val sign = if (value < 0) 0.45f else 0f
            val textWidth = fontSizeSp * (
                digits * 0.62f + separators * 0.32f + sign +
                    unitWidthFactor
                ) * fontScale
            // فاصله رقم و واحد در مبلغ غلتان و حاشیه اطمینان گردکردن.
            textWidth + 5f + 4f
        } ?: 0f
    return listOf(14, 13, 12, 11).firstOrNull { fontSizeSp ->
        estimatedWidthDp(fontSizeSp) <= columnWidthDp
    } ?: 11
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
    /** مبلغ اصلی برچسب مانده/هدف و مبلغ پیام؛ حروفشان زیرشان می‌آید. */
    remainingAmountToman: Long? = null,
    messageAmountToman: Long? = null,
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
        if (remainingAmountToman != null) {
            Spacer(modifier = Modifier.height(4.dp))
            AmountWordsCaption(
                amountToman = remainingAmountToman,
                textAlign = TextAlign.Right,
            )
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
            if (messageAmountToman != null) {
                Spacer(modifier = Modifier.height(4.dp))
                AmountWordsCaption(
                    amountToman = messageAmountToman,
                    textAlign = TextAlign.Right,
                )
            }
        }
    }
}

/** یک برش دونات؛ مبلغ تومان ذخیره‌شده و سهمش از جمع برش‌ها حساب می‌شود. */
data class DonutSlice(
    val label: String,
    val valueToman: Long,
)
