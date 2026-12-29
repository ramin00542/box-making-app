package ir.ramin00542.boxmaking.feature.templates.presentation.list

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.designsystem.component.CodePill
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.EmptyState
import ir.ramin00542.boxmaking.core.designsystem.component.MeasurePill
import ir.ramin00542.boxmaking.core.designsystem.component.PillSearchField
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.StatusChip
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateStatus

/** برچسب‌های تست رابط کاربری صفحه فهرست. */
object TemplateListTestTags {
    const val SEARCH_FIELD = "template_search_field"
    const val LIST = "template_list"
    const val EMPTY = "template_empty"
    const val ADD_BUTTON = "template_add_button"
}

@Composable
fun TemplateListRoute(
    onAddTemplate: () -> Unit,
    onEditTemplate: (Long) -> Unit,
    viewModel: TemplateListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    TemplateListScreen(
        uiState = uiState,
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onAddTemplate = onAddTemplate,
        onEditTemplate = onEditTemplate,
        onDeleteTemplate = viewModel::onDeleteTemplate,
    )
}

@Composable
fun TemplateListScreen(
    uiState: TemplateListUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAddTemplate: () -> Unit,
    onEditTemplate: (Long) -> Unit,
    onDeleteTemplate: (CuttingTemplate) -> Unit,
) {
    var templateToDelete by remember { mutableStateOf<CuttingTemplate?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        CurvedHeader(
            title = "قالب‌های برش",
            subtitle = "میز برش و قالب‌های کارگاه",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            action = {
                PrimaryPillButton(
                    text = "قالب تازه",
                    onClick = onAddTemplate,
                    onDarkHeader = true,
                    icon = Icons.Filled.Add,
                    testTag = TemplateListTestTags.ADD_BUTTON,
                )
            },
        )
        PillSearchField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = "جستجو با کد، نام، مشتری، ابعاد یا محل قالب",
            modifier = Modifier.padding(horizontal = 16.dp),
            testTag = TemplateListTestTags.SEARCH_FIELD,
        )
        Spacer(modifier = Modifier.height(14.dp))

        when {
            uiState.isLoading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = WorkshopColors.KraftDeep)
            }

            uiState.templates.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .testTag(TemplateListTestTags.EMPTY),
            ) {
                EmptyState(
                    icon = Icons.Filled.Build,
                    title = if (searchQuery.isNotBlank()) {
                        "چیزی پیدا نشد"
                    } else {
                        "هنوز قالبی ثبت نشده"
                    },
                    message = if (searchQuery.isNotBlank()) {
                        "کد، نام یا مشتری دیگری را امتحان کن."
                    } else {
                        "با دکمه «قالب تازه» اولین قالب برش را ثبت کن."
                    },
                )
            }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(TemplateListTestTags.LIST),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(uiState.templates, key = { it.id }) { template ->
                    TemplateCard(
                        template = template,
                        onEdit = { onEditTemplate(template.id) },
                        onDelete = { templateToDelete = template },
                    )
                }
            }
        }
    }

    templateToDelete?.let { template ->
        ConfirmDialog(
            title = "حذف قالب",
            message = "قالب «${template.name}» با کد ${template.code} حذف شود؟ " +
                "این کار برگشت ندارد.",
            confirmText = "حذف کن",
            onConfirm = {
                onDeleteTemplate(template)
                templateToDelete = null
            },
            onDismiss = { templateToDelete = null },
        )
    }
}

/** کارت قالب شبیه برچسب روی قفسه در نسخه وب. */
@Composable
private fun TemplateCard(
    template: CuttingTemplate,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    WorkshopCard(onClick = onEdit) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CodePill(text = template.code)
            Spacer(modifier = Modifier.width(10.dp))
            TemplateStatusChip(status = template.status)
            Spacer(modifier = Modifier.weight(1f))
            SmallIconButton(
                icon = Icons.Filled.Edit,
                description = "ویرایش قالب",
                tint = WorkshopColors.KraftDeep,
                onClick = onEdit,
            )
            Spacer(modifier = Modifier.width(6.dp))
            SmallIconButton(
                icon = Icons.Filled.Delete,
                description = "حذف قالب",
                tint = WorkshopColors.Danger,
                onClick = onDelete,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        DieSketch(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(WorkshopColors.Surface2),
        )

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = template.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
        )
        val customer = template.customerLabel ?: template.customerName ?: "بدون مشتری"
        Text(
            text = "$customer · ${template.boxType}",
            style = MaterialTheme.typography.bodyMedium,
            color = WorkshopColors.Muted,
        )

        Spacer(modifier = Modifier.height(10.dp))
        MeasurePill(
            text = template.dimensionsText?.let { "$it میلی‌متر" } ?: "ابعاد ثبت نشده",
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "محل نگهداری: ${template.storageLocation ?: "ثبت نشده"}",
            style = MaterialTheme.typography.bodyMedium,
            color = WorkshopColors.Muted,
        )
    }
}

@Composable
private fun SmallIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(WorkshopColors.Surface2)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** نقشه خط برش منحنی روی کارت، مثل اسکچ نسخه وب. */
@Composable
private fun DieSketch(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 3.5f)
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
            quadraticBezierTo(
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

@Composable
private fun TemplateStatusChip(status: TemplateStatus) {
    val (container, content) = when (status) {
        TemplateStatus.ACTIVE -> Color(0xFFE0EDD8) to WorkshopColors.Ok
        TemplateStatus.REPAIR -> Color(0xFFF7E8C3) to WorkshopColors.Warn
        TemplateStatus.ARCHIVED -> Color(0xFFE9E2D4) to WorkshopColors.Muted
        TemplateStatus.LOST -> Color(0xFFF6DCD4) to WorkshopColors.Danger
    }
    StatusChip(text = status.label, containerColor = container, contentColor = content)
}
