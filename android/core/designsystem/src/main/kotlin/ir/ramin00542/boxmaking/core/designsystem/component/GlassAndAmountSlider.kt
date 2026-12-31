package ir.ramin00542.boxmaking.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import kotlin.math.roundToLong

/**
 * سطح شیشه‌ای ملایم، الهام از نمونه مرجع: گرادیان عمودی
 * لطیف از هایلایت لبه بالا به سطح کاملاً مات، مرز روشن باریک و سایه
 * نرم کم. تاری (blur) ندارد تا روی گوشی ضعیف لگ نگیرد و چون آلفای
 * سطح بالاست، متن روی آن در تم تیره مشکی/سبز و تم روشن
 * سفید/مشکی/خاکستری خوانا می‌ماند و محتوای پشت آن خوانده نمی‌شود.
 * [prominent] برای کارت برجسته و ناوبری و برگه انتخاب است: سایه
 * عمیق‌تر و برق لبه بالا پهن‌تر می‌شود، بدون تغییر اندازه و چیدمان.
 */
fun Modifier.workshopGlass(
    shape: Shape,
    prominent: Boolean = false,
): Modifier = composed {
    val highlight = WorkshopColors.GlassHighlight
    val surface = WorkshopColors.GlassSurface
    val border = WorkshopColors.GlassBorder
    this
        .shadow(
            elevation = if (prominent) 14.dp else 4.dp,
            shape = shape,
            clip = false,
            ambientColor = Color.Black.copy(alpha = if (prominent) 0.14f else 0.08f),
            spotColor = Color.Black.copy(alpha = if (prominent) 0.20f else 0.12f),
        )
        .clip(shape)
        .background(
            Brush.verticalGradient(
                0f to highlight,
                (if (prominent) 0.22f else 0.3f) to surface,
                1f to surface,
            ),
        )
        .border(0.75.dp, border, shape)
}

/**
 * گام گرد اسلایدر مبلغ بر حسب سقف آن، همیشه تومان صحیح: سقف کوچک گام
 * ریز و دقیق دارد و سقف بزرگ گام گرد درشت (صد هزار یا یک میلیون
 * تومان) تا کشیدن انگشت روی مبلغ‌های کارگاهی عدد تمیز بدهد. سقف
 * نامعتبر (صفر یا منفی) گام یک می‌گیرد و خود اسلایدر در آن حالت
 * غیرفعال است.
 */
fun amountSliderStepToman(maxToman: Long): Long = when {
    maxToman <= 100L -> 1L
    maxToman <= 1_000L -> 10L
    maxToman <= 10_000L -> 100L
    maxToman <= 100_000L -> 1_000L
    maxToman <= 500_000L -> 5_000L
    maxToman <= 2_000_000L -> 10_000L
    maxToman <= 10_000_000L -> 50_000L
    maxToman <= 50_000_000L -> 100_000L
    maxToman <= 200_000_000L -> 500_000L
    else -> 1_000_000L
}

/**
 * جای مبلغ روی اسلایدر به صورت کسر صفر تا یک: صفر و سقف دقیقاً دو سر
 * اسلایدرند، مبلغ بیرون بازه به همان سر محدود می‌شود و سقف نامعتبر
 * همیشه صفر است تا اسلایدر در ابتدای مسیر بایستد.
 */
fun amountSliderFraction(amountToman: Long, maxToman: Long): Float {
    if (maxToman <= 0L) return 0f
    val clamped = amountToman.coerceIn(0L, maxToman)
    if (clamped == 0L) return 0f
    if (clamped == maxToman) return 1f
    return (clamped.toDouble() / maxToman.toDouble()).toFloat().coerceIn(0f, 1f)
}

/**
 * مبلغ تومان از جای اسلایدر: دو سر دقیقاً صفر و سقف‌اند، بیرون بازه
 * محدود می‌شود، ورودی NaN امن و صفر است و مقدار میانی به نزدیک‌ترین
 * گام گرد [amountSliderStepToman] می‌نشیند. خروجی همیشه تومان صحیح
 * در بازه صفر تا سقف است، پس معادل ریالی آن (ده برابر) هم دقیق و
 * مضرب ده می‌ماند و مبلغ کسری یا اضافه ساخته نمی‌شود.
 */
