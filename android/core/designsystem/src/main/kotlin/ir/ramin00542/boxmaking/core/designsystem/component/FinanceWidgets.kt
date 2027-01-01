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

/** یک چیپ مبلغ آماده؛ مبلغ همیشه تومان ذخیره‌شده است و نمایش با واحد جاری. */
data class AmountChipOption(
    val label: String,
    val amountToman: Long,
)

internal val ROUND_AMOUNTS_TOMAN = listOf(
    100_000L,
    500_000L,
    1_000_000L,
    5_000_000L,
    10_000_000L,
    50_000_000L,
)

/**
 * چیپ‌های ثبت پرداخت: مانده کامل، نصف مانده و مبلغ‌های گرد کوچک‌تر از
 * مانده؛ هیچ چیپی از مانده بیشتر نیست تا پرداخت اضافه ساخته نشود.
 */
fun paymentAmountChips(remainingToman: Long): List<AmountChipOption> {
    if (remainingToman <= 0) return emptyList()
    val options = mutableListOf(
        AmountChipOption(label = "مانده کامل", amountToman = remainingToman),
    )
    val half = remainingToman / 2
    if (half > 0) {
        options += AmountChipOption(label = "نصف مانده", amountToman = half)
    }
    ROUND_AMOUNTS_TOMAN
        .filter { it < remainingToman }
        .forEach { amount ->
            options += AmountChipOption(label = "", amountToman = amount)
        }
    return options.distinctBy { it.amountToman }.take(7)
}

/**
 * چیپ‌های فرم خرج: مبلغ‌های اخیرِ یکتا (به ترتیب تازه‌ترین) و بعد
 * مبلغ‌های گرد؛ تکراری نمی‌آید.
 */
fun expenseAmountChips(recentAmountsToman: List<Long>): List<AmountChipOption> {
    val options = mutableListOf<AmountChipOption>()
    recentAmountsToman
        .filter { it > 0 }
        .distinct()
        .take(4)
        .forEach { amount ->
            options += AmountChipOption(label = "مبلغ اخیر", amountToman = amount)
        }
    ROUND_AMOUNTS_TOMAN.forEach { amount ->
        options += AmountChipOption(label = "", amountToman = amount)
    }
    return options.distinctBy { it.amountToman }.take(8)
}

/** نسبت پرداخت‌شده به جمع کل؛ جمع صفر یا منفی یعنی پیشرفت صفر. */
fun paidFraction(paidToman: Long, totalToman: Long): Float {
    if (totalToman <= 0 || paidToman <= 0) return 0f
    return (paidToman.toFloat() / totalToman.toFloat()).coerceIn(0f, 1f)
}

/**
 * چیپ‌های مبلغ آماده زیر فیلد مبلغ؛ با زدن چیپ همان مبلغ تومان به
 * فرم برمی‌گردد و فرم آن را با واحد جاری در فیلد می‌نویسد، پس در
 * حالت ریال هم مبلغ دقیق و مضرب ۱۰ می‌ماند. چیپ‌ها در چند ردیف
 * می‌نشینند و هیچ‌کدام لبه صفحه بریده نمی‌شود؛ با فونت بزرگ گوشی هم
 * ردیف تازه می‌گیرند و متن کامل خوانده می‌شود.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AmountChipsRow(
    options: List<AmountChipOption>,
    unit: CurrencyUnit,
    onPick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (options.isEmpty()) return
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val moneyText = option.amountToman.toMoneyText(unit)
            val text = if (option.label.isBlank()) {
                moneyText
            } else {
                "${option.label} · $moneyText"
            }
            Box(
                modifier = Modifier
                    // هدف لمسی چیپ حداقل ۴۸ است تا با انگشت راحت زده شود.
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(WorkshopColors.Surface2)
                    .semantics {
                        role = Role.Button
                        contentDescription = "مبلغ آماده $text"
                    }
                    .clickable { onPick(option.amountToman) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = text,
                    color = WorkshopColors.Ink,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * نوار پیشرفت بخش‌بخش ریز نمونه مرجع: خانه‌های باریک گرد سبز و
 * خاکستری که به ترتیب پر می‌شوند؛ خانه مرزی نیمه‌پر دیده می‌شود تا
 * درصد واقعی گم نشود. در راست‌چین از راست پر می‌شود و حرکتش با
 * منحنی Carbon است. API قبلی حفظ شده است.
 */
