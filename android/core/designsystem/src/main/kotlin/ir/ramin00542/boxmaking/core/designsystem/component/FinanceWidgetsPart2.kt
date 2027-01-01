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