fun amountFromSliderFraction(fraction: Float, maxToman: Long): Long {
    if (maxToman <= 0L || fraction.isNaN()) return 0L
    val clamped = fraction.coerceIn(0f, 1f)
    if (clamped <= 0f) return 0L
    if (clamped >= 1f) return maxToman
    val step = amountSliderStepToman(maxToman)
    val raw = clamped.toDouble() * maxToman.toDouble()
    val snapped = (raw / step.toDouble()).roundToLong().toDouble() * step.toDouble()
    // نزدیک سقف، گرد شدن به گام بعدی همان سقف دقیق است نه مبلغ اضافه.
    if (snapped >= maxToman.toDouble()) return maxToman
    return snapped.toLong().coerceIn(0L, maxToman)
}

/**
 * اسلایدر مبلغ نسخه 0.10.3 با حس کنترل دقیق داشبوردی: برچسب و قرص
 * درصد از سقف کنار مبلغ غلتان بالا، مسیر پرشده سبز واضح و بخش خالی
 * خاکستری متریال سه وسط، نشانه‌های تیک چهاربخشی زیر مسیر و حداقل و
 * حداکثر زیر آن؛ بدون رنگ اضافه و فقط سبز و خاکستری هر دو تم. هنگام کشیدن،
 * مقدار همان لحظه و بدون انیمیشن جدا روی خود اسلایدر به فرم برمی‌گردد
 * تا دسته از انگشت عقب نماند؛ فقط رقم‌های مبلغ غلتان حرکت می‌کنند و
 * آن هم با مشخصات حرکت برنامه است و در حرکت کاهش‌یافته سیستم فوری
 * می‌شود. مبلغ همیشه تومان صحیح ذخیره‌شده است و نمایش با واحد جاری
 * کاربر می‌آید. سقف نامعتبر اسلایدر را غیرفعال می‌کند.
 */
@Composable
fun AmountSlider(
    label: String,
    amountToman: Long,
    maxToman: Long,
    unit: CurrencyUnit,
    onAmountChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
    helper: String? = null,
) {
    val safeMax = maxToman.coerceAtLeast(0L)
    val clampedAmount = amountToman.coerceIn(0L, safeMax)
    val fraction = amountSliderFraction(amountToman, maxToman)
    val percentText = persianPercentText(fraction.toDouble() * 100.0)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = WorkshopColors.Muted,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
            )
            // درصد از سقف کنار مبلغ غلتان، مثل پیش‌نمایش زنده داشبورد؛
            // سبز تیره روی زمینه نرم سبز در هر دو تم خواناست.
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(WorkshopColors.KraftSoft)
                    .padding(horizontal = 9.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = percentText,
                    style = MaterialTheme.typography.labelMedium,
                    color = WorkshopColors.KraftDeep,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            RollingMoneyText(
                amountToman = clampedAmount,
                unit = unit,
                style = MaterialTheme.typography.titleMedium,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        val sliderState = remember { SliderState(value = fraction, trackRange = 0f..1f) }
        sliderState.value = fraction
        Slider(
            state = sliderState,
            onValueChange = { newFraction ->
                sliderState.value = newFraction
                onAmountChange(amountFromSliderFraction(newFraction, maxToman))
            },
            enabled = maxToman > 0L,
            colors = SliderDefaults.colors(
                thumbColor = WorkshopColors.Kraft,
                activeTrackColor = WorkshopColors.Kraft,
                inactiveTrackColor = WorkshopColors.Line,
                disabledThumbColor = WorkshopColors.Muted,
                disabledActiveTrackColor = WorkshopColors.Line,
                disabledInactiveTrackColor = WorkshopColors.Surface2,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .semantics {
                    contentDescription = label
                    stateDescription =
                        "${clampedAmount.toMoneyText(unit)}، $percentText از حداکثر"
                },
        )
        // نشانه‌های تیک صفر و چهاربخش‌ها و سقف زیر مسیر؛ تیک رسیده سبز
        // و بقیه خاکستری‌اند تا جای مبلغ نسبت به سقف با یک نگاه خوانده
        // شود. فاصله کناری هم‌اندازه شعاع دسته است تا تیک‌ها زیر جای
        // واقعی دسته در دو سر و چهاربخش‌ها بیفتند.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            repeat(5) { index ->
                val tickFraction = index / 4f
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(if (index % 2 == 0) 8.dp else 5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (fraction >= tickFraction && maxToman > 0L) {
                                WorkshopColors.Kraft
                            } else {
                                WorkshopColors.Line
                            },
                        ),
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = 0L.toMoneyText(unit),
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = safeMax.toMoneyText(unit),
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
            )
        }
        if (!helper.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = helper,
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