@Composable
fun SegmentedProgressBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    segments: Int = 10,
    filledColor: Color = WorkshopColors.Ok,
    contentDescription: String,
) {
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "segmentedProgress",
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(9.dp)
            .semantics { this.contentDescription = contentDescription },
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        repeat(segments) { index ->
            val fill = (animated * segments - index).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(WorkshopColors.Surface2),
            ) {
                if (fill > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fill)
                            .fillMaxHeight()
                            .background(filledColor),
                    )
                }
            }
        }
    }
}

/**
 * حلقه درصد تسویه طلب‌ها در کارت بالای داشبورد حساب کارگاه، به‌جای
 * نوار: کمان سبز نسبت پرداختی همه فاکتورهای صادرشده به جمع کل
 * همان‌هاست و درصد وسط حلقه با همان حرکت Carbon پر می‌شود.
 * [percentLabel] خط تیره یعنی مبنا صفر است و درصد معنا ندارد؛ در آن
 * حالت حلقه خالی می‌ماند و پیام روشن کنارش می‌آید. مبلغ پرداختی و
 * مانده طلب با رقم غلتان کنار حلقه دیده می‌شود.
 */
@Composable
fun SettlementRingCard(
    fraction: Float,
    percentLabel: String,
    paidToman: Long,
    receivableToman: Long,
    hasBasis: Boolean,
    modifier: Modifier = Modifier,
) {
    val unit = LocalCurrencyUnit.current
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "settlementRing",
    )
    val ringColor = WorkshopColors.Kraft
    val trackColor = WorkshopColors.Surface2
    WorkshopCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .semantics {
                        contentDescription =
                            "حلقه تسویه طلب‌ها: $percentLabel از طلب " +
                                "فاکتورهای صادرشده تسویه شده است"
                    },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(84.dp)) {
                    val strokeWidth = 9.dp.toPx()
                    val inset = strokeWidth / 2f
                    val arcSize = Size(
                        width = size.width - strokeWidth,
                        height = size.height - strokeWidth,
                    )
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    if (animated > 0f) {
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = 360f * animated,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(
                                width = strokeWidth,
                                cap = StrokeCap.Round,
                            ),
                        )
                    }
                }
                Text(
                    text = percentLabel,
                    color = WorkshopColors.Ink,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "تسویه طلب‌ها",
                    color = WorkshopColors.Ink,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                if (!hasBasis) {
                    Text(
                        text = "هنوز فاکتور صادرشده‌ای نیست؛ با صدور " +
                            "اولین فاکتور درصد تسویه اینجا دیده می‌شود.",
                        color = WorkshopColors.Muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                } else {
                    Text(
                        text = "از جمع فاکتورهای صادرشده",
                        color = WorkshopColors.Muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    // برچسب وزن پر و مقدار و حروفش هم‌لبه چپ، مثل
                    // ردیف‌های جزئیات؛ مقدار وسط نمی‌نشیند.
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "تسویه‌شده:",
                            color = WorkshopColors.Muted,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        Column(
                            modifier = Modifier.weight(1.4f),
                            horizontalAlignment = Alignment.End,
                        ) {
                            RollingMoneyText(
                                amountToman = paidToman,
                                unit = unit,
                                color = WorkshopColors.Ok,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            AmountWordsCaption(amountToman = paidToman)
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "مانده طلب:",
                            color = WorkshopColors.Muted,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        Column(
                            modifier = Modifier.weight(1.4f),
                            horizontalAlignment = Alignment.End,
                        ) {
                            RollingMoneyText(
                                amountToman = receivableToman,
                                unit = unit,
                                color = if (receivableToman > 0) {
                                    WorkshopColors.Warn
                                } else {
                                    WorkshopColors.Ok
                                },
                                fontWeight = FontWeight.ExtraBold,
                            )
                            AmountWordsCaption(
                                amountToman = receivableToman,
                            )
                        }
                    }
                }
            }
        }
    }
}
