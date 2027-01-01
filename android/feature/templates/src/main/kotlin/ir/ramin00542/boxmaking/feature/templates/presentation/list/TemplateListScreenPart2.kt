package ir.ramin00542.boxmaking.feature.templates.presentation.list

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopListScaffold
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.EmptyState
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.deleteWorkshopPhotoFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.presentation.MinimalSectionLabel
import ir.ramin00542.boxmaking.feature.templates.presentation.StatusDotLabel
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateStatus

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

/** چیپ «فقط ستاره‌دارها» زیر جستجو؛ روشن‌شده‌اش سبز کارگاه است. */
@Composable
internal fun StarredFilterChip(
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) WorkshopColors.KraftSoft else WorkshopColors.Surface,
            )
            .border(
                width = 1.5.dp,
                color = if (selected) WorkshopColors.Kraft else WorkshopColors.Line,
                shape = RoundedCornerShape(50),
            )
            // چیپ فشرده کادر بالا؛ هدف لمسی حداقل ۴۴dp می‌ماند.
            .heightIn(min = WorkshopSizes.CompactChipHeight)
            .toggleable(
                value = selected,
                role = Role.Checkbox,
                onValueChange = onSelectedChange,
            )
            .testTag(TemplateListTestTags.STARRED_FILTER)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            tint = if (selected) WorkshopColors.KraftDeep else WorkshopColors.Muted,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "فقط ستاره‌دارها",
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) WorkshopColors.KraftDeep else WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
        )
    }
}
