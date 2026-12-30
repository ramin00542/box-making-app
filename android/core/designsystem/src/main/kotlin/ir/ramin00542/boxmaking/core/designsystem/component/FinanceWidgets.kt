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
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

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
    WorkshopCard(modifier = modifier, glass = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .semantics {
                        contentDescription =
                            "حلقه تسویه طلب‌ها: $percentLabel از طلب " +
                                "فاکتورهای صادرشده تسویه شده است"
                    },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(104.dp)) {
                    val strokeWidth = 11.dp.toPx()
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
                    style = MaterialTheme.typography.titleLarge,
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
                        text = "از جمع کل همه فاکتورهای صادرشده؛ " +
                            "پیش‌فاکتور و پیش‌نویس و لغوشده در آن نیست.",
                        color = WorkshopColors.Muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "تسویه‌شده:",
                            color = WorkshopColors.Muted,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                        )
                        RollingMoneyText(
                            amountToman = paidToman,
                            unit = unit,
                            color = WorkshopColors.Ok,
                            fontWeight = FontWeight.ExtraBold,
                        )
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
                        )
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
                    }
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
            .background(WorkshopColors.Surface2)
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
                "تیغ و قالب و زینک", "تیغ و قالب‌سازی" -> {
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

/**
 * مبلغ فشرده برچسب محور نمودار با واحد جاری، مثل «۱۲٫۵ میلیون» یا
 * «۸۵۰ هزار»؛ واحد پول جدا در راهنمای نمودار می‌آید تا برچسب‌ها
 * کوتاه و خوانا بمانند. مبلغ ذخیره تومان است و در حالت ریال مقدار
 * نمایشی ده برابر می‌شود. گرد کردن حداکثر یک رقم اعشار است و برای
 * برچسب محور است، نه مبلغ دقیق سند.
 */
fun compactAxisMoneyText(amountToman: Long, unit: CurrencyUnit): String {
    val display = if (unit == CurrencyUnit.RIAL) {
        amountToman.toDouble() * 10.0
    } else {
        amountToman.toDouble()
    }
    if (display == 0.0) return "۰"
    val sign = if (display < 0) "−" else ""
    val absValue = abs(display)
    val (scaled, suffix) = when {
        absValue >= 1_000_000_000.0 -> absValue / 1_000_000_000.0 to " میلیارد"
        absValue >= 1_000_000.0 -> absValue / 1_000_000.0 to " میلیون"
        absValue >= 1_000.0 -> absValue / 1_000.0 to " هزار"
        else -> absValue to ""
    }
    val formatted = String.format(Locale.ROOT, "%.1f", scaled)
        .removeSuffix(".0")
    val persianDigits = "۰۱۲۳۴۵۶۷۸۹"
    val persian = formatted.map { ch ->
        when {
            ch.isDigit() -> persianDigits[ch - '0']
            ch == '.' -> '٫'
            else -> ch
        }
    }.joinToString("")
    return "$sign$persian$suffix"
}

/** درصد فارسی با حداکثر یک رقم اعشار؛ صفر اضافی اعشار حذف می‌شود. */
fun persianPercentText(valuePercent: Double): String {
    if (!valuePercent.isFinite()) return "—"
    val formatted = String.format(Locale.ROOT, "%.1f", abs(valuePercent))
        .removeSuffix(".0")
    val persianDigits = "۰۱۲۳۴۵۶۷۸۹"
    val persian = formatted.map { ch ->
        when {
            ch.isDigit() -> persianDigits[ch - '0']
            ch == '.' -> '٫'
            else -> ch
        }
    }.joinToString("")
    return "$persian٪"
}

/**
 * متن تغییر درصدی شاخص: علامت مثبت و منفی و رقم فارسی؛ وقتی مبنای
 * مقایسه نیست (null یا نامعتبر) خط تیره می‌آید تا عدد ساختگی ساخته
 * نشود.
 */
fun kpiChangeText(changePercent: Double?): String {
    if (changePercent == null || !changePercent.isFinite()) return "—"
    val sign = when {
        changePercent > 0.0 -> "+"
        changePercent < 0.0 -> "−"
        else -> ""
    }
    return sign + persianPercentText(changePercent)
}

/**
 * کسر پیشرفت هدف از ورودی کارت هدف؛ بخش مالی کسر صفر تا یک می‌فرستد
 * و مقدار بزرگ‌تر از یک درصد صفر تا صد حساب می‌شود تا هیچ‌کدام نوار
 * را اشتباه پر نکنند.
 */
fun goalFraction(percent: Float): Float = when {
    !percent.isFinite() -> 0f
    percent <= 1f -> percent.coerceIn(0f, 1f)
    else -> (percent / 100f).coerceIn(0f, 1f)
}

/** تعداد خانه پر نوار هدف از درصد صفر تا صد؛ برای نوار حدود چهل‌خانه‌ای نمونه. */
fun goalFilledSegments(percent: Float, segments: Int = 40): Int {
    if (segments <= 0 || !percent.isFinite()) return 0
    return (percent.coerceIn(0f, 100f) / 100f * segments).roundToInt()
        .coerceIn(0, segments)
}

/**
 * سهم هر برش دونات از جمع برش‌های مثبت؛ مبلغ منفی سهم نمی‌گیرد و
 * جمع صفر یعنی همه سهم‌ها صفرند تا دونات خالی و خاکستری بماند.
 */
fun donutShares(slices: List<DonutSlice>): List<Float> {
    val total = slices.sumOf { it.valueToman.coerceAtLeast(0L) }
    if (total <= 0L) return slices.map { 0f }
    return slices.map { slice ->
        slice.valueToman.coerceAtLeast(0L).toFloat() / total.toFloat()
    }
}

/**
 * رنگ برش‌های دونات در خانواده سبز و خاکستری و نارنجی معنایی پالت
 * جاری؛ در هر دو تم روی کارت خوانا می‌مانند و راهنما برچسب و سهم را
 * هم دارد تا معنا فقط به رنگ وابسته نباشد.
 */
internal fun donutSliceColors(): List<Color> = listOf(
    WorkshopColors.Kraft,
    WorkshopColors.Ok,
    WorkshopColors.Warn,
    WorkshopColors.Muted,
    WorkshopColors.Danger,
    WorkshopColors.KraftDeep,
)

/** یک شاخص جدول مالی؛ مبلغ تومان ذخیره‌شده و تغییر درصدی نسبت به دوره قبل. */
data class KpiMetric(
    val label: String,
    val valueToman: Long,
    val changePercent: Double?,
    val statusLabel: String,
    val statusPositive: Boolean?,
)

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
    WorkshopCard(modifier = modifier, glass = true) {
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
            KpiHeaderCell(text = "شاخص", modifier = Modifier.weight(0.95f))
            KpiHeaderCell(text = "مقدار", modifier = Modifier.weight(1.55f))
            KpiHeaderCell(text = "تغییر", modifier = Modifier.weight(0.65f))
            KpiHeaderCell(text = "وضعیت", modifier = Modifier.weight(0.75f))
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
                        .weight(0.95f)
                        .padding(end = 6.dp),
                )
                Box(modifier = Modifier.weight(1.55f)) {
                    RollingMoneyText(
                        amountToman = metric.valueToman,
                        unit = unit,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.5.sp,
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
                    modifier = Modifier.weight(0.65f),
                )
                Row(
                    modifier = Modifier.weight(0.75f),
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
private fun KpiHeaderCell(text: String, modifier: Modifier = Modifier) {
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
    WorkshopCard(modifier = modifier, glass = true) {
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
                    .heightIn(min = 40.dp)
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

/**
 * کارت دونات نمونه مرجع با رسم Canvas خود برنامه و بدون کتابخانه
 * تازه: حلقه بخش‌بخش با عدد کل وسط و راهنمای دسته‌ها با سهم درصدی
 * کنار آن. جمع و برچسب کل آماده از بخش مالی می‌آید تا واحد پول و
 * قالب عدد همان‌جا تعیین شود.
 */
@Composable
fun DonutChartCard(
    title: String,
    totalLabel: String,
    totalValueLabel: String,
    slices: List<DonutSlice>,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    // راهنما همیشه از بزرگ‌ترین سهم به کوچک‌ترین مرتب است تا چشم
    // اول خرج اصلی دوره را ببیند؛ رنگ برش با همین ترتیب می‌آید.
    val sortedSlices = slices.sortedByDescending { it.valueToman }
    val shares = donutShares(sortedSlices)
    val colors = donutSliceColors()
    val trackColor = WorkshopColors.Surface2
    val unit = LocalCurrencyUnit.current
    val summary = sortedSlices.mapIndexed { index, slice ->
        "${slice.label} ${slice.valueToman.toMoneyText(unit)} " +
            persianPercentText(shares[index] * 100.0)
    }.joinToString("، ")
    WorkshopCard(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(148.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(
                    modifier = Modifier
                        .size(148.dp)
                        .semantics {
                            contentDescription = if (summary.isBlank()) {
                                "$title: داده‌ای نیست"
                            } else {
                                "$title: $summary"
                            }
                        },
                ) {
                    val strokeWidth = 22.dp.toPx()
                    val inset = strokeWidth / 2f
                    val arcSize = Size(
                        width = size.width - strokeWidth,
                        height = size.height - strokeWidth,
                    )
                    val topLeft = Offset(inset, inset)
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth),
                    )
                    var startAngle = -90f
                    val visibleSlices = shares.count { it > 0f }
                    shares.forEachIndexed { index, share ->
                        if (share <= 0f) return@forEachIndexed
                        val fullSweep = share * 360f
                        // فاصله باریک بین برش‌ها مثل نمونه؛ برش تنها
                        // حلقه کامل می‌ماند و فاصله ندارد.
                        val gap = if (visibleSlices > 1) 3f else 0f
                        val sweep = (fullSweep - gap).coerceAtLeast(1f)
                        drawArc(
                            color = colors[index % colors.size],
                            startAngle = startAngle + gap / 2f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(
                                width = strokeWidth,
                                cap = StrokeCap.Round,
                            ),
                        )
                        startAngle += fullSweep
                    }
                }
                Column(
                    modifier = Modifier.padding(horizontal = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = totalLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.sp,
                        ),
                        color = WorkshopColors.Muted,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = totalValueLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.sp,
                            lineHeight = 21.sp,
                        ),
                        color = WorkshopColors.Ink,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(18.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                if (sortedSlices.isEmpty()) {
                    Text(
                        text = "داده‌ای برای این دوره نیست.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WorkshopColors.Muted,
                    )
                }
                sortedSlices.forEachIndexed { index, slice ->
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .padding(top = 5.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(colors[index % colors.size]),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = slice.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = WorkshopColors.Ink,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = slice.valueToman.toMoneyText(unit),
                                style = MaterialTheme.typography.bodySmall,
                                color = WorkshopColors.Muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = persianPercentText(shares[index] * 100.0),
                            style = MaterialTheme.typography.labelMedium,
                            color = WorkshopColors.Ink,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
