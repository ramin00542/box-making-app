package ir.ramin00542.boxmaking.feature.templates.presentation.list

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateStatus
import ir.ramin00542.boxmaking.feature.templates.presentation.StatusDotLabel

/** نقشه خط برش منحنی روی کارت، مثل اسکچ نسخه وب. */
@Composable
internal fun DieSketch(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 4.5f)
        val dashed = Stroke(
            width = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
        )
        val left = size.width * 0.24f
        val right = size.width * 0.76f
        val top = size.height * 0.20f
        val bottom = size.height * 0.74f
        drawRoundRect(
            color = WorkshopColors.Kraft,
            topLeft = Offset(left, top),
            size = Size(right - left, bottom - top),
            cornerRadius = CornerRadius(18f, 18f),
            style = stroke,
        )
        val curve = Path().apply {
            moveTo(left, top + (bottom - top) * 0.28f)
            quadraticTo(
                size.width / 2f,
                top + (bottom - top) * 0.05f,
                right,
                top + (bottom - top) * 0.28f,
            )
        }
        drawPath(curve, color = WorkshopColors.Kraft, style = dashed)
        listOf(0.38f, 0.62f).forEach { fraction ->
            val x = size.width * fraction
            drawLine(
                color = WorkshopColors.Kraft,
                start = Offset(x, top),
                end = Offset(x, bottom),
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
            )
        }
        drawCircle(
            color = WorkshopColors.Kraft,
            radius = 5f,
            center = Offset(size.width / 2f, (top + bottom) / 2f),
            style = stroke,
        )
        val rulerY = size.height * 0.90f
        drawLine(
            color = WorkshopColors.Kraft.copy(alpha = 0.6f),
            start = Offset(size.width * 0.14f, rulerY),
            end = Offset(size.width * 0.86f, rulerY),
            strokeWidth = 3f,
        )
    }
}

/** وضعیت قالب با نقطه و برچسب، به زبان نمونه. */
@Composable
internal fun TemplateStatusDot(status: TemplateStatus) {
    val color = when (status) {
        TemplateStatus.ACTIVE -> WorkshopColors.Ok
        TemplateStatus.REPAIR -> WorkshopColors.Warn
        TemplateStatus.ARCHIVED -> WorkshopColors.Muted
        TemplateStatus.LOST -> WorkshopColors.Danger
    }
    StatusDotLabel(text = status.label, color = color)
}
