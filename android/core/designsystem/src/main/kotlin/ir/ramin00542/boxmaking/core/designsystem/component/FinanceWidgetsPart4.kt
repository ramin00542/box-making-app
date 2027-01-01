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
    /** جمع وسط دونات به تومان؛ حروفش زیر ردیف دونات می‌آید. */
    totalAmountToman: Long? = null,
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
                            AmountWordsCaption(
                                amountToman = slice.valueToman,
                                textAlign = TextAlign.Right,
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
        // حروف جمع وسط دونات؛ داخل حلقه جا نمی‌شود و زیر ردیف،
        // هم‌لبه راست دونات می‌نشیند.
        if (totalAmountToman != null) {
            Spacer(modifier = Modifier.height(8.dp))
            AmountWordsCaption(
                amountToman = totalAmountToman,
                textAlign = TextAlign.Right,
            )
        }
    }
}
