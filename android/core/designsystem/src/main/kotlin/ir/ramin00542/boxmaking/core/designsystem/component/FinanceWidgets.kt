package ir.ramin00542.boxmaking.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion

/** یک چیپ مبلغ آماده؛ مبلغ همیشه تومان ذخیره‌شده است و نمایش با واحد جاری. */
data class AmountChipOption(
    val label: String,
    val amountToman: Long,
)

private val ROUND_AMOUNTS_TOMAN = listOf(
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
 * ردیف چیپ مبلغ آماده زیر فیلد مبلغ؛ با زدن چیپ همان مبلغ تومان به
 * فرم برمی‌گردد و فرم آن را با واحد جاری در فیلد می‌نویسد، پس در
 * حالت ریال هم مبلغ دقیق و مضرب ۱۰ می‌ماند.
 */
@Composable
fun AmountChipsRow(
    options: List<AmountChipOption>,
    unit: CurrencyUnit,
    onPick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (options.isEmpty()) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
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
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(WorkshopColors.KraftSoft)
                    .border(
                        1.dp,
                        WorkshopColors.Kraft.copy(alpha = 0.55f),
                        RoundedCornerShape(50),
                    )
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
                    color = WorkshopColors.KraftDeep,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * نوار پیشرفت بخش‌بخش: چند خانه جدا که به ترتیب پر می‌شوند؛ خانه
 * مرزی نیمه‌پر دیده می‌شود تا درصد واقعی گم نشود. در راست‌چین از
 * راست پر می‌شود و حرکتش با منحنی Carbon است.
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
            .height(12.dp)
            .semantics { this.contentDescription = contentDescription },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(segments) { index ->
            val fill = (animated * segments - index).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(WorkshopColors.Surface2)
                    .border(1.dp, WorkshopColors.Line, RoundedCornerShape(4.dp)),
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
 * آیکون برداری ثابت هر دسته خرج با رسم خود برنامه، در همان پالت
 * مشکی و سبز لیمویی؛ دسته تازه کاربر نشان عمومی می‌گیرد. رنگین‌کمانی نیست:
 * همه دسته‌ها سبز روی زمینه نرم سبزند و فقط شکلشان فرق می‌کند.
 */
@Composable
fun ExpenseCategoryIcon(
    categoryName: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    val strokeColor = WorkshopColors.KraftDeep
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(WorkshopColors.KraftSoft)
            .border(1.dp, WorkshopColors.Kraft.copy(alpha = 0.45f), CircleShape)
            .semantics { contentDescription = "دسته خرج $categoryName" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.58f)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
                drawLine(
                    color = strokeColor,
                    start = Offset(w * x1, h * y1),
                    end = Offset(w * x2, h * y2),
                    strokeWidth = stroke.width,
                    cap = StrokeCap.Round,
                )
            }
            fun rect(x: Float, y: Float, rw: Float, rh: Float) {
                drawRect(
                    color = strokeColor,
                    topLeft = Offset(w * x, h * y),
                    size = androidx.compose.ui.geometry.Size(w * rw, h * rh),
                    style = stroke,
                )
            }
            fun circle(cx: Float, cy: Float, r: Float) {
                drawCircle(
                    color = strokeColor,
                    radius = w * r,
                    center = Offset(w * cx, h * cy),
                    style = stroke,
                )
            }
            when (categoryName.trim()) {
                "مقوا و ورق" -> {
                    // ورق‌های روی هم
                    rect(0.18f, 0.30f, 0.64f, 0.52f)
                    line(0.26f, 0.30f, 0.34f, 0.16f)
                    line(0.34f, 0.16f, 0.90f, 0.16f)
                    line(0.90f, 0.16f, 0.82f, 0.30f)
                }
                "چاپ" -> {
                    // چاپگر و کاغذ
                    rect(0.30f, 0.08f, 0.40f, 0.30f)
                    rect(0.12f, 0.36f, 0.76f, 0.34f)
                    rect(0.30f, 0.62f, 0.40f, 0.30f)
                }
                "تیغ و قالب‌سازی" -> {
                    // قیچی برش
                    line(0.24f, 0.14f, 0.72f, 0.70f)
                    line(0.76f, 0.14f, 0.28f, 0.70f)
                    circle(0.24f, 0.82f, 0.13f)
                    circle(0.76f, 0.82f, 0.13f)
                }
                "چسب و ملزومات" -> {
                    // قطره چسب
                    val path = Path().apply {
                        moveTo(w * 0.50f, h * 0.08f)
                        cubicTo(
                            w * 0.50f, h * 0.08f,
                            w * 0.20f, h * 0.48f,
                            w * 0.20f, h * 0.66f,
                        )
                        cubicTo(
                            w * 0.20f, h * 0.84f,
                            w * 0.34f, h * 0.94f,
                            w * 0.50f, h * 0.94f,
                        )
                        cubicTo(
                            w * 0.66f, h * 0.94f,
                            w * 0.80f, h * 0.84f,
                            w * 0.80f, h * 0.66f,
                        )
                        cubicTo(
                            w * 0.80f, h * 0.48f,
                            w * 0.50f, h * 0.08f,
                            w * 0.50f, h * 0.08f,
                        )
                        close()
                    }
                    drawPath(path = path, color = strokeColor, style = stroke)
                }
                "دستمزد" -> {
                    // آدم
                    circle(0.50f, 0.28f, 0.18f)
                    val path = Path().apply {
                        moveTo(w * 0.16f, h * 0.92f)
                        cubicTo(
                            w * 0.16f, h * 0.66f,
                            w * 0.32f, h * 0.56f,
                            w * 0.50f, h * 0.56f,
                        )
                        cubicTo(
                            w * 0.68f, h * 0.56f,
                            w * 0.84f, h * 0.66f,
                            w * 0.84f, h * 0.92f,
                        )
                    }
                    drawPath(path = path, color = strokeColor, style = stroke)
                }
                "اجاره" -> {
                    // خانه کارگاه
                    line(0.14f, 0.48f, 0.50f, 0.14f)
                    line(0.50f, 0.14f, 0.86f, 0.48f)
                    rect(0.26f, 0.46f, 0.48f, 0.42f)
                    rect(0.43f, 0.62f, 0.14f, 0.26f)
                }
                "برق و گاز" -> {
                    // صاعقه
                    val path = Path().apply {
                        moveTo(w * 0.56f, h * 0.06f)
                        lineTo(w * 0.24f, h * 0.54f)
                        lineTo(w * 0.46f, h * 0.54f)
                        lineTo(w * 0.40f, h * 0.94f)
                        lineTo(w * 0.78f, h * 0.42f)
                        lineTo(w * 0.54f, h * 0.42f)
                        close()
                    }
                    drawPath(path = path, color = strokeColor, style = stroke)
                }
                "حمل‌ونقل" -> {
                    // کامیون
                    rect(0.08f, 0.26f, 0.48f, 0.40f)
                    line(0.56f, 0.42f, 0.76f, 0.42f)
                    line(0.76f, 0.42f, 0.90f, 0.60f)
                    line(0.90f, 0.60f, 0.90f, 0.66f)
                    line(0.56f, 0.66f, 0.90f, 0.66f)
                    circle(0.26f, 0.78f, 0.11f)
                    circle(0.74f, 0.78f, 0.11f)
                }
                "تعمیر دستگاه" -> {
                    // چرخ‌دنده
                    circle(0.50f, 0.50f, 0.20f)
                    for (i in 0 until 8) {
                        val angle = i * Math.PI / 4
                        val cos = kotlin.math.cos(angle).toFloat()
                        val sin = kotlin.math.sin(angle).toFloat()
                        line(
                            0.50f + 0.30f * cos,
                            0.50f + 0.30f * sin,
                            0.50f + 0.42f * cos,
                            0.50f + 0.42f * sin,
                        )
                    }
                }
                "خرید ابزار" -> {
                    // چکش
                    line(0.30f, 0.86f, 0.62f, 0.40f)
                    line(0.34f, 0.22f, 0.72f, 0.10f)
                    line(0.72f, 0.10f, 0.84f, 0.30f)
                    line(0.84f, 0.30f, 0.50f, 0.46f)
                }
                else -> {
                    // نشان عمومی دسته تازه یا سایر
                    circle(0.50f, 0.50f, 0.34f)
                    circle(0.50f, 0.50f, 0.07f)
                }
            }
        }
    }
}
